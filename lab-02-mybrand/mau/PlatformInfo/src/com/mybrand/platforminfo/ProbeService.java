package com.mybrand.platforminfo;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.os.Process;
import android.util.Log;

public class ProbeService extends Service {
    private final IProbe.Stub probe = new IProbe.Stub() {
        @Override public int serverPid() {
            Log.i("MyBrandProbe", "server=" + Process.myPid() + " tid=" + Process.myTid()
                    + " caller=" + Binder.getCallingPid() + " uid=" + Binder.getCallingUid());
            return Process.myPid();
        }
    };

    @Override public IBinder onBind(Intent intent) {
        return probe;
    }
}
