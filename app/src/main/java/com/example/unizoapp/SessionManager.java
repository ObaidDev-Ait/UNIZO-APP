package com.example.unizoapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;

/**
 * Projet : UNIZO
 * Fichier : SessionManager.java (Lot A - Authentification et session)
 * Description : Gestion de la session utilisateur avec SharedPreferences et FirebaseAuth
 * Responsable : Achraf Rharrab
 */
public class SessionManager {

    private static final String PREF_NAME = "UnizoPrefs";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_USER_EMAIL = "userEmail";
    private static final String KEY_USER_FACULTY = "userFaculty";
    private static final String KEY_REMEMBERED_EMAIL = "rememberedEmail";

    private final Context appContext;
    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        this.appContext = context.getApplicationContext();
        this.prefs = appContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Enregistre les informations de l'utilisateur connecté dans SharedPreferences.
     */
    public void createLoginSession(long userId, String name, String email, String faculty) {
        prefs.edit()
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putLong(KEY_USER_ID, userId)
                .putString(KEY_USER_NAME, name)
                .putString(KEY_USER_EMAIL, email)
                .putString(KEY_USER_FACULTY, faculty)
                .apply();
    }

    /**
     * Vérifie si un utilisateur est déjà connecté.
     */
    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public long getUserId() {
        return prefs.getLong(KEY_USER_ID, 1L);
    }

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "Étudiant UNIZO");
    }

    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, "");
    }

    public String getUserFaculty() {
        return prefs.getString(KEY_USER_FACULTY, "EMSI • 4IIR");
    }

    public void saveRememberedEmail(String email) {
        prefs.edit().putString(KEY_REMEMBERED_EMAIL, email).apply();
    }

    public void clearRememberedEmail() {
        prefs.edit().remove(KEY_REMEMBERED_EMAIL).apply();
    }

    public String getRememberedEmail() {
        return prefs.getString(KEY_REMEMBERED_EMAIL, "");
    }

    /**
     * Déconnecte l'utilisateur (SharedPreferences + FirebaseAuth si configuré).
     */
    public void logout() {
        prefs.edit()
                .putBoolean(KEY_IS_LOGGED_IN, false)
                .remove(KEY_USER_ID)
                .remove(KEY_USER_NAME)
                .remove(KEY_USER_EMAIL)
                .remove(KEY_USER_FACULTY)
                .apply();

        if (isFirebaseConfigured(appContext)) {
            FirebaseAuth.getInstance().signOut();
        }
    }

    /**
     * Indique si Firebase est initialisé (google-services.json présent).
     */
    public static boolean isFirebaseConfigured(Context context) {
        return !FirebaseApp.getApps(context.getApplicationContext()).isEmpty();
    }

    /**
     * Mode démo : APK de debug sans google-services.json. La session est locale et le mot de passe
     * n'est pas vérifié. Se désactive dès que Firebase est configuré, et jamais actif en release.
     */
    public static boolean isDemoMode(Context context) {
        boolean debuggable =
                (context.getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        return debuggable && !isFirebaseConfigured(context);
    }
}
