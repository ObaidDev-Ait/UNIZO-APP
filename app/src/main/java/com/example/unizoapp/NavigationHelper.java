package com.example.unizoapp;

import android.app.Activity;
import android.content.Intent;
import android.view.View;

/**
 * Helper partagé pour configurer la barre de navigation inférieure.
 */
final class NavigationHelper {

    private NavigationHelper() {}

    static void setupBottomNav(Activity activity, int activeViewId) {
        View navHome = activity.findViewById(R.id.ll_nav_home);
        View navFavorites = activity.findViewById(R.id.ll_nav_favorites);
        View navMessages = activity.findViewById(R.id.ll_nav_messages);
        View navProfile = activity.findViewById(R.id.ll_nav_profile);

        View activeView = activity.findViewById(activeViewId);
        if (activeView != null) {
            activeView.setSelected(true);
        }

        if (navHome != null && activeViewId != R.id.ll_nav_home) {
            navHome.setOnClickListener(v -> {
                activity.startActivity(new Intent(activity, HomeActivity.class));
                activity.finish();
            });
        }
        if (navFavorites != null && activeViewId != R.id.ll_nav_favorites) {
            navFavorites.setOnClickListener(v -> {
                activity.startActivity(new Intent(activity, FavoritesActivity.class));
                activity.finish();
            });
        }
        if (navMessages != null) {
            navMessages.setOnClickListener(v -> {
                Intent intent = new Intent(activity, ChatActivity.class);
                intent.putExtra("productId", 1L);
                activity.startActivity(intent);
            });
        }
        if (navProfile != null && activeViewId != R.id.ll_nav_profile) {
            navProfile.setOnClickListener(v -> {
                activity.startActivity(new Intent(activity, ProfileActivity.class));
                activity.finish();
            });
        }
    }
}
