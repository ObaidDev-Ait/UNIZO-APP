/*
 * Projet : UNIZO
 * Fichier : ProductDetailsActivity.java
 * Description : Fiche produit : photo, infos, favori et contact du vendeur
 * Lot C : Détails, favoris, publication
 */
package com.example.unizoapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.Locale;

public class ProductDetailsActivity extends AppCompatActivity {

    private Product product;
    private ImageButton btnFavorite;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        long productId = getIntent().getLongExtra(Constants.EXTRA_PRODUCT_ID, -1L);
        product = ProductRepository.getProductById(String.valueOf(productId));
        if (product == null) {
            Toast.makeText(this, R.string.error_product_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_product_details);

        Toolbar toolbar = findViewById(R.id.tb_product_details);
        toolbar.setNavigationOnClickListener(v -> finish());

        btnFavorite = findViewById(R.id.btn_favorite);
        btnFavorite.setOnClickListener(v -> toggleFavorite());

        showProduct();
        setupSeller();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (product != null) {
            updateFavoriteIcon();
        }
    }

    private void showProduct() {
        ImageView imgProduct = findViewById(R.id.img_product);
        TextView tvCategory = findViewById(R.id.tv_category);
        TextView tvTitle = findViewById(R.id.tv_title);
        TextView tvPrice = findViewById(R.id.tv_price);
        TextView tvDescription = findViewById(R.id.tv_description);

        ProductImages.load(imgProduct, product.getImageUrl());
        tvCategory.setText(product.getCategory());
        tvTitle.setText(product.getTitle());
        tvPrice.setText(getString(R.string.price_mad, formatPrice(product.getPrice())));

        String description = product.getDescription();
        if (description == null || description.isEmpty()) {
            tvDescription.setText(R.string.details_no_description);
        } else {
            tvDescription.setText(description);
        }
    }

    private void setupSeller() {
        TextView tvSeller = findViewById(R.id.tv_seller);
        Button btnContact = findViewById(R.id.btn_contact_seller);

        long sellerId = parseId(product.getSellerId());
        long currentUserId = getSharedPreferences(Constants.PREFS_NAME, MODE_PRIVATE)
                .getLong(Constants.PREF_USER_ID, Constants.DEFAULT_USER_ID);

        // On ne se contacte pas soi-même
        if (sellerId == currentUserId) {
            tvSeller.setText(R.string.details_own_product);
            btnContact.setVisibility(View.GONE);
            return;
        }

        tvSeller.setText(findSellerName(sellerId));
        btnContact.setOnClickListener(v -> openChat(sellerId));
    }

    private void openChat(long sellerId) {
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra(Constants.EXTRA_PRODUCT_ID, parseId(product.getId()));
        intent.putExtra(Constants.EXTRA_SELLER_ID, sellerId);
        // Évite d'empiler Chat > Détails > Chat quand on vient du bandeau produit du chat
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
    }

    private String findSellerName(long sellerId) {
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        try (Cursor cursor = dbHelper.getUserById(sellerId)) {
            if (cursor.moveToFirst()) {
                String firstName = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_FIRSTNAME));
                String lastName = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_LASTNAME));
                return (lastName == null) ? firstName : firstName + " " + lastName;
            }
        } finally {
            dbHelper.close();
        }
        return getString(R.string.details_unknown_seller);
    }

    private void toggleFavorite() {
        boolean added = ProductRepository.toggleFavorite(product);
        updateFavoriteIcon();
        Toast.makeText(this,
                added ? R.string.favorite_added : R.string.favorite_removed,
                Toast.LENGTH_SHORT).show();
    }

    private void updateFavoriteIcon() {
        boolean favorite = product.isFavorite();
        btnFavorite.setImageResource(
                favorite ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
        btnFavorite.setContentDescription(getString(
                favorite ? R.string.desc_favorite_remove : R.string.desc_favorite));
    }

    private static String formatPrice(double price) {
        return (price == Math.rint(price))
                ? String.format(Locale.FRANCE, "%.0f", price)
                : String.format(Locale.FRANCE, "%.2f", price);
    }

    private static long parseId(String rawId) {
        try {
            return Long.parseLong(rawId);
        } catch (NumberFormatException e) {
            return -1L;
        }
    }
}
