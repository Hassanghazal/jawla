package com.hassan.jawla;

/**
 * The cheap sanity check the PDF writer runs on its own output before offering it.
 * It is not a parser: it proves the file has a header, at least one page object, a page tree and a
 * closing marker, and that it is big enough to be a real document rather than a stub.
 */
public class PdfCheck {

    /** A one-page A4 report with Arabic text never comes out under this. */
    public static final int MIN_BYTES = 600;

    public static boolean valid(byte[] b) {
        if (b == null || b.length < MIN_BYTES) return false;
        if (!startsWith(b, "%PDF-")) return false;
        if (!hasEof(b)) return false;
        if (pages(b) < 1) return false;
        return hasPageTree(b);
    }

    /** How many "/Type /Page" objects the bytes carry. "/Type /Pages" is the tree, not a page. */
    public static int pages(byte[] b) {
        if (b == null) return 0;
        String s = new String(b, java.nio.charset.Charset.forName("ISO-8859-1"));
        int n = 0, from = 0;
        while (true) {
            int i = s.indexOf("/Type", from);
            if (i < 0) break;
            int j = i + 5;
            // a writer may spell it "/Type /Page" or "/Type/Page"
            while (j < s.length()) {
                char c = s.charAt(j);
                if (c == ' ' || c == '\n' || c == '\r' || c == '\t') j++;
                else break;
            }
            if (j < s.length() && s.charAt(j) == '/') j++;
            if (s.startsWith("Page", j)) {
                int after = j + 4;
                char c = after < s.length() ? s.charAt(after) : ' ';
                if (c != 's') n++;
            }
            from = i + 5;
        }
        return n;
    }

    private static boolean hasPageTree(byte[] b) {
        String s = new String(b, java.nio.charset.Charset.forName("ISO-8859-1"));
        return s.indexOf("/Type /Pages") >= 0 || s.indexOf("/Type/Pages") >= 0;
    }

    private static boolean hasEof(byte[] b) {
        int from = Math.max(0, b.length - 2048);
        for (int i = from; i + 4 < b.length; i++) {
            if (b[i] == '%' && b[i + 1] == '%' && b[i + 2] == 'E' && b[i + 3] == 'O' && b[i + 4] == 'F') return true;
        }
        return false;
    }

    private static boolean startsWith(byte[] b, String s) {
        if (b.length < s.length()) return false;
        for (int i = 0; i < s.length(); i++) {
            if (b[i] != (byte) s.charAt(i)) return false;
        }
        return true;
    }
}
