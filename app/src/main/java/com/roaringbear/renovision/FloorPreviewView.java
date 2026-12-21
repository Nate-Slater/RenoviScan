package com.roaringbear.renovision;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

/** Draws a material in the perspective plane defined by four draggable corners. */
public final class FloorPreviewView extends View {
    public interface OnAlignmentChanged {
        void onAlignmentChanged(float[] normalizedCorners);
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF imageRect = new RectF();
    private final float[] corners = new float[8];
    private final float[] defaultCorners;
    private Bitmap photo;
    private Bitmap pattern;
    private Material material;
    private int opacity = 88;
    private int activeCorner = -1;
    private boolean compareMode;
    private boolean cameraMode;
    private OnAlignmentChanged alignmentListener;

    public FloorPreviewView(android.content.Context context, Material material,
                            float[] normalizedCorners) {
        super(context);
        this.material = material;
        this.defaultCorners = new float[]{
                0.12f, 0.95f, 0.88f, 0.95f,
                0.74f, 0.54f, 0.26f, 0.54f
        };
        System.arraycopy(normalizedCorners != null && normalizedCorners.length == 8
                ? normalizedCorners : defaultCorners, 0, corners, 0, 8);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
        setFocusable(true);
        setContentDescription("Floor material preview. Drag the four numbered corner handles to align the floor.");
    }

    public void setPhoto(Bitmap photo) {
        this.photo = photo;
        updateImageRect();
        invalidate();
    }

    public void setMaterial(Material material) {
        if (material == null || material == this.material) return;
        this.material = material;
        pattern = null;
        invalidate();
    }

    public void setOpacity(int opacity) {
        this.opacity = Math.max(20, Math.min(100, opacity));
        invalidate();
    }

    public void setCompareMode(boolean compareMode) {
        this.compareMode = compareMode;
        invalidate();
    }

    public void setCameraMode(boolean cameraMode) {
        this.cameraMode = cameraMode;
        updateImageRect();
        invalidate();
    }

    public void setOnAlignmentChanged(OnAlignmentChanged listener) {
        this.alignmentListener = listener;
    }

    public float[] normalizedCorners() {
        float[] result = new float[8];
        System.arraycopy(corners, 0, result, 0, 8);
        return result;
    }

    public void resetCorners() {
        System.arraycopy(defaultCorners, 0, corners, 0, 8);
        notifyAlignmentChanged();
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        updateImageRect();
    }

    private void updateImageRect() {
        float width = getWidth();
        float height = getHeight();
        if (width <= 0 || height <= 0) return;
        if (cameraMode || photo == null) {
            imageRect.set(0, 0, width, height);
            return;
        }
        float scale = Math.min(width / (float) photo.getWidth(),
                height / (float) photo.getHeight());
        float drawWidth = photo.getWidth() * scale;
        float drawHeight = photo.getHeight() * scale;
        imageRect.set((width - drawWidth) / 2f, (height - drawHeight) / 2f,
                (width + drawWidth) / 2f, (height + drawHeight) / 2f);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!cameraMode) canvas.drawColor(getContext().getColor(R.color.ink));
        if (photo == null && !cameraMode) {
            paint.setColor(Color.WHITE);
            paint.setTextSize(Ui.dp(getContext(), 16));
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("Choose a room photo to begin", getWidth() / 2f,
                    getHeight() / 2f, paint);
            return;
        }
        if (photo != null) canvas.drawBitmap(photo, null, imageRect, paint);
        float[] mapped = mappedCorners();
        if (!compareMode && material != null) {
            drawMaterial(canvas, mapped);
        }
        drawAlignment(canvas, mapped);
        if (compareMode) {
            drawBadge(canvas, "ORIGINAL", getWidth() / 2f, Ui.dp(getContext(), 22));
        } else {
            drawBadge(canvas, material == null ? "FLOOR PREVIEW" : material.name.toUpperCase(),
                    getWidth() / 2f, Ui.dp(getContext(), 22));
        }
    }

    private float[] mappedCorners() {
        return new float[]{
                imageRect.left + corners[0] * imageRect.width(),
                imageRect.top + corners[1] * imageRect.height(),
                imageRect.left + corners[2] * imageRect.width(),
                imageRect.top + corners[3] * imageRect.height(),
                imageRect.left + corners[4] * imageRect.width(),
                imageRect.top + corners[5] * imageRect.height(),
                imageRect.left + corners[6] * imageRect.width(),
                imageRect.top + corners[7] * imageRect.height()
        };
    }

