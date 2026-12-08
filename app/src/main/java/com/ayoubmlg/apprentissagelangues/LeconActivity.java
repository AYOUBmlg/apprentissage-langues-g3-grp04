package com.ayoubmlg.apprentissagelangues;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class LeconActivity extends Activity {
    private Lecon lecon;
    private int position;
    private boolean traductionVisible;

    private TextView compteur;
    private TextView expression;
    private TextView traduction;
    private Button boutonTraduction;
    private Button precedent;
    private Button suivant;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        lecon = Catalogue.trouver(this, getIntent().getStringExtra(Catalogue.EXTRA_LECON));
        if (lecon == null) {
            finish();
            return;
        }
        setContentView(R.layout.activity_lecon);
        Ecran.respecterBarresSysteme(this);

        TextView titre = findViewById(R.id.titreLecon);
        TextView langue = findViewById(R.id.langueLecon);
        TextView objectif = findViewById(R.id.objectifLecon);
        titre.setText(lecon.titre);
        langue.setText(lecon.langue);
        objectif.setText(lecon.objectif);
        compteur = findViewById(R.id.compteurCartes);
        expression = findViewById(R.id.expression);
        traduction = findViewById(R.id.traduction);
        boutonTraduction = findViewById(R.id.boutonTraduction);
        precedent = findViewById(R.id.cartePrecedente);
        suivant = findViewById(R.id.carteSuivante);

        if (savedInstanceState != null) {
            position = savedInstanceState.getInt("position");
            traductionVisible = savedInstanceState.getBoolean("traductionVisible");
        }

        findViewById(R.id.retour).setOnClickListener(v -> finish());
        boutonTraduction.setOnClickListener(v -> {
            traductionVisible = !traductionVisible;
            afficherCarte();
        });
        precedent.setOnClickListener(v -> changerCarte(-1));
        suivant.setOnClickListener(v -> changerCarte(1));
        findViewById(R.id.commencerQuiz).setOnClickListener(v -> {
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra(Catalogue.EXTRA_LECON, lecon.id);
            startActivity(intent);
        });
        afficherCarte();
    }

    private void changerCarte(int pas) {
        position += pas;
        traductionVisible = false;
        afficherCarte();
    }

    private void afficherCarte() {
        compteur.setText(getString(R.string.compteur_cartes, position + 1, lecon.expressions.length));
        expression.setText(lecon.expressions[position]);
        traduction.setText(lecon.traductions[position]);
        traduction.setVisibility(traductionVisible ? View.VISIBLE : View.INVISIBLE);
        boutonTraduction.setText(traductionVisible ? R.string.cacher_traduction : R.string.voir_traduction);
        precedent.setEnabled(position > 0);
        suivant.setEnabled(position < lecon.expressions.length - 1);
    }

    @Override
    protected void onSaveInstanceState(Bundle etat) {
        super.onSaveInstanceState(etat);
        etat.putInt("position", position);
        etat.putBoolean("traductionVisible", traductionVisible);
    }
}
