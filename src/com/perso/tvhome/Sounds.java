package com.perso.tvhome;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.SystemClock;
import android.view.KeyEvent;

/** Sons de navigation (courts WAV chargés une fois en mémoire : lecture immédiate). */
final class Sounds {

    private static SoundPool pool;
    private static int navigation, back, validation;
    private static long lastArrowKey;

    private Sounds() {
    }

    static void init(Context ctx) {
        if (pool != null) return;
        Context app = ctx.getApplicationContext();
        pool = new SoundPool.Builder()
                .setMaxStreams(2)
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build())
                .build();
        navigation = pool.load(app, R.raw.audio_navigation, 1);
        back = pool.load(app, R.raw.audio_retour, 1);
        validation = pool.load(app, R.raw.audio_validation, 1);
    }

    /** À appeler pour chaque touche : distingue un déplacement voulu d'un focus posé par le code. */
    static void key(KeyEvent e) {
        if (e.getAction() != KeyEvent.ACTION_DOWN) return;
        switch (e.getKeyCode()) {
            case KeyEvent.KEYCODE_DPAD_UP:
            case KeyEvent.KEYCODE_DPAD_DOWN:
            case KeyEvent.KEYCODE_DPAD_LEFT:
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                lastArrowKey = SystemClock.uptimeMillis();
        }
    }

    /** Une tuile / une ligne vient de prendre le focus. */
    static void navigation(Context ctx) {
        if (SystemClock.uptimeMillis() - lastArrowKey < 400) play(ctx, navigation);
    }

    static void back(Context ctx) {
        play(ctx, back);
    }

    static void validation(Context ctx) {
        play(ctx, validation);
    }

    private static void play(Context ctx, int id) {
        if (pool == null || !Prefs.soundsOn(ctx)) return;
        pool.play(id, 1f, 1f, 1, 0, 1f);
    }
}
