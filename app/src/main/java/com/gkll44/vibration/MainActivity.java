package com.gkll44.vibration;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.SeekBar;
import android.widget.Toast;
import android.widget.ToggleButton;

public class MainActivity extends Activity {

    private Vibrator vibrator;
    private ToggleButton toggleButton;
    private SeekBar amplitudeBar;
    private boolean supportsAmplitude = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        vibrator = getVibrator();
        toggleButton = findViewById(R.id.toggleButton);
        amplitudeBar = findViewById(R.id.amplitude);

        // 检查设备是否支持振幅控制
        supportsAmplitude = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
            && vibrator != null
            && vibrator.hasAmplitudeControl();

        // 不支持就隐藏 SeekBar
        if (supportsAmplitude) {
            amplitudeBar.setVisibility(View.VISIBLE);
            amplitudeBar.setMax(254);// 改一下 SeekBar 的最大值
            amplitudeBar.setProgress(127);
        } else {
            amplitudeBar.setVisibility(View.GONE);
        }

        // 拖动实时调整
        amplitudeBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser && toggleButton.isChecked() && supportsAmplitude) {
                        startVibration();
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {}
            });

        toggleButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    if (isChecked) startVibration();
                    else stopVibration();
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

        long[] pattern = {0, 60000, 0}; // 改成持续一分钟，额

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (supportsAmplitude) {
                int amp = 1 + amplitudeBar.getProgress();
                int[] amplitudes = {0, amp, 0};
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, amplitudes, 0));
            } else {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0));
            }
        } else {
            vibrator.vibrate(pattern, 0);
        }
    }

    private void stopVibration() {
        if (vibrator != null) vibrator.cancel();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (toggleButton != null && toggleButton.isChecked()) toggleButton.setChecked(false);
        stopVibration();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopVibration();
        vibrator = null;
    }
}
