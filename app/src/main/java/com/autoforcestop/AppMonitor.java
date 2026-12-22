package com.autoforcestop;

import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.Context;

public final class AppMonitor {

    private final Context context;
    private final UsageStatsManager usageStatsManager;

    public AppMonitor(Context context) {
        this.context = context.getApplicationContext();

        usageStatsManager = (UsageStatsManager)
                context.getSystemService(
                        Context.USAGE_STATS_SERVICE);
    }

    public String getForegroundApp() {

        if (!UsageAccessManager.hasPermission(context)
                || usageStatsManager == null) {
            return null;
        }

        long now = System.currentTimeMillis();

        UsageEvents events = usageStatsManager.queryEvents(
                now - 10000, now);

        UsageEvents.Event event = new UsageEvents.Event();

        String foregroundApp = null;

        while (events.hasNextEvent()) {

            events.getNextEvent(event);

            if (event.getEventType()
                    == UsageEvents.Event.ACTIVITY_RESUMED) {

                foregroundApp = event.getPackageName();
            }
        }

        return foregroundApp;
    }
}
