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
    private String lastApp;

    private final Runnable monitorTask = new Runnable() {

        @Override
        public void run() {

            if (!UsageAccessManager.hasPermission(
                    AutoStopService.this)) {
                stopSelf();
                return;
            }

            String currentApp = appMonitor.getForegroundApp();

            if (currentApp != null
                    && !currentApp.equals(lastApp)) {

                Log.d("AutoForceStop",
                        "App anterior: " + lastApp
                        + " | App retomado: " + currentApp);

                lastApp = currentApp;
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
        handler.post(monitorTask);

        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(monitorTask);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
