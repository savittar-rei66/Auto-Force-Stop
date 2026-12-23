package com.autoforcestop;

import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodInfo;
import java.util.List;

public final class AppProtection {

    private AppProtection() {}

    public static boolean isProtected(
            Context context, String pkg) {

        if (pkg == null || pkg.isEmpty()
                || pkg.equals(context.getPackageName())
                || pkg.equals("moe.shizuku.privileged.api")) {
            return true;
        }

        try {

            PackageManager pm = context.getPackageManager();

            ApplicationInfo info =
                    pm.getApplicationInfo(pkg, 0);

            if ((info.flags & ApplicationInfo.FLAG_SYSTEM) != 0
                    || (info.flags
                    & ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0) {
                return true;
            }

            Intent home = new Intent(Intent.ACTION_MAIN);
            home.addCategory(Intent.CATEGORY_HOME);

            for (ResolveInfo launcher :
                    pm.queryIntentActivities(home, 0)) {

                if (pkg.equals(
                        launcher.activityInfo.packageName)) {
                    return true;
                }
            }

            InputMethodManager imm =
                    context.getSystemService(
                            InputMethodManager.class);

            if (imm == null) {
                return true;
            }

            for (InputMethodInfo keyboard :
                    imm.getInputMethodList()) {

                if (pkg.equals(keyboard.getPackageName())) {
                    return true;
                }
            }

            android.view.accessibility.AccessibilityManager am =
                    context.getSystemService(
                        android.view.accessibility.AccessibilityManager.class);

            if (am == null) {
                return true;
            }

            for (android.accessibilityservice.AccessibilityServiceInfo service :
                    am.getInstalledAccessibilityServiceList()) {

                if (service.getResolveInfo() == null
                        || service.getResolveInfo().serviceInfo == null) {
                    return true;
                }

                if (pkg.equals(
                        service.getResolveInfo().serviceInfo.packageName)) {
                    return true;
                }
            }

            DevicePolicyManager dpm =
                    context.getSystemService(
                            DevicePolicyManager.class);

            if (dpm == null) {
                return true;
            }

            List<ComponentName> admins =
                    dpm.getActiveAdmins();

            if (admins != null) {
                for (ComponentName admin : admins) {
                    if (pkg.equals(admin.getPackageName())) {
                        return true;
                    }
                }
            }

            return false;

        } catch (Exception e) {
            return true;
        }
    }
}
