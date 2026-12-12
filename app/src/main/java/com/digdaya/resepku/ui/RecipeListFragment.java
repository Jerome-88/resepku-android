package com.digdaya.resepku.ui;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.digdaya.resepku.R;
import com.digdaya.resepku.data.Recipe;
import com.digdaya.resepku.data.RecipeRepository;
import com.digdaya.resepku.databinding.FragmentRecipeListBinding;

import java.util.List;

/**
 * Fragment ATAS: daftar resep dari SQLite. Saat resep diketuk, id-nya dikirim
 * ke fragment bawah lewat Fragment Result API (fragment tidak saling memanggil langsung).
 */
public class RecipeListFragment extends Fragment {

    /** Key yang didengarkan {@link RecipePreviewFragment}. */
    public static final String RESULT_RECIPE_SELECTED = "recipe_selected";
    public static final String KEY_RECIPE_ID = "recipe_id";

    private static final String STATE_SELECTED_ID = "selected_id";

    private FragmentRecipeListBinding binding;
    private RecipeRowAdapter adapter;
    private long selectedId;

    public RecipeListFragment() {
        super(R.layout.fragment_recipe_list);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentRecipeListBinding.bind(view);
        if (savedInstanceState != null) selectedId = savedInstanceState.getLong(STATE_SELECTED_ID);

        adapter = new RecipeRowAdapter(this::onRecipeClicked);
        adapter.setSelectedId(selectedId);
        binding.list.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.list.setAdapter(adapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        // Dimuat ulang tiap kembali ke layar ini, supaya hasil tambah/ubah/hapus langsung terlihat.
        RecipeRepository.get(requireContext()).getAll(null, new RecipeRepository.Callback<List<Recipe>>() {
            @Override
            public void onSuccess(List<Recipe> recipes) {
                if (binding == null) return; // view fragment sudah dihancurkan
                adapter.submitList(recipes);
                binding.empty.setVisibility(recipes.isEmpty() ? View.VISIBLE : View.GONE);
            }
        });
    }

    private void onRecipeClicked(Recipe recipe) {
        selectedId = recipe.getId();
        adapter.setSelectedId(selectedId);

        // Kirim id resep ke fragment bawah.
        Bundle result = new Bundle();
        result.putLong(KEY_RECIPE_ID, recipe.getId());
        getParentFragmentManager().setFragmentResult(RESULT_RECIPE_SELECTED, result);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(STATE_SELECTED_ID, selectedId);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
