package com.perso.tvhome;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.tv.TvInputInfo;
import android.media.tv.TvInputManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Écran Personnaliser : tuiles de l'accueil (et leur port HDMI), langue, ville de la météo. */
public class CustomizeActivity extends Activity {

    private static final int SECTION_TILES = 0, SECTION_LANGUAGE = 1, SECTION_WEATHER = 2, SECTION_SOUNDS = 3;
    private static final String[] LANGUAGE_NAMES = {
            null, "English", "Français", "Deutsch", "Español", "Português", "Italiano", "Nederlands", "Polski"};

    private final Handler handler = new Handler(Looper.getMainLooper());
    private LinearLayout content;
    private ScrollView scroll;
    private final List<TextView> menu = new ArrayList<>();
    private int section = -1;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(Prefs.wrap(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Sounds.init(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setPadding(px(56), px(40), px(56), px(24));

        // Menu de gauche
        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        root.addView(left, new LinearLayout.LayoutParams(px(250), ViewGroup.LayoutParams.MATCH_PARENT));

        TextView title = new TextView(this);
        title.setText(R.string.customize);
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(30);
        title.setTypeface(android.graphics.Typeface.create("sans-serif-light", android.graphics.Typeface.NORMAL));
        left.addView(title);

        TextView hint = new TextView(this);
        hint.setText(R.string.customize_hint);
        hint.setTextColor(0x80FFFFFF);
        hint.setTextSize(12);
        hint.setPadding(0, px(4), 0, px(20));
        left.addView(hint);

        int[] names = {R.string.tiles, R.string.language, R.string.weather, R.string.sounds};
        for (int i = 0; i < names.length; i++) {
            final int s = i;
            TextView item = row(left, getString(names[i]));
            item.setOnFocusChangeListener((v, has) -> {
                if (has) {
                    Sounds.navigation(this);
                    showSection(s);
                }
            });
            item.setOnClickListener(v -> focusContent());
            menu.add(item);
        }

        // Contenu de droite
        scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        scroll.setPadding(0, 0, 0, px(40));
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(px(48), 0, px(8), 0);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));

        setContentView(root);
        menu.get(0).requestFocus();
        showSection(SECTION_TILES);
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        Sounds.key(event);
        // « Gauche » depuis le menu : retour à l'accueil, comme on est venu
        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getKeyCode() == KeyEvent.KEYCODE_DPAD_LEFT
                && menu.contains(getCurrentFocus())) {
            Sounds.exit(this);
            finish();
            return true;
        }
        return Sounds.move(this, event) || super.dispatchKeyEvent(event);
    }

    // ---------------------------------------------------------------- Sections

    private void showSection(int s) {
        if (s == section) return;
        section = s;
        for (int i = 0; i < menu.size(); i++) menu.get(i).setActivated(i == s);
        render(-1);
    }

    /** Redessine la section ; focusIndex = ligne à resélectionner (-1 : aucune). */
    private void render(int focusIndex) {
        content.removeAllViews();
        if (section == SECTION_TILES) renderTiles();
        else if (section == SECTION_LANGUAGE) renderLanguage();
        else if (section == SECTION_WEATHER) renderWeather();
        else renderSounds();
        scroll.scrollTo(0, 0);
        if (focusIndex >= 0) {
            List<View> rows = focusableRows();
            if (!rows.isEmpty()) rows.get(Math.min(focusIndex, rows.size() - 1)).requestFocus();
        }
    }

    private void focusContent() {
        List<View> rows = focusableRows();
        if (!rows.isEmpty()) rows.get(0).requestFocus();
    }

    private List<View> focusableRows() {
        List<View> rows = new ArrayList<>();
        for (int i = 0; i < content.getChildCount(); i++) {
            View v = content.getChildAt(i);
            if (v.isFocusable()) rows.add(v);
        }
        return rows;
    }

    private int indexOf(View row) {
        return focusableRows().indexOf(row);
    }

    // --- Tuiles

    private void renderTiles() {
        List<Prefs.Tile> tiles = Prefs.tiles(this);
        header(getString(R.string.on_home, tiles.size(), Prefs.MAX_TILES));
        for (int i = 0; i < tiles.size(); i++) {
            Prefs.Tile t = tiles.get(i);
            String label = (i + 1) + ".   " + t.type.label(this);
            if (t.type.kind == TileType.HDMI) label += "   ·   " + inputName(t.input);
            if (Prefs.isFixed(t.type)) label += "   ·   " + getString(R.string.fixed_tile);
            final int pos = i;
            TextView r = row(content, label);
            if (!Prefs.isFixed(t.type)) r.setOnClickListener(v -> tileOptions(pos, indexOf(r)));
        }

        header(getString(R.string.add_tile));
        addRows(tiles, TileType.HDMI, R.string.group_hdmi);
        addRows(tiles, TileType.APP, R.string.group_apps);
        addRows(tiles, TileType.SPECIAL, R.string.group_tv);
    }

    private void addRows(List<Prefs.Tile> tiles, int kind, int groupRes) {
        sub(getString(groupRes));
        for (TileType type : TileType.all()) {
            if (type.kind != kind || contains(tiles, type) || Prefs.isFixed(type)) continue;
            String label = "+   " + type.label(this);
            if (kind == TileType.APP && !installed(type.pkg)) label += "   (" + getString(R.string.not_installed) + ")";
            TextView r = row(content, label);
            r.setOnClickListener(v -> addTile(type, indexOf(r)));
        }
    }

    private void addTile(TileType type, int rowIndex) {
        List<Prefs.Tile> tiles = Prefs.tiles(this);
        if (tiles.size() >= Prefs.MAX_TILES) {
            Toast.makeText(this, getString(R.string.max_tiles, Prefs.MAX_TILES), Toast.LENGTH_SHORT).show();
            return;
        }
        if (type.kind == TileType.HDMI) {
            choosePort(type, null, input -> {
                tiles.add(new Prefs.Tile(type, input));
                Prefs.saveTiles(this, tiles);
                Sounds.validation(this);
                render(rowIndex);
            });
        } else {
            tiles.add(new Prefs.Tile(type, null));
            Prefs.saveTiles(this, tiles);
            Sounds.validation(this);
            render(rowIndex);
        }
    }

    private void tileOptions(int pos, int rowIndex) {
        List<Prefs.Tile> tiles = Prefs.tiles(this);
        Prefs.Tile t = tiles.get(pos);
        List<String> labels = new ArrayList<>();
        List<Runnable> actions = new ArrayList<>();
        if (t.type.kind == TileType.HDMI) {
            labels.add(getString(R.string.change_port));
            actions.add(() -> choosePort(t.type, t.input, input -> {
                t.input = input;
                Prefs.saveTiles(this, tiles);
                Sounds.validation(this);
                render(rowIndex);
            }));
        }
        labels.add(getString(R.string.remove));
        actions.add(() -> {
            tiles.remove(pos);
            Prefs.saveTiles(this, tiles);
            Sounds.validation(this);
            render(rowIndex);
        });
        open(new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(t.type.label(this))
                .setItems(labels.toArray(new String[0]), (dlg, which) -> actions.get(which).run())
                );
    }

    interface PortCallback {
        void chosen(String inputId);
    }

    /** Liste les vraies entrées HDMI de la TV (avec le nom donné dans le menu de la TV). */
    private void choosePort(TileType type, String current, PortCallback cb) {
        TvInputManager tim = (TvInputManager) getSystemService(TV_INPUT_SERVICE);
        List<String> ids = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        String pkg = Config.get(this, "sources.package", "com.mediatek");
        if (tim != null) {
            List<TvInputInfo> list = new ArrayList<>(tim.getTvInputList());
            java.util.Collections.sort(list, (a, b) -> a.getId().compareTo(b.getId()));
            for (TvInputInfo info : list) {
                if (!info.isPassthroughInput() || !info.getServiceInfo().packageName.startsWith(pkg)) continue;
                String label = info.loadLabel(this).toString();
                CharSequence custom = InputNames.translate(this, info.loadCustomLabel(this));
                if (custom != null && custom.length() > 0 && !custom.toString().equals(label)) label += "  —  " + custom;
                if (info.getId().equals(current)) label = "✓  " + label;
                ids.add(info.getId());
                labels.add(label);
            }
        }
        if (ids.isEmpty()) {
            Toast.makeText(this, R.string.no_sources, Toast.LENGTH_SHORT).show();
            return;
        }
        open(new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(getString(R.string.choose_port, type.label(this)))
                .setItems(labels.toArray(new String[0]), (dlg, which) -> cb.chosen(ids.get(which)))
                );
    }

    private String inputName(String id) {
        if (id == null) return getString(R.string.no_port_short);
        TvInputManager tim = (TvInputManager) getSystemService(TV_INPUT_SERVICE);
        TvInputInfo info = tim != null ? tim.getTvInputInfo(id) : null;
        return info != null ? info.loadLabel(this).toString() : "HDMI";
    }

    private static boolean contains(List<Prefs.Tile> tiles, TileType type) {
        for (Prefs.Tile t : tiles) if (t.type == type) return true;
        return false;
    }

    private boolean installed(String pkg) {
        try {
            getPackageManager().getPackageInfo(pkg, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    // --- Langue

    private void renderLanguage() {
        header(getString(R.string.language));
        String current = Prefs.language(this);
        for (int i = 0; i < Prefs.LANGUAGES.length; i++) {
            String code = Prefs.LANGUAGES[i];
            String name = LANGUAGE_NAMES[i] != null ? LANGUAGE_NAMES[i] : getString(R.string.system_language);
            TextView r = row(content, (code.equals(current) ? "✓   " : "      ") + name);
            r.setOnClickListener(v -> {
                if (code.equals(Prefs.language(this))) return;
                Prefs.setLanguage(this, code);
                Sounds.validation(this);
                recreate();   // l'écran se redessine dans la nouvelle langue
            });
        }
    }

    // --- Météo

    private void renderWeather() {
        header(getString(R.string.weather));
        boolean on = Prefs.weatherOn(this);
        TextView toggle = row(content, getString(R.string.weather_shown) + "   ·   " + getString(on ? R.string.yes : R.string.no));
        toggle.setOnClickListener(v -> {
            Prefs.setWeatherOn(this, !Prefs.weatherOn(this));
            Sounds.validation(this);
            render(0);
        });
        TextView city = row(content, getString(R.string.city) + "   ·   " + Prefs.city(this));
        city.setOnClickListener(v -> searchCity());
        sub(getString(R.string.weather_credit));
    }

    private void searchCity() {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setHint(R.string.city_hint);
        int pad = px(20);
        LinearLayout box = new LinearLayout(this);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(input, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        AlertDialog dialog = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(R.string.city)
                .setView(box)
                .setPositiveButton(R.string.search, (dlg, w) -> geocode(input.getText().toString().trim()))
                .setNegativeButton(android.R.string.cancel, (dlg, w) -> Sounds.exit(this))
                .setOnCancelListener(dlg -> Sounds.exit(this))
                .create();
        // La touche d'action du clavier TV lance directement la recherche
        input.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        input.setOnEditorActionListener((v, actionId, ev) -> {
            dialog.dismiss();
            geocode(input.getText().toString().trim());
            return true;
        });
        Sounds.enter(this);
        dialog.show();
        input.requestFocus();
    }

    /** Recherche de ville via Open-Meteo (gratuit, sans clé). */
    private void geocode(String query) {
        if (query.isEmpty()) return;
        String lang = getResources().getConfiguration().getLocales().get(0).getLanguage();
        new Thread(() -> {
            try {
                URL url = new URL("https://geocoding-api.open-meteo.com/v1/search?count=8&format=json&language="
                        + lang + "&name=" + URLEncoder.encode(query, "UTF-8"));
                HttpURLConnection c = (HttpURLConnection) url.openConnection();
                c.setConnectTimeout(8000);
                c.setReadTimeout(8000);
                StringBuilder sb = new StringBuilder();
                try (BufferedReader in = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"))) {
                    String line;
                    while ((line = in.readLine()) != null) sb.append(line);
                }
                JSONArray results = new JSONObject(sb.toString()).optJSONArray("results");
                handler.post(() -> showCities(results));
            } catch (Exception e) {
                handler.post(() -> Toast.makeText(this, R.string.no_network, Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void showCities(JSONArray results) {
        if (results == null || results.length() == 0) {
            Toast.makeText(this, R.string.city_not_found, Toast.LENGTH_SHORT).show();
            return;
        }
        String[] labels = new String[results.length()];
        for (int i = 0; i < results.length(); i++) {
            JSONObject r = results.optJSONObject(i);
            StringBuilder sb = new StringBuilder(r.optString("name"));
            if (!r.optString("admin1").isEmpty()) sb.append(", ").append(r.optString("admin1"));
            if (!r.optString("country").isEmpty()) sb.append(" (").append(r.optString("country")).append(')');
            labels[i] = sb.toString();
        }
        open(new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(R.string.city)
                .setItems(labels, (dlg, which) -> {
                    JSONObject r = results.optJSONObject(which);
                    Prefs.setCity(this, r.optString("name"), r.optDouble("latitude"), r.optDouble("longitude"));
                    Sounds.validation(this);
                    render(1);
                })
                );
    }

    // --- Sons

    private void renderSounds() {
        header(getString(R.string.sounds));
        boolean on = Prefs.soundsOn(this);
        TextView toggle = row(content, getString(R.string.sounds_on) + "   ·   " + getString(on ? R.string.yes : R.string.no));
        toggle.setOnClickListener(v -> {
            Prefs.setSoundsOn(this, !Prefs.soundsOn(this));
            Sounds.validation(this);
            render(0);
        });
    }

    /** Boîte de choix : son d’ouverture, son de fermeture si on l’annule (Retour), pas de clic système. */
    private void open(AlertDialog.Builder b) {
        AlertDialog d = b.setOnCancelListener(dlg -> Sounds.exit(this)).show();
        Sounds.muteClick(d.getListView());
        Sounds.enter(this);
    }

    @Override
    public void onBackPressed() {
        Sounds.exit(this);
        super.onBackPressed();
    }

    // ---------------------------------------------------------------- Vues

    private TextView row(ViewGroup parent, String text) {
        TextView v = (TextView) LayoutInflater.from(this).inflate(R.layout.source_item, parent, false);
        v.setText(text);
        v.setSingleLine(true);
        v.setEllipsize(android.text.TextUtils.TruncateAt.END);
        Sounds.muteClick(v);
        v.setOnFocusChangeListener((view, has) -> {
            if (has) Sounds.navigation(this);
        });
        parent.addView(v);
        return v;
    }

    private void header(String text) {
        TextView v = new TextView(this);
        v.setText(text.toUpperCase(Locale.getDefault()));
        v.setTextColor(0x99FFFFFF);
        v.setTextSize(12);
        v.setLetterSpacing(0.1f);
        v.setPadding(px(4), content.getChildCount() == 0 ? px(8) : px(28), 0, px(4));
        content.addView(v);
    }

    private void sub(String text) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextColor(0x66FFFFFF);
        v.setTextSize(12);
        v.setPadding(px(4), px(14), 0, px(2));
        content.addView(v);
    }

    private int px(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}
