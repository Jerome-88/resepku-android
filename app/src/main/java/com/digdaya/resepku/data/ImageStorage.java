package com.digdaya.resepku.data;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;

import androidx.exifinterface.media.ExifInterface;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

/**
 * Menyimpan foto resep di penyimpanan internal aplikasi ({@code files/images/}).
 * Database hanya menyimpan path file-nya, bukan isi gambarnya.
 */
public final class ImageStorage {

    /** Sisi terpanjang foto setelah diperkecil, supaya database & storage tetap ringan. */
    private static final int MAX_SIZE = 1280;
    private static final int JPEG_QUALITY = 85;

    private ImageStorage() {
    }

    public static File imagesDir(Context context) {
        File dir = new File(context.getFilesDir(), "images");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("Tidak bisa membuat folder " + dir);
        }
        return dir;
    }

    private static File newImageFile(Context context) {
        return new File(imagesDir(context), UUID.randomUUID() + ".jpg");
    }

    /** Menyalin file dari folder assets apa adanya. */
    static File copyAsset(Context context, String assetPath) throws IOException {
        File out = newImageFile(context);
        try (InputStream in = context.getAssets().open(assetPath);
             OutputStream os = new FileOutputStream(out)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) os.write(buffer, 0, read);
        }
        return out;
    }

    /**
     * Membaca gambar dari {@code uri} (galeri atau kamera), memutar sesuai EXIF,
     * memperkecil ke {@link #MAX_SIZE}, lalu menyimpannya sebagai JPEG.
     * Jalankan di background thread.
     */
    public static File importImage(Context context, Uri uri) throws IOException {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = open(context, uri)) {
            BitmapFactory.decodeStream(in, null, bounds);
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw new IOException("File bukan gambar yang valid");
        }

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = calculateSampleSize(bounds.outWidth, bounds.outHeight);
        Bitmap bitmap;
        try (InputStream in = open(context, uri)) {
            bitmap = BitmapFactory.decodeStream(in, null, opts);
        }
        if (bitmap == null) throw new IOException("Gagal membaca gambar");

        bitmap = scaleDown(bitmap);
        bitmap = rotateFromExif(context, uri, bitmap);

        File out = newImageFile(context);
        try (OutputStream os = new FileOutputStream(out)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, os);
        } finally {
            bitmap.recycle();
        }
        return out;
    }

    /** Menghapus file foto, aman dipanggil dengan path null. */
    public static void delete(String path) {
        if (path == null) return;
        File file = new File(path);
        if (file.exists()) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    private static InputStream open(Context context, Uri uri) throws IOException {
        InputStream in = context.getContentResolver().openInputStream(uri);
        if (in == null) throw new IOException("Tidak bisa membuka " + uri);
        return in;
    }

    private static int calculateSampleSize(int width, int height) {
        int sample = 1;
        while (Math.max(width, height) / (sample * 2) >= MAX_SIZE) sample *= 2;
        return sample;
    }

    private static Bitmap scaleDown(Bitmap src) {
        int longest = Math.max(src.getWidth(), src.getHeight());
        if (longest <= MAX_SIZE) return src;
        float ratio = (float) MAX_SIZE / longest;
        Bitmap scaled = Bitmap.createScaledBitmap(src,
                Math.round(src.getWidth() * ratio), Math.round(src.getHeight() * ratio), true);
        if (scaled != src) src.recycle();
        return scaled;
    }

    private static Bitmap rotateFromExif(Context context, Uri uri, Bitmap src) {
        int degrees;
        try (InputStream in = open(context, uri)) {
            int orientation = new ExifInterface(in).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            switch (orientation) {
                case ExifInterface.ORIENTATION_ROTATE_90: degrees = 90; break;
                case ExifInterface.ORIENTATION_ROTATE_180: degrees = 180; break;
                case ExifInterface.ORIENTATION_ROTATE_270: degrees = 270; break;
                default: return src;
            }
        } catch (IOException e) {
            return src;
        }
        Matrix matrix = new Matrix();
        matrix.postRotate(degrees);
        Bitmap rotated = Bitmap.createBitmap(src, 0, 0, src.getWidth(), src.getHeight(), matrix, true);
        if (rotated != src) src.recycle();
        return rotated;
    }
}
