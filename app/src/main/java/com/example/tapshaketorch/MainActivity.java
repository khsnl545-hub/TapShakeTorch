package com.example.tapshaketorch;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraManager;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity implements SensorEventListener {
    private static final int CAMERA_PERMISSION_REQUEST = 41;
    private static final float SHAKE_THRESHOLD = 12.5f;
    private static final long SHAKE_COOLDOWN_MS = 900L;

    private CameraManager cameraManager;
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private String cameraId;
    private boolean torchOn = false;
    private boolean permissionRequested = false;
    private long lastShakeTime = 0L;
    private TextView statusText;
    private Button toggleButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        cameraManager = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }

        buildScreen();
        findFlashCamera();

        if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            updateStatus("Ready — tap or shake to toggle");
        } else {
            requestCameraPermission();
        }

        if (accelerometer == null) {
            Toast.makeText(this, "This phone has no accelerometer; tap control still works.", Toast.LENGTH_LONG).show();
        }
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(28), dp(28), dp(28), dp(28));
        root.setBackgroundColor(0xFF101820);

        TextView title = new TextView(this);
        title.setText("TAP • SHAKE • TORCH");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, dp(18));
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        statusText = new TextView(this);
        statusText.setTextColor(0xFFB8C7D9);
        statusText.setTextSize(16);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 0, 0, dp(28));
        root.addView(statusText, new LinearLayout.LayoutParams(-1, -2));

        toggleButton = new Button(this);
        toggleButton.setText("TURN TORCH ON");
        toggleButton.setTextSize(18);
        toggleButton.setAllCaps(false);
        toggleButton.setOnClickListener(v -> toggleTorch());
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(-1, dp(64));
        root.addView(toggleButton, buttonParams);

        TextView hint = new TextView(this);
        hint.setText("Tap the button or give your phone a quick shake.\nShake detection works while this app is open.");
        hint.setTextColor(0xFF91A4B7);
        hint.setTextSize(14);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, dp(26), 0, 0);
        root.addView(hint, new LinearLayout.LayoutParams(-1, -2));

        setContentView(root);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void findFlashCamera() {
        try {
            if (cameraManager == null) return;
            for (String id : cameraManager.getCameraIdList()) {
                android.hardware.camera2.CameraCharacteristics characteristics =
                        cameraManager.getCameraCharacteristics(id);
                Boolean hasFlash = characteristics.get(
                        android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE);
                if (Boolean.TRUE.equals(hasFlash)) {
                    cameraId = id;
                    return;
                }
            }
        } catch (CameraAccessException | SecurityException e) {
            cameraId = null;
        }
    }

    private void requestCameraPermission() {
        if (!permissionRequested) {
            permissionRequested = true;
            requestPermissions(new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_REQUEST);
        }
    }

    private void toggleTorch() {
        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestCameraPermission();
            updateStatus("Camera permission is needed to use the flashlight");
            return;
        }
        if (cameraId == null) findFlashCamera();
        if (cameraId == null) {
            updateStatus("No flashlight found on this device");
            return;
        }
        setTorch(!torchOn);
    }

    private void setTorch(boolean enabled) {
        try {
            cameraManager.setTorchMode(cameraId, enabled);
            torchOn = enabled;
            updateStatus(enabled ? "TORCH IS ON" : "TORCH IS OFF");
        } catch (CameraAccessException | SecurityException | IllegalArgumentException e) {
            torchOn = false;
            updateStatus("Could not control flashlight. Close other camera apps and try again.");
        }
    }

    private void updateStatus(String message) {
        if (statusText != null) statusText.setText(message);
        if (toggleButton != null) toggleButton.setText(torchOn ? "TURN TORCH OFF" : "TURN TORCH ON");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorManager != null && accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {
        if (sensorManager != null) sensorManager.unregisterListener(this);
        // The shake sensor is intentionally active only while this screen is visible.
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (torchOn && cameraManager != null && cameraId != null) {
            try {
                cameraManager.setTorchMode(cameraId, false);
            } catch (Exception ignored) { }
            torchOn = false;
        }
        super.onDestroy();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_ACCELEROMETER) return;
        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];
        double acceleration = Math.sqrt(x * x + y * y + z * z);
        long now = SystemClock.elapsedRealtime();
        if (Math.abs(acceleration - SensorManager.GRAVITY_EARTH) > SHAKE_THRESHOLD
                && now - lastShakeTime > SHAKE_COOLDOWN_MS) {
            lastShakeTime = now;
            toggleTorch();
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                findFlashCamera();
                updateStatus("Permission granted — tap or shake to toggle");
            } else {
                updateStatus("Camera permission denied. Allow it in Android Settings.");
            }
        }
    }
}
