package com.autoforcestop;

import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import java.util.ArrayList;
import java.util.List;

public final class AppMonitor {

    private final Context context;
    private final UsageStatsManager usageStatsManager;

    public AppMonitor(Context context) {
        this.context = context.getApplicationContext();

        usageStatsManager = (UsageStatsManager)
                context.getSystemService(
                        Context.USAGE_STATS_SERVICE);
    }

    public static final class AppEvent {

        public final String packageName;
        public final int type;
        public final long timestamp;

        public AppEvent(String packageName,
                        int type,
                        long timestamp) {

            this.packageName = packageName;
            this.type = type;
            this.timestamp = timestamp;
        }
    }

    public List<AppEvent> getEvents(long start, long end) {

        List<AppEvent> result = new ArrayList<>();

        if (!UsageAccessManager.hasPermission(context)
                || usageStatsManager == null) {
            return result;
        }

        UsageEvents events =
                usageStatsManager.queryEvents(start, end);

        if (events == null) {
            return result;
        }

        UsageEvents.Event event = new UsageEvents.Event();

        while (events.hasNextEvent()) {

            events.getNextEvent(event);

            int type = event.getEventType();

            if (type == UsageEvents.Event.ACTIVITY_RESUMED
                    || type == UsageEvents.Event.ACTIVITY_PAUSED
                    || type == UsageEvents.Event.ACTIVITY_STOPPED) {

                result.add(new AppEvent(
                        event.getPackageName(),
                        type,
                        event.getTimeStamp()
                ));
            }
        }

        return result;
    }

    public String getForegroundApp() {

        long now = System.currentTimeMillis();

        String foregroundApp = null;

        for (AppEvent event : getEvents(now - 10000, now)) {

            if (event.type == UsageEvents.Event.ACTIVITY_RESUMED) {
                foregroundApp = event.packageName;
            }
        }

        return foregroundApp;
    }
}
