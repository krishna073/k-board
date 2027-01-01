package com.krishna.kboard;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.File;
import java.io.FileNotFoundException;

/** Minimal FileProvider (no AndroidX): update APK + one shared GIF. */
public class ApkProvider extends ContentProvider {
    public static final String AUTHORITY = "com.krishna.kboard.fileprovider";
    public static final String FILE_NAME = "KBoard-update.apk";

    public static File updateFile(android.content.Context ctx) {
        File dir = new File(ctx.getCacheDir(), "updates");
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, FILE_NAME);
    }

    public static Uri updateUri() {
        return Uri.parse("content://" + AUTHORITY + "/" + FILE_NAME);
    }

    public static final String GIF_NAME = "share.gif";
    public static File gifFile(android.content.Context ctx) {
        File dir = new File(ctx.getCacheDir(), "gifs");
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, GIF_NAME);
    }
    public static Uri gifUri() {
        return Uri.parse("content://" + AUTHORITY + "/" + GIF_NAME);
    }

    public static final String KITCHEN_NAME = "emoji-kitchen.png";
    public static File kitchenFile(android.content.Context ctx) {
        File dir = new File(ctx.getCacheDir(), "kitchen");
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, KITCHEN_NAME);
    }
    public static Uri kitchenUri() {
        return Uri.parse("content://" + AUTHORITY + "/" + KITCHEN_NAME);
    }
    private File fileFor(Uri uri) {
        String name = uri.getLastPathSegment();
        if (FILE_NAME.equals(name)) return updateFile(getContext());
        if (GIF_NAME.equals(name)) return gifFile(getContext());
        if (KITCHEN_NAME.equals(name)) return kitchenFile(getContext());
        return null;
    }

    @Override public boolean onCreate() { return true; }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        File file = fileFor(uri);
        if (file == null || !file.exists())
            throw new FileNotFoundException(uri.toString());
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override public String getType(Uri uri) {
        String name = uri.getLastPathSegment();
        if (GIF_NAME.equals(name)) return "image/gif";
        if (KITCHEN_NAME.equals(name)) return "image/png";
        return "application/vnd.android.package-archive";
    }

    @Override
    public Cursor query(Uri uri, String[] p, String s, String[] a, String o) {
        File file = fileFor(uri);
        if (file == null) file = updateFile(getContext());
        MatrixCursor c = new MatrixCursor(
                new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE});
        c.addRow(new Object[]{file.getName(), file.exists() ? file.length() : 0L});
        return c;
    }

    @Override public Uri insert(Uri uri, ContentValues v) { return null; }
    @Override public int delete(Uri uri, String s, String[] a) { return 0; }
    @Override public int update(Uri uri, ContentValues v, String s, String[] a) { return 0; }
}
