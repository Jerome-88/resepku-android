package com.digdaya.resepku.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.digdaya.resepku.R;
import com.digdaya.resepku.data.Recipe;
import com.digdaya.resepku.databinding.ItemRecipeBinding;

import java.io.File;
import java.util.Objects;

/** Grid kartu resep di halaman utama. */
public class RecipeAdapter extends ListAdapter<Recipe, RecipeAdapter.ViewHolder> {

    public interface OnRecipeClickListener {
        void onRecipeClick(Recipe recipe);
    }

    private final OnRecipeClickListener listener;

    public RecipeAdapter(OnRecipeClickListener listener) {
        super(DIFF);
        this.listener = listener;
        setHasStableIds(true);
    }

    @Override
    public long getItemId(int position) {
        return getItem(position).getId();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRecipeBinding binding = ItemRecipeBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemRecipeBinding binding;

        ViewHolder(ItemRecipeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            binding.getRoot().setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) listener.onRecipeClick(getItem(pos));
            });
        }

        void bind(Recipe recipe) {
            binding.name.setText(recipe.getName());
            String category = recipe.getCategory();
            binding.category.setText(category);
            binding.category.setVisibility(category == null || category.isEmpty() ? View.GONE : View.VISIBLE);
            loadImage(binding.image, recipe.getImagePath());
        }
    }

    static void loadImage(android.widget.ImageView view, String path) {
        if (path == null) {
            // Resep tanpa foto: ikon kecil di tengah, bukan placeholder yang ditarik memenuhi kartu.
            Glide.with(view).clear(view);
            view.setScaleType(android.widget.ImageView.ScaleType.CENTER);
            view.setBackgroundResource(R.color.placeholder_bg);
            view.setImageResource(R.drawable.ic_placeholder_food);
            return;
        }
        view.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
        view.setBackground(null);
        Glide.with(view)
                .load(new File(path))
                .placeholder(R.drawable.img_placeholder)
                .error(R.drawable.img_placeholder)
                .fallback(R.drawable.img_placeholder)
                .centerCrop()
                .into(view);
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
