package com.onebalancepay.plugins.weightscale;

import android.bluetooth.BluetoothAdapter;
import android.util.Log;

import androidx.annotation.NonNull;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.starmicronics.starmgsio.ConnectionInfo;
import com.starmicronics.starmgsio.StarDeviceManager;
import com.starmicronics.starmgsio.StarDeviceManagerCallback;

import java.util.ArrayList;
import java.util.List;

@CapacitorPlugin(
        name = "SMicWeightScale"
)
public class SMicWeightScalePlugin extends Plugin {

    private static final String TAG = "SMicWeightScale";

    private StarDeviceManager starDeviceManager;
    @Override
    public void load() {
        super.load();
        Log.d("SMicWeightScale", "PLUGIN LOADED 🚀");
    }
    private final List<JSObject> devices = new ArrayList<>();

    /**
     * Send debug log to Logcat + JavaScript
     */
    private void sendLog(String message) {
        Log.d(TAG, message);

        JSObject log = new JSObject();
        log.put("message", message);

        notifyListeners("debug", log);
    }

    /**
     * Send error log to Logcat + JavaScript
     */
    private void sendError(String message, Exception e) {
        Log.e(TAG, message, e);

        JSObject error = new JSObject();
        error.put("message", message);
        error.put("error", e != null ? e.getMessage() : "");

        notifyListeners("debug", error);
    }

    /**
     * Prevent duplicate devices
     */
    private boolean containsDevice(String identifier) {

        for (JSObject device : devices) {
            if (identifier.equals(device.getString("identifier"))) {
                return true;
            }
        }

        return false;
    }

    @PluginMethod
    public void discover(PluginCall call) {

        sendLog("Starting scale discovery...");

        if (!hasBluetoothPermissions()) {
            sendLog("Bluetooth permission missing.");
            requestPermissionForAlias("bluetooth", call, "permissionCallback");
            return;
        }

        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();

        if (adapter == null) {
            sendLog("Bluetooth adapter not found.");
            call.reject("Bluetooth not available");
            return;
        }

        if (!adapter.isEnabled()) {
            sendLog("Bluetooth is OFF.");
            call.reject("Bluetooth not available or OFF");
            return;
        }

        // Stop previous scan
        if (starDeviceManager != null) {
            sendLog("Stopping previous scan...");
            starDeviceManager.stopScan();
            starDeviceManager = null;
        }

        devices.clear();

        try {

            sendLog("Creating StarDeviceManager...");

            starDeviceManager = new StarDeviceManager(
                    getContext(),
                    StarDeviceManager.InterfaceType.All
            );

            sendLog("StarDeviceManager created.");

            starDeviceManager.scanForScales(new StarDeviceManagerCallback() {

                @Override
                public void onDiscoverScale(@NonNull ConnectionInfo connectionInfo) {

                    try {

                        if (containsDevice(connectionInfo.getIdentifier())) {
                            sendLog("Duplicate ignored: " + connectionInfo.getIdentifier());
                            return;
                        }

                        JSObject device = new JSObject();

                        device.put("name", connectionInfo.getDeviceName());
                        device.put("identifier", connectionInfo.getIdentifier());
                        device.put("interface", connectionInfo.getInterfaceType().name());
                        device.put("scaleType", connectionInfo.getScaleType().name());

                        devices.add(device);

                        sendLog(
                                "Scale Found -> "
                                        + connectionInfo.getDeviceName()
                                        + " | "
                                        + connectionInfo.getIdentifier()
                        );

                        notifyListeners("deviceFound", device);

                    } catch (Exception e) {
                        sendError("Error while processing discovered scale.", e);
                    }
                }
            });

            sendLog("Scanning started.");

            JSObject ret = new JSObject();
            ret.put("message", "Discovery started");

            call.resolve(ret);

        } catch (Exception e) {
            sendError("Discovery failed.", e);
            call.reject("Discovery failed: " + e.getMessage(), e);
        }
    }

    @PluginMethod
    public void stopDiscovery(PluginCall call) {

        sendLog("Stopping discovery...");

        try {

            if (starDeviceManager != null) {
                starDeviceManager.stopScan();
                sendLog("Discovery stopped.");
            }

            JSObject ret = new JSObject();
            ret.put("devices", devices);
            ret.put("count", devices.size());

            sendLog("Total devices found: " + devices.size());

            call.resolve(ret);

        } catch (Exception e) {
            sendError("Failed to stop discovery.", e);
            call.reject("Failed to stop discovery", e);
        }
    }
}