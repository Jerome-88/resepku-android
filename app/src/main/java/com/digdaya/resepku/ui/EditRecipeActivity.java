package com.digdaya.resepku.ui;

import android.content.ActivityNotFoundException;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.digdaya.resepku.R;
import com.digdaya.resepku.data.Recipe;
import com.digdaya.resepku.data.RecipeRepository;
import com.digdaya.resepku.databinding.ActivityEditRecipeBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.util.Objects;

/**
 * Form untuk menambah resep baru atau mengubah resep yang sudah ada
 * (kirim {@link #EXTRA_RECIPE_ID} untuk mode ubah).
 */
public class EditRecipeActivity extends AppCompatActivity {

    public static final String EXTRA_RECIPE_ID = "recipe_id";

    private static final String STATE_LOADED = "loaded";
    private static final String STATE_ORIGINAL_IMAGE = "original_image";
    private static final String STATE_CURRENT_IMAGE = "current_image";
    private static final String STATE_CAMERA_URI = "camera_uri";
    private static final String STATE_CREATED_AT = "created_at";
    private static final String STATE_SNAPSHOT = "snapshot";

    private ActivityEditRecipeBinding binding;
    private RecipeRepository repository;

    private long recipeId;
    private long createdAt;
    private boolean loaded;
    private boolean saving;
    /** Foto yang tersimpan di database sebelum diedit. */
    private String originalImagePath;
    /** Foto yang sedang ditampilkan di form (bisa sama dengan original). */
    private String currentImagePath;
    private Uri cameraUri;
    /** Isi form saat pertama dimuat, untuk mendeteksi perubahan yang belum disimpan. */
    private String initialSnapshot = "";

