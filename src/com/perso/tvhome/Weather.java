package com.perso.tvhome;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/** Météo actuelle de la ville de config.properties, via Open-Meteo (gratuit, sans clé). */
final class Weather {

    private static final String URL_API = "https://api.open-meteo.com/v1/forecast"
            + "?latitude=%s&longitude=%s"
            + "&current=temperature_2m,weather_code,is_day"
            + "&daily=temperature_2m_max,temperature_2m_min"
            + "&timezone=auto&forecast_days=1";

    final int temp;
    final int code;
    final boolean day;
    final int max;
    final int min;

    private Weather(int temp, int code, boolean day, int max, int min) {
        this.temp = temp;
        this.code = code;
        this.day = day;
        this.max = max;
        this.min = min;
    }

    /** Appel réseau bloquant : à lancer hors du thread UI. */
    static String download(android.content.Context ctx) throws Exception {
        String url = String.format(java.util.Locale.ROOT, URL_API,
                Config.getDouble(ctx, "weather.latitude", 48.8566),
                Config.getDouble(ctx, "weather.longitude", 2.3522));
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(8000);
        try {
            StringBuilder sb = new StringBuilder();
            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            String line;
            while ((line = in.readLine()) != null) sb.append(line);
            in.close();
            return sb.toString();
        } finally {
            conn.disconnect();
        }
    }

    static Weather parse(String json) throws Exception {
        JSONObject root = new JSONObject(json);
        JSONObject cur = root.getJSONObject("current");
        JSONObject daily = root.getJSONObject("daily");
        return new Weather(
                (int) Math.round(cur.getDouble("temperature_2m")),
                cur.getInt("weather_code"),
                cur.getInt("is_day") == 1,
                (int) Math.round(daily.getJSONArray("temperature_2m_max").getDouble(0)),
                (int) Math.round(daily.getJSONArray("temperature_2m_min").getDouble(0)));
    }

    /** Codes météo WMO -> libellé (ressource traduite). */
    int label() {
        if (code == 0) return day ? R.string.w_sunny : R.string.w_clear;
        if (code == 1) return R.string.w_mainly_clear;
        if (code == 2) return R.string.w_partly_cloudy;
        if (code == 3) return R.string.w_overcast;
        if (code == 45 || code == 48) return R.string.w_fog;
        if (code >= 51 && code <= 57) return R.string.w_drizzle;
        if (code >= 61 && code <= 67) return R.string.w_rain;
        if (code >= 71 && code <= 77) return R.string.w_snow;
        if (code >= 80 && code <= 82) return R.string.w_showers;
        if (code == 85 || code == 86) return R.string.w_snow_showers;
        if (code >= 95) return R.string.w_storm;
        return R.string.w_unknown;
    }

    int icon() {
        if (code == 0) return day ? R.drawable.w_sun : R.drawable.w_moon;
        if (code == 1 || code == 2) return day ? R.drawable.w_partly : R.drawable.w_partly_night;
        if (code == 3) return R.drawable.w_overcast;
        if (code == 45 || code == 48) return R.drawable.w_fog;
        if ((code >= 71 && code <= 77) || code == 85 || code == 86) return R.drawable.w_snow;
        if (code >= 95) return R.drawable.w_storm;
        if (code >= 51) return R.drawable.w_rain;
        return R.drawable.w_cloud;
    }
}
