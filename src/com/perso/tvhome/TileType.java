package com.perso.tvhome;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Catalogue des tuiles possibles sur l'accueil. */
final class TileType {

    static final int HDMI = 0;     // une entrée HDMI (console, PC, box…) : port choisi par l'utilisateur
    static final int APP = 1;      // une appli installée
    static final int SPECIAL = 2;  // TV, Sources, Paramètres

    final String id;
    final int kind;
    final String name;      // nom affiché (marques : non traduit), null = nameRes
    final int nameRes;
    final int subRes;       // sous-titre (applis / spéciales), 0 = aucun
    final int art;          // illustration, 0 = bannière de l'appli
    final int glow;         // couleur du halo
    final String pkg;       // applis uniquement

    private TileType(String id, int kind, String name, int nameRes, int subRes, int art, int glow, String pkg) {
        this.id = id;
        this.kind = kind;
        this.name = name;
        this.nameRes = nameRes;
        this.subRes = subRes;
        this.art = art;
        this.glow = glow;
        this.pkg = pkg;
    }

    private static final Map<String, TileType> ALL = new LinkedHashMap<>();

    private static void hdmi(String id, String name, int art, int glow) {
        ALL.put(id, new TileType(id, HDMI, name, 0, 0, art, glow, null));
    }

    private static void app(String id, String name, int sub, int art, int glow, String pkg) {
        ALL.put(id, new TileType(id, APP, name, 0, sub, art, glow, pkg));
    }

    private static void special(String id, int nameRes, int sub, int art, int glow) {
        ALL.put(id, new TileType(id, SPECIAL, null, nameRes, sub, art, glow, null));
    }

    static {
        // Consoles et appareils HDMI
        hdmi("ps5", "PS5", R.drawable.img_ps5, 0xFF2563EB);
        hdmi("ps4", "PS4", R.drawable.img_ps4, 0xFF1D4ED8);
        hdmi("ps3", "PS3", R.drawable.img_ps3, 0xFF1E3A8A);
        hdmi("xbox_series_x", "Xbox Series X", R.drawable.img_xbox_series_x, 0xFF16A34A);
        hdmi("xbox_series_s", "Xbox Series S", R.drawable.img_xbox_series_s, 0xFF22C55E);
        hdmi("xbox_one_x", "Xbox One X", R.drawable.img_xbox_one_x, 0xFF15803D);
        hdmi("xbox_one_s", "Xbox One S", R.drawable.img_xbox_one_s, 0xFF15803D);
        hdmi("xbox_one", "Xbox One", R.drawable.img_xbox_one, 0xFF15803D);
        hdmi("xbox_360", "Xbox 360", R.drawable.img_xbox_360, 0xFF65A30D);
        hdmi("switch2", "Switch 2", R.drawable.img_switch2, 0xFFE11D48);
        hdmi("switch", "Switch", R.drawable.img_switch, 0xFFEF4444);
        hdmi("retro", "Retro", R.drawable.img_retro, 0xFFF59E0B);
        hdmi("pc", "PC", R.drawable.img_pc, 0xFFA855F7);
        hdmi("box", "Box TV", R.drawable.img_box, 0xFF0EA5E9);
        hdmi("hdmi", "HDMI", R.drawable.art_src, 0xFF14B8A6);
        // Applis
        app("smarttube", "SmartTube", R.string.sub_youtube, R.drawable.art_yt, 0xFFEF4444, "org.smarttube.stable");
        app("twitch", "Twitch", R.string.sub_live, R.drawable.art_twitch, 0xFF9146FF, "tv.twitch.android.app");
        app("netflix", "Netflix", R.string.sub_films, 0, 0xFFE50914, "com.netflix.ninja");
        app("prime", "Prime Video", R.string.sub_films, 0, 0xFF00A8E1, "com.amazon.amazonvideo.livingroom");
        app("disney", "Disney+", R.string.sub_films, 0, 0xFF113CCF, "com.disney.disneyplus");
        app("plex", "Plex", R.string.sub_media, 0, 0xFFE5A00D, "com.plexapp.android");
        app("jellyfin", "Jellyfin", R.string.sub_media, 0, 0xFFAA5CC3, "org.jellyfin.androidtv");
        app("kodi", "Kodi", R.string.sub_media, 0, 0xFF17B2E7, "org.xbmc.kodi");
        app("vlc", "VLC", R.string.sub_media, 0, 0xFFFF8800, "org.videolan.vlc");
        app("moonlight", "Moonlight", R.string.sub_streaming, 0, 0xFF64748B, "com.limelight");
        app("spotify", "Spotify", R.string.sub_music, 0, 0xFF1DB954, "com.spotify.tv.android");
        // Fonctions de la TV
        special("tv", R.string.tile_tv, R.string.sub_channels, R.drawable.img_tv, 0xFF38BDF8);
        special("sources", R.string.sources, R.string.tile_sources_sub, R.drawable.art_src, 0xFF14B8A6);
        special("settings", R.string.tile_settings, R.string.tile_settings_sub, R.drawable.art_set, 0xFF94A3B8);
    }

    static TileType get(String id) {
        return ALL.get(id);
    }

    static List<TileType> all() {
        return new ArrayList<>(ALL.values());
    }

    String label(android.content.Context ctx) {
        return name != null ? name : ctx.getString(nameRes);
    }

    boolean isConsole() {
        return kind == HDMI && !id.equals("pc") && !id.equals("box") && !id.equals("hdmi");
    }
}
