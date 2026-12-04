package com.perso.tvhome;

import android.content.Context;

import java.io.InputStream;
import java.util.Properties;

/** Réglages de la TV, lus dans assets/config.properties (copié depuis config.properties à la compilation). */
final class Config {

    private static Properties props;

    private Config() {
    }

    static synchronized String get(Context ctx, String key, String def) {
        if (props == null) {
            props = new Properties();
            try (InputStream in = ctx.getApplicationContext().getAssets().open("config.properties")) {
                props.load(new java.io.InputStreamReader(in, "UTF-8"));
            } catch (Exception ignored) {
                // Pas de fichier : valeurs par défaut
            }
        }
        String v = props.getProperty(key);
        return v == null || v.trim().isEmpty() ? def : v.trim();
    }

    static double getDouble(Context ctx, String key, double def) {
        try {
            return Double.parseDouble(get(ctx, key, String.valueOf(def)));
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
