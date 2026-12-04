package com.perso.tvhome;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Noms donnés aux entrées dans les réglages de la TV (« Ordinateur », « Console de jeux »…) :
 * enregistrés dans la langue de la TV, affichés ici dans la langue du launcher.
 * Un nom libre, inconnu, est affiché tel quel.
 */
final class InputNames {

    private static final int[] NAMES = {
            R.string.input_computer, R.string.input_game_console, R.string.input_bluray,
            R.string.input_dvd, R.string.input_settop,
    };

    /** Nom (en minuscules, dans chacune des 8 langues) -> texte à afficher. Construit une fois, à la demande. */
    private static Map<String, Integer> known;

    private InputNames() {
    }

    static CharSequence translate(Context ctx, CharSequence label) {
        if (label == null || label.length() == 0) return label;
        if (known == null) {
            Map<String, Integer> map = new HashMap<>();
            map.put("pc", R.string.input_computer);
            for (String code : Prefs.LANGUAGES) {
                if (code.equals("system")) continue;
                Configuration cfg = new Configuration(ctx.getResources().getConfiguration());
                cfg.setLocale(new Locale(code));
                Resources res = ctx.createConfigurationContext(cfg).getResources();
                for (int id : NAMES) map.put(key(res.getString(id)), id);
            }
            known = map;
        }
        Integer id = known.get(key(label.toString()));
        return id != null ? ctx.getString(id) : label;
    }

    private static String key(String s) {
        return s.trim().toLowerCase(Locale.ROOT);
    }
}
