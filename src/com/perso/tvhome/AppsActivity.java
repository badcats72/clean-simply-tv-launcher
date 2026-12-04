package com.perso.tvhome;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Outline;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Grille de toutes les applications installées (et activées). */
public class AppsActivity extends Activity {

    private static final int COLUMNS = 5;

    private int lastIndex;

    private static final class App {
        final String pkg;
        final CharSequence label;
        final Drawable banner;
        final Drawable icon;

        App(String pkg, CharSequence label, Drawable banner, Drawable icon) {
            this.pkg = pkg;
            this.label = label;
            this.banner = banner;
            this.icon = icon;
        }
    }

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(Prefs.wrap(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.apps);
        Sounds.init(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Rechargé à chaque retour, au cas où une appli a été installée depuis le Play Store
        List<App> apps = loadApps();
        ((TextView) findViewById(R.id.apps_count)).setText(getString(R.string.apps_count, apps.size()));
        buildGrid(apps);
    }

    private List<App> loadApps() {
        PackageManager pm = getPackageManager();
        Map<String, ActivityInfo> found = new LinkedHashMap<>();
        for (String category : new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER}) {
            Intent query = new Intent(Intent.ACTION_MAIN).addCategory(category);
            boolean leanback = category.equals(Intent.CATEGORY_LEANBACK_LAUNCHER);
            for (ResolveInfo ri : pm.queryIntentActivities(query, 0)) {
                String pkg = ri.activityInfo.packageName;
                if (pkg.equals(getPackageName()) || found.containsKey(pkg)) continue;
                // Applis « téléphone » préinstallées = composants techniques (WebView, services…)
                boolean system = (ri.activityInfo.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
                if (!leanback && system) continue;
                found.put(pkg, ri.activityInfo);
            }
        }

        List<App> apps = new ArrayList<>();
        for (ActivityInfo ai : found.values()) {
            Drawable banner = ai.loadBanner(pm);
            if (banner == null) banner = ai.applicationInfo.loadBanner(pm);
            apps.add(new App(ai.packageName, ai.loadLabel(pm), banner, ai.loadIcon(pm)));
        }
        Collator collator = Collator.getInstance();
        Collections.sort(apps, (a, b) -> collator.compare(a.label.toString(), b.label.toString()));
        return apps;
    }

    private void buildGrid(List<App> apps) {
        LinearLayout grid = findViewById(R.id.apps_grid);
        grid.removeAllViews();
        LinearLayout row = null;
        for (int i = 0; i < apps.size(); i++) {
            if (i % COLUMNS == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setClipChildren(false);
                row.setClipToPadding(false);
                grid.addView(row);
            }
            row.addView(makeItem(apps.get(i), i));
        }
        if (apps.isEmpty()) return;
        int index = Math.min(lastIndex, apps.size() - 1);
        ViewGroup cell = (ViewGroup) ((ViewGroup) grid.getChildAt(index / COLUMNS)).getChildAt(index % COLUMNS);
        cell.getChildAt(0).requestFocus();
    }

    private View makeItem(App app, int index) {
        LinearLayout cell = new LinearLayout(this);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setClipChildren(false);
        cell.setClipToPadding(false);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(dp(160), ViewGroup.LayoutParams.WRAP_CONTENT);
        cp.setMargins(dp(8), dp(8), dp(8), dp(8));
        cell.setLayoutParams(cp);

        FrameLayout item = new FrameLayout(this);
        cell.addView(item, new LinearLayout.LayoutParams(dp(160), dp(90)));
        item.setBackgroundResource(R.drawable.app_item);
        item.setForeground(getDrawable(R.drawable.app_focus));
        item.setFocusable(true);
        item.setClickable(true);
        item.setElevation(dp(2));
        item.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(16));
            }
        });
        item.setClipToOutline(true);

        if (app.banner != null) {
            // Bannière TV 16:9 de l'appli
            ImageView banner = new ImageView(this);
            banner.setImageDrawable(app.banner);
            banner.setScaleType(ImageView.ScaleType.CENTER_CROP);
            item.addView(banner, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else {
            // Pas de bannière : icône centrée
            ImageView icon = new ImageView(this);
            icon.setImageDrawable(app.icon);
            item.addView(icon, new FrameLayout.LayoutParams(dp(52), dp(52), Gravity.CENTER));
        }

        // Nom sous la vignette
        TextView label = new TextView(this);
        label.setText(app.label);
        label.setTextColor(0x99FFFFFF);
        label.setTextSize(12);
        label.setSingleLine(true);
        label.setEllipsize(android.text.TextUtils.TruncateAt.END);
        label.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tp.topMargin = dp(8);
        cell.addView(label, tp);

        item.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) Sounds.navigation(this);
            float scale = hasFocus ? 1.1f : 1f;
            v.animate().scaleX(scale).scaleY(scale)
                    .translationZ(hasFocus ? 20f : 0f)
                    .setDuration(150).start();
        });
        item.setOnClickListener(v -> {
            lastIndex = index;
            launch(app.pkg);
        });
        return cell;
    }

    private void launch(String pkg) {
        PackageManager pm = getPackageManager();
        Intent intent = pm.getLeanbackLaunchIntentForPackage(pkg);
        if (intent == null) intent = pm.getLaunchIntentForPackage(pkg);
        if (intent == null) return;
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(this, R.string.cannot_open, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean dispatchKeyEvent(android.view.KeyEvent event) {
        Sounds.key(event);
        return Sounds.move(this, event) || super.dispatchKeyEvent(event);
    }

    @Override
    public void onBackPressed() {
        Sounds.back(this);
        super.onBackPressed();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
