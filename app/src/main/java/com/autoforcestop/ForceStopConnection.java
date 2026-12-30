package com.autoforcestop;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.util.Log;
import android.content.pm.PackageManager;

import rikka.shizuku.Shizuku;

public final class ForceStopConnection {

    public enum ConnectionState {
        DISCONNECTED,
        CONNECTING,
        CONNECTED,
        ERROR
    }

    private ConnectionState connectionState =
            ConnectionState.DISCONNECTED;

    public ConnectionState getConnectionState() {
        return connectionState;
    }

    private void setConnectionState(ConnectionState state) {
        Log.d("AutoForceStop",
                "Connection state: "
                + connectionState + " -> " + state);

        connectionState = state;
        notifyConnectionChanged();
    }

    private IForceStopService service;

    private Runnable connectionListener;

    public void setConnectionListener(Runnable listener) {
        connectionListener = listener;
    }

    private void notifyConnectionChanged() {
        if (connectionListener != null) {
            connectionListener.run();
        }
    }



    private final Shizuku.UserServiceArgs args;

    public ForceStopConnection(Context context) {
        args = new Shizuku.UserServiceArgs(
                new ComponentName(
                        context,
                        ForceStopService.class))
                .daemon(false)
                .processNameSuffix("force_stop")
                .version(3);
    }

    private final ServiceConnection connection =
            new ServiceConnection() {

        @Override
        public void onServiceConnected(
                ComponentName name, IBinder binder) {

            service = IForceStopService.Stub.asInterface(binder);
            setConnectionState(isConnected()
                    ? ConnectionState.CONNECTED
                    : ConnectionState.ERROR);
        }

        @Override
        public void onServiceDisconnected(
                ComponentName name) {

            service = null;
            setConnectionState(ConnectionState.DISCONNECTED);
        }
    };

    public void connect() {
        if (Shizuku.pingBinder()
                && Shizuku.checkSelfPermission()
                == PackageManager.PERMISSION_GRANTED) {

            Shizuku.bindUserService(args, connection);
        }
    }

    public boolean isConnected() {
        return service != null
                && service.asBinder().pingBinder();
    }

    public int getServiceUid() {
        if (!isConnected()) {
            return -1;
        }

        try {
            return service.getServiceUid();
        } catch (Exception e) {
            Log.e("AutoForceStop",
                    "Failed to read service UID", e);
            return -1;
        }
    }

    public boolean hasForceStopPermission() {
        if (!isConnected()) {
            return false;
        }

        try {
            return service.hasForceStopPermission();
        } catch (Exception e) {
            Log.e("AutoForceStop",
                    "Permission verification failed", e);
            return false;
        }
    }

    public boolean forceStopPackage(String packageName) {
        if (!isConnected()) {
            return false;
        }

        if (packageName == null || packageName.trim().isEmpty()) {
            return false;
        }

        try {
            return service.forceStopPackage(packageName);
        } catch (Exception e) {
            return false;
        }
    }
}
