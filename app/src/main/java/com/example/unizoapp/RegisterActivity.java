package com.example.unizoapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

/**
 * Projet : UNIZO
 * Fichier : RegisterActivity.java (Lot A - Authentification et session)
 * Description : Écran d'inscription avec validation des champs, FirebaseAuth et SessionManager
 * Responsable : Achraf Rharrab
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText etFirstName;
    private EditText etLastName;
    private EditText etEmail;
    private EditText etPassword;
    private EditText etConfirmPassword;
    private Spinner spFaculty;
    private Button btnRegister;

    private SessionManager sessionManager;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        sessionManager = new SessionManager(this);
        dbHelper = new DatabaseHelper(this);

        // 1. Récupération des composants graphiques (Chapitre 2)
        etFirstName = findViewById(R.id.et_register_firstname);
        etLastName = findViewById(R.id.et_register_lastname);
        etEmail = findViewById(R.id.et_register_email);
        spFaculty = findViewById(R.id.sp_register_faculty);
        etPassword = findViewById(R.id.et_register_password);
        etConfirmPassword = findViewById(R.id.et_register_confirm_password);
        btnRegister = findViewById(R.id.btn_register);
        TextView tvGoToLogin = findViewById(R.id.tv_go_to_login);

        // 2. Remplissage du Spinner avec ArrayAdapter (Chapitre 2)
        ArrayAdapter<CharSequence> facultyAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.faculties,
                android.R.layout.simple_spinner_item
        );
        facultyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFaculty.setAdapter(facultyAdapter);

        // 3. Événement clic sur S'inscrire
        btnRegister.setOnClickListener(v -> creerCompte());

        // 4. Retour vers LoginActivity
        tvGoToLogin.setOnClickListener(v -> finish());
    }

    private void creerCompte() {
        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String faculty = spFaculty.getSelectedItem().toString();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // Validation des saisies (Chapitre 2)
        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()
                || password.isEmpty() || confirmPassword.isEmpty()) {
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
        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Les mots de passe ne correspondent pas", Toast.LENGTH_SHORT).show();
            return;
        }

        if (SessionManager.isDemoMode(this)) {
            long demoUserId = dbHelper.saveOrUpdateUser(firstName, lastName, email, faculty);
            sessionManager.createLoginSession(demoUserId, firstName + " " + lastName, email, faculty);
            Toast.makeText(this, R.string.demo_mode, Toast.LENGTH_LONG).show();
            Intent demoIntent = new Intent(RegisterActivity.this, HomeActivity.class);
            demoIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(demoIntent);
            return;
        }

        if (!SessionManager.isFirebaseConfigured(this)) {
            Toast.makeText(this, "Firebase non configuré : ajoutez app/google-services.json", Toast.LENGTH_LONG).show();
            return;
        }

        btnRegister.setEnabled(false);

        FirebaseAuth auth = FirebaseAuth.getInstance();
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    btnRegister.setEnabled(true);
                    if (task.isSuccessful()) {
                        String fullName = firstName + " " + lastName;
                        FirebaseUser firebaseUser = auth.getCurrentUser();
                        if (firebaseUser != null) {
                            UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                    .setDisplayName(fullName)
                                    .build();
                            firebaseUser.updateProfile(profileUpdates);
                        }

                        long userId = dbHelper.saveOrUpdateUser(firstName, lastName, email, faculty);
                        sessionManager.createLoginSession(userId, fullName, email, faculty);
                        sessionManager.saveRememberedEmail(email);

                        Toast.makeText(this, "Compte créé avec succès !", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(RegisterActivity.this, HomeActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        String errorMsg = task.getException() != null
                                ? task.getException().getLocalizedMessage()
                                : "Erreur lors de l'inscription";
                        Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show();
                    }
                });
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}
