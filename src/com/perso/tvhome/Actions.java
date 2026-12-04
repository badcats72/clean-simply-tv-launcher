package com.perso.tvhome;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.tv.TvContract;
import android.net.Uri;
import android.widget.Toast;

/** Actions partagées entre l'écran d'accueil et les touches de la télécommande. */
final class Actions {

    static final String SMARTTUBE = "org.smarttube.stable";

    private Actions() {
    }

    /** Exécute une action nommée de config.properties (touches de la télécommande). */
    static boolean run(Context ctx, String action) {
        switch (action) {
            case "smarttube":
                openApp(ctx, SMARTTUBE);
                return true;
            case "console":
                openInput(ctx, consoleInput(ctx));
                return true;
            case "pc":
                openInput(ctx, pcInput(ctx));
                return true;
            case "video":
                openVideo(ctx, Config.get(ctx, "video.url", "https://www.youtube.com/watch?v=wp2GVCZgpPE"));
                return true;
            case "sources":
            case "apps":
                Intent home = new Intent(ctx, action.equals("apps") ? AppsActivity.class : HomeActivity.class);
                if (action.equals("sources")) home.putExtra(HomeActivity.EXTRA_SOURCES, true);
                launch(ctx, home);
                return true;
            default:
                return false;
        }
    }

    static String consoleInput(Context ctx) {
        return Config.get(ctx, "console.input", "com.mediatek.tvinput/.hdmi.HDMIInputService/HW5");
    }

    static String pcInput(Context ctx) {
        return Config.get(ctx, "pc.input", "com.mediatek.tvinput/.hdmi.HDMIInputService/HW4");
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
