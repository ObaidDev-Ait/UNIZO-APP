package com.example.unizoapp;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

/**
 * Projet : UNIZO
 * Fichier : ChatActivity.java (Lot D - Messagerie)
 * Description : Écran de messagerie instantanée fonctionnel avec stockage SQLite
 * Responsable(s) : Imane Benaddi, Lina Belarbi, Achraf Rharrab, Obaid Ait Mattou
 */
public class ChatActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private long productId;
    private long currentUserId;
    private long sellerId = 2L;
    private ListView lvMessages;
    private EditText etInput;
    private Cursor currentCursor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        dbHelper = new DatabaseHelper(this);
        productId = getIntent().getLongExtra("productId", 1L);
        sellerId = getIntent().getLongExtra("sellerId", 2L);

        SharedPreferences prefs = getSharedPreferences("UnizoPrefs", MODE_PRIVATE);
        currentUserId = prefs.getLong("userId", 1L);

        Toolbar toolbar = findViewById(R.id.tb_chat);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        lvMessages = findViewById(R.id.lv_chat_messages);
        etInput = findViewById(R.id.et_chat_input);
        ImageView ivSend = findViewById(R.id.iv_btn_send);

        loadProductBanner();
        loadMessages();

        // Message par défaut si conversation vide
        if (currentCursor == null || currentCursor.getCount() == 0) {
            dbHelper.sendMessage(sellerId, currentUserId, productId, "Salut ! Est-ce que le manuel est toujours disponible ?", "14:30");
            dbHelper.sendMessage(currentUserId, sellerId, productId, "Oui toujours dispo ! Tu veux qu’on se croise devant la BU demain à 12h ?", "14:32");
            loadMessages();
        }

        ivSend.setOnClickListener(v -> {
            String text = etInput.getText().toString().trim();
            if (text.isEmpty()) {
                return;
            }

            dbHelper.sendMessage(currentUserId, sellerId, productId, text, "Aujourd’hui");
            etInput.setText("");
            loadMessages();
            Toast.makeText(this, "Message envoyé", Toast.LENGTH_SHORT).show();
        });

        // Clic sur le bandeau produit (ouvre ProductDetailsActivity si présent dans un autre lot)
        findViewById(R.id.cl_product_banner).setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.setClassName(this, "com.example.unizoapp.ProductDetailsActivity");
            intent.putExtra("productId", productId);
            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "Écran Détails pas encore intégré (autre lot)", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadProductBanner() {
        try (Cursor cursor = dbHelper.getProductById(productId)) {
            if (cursor != null && cursor.moveToFirst()) {
                String title = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_TITLE));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_PRICE));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_TYPE));
                String photoName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_PHOTO));

                TextView tvTitle = findViewById(R.id.tv_banner_title);
                TextView tvPrice = findViewById(R.id.tv_banner_price);
                TextView tvBadge = findViewById(R.id.tv_banner_badge);
                ImageView ivPhoto = findViewById(R.id.iv_banner_photo);
                TextView tvSellerName = findViewById(R.id.tv_chat_seller_name);

                tvTitle.setText(title);
                tvPrice.setText((int) price + " DH");

                if ("VENTE".equals(type)) {
                    tvBadge.setText("VENTE");
                    tvBadge.setBackgroundResource(R.drawable.bg_badge_sale);
                } else {
                    tvBadge.setText("ÉCHANGE");
                    tvBadge.setBackgroundResource(R.drawable.bg_badge_exchange);
                }

                if (photoName != null && !photoName.isEmpty()) {
                    int resId = getResources().getIdentifier(photoName, "drawable", getPackageName());
                    if (resId != 0) {
                        ivPhoto.setImageResource(resId);
                    }
                }

                try (Cursor sellerCursor = dbHelper.getUserById(sellerId)) {
                    if (sellerCursor != null && sellerCursor.moveToFirst()) {
                        String sellerName = sellerCursor.getString(sellerCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_FIRSTNAME));
                        tvSellerName.setText(sellerName);
                    }
                }
            }
        }
    }

    private void loadMessages() {
        if (currentCursor != null) {
            currentCursor.close();
        }
        currentCursor = dbHelper.getMessagesForProduct(productId);
        MessageAdapter messageAdapter = new MessageAdapter(this, currentCursor, currentUserId);
        lvMessages.setAdapter(messageAdapter);
        lvMessages.setSelection(messageAdapter.getCount() - 1);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (currentCursor != null) {
            currentCursor.close();
        }
    }
}