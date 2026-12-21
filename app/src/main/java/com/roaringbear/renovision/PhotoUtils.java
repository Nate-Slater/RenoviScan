package com.roaringbear.renovision;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public final class PhotoUtils {
    private PhotoUtils() {}

    public static String copyToProject(Context context, Uri source) throws IOException {
        File directory = new File(context.getFilesDir(), "photos");
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IOException("Could not create photo storage");
        }
        File destination = new File(directory, "current-room.jpg");
        File temporary = new File(directory, "current-room.tmp");
        InputStream input = context.getContentResolver().openInputStream(source);
        if (input == null) throw new IOException("Could not open selected photo");
        try (InputStream in = input; FileOutputStream out = new FileOutputStream(temporary)) {
            byte[] buffer = new byte[64 * 1024];
            int count;
            while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            out.flush();
        }
        if (!temporary.renameTo(destination)) {
            if (!destination.delete() || !temporary.renameTo(destination)) {
                temporary.delete();
                throw new IOException("Could not save project photo");
            }
        }
        return destination.getAbsolutePath();
    }

    public static Bitmap decodeUpright(String path, int maxDimension) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
        int sample = 1;
        int largest = Math.max(bounds.outWidth, bounds.outHeight);
        while (largest / sample > maxDimension) sample *= 2;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        Bitmap decoded = BitmapFactory.decodeFile(path, options);
        if (decoded == null) return null;
        int rotation = 0;
        try {
            ExifInterface exif = new ExifInterface(path);
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL);
            if (orientation == ExifInterface.ORIENTATION_ROTATE_90) rotation = 90;
            else if (orientation == ExifInterface.ORIENTATION_ROTATE_180) rotation = 180;
            else if (orientation == ExifInterface.ORIENTATION_ROTATE_270) rotation = 270;
            else if (orientation == ExifInterface.ORIENTATION_TRANSPOSE) return flip(decoded, true, 90);
            else if (orientation == ExifInterface.ORIENTATION_TRANSVERSE) return flip(decoded, true, 270);
            else if (orientation == ExifInterface.ORIENTATION_FLIP_HORIZONTAL) return flip(decoded, true, 0);
            else if (orientation == ExifInterface.ORIENTATION_FLIP_VERTICAL) return flip(decoded, false, 180);
        } catch (IOException ignored) {
            // A missing EXIF block is valid for imported images.
        }
        if (rotation == 0) return decoded;
        Matrix matrix = new Matrix();
        matrix.postRotate(rotation);
        Bitmap rotated = Bitmap.createBitmap(decoded, 0, 0,
                decoded.getWidth(), decoded.getHeight(), matrix, true);
        if (rotated != decoded) decoded.recycle();
        return rotated;
    }

    private static Bitmap flip(Bitmap source, boolean horizontal, int rotation) {
        Matrix matrix = new Matrix();
        if (horizontal) matrix.postScale(-1, 1);
        else matrix.postScale(1, -1);
        matrix.postRotate(rotation);
        Bitmap result = Bitmap.createBitmap(source, 0, 0,
                source.getWidth(), source.getHeight(), matrix, true);
        if (result != source) source.recycle();
        return result;
    }
}
