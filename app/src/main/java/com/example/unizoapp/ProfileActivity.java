package com.example.unizoapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

/**
 * Projet : UNIZO
 * Fichier : ProfileActivity.java
 * Description : Écran du profil utilisateur avec données dynamiques SQLite et déconnexion
 * Responsable(s) : Imane Benaddi, Lina Belarbi, Achraf Rharrab, Obaid Ait Mattou
 */
public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        Toolbar toolbar = findViewById(R.id.tb_profile);
        setSupportActionBar(toolbar);

        SharedPreferences prefs = getSharedPreferences("UnizoPrefs", MODE_PRIVATE);
        long userId = prefs.getLong("userId", 1L);
        String name = prefs.getString("userName", "Imane Benaddi");
        String email = prefs.getString("userEmail", "imane.benaddi@etudiant.univ.ma");

        TextView tvName = findViewById(R.id.tv_user_name);
        TextView tvEmail = findViewById(R.id.tv_user_email);
        TextView tvFaculty = findViewById(R.id.tv_user_faculty);
        Button btnLogout = findViewById(R.id.btn_logout);
        Button btnEdit = findViewById(R.id.btn_edit_profile);

        tvName.setText(name);
        tvEmail.setText(email);
        tvFaculty.setText("Université Mohammed V - Rabat • L3");

        btnEdit.setOnClickListener(v -> Toast.makeText(this, "Mode édition de profil", Toast.LENGTH_SHORT).show());

        btnLogout.setOnClickListener(v -> {
            prefs.edit().putBoolean("isLoggedIn", false).apply();
            Toast.makeText(this, "Déconnexion réussie", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        setupBottomNavigation();
    }

    private void setupBottomNavigation() {
        findViewById(R.id.ll_nav_profile).setSelected(true);
        findViewById(R.id.ll_nav_home).setOnClickListener(v -> {
            startActivity(new Intent(ProfileActivity.this, HomeActivity.class));
            finish();
        });
        findViewById(R.id.ll_nav_favorites).setOnClickListener(v -> {
            startActivity(new Intent(ProfileActivity.this, FavoritesActivity.class));
            finish();
        });
        findViewById(R.id.ll_nav_messages).setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, ChatActivity.class);
            intent.putExtra("productId", 1L);
            startActivity(intent);
        });
    }
}