package com.perso.tvhome;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.view.Gravity;

/** Fond « verre sombre » des tuiles, avec halo et barre de couleur, dessiné en code. */
final class Tiles {

    private Tiles() {
    }

    static Drawable background(Context ctx, int color) {
        float d = ctx.getResources().getDisplayMetrics().density;
        float radius = 22 * d;

        GradientDrawable base = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF172033, 0xFF0A0E17});
        base.setCornerRadius(radius);

        GradientDrawable glow = new GradientDrawable();
        glow.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        glow.setColors(new int[]{(color & 0x00FFFFFF) | 0x73000000, color & 0x00FFFFFF});
        glow.setGradientRadius(120 * d);
        glow.setGradientCenter(0.5f, 0.3f);
        glow.setCornerRadius(radius);

        GradientDrawable bar = new GradientDrawable();
        bar.setColor(color);
        bar.setCornerRadius(2 * d);

        LayerDrawable layers = new LayerDrawable(new Drawable[]{base, glow, bar});
        layers.setLayerGravity(2, Gravity.BOTTOM | Gravity.FILL_HORIZONTAL);
        layers.setLayerHeight(2, Math.round(4 * d));
        layers.setLayerInset(2, Math.round(40 * d), 0, Math.round(40 * d), Math.round(12 * d));
        return layers;
    }

    /** Illustration d'une tuile d'appli : sa bannière TV, sinon son icône, sinon une icône neutre. */
    static Drawable appArt(Context ctx, String pkg) {
        PackageManager pm = ctx.getPackageManager();
        try {
            Drawable banner = pm.getApplicationBanner(pkg);
            return banner != null ? banner : pm.getApplicationIcon(pkg);
        } catch (PackageManager.NameNotFoundException e) {
            return ctx.getDrawable(R.drawable.ic_apps);
        }
    }
}
