package com.autoforcestop;

import android.app.Service;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.IBinder;
import android.util.Log;

public class AutoStopService extends Service {

    private static final String CHANNEL_ID = "auto_stop_monitor";
    private static final int NOTIFICATION_ID = 100;
    private static final long CHECK_INTERVAL = 2000;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private AppMonitor appMonitor;

    private long lastCheck;

    private static final long EXIT_DELAY = 5000;

    private final java.util.Map<String, Long> pendingStops =
            new java.util.HashMap<>();

    private final Runnable monitorTask = new Runnable() {

        @Override
        public void run() {

            if (!UsageAccessManager.hasPermission(
                    AutoStopService.this)) {
                stopSelf();
                return;
            }

            try {
            long now = System.currentTimeMillis();

            if (lastCheck == 0 || now < lastCheck) {
                pendingStops.clear();
                lastCheck = now;
            }

            for (AppMonitor.AppEvent event :
                    appMonitor.getEvents(lastCheck, now)) {

                String action;

                switch (event.type) {

                    case android.app.usage.UsageEvents.Event.ACTIVITY_RESUMED:
                        action = "RESUMED";
                        pendingStops.remove(event.packageName);
                        break;

                    case android.app.usage.UsageEvents.Event.ACTIVITY_PAUSED:
                        action = "PAUSED";
                        break;

                    case android.app.usage.UsageEvents.Event.ACTIVITY_STOPPED:
                        action = "STOPPED";

                        if (getSharedPreferences("settings", MODE_PRIVATE)
                                .getStringSet("selected_apps",
                                    java.util.Collections.emptySet())
                                .contains(event.packageName)) {

                            pendingStops.put(
                                event.packageName,
                                android.os.SystemClock.elapsedRealtime()
                            );
                        }
                        break;

                    default:
                        continue;
                }

                Log.d("AutoForceStop",
                        action + " | " + event.packageName);
            }

            java.util.Iterator<java.util.Map.Entry<String, Long>>
                    iterator = pendingStops.entrySet().iterator();

            while (iterator.hasNext()) {

                java.util.Map.Entry<String, Long> entry =
                        iterator.next();

                if (AppProtection.isProtected(
                        AutoStopService.this, entry.getKey())
                        || !getSharedPreferences("settings", MODE_PRIVATE)
                            .getStringSet("selected_apps",
                                java.util.Collections.emptySet())
                            .contains(entry.getKey())) {

                    iterator.remove();
                    continue;
                }

                if (android.os.SystemClock.elapsedRealtime()
                        - entry.getValue() >= EXIT_DELAY) {

                    Log.d("AutoForceStop",
                            "POSSIBLE_EXIT | " + entry.getKey());


                    getSharedPreferences("diagnostics", MODE_PRIVATE)
                            .edit()
                            .putString("last_exit", entry.getKey())
                            .putLong("last_exit_time",
                                    System.currentTimeMillis())
                            .apply();

                    iterator.remove();
                }
            }

            lastCheck = now;

            } catch (Exception e) {
                pendingStops.clear();
                lastCheck = System.currentTimeMillis();

                Log.e("AutoForceStop",
                        "Monitoramento interrompido", e);

                stopSelf();
                return;
            }

            handler.postDelayed(this, CHECK_INTERVAL);
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();

        appMonitor = new AppMonitor(this);

        if (Build.VERSION.SDK_INT >= 26) {

            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "Monitoramento de aplicativos",
                            NotificationManager.IMPORTANCE_LOW);

            NotificationManager manager =
                    getSystemService(NotificationManager.class);

            manager.createNotificationChannel(channel);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        Notification.Builder builder;

        if (Build.VERSION.SDK_INT >= 26) {
            builder = new Notification.Builder(this, CHANNEL_ID);
        } else {
            builder = new Notification.Builder(this);
        }

        Notification notification = builder
                .setContentTitle("Auto Force Stop")
                .setContentText("Monitoramento em modo de teste")
                .setSmallIcon(android.R.drawable.ic_menu_info_details)
                .setOngoing(true)
                .build();

        startForeground(NOTIFICATION_ID, notification);

        handler.removeCallbacks(monitorTask);
        pendingStops.clear();
        lastCheck = System.currentTimeMillis();
        handler.post(monitorTask);

        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(monitorTask);
        pendingStops.clear();
        lastCheck = 0;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
