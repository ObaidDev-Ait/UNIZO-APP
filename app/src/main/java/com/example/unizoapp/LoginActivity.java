package com.example.unizoapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Projet : UNIZO
 * Fichier : LoginActivity.java (Lot A - Authentification et session)
 * Description : Écran de connexion avec validation, FirebaseAuth et SessionManager
 * Responsable : Achraf Rharrab
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etEmail;
    private EditText etPassword;
    private CheckBox cbRememberMe;
    private Button btnLogin;

    private SessionManager sessionManager;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        // Redirection automatique si l'utilisateur est déjà connecté
        if (sessionManager.isLoggedIn()) {
            ouvrirAccueil();
            return;
        }

        setContentView(R.layout.activity_login);
        dbHelper = new DatabaseHelper(this);

        // 1. Récupération des vues (Chapitre 2)
        etEmail = findViewById(R.id.et_login_email);
        etPassword = findViewById(R.id.et_login_password);
        cbRememberMe = findViewById(R.id.cb_remember_me);
        TextView tvForgotPassword = findViewById(R.id.tv_forgot_password);
        btnLogin = findViewById(R.id.btn_login);
        TextView tvGoToRegister = findViewById(R.id.tv_go_to_register);

        // Pré-remplir l'email si "Se souvenir de moi" avait été coché
        String savedEmail = sessionManager.getRememberedEmail();
        if (!savedEmail.isEmpty()) {
            etEmail.setText(savedEmail);
            cbRememberMe.setChecked(true);
        }

        // 2. Événements de clic (Chapitre 2)
        btnLogin.setOnClickListener(v -> seConnecter());

        tvGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        tvForgotPassword.setOnClickListener(v -> reinitialiserMotDePasse());
    }

    private void seConnecter() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validation simple (Chapitre 2)
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Adresse email invalide", Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.length() < 6) {
            Toast.makeText(this, "Le mot de passe doit contenir au moins 6 caractères", Toast.LENGTH_SHORT).show();
            return;
        }

        if (SessionManager.isDemoMode(this)) {
            enregistrerSessionDepuisUtilisateur(null, email);
            Toast.makeText(this, R.string.demo_mode, Toast.LENGTH_LONG).show();
            ouvrirAccueil();
            return;
        }

        if (!SessionManager.isFirebaseConfigured(this)) {
            Toast.makeText(this, "Firebase non configuré : ajoutez app/google-services.json", Toast.LENGTH_LONG).show();
            return;
        }

        btnLogin.setEnabled(false);

        FirebaseAuth auth = FirebaseAuth.getInstance();
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    btnLogin.setEnabled(true);
                    if (task.isSuccessful()) {
                        if (cbRememberMe.isChecked()) {
                            sessionManager.saveRememberedEmail(email);
                        } else {
                            sessionManager.clearRememberedEmail();
                        }

                        FirebaseUser firebaseUser = auth.getCurrentUser();
                        enregistrerSessionDepuisUtilisateur(firebaseUser, email);

                        Toast.makeText(this, "Connexion réussie !", Toast.LENGTH_SHORT).show();
                        ouvrirAccueil();
                    } else {
                        String errorMsg = task.getException() != null
                                ? task.getException().getLocalizedMessage()
                                : "Email ou mot de passe incorrect";
                        Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void enregistrerSessionDepuisUtilisateur(FirebaseUser firebaseUser, String email) {
        String displayName = (firebaseUser != null && firebaseUser.getDisplayName() != null
                && !firebaseUser.getDisplayName().isEmpty())
                ? firebaseUser.getDisplayName()
                : email.substring(0, email.indexOf('@'));
        String faculty = "EMSI - 4IIR";
        long userId;

        // Récupérer les infos locales SQLite si l'utilisateur existe déjà (Chapitre 3)
        try (Cursor cursor = dbHelper.getUserByEmail(email)) {
            if (cursor != null && cursor.moveToFirst()) {
                userId = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
                String first = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_FIRSTNAME));
                String last = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_LASTNAME));
                String dbFaculty = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_FACULTY));
                if (first != null && !first.isEmpty()) {
                    displayName = (last != null && !last.isEmpty()) ? first + " " + last : first;
                }
                if (dbFaculty != null && !dbFaculty.isEmpty()) {
                    faculty = dbFaculty;
                }
            } else {
                String[] parts = displayName.split(" ", 2);
                String firstName = parts[0];
                String lastName = parts.length > 1 ? parts[1] : "";
                userId = dbHelper.saveOrUpdateUser(firstName, lastName, email, faculty);
            }
        }

        sessionManager.createLoginSession(userId, displayName, email, faculty);
    }

    private void reinitialiserMotDePasse() {
        String email = etEmail.getText().toString().trim();
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Entrez d'abord un email valide", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!SessionManager.isFirebaseConfigured(this)) {
            Toast.makeText(this, "Firebase non configuré : ajoutez app/google-services.json", Toast.LENGTH_LONG).show();
            return;
        }

        FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Email de réinitialisation envoyé à " + email, Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "Impossible d'envoyer l'email de réinitialisation", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void ouvrirAccueil() {
        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}
