package com.hassan.jawla;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** A reboot drops the alarm, so the switch puts it back without opening the app. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        if (Reminders.on(c)) Reminders.schedule(c);
    }
}
