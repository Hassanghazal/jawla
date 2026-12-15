package com.hassan.jawla;

import android.app.Activity;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextDirectionHeuristics;
import android.text.TextPaint;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;

/**
 * Draws the Report plan into a real PDF.
 *
 * Every string goes through a StaticLayout built with the size and weight that string is drawn in,
 * so wrapping follows the real font instead of one fixed measurement, a hard newline inside a note
 * stays a new line, and a line that mixes Arabic, English and digits is ordered by the platform's
 * bidi algorithm. Arabic shaping still comes from the platform.
 */
public class PdfReport {

    public static final int W = 595, H = 842, M = 40;   // A4 in points
    public static final float CONTENT_W = W - 2 * M;
    /** Photos are drawn in this tall a box at most. */
    public static final float PHOTO_MAX_H = 150f;

    /** Wraps with the same font the page uses, so the plan's lines are the lines on paper. */
    private static Report.Wrap wrapper() {
        return new Report.Wrap() {
            public ArrayList<String> wrap(String text, float width, float size, boolean bold) {
                ArrayList<String> out = new ArrayList<String>();
                TextPaint p = new TextPaint(Paint.ANTI_ALIAS_FLAG);
                p.setTextSize(size);
                p.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                if (text == null || text.length() == 0) {
                    out.add("");
                    return out;
                }
                String[] hard = text.split("\n", -1);
                for (String part : hard) {
                    if (part.length() == 0) {
                        out.add("");
                        continue;
                    }
                    String[] words = part.split(" ");
                    StringBuilder line = new StringBuilder();
                    for (String w : words) {
                        String test = line.length() == 0 ? w : line + " " + w;
                        if (p.measureText(test) > width && line.length() > 0) {
                            out.add(line.toString());
                            line = new StringBuilder(w);
                        } else {
                            line = new StringBuilder(test);
                        }
                    }
                    if (line.length() > 0) out.add(line.toString());
                }
                if (out.isEmpty()) out.add("");
                return out;
            }
        };
    }

