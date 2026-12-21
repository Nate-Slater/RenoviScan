package com.roaringbear.renovision;

import android.content.Context;
import android.content.SharedPreferences;

/** Small persistent project model for this single-project MVP. */
public final class ProjectStore {
    private static final String PREFS = "renoviscan_project";
    private static final String KEY_PHOTO = "photo";
    private static final String KEY_CAPTURE_URI = "capture_uri";
    private static final String KEY_MATERIAL = "material";
    private static final String KEY_WIDTH = "width";
    private static final String KEY_DEPTH = "depth";
    private static final String KEY_WASTE = "waste";
    private static final String KEY_PRICE = "price";
    private static final String KEY_ZIP = "zip";
    private static final String KEY_CORNERS = "corners";
    private static final String KEY_OPACITY = "opacity";

    public String photoPath = "";
    public String captureUri = "";
    public String materialId = "composite";
    public double width = 12;
    public double depth = 10;
    public double waste = 10;
    public double price = 7.50;
    public String zip = "";
    public int opacity = 88;
    public float[] corners = {
            0.12f, 0.95f, 0.88f, 0.95f,
            0.74f, 0.54f, 0.26f, 0.54f
    };

    public Material material() {
        return MaterialCatalog.byId(materialId);
    }

    public static ProjectStore load(Context context) {
        SharedPreferences p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        ProjectStore s = new ProjectStore();
        s.photoPath = p.getString(KEY_PHOTO, "");
        s.captureUri = p.getString(KEY_CAPTURE_URI, "");
        s.materialId = p.getString(KEY_MATERIAL, "composite");
        s.width = readDouble(p, KEY_WIDTH, 12);
        s.depth = readDouble(p, KEY_DEPTH, 10);
        s.waste = readDouble(p, KEY_WASTE, 10);
        s.price = readDouble(p, KEY_PRICE, MaterialCatalog.byId(s.materialId).defaultPrice);
        s.zip = p.getString(KEY_ZIP, "");
        s.opacity = p.getInt(KEY_OPACITY, 88);
        String savedCorners = p.getString(KEY_CORNERS, "");
        float[] parsed = parseCorners(savedCorners);
        if (parsed != null) s.corners = parsed;
        return s;
    }

    public void save(Context context) {
        StringBuilder serializedCorners = new StringBuilder();
        for (int i = 0; i < corners.length; i++) {
            if (i > 0) serializedCorners.append(',');
            serializedCorners.append(corners[i]);
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString(KEY_PHOTO, photoPath)
                .putString(KEY_CAPTURE_URI, captureUri)
                .putString(KEY_MATERIAL, materialId)
                .putString(KEY_WIDTH, Double.toString(width))
                .putString(KEY_DEPTH, Double.toString(depth))
                .putString(KEY_WASTE, Double.toString(waste))
                .putString(KEY_PRICE, Double.toString(price))
                .putString(KEY_ZIP, zip == null ? "" : zip)
                .putString(KEY_CORNERS, serializedCorners.toString())
                .putInt(KEY_OPACITY, opacity)
                .apply();
    }

    private static double readDouble(SharedPreferences p, String key, double fallback) {
        try {
            return Double.parseDouble(p.getString(key, Double.toString(fallback)));
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private static float[] parseCorners(String value) {
        if (value == null || value.isEmpty()) return null;
        String[] parts = value.split(",");
        if (parts.length != 8) return null;
        float[] result = new float[8];
        try {
            for (int i = 0; i < 8; i++) {
                result[i] = Float.parseFloat(parts[i]);
                if (result[i] < 0 || result[i] > 1) return null;
            }
            return result;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
