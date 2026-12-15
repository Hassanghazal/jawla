package com.hassan.jawla;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;

/** One message out of an item: its photo, its clause and its note, through the Android share sheet. */
public final class Share {

    private Share() { }

    public static String text(Content.Item item, String areaName, String sev, String note) {
        StringBuilder sb = new StringBuilder();
        if (areaName != null && areaName.length() > 0) sb.append(areaName).append('\n');
        if (item != null) {
            sb.append(item.displayText());
            if (item.ref != null && item.ref.length() > 0) sb.append('\n').append(item.ref);
        }
        if (sev != null && sev.length() > 0) sb.append('\n').append(Ui.sevAr(sev));
        if (note != null && note.length() > 0) sb.append('\n').append(note);
        return sb.toString();
    }

    /**
     * Sends what the item has: the photo as an attachment when there is one, the clause and the note
     * as the message. No photo, no attachment: the text still goes, and nothing is invented.
     */
    public static void item(Activity a, Content.Item item, String areaName, String sev, String note, String photo) {
        String body = text(item, areaName, sev, note);
        Intent send;
        if (photo != null && photo.length() > 0) {
            Uri uri = Photos.uriFor(photo);
            send = new Intent(Intent.ACTION_SEND);
            send.setType("image/jpeg");
            send.putExtra(Intent.EXTRA_STREAM, uri);
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } else {
            send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
        }
        send.putExtra(Intent.EXTRA_SUBJECT, item == null ? Strings.t("share.subject") : item.id);
        send.putExtra(Intent.EXTRA_TEXT, body);
        a.startActivity(Intent.createChooser(send, Strings.t("share.title")));
    }
}
