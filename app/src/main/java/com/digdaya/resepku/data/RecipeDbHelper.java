package com.digdaya.resepku.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses database SQLite resep. Semua method di sini melakukan I/O, jadi panggil
 * dari background thread (lihat {@link RecipeRepository}).
 */
public class RecipeDbHelper extends SQLiteOpenHelper {

    private static final String TAG = "RecipeDbHelper";
    private static final String DATABASE_NAME = "resepku.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE = "recipes";
    public static final String COL_ID = "_id";
    public static final String COL_NAME = "name";
    public static final String COL_CATEGORY = "category";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_INGREDIENTS = "ingredients";
    public static final String COL_STEPS = "steps";
    public static final String COL_IMAGE_PATH = "image_path";
    public static final String COL_CREATED_AT = "created_at";

    private static final String SQL_CREATE = "CREATE TABLE " + TABLE + " ("
            + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_NAME + " TEXT NOT NULL, "
            + COL_CATEGORY + " TEXT, "
            + COL_DESCRIPTION + " TEXT, "
            + COL_INGREDIENTS + " TEXT NOT NULL, "
            + COL_STEPS + " TEXT NOT NULL, "
            + COL_IMAGE_PATH + " TEXT, "
            + COL_CREATED_AT + " INTEGER NOT NULL)";

    private final Context appContext;

    public RecipeDbHelper(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
        this.appContext = context.getApplicationContext();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE);
        insertSeedRecipes(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Versi pertama: belum ada migrasi. Tambahkan ALTER TABLE di sini
        // kalau skema berubah, jangan DROP supaya resep user tidak hilang.
    }

    // ---------------------------------------------------------------- CRUD

    public List<Recipe> getAll(String query) {
        String selection = null;
        String[] args = null;
        if (query != null && !query.trim().isEmpty()) {
            String like = "%" + query.trim() + "%";
            selection = COL_NAME + " LIKE ? OR " + COL_CATEGORY + " LIKE ? OR "
                    + COL_INGREDIENTS + " LIKE ?";
            args = new String[]{like, like, like};
        }
        List<Recipe> recipes = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(TABLE, null, selection, args,
                null, null, COL_CREATED_AT + " DESC")) {
            while (c.moveToNext()) recipes.add(fromCursor(c));
        }
        return recipes;
    }

    public Recipe getById(long id) {
        try (Cursor c = getReadableDatabase().query(TABLE, null, COL_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    public long insert(Recipe recipe) {
        long id = getWritableDatabase().insertOrThrow(TABLE, null, toValues(recipe));
        recipe.setId(id);
        return id;
    }

    public int update(Recipe recipe) {
        return getWritableDatabase().update(TABLE, toValues(recipe), COL_ID + " = ?",
                new String[]{String.valueOf(recipe.getId())});
    }

    public int delete(long id) {
        return getWritableDatabase().delete(TABLE, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    private static ContentValues toValues(Recipe r) {
        ContentValues v = new ContentValues();
        v.put(COL_NAME, r.getName());
        v.put(COL_CATEGORY, r.getCategory());
        v.put(COL_DESCRIPTION, r.getDescription());
        v.put(COL_INGREDIENTS, r.getIngredients());
        v.put(COL_STEPS, r.getSteps());
        v.put(COL_IMAGE_PATH, r.getImagePath());
        v.put(COL_CREATED_AT, r.getCreatedAt());
        return v;
    }

    private static Recipe fromCursor(Cursor c) {
        Recipe r = new Recipe();
        r.setId(c.getLong(c.getColumnIndexOrThrow(COL_ID)));
        r.setName(c.getString(c.getColumnIndexOrThrow(COL_NAME)));
        r.setCategory(c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)));
        r.setDescription(c.getString(c.getColumnIndexOrThrow(COL_DESCRIPTION)));
        r.setIngredients(c.getString(c.getColumnIndexOrThrow(COL_INGREDIENTS)));
        r.setSteps(c.getString(c.getColumnIndexOrThrow(COL_STEPS)));
        r.setImagePath(c.getString(c.getColumnIndexOrThrow(COL_IMAGE_PATH)));
        r.setCreatedAt(c.getLong(c.getColumnIndexOrThrow(COL_CREATED_AT)));
        return r;
    }

    // ---------------------------------------------------------- data awal

    /** Mengisi beberapa resep contoh saat database pertama kali dibuat. */
    private void insertSeedRecipes(SQLiteDatabase db) {
        long now = System.currentTimeMillis();
        Recipe[] seeds = SeedData.recipes();
        String[] assets = SeedData.imageAssets();
        for (int i = 0; i < seeds.length; i++) {
            Recipe r = seeds[i];
            r.setImagePath(copySeedImage(assets[i]));
            // Urutan tampil mengikuti urutan array (yang pertama paling atas).
            r.setCreatedAt(now - i * 1000L);
            db.insert(TABLE, null, toValues(r));
        }
    }

    private String copySeedImage(String assetName) {
        try {
            File file = ImageStorage.copyAsset(appContext, "seed/" + assetName);
            return file.getAbsolutePath();
        } catch (IOException e) {
            Log.w(TAG, "Gagal menyalin gambar contoh " + assetName, e);
            return null;
        }
    }
}
