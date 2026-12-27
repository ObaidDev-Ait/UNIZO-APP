package com.example.unizoapp;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

/**
 * Projet : UNIZO
 * Fichier : ProfileActivity.java (Lot D - Profil)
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

        SessionManager sessionManager = new SessionManager(this);

        TextView tvName = findViewById(R.id.tv_user_name);
        TextView tvEmail = findViewById(R.id.tv_user_email);
        TextView tvFaculty = findViewById(R.id.tv_user_faculty);
        Button btnLogout = findViewById(R.id.btn_logout);
        Button btnEdit = findViewById(R.id.btn_edit_profile);

        tvName.setText(sessionManager.getUserName());
        tvEmail.setText(sessionManager.getUserEmail());
        tvFaculty.setText(sessionManager.getUserFaculty());

        btnEdit.setOnClickListener(v -> Toast.makeText(this, "Mode édition de profil", Toast.LENGTH_SHORT).show());

        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Toast.makeText(this, "Déconnexion réussie", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Menu items
        findViewById(R.id.ll_menu_announcements).setOnClickListener(v ->
                Toast.makeText(this, "Mes annonces (Autre lot)", Toast.LENGTH_SHORT).show()
        );
        findViewById(R.id.ll_menu_favorites).setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.setClassName(this, "com.example.unizoapp.FavoritesActivity");
            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "Favoris non intégré (autre lot)", Toast.LENGTH_SHORT).show();
            }
        });
        findViewById(R.id.ll_menu_settings).setOnClickListener(v ->
                Toast.makeText(this, "Paramètres", Toast.LENGTH_SHORT).show()
        );
        findViewById(R.id.ll_menu_help).setOnClickListener(v ->
                Toast.makeText(this, "Aide & Support UNIZO", Toast.LENGTH_SHORT).show()
        );

        setupBottomNavigation();
    }

    private void setupBottomNavigation() {
        findViewById(R.id.ll_nav_profile).setSelected(true);
        findViewById(R.id.ll_nav_home).setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.setClassName(this, "com.example.unizoapp.HomeActivity");
            try {
                startActivity(intent);
                finish();
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "Accueil non intégré (autre lot)", Toast.LENGTH_SHORT).show();
            }
        });
        findViewById(R.id.ll_nav_favorites).setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.setClassName(this, "com.example.unizoapp.FavoritesActivity");
            try {
                startActivity(intent);
                finish();
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "Favoris non intégré (autre lot)", Toast.LENGTH_SHORT).show();
            }
        });
        findViewById(R.id.ll_nav_messages).setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, ChatActivity.class);
            intent.putExtra("productId", 1L);
            startActivity(intent);
        });
    }
}