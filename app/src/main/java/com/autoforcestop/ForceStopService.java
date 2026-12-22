package com.autoforcestop;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Process;

public class ForceStopService extends IForceStopService.Stub {

    private final Context context;

    public ForceStopService(Context context) {
        this.context = context;
    }

    @Override
    public int getServiceUid() {
        return Process.myUid();
    }

    @Override
    public boolean hasForceStopPermission() {
        return context.checkPermission(
                "android.permission.FORCE_STOP_PACKAGES",
                Process.myPid(),
                Process.myUid()
        ) == PackageManager.PERMISSION_GRANTED;
    }
}
