package com.gkll44.vibration;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.widget.CompoundButton;
import android.widget.Toast;
import android.widget.ToggleButton;

public class MainActivity extends Activity {

    private Vibrator vibrator;
    private ToggleButton toggleButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        vibrator = getVibrator();

        toggleButton = findViewById(R.id.toggleButton);
        toggleButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
				@Override
				public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
					if (isChecked) {
						startVibration();
					} else {
						stopVibration();
					}
				}
			});
    }

    private Vibrator getVibrator() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager manager =
				(VibratorManager) getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            return manager != null ? manager.getDefaultVibrator() : null;
        } else {
            return (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        }
    }

    private void startVibration() {
        if (vibrator == null || !vibrator.hasVibrator()) {
            Toast.makeText(this, "该设备不支持震动！", Toast.LENGTH_SHORT).show();
            toggleButton.setChecked(false);
            return;
        }

        long[] pattern = {0, 10000, 0}; // 改成了无间隔版。

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0));
        } else {
            vibrator.vibrate(pattern, 0);
        }
    }

    private void stopVibration() {
        if (vibrator != null) {
            vibrator.cancel();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (toggleButton != null && toggleButton.isChecked()) {
            toggleButton.setChecked(false);
        }
        stopVibration();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopVibration();
        vibrator = null;
    }
}
