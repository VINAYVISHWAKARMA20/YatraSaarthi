package com.sih.touristsafety.util;

import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Handler;
import android.os.Looper;

public class SirenSoundManager {

    private static ToneGenerator toneGenerator;

    public static synchronized void playEmergencySiren() {
        try {
            if (toneGenerator != null) {
                toneGenerator.release();
                toneGenerator = null;
            }
            toneGenerator = new ToneGenerator(AudioManager.STREAM_ALARM, 100);
            // Play loud emergency ringback siren tone
            toneGenerator.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 2500);

            // Schedule second siren tone pulse for realistic alert sound
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                try {
                    if (toneGenerator != null) {
                        toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 2500);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }, 2700);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static synchronized void stopSiren() {
        try {
            if (toneGenerator != null) {
                toneGenerator.stopTone();
                toneGenerator.release();
                toneGenerator = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
