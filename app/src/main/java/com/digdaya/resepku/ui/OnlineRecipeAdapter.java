package com.digdaya.resepku.ui;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.digdaya.resepku.R;
import com.digdaya.resepku.data.Recipe;
import com.digdaya.resepku.databinding.ItemOnlineRecipeBinding;

import java.util.ArrayList;
import java.util.List;

/** Daftar hasil pencarian dari TheMealDB (tanpa gambar). */
public class OnlineRecipeAdapter extends RecyclerView.Adapter<OnlineRecipeAdapter.ViewHolder> {

    private final RecipeAdapter.OnRecipeClickListener listener;
    private final List<Recipe> items = new ArrayList<>();

    public OnlineRecipeAdapter(RecipeAdapter.OnRecipeClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Recipe> recipes) {
        items.clear();
        items.addAll(recipes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemOnlineRecipeBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemOnlineRecipeBinding binding;

        ViewHolder(ItemOnlineRecipeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            binding.getRoot().setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) listener.onRecipeClick(items.get(pos));
            });
        }

        void bind(Recipe recipe) {
            Context context = binding.getRoot().getContext();
            binding.name.setText(recipe.getName());
            String count = context.getString(R.string.online_ingredient_count,
                    recipe.getIngredientList().size());
            binding.subtitle.setText(TextUtils.isEmpty(recipe.getCategory())
                    ? count : recipe.getCategory() + " · " + count);
        }
    }
}
