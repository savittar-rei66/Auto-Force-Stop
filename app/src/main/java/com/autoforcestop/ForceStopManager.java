package com.autoforcestop;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;

public final class ForceStopManager {

    private ForceStopManager() {
    }

    public static void openAppSettings(
            Context context, String packageName) {

        Intent intent = new Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS);

        intent.setData(
                Uri.fromParts("package", packageName, null));

        context.startActivity(intent);
    }
}
