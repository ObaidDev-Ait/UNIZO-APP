/*
 * Projet : UNIZO
 * Fichier : HomeActivity.java
 * Description : Écran principal du catalogue (recherche, filtre par catégorie, tri et navigation)
 * Responsable(s) :
 * - Lina Belarbi
 */
package com.example.unizoapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HomeActivity extends AppCompatActivity implements ProductAdapter.OnProductClickListener {

    private static final String TAG = "HomeActivity";

    private ProductAdapter adapter;
    private EditText etSearch;
    private Spinner spCategory;
    private TextView tvEmpty;

    private String currentQuery = "";
    private String currentCategory = ProductRepository.CATEGORY_ALL;
    private int currentSortMode = 0; // 0 = défaut, 1 = prix croissant, 2 = prix décroissant

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        Log.d(TAG, "onCreate");

        Toolbar toolbar = findViewById(R.id.tb_home);
        setSupportActionBar(toolbar);

        etSearch = findViewById(R.id.et_search);
        spCategory = findViewById(R.id.sp_category);
        tvEmpty = findViewById(R.id.tv_empty_products);

        setupRecyclerView();
        setupCategorySpinner();
        setupSearchBar();
        setupButtons();
        NavigationHelper.setupBottomNav(this, R.id.ll_nav_home);

        refreshProductList();
    }

    private void setupRecyclerView() {
        RecyclerView rvProducts = findViewById(R.id.rv_products);
        rvProducts.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new ProductAdapter(this);
        rvProducts.setAdapter(adapter);
    }

    private void setupCategorySpinner() {
        List<String> categories = ProductRepository.getCategories();
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categories);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(spinnerAdapter);

        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentCategory = categories.get(position);
                refreshProductList();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupSearchBar() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s.toString();
                refreshProductList();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void setupButtons() {
        Button btnPublish = findViewById(R.id.btn_publish);
        Button btnFavorites = findViewById(R.id.btn_favorites);
        Button btnProfile = findViewById(R.id.btn_profile);
        Button btnSort = findViewById(R.id.btn_sort);

        btnPublish.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, PublishActivity.class)));

        btnFavorites.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, FavoritesActivity.class)));

        btnProfile.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, ProfileActivity.class)));

        btnSort.setOnClickListener(this::showSortPopupMenu);
    }

    private void showSortPopupMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_sort, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.sort_price_asc) {
                currentSortMode = 1;
            } else if (id == R.id.sort_price_desc) {
                currentSortMode = 2;
            } else {
                currentSortMode = 0;
            }
            refreshProductList();
            return true;
        });
        popup.show();
    }

    private void refreshProductList() {
        List<Product> filtered = ProductRepository.filterProducts(currentQuery, currentCategory);
        if (currentSortMode == 1) {
            ProductRepository.sortByPrice(filtered, true);
        } else if (currentSortMode == 2) {
            ProductRepository.sortByPrice(filtered, false);
        }
        adapter.setProducts(filtered);
        tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onProductClick(Product product) {
        new AlertDialog.Builder(this)
                .setTitle(product.getTitle())
                .setMessage("Catégorie : " + product.getCategory()
                        + "\nPrix : " + (int) product.getPrice() + " MAD"
                        + "\n\n" + product.getDescription())
                .setPositiveButton(R.string.dialog_contact_seller, (dialog, which) -> {
                    Intent intent = new Intent(HomeActivity.this, ChatActivity.class);
                    intent.putExtra("productId", parseId(product.getId(), 1L));
                    intent.putExtra("sellerId", parseId(product.getSellerId(), 2L));
                    intent.putExtra("productTitle", product.getTitle());
                    startActivity(intent);
                })
                .setNegativeButton(R.string.dialog_close, null)
                .show();
    }

    @Override
    public void onFavoriteClick(Product product) {
        boolean added = ProductRepository.toggleFavorite(product);
        adapter.notifyDataSetChanged();
        String msg = added ? "Ajouté aux favoris" : "Retiré des favoris";
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_reset_filters) {
            etSearch.setText("");
            spCategory.setSelection(0);
            currentSortMode = 0;
            refreshProductList();
            Toast.makeText(this, "Filtres réinitialisés", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_about) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.app_name)
                    .setMessage(R.string.about_message)
                    .setPositiveButton(R.string.dialog_close, null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private long parseId(String rawId, long fallback) {
        try {
            return Long.parseLong(rawId);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    // --- Cycle de vie de l'activité ---

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");
        refreshProductList();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
    }
}
