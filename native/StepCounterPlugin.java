package org.previfor.hidrafor;

import android.Manifest;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

import com.getcapacitor.JSObject;
import com.getcapacitor.PermissionState;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import com.getcapacitor.annotation.PermissionCallback;

/**
 * Contador de pasos por hardware (TYPE_STEP_COUNTER).
 * El sensor acumula pasos a nivel de sistema operativo desde el arranque
 * del teléfono, con la app en segundo plano y sin gasto de batería.
 * La app lee el total acumulado y calcula la diferencia con la línea base
 * de la intervención.
 */
@CapacitorPlugin(
    name = "StepCounter",
    permissions = {
        @Permission(strings = { Manifest.permission.ACTIVITY_RECOGNITION }, alias = "activity")
    }
)
public class StepCounterPlugin extends Plugin implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor stepSensor;
    private float ultimoValor = -1f;
    private boolean escuchando = false;

    @Override
    public void load() {
        sensorManager = (SensorManager) getContext().getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
        }
    }

    @PluginMethod
    public void start(PluginCall call) {
        if (stepSensor == null) {
            call.reject("SIN_SENSOR");
            return;
        }
        if (getPermissionState("activity") != PermissionState.GRANTED) {
            requestPermissionForAlias("activity", call, "permisoCallback");
            return;
        }
        empezar(call);
    }

    @PermissionCallback
    private void permisoCallback(PluginCall call) {
        if (getPermissionState("activity") == PermissionState.GRANTED) {
            empezar(call);
        } else {
            call.reject("PERMISO_DENEGADO");
        }
    }

    private void empezar(PluginCall call) {
        if (!escuchando) {
            sensorManager.registerListener(this, stepSensor, SensorManager.SENSOR_DELAY_NORMAL);
            escuchando = true;
        }
        JSObject r = new JSObject();
        r.put("ok", true);
        call.resolve(r);
    }

    @PluginMethod
    public void getCount(PluginCall call) {
        JSObject r = new JSObject();
        r.put("count", (double) ultimoValor);
        call.resolve(r);
    }

    @PluginMethod
    public void stop(PluginCall call) {
        if (sensorManager != null && escuchando) {
            sensorManager.unregisterListener(this);
            escuchando = false;
        }
        call.resolve();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
            ultimoValor = event.values[0];
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { }
}
