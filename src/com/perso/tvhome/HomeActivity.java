package com.perso.tvhome;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.media.tv.TvInputInfo;
import android.media.tv.TvInputManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
    private View lastCard;
    private boolean weatherShown;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable weatherTask = this::refreshWeather;
    private long lastWeatherFetch;
    private long builtStamp;
    private String builtLanguage;
    private View cardsRow;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(Prefs.wrap(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home);
        Sounds.init(this);

        tiles = findViewById(R.id.tiles);
        cardsRow = findViewById(R.id.cards);
        appsBar = findViewById(R.id.card_apps);
        sourcesOverlay = findViewById(R.id.sources_overlay);
        sourcesList = findViewById(R.id.sources_list);

        Sounds.muteClick(appsBar);
        appsBar.setOnClickListener(v -> {
            Sounds.enter(this);
            startActivity(new Intent(this, AppsActivity.class));
        });
        appsBar.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) Sounds.navigation(this);
            scale(v, hasFocus ? 1.03f : 1f);
        });

        buildTiles();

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

    /** Crée les tuiles d'après les réglages (une seule fois, ou après Personnaliser). */
    private void buildTiles() {
        builtStamp = Prefs.stamp(this);
        builtLanguage = Prefs.language(this);
        ViewGroup row = (ViewGroup) cardsRow;
        row.removeAllViews();

        List<Prefs.Tile> list = Prefs.tiles(this);
        Map<String, CharSequence> inputLabels = inputLabels();
        float d = getResources().getDisplayMetrics().density;
        // 5 tuiles : 156 dp ; au-delà elles se resserrent (largeur utile ~900 dp, 20 dp de marges par tuile)
        int widthDp = Math.min(156, 900 / Math.max(1, list.size()) - 20);
        int width = Math.round(widthDp * d);
        LayoutInflater inflater = getLayoutInflater();
        View first = null, last = null;

        for (Prefs.Tile t : list) {
            View card = inflater.inflate(R.layout.tile, row, false);
            card.setId(View.generateViewId());
            card.getLayoutParams().width = width;
            card.setBackground(Tiles.background(this, t.type.glow));

            ImageView art = card.findViewById(R.id.tile_art);
            // Tuiles resserrées : l'illustration garde une marge sur les côtés
            art.getLayoutParams().width = Math.min(art.getLayoutParams().width, width - Math.round(16 * d));
            if (t.type.art != 0) art.setImageResource(t.type.art);
            else art.setImageDrawable(Tiles.appArt(this, t.type.pkg));
            TextView title = card.findViewById(R.id.tile_title);
            title.setText(t.type.label(this));
            if (widthDp < 120) title.setTextSize(14);
            CharSequence sub;
            if (t.type.kind == TileType.HDMI) {
                sub = t.input != null ? inputLabels.get(t.input) : getString(R.string.no_port_short);
                if (sub == null) sub = "HDMI";
            } else {
                sub = t.type.subRes != 0 ? getString(t.type.subRes) : "";
            }
            ((TextView) card.findViewById(R.id.tile_sub)).setText(sub.toString().toUpperCase());

            if (t.type.id.equals("sources")) Sounds.muteClick(card);
            card.setOnClickListener(v -> {
                if (t.type.id.equals("sources")) showSources();
                else Actions.openTile(this, t);
            });
            card.setOnFocusChangeListener((v, hasFocus) -> {
                // Depuis la barre du bas, « haut » revient sur la dernière tuile
                if (hasFocus) {
                    appsBar.setNextFocusUpId(v.getId());
                    Sounds.navigation(this);
                }
                scale(v, hasFocus ? 1.12f : 1f);
            });
            row.addView(card);
            if (first == null) first = card;
            last = card;
        }
        lastCard = last;
        if (last != null) {
            last.setNextFocusRightId(last.getId());
        }
        View focus = first != null ? first : appsBar;
        focus.requestFocus();
        findViewById(R.id.weather).setVisibility(Prefs.weatherOn(this) && weatherShown ? View.VISIBLE : View.INVISIBLE);
    }

    /** Noms des entrées de la TV (« HDMI 2 »…), pour le sous-titre des tuiles HDMI. */
    private Map<String, CharSequence> inputLabels() {
        Map<String, CharSequence> map = new HashMap<>();
        TvInputManager tim = (TvInputManager) getSystemService(TV_INPUT_SERVICE);
        if (tim == null) return map;
        for (TvInputInfo info : tim.getTvInputList()) map.put(info.getId(), info.loadLabel(this));
        return map;
    }

    private static void scale(View v, float s) {
        v.animate().scaleX(s).scaleY(s).translationZ(s > 1f ? 24f : 0f).setDuration(160).start();
    }

    private void openCustomize() {
        // Un seul son, celui de navigation (comme un déplacement de tuile)
        Sounds.navigationNow(this);
        startActivity(new Intent(this, CustomizeActivity.class));
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        Sounds.key(event);
        // « Droite » sur la dernière tuile : la page Personnaliser glisse depuis la droite
        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getKeyCode() == KeyEvent.KEYCODE_DPAD_RIGHT
                && lastCard != null && getCurrentFocus() == lastCard
                && sourcesOverlay.getVisibility() != View.VISIBLE) {
            openCustomize();
            return true;
        }
        return Sounds.move(this, event) || super.dispatchKeyEvent(event);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!Prefs.language(this).equals(builtLanguage)) {
            recreate();
            return;
        }
        if (Prefs.stamp(this) != builtStamp) {
            buildTiles();
            lastWeatherFetch = 0;   // la ville a peut-être changé
            String cached = getSharedPreferences(PREFS, MODE_PRIVATE).getString("weather", null);
            if (cached == null) findViewById(R.id.weather).setVisibility(View.INVISIBLE);
        }
        if (Prefs.weatherOn(this) && System.currentTimeMillis() - lastWeatherFetch > WEATHER_REFRESH_MS) refreshWeather();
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
        weatherShown = true;
        if (!Prefs.weatherOn(this)) return;
        ((ImageView) findViewById(R.id.weather_icon)).setImageResource(w.icon());
        ((TextView) findViewById(R.id.weather_temp)).setText(w.temp + "°");
        ((TextView) findViewById(R.id.weather_desc)).setText(getString(w.label()) + " · " + Prefs.city(this));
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

    private void showSources() {
        if (sourcesOverlay.getVisibility() == View.VISIBLE) return;
        Sounds.enter(this);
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
                CharSequence label = InputNames.translate(this, info.loadCustomLabel(this));
                if (label == null || label.length() == 0) label = info.loadLabel(this);

                TextView item = (TextView) inflater.inflate(R.layout.source_item, sourcesList, false);
                item.setText(label);
                final String id = info.getId();
                item.setOnClickListener(v -> {
                    hideSources();
                    Actions.openInput(this, id);
                });
                item.setOnFocusChangeListener((v, has) -> {
                    if (has) Sounds.navigation(this);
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
            // Écran d’accueil : Retour ne fait que fermer le panneau
            if (sourcesOverlay.getVisibility() == View.VISIBLE) Sounds.exit(this);
            else Sounds.back(this);
            hideSources();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}
