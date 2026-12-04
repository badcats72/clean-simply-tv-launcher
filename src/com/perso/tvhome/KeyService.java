package com.perso.tvhome;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.util.Log;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;

/**
 * Détourne les touches d'applis de la télécommande (YouTube, Netflix, Prime Video, Micro…).
 * Un service d'accessibilité reçoit les touches avant le système (touches globales),
 * ce qui permet de les remplacer sans root.
 */
public class KeyService extends AccessibilityService {

    private static final String TAG = "TvHomeKeys";

    @Override
    protected void onServiceConnected() {
        AccessibilityServiceInfo info = getServiceInfo();
        info.flags |= AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS;
        setServiceInfo(info);
        Log.i(TAG, "service connecté, flags=" + info.flags);
    }

    @Override
    protected boolean onKeyEvent(KeyEvent event) {
        int code = event.getKeyCode();
        if (event.getAction() == KeyEvent.ACTION_DOWN && "true".equals(Config.get(this, "debug.keys", "false"))) {
            logKey(event);
        }
        Runnable action = actionFor(code);
        if (action == null) return false;

        // On consomme l'appui et le relâchement, l'action part au premier appui
        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
            action.run();
        }
        return true;
    }

    /** Action associée à la touche dans config.properties (key.<code>=<action>), sinon null. */
    private Runnable actionFor(int code) {
        String action = Config.get(this, "key." + code, null);
        if (action == null) return null;
        return () -> Actions.run(this, action);
    }

    /** Diagnostic : note chaque touche dans Android/data/com.perso.tvhome/files/keys.txt (lisible avec adb). */
    private void logKey(KeyEvent event) {
        try (java.io.FileWriter w = new java.io.FileWriter(new java.io.File(getExternalFilesDir(null), "keys.txt"), true)) {
            w.write(event.getKeyCode() + " " + KeyEvent.keyCodeToString(event.getKeyCode())
                    + " scan=" + event.getScanCode() + "\n");
        } catch (Exception ignored) {
        }
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
    }

    @Override
    public void onInterrupt() {
    }
}
