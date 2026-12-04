package com.perso.tvhome;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.tv.TvContract;
import android.net.Uri;
import android.provider.Settings;
import android.widget.Toast;

/** Actions partagées entre l'écran d'accueil et les touches de la télécommande. */
final class Actions {

    static final String SMARTTUBE = "org.smarttube.stable";

    private Actions() {
    }

    /**
     * Exécute une action nommée de config.properties (touches de la télécommande) :
     * smarttube, console (1re console de l'accueil), pc, tile:&lt;id&gt;, sources, apps, video.
     */
    static boolean run(Context ctx, String action) {
        if (action.startsWith("tile:")) return openTileById(ctx, action.substring(5));
        switch (action) {
            case "smarttube":
                openApp(ctx, SMARTTUBE);
                return true;
            case "console":
                for (Prefs.Tile t : Prefs.tiles(ctx)) {
                    if (t.type.isConsole()) {
                        openTile(ctx, t);
                        return true;
                    }
                }
                return false;
            case "pc":
                return openTileById(ctx, "pc");
            case "video":
                openVideo(ctx, Config.get(ctx, "video.url", "https://www.youtube.com/watch?v=wp2GVCZgpPE"));
                return true;
            case "sources":
            case "apps":
                Intent i = new Intent(ctx, action.equals("apps") ? AppsActivity.class : HomeActivity.class);
                if (action.equals("sources")) i.putExtra(HomeActivity.EXTRA_SOURCES, true);
                launch(ctx, i);
                return true;
            default:
                return false;
        }
    }

    private static boolean openTileById(Context ctx, String id) {
        for (Prefs.Tile t : Prefs.tiles(ctx)) {
            if (t.type.id.equals(id)) {
                openTile(ctx, t);
                return true;
            }
        }
        return false;
    }

    /** Ouvre une tuile (sauf « sources », géré par l'accueil). */
    static void openTile(Context ctx, Prefs.Tile t) {
        switch (t.type.kind) {
            case TileType.HDMI:
                if (t.input == null) {
                    Toast.makeText(ctx, R.string.no_port, Toast.LENGTH_SHORT).show();
                } else {
                    openInput(ctx, t.input);
                }
                break;
            case TileType.APP:
                openApp(ctx, t.type.pkg);
                break;
            default:
                if (t.type.id.equals("settings")) {
                    launch(ctx, new Intent(Settings.ACTION_SETTINGS));
                } else if (t.type.id.equals("tv")) {
                    openApp(ctx, Config.get(ctx, "tv.package", "com.mediatek.wwtv.tvcenter"));
                }
        }
    }

    static void openInput(Context ctx, String inputId) {
        launch(ctx, new Intent(Intent.ACTION_VIEW,
                TvContract.buildChannelUriForPassthroughInput(inputId)));
    }

    static void openApp(Context ctx, String pkg) {
        PackageManager pm = ctx.getPackageManager();
        Intent intent = pm.getLeanbackLaunchIntentForPackage(pkg);
        if (intent == null) intent = pm.getLaunchIntentForPackage(pkg);
        if (intent == null) {
            Toast.makeText(ctx, R.string.app_not_found, Toast.LENGTH_SHORT).show();
            return;
        }
        launch(ctx, intent);
    }

    /** Lit une vidéo YouTube directement dans SmartTube. */
    static void openVideo(Context ctx, String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        intent.setPackage(SMARTTUBE);
        launch(ctx, intent);
    }

    static void launch(Context ctx, Intent intent) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            ctx.startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(ctx, R.string.cannot_open, Toast.LENGTH_SHORT).show();
        }
    }
}
