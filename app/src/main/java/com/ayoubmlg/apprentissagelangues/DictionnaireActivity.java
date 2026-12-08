package com.ayoubmlg.apprentissagelangues;

import android.app.Activity;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import org.json.JSONException;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DictionnaireActivity extends Activity {
    private final ExecutorService reseau = Executors.newSingleThreadExecutor();
    private final ArrayList<String> definitions = new ArrayList<>();
    private EditText champ;
    private Button bouton;
    private ProgressBar barre;
    private TextView message;
    private TextView source;
    private ArrayAdapter<String> adaptateur;
    private String motRecherche = "";
    private int erreur;
    private boolean chargement;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.activity_dictionnaire);
        Ecran.respecterBarresSysteme(this);
        ListView liste = findViewById(R.id.listeDefinitions);
        liste.setItemsCanFocus(true);
        View entete = getLayoutInflater().inflate(R.layout.entete_dictionnaire, liste, false);
        liste.addHeaderView(entete, null, false);
        champ = entete.findViewById(R.id.champRecherche);
        bouton = entete.findViewById(R.id.rechercherMot);
        barre = entete.findViewById(R.id.chargementDictionnaire);
        message = entete.findViewById(R.id.messageDictionnaire);
        source = entete.findViewById(R.id.sourceDictionnaire);
        adaptateur = new ArrayAdapter<>(this, R.layout.ligne_mot, definitions);
        liste.setAdapter(adaptateur);

        entete.findViewById(R.id.retour).setOnClickListener(v -> finish());
        bouton.setOnClickListener(v -> lancerRecherche());
        champ.setOnEditorActionListener((v, action, evenement) -> {
            if (action == EditorInfo.IME_ACTION_SEARCH) {
                lancerRecherche();
                return true;
            }
            return false;
        });

        if (etat != null) {
            champ.setText(etat.getString("texteSaisi", ""));
            motRecherche = etat.getString("motRecherche", "");
            erreur = etat.getInt("erreur");
            ArrayList<String> precedentes = etat.getStringArrayList("definitions");
            if (precedentes != null) {
                definitions.addAll(precedentes);
            }
            if (etat.getBoolean("chargement") && !motRecherche.isEmpty()) {
                rechercher(motRecherche);
                return;
            }
        }
        afficherEtat();
    }

    private void lancerRecherche() {
        if (chargement) {
            return;
        }
        String mot = champ.getText().toString().trim().replace('’', '\'').toLowerCase(Locale.ROOT);
        if (!mot.matches("[a-z]+(?:[ '-][a-z]+)*")) {
            champ.setError(getString(R.string.dictionnaire_mot_requis));
            champ.requestFocus();
            return;
        }
        champ.setError(null);
        InputMethodManager clavier = getSystemService(InputMethodManager.class);
        clavier.hideSoftInputFromWindow(champ.getWindowToken(), 0);
        rechercher(mot);
    }

    private void rechercher(String mot) {
        motRecherche = mot;
        erreur = 0;
        definitions.clear();
        chargement = true;
        afficherEtat();
        reseau.execute(() -> {
            try {
                terminerRecherche(DictionnaireApi.rechercher(mot), 0);
            } catch (SocketTimeoutException delai) {
                terminerRecherche(new ArrayList<>(), R.string.dictionnaire_delai);
            } catch (IOException connexion) {
                terminerRecherche(new ArrayList<>(), R.string.dictionnaire_connexion);
            } catch (JSONException reponse) {
                terminerRecherche(new ArrayList<>(), R.string.dictionnaire_service);
            }
        });
    }

    private void terminerRecherche(ArrayList<String> resultats, int messageErreur) {
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            definitions.clear();
            definitions.addAll(resultats);
            erreur = messageErreur;
            chargement = false;
            afficherEtat();
        });
    }

    private void afficherEtat() {
        bouton.setEnabled(!chargement);
        barre.setVisibility(chargement ? View.VISIBLE : View.GONE);
        source.setVisibility(definitions.isEmpty() ? View.GONE : View.VISIBLE);
        if (chargement) {
            message.setText(R.string.dictionnaire_chargement);
        } else if (erreur != 0) {
            message.setText(erreur);
        } else if (motRecherche.isEmpty()) {
            message.setText(R.string.dictionnaire_exemple);
        } else if (definitions.isEmpty()) {
            message.setText(getString(R.string.dictionnaire_introuvable, motRecherche));
        } else {
            message.setText(getString(R.string.dictionnaire_resultats, motRecherche));
            String lien = "https://en.wiktionary.org/wiki/" + Uri.encode(motRecherche.replace(' ', '_'));
            source.setText(getString(R.string.dictionnaire_source, lien));
        }
        adaptateur.notifyDataSetChanged();
    }

    @Override
    protected void onSaveInstanceState(Bundle etat) {
        super.onSaveInstanceState(etat);
        etat.putString("texteSaisi", champ.getText().toString());
        etat.putString("motRecherche", motRecherche);
        etat.putInt("erreur", erreur);
        etat.putBoolean("chargement", chargement);
        etat.putStringArrayList("definitions", new ArrayList<>(definitions));
    }

    @Override
    protected void onDestroy() {
        reseau.shutdownNow();
        super.onDestroy();
    }
}
