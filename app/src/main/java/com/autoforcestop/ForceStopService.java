package com.autoforcestop;

import android.app.ActivityManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Process;
import android.util.Log;
import java.lang.reflect.Method;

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

    @Override
    public boolean forceStopPackage(String packageName) {

        if (packageName == null || packageName.trim().isEmpty()) {
            return false;
        }

        if (!hasForceStopPermission()) {
            return false;
        }

        try {
            ActivityManager am = (ActivityManager)
                    context.getSystemService(Context.ACTIVITY_SERVICE);

            Method method = ActivityManager.class.getMethod(
                    "forceStopPackage", String.class
            );

            method.invoke(am, packageName);

            return true;

        } catch (Exception e) {
            Log.e("AutoForceStop", "Force Stop failed", e);
            return false;
        }
    }
}
