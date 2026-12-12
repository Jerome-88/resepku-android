package com.digdaya.resepku.data;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Client sederhana untuk TheMealDB (https://www.themealdb.com/api.php).
 * Dipakai saat resep yang dicari tidak ada di database lokal.
 * Method di sini melakukan network I/O, jadi panggil dari background thread.
 */
public final class MealDbApi {

    private static final String SEARCH_URL = "https://www.themealdb.com/api/json/v1/1/search.php?s=";
    private static final int TIMEOUT_MS = 10_000;
    private static final int MAX_INGREDIENTS = 20;

    /** Baris seperti "STEP 1", "Step 2:", atau "3." yang hanya berisi penomoran. */
    private static final Pattern STEP_LABEL = Pattern.compile("(?i)^(step\\s*\\d+[:.]?|\\d+[.)]?)$");
    /** Penomoran di awal baris, misalnya "1. " atau "STEP 2: ", karena detail resep sudah memberi nomor sendiri. */
    private static final Pattern STEP_PREFIX = Pattern.compile("(?i)^(step\\s*\\d+[:.]?\\s+|\\d+[.)]\\s+)");

    private MealDbApi() {
    }

    /** Mencari resep berdasarkan nama. Mengembalikan list kosong kalau tidak ada yang cocok. */
    public static List<Recipe> search(String query) throws IOException {
        String url = SEARCH_URL + URLEncoder.encode(query.trim(), "UTF-8");
        String body = get(url);
        try {
            return parse(body);
        } catch (JSONException e) {
            throw new IOException("Respons API tidak valid", e);
        }
    }

    private static String get(String url) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(TIMEOUT_MS);
        conn.setReadTimeout(TIMEOUT_MS);
        conn.setRequestProperty("Accept", "application/json");
        try {
            int code = conn.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) throw new IOException("HTTP " + code);
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) sb.append(line).append('\n');
            }
            return sb.toString();
        } finally {
            conn.disconnect();
        }
    }

    static List<Recipe> parse(String body) throws JSONException {
        List<Recipe> result = new ArrayList<>();
        JSONObject root = new JSONObject(body);
        if (root.isNull("meals")) return result; // API mengembalikan {"meals": null} kalau tidak ketemu
        JSONArray meals = root.getJSONArray("meals");
        for (int i = 0; i < meals.length(); i++) {
            result.add(toRecipe(meals.getJSONObject(i)));
        }
        return result;
    }

    private static Recipe toRecipe(JSONObject meal) {
        StringBuilder ingredients = new StringBuilder();
        for (int i = 1; i <= MAX_INGREDIENTS; i++) {
            String ingredient = str(meal, "strIngredient" + i);
            if (ingredient.isEmpty()) continue;
            String measure = str(meal, "strMeasure" + i);
            if (ingredients.length() > 0) ingredients.append('\n');
            ingredients.append(measure.isEmpty() ? ingredient : measure + " " + ingredient);
        }

        StringBuilder steps = new StringBuilder();
        for (String line : Recipe.splitLines(str(meal, "strInstructions"))) {
            if (STEP_LABEL.matcher(line).matches()) continue;
            line = STEP_PREFIX.matcher(line).replaceFirst("").trim();
            if (line.isEmpty()) continue;
            if (steps.length() > 0) steps.append('\n');
            steps.append(line);
        }

        String area = str(meal, "strArea");
        String description = area.isEmpty()
                ? "Resep dari TheMealDB."
                : "Masakan " + area + ". Resep dari TheMealDB.";

        return new Recipe(str(meal, "strMeal"), str(meal, "strCategory"), description,
                ingredients.toString(), steps.toString(), null);
    }

    /** optString() di Android mengubah JSON null jadi teks "null", jadi dicek manual. */
    private static String str(JSONObject obj, String key) {
        if (obj.isNull(key)) return "";
        return obj.optString(key, "").trim();
    }
}
