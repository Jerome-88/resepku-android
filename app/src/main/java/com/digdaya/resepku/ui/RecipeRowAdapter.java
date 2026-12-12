package com.digdaya.resepku.ui;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.digdaya.resepku.data.Recipe;
import com.digdaya.resepku.databinding.ItemRecipeRowBinding;
import com.google.android.material.color.MaterialColors;

import java.util.Objects;

/** Baris resep di fragment atas; resep yang sedang dipilih diberi warna latar berbeda. */
public class RecipeRowAdapter extends ListAdapter<Recipe, RecipeRowAdapter.ViewHolder> {

    private final RecipeAdapter.OnRecipeClickListener listener;
    private long selectedId;

    public RecipeRowAdapter(RecipeAdapter.OnRecipeClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    public void setSelectedId(long id) {
        if (selectedId == id) return;
        selectedId = id;
        notifyItemRangeChanged(0, getItemCount());
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemRecipeRowBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemRecipeRowBinding binding;

        ViewHolder(ItemRecipeRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            binding.getRoot().setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) listener.onRecipeClick(getItem(pos));
            });
        }

        void bind(Recipe recipe) {
            binding.name.setText(recipe.getName());
            binding.category.setText(recipe.getCategory());
            binding.category.setVisibility(TextUtils.isEmpty(recipe.getCategory()) ? View.GONE : View.VISIBLE);
            RecipeAdapter.loadImage(binding.image, recipe.getImagePath());

            boolean selected = recipe.getId() == selectedId;
            binding.card.setCardBackgroundColor(MaterialColors.getColor(binding.card, selected
                    ? com.google.android.material.R.attr.colorSecondaryContainer
                    : com.google.android.material.R.attr.colorSurface));
        }
    }

    private static final DiffUtil.ItemCallback<Recipe> DIFF = new DiffUtil.ItemCallback<Recipe>() {
        @Override
        public boolean areItemsTheSame(@NonNull Recipe a, @NonNull Recipe b) {
            return a.getId() == b.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Recipe a, @NonNull Recipe b) {
            return Objects.equals(a.getName(), b.getName())
                    && Objects.equals(a.getCategory(), b.getCategory())
                    && Objects.equals(a.getImagePath(), b.getImagePath());
        }
    };
}