    private void drawMaterial(Canvas canvas, float[] q) {
        if (pattern == null) pattern = MaterialPattern.create(material, 720, 540);
        Path clip = new Path();
        clip.moveTo(q[0], q[1]);
        clip.lineTo(q[2], q[3]);
        clip.lineTo(q[4], q[5]);
        clip.lineTo(q[6], q[7]);
        clip.close();
        int saved = canvas.save();
        canvas.clipPath(clip);
        paint.setAlpha(Math.round(opacity * 2.55f));
        try {
            final int columns = 24;
            final int rows = 18;
            float[] vertices = new float[(columns + 1) * (rows + 1) * 2];
            double[] homography = Homography.fromUnitSquare(
                    q[0], q[1], q[2], q[3], q[4], q[5], q[6], q[7]);
            int index = 0;
            for (int row = 0; row <= rows; row++) {
                double y = row / (double) rows;
                for (int column = 0; column <= columns; column++) {
                    double x = column / (double) columns;
                    double[] point = Homography.map(homography, x, y);
                    vertices[index++] = (float) point[0];
                    vertices[index++] = (float) point[1];
                }
            }
            canvas.drawBitmapMesh(pattern, columns, rows, vertices, 0, null, 0, paint);
        } catch (IllegalArgumentException ignored) {
            // Keep the last valid alignment if handles are dragged into a degenerate shape.
        }
        paint.setAlpha(255);
        canvas.restoreToCount(saved);
    }

    private void drawAlignment(Canvas canvas, float[] q) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Ui.dp(getContext(), 2));
        paint.setColor(0xCCFFFFFF);
        Path outline = new Path();
        outline.moveTo(q[0], q[1]);
        for (int i = 1; i < 4; i++) outline.lineTo(q[i * 2], q[i * 2 + 1]);
        outline.close();
        canvas.drawPath(outline, paint);
        paint.setStyle(Paint.Style.FILL);
        float radius = Ui.dp(getContext(), 15);
        for (int i = 0; i < 4; i++) {
            float x = q[i * 2];
            float y = q[i * 2 + 1];
            paint.setColor(getContext().getColor(R.color.amber));
            canvas.drawCircle(x, y, radius, paint);
            paint.setColor(getContext().getColor(R.color.ink));
            paint.setTextSize(Ui.dp(getContext(), 12));
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(Integer.toString(i + 1), x, y + Ui.dp(getContext(), 4), paint);
        }
    }

    private void drawBadge(Canvas canvas, String label, float centerX, float y) {
        paint.setTextSize(Ui.dp(getContext(), 11));
        paint.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD));
        paint.setTextAlign(Paint.Align.CENTER);
        float width = paint.measureText(label) + Ui.dp(getContext(), 24);
        RectF badge = new RectF(centerX - width / 2f, y - Ui.dp(getContext(), 14),
                centerX + width / 2f, y + Ui.dp(getContext(), 10));
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xDD14231D);
        canvas.drawRoundRect(badge, Ui.dp(getContext(), 12), Ui.dp(getContext(), 12), paint);
        paint.setColor(Color.WHITE);
        canvas.drawText(label, centerX, y + Ui.dp(getContext(), 1), paint);
        paint.setTypeface(android.graphics.Typeface.DEFAULT);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (photo == null && !cameraMode) return false;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                activeCorner = nearestCorner(event.getX(), event.getY());
                if (activeCorner >= 0) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                    return true;
                }
                break;
            case MotionEvent.ACTION_MOVE:
                if (activeCorner >= 0) {
                    moveCorner(activeCorner, event.getX(), event.getY());
                    notifyAlignmentChanged();
                    invalidate();
                    return true;
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (activeCorner >= 0) {
                    activeCorner = -1;
                    getParent().requestDisallowInterceptTouchEvent(false);
                    performClick();
                    return true;
                }
                break;
        }
        return super.onTouchEvent(event);
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    private int nearestCorner(float x, float y) {
        float[] mapped = mappedCorners();
        float threshold = Ui.dp(getContext(), 38);
        int nearest = -1;
        float nearestDistance = threshold * threshold;
        for (int i = 0; i < 4; i++) {
            float dx = x - mapped[i * 2];
            float dy = y - mapped[i * 2 + 1];
            float distance = dx * dx + dy * dy;
            if (distance <= nearestDistance) {
                nearestDistance = distance;
                nearest = i;
            }
        }
        return nearest;
    }

    private void moveCorner(int corner, float x, float y) {
        corners[corner * 2] = clamp((x - imageRect.left) / imageRect.width());
        corners[corner * 2 + 1] = clamp((y - imageRect.top) / imageRect.height());
    }

    private float clamp(float value) {
        return Math.max(0, Math.min(1, value));
    }

    private void notifyAlignmentChanged() {
        if (alignmentListener != null) alignmentListener.onAlignmentChanged(normalizedCorners());
    }
}
