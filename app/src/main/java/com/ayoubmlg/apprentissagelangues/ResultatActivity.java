package com.ayoubmlg.apprentissagelangues;

import android.app.Activity;
import android.content.Intent;
import android.database.SQLException;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

public class ResultatActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Lecon lecon = Catalogue.trouver(this, getIntent().getStringExtra(Catalogue.EXTRA_LECON));
        int[] reponses = getIntent().getIntArrayExtra(Catalogue.EXTRA_REPONSES);
        if (lecon == null || reponses == null || reponses.length != lecon.questions.size()) {
            finish();
            return;
        }
        setContentView(R.layout.activity_resultat);
        Ecran.respecterBarresSysteme(this);
        TextView titreLecon = findViewById(R.id.leconDuResultat);
        titreLecon.setText(lecon.titreComplet(this));

        LinearLayout liste = findViewById(R.id.listeCorrections);
        int score = 0;
        for (int i = 0; i < reponses.length; i++) {
            Question question = lecon.questions.get(i);
            if (reponses[i] == question.bonneReponse) {
                score++;
            }
            View ligne = getLayoutInflater().inflate(R.layout.ligne_correction, liste, false);
            TextView titre = ligne.findViewById(R.id.titreCorrection);
            TextView detail = ligne.findViewById(R.id.detailCorrection);
            titre.setText(getString(R.string.titre_correction, i + 1, question.enonce));
            detail.setText(getString(R.string.detail_correction,
                    question.choix[reponses[i]], question.choix[question.bonneReponse]));
            liste.addView(ligne);
        }

        TextView note = findViewById(R.id.score);
        TextView bilan = findViewById(R.id.bilan);
        note.setText(getString(R.string.score_format, score, reponses.length));
        bilan.setText(getString(score >= Catalogue.SEUIL_REUSSITE ? R.string.reussi : R.string.a_revoir,
                Catalogue.SEUIL_REUSSITE, reponses.length));

        int scoreFinal = score;
        findViewById(R.id.partagerScore).setOnClickListener(
                v -> partagerResultat(lecon, scoreFinal, reponses.length));

        String tentativeId = getIntent().getStringExtra(Catalogue.EXTRA_TENTATIVE_ID);
        long date = getIntent().getLongExtra(Catalogue.EXTRA_TENTATIVE_DATE, System.currentTimeMillis());
        if (tentativeId != null) {
            findViewById(R.id.reessayerSauvegarde).setOnClickListener(
                    v -> enregistrerResultat(tentativeId, lecon.id, scoreFinal, reponses.length, date));
            enregistrerResultat(tentativeId, lecon.id, scoreFinal, reponses.length, date);
        }

        findViewById(R.id.recommencer).setOnClickListener(v -> {
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra(Catalogue.EXTRA_LECON, lecon.id);
            startActivity(intent);
            finish();
        });
        findViewById(R.id.accueil).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void partagerResultat(Lecon lecon, int score, int total) {
        Intent partage = new Intent(Intent.ACTION_SEND);
        partage.setType("text/plain");
        partage.putExtra(Intent.EXTRA_TEXT,
                getString(R.string.partage_texte, score, total, lecon.titreComplet(this)));
        startActivity(Intent.createChooser(partage, getString(R.string.partage_titre)));
    }

    private void enregistrerResultat(String id, String leconId, int score, int total, long date) {
        TextView statut = findViewById(R.id.statutSauvegarde);
        View reessayer = findViewById(R.id.reessayerSauvegarde);
        statut.setText(R.string.sauvegarde_en_cours);
        reessayer.setVisibility(View.GONE);
        BaseLingua base = BaseLingua.ouvrir(this);
        base.executer(() -> {
            try {
                base.enregistrerTentative(id, leconId, score, total, date);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        statut.setText(R.string.resultat_enregistre);
                    }
                });
            } catch (SQLException erreur) {
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        statut.setText(R.string.erreur_resultat);
                        reessayer.setVisibility(View.VISIBLE);
                    }
                });
            }
        });
    }
}
