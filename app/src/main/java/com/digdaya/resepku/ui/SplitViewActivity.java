package com.digdaya.resepku.ui;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.digdaya.resepku.databinding.ActivitySplitViewBinding;

/**
 * Tampilan "fragment atas-bawah": {@link RecipeListFragment} di atas dan
 * {@link RecipePreviewFragment} di bawah. Kedua fragment dipasang langsung di
 * layout lewat android:name, jadi Activity ini cukup memasang layout dan toolbar.
 */
public class SplitViewActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        ActivitySplitViewBinding binding = ActivitySplitViewBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        InsetsHelper.applySystemBarPadding(binding.main);

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            getOnBackPressedDispatcher().onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
