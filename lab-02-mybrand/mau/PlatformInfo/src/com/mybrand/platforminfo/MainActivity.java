package com.mybrand.platforminfo;

import android.app.Activity;
import android.car.Car;
import android.car.VehiclePropertyIds;
import android.car.hardware.CarPropertyValue;
import android.car.hardware.property.CarPropertyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Process;
import android.os.RemoteException;
import android.os.SystemClock;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private Car car;
    private TextView ipc;
    private TextView vehicle;
    private boolean bound;
    private boolean closed;
    private int generation;

    private final ServiceConnection connection = new ServiceConnection() {
        @Override public void onServiceConnected(ComponentName name, IBinder service) {
            if (closed) return;
            IProbe remote = IProbe.Stub.asInterface(service);
            worker.execute(() -> {
                try {
                    int pid = remote.serverPid();
                    String line = "client=" + Process.myPid() + " tid=" + Process.myTid()
                            + " server=" + pid;
                    Log.i("MyBrandProbe", line);
                    runOnUiThread(() -> ipc.setText(line));
                } catch (RemoteException e) {
                    runOnUiThread(() -> ipc.setText("IPC lost"));
                }
            });
        }

        @Override public void onServiceDisconnected(ComponentName name) {
            ipc.setText("Probe disconnected");
        }
    };

    private TextView row(LinearLayout layout, String text) {
        TextView view = new TextView(this);
        view.setTextSize(22);
        view.setText(text);
        layout.addView(view);
        return view;
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(32, 32, 32, 32);
        scroll.addView(panel);
        row(panel, getString(R.string.dashboard_title));
        row(panel, Build.MODEL + " / Android " + Build.VERSION.RELEASE + " / API "
                + Build.VERSION.SDK_INT + " / uptime " + SystemClock.uptimeMillis() / 1000 + " s");
        ipc = row(panel, "Binding probe...");
        vehicle = row(panel, "Waiting for CarService...");
        setContentView(scroll);

        bound = bindService(new Intent(this, ProbeService.class), connection, BIND_AUTO_CREATE);
        if (!bound) ipc.setText("Cannot bind probe");
        car = Car.createCar(this, null, Car.CAR_WAIT_TIMEOUT_DO_NOT_WAIT, (client, ready) -> {
            if (closed) return;
            int ticket = ++generation;
            if (!ready) {
                vehicle.setText("CarService disconnected");
                return;
            }
            worker.execute(() -> {
                String text = readMake(client);
                runOnUiThread(() -> {
                    if (!closed && ticket == generation) vehicle.setText(text);
                });
            });
        });
        if (car == null) vehicle.setText("CarService unavailable");
    }

    private static String readMake(Car client) {
        try {
            CarPropertyManager manager =
                    (CarPropertyManager) client.getCarManager(Car.PROPERTY_SERVICE);
            int id = VehiclePropertyIds.INFO_MAKE;
            if (manager == null || manager.getCarPropertyConfig(id) == null) {
                return "INFO_MAKE unsupported or inaccessible";
            }
            CarPropertyValue<String> value = manager.getProperty(String.class, id, 0);
            if (value == null || value.getPropertyStatus() != CarPropertyValue.STATUS_AVAILABLE
                    || value.getValue() == null) return "INFO_MAKE unavailable";
            return "INFO_MAKE = " + value.getValue();
        } catch (SecurityException e) {
            return "CAR_INFO permission denied";
        } catch (RuntimeException e) {
            return "INFO_MAKE read failed (" + e.getClass().getSimpleName() + ")";
        }
    }

    @Override protected void onDestroy() {
        closed = true;
        if (bound) unbindService(connection);
        if (car != null) car.disconnect();
        worker.shutdownNow();
        super.onDestroy();
    }
}
