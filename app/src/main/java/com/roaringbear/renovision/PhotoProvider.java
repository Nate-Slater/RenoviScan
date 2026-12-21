package com.roaringbear.renovision;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.UriMatcher;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileNotFoundException;

/** App-private camera output URI; no storage permission or AndroidX dependency. */
public final class PhotoProvider extends ContentProvider {
    private static final String AUTHORITY = "com.roaringbear.renovision.photos";
    private static final int CAPTURE = 1;
    private static final UriMatcher MATCHER = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        MATCHER.addURI(AUTHORITY, "capture.jpg", CAPTURE);
    }

    public static Uri newCaptureUri(Context context) {
        File directory = new File(context.getFilesDir(), "captures");
        if (!directory.exists()) directory.mkdirs();
        return new Uri.Builder().scheme("content").authority(AUTHORITY)
                .appendPath("capture.jpg").build();
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        if (MATCHER.match(uri) != CAPTURE) throw new FileNotFoundException("Unknown URI");
        Context context = getContext();
        if (context == null) throw new FileNotFoundException("No context");
        File directory = new File(context.getFilesDir(), "captures");
        if (!directory.exists() && !directory.mkdirs()) {
            throw new FileNotFoundException("Cannot create capture directory");
        }
        File file = new File(directory, "capture.jpg");
        int flags;
        if (mode.contains("w")) flags = ParcelFileDescriptor.MODE_READ_WRITE
                | ParcelFileDescriptor.MODE_CREATE | ParcelFileDescriptor.MODE_TRUNCATE;
        else if (mode.contains("r")) flags = ParcelFileDescriptor.MODE_READ_ONLY;
        else throw new FileNotFoundException("Unsupported mode");
        return ParcelFileDescriptor.open(file, flags);
    }

    @Override
    public String getType(Uri uri) {
        return "image/jpeg";
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException("Read and write only");
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }
}
