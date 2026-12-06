package com.example.unizoapp;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Projet : UNIZO
 * Fichier : MainActivity.java (Lot A - Authentification et session)
 * Description : Point d'entrée qui redirige automatiquement selon l'état de session
 * Responsable : Achraf Rharrab
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager sessionManager = new SessionManager(this);
        Class<?> destination = sessionManager.isLoggedIn() ? HomeActivity.class : LoginActivity.class;
        startActivity(new Intent(MainActivity.this, destination));
        finish();
    }
}
