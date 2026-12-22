package com.autoforcestop;

import android.os.Process;

public class ForceStopService extends IForceStopService.Stub {

    public ForceStopService() {
    }

    @Override
    public int getServiceUid() {
        return Process.myUid();
    }
}
