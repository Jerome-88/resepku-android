package com.digdaya.resepku.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.digdaya.resepku.R;
import com.digdaya.resepku.data.Recipe;
import com.digdaya.resepku.data.RecipeRepository;
import com.digdaya.resepku.databinding.ActivityMainBinding;

import java.util.Collections;
import java.util.List;

/**
 * Halaman utama: grid foto makanan. Ketuk foto untuk melihat resepnya.
 * Kalau menu yang dicari tidak ada di database, resep dicari di TheMealDB.
 */
public class MainActivity extends AppCompatActivity {

    /** Jeda setelah user berhenti mengetik sebelum memanggil API, supaya tidak request tiap huruf. */
    private static final long ONLINE_SEARCH_DELAY_MS = 600;
    private static final int MIN_ONLINE_QUERY_LENGTH = 2;

    private ActivityMainBinding binding;
    private RecipeRepository repository;
    private RecipeAdapter adapter;
    private OnlineRecipeAdapter onlineAdapter;
    private String currentQuery = "";
    /** Dipakai untuk mengabaikan hasil query lama kalau user mengetik cepat. */
    private int loadGeneration = 0;
    private int onlineGeneration = 0;
    /** Query terakhir yang hasil online-nya sudah tampil, supaya tidak memanggil API ulang di onResume. */
    private String lastOnlineQuery;

    private final Handler handler = new Handler(Looper.getMainLooper());
    /** Izin notifikasi Android 13+. Kalau ditolak, aplikasi tetap jalan, hanya tanpa notifikasi. */
    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
            });
    private final Runnable onlineSearchTask = this::searchOnline;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        InsetsHelper.applySystemBarPadding(binding.main);
        setSupportActionBar(binding.toolbar);

        repository = RecipeRepository.get(this);

        adapter = new RecipeAdapter(this::openDetail);
        binding.recyclerView.setLayoutManager(new GridLayoutManager(this, getResources()
                .getConfiguration().screenWidthDp >= 600 ? 3 : 2));
        binding.recyclerView.setAdapter(adapter);
        RecyclerView.OnScrollListener fabScroll = new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView rv, int dx, int dy) {
                if (dy > 0) binding.fabAdd.shrink();
                else if (dy < 0) binding.fabAdd.extend();
            }
        };
        binding.recyclerView.addOnScrollListener(fabScroll);

        onlineAdapter = new OnlineRecipeAdapter(this::openOnlineDetail);
        binding.onlineList.setLayoutManager(new LinearLayoutManager(this));
        binding.onlineList.setAdapter(onlineAdapter);
        binding.onlineList.addOnScrollListener(fabScroll);
        binding.onlineStatus.setOnClickListener(v -> {
            lastOnlineQuery = null;
            searchOnline();
        });

        binding.fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, EditRecipeActivity.class)));

        if (savedInstanceState == null) {
            RecipeNotifications.requestPermissionOnce(this, notificationPermission);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Muat ulang setiap kembali ke halaman ini supaya resep baru/yang diubah langsung tampil.
        loadRecipes();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(onlineSearchTask);
        super.onDestroy();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        if (searchView != null) {
            searchView.setQueryHint(getString(R.string.search_hint));
            searchView.setMaxWidth(Integer.MAX_VALUE);
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    searchView.clearFocus();
                    return true;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    currentQuery = newText;
                    loadRecipes();
                    return true;
                }
            });
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_split) {
            startActivity(new Intent(this, SplitViewActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void loadRecipes() {
        final int generation = ++loadGeneration;
        repository.getAll(currentQuery, new RecipeRepository.Callback<List<Recipe>>() {
            @Override
            public void onSuccess(List<Recipe> recipes) {
                if (generation != loadGeneration || isDestroyed()) return;
                adapter.submitList(recipes);
                showEmptyState(recipes.isEmpty());
            }
        });
    }

    private void showEmptyState(boolean empty) {
        binding.emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);

        String query = currentQuery == null ? "" : currentQuery.trim();
        boolean searchOnline = empty && query.length() >= MIN_ONLINE_QUERY_LENGTH;

        handler.removeCallbacks(onlineSearchTask);
        if (!searchOnline) {
            // Ada hasil lokal (atau query terlalu pendek): batalkan pencarian online yang tertunda.
            onlineGeneration++;
            lastOnlineQuery = null;
            binding.onlineSection.setVisibility(View.GONE);
            binding.emptyView.setGravity(Gravity.CENTER);
            binding.emptyIcon.setVisibility(View.VISIBLE);
            binding.emptyTitle.setVisibility(query.isEmpty() ? View.VISIBLE : View.GONE);
            binding.emptySubtitle.setText(query.isEmpty() ? R.string.empty_subtitle : R.string.empty_search);
            return;
        }

        binding.emptyView.setGravity(Gravity.TOP);
        binding.emptyIcon.setVisibility(View.GONE);
        binding.emptyTitle.setVisibility(View.GONE);
        binding.emptySubtitle.setText(getString(R.string.not_in_local, query));
        binding.onlineSection.setVisibility(View.VISIBLE);

        if (query.equals(lastOnlineQuery)) return; // hasil untuk query ini sudah tampil
        onlineGeneration++; // hasil query sebelumnya sudah tidak relevan
        onlineAdapter.setItems(Collections.emptyList());
        binding.onlineStatus.setVisibility(View.GONE);
        binding.onlineProgress.setVisibility(View.VISIBLE);
        handler.postDelayed(onlineSearchTask, ONLINE_SEARCH_DELAY_MS);
    }

    private void searchOnline() {
        final String query = currentQuery == null ? "" : currentQuery.trim();
        if (query.length() < MIN_ONLINE_QUERY_LENGTH) return;
        final int generation = ++onlineGeneration;
        binding.onlineStatus.setVisibility(View.GONE);
        binding.onlineProgress.setVisibility(View.VISIBLE);

        repository.searchOnline(query, new RecipeRepository.Callback<List<Recipe>>() {
            @Override
            public void onSuccess(List<Recipe> recipes) {
                if (generation != onlineGeneration || isDestroyed()) return;
                lastOnlineQuery = query;
                binding.onlineProgress.setVisibility(View.GONE);
                onlineAdapter.setItems(recipes);
                if (recipes.isEmpty()) showOnlineStatus(R.string.online_not_found, false);
            }

            @Override
            public void onError(Exception e) {
                if (generation != onlineGeneration || isDestroyed()) return;
                binding.onlineProgress.setVisibility(View.GONE);
                onlineAdapter.setItems(Collections.emptyList());
                showOnlineStatus(R.string.online_error, true);
            }
        });
    }

    private void showOnlineStatus(int message, boolean retryable) {
        String text = getString(message);
        if (retryable) text += "\n" + getString(R.string.online_retry);
        binding.onlineStatus.setText(text);
        binding.onlineStatus.setClickable(retryable);
        binding.onlineStatus.setVisibility(View.VISIBLE);
    }

    private void openDetail(Recipe recipe) {
        Intent intent = new Intent(this, DetailActivity.class);
        intent.putExtra(DetailActivity.EXTRA_RECIPE_ID, recipe.getId());
        startActivity(intent);
    }

    private void openOnlineDetail(Recipe recipe) {
        startActivity(DetailActivity.onlineIntent(this, recipe));
    }
}