    /** Writes the report and returns the file, or null when it could not be written. */
    public static File write(Context c, String name, Report.Meta meta, ArrayList<String> areaLines,
                             ArrayList<Model.Row> findings, ArrayList<Model.Row> naRows, State s) {
        // the cover carries what the session was about; the plan stays the only thing that draws it
        if (meta.site == null || meta.site.length() == 0) meta.site = s.siteName();
        if (meta.site == null || meta.site.length() == 0) meta.site = Overlay.siteName(s);
        if (meta.doc == null || meta.doc.length() == 0) meta.doc = Overlay.siteDoc(s);
        if (meta.inspector == null || meta.inspector.length() == 0) meta.inspector = s.inspector();
        // only sessions that closed before this one started can count as history for its findings
        ArrayList<Sessions.Snapshot> older = new ArrayList<Sessions.Snapshot>();
        for (Sessions.Snapshot sn : Sessions.snapshots(c)) {
            if (meta.start <= 0 || sn.end <= meta.start) older.add(sn);
        }
        // the extra sections come from the same areas and state the rest of the page is built from
        ArrayList<Content.Area> all = Site.apply(Content.areas(c), s);
        Report.Extra ex = Report.extra(all, s, meta, findings, older, all.size());
        ArrayList<Report.Page> pages = Report.build(meta, areaLines, findings, naRows, s, wrapper(),
                CONTENT_W, H - 2 * M, Compare.previousFindings(findings, older), ex);
        PdfDocument doc = new PdfDocument();
        File out = null;
        try {
            TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            tp.setSubpixelText(true);

            for (int i = 0; i < pages.size(); i++) {
                PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(W, H, i + 1).create();
                PdfDocument.Page page = doc.startPage(info);
                Canvas cv = page.getCanvas();
                cv.drawColor(Color.WHITE);
                float y = M;
                for (Report.Line l : pages.get(i).lines) {
                    float h = Report.height(l);
                    if (l.kind == Report.RULE) {
                        Paint rule = new Paint();
                        rule.setColor(l.color);
                        rule.setStrokeWidth(0.7f);
                        cv.drawLine(M, y + h / 2, W - M, y + h / 2, rule);
                        y += h;
                        continue;
                    }
                    if (l.kind == Report.PHOTO) {
                        drawPhoto(cv, s.photoFile(l.photo), y);
                        y += h;
                        continue;
                    }
                    if (l.kind == Report.BAR) {
                        drawBar(cv, l.values, y, W - 2 * M, meta.en);
                        y += h;
                        continue;
                    }
                    tp.setColor(l.color);
                    tp.setTextSize(l.size);
                    tp.setTypeface(l.bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                    StaticLayout layout = layout(l.text, tp, meta.en);
                    float dy = y + Math.max(0f, (h - layout.getHeight()) / 2f);
                    int save = cv.save();
                    cv.translate(M, dy);
                    layout.draw(cv);
                    cv.restoreToCount(save);
                    // a wrapped paragraph is taller than the model thought: take the larger of the two
                    y += Report.advance(h, layout.getHeight());
                }

                tp.setColor(0xFF8B958F);
                tp.setTextSize(8.5f);
                tp.setTypeface(Typeface.DEFAULT);
                cv.drawText(Report.num(i + 1, meta.en) + " / " + Report.num(pages.size(), meta.en), W - M, H - 18, tp);

                doc.finishPage(page);
            }

            File dir = new File(c.getFilesDir(), "exports");
            if (!dir.exists()) dir.mkdirs();
            out = new File(dir, name);
            FileOutputStream fo = new FileOutputStream(out);
            doc.writeTo(fo);
            fo.close();
        } catch (Throwable t) {
            out = null;
        } finally {
            doc.close();
        }
        return out;
    }

    /**
     * Writes any set of pages, for a document that is not a session report: the quality summary.
     *
     * It draws the same line types with the same layout, but takes no state, so it cannot touch a
     * photo: a PHOTO line is skipped rather than guessed at. Kept apart from write() on purpose, so the
     * session report's own path is not changed by the summary's needs.
     */
    private static ArrayList<Report.Page> fitPages(ArrayList<Report.Page> planned, boolean en) {
        ArrayList<Report.Page> fitted = new ArrayList<Report.Page>();
        TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        paint.setSubpixelText(true);
        final float usable = H - 2 * M;
        for (Report.Page input : planned) {
            Report.Page output = new Report.Page();
            fitted.add(output);
            for (Report.Line l : input.lines) {
                if (l.kind == Report.PHOTO) continue;
                float h = Report.height(l);
                if (l.kind == Report.TEXT) {
                    paint.setTextSize(l.size);
                    paint.setTypeface(l.bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                    h = Report.advance(h, layout(l.text, paint, en).getHeight());
                }
                if (!output.lines.isEmpty() && output.used + h > usable) {
                    output = new Report.Page();
                    fitted.add(output);
                }
                output.lines.add(l);
                output.used += h;
            }
        }
        return fitted;
    }

    public static File writePages(Context c, String name, ArrayList<Report.Page> pages, boolean en) {
        pages = fitPages(pages, en);
        PdfDocument doc = new PdfDocument();
        File out = null;
        try {
            TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            tp.setSubpixelText(true);
            for (int i = 0; i < pages.size(); i++) {
                PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(W, H, i + 1).create();
                PdfDocument.Page page = doc.startPage(info);
                Canvas cv = page.getCanvas();
                cv.drawColor(Color.WHITE);
                float y = M;
                for (Report.Line l : pages.get(i).lines) {
                    float h = Report.height(l);
                    if (l.kind == Report.PHOTO) continue;
                    if (l.kind == Report.RULE) {
                        Paint rule = new Paint();
                        rule.setColor(l.color);
                        rule.setStrokeWidth(0.7f);
                        cv.drawLine(M, y + h / 2, W - M, y + h / 2, rule);
                        y += h;
                        continue;
                    }
                    if (l.kind == Report.BAR) {
                        drawBar(cv, l.values, y, W - 2 * M, en);
                        y += h;
                        continue;
                    }
                    tp.setColor(l.color);
                    tp.setTextSize(l.size);
                    tp.setTypeface(l.bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                    StaticLayout layout = layout(l.text, tp, en);
                    float dy = y + Math.max(0f, (h - layout.getHeight()) / 2f);
                    int save = cv.save();
                    cv.translate(M, dy);
                    layout.draw(cv);
                    cv.restoreToCount(save);
                    y += Report.advance(h, layout.getHeight());
                }
                tp.setColor(0xFF8B958F);
                tp.setTextSize(8.5f);
                tp.setTypeface(Typeface.DEFAULT);
                cv.drawText(Report.num(i + 1, en) + " / " + Report.num(pages.size(), en), W - M, H - 18, tp);
                doc.finishPage(page);
            }
            File dir = new File(c.getFilesDir(), "exports");
            if (!dir.exists()) dir.mkdirs();
            out = new File(dir, name);
            FileOutputStream fo = new FileOutputStream(out);
            doc.writeTo(fo);
            fo.close();
        } catch (Throwable t) {
            out = null;
        } finally {
            doc.close();
        }
        return out;
    }

    /** Writes, checks, then hands the file to the share sheet. */
    public static void sharePages(Activity a, String name, String subject,
                                  ArrayList<Report.Page> pages, boolean en) {
        File f = writePages(a, name, pages, en);
        if (f == null || !looksValid(f)) {
            Toast.makeText(a, Strings.t("l10n.pdfreport.a5871289d"), Toast.LENGTH_LONG).show();
            return;
        }
        Uri uri = null;
        try {
            uri = Photos.exportUri(name);
        } catch (Throwable t) {
            uri = null;
        }
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("application/pdf");
        i.putExtra(Intent.EXTRA_SUBJECT, subject);
        if (uri != null) {
            i.putExtra(Intent.EXTRA_STREAM, uri);
            i.setClipData(ClipData.newUri(a.getContentResolver(), name, uri));
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }
        try {
            a.startActivity(Intent.createChooser(i, Strings.t("l10n.pdfreport.a25392db3")));
        } catch (Throwable t) {
            Toast.makeText(a, Strings.t("l10n.pdfreport.76d8e31c5"), Toast.LENGTH_LONG).show();
        }
    }

    /**
     * One line of text, laid out in its own size and weight, in the direction its letters imply.
     *
     * The line's own direction comes from its content, so an Arabic note inside an English page is
     * still ordered and shaped right to left. The alignment comes from the page: an Arabic page runs
     * against the right margin, an English page against the left, whatever the line's own direction.
     */
    static StaticLayout layout(String text, TextPaint tp, boolean en) {
        String t = text == null ? "" : text;
        int w = (int) Math.ceil(CONTENT_W);
        boolean rtl = rtl(t);
        Layout.Alignment align = en
                ? (rtl ? Layout.Alignment.ALIGN_OPPOSITE : Layout.Alignment.ALIGN_NORMAL)
                : (rtl ? Layout.Alignment.ALIGN_NORMAL : Layout.Alignment.ALIGN_OPPOSITE);
        if (android.os.Build.VERSION.SDK_INT >= 23) {
            return StaticLayout.Builder.obtain(t, 0, t.length(), tp, w)
                    .setAlignment(align)
                    .setTextDirection(rtl ? TextDirectionHeuristics.FIRSTSTRONG_RTL : TextDirectionHeuristics.LTR)
                    .setIncludePad(false)
                    .build();
        }
        // older devices: one paragraph direction, still shaped by the platform
        return new StaticLayout(t, tp, w, align, 1.0f, 0.0f, false);
    }

    /** True when the line carries Arabic, so it is laid out right to left. */
    static boolean rtl(String s) {
        if (s == null) return true;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 0x0600 && c <= 0x06FF) return true;
            if (c >= 0xFB50 && c <= 0xFEFF) return true;
        }
        return false;
    }

    /** Draws the photo scaled into its box, at the sampling its real size and the box allow, then frees it. */
    /**
     * Four solid segments with their counts printed under them: the same bar as on the screen, on paper.
     * Drawn from the right edge, so it reads in the direction the Arabic page reads.
     */
    private static void drawBar(Canvas cv, int[] v, float y, float width, boolean en) {
        if (v == null || v.length < 4) return;
        int total = v[0] + v[1] + v[2] + v[3];
        if (total <= 0) return;
        int[] cols = {0xFFB3261E, 0xFFB26B00, 0xFF7A6A1E, 0xFF4A6B7C};
        String[] names = {Strings.t("l10n.pdfreport.578fc664c", en), Strings.t("l10n.pdfreport.ee77c6c70", en), Strings.t("l10n.pdfreport.c78e43427", en), Strings.t("l10n.pdfreport.8fca520bb", en)};
        float x = width + M;
        Paint p = new Paint();
        for (int i = 0; i < 4; i++) {
            if (v[i] == 0) continue;
            float w = width * v[i] / (float) total;
            p.setColor(cols[i]);
            cv.drawRect(x - w, y, x, y + 10f, p);
            x -= w;
        }
        TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        tp.setTextSize(9f);
        tp.setColor(0xFF5F6A67);
        // each label centred under its own segment, not parked on a boundary
        float rx = width + M;
        for (int i = 0; i < 4; i++) {
            if (v[i] == 0) continue;
            float w = width * v[i] / (float) total;
            String label = names[i] + " " + Report.num(v[i], en);
            float lw = tp.measureText(label);
            float cx = rx - w / 2f;
            cv.drawText(label, Math.max(M, Math.min(width + M - lw, cx - lw / 2f)), y + 22f, tp);
            rx -= w;
        }
    }

    private static void drawPhoto(Canvas cv, File f, float y) {
        Bitmap bm = bitmap(f);
        if (bm == null) return;
        float bw = bm.getWidth(), bh = bm.getHeight();
        float k = Math.min(CONTENT_W / bw, PHOTO_MAX_H / bh);
        float dw = bw * k, dh = bh * k;
        Paint p = new Paint(Paint.FILTER_BITMAP_FLAG);
        cv.drawBitmap(bm, null, new android.graphics.RectF(W - M - dw, y, W - M, y + dh), p);
        bm.recycle();
    }

    /**
     * The sample size follows the picture's real dimensions and the box it lands in: a 12 megapixel
     * photo and a 400 pixel one end up the same size on the page, and the big one is never decoded
     * at full size just to be thrown away.
     */
    static Bitmap bitmap(File f) {
        try {
            if (f == null || !f.exists() || f.length() == 0) return null;
            BitmapFactory.Options probe = new BitmapFactory.Options();
            probe.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(f.getAbsolutePath(), probe);
            int sample = sampleFor(probe.outWidth, probe.outHeight,
                    (int) Math.ceil(CONTENT_W * 2), (int) Math.ceil(PHOTO_MAX_H * 2));
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inSampleSize = sample;
            return BitmapFactory.decodeFile(f.getAbsolutePath(), o);
        } catch (Throwable t) {
            return null;
        }
    }

    /** The largest power of two that still leaves at least the target pixels on the long edge. */
    static int sampleFor(int w, int h, int targetW, int targetH) {
        if (w <= 0 || h <= 0 || targetW <= 0 || targetH <= 0) return 1;
        int sample = 1;
        while (w / (sample * 2) >= targetW || h / (sample * 2) >= targetH) {
            sample *= 2;
            if (sample > 16) break;
        }
        return sample;
    }

    /** Reads the file back and checks it is a whole PDF with at least one page before offering it. */
    public static boolean looksValid(File f) {
        try {
            if (f == null || !f.exists() || f.length() < PdfCheck.MIN_BYTES) return false;
            long len = f.length();
            if (len > 32L * 1024 * 1024) return false;
            byte[] b = new byte[(int) len];
            java.io.FileInputStream in = new java.io.FileInputStream(f);
            int n = 0;
            while (n < b.length) {
                int r = in.read(b, n, b.length - n);
                if (r < 0) break;
                n += r;
            }
            in.close();
            if (n != b.length) return false;
            return PdfCheck.valid(b);
        } catch (Throwable t) {
            return false;
        }
    }

    /** Writes, checks, then hands the file to the share sheet. */
    public static void share(Activity a, String name, String subject, Report.Meta meta,
                             ArrayList<String> areaLines, ArrayList<Model.Row> findings,
                             ArrayList<Model.Row> naRows, State s) {
        File f = write(a, name, meta, areaLines, findings, naRows, s);
        if (f == null || !looksValid(f)) {
            Toast.makeText(a, Strings.t("l10n.pdfreport.a5871289d"), Toast.LENGTH_LONG).show();
            return;
        }
        Uri uri = null;
        try {
            uri = Photos.exportUri(name);
        } catch (Throwable t) {
            uri = null;
        }
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("application/pdf");
        i.putExtra(Intent.EXTRA_SUBJECT, subject);
        if (uri != null) {
            i.putExtra(Intent.EXTRA_STREAM, uri);
            i.setClipData(ClipData.newUri(a.getContentResolver(), name, uri));
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }
        try {
            a.startActivity(Intent.createChooser(i, Strings.t("l10n.pdfreport.0d99375ee")));
        } catch (Throwable t) {
            Toast.makeText(a, Strings.t("l10n.pdfreport.76d8e31c5"), Toast.LENGTH_LONG).show();
        }
    }
}
