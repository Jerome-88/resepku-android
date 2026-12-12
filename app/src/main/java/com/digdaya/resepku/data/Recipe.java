package com.digdaya.resepku.data;

import java.util.ArrayList;
import java.util.List;

/** Satu resep makanan yang disimpan di tabel SQLite {@code recipes}. */
public class Recipe {

    private long id;
    private String name;
    private String category;
    private String description;
    /** Bahan-bahan, satu bahan per baris. */
    private String ingredients;
    /** Langkah memasak, satu langkah per baris. */
    private String steps;
    /** Path absolut foto di penyimpanan internal aplikasi, boleh null. */
    private String imagePath;
    private long createdAt;

    public Recipe() {
    }

    public Recipe(String name, String category, String description,
                  String ingredients, String steps, String imagePath) {
        this.name = name;
        this.category = category;
        this.description = description;
        this.ingredients = ingredients;
        this.steps = steps;
        this.imagePath = imagePath;
        this.createdAt = System.currentTimeMillis();
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getIngredients() { return ingredients; }
    public void setIngredients(String ingredients) { this.ingredients = ingredients; }

    public String getSteps() { return steps; }
    public void setSteps(String steps) { this.steps = steps; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public List<String> getIngredientList() { return splitLines(ingredients); }

    public List<String> getStepList() { return splitLines(steps); }

    /** Memecah teks per baris dan membuang baris kosong. */
    public static List<String> splitLines(String text) {
        List<String> result = new ArrayList<>();
        if (text == null) return result;
        for (String line : text.split("\\r?\\n")) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) result.add(trimmed);
        }
        return result;
    }
}
