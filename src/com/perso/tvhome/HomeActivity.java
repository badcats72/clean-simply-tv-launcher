package com.perso.tvhome;

import android.app.Activity;
import android.content.Intent;
import android.media.tv.TvInputInfo;
import android.media.tv.TvInputManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HomeActivity extends Activity {

    /** Ouvre directement le panneau des sources (action « sources » d'une touche). */
    static final String EXTRA_SOURCES = "sources";

    private static final long WEATHER_REFRESH_MS = 30 * 60 * 1000;
    private static final String PREFS = "home";

    private ViewGroup tiles;
    private View appsBar;
    private View sourcesOverlay;
    private LinearLayout sourcesList;
    private View lastFocused;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable weatherTask = this::refreshWeather;
    private long lastWeatherFetch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home);

        tiles = findViewById(R.id.tiles);
        appsBar = findViewById(R.id.card_apps);
        sourcesOverlay = findViewById(R.id.sources_overlay);
        sourcesList = findViewById(R.id.sources_list);

        ((TextView) findViewById(R.id.console_title)).setText(Config.get(this, "console.label", "PS5"));
        ((TextView) findViewById(R.id.console_sub)).setText(Config.get(this, "console.subtitle", "HDMI 2"));
        ((TextView) findViewById(R.id.pc_title)).setText(Config.get(this, "pc.label", "PC"));
        ((TextView) findViewById(R.id.pc_sub)).setText(Config.get(this, "pc.subtitle", "HDMI 1"));

        setupCard(R.id.card_ps5, v -> Actions.openInput(this, Actions.consoleInput(this)));
        setupCard(R.id.card_pc, v -> Actions.openInput(this, Actions.pcInput(this)));
        setupCard(R.id.card_yt, v -> Actions.openApp(this, Actions.SMARTTUBE));
        setupCard(R.id.card_src, v -> showSources());
        setupCard(R.id.card_set, v -> Actions.launch(this, new Intent(Settings.ACTION_SETTINGS)));

        appsBar.setOnClickListener(v -> startActivity(new Intent(this, AppsActivity.class)));
        appsBar.setOnFocusChangeListener((v, hasFocus) -> {
            float scale = hasFocus ? 1.03f : 1f;
            v.animate().scaleX(scale).scaleY(scale)
                    .translationZ(hasFocus ? 24f : 0f)
                    .setDuration(160).start();
        });

        findViewById(R.id.card_ps5).requestFocus();

        // Dernière météo connue tout de suite, puis rafraîchissement
        String cached = getSharedPreferences(PREFS, MODE_PRIVATE).getString("weather", null);
        if (cached != null) {
            try {
                showWeather(Weather.parse(cached));
            } catch (Exception ignored) {
            }
        }
        if (getIntent().getBooleanExtra(EXTRA_SOURCES, false)) handler.post(this::showSources);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (System.currentTimeMillis() - lastWeatherFetch > WEATHER_REFRESH_MS) refreshWeather();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private void refreshWeather() {
        handler.removeCallbacks(weatherTask);
        handler.postDelayed(weatherTask, WEATHER_REFRESH_MS);
        new Thread(() -> {
            try {
                String json = Weather.download(this);
                Weather w = Weather.parse(json);
                lastWeatherFetch = System.currentTimeMillis();
                getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString("weather", json).apply();
                handler.post(() -> showWeather(w));
            } catch (Exception e) {
                // Pas de réseau : on garde l'affichage actuel et on réessaie dans 2 min
                handler.removeCallbacks(weatherTask);
                handler.postDelayed(weatherTask, 2 * 60 * 1000);
            }
        }).start();
    }

    private void showWeather(Weather w) {
        ((ImageView) findViewById(R.id.weather_icon)).setImageResource(w.icon());
        ((TextView) findViewById(R.id.weather_temp)).setText(w.temp + "°");
        ((TextView) findViewById(R.id.weather_desc)).setText(getString(w.label()) + " · " + Config.get(this, "weather.city", "Paris"));
        ((TextView) findViewById(R.id.weather_range)).setText("↑ " + w.max + "°   ↓ " + w.min + "°");
        View block = findViewById(R.id.weather);
        if (block.getVisibility() != View.VISIBLE) {
            block.setAlpha(0f);
            block.setVisibility(View.VISIBLE);
            block.animate().alpha(1f).setDuration(400).start();
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        // Bouton Home pressé alors qu'on est déjà là : on referme le panneau
        hideSources();
        if (intent.getBooleanExtra(EXTRA_SOURCES, false)) showSources();
    }

    private void setupCard(int id, View.OnClickListener onClick) {
        View card = findViewById(id);
        card.setOnClickListener(onClick);
        card.setOnFocusChangeListener((v, hasFocus) -> {
            // Depuis la barre Applications, « haut » revient sur la dernière tuile
            if (hasFocus) appsBar.setNextFocusUpId(v.getId());
            float scale = hasFocus ? 1.12f : 1f;
            v.animate().scaleX(scale).scaleY(scale)
                    .translationZ(hasFocus ? 24f : 0f)
                    .setDuration(160).start();
        });
    }

    private void showSources() {
        if (sourcesOverlay.getVisibility() == View.VISIBLE) return;
        lastFocused = getCurrentFocus();
        sourcesList.removeAllViews();
        String sourcesPackage = Config.get(this, "sources.package", "com.mediatek");

        TvInputManager tim = (TvInputManager) getSystemService(TV_INPUT_SERVICE);
        List<TvInputInfo> inputs = tim != null ? tim.getTvInputList() : null;
        if (inputs != null) {
            // HDMI d'abord (HW4, HW5, HW6), puis le tuner
            inputs = new ArrayList<>(inputs);
            Collections.sort(inputs, (a, b) -> {
                if (a.isPassthroughInput() != b.isPassthroughInput()) return a.isPassthroughInput() ? -1 : 1;
                return a.getId().compareTo(b.getId());
            });
            LayoutInflater inflater = getLayoutInflater();
            for (TvInputInfo info : inputs) {
                if (info.isHidden(this)) continue;
                // Uniquement les vraies entrées de la TV (pas celles des applis type Play Films)
                if (!info.getServiceInfo().packageName.startsWith(sourcesPackage)) continue;
                CharSequence label = info.loadCustomLabel(this);
                if (label == null || label.length() == 0) label = info.loadLabel(this);

                TextView item = (TextView) inflater.inflate(R.layout.source_item, sourcesList, false);
                item.setText(label);
                final String id = info.getId();
                item.setOnClickListener(v -> {
                    hideSources();
                    Actions.openInput(this, id);
                });
                sourcesList.addView(item);
            }
        }

        if (sourcesList.getChildCount() == 0) {
            Toast.makeText(this, R.string.no_sources, Toast.LENGTH_SHORT).show();
            return;
        }
        // Le focus reste prisonnier de la liste : premier/dernier élément bouclent sur eux-mêmes
        int n = sourcesList.getChildCount();
        for (int i = 0; i < n; i++) {
            View item = sourcesList.getChildAt(i);
            item.setId(View.generateViewId());
            item.setNextFocusLeftId(item.getId());
            item.setNextFocusRightId(item.getId());
        }
        View first = sourcesList.getChildAt(0);
        View last = sourcesList.getChildAt(n - 1);
        first.setNextFocusUpId(first.getId());
        last.setNextFocusDownId(last.getId());

        // Les tuiles derrière le panneau ne peuvent plus prendre le focus
        tiles.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);

        sourcesOverlay.setVisibility(View.VISIBLE);
        sourcesOverlay.setAlpha(0f);
        sourcesOverlay.animate().alpha(1f).setDuration(150).start();
        first.requestFocus();
    }

    private void hideSources() {
        if (sourcesOverlay.getVisibility() != View.VISIBLE) return;
        sourcesOverlay.setVisibility(View.GONE);
        tiles.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);
        if (lastFocused != null) lastFocused.requestFocus();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            // Écran d'accueil : Retour ne fait que fermer le panneau
            hideSources();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}
