/*
 * Projet : UNIZO
 * Fichier : PublishActivity.java
 * Description : Écran d'ajout d'un produit dans ProductRepository
 * Responsable(s) :
 * - Lina Belarbi
 */
package com.example.unizoapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;
import java.util.List;

public class PublishActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publish);

        Toolbar toolbar = findViewById(R.id.tb_publish);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        EditText etTitle = findViewById(R.id.et_publish_title);
        EditText etPrice = findViewById(R.id.et_publish_price);
        EditText etDescription = findViewById(R.id.et_publish_description);
        Spinner spCategory = findViewById(R.id.sp_publish_category);
        Button btnSubmit = findViewById(R.id.btn_submit_product);

        List<String> categories = new ArrayList<>(ProductRepository.getCategories());
        categories.remove(ProductRepository.CATEGORY_ALL);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categories);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(spinnerAdapter);

        btnSubmit.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String priceText = etPrice.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String category = spCategory.getSelectedItem().toString();

            if (title.isEmpty() || priceText.isEmpty()) {
                Toast.makeText(this, "Titre et prix obligatoires", Toast.LENGTH_SHORT).show();
                return;
            }

            double price;
            try {
                price = Double.parseDouble(priceText);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Prix invalide", Toast.LENGTH_SHORT).show();
                return;
            }

            ProductRepository.addProduct(title, price, category, description);
            Toast.makeText(this, "Annonce publiée", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
