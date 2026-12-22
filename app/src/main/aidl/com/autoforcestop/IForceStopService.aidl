package com.autoforcestop;

interface IForceStopService {
    int getServiceUid();
    boolean hasForceStopPermission();
    boolean forceStopPackage(String packageName);
}
