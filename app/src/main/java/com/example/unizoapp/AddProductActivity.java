/*
 * Projet : UNIZO
 * Fichier : AddProductActivity.java
 * Description : Formulaire de publication avec choix de photo
 * Lot C : Détails, favoris, publication
 */
package com.example.unizoapp;

import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddProductActivity extends AppCompatActivity {

    private static final String STATE_PHOTO_PATH = "photoPath";
    private static final String STATE_PENDING_URI = "pendingUri";
    private static final String DEFAULT_IMAGE = "ic_camera";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private EditText etTitle;
    private EditText etPrice;
    private EditText etDescription;
    private Spinner spCategory;
    private ImageView imgPreview;
    private Button btnChoosePhoto;
    private Button btnSubmit;

    private String photoPath;   // Photo importée, null si aucune
    private Uri pendingUri;     // Import en cours, null sinon
    private boolean published;

    // Sélecteur de photos système : aucune permission à demander
    private final ActivityResultLauncher<PickVisualMediaRequest> photoPicker =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    importPhoto(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        Toolbar toolbar = findViewById(R.id.tb_add_product);
        toolbar.setNavigationOnClickListener(v -> finish());

        etTitle = findViewById(R.id.et_title);
        etPrice = findViewById(R.id.et_price);
        etDescription = findViewById(R.id.et_description);
        spCategory = findViewById(R.id.sp_category);
        imgPreview = findViewById(R.id.img_product);
        btnChoosePhoto = findViewById(R.id.btn_choose_photo);
        btnSubmit = findViewById(R.id.btn_submit);

        setupCategories();
        btnChoosePhoto.setOnClickListener(v -> openPhotoPicker());
        imgPreview.setOnClickListener(v -> openPhotoPicker());
        btnSubmit.setOnClickListener(v -> submit());

        if (savedInstanceState != null) {
            photoPath = savedInstanceState.getString(STATE_PHOTO_PATH);
            String pending = savedInstanceState.getString(STATE_PENDING_URI);
            if (pending != null) {
                importPhoto(Uri.parse(pending));
            }
        }
        updatePhotoViews();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_PHOTO_PATH, photoPath);
        outState.putString(STATE_PENDING_URI, pendingUri == null ? null : pendingUri.toString());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
        if (isFinishing() && !published) {
            ProductImages.delete(photoPath);
        }
    }

    private void setupCategories() {
        List<String> categories = ProductRepository.getCategories();
        categories.remove(ProductRepository.CATEGORY_ALL);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                spCategory.getContext(), android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);
    }

    private void openPhotoPicker() {
        if (pendingUri != null) {
            return;
        }
        photoPicker.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build());
    }

    private void importPhoto(Uri uri) {
        pendingUri = uri;
        updatePhotoViews();

        Context appContext = getApplicationContext();
        executor.execute(() -> {
            String path = null;
            try {
                path = ProductImages.importPhoto(appContext, uri);
            } catch (IOException | RuntimeException e) {
                // path reste null : l'erreur est affichée par onPhotoImported
            }
            String result = path;
            mainHandler.post(() -> onPhotoImported(result));
        });
    }

    private void onPhotoImported(String path) {
        if (isDestroyed()) {
            ProductImages.delete(path); // Après une rotation, le nouvel écran relance l'import
            return;
        }
        pendingUri = null;
        if (path == null) {
            Toast.makeText(this, R.string.error_photo, Toast.LENGTH_SHORT).show();
        } else {
            ProductImages.delete(photoPath);
            photoPath = path;
        }
        updatePhotoViews();
    }

    private void updatePhotoViews() {
        boolean importing = pendingUri != null;
        btnChoosePhoto.setEnabled(!importing);
        btnSubmit.setEnabled(!importing);
        btnChoosePhoto.setText(importing ? R.string.photo_loading
                : photoPath == null ? R.string.btn_choose_photo : R.string.btn_change_photo);
        ProductImages.load(imgPreview, photoPath);
    }

    private void submit() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        double price = ProductFormValidator.parsePrice(etPrice.getText().toString());

        boolean titleValid = ProductFormValidator.isTitleValid(title);
        boolean priceValid = price != ProductFormValidator.INVALID_PRICE;
        etTitle.setError(titleValid ? null : getString(R.string.error_title));
        etPrice.setError(priceValid ? null : getString(R.string.error_price));
        if (!titleValid) {
            etTitle.requestFocus();
            return;
        }
        if (!priceValid) {
            etPrice.requestFocus();
            return;
        }

        long userId = getSharedPreferences(Constants.PREFS_NAME, MODE_PRIVATE)
                .getLong(Constants.PREF_USER_ID, Constants.DEFAULT_USER_ID);
        ProductRepository.addProduct(title, price, spCategory.getSelectedItem().toString(),
                description, photoPath == null ? DEFAULT_IMAGE : photoPath, String.valueOf(userId));

        published = true;
        Toast.makeText(this, R.string.product_published, Toast.LENGTH_SHORT).show();
        finish();
    }
}
