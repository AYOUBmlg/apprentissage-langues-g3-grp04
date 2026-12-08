package com.ayoubmlg.apprentissagelangues;

import android.app.Activity;
import android.graphics.Insets;
import android.os.Build;
import android.view.View;
import android.view.WindowInsets;

public final class Ecran {
    private Ecran() {
    }

    public static void respecterBarresSysteme(Activity activity) {
        // Android 15 peut afficher l'écran derrière les barres système.
        // Ce réglage d'affichage reste séparé de la logique des leçons et du quiz.
        if (Build.VERSION.SDK_INT >= 35) {
            View racine = activity.findViewById(R.id.racine);
            racine.setOnApplyWindowInsetsListener((vue, windowInsets) -> {
                Insets marges = windowInsets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()
                                | WindowInsets.Type.ime());
                vue.setPadding(marges.left, marges.top, marges.right, marges.bottom);
                return WindowInsets.CONSUMED;
            });
            racine.requestApplyInsets();
        }
    }
}
