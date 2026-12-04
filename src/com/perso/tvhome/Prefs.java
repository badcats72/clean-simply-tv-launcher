package com.perso.tvhome;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Réglages faits depuis l'écran Personnaliser (enregistrés sur la TV).
 * Valeurs de départ : config.properties.
 */
final class Prefs {

    static final int MAX_TILES = 7;
    static final String[] LANGUAGES = {"system", "en", "fr", "de", "es", "pt", "it", "nl", "pl"};

    private static final String FILE = "custom";

    private Prefs() {
    }

    /** Une tuile de l'accueil : son type et, pour une entrée HDMI, l'id de l'entrée. */
    static final class Tile {
        final TileType type;
        String input;

        Tile(TileType type, String input) {
            this.type = type;
            this.input = input;
        }
    }

    private static SharedPreferences sp(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    /** Change à chaque modification : l'accueil se reconstruit s'il a changé. */
    static long stamp(Context ctx) {
        return sp(ctx).getLong("stamp", 0);
    }

    private static void touch(SharedPreferences.Editor e) {
        e.putLong("stamp", System.currentTimeMillis()).apply();
    }

    // --- Tuiles : "ps5|<id entrée>;pc|<id entrée>;smarttube;sources;settings"

    static List<Tile> tiles(Context ctx) {
        String saved = sp(ctx).getString("tiles", null);
        List<Tile> list = new ArrayList<>();
        if (saved != null) {
            for (String part : saved.split(";")) {
                String[] p = part.split("\\|", 2);
                TileType t = TileType.get(p[0]);
                if (t != null) list.add(new Tile(t, p.length > 1 ? p[1] : null));
            }
            return arrange(list);
        }
        for (String id : Config.get(ctx, "tiles", "ps5,pc,smarttube,sources,settings").split(",")) {
            TileType t = TileType.get(id.trim());
            if (t == null) continue;
            String input = null;
            if (t.kind == TileType.HDMI) {
                input = Config.get(ctx, "tile." + t.id + ".input", null);
                // Anciennes clés (console.input / pc.input)
                if (input == null) input = Config.get(ctx, t.id.equals("pc") ? "pc.input" : "console.input", null);
            }
            list.add(new Tile(t, input));
        }
        return arrange(list);
    }

    /** Tuiles toujours présentes, en dernier : Sources puis Paramètres (« Droite » sur Paramètres ouvre Personnaliser). */
    static boolean isFixed(TileType t) {
        return t.id.equals("sources") || t.id.equals("settings");
    }

    /**
     * Ordre imposé : entrées HDMI par numéro de port (HDMI 1, 2, 3…, sans port en dernier),
     * puis applis dans l'ordre du catalogue (YouTube, Twitch, autres vidéo…), TV, Sources, Paramètres.
     */
    static List<Tile> arrange(List<Tile> list) {
        List<Tile> out = new ArrayList<>();
        for (Tile t : list) {
            if (!isFixed(t.type) && !containsType(out, t.type)) out.add(t);
        }
        final List<TileType> catalogue = TileType.all();
        java.util.Collections.sort(out, (a, b) -> {
            int ra = rank(a.type), rb = rank(b.type);
            if (ra != rb) return ra - rb;
            if (a.type.kind == TileType.HDMI) {
                if (a.input == null || b.input == null) return a.input == null ? (b.input == null ? 0 : 1) : -1;
                if (a.input.length() != b.input.length()) return a.input.length() - b.input.length();
                int c = a.input.compareTo(b.input);
                if (c != 0) return c;
            }
            return catalogue.indexOf(a.type) - catalogue.indexOf(b.type);
        });
        out.add(new Tile(TileType.get("sources"), null));
        out.add(new Tile(TileType.get("settings"), null));
        return out;
    }

    private static int rank(TileType t) {
        if (t.kind == TileType.HDMI) return 0;
        if (t.kind == TileType.APP) return 1;
        return 2;   // TV
    }

    private static boolean containsType(List<Tile> list, TileType type) {
        for (Tile t : list) if (t.type == type) return true;
        return false;
    }

    static void saveTiles(Context ctx, List<Tile> list) {
        StringBuilder sb = new StringBuilder();
        for (Tile t : list) {
            if (sb.length() > 0) sb.append(';');
            sb.append(t.type.id);
            if (t.input != null) sb.append('|').append(t.input);
        }
        touch(sp(ctx).edit().putString("tiles", sb.toString()));
    }

    // --- Langue

    static String language(Context ctx) {
        return sp(ctx).getString("language", Config.get(ctx, "language", "system"));
    }

    static void setLanguage(Context ctx, String code) {
        touch(sp(ctx).edit().putString("language", code));
    }

    /** Applique la langue choisie à une activité / un service (attachBaseContext). */
    static Context wrap(Context base) {
        String code = language(base);
        if (code.equals("system")) {
            // Retour à la langue de la TV : la date (TextClock) suit la locale par défaut
            Locale.setDefault(android.content.res.Resources.getSystem().getConfiguration().getLocales().get(0));
            return base;
        }
        Locale locale = new Locale(code);
        Locale.setDefault(locale);
        Configuration cfg = new Configuration(base.getResources().getConfiguration());
        cfg.setLocale(locale);
        return base.createConfigurationContext(cfg);
    }

    // --- Sons de navigation

    static boolean soundsOn(Context ctx) {
        return sp(ctx).getBoolean("sounds_on", true);
    }

    static void setSoundsOn(Context ctx, boolean on) {
        touch(sp(ctx).edit().putBoolean("sounds_on", on));
    }

    // --- Météo

    static boolean weatherOn(Context ctx) {
        return sp(ctx).getBoolean("weather_on", true);
    }

    static void setWeatherOn(Context ctx, boolean on) {
        touch(sp(ctx).edit().putBoolean("weather_on", on));
    }

    static String city(Context ctx) {
        return sp(ctx).getString("city", Config.get(ctx, "weather.city", "Paris"));
    }

    static double latitude(Context ctx) {
        String v = sp(ctx).getString("lat", null);
        return v != null ? Double.parseDouble(v) : Config.getDouble(ctx, "weather.latitude", 48.8566);
    }

    static double longitude(Context ctx) {
        String v = sp(ctx).getString("lon", null);
        return v != null ? Double.parseDouble(v) : Config.getDouble(ctx, "weather.longitude", 2.3522);
    }

    static void setCity(Context ctx, String name, double lat, double lon) {
        touch(sp(ctx).edit().putString("city", name)
                .putString("lat", String.valueOf(lat)).putString("lon", String.valueOf(lon)));
        // La météo en cache était celle de l'ancienne ville
        ctx.getApplicationContext().getSharedPreferences("home", Context.MODE_PRIVATE)
                .edit().remove("weather").apply();
    }
}
