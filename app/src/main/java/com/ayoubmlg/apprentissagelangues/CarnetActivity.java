package com.ayoubmlg.apprentissagelangues;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.database.Cursor;
import android.database.SQLException;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.Toast;

public class CarnetActivity extends Activity {
    private BaseLingua base;
    private SimpleCursorAdapter adaptateur;
    private TextView message;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.activity_carnet);
        Ecran.respecterBarresSysteme(this);
        base = BaseLingua.ouvrir(this);

        ListView liste = findViewById(R.id.listeMots);
        message = findViewById(R.id.messageCarnet);
        String[] colonnes = {"mot", "traduction"};
        int[] champs = {R.id.motLigne, R.id.traductionLigne};
        adaptateur = new SimpleCursorAdapter(this, R.layout.ligne_mot, null, colonnes, champs, 0);
        liste.setAdapter(adaptateur);
        liste.setEmptyView(message);
        liste.setOnItemClickListener((parent, vue, position, id) ->
                ouvrirFormulaire(lireMot((Cursor) parent.getItemAtPosition(position), id)));
        liste.setOnItemLongClickListener((parent, vue, position, id) -> {
            afficherMenuMot(vue, lireMot((Cursor) parent.getItemAtPosition(position), id));
            return true;
        });
        findViewById(R.id.retour).setOnClickListener(v -> finish());
        findViewById(R.id.ajouterMot).setOnClickListener(v -> ouvrirFormulaire(null));
        chargerMots();
    }

    private void chargerMots() {
        base.executer(() -> {
            Cursor resultat = null;
            try {
                resultat = base.listerMots();
                resultat.getCount(); // SQLite exécute la requête avant l'affichage de la liste.
            } catch (SQLException erreur) {
                if (resultat != null) {
                    resultat.close();
                }
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        message.setText(R.string.erreur_lecture);
                        Toast.makeText(this, R.string.erreur_lecture, Toast.LENGTH_SHORT).show();
                    }
                });
                return;
            }
            Cursor curseur = resultat;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    curseur.close();
                    return;
                }
                adaptateur.changeCursor(curseur);
                message.setText(R.string.carnet_vide);
            });
        });
    }

    @Override
    protected void onDestroy() {
        adaptateur.changeCursor(null);
        super.onDestroy();
    }

    private MotVocabulaire lireMot(Cursor curseur, long id) {
        String mot = curseur.getString(curseur.getColumnIndexOrThrow("mot"));
        String traduction = curseur.getString(curseur.getColumnIndexOrThrow("traduction"));
        return new MotVocabulaire(id, mot, traduction);
    }

    private void afficherMenuMot(View ancre, MotVocabulaire mot) {
        PopupMenu menu = new PopupMenu(this, ancre);
        menu.inflate(R.menu.menu_mot);
        menu.setOnMenuItemClickListener(element -> {
            if (element.getItemId() == R.id.menuModifierMot) {
                ouvrirFormulaire(mot);
                return true;
            }
            if (element.getItemId() == R.id.menuSupprimerMot) {
                confirmerSuppression(mot);
                return true;
            }
            return false;
        });
        menu.show();
    }

    private void ouvrirFormulaire(MotVocabulaire existant) {
        View formulaire = getLayoutInflater().inflate(R.layout.dialog_mot, null);
        EditText champMot = formulaire.findViewById(R.id.champMot);
        EditText champTraduction = formulaire.findViewById(R.id.champTraduction);
        AlertDialog.Builder construction = new AlertDialog.Builder(this)
                .setTitle(existant == null ? R.string.ajouter_mot : R.string.modifier_mot)
                .setView(formulaire)
                .setPositiveButton(R.string.enregistrer, null)
                .setNegativeButton(R.string.annuler, null);
        if (existant != null) {
            champMot.setText(existant.mot);
            champTraduction.setText(existant.traduction);
            construction.setNeutralButton(R.string.supprimer, (dialog, bouton) -> confirmerSuppression(existant));
        }
        AlertDialog dialogue = construction.create();
        dialogue.setOnShowListener(affichage -> {
            Button enregistrer = dialogue.getButton(DialogInterface.BUTTON_POSITIVE);
            enregistrer.setOnClickListener(v -> {
                String mot = champMot.getText().toString().trim();
                String traduction = champTraduction.getText().toString().trim();
                if (mot.isEmpty()) {
                    champMot.setError(getString(R.string.champ_obligatoire));
                    champMot.requestFocus();
                    return;
                }
                if (traduction.isEmpty()) {
                    champTraduction.setError(getString(R.string.champ_obligatoire));
                    champTraduction.requestFocus();
                    return;
                }
                enregistrer.setEnabled(false);
                Button supprimer = dialogue.getButton(DialogInterface.BUTTON_NEUTRAL);
                if (supprimer != null) {
                    supprimer.setEnabled(false);
                }
                modifierCarnet(() -> {
                    if (existant == null) {
                        base.ajouterMot(mot, traduction);
                    } else {
                        base.modifierMot(existant.id, mot, traduction);
                    }
                }, dialogue::dismiss, () -> {
                    enregistrer.setEnabled(true);
                    if (supprimer != null) {
                        supprimer.setEnabled(true);
                    }
                });
            });
        });
        dialogue.show();
    }

    private void confirmerSuppression(MotVocabulaire mot) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmer_suppression)
                .setMessage(getString(R.string.message_suppression, mot.mot))
                .setNegativeButton(R.string.annuler, null)
                .setPositiveButton(R.string.supprimer, (dialog, bouton) ->
                        modifierCarnet(() -> base.supprimerMot(mot.id), null, null))
                .show();
    }

    private void modifierCarnet(Runnable operation, Runnable succes, Runnable echec) {
        base.executer(() -> {
            try {
                operation.run();
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    if (succes != null) {
                        succes.run();
                    }
                    chargerMots();
                });
            } catch (SQLException erreur) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    Toast.makeText(this, R.string.erreur_sauvegarde, Toast.LENGTH_SHORT).show();
                    if (echec != null) {
                        echec.run();
                    }
                });
            }
        });
    }
}
