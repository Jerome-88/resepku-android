package com.digdaya.resepku.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.drawable.DrawableCompat;

import com.digdaya.resepku.R;
import com.digdaya.resepku.data.Recipe;
import com.digdaya.resepku.data.RecipeRepository;
import com.digdaya.resepku.databinding.ActivityDetailBinding;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/** Menampilkan foto, bahan, dan langkah memasak dari satu resep. */
public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_RECIPE_ID = "recipe_id";

    private static final String EXTRA_ONLINE_NAME = "online_name";
    private static final String EXTRA_ONLINE_CATEGORY = "online_category";
    private static final String EXTRA_ONLINE_DESCRIPTION = "online_description";
    private static final String EXTRA_ONLINE_INGREDIENTS = "online_ingredients";
    private static final String EXTRA_ONLINE_STEPS = "online_steps";
    private static final String STATE_RECIPE_ID = "state_recipe_id";

    private ActivityDetailBinding binding;
    private RecipeRepository repository;
    private long recipeId;
    private Recipe recipe;
    /** True kalau resep berasal dari TheMealDB dan belum disimpan ke database. */
    private boolean online;
    private boolean savingOnline;

    /** Membuka detail untuk resep hasil API (belum ada di database, tanpa foto). */
    public static Intent onlineIntent(Context context, Recipe recipe) {
        return new Intent(context, DetailActivity.class)
                .putExtra(EXTRA_ONLINE_NAME, recipe.getName())
                .putExtra(EXTRA_ONLINE_CATEGORY, recipe.getCategory())
                .putExtra(EXTRA_ONLINE_DESCRIPTION, recipe.getDescription())
                .putExtra(EXTRA_ONLINE_INGREDIENTS, recipe.getIngredients())
                .putExtra(EXTRA_ONLINE_STEPS, recipe.getSteps());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        InsetsHelper.applySystemBarPadding(binding.main);

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        repository = RecipeRepository.get(this);
        recipeId = getIntent().getLongExtra(EXTRA_RECIPE_ID, 0);
        if (savedInstanceState != null) {
            // Resep online yang sudah disimpan tetap dianggap resep lokal setelah rotasi layar.
            recipeId = savedInstanceState.getLong(STATE_RECIPE_ID, recipeId);
        }
        Intent intent = getIntent();
        online = recipeId == 0 && intent.hasExtra(EXTRA_ONLINE_NAME);
        if (online) {
            recipe = new Recipe(intent.getStringExtra(EXTRA_ONLINE_NAME),
                    intent.getStringExtra(EXTRA_ONLINE_CATEGORY),
                    intent.getStringExtra(EXTRA_ONLINE_DESCRIPTION),
                    intent.getStringExtra(EXTRA_ONLINE_INGREDIENTS),
                    intent.getStringExtra(EXTRA_ONLINE_STEPS), null);
            bind(recipe);
        }

        // Ikon toolbar putih saat foto terbuka, kembali ke warna tema saat toolbar menutup.
        binding.appBar.addOnOffsetChangedListener((appBar, offset) -> {
            boolean collapsed = appBar.getHeight() + offset
                    < binding.collapsingToolbar.getScrimVisibleHeightTrigger();
            if (collapsed != toolbarCollapsed) {
                toolbarCollapsed = collapsed;
                tintToolbarIcons();
            }
        });
    }

    private boolean toolbarCollapsed = false;
    private boolean hasImage = true;

    private void tintToolbarIcons() {
        int color = toolbarCollapsed || !hasImage
                ? MaterialColors.getColor(binding.toolbar, com.google.android.material.R.attr.colorOnSurface)
                : Color.WHITE;
        binding.toolbar.setNavigationIconTint(color);
        Menu menu = binding.toolbar.getMenu();
        for (int i = 0; i < menu.size(); i++) {
            Drawable icon = menu.getItem(i).getIcon();
            if (icon != null) {
                icon = DrawableCompat.wrap(icon.mutate());
                DrawableCompat.setTint(icon, color);
                menu.getItem(i).setIcon(icon);
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(STATE_RECIPE_ID, recipeId);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (online) return; // resep online sudah lengkap dari Intent
        // Dimuat di onResume supaya perubahan dari halaman edit langsung terlihat.
        repository.getById(recipeId, new RecipeRepository.Callback<Recipe>() {
            @Override
            public void onSuccess(Recipe result) {
                if (isDestroyed()) return;
                if (result == null) {
                    Toast.makeText(DetailActivity.this, R.string.recipe_not_found, Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                recipe = result;
                bind(result);
            }
        });
    }

    private void bind(Recipe r) {
        binding.collapsingToolbar.setTitle(r.getName());
        applyHeader(r.getImagePath());

        binding.category.setText(r.getCategory());
        binding.category.setVisibility(TextUtils.isEmpty(r.getCategory()) ? View.GONE : View.VISIBLE);
        binding.description.setText(r.getDescription());
        binding.description.setVisibility(TextUtils.isEmpty(r.getDescription()) ? View.GONE : View.VISIBLE);

        fillList(binding.ingredientsContainer, r.getIngredientList(), false);
        fillList(binding.stepsContainer, r.getStepList(), true);
        invalidateOptionsMenu();
    }

    /**
     * Dengan foto: header besar dengan foto & judul putih. Tanpa foto (misalnya resep dari API):
     * header polos lebih pendek dengan judul berwarna teks biasa.
     */
    private void applyHeader(String imagePath) {
        hasImage = imagePath != null;
        int textColor = MaterialColors.getColor(binding.toolbar,
                com.google.android.material.R.attr.colorOnSurface);
        binding.image.setVisibility(hasImage ? View.VISIBLE : View.GONE);
        binding.scrim.setVisibility(hasImage ? View.VISIBLE : View.GONE);
        binding.collapsingToolbar.setExpandedTitleColor(hasImage ? Color.WHITE : textColor);
        android.view.ViewGroup.LayoutParams lp = binding.appBar.getLayoutParams();
        lp.height = getResources().getDimensionPixelSize(
                hasImage ? R.dimen.detail_header_photo : R.dimen.detail_header_plain);
        binding.appBar.setLayoutParams(lp);
        if (hasImage) RecipeAdapter.loadImage(binding.image, imagePath);
        tintToolbarIcons();
    }

    private void fillList(LinearLayout container, List<String> items, boolean numbered) {
        container.removeAllViews();
        LayoutInflater inflater = getLayoutInflater();
        int layout = numbered ? R.layout.item_step : R.layout.item_ingredient;
        for (int i = 0; i < items.size(); i++) {
            View row = inflater.inflate(layout, container, false);
            ((TextView) row.findViewById(R.id.text)).setText(items.get(i));
            if (numbered) ((TextView) row.findViewById(R.id.number)).setText(String.valueOf(i + 1));
            container.addView(row);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_detail, menu);
        binding.toolbar.post(this::tintToolbarIcons);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        boolean loaded = recipe != null && !online;
        menu.findItem(R.id.action_edit).setVisible(loaded);
        menu.findItem(R.id.action_delete).setVisible(loaded);
        menu.findItem(R.id.action_save_online).setVisible(online);
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            getOnBackPressedDispatcher().onBackPressed();
            return true;
        } else if (id == R.id.action_edit) {
            Intent intent = new Intent(this, EditRecipeActivity.class);
            intent.putExtra(EditRecipeActivity.EXTRA_RECIPE_ID, recipeId);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_delete) {
            confirmDelete();
            return true;
        } else if (id == R.id.action_save_online) {
            saveOnlineRecipe();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** Menyimpan resep dari TheMealDB ke database lokal, setelah itu bisa diubah/dihapus seperti resep biasa. */
    private void saveOnlineRecipe() {
        if (!online || savingOnline || recipe == null) return;
        savingOnline = true;
        recipe.setCreatedAt(System.currentTimeMillis());
        repository.save(recipe, new RecipeRepository.Callback<Long>() {
            @Override
            public void onSuccess(Long id) {
                savingOnline = false;
                if (isDestroyed()) return;
                recipeId = id;
                recipe.setId(id);
                online = false;
                invalidateOptionsMenu();
                Toast.makeText(DetailActivity.this, R.string.saved_online, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(Exception e) {
                savingOnline = false;
                if (isDestroyed()) return;
                Toast.makeText(DetailActivity.this, R.string.error_save, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmDelete() {
        if (recipe == null) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, recipe.getName()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.action_delete, (d, w) ->
                        repository.delete(recipe, new RecipeRepository.Callback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                Toast.makeText(getApplicationContext(), R.string.deleted, Toast.LENGTH_SHORT).show();
                                finish();
                            }
                        }))
                .show();
    }
}
