package com.digdaya.resepku.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Pintu masuk tunggal ke data resep. Query SQLite dan operasi file dijalankan di
 * background thread, hasilnya dikirim balik ke main thread lewat {@link Callback}.
 */
public final class RecipeRepository {

    public interface Callback<T> {
        void onSuccess(T result);

        default void onError(Exception e) {
        }
    }

    private static volatile RecipeRepository instance;

    private final Context appContext;
    private final RecipeDbHelper db;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    /** Executor terpisah untuk network supaya query SQLite tidak ikut menunggu API. */
    private final ExecutorService networkExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private RecipeRepository(Context context) {
        appContext = context.getApplicationContext();
        db = new RecipeDbHelper(appContext);
    }

    public static RecipeRepository get(Context context) {
        if (instance == null) {
            synchronized (RecipeRepository.class) {
                if (instance == null) instance = new RecipeRepository(context);
            }
        }
        return instance;
    }

    public void getAll(String query, Callback<List<Recipe>> callback) {
        run(() -> db.getAll(query), callback);
    }

    public void getById(long id, Callback<Recipe> callback) {
        run(() -> db.getById(id), callback);
    }

    /** Menyimpan resep: insert kalau id = 0, selain itu update. Mengembalikan id resep. */
    public void save(Recipe recipe, Callback<Long> callback) {
        run(() -> {
            if (recipe.getId() == 0) return db.insert(recipe);
            db.update(recipe);
            return recipe.getId();
        }, callback);
    }

    /** Menghapus resep beserta file fotonya. */
    public void delete(Recipe recipe, Callback<Void> callback) {
        run(() -> {
            db.delete(recipe.getId());
            ImageStorage.delete(recipe.getImagePath());
            return null;
        }, callback);
    }

    /** Menyalin foto dari galeri/kamera ke penyimpanan aplikasi, mengembalikan path-nya. */
    public void importImage(android.net.Uri uri, Callback<String> callback) {
        run(() -> ImageStorage.importImage(appContext, uri).getAbsolutePath(), callback);
    }

    /** Mencari resep di TheMealDB (untuk menu yang belum ada di database lokal). */
    public void searchOnline(String query, Callback<List<Recipe>> callback) {
        run(networkExecutor, () -> MealDbApi.search(query), callback);
    }

    public void deleteImage(String path) {
        if (path == null) return;
        executor.execute(() -> ImageStorage.delete(path));
    }

    private <T> void run(Callable<T> task, Callback<T> callback) {
        run(executor, task, callback);
    }

    private <T> void run(ExecutorService target, Callable<T> task, Callback<T> callback) {
        target.execute(() -> {
            try {
                T result = task.call();
                mainHandler.post(() -> callback.onSuccess(result));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e));
            }
        });
    }
}
