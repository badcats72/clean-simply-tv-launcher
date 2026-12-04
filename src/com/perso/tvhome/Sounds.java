package com.perso.tvhome;

import android.app.Activity;
import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewParent;
import android.widget.ScrollView;

/** Sons de navigation (courts WAV chargés une fois en mémoire : lecture immédiate). */
final class Sounds {

    private static SoundPool pool;
    private static int navigation, back, validation, exit;
    private static long lastArrowKey;
    /** 80 % du volume principal : un peu en dessous du son de la TV. */
    private static final float VOLUME = 0.8f;

    private Sounds() {
    }

    static void init(Context ctx) {
        if (pool != null) return;
        Context app = ctx.getApplicationContext();
        pool = new SoundPool.Builder()
                .setMaxStreams(2)
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)   // suit le volume principal de la TV
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build())
                .build();
        navigation = pool.load(app, R.raw.audio_navigation, 1);
        back = pool.load(app, R.raw.audio_retour, 1);
        validation = pool.load(app, R.raw.audio_validation, 1);
        exit = pool.load(app, R.raw.audio_exit, 1);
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

    /**
     * Flèches : le launcher déplace lui-même le focus, sinon Android joue en plus son propre « tic »
     * de navigation par-dessus le nôtre. Renvoie true si la touche est traitée.
     */
    static boolean move(Activity a, KeyEvent e) {
        if (e.getAction() != KeyEvent.ACTION_DOWN || pool == null || !Prefs.soundsOn(a)) return false;
        int dir;
        switch (e.getKeyCode()) {
            case KeyEvent.KEYCODE_DPAD_UP: dir = View.FOCUS_UP; break;
            case KeyEvent.KEYCODE_DPAD_DOWN: dir = View.FOCUS_DOWN; break;
            case KeyEvent.KEYCODE_DPAD_LEFT: dir = View.FOCUS_LEFT; break;
            case KeyEvent.KEYCODE_DPAD_RIGHT: dir = View.FOCUS_RIGHT; break;
            default: return false;
        }
        View focused = a.getCurrentFocus();
        if (focused == null) return false;
        // Haut / Bas dans une liste qui défile : la ScrollView s'en charge (elle défile aussi), sans son système
        if (dir == View.FOCUS_UP || dir == View.FOCUS_DOWN) {
            for (ViewParent p = focused.getParent(); p instanceof View; p = p.getParent()) {
                if (p instanceof ScrollView) return false;
            }
        }
        View next = focused.focusSearch(dir);
        if (next == null) return false;
        if (next != focused) next.requestFocus(dir);
        return true;
    }

    /** Clic : pas de son système là où on joue déjà le son de validation. */
    static void muteClick(View v) {
        v.setSoundEffectsEnabled(!Prefs.soundsOn(v.getContext()));
    }

    /** Son de navigation tout de suite ; le focus posé juste après (nouvel écran) ne le rejoue pas. */
    static void navigationNow(Context ctx) {
        lastArrowKey = 0;
        play(ctx, navigation);
    }

    static void back(Context ctx) {
        play(ctx, back);
    }

    static void validation(Context ctx) {
        play(ctx, validation);
    }

    /** Ouverture d’une fenêtre (tiroir d’applis, Sources, Personnaliser, boîte de choix) : même son que la validation. */
    static void enter(Context ctx) {
        play(ctx, validation);
    }

    /** Fermeture d’une fenêtre. */
    static void exit(Context ctx) {
        play(ctx, exit);
    }

    private static void play(Context ctx, int id) {
        if (pool == null || !Prefs.soundsOn(ctx)) return;
        pool.play(id, VOLUME, VOLUME, 1, 0, 1f);
    }
}
