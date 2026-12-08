package com.ayoubmlg.apprentissagelangues;

import android.app.Activity;
import android.database.SQLException;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class ProgressionActivity extends Activity {
    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.activity_progression);
        Ecran.respecterBarresSysteme(this);
        findViewById(R.id.retour).setOnClickListener(v -> finish());
        TextView bilan = findViewById(R.id.bilanProgression);
        BaseLingua base = BaseLingua.ouvrir(this);
        base.executer(() -> {
            try {
                ArrayList<TentativeQuiz> tentatives = base.listerTentatives();
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        afficherProgression(tentatives);
                    }
                });
            } catch (SQLException erreur) {
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        bilan.setText(R.string.erreur_lecture);
                    }
                });
            }
        });
    }

    private void afficherProgression(ArrayList<TentativeQuiz> tentatives) {
        LinearLayout meilleursScores = findViewById(R.id.meilleursScores);
        LinearLayout historique = findViewById(R.id.historique);
        ArrayList<Lecon> lecons = Catalogue.lister(this);
        HashMap<String, String> titres = new HashMap<>();
        int validees = 0;
        for (Lecon lecon : lecons) {
            String titre = lecon.titreComplet(this);
            titres.put(lecon.id, titre);
            TentativeQuiz meilleure = null;
            for (TentativeQuiz tentative : tentatives) {
                if (lecon.id.equals(tentative.leconId)
                        && (meilleure == null || tentative.score > meilleure.score)) {
                    meilleure = tentative;
                }
            }
            String detail = getString(R.string.aucune_tentative);
            if (meilleure != null) {
                boolean reussie = meilleure.score >= Catalogue.SEUIL_REUSSITE;
                if (reussie) {
                    validees++;
                }
                detail = getString(R.string.meilleur_score_format, meilleure.score, meilleure.total,
                        getString(reussie ? R.string.lecon_validee : R.string.lecon_a_revoir));
            }
            ajouterLigne(meilleursScores, titre, detail);
        }

        int pourcentage = lecons.isEmpty() ? 0 : 100 * validees / lecons.size();
        TextView bilan = findViewById(R.id.bilanProgression);
        bilan.setText(getString(R.string.progression_format, validees, lecons.size(), pourcentage));
        ProgressBar barre = findViewById(R.id.barreProgression);
        barre.setProgress(pourcentage);

        TextView messageHistorique = findViewById(R.id.messageHistorique);
        messageHistorique.setVisibility(tentatives.isEmpty() ? View.VISIBLE : View.GONE);
        DateFormat formatDate = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale.FRANCE);
        for (TentativeQuiz tentative : tentatives) {
            String titre = titres.get(tentative.leconId);
            if (titre == null) {
                titre = tentative.leconId;
            }
            ajouterLigne(historique, titre, getString(R.string.tentative_format,
                    tentative.score, tentative.total, formatDate.format(new Date(tentative.date))));
        }
    }

    private void ajouterLigne(LinearLayout groupe, String titre, String detail) {
        View ligne = getLayoutInflater().inflate(R.layout.ligne_correction, groupe, false);
        TextView titreLigne = ligne.findViewById(R.id.titreCorrection);
        TextView detailLigne = ligne.findViewById(R.id.detailCorrection);
        titreLigne.setText(titre);
        detailLigne.setText(detail);
        groupe.addView(ligne);
    }
}
