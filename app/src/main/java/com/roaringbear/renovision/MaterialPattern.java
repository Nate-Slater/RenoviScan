package com.roaringbear.renovision;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;

import java.util.Random;

/** Procedural finish textures avoid downloads and keep project photos on device. */
public final class MaterialPattern {
    private MaterialPattern() {}

    public static Bitmap create(Material material, int width, int height) {
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Random random = new Random(material.id.hashCode() * 31L + 7);
        canvas.drawColor(material.baseColor);
        switch (material.pattern) {
            case PLANK:
                planks(canvas, paint, material, random, width, height, false);
                break;
            case COMPOSITE:
                planks(canvas, paint, material, random, width, height, true);
                grain(canvas, paint, material, random, width, height, 560);
                break;
            case PVC:
                planks(canvas, paint, material, random, width, height, true);
                flecks(canvas, paint, material, random, width, height, 500, 2);
                break;
            case TILE:
                tiles(canvas, paint, material, random, width, height);
                break;
            case STONE:
                stones(canvas, paint, material, random, width, height);
                break;
            case PAINT:
                flecks(canvas, paint, material, random, width, height, 900, 1);
                rollerMarks(canvas, paint, material, width, height);
                break;
            case EPOXY:
                flecks(canvas, paint, material, random, width, height, 1500, 4);
                break;
        }
        return bitmap;
    }

    private static void planks(Canvas c, Paint p, Material m, Random r,
                               int w, int h, boolean capped) {
        int rows = 8;
        float rowHeight = h / (float) rows;
        p.setStyle(Paint.Style.FILL);
        for (int row = 0; row < rows; row++) {
            float top = row * rowHeight;
            float bottom = top + rowHeight;
            p.setColor(vary(m.baseColor, 0.90 + r.nextDouble() * 0.15));
            c.drawRect(0, top, w, bottom, p);
            p.setColor(m.accentColor);
            p.setStrokeWidth(capped ? 3f : 2f);
            c.drawLine(0, top, w, top, p);
            float boardLength = w / 3.2f;
            float offset = (row % 2) * boardLength * 0.48f;
            for (float x = offset; x < w; x += boardLength) {
                c.drawLine(x, top, x, bottom, p);
                p.setColor(lighten(m.baseColor, 0.08));
                c.drawLine(x + 2, top + 2, x + 2, bottom - 2, p);
                p.setColor(m.accentColor);
            }
            p.setColor(darken(m.baseColor, 0.08));
            c.drawRect(0, bottom - 3, w, bottom, p);
        }
    }

    private static void grain(Canvas c, Paint p, Material m, Random r, int w, int h, int count) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.2f);
        for (int i = 0; i < count; i++) {
            p.setColor(withAlpha(vary(m.accentColor, 0.85 + r.nextDouble() * 0.25), 50));
            float x = r.nextFloat() * w;
            float y = r.nextFloat() * h;
            float length = 20 + r.nextFloat() * 90;
            c.drawLine(x, y, Math.min(w, x + length), y + (r.nextFloat() - 0.5f) * 5, p);
        }
    }

    private static void tiles(Canvas c, Paint p, Material m, Random r, int w, int h) {
        int columns = 3;
        int rows = 4;
        float cellW = w / (float) columns;
        float cellH = h / (float) rows;
        p.setStyle(Paint.Style.FILL);
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                float inset = 5;
                p.setColor(vary(m.baseColor, 0.90 + r.nextDouble() * 0.16));
                c.drawRect(column * cellW + inset, row * cellH + inset,
                        (column + 1) * cellW - inset, (row + 1) * cellH - inset, p);
                p.setColor(m.accentColor);
                p.setAlpha(55);
                for (int vein = 0; vein < 2; vein++) {
                    float x = (column + r.nextFloat()) * cellW;
                    c.drawLine(x, row * cellH + inset, x + 20, (row + 1) * cellH - inset, p);
                }
                p.setAlpha(255);
            }
        }
        p.setColor(darken(m.baseColor, 0.20));
        for (int column = 0; column <= columns; column++) {
            c.drawRect(column * cellW - 2, 0, column * cellW + 2, h, p);
        }
        for (int row = 0; row <= rows; row++) {
            c.drawRect(0, row * cellH - 2, w, row * cellH + 2, p);
        }
    }

    private static void stones(Canvas c, Paint p, Material m, Random r, int w, int h) {
        c.drawColor(darken(m.accentColor, 0.45));
        int rows = 5;
        float rowH = h / (float) rows;
        p.setStyle(Paint.Style.FILL);
        for (int row = 0; row < rows; row++) {
            float x = -w * 0.15f;
            boolean shifted = row % 2 == 1;
            while (x < w + w * 0.15f) {
                float stoneW = w * (0.23f + r.nextFloat() * 0.14f);
                float left = x + (shifted ? rowH * 0.35f : 0);
                Path path = new Path();
                path.moveTo(left + jitter(r, 8), row * rowH + jitter(r, 7));
                path.lineTo(left + stoneW + jitter(r, 8), row * rowH + jitter(r, 7));
                path.lineTo(left + stoneW + jitter(r, 9), (row + 1) * rowH + jitter(r, 7));
                path.lineTo(left + jitter(r, 8), (row + 1) * rowH + jitter(r, 7));
                path.close();
                p.setColor(vary(m.baseColor, 0.82 + r.nextDouble() * 0.28));
                c.drawPath(path, p);
                x += stoneW + 8;
            }
        }
    }

    private static void flecks(Canvas c, Paint p, Material m, Random r,
                               int w, int h, int count, int maxSize) {
        p.setStyle(Paint.Style.FILL);
        int[] colors = {m.accentColor, lighten(m.baseColor, 0.22), darken(m.baseColor, 0.25)};
        for (int i = 0; i < count; i++) {
            p.setColor(withAlpha(colors[r.nextInt(colors.length)], 70 + r.nextInt(120)));
            float x = r.nextFloat() * w;
            float y = r.nextFloat() * h;
            float size = 1 + r.nextFloat() * maxSize;
            c.save();
            c.rotate(r.nextFloat() * 180, x, y);
            c.drawRect(x, y, x + size * 1.8f, y + size, p);
            c.restore();
        }
    }

    private static void rollerMarks(Canvas c, Paint p, Material m, int w, int h) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(18);
        p.setColor(withAlpha(lighten(m.baseColor, 0.10), 20));
        for (int y = 35; y < h; y += 58) c.drawLine(0, y, w, y + 4, p);
    }

    private static float jitter(Random random, float amount) {
        return (random.nextFloat() - 0.5f) * amount;
    }

    private static int vary(int color, double factor) {
        int r = clamp((int) Math.round(Color.red(color) * factor));
        int g = clamp((int) Math.round(Color.green(color) * factor));
        int b = clamp((int) Math.round(Color.blue(color) * factor));
        return Color.rgb(r, g, b);
    }

    private static int lighten(int color, double amount) {
        return Color.rgb(
                clamp((int) (Color.red(color) + (255 - Color.red(color)) * amount)),
                clamp((int) (Color.green(color) + (255 - Color.green(color)) * amount)),
                clamp((int) (Color.blue(color) + (255 - Color.blue(color)) * amount)));
    }

    private static int darken(int color, double amount) {
        return vary(color, 1 - amount);
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