    private final ActivityResultLauncher<PickVisualMediaRequest> pickImage =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) importImage(uri);
            });

    private final ActivityResultLauncher<Uri> takePicture =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (Boolean.TRUE.equals(success) && cameraUri != null) importImage(cameraUri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityEditRecipeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        InsetsHelper.applySystemBarPadding(binding.main);

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        repository = RecipeRepository.get(this);
        recipeId = getIntent().getLongExtra(EXTRA_RECIPE_ID, 0);
        binding.toolbar.setTitle(recipeId == 0 ? R.string.title_add : R.string.title_edit);

        binding.imageCard.setOnClickListener(v -> chooseImageSource());
        binding.changeImageButton.setOnClickListener(v -> chooseImageSource());
        binding.saveButton.setOnClickListener(v -> save());
        clearErrorOnType(binding.nameLayout, binding.nameInput);
        clearErrorOnType(binding.ingredientsLayout, binding.ingredientsInput);
        clearErrorOnType(binding.stepsLayout, binding.stepsInput);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                attemptClose();
            }
        });

        if (savedInstanceState != null) {
            // Teks di form dipulihkan otomatis oleh EditText; sisanya dari bundle.
            loaded = savedInstanceState.getBoolean(STATE_LOADED);
            originalImagePath = savedInstanceState.getString(STATE_ORIGINAL_IMAGE);
            currentImagePath = savedInstanceState.getString(STATE_CURRENT_IMAGE);
            String camera = savedInstanceState.getString(STATE_CAMERA_URI);
            cameraUri = camera == null ? null : Uri.parse(camera);
            createdAt = savedInstanceState.getLong(STATE_CREATED_AT);
            initialSnapshot = savedInstanceState.getString(STATE_SNAPSHOT, "");
            showImage(currentImagePath);
        }
        if (!loaded) {
            if (recipeId == 0) {
                loaded = true;
                showImage(null);
                initialSnapshot = snapshot();
            } else {
                loadRecipe();
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_LOADED, loaded);
        outState.putString(STATE_ORIGINAL_IMAGE, originalImagePath);
        outState.putString(STATE_CURRENT_IMAGE, currentImagePath);
        outState.putString(STATE_CAMERA_URI, cameraUri == null ? null : cameraUri.toString());
        outState.putLong(STATE_CREATED_AT, createdAt);
        outState.putString(STATE_SNAPSHOT, initialSnapshot);
    }

    private void loadRecipe() {
        setBusy(true);
        repository.getById(recipeId, new RecipeRepository.Callback<Recipe>() {
            @Override
            public void onSuccess(Recipe r) {
                if (isDestroyed()) return;
                setBusy(false);
                if (r == null) {
                    Toast.makeText(EditRecipeActivity.this, R.string.recipe_not_found, Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                binding.nameInput.setText(r.getName());
                binding.categoryInput.setText(r.getCategory());
                binding.descriptionInput.setText(r.getDescription());
                binding.ingredientsInput.setText(r.getIngredients());
                binding.stepsInput.setText(r.getSteps());
                createdAt = r.getCreatedAt();
                originalImagePath = r.getImagePath();
                currentImagePath = originalImagePath;
                showImage(currentImagePath);
                loaded = true;
                initialSnapshot = snapshot();
            }

            @Override
            public void onError(Exception e) {
                if (isDestroyed()) return;
                setBusy(false);
                Toast.makeText(EditRecipeActivity.this, R.string.recipe_not_found, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    // ------------------------------------------------------------- foto

    private void chooseImageSource() {
        if (saving) return;
        CharSequence[] options = {getString(R.string.source_camera), getString(R.string.source_gallery)};
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.choose_image_source)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) openCamera();
                    else openGallery();
                })
                .show();
    }

    private void openGallery() {
        pickImage.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build());
    }

    private void openCamera() {
        File dir = new File(getCacheDir(), "camera");
        if (!dir.exists() && !dir.mkdirs()) {
            Toast.makeText(this, R.string.error_image, Toast.LENGTH_SHORT).show();
            return;
        }
        File photo = new File(dir, "capture.jpg");
        cameraUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photo);
        try {
            takePicture.launch(cameraUri);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.error_no_camera, Toast.LENGTH_SHORT).show();
        }
    }

    private void importImage(Uri uri) {
        setBusy(true);
        repository.importImage(uri, new RecipeRepository.Callback<String>() {
            @Override
            public void onSuccess(String path) {
                if (isDestroyed()) {
                    repository.deleteImage(path);
                    return;
                }
                setBusy(false);
                // Foto baru menggantikan foto sementara sebelumnya (bukan foto asli di DB).
                discardPendingImage();
                currentImagePath = path;
                showImage(path);
            }

            @Override
            public void onError(Exception e) {
                if (isDestroyed()) return;
                setBusy(false);
                Toast.makeText(EditRecipeActivity.this, R.string.error_image, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showImage(String path) {
        boolean hasImage = path != null;
        binding.image.setVisibility(hasImage ? View.VISIBLE : View.GONE);
        binding.imageHint.setVisibility(hasImage ? View.GONE : View.VISIBLE);
        binding.changeImageButton.setVisibility(hasImage ? View.VISIBLE : View.GONE);
        if (hasImage) RecipeAdapter.loadImage(binding.image, path);
    }

    /** Menghapus foto yang baru dipilih tapi belum tersimpan ke database. */
    private void discardPendingImage() {
        if (currentImagePath != null && !currentImagePath.equals(originalImagePath)) {
            repository.deleteImage(currentImagePath);
        }
    }

    // ------------------------------------------------------------ simpan

    private void save() {
        if (saving || !loaded) return;
        String name = text(binding.nameInput);
        String ingredients = text(binding.ingredientsInput);
        String steps = text(binding.stepsInput);

        boolean valid = true;
        if (name.isEmpty()) {
            binding.nameLayout.setError(getString(R.string.error_required));
            valid = false;
        }
        if (Recipe.splitLines(ingredients).isEmpty()) {
            binding.ingredientsLayout.setError(getString(R.string.error_required));
            valid = false;
        }
        if (Recipe.splitLines(steps).isEmpty()) {
            binding.stepsLayout.setError(getString(R.string.error_required));
            valid = false;
        }
        if (!valid) return;

        Recipe recipe = new Recipe(name, text(binding.categoryInput), text(binding.descriptionInput),
                ingredients, steps, currentImagePath);
        if (recipeId != 0) {
            recipe.setId(recipeId);
            recipe.setCreatedAt(createdAt);
        }

        setBusy(true);
        repository.save(recipe, new RecipeRepository.Callback<Long>() {
            @Override
            public void onSuccess(Long id) {
                // Foto lama sudah tidak dipakai lagi setelah diganti.
                if (originalImagePath != null && !originalImagePath.equals(currentImagePath)) {
                    repository.deleteImage(originalImagePath);
                }
                Toast.makeText(getApplicationContext(), R.string.saved, Toast.LENGTH_SHORT).show();
                RecipeNotifications.showRecipeSaved(getApplicationContext(), id, recipe.getName(), recipeId == 0);
                finish();
            }

            @Override
            public void onError(Exception e) {
                if (isDestroyed()) return;
                setBusy(false);
                Toast.makeText(EditRecipeActivity.this, R.string.error_save, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ------------------------------------------------------------- tutup

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            attemptClose();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void attemptClose() {
        if (saving) return;
        if (!hasUnsavedChanges()) {
            finish();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.discard_title)
                .setMessage(R.string.discard_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.discard, (d, w) -> {
                    discardPendingImage();
                    finish();
                })
                .show();
    }

    private boolean hasUnsavedChanges() {
        if (!loaded) return false;
        return !Objects.equals(currentImagePath, originalImagePath)
                || !initialSnapshot.equals(snapshot());
    }

    private String snapshot() {
        return TextUtils.join("\u0000", new String[]{
                text(binding.nameInput), text(binding.categoryInput), text(binding.descriptionInput),
                text(binding.ingredientsInput), text(binding.stepsInput)});
    }

    // ------------------------------------------------------------ helper

    private void setBusy(boolean busy) {
        saving = busy;
        binding.progress.setVisibility(busy ? View.VISIBLE : View.GONE);
        binding.saveButton.setEnabled(!busy);
    }

    private static String text(TextInputEditText input) {
        Editable e = input.getText();
        return e == null ? "" : e.toString().trim();
    }

    private static void clearErrorOnType(TextInputLayout layout, TextInputEditText input) {
        input.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                layout.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }
}
