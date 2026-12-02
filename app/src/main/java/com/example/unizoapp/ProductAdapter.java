/*
 * Projet : UNIZO
 * Fichier : ProductAdapter.java
 * Description : Adaptateur RecyclerView pour afficher les cartes produits du catalogue
 * Responsable(s) :
 * - Lina Belarbi
 */
package com.example.unizoapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    public interface OnProductClickListener {
        void onProductClick(Product product);
        void onFavoriteClick(Product product);
    }

    private List<Product> products = new ArrayList<>();
    private final OnProductClickListener listener;

    public ProductAdapter(OnProductClickListener listener) {
        this.listener = listener;
    }

    public void setProducts(List<Product> list) {
        this.products = (list != null) ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Product p = products.get(position);
        h.tvTitle.setText(p.getTitle());
        h.tvCategory.setText(p.getCategory());
        h.tvPrice.setText((int) p.getPrice() + " MAD");

        // Icône cœur plein si favori, vide sinon
        h.btnFavorite.setImageResource(
                p.isFavorite() ? R.drawable.ic_favorite : R.drawable.ic_favorite_border
        );

        String imageUrl = p.getImageUrl();
        int resId = 0;
        if (imageUrl != null && !imageUrl.isEmpty()) {
            resId = h.itemView.getContext().getResources().getIdentifier(
                    imageUrl, "drawable", h.itemView.getContext().getPackageName());
        }
        h.imgProduct.setImageResource(resId != 0 ? resId : R.drawable.ic_camera);

        h.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onProductClick(p);
            }
        });
        h.btnFavorite.setOnClickListener(v -> {
            if (listener != null) {
                listener.onFavoriteClick(p);
            }
        });
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView tvTitle, tvCategory, tvPrice;
        ImageButton btnFavorite;

        ViewHolder(View v) {
            super(v);
            imgProduct = v.findViewById(R.id.imgProduct);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvCategory = v.findViewById(R.id.tvCategory);
            tvPrice = v.findViewById(R.id.tvPrice);
            btnFavorite = v.findViewById(R.id.btnFavorite);
        }
    }
}
