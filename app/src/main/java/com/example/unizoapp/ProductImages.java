/*
 * Projet : UNIZO
 * Fichier : ProductImages.java
 * Description : Import et affichage des photos de produits
 * Lot C : Détails, favoris, publication
 */
package com.example.unizoapp;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.util.LruCache;
import android.widget.ImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

/**
 * Une photo de produit est soit un nom de drawable ("ic_camera"),
 * soit le chemin absolu d'un fichier importé depuis la galerie.
 */
final class ProductImages {

    private static final int MAX_SIZE_PX = 1024;
    private static final String FOLDER = "product_photos";

    private static final LruCache<String, Bitmap> CACHE =
            new LruCache<String, Bitmap>(16 * 1024 * 1024) {
                @Override
                protected int sizeOf(String key, Bitmap value) {
                    return value.getByteCount();
                }
            };

    private ProductImages() {}

    /** Affiche la photo du produit, ou l'icône appareil photo si elle est absente. */
    static void load(ImageView view, String imageUrl) {
        Bitmap photo = isFile(imageUrl) ? getBitmap(imageUrl) : null;
        if (photo != null) {
            view.setPadding(0, 0, 0, 0);
            view.setScaleType(ImageView.ScaleType.CENTER_CROP);
            view.setImageBitmap(photo);
            return;
        }

        Context context = view.getContext();
        int resId = 0;
        if (imageUrl != null && !imageUrl.isEmpty() && !isFile(imageUrl)) {
            resId = context.getResources().getIdentifier(
                    imageUrl, "drawable", context.getPackageName());
        }
        int padding = context.getResources().getDimensionPixelSize(R.dimen.spacing_16);
        view.setPadding(padding, padding, padding, padding);
        view.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        view.setImageResource(resId != 0 ? resId : R.drawable.ic_camera);
    }

    /**
     * Copie la photo choisie dans l'application, réduite et bien orientée.
     * À appeler hors du thread principal.
     *
     * @return le chemin absolu du fichier créé
     */
    static String importPhoto(Context context, Uri uri) throws IOException {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        try (InputStream in = open(context, uri)) {
            BitmapFactory.decodeStream(in, null, options);
        }

        int largest = Math.max(options.outWidth, options.outHeight);
        int sample = 1;
        while (largest / (sample * 2) >= MAX_SIZE_PX) {
            sample *= 2;
        }
        options.inJustDecodeBounds = false;
        options.inSampleSize = sample;

        Bitmap decoded;
        try (InputStream in = open(context, uri)) {
            decoded = BitmapFactory.decodeStream(in, null, options);
        }
        if (decoded == null) {
            throw new IOException("Image illisible");
        }

        Matrix matrix = new Matrix();
        float scale = Math.min(1f,
                (float) MAX_SIZE_PX / Math.max(decoded.getWidth(), decoded.getHeight()));
        matrix.postScale(scale, scale);
        matrix.postRotate(readRotation(context, uri));
        Bitmap photo = Bitmap.createBitmap(
                decoded, 0, 0, decoded.getWidth(), decoded.getHeight(), matrix, true);

        // Dossier cache : les annonces sont elles aussi en mémoire tant que Firebase n'est pas branché
        File folder = new File(context.getCacheDir(), FOLDER);
        if (!folder.isDirectory() && !folder.mkdirs()) {
            throw new IOException("Dossier photos indisponible");
        }
        File file = new File(folder, UUID.randomUUID() + ".jpg");
        try (FileOutputStream out = new FileOutputStream(file)) {
            if (!photo.compress(Bitmap.CompressFormat.JPEG, 85, out)) {
                throw new IOException("Enregistrement impossible");
            }
        }
        CACHE.put(file.getAbsolutePath(), photo);
        return file.getAbsolutePath();
    }

    static void delete(String path) {
        if (isFile(path)) {
            CACHE.remove(path);
            //noinspection ResultOfMethodCallIgnored
            new File(path).delete();
        }
    }

    private static boolean isFile(String imageUrl) {
        return imageUrl != null && imageUrl.startsWith("/");
    }

    private static Bitmap getBitmap(String path) {
        Bitmap bitmap = CACHE.get(path);
        if (bitmap == null) {
            bitmap = BitmapFactory.decodeFile(path);
            if (bitmap != null) {
                CACHE.put(path, bitmap);
            }
        }
        return bitmap;
    }

    private static InputStream open(Context context, Uri uri) throws IOException {
        InputStream in = context.getContentResolver().openInputStream(uri);
        if (in == null) {
            throw new IOException("Photo inaccessible");
        }
        return in;
    }

    private static int readRotation(Context context, Uri uri) {
        try (InputStream in = open(context, uri)) {
            int orientation = new ExifInterface(in).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            switch (orientation) {
                case ExifInterface.ORIENTATION_ROTATE_90:
                    return 90;
                case ExifInterface.ORIENTATION_ROTATE_180:
                    return 180;
                case ExifInterface.ORIENTATION_ROTATE_270:
                    return 270;
                default:
                    return 0;
            }
        } catch (IOException e) {
            return 0; // Pas de données EXIF : on garde l'orientation d'origine
        }
    }
}
