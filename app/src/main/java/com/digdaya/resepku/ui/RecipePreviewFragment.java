package com.digdaya.resepku.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.digdaya.resepku.R;
import com.digdaya.resepku.data.Recipe;
import com.digdaya.resepku.data.RecipeRepository;
import com.digdaya.resepku.databinding.FragmentRecipePreviewBinding;

/**
 * Fragment BAWAH: menampilkan isi resep yang dipilih di {@link RecipeListFragment}.
 * Id resep diterima lewat Fragment Result API, lalu datanya diambil dari SQLite.
 */
public class RecipePreviewFragment extends Fragment {

    private static final String STATE_RECIPE_ID = "recipe_id";

    private FragmentRecipePreviewBinding binding;
    /** 0 berarti belum ada resep yang dipilih. */
    private long recipeId;

    public RecipePreviewFragment() {
        super(R.layout.fragment_recipe_preview);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentRecipePreviewBinding.bind(view);
        if (savedInstanceState != null) recipeId = savedInstanceState.getLong(STATE_RECIPE_ID);

        // Dengarkan pilihan dari fragment atas. getViewLifecycleOwner() supaya listener
        // otomatis berhenti saat view fragment ini dihancurkan.
        getParentFragmentManager().setFragmentResultListener(
                RecipeListFragment.RESULT_RECIPE_SELECTED, getViewLifecycleOwner(),
                (key, result) -> {
                    recipeId = result.getLong(RecipeListFragment.KEY_RECIPE_ID);
                    binding.content.scrollTo(0, 0);
                    loadRecipe();
                });

        binding.openButton.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), DetailActivity.class);
            intent.putExtra(DetailActivity.EXTRA_RECIPE_ID, recipeId);
            startActivity(intent);
        });

        showEmpty();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Muat ulang kalau resep diubah atau dihapus dari halaman detail.
        if (recipeId != 0) loadRecipe();
    }

    private void loadRecipe() {
        final long id = recipeId;
        RecipeRepository.get(requireContext()).getById(id, new RecipeRepository.Callback<Recipe>() {
            @Override
            public void onSuccess(Recipe recipe) {
                if (binding == null || id != recipeId) return; // view sudah hilang / pilihan sudah berganti
                if (recipe == null) {
                    recipeId = 0; // resepnya sudah dihapus
                    showEmpty();
                    return;
                }
                bind(recipe);
            }
        });
    }

    private void bind(Recipe recipe) {
        binding.empty.setVisibility(View.GONE);
        binding.content.setVisibility(View.VISIBLE);
        binding.name.setText(recipe.getName());
        binding.category.setText(recipe.getCategory());
        binding.category.setVisibility(TextUtils.isEmpty(recipe.getCategory()) ? View.GONE : View.VISIBLE);
        RecipeAdapter.loadImage(binding.image, recipe.getImagePath());
        RecipeViews.fillList(getLayoutInflater(), binding.ingredientsContainer, recipe.getIngredientList(), false);
        RecipeViews.fillList(getLayoutInflater(), binding.stepsContainer, recipe.getStepList(), true);
    }

    private void showEmpty() {
        binding.content.setVisibility(View.GONE);
        binding.empty.setVisibility(View.VISIBLE);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(STATE_RECIPE_ID, recipeId);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
