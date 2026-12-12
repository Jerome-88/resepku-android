package com.digdaya.resepku.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.digdaya.resepku.R;

import java.util.List;

/** Tampilan daftar bahan (bullet) dan langkah (bernomor) yang dipakai di beberapa layar. */
final class RecipeViews {

    private RecipeViews() {
    }

    static void fillList(LayoutInflater inflater, LinearLayout container, List<String> items, boolean numbered) {
        container.removeAllViews();
        int layout = numbered ? R.layout.item_step : R.layout.item_ingredient;
        for (int i = 0; i < items.size(); i++) {
            View row = inflater.inflate(layout, container, false);
            ((TextView) row.findViewById(R.id.text)).setText(items.get(i));
            if (numbered) ((TextView) row.findViewById(R.id.number)).setText(String.valueOf(i + 1));
            container.addView(row);
        }
    }
}
