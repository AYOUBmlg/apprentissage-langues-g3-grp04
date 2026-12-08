package com.ayoubmlg.apprentissagelangues;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Arrays;
import java.util.UUID;

public class QuizActivity extends Activity {
    private Lecon lecon;
    private int position;
    private int[] reponses;
    private TextView compteur;
    private TextView enonce;
    private TextView correction;
    private RadioGroup groupe;
    private RadioButton[] choix;
    private Button continuer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        lecon = Catalogue.trouver(this, getIntent().getStringExtra(Catalogue.EXTRA_LECON));
        if (lecon == null) {
            finish();
            return;
        }
        setContentView(R.layout.activity_quiz);
        Ecran.respecterBarresSysteme(this);
        TextView titreLecon = findViewById(R.id.leconDuQuiz);
        titreLecon.setText(lecon.titreComplet(this));
        compteur = findViewById(R.id.compteurQuestions);
        enonce = findViewById(R.id.enonce);
        correction = findViewById(R.id.correction);
        groupe = findViewById(R.id.groupeReponses);
        continuer = findViewById(R.id.continuer);
        choix = new RadioButton[]{findViewById(R.id.reponse1), findViewById(R.id.reponse2),
                findViewById(R.id.reponse3), findViewById(R.id.reponse4)};

        reponses = new int[lecon.questions.size()];
        Arrays.fill(reponses, -1);
        if (savedInstanceState != null) {
            position = savedInstanceState.getInt("position");
            reponses = savedInstanceState.getIntArray("reponses");
        }

        findViewById(R.id.retour).setOnClickListener(v -> finish());
        continuer.setOnClickListener(v -> traiterClic());
        afficherQuestion();
        if (savedInstanceState != null && reponses[position] == -1) {
            groupe.check(savedInstanceState.getInt("choix", View.NO_ID));
        }
    }

    private void traiterClic() {
        if (reponses[position] == -1) {
            int choixId = groupe.getCheckedRadioButtonId();
            if (choixId == View.NO_ID) {
                Toast.makeText(this, R.string.choisir_reponse, Toast.LENGTH_SHORT).show();
                return;
            }
            for (int i = 0; i < choix.length; i++) {
                if (choix[i].getId() == choixId) {
                    reponses[position] = i;
                    break;
                }
            }
            afficherQuestion();
        } else if (position + 1 < lecon.questions.size()) {
            position++;
            afficherQuestion();
        } else {
            Intent intent = new Intent(this, ResultatActivity.class);
            intent.putExtra(Catalogue.EXTRA_LECON, lecon.id);
            intent.putExtra(Catalogue.EXTRA_REPONSES, reponses);
            intent.putExtra(Catalogue.EXTRA_TENTATIVE_ID, UUID.randomUUID().toString());
            intent.putExtra(Catalogue.EXTRA_TENTATIVE_DATE, System.currentTimeMillis());
            startActivity(intent);
            finish();
        }
    }

    private void afficherQuestion() {
        Question question = lecon.questions.get(position);
        compteur.setText(getString(R.string.compteur_questions, position + 1, lecon.questions.size()));
        enonce.setText(question.enonce);
        groupe.clearCheck();
        int reponse = reponses[position];
        for (int i = 0; i < choix.length; i++) {
            choix[i].setText(question.choix[i]);
            choix[i].setEnabled(reponse == -1);
        }

        if (reponse == -1) {
            correction.setVisibility(View.GONE);
            continuer.setText(R.string.valider_reponse);
        } else {
            groupe.check(choix[reponse].getId());
            int retour = reponse == question.bonneReponse ? R.string.reponse_correcte : R.string.reponse_incorrecte;
            correction.setText(getString(R.string.feedback, getString(retour), question.explication));
            correction.setVisibility(View.VISIBLE);
            continuer.setText(position + 1 == lecon.questions.size() ? R.string.voir_resultat : R.string.question_suivante);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle etat) {
        super.onSaveInstanceState(etat);
        etat.putInt("position", position);
        etat.putIntArray("reponses", reponses);
        etat.putInt("choix", groupe.getCheckedRadioButtonId());
    }
}
