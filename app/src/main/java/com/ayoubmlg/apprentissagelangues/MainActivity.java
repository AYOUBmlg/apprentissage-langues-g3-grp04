package com.ayoubmlg.apprentissagelangues;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toolbar;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private final ArrayList<Lecon> leconsAffichees = new ArrayList<>();
    private Spinner choixLangue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Ecran.respecterBarresSysteme(this);
        Toolbar barre = findViewById(R.id.barreAccueil);
        setActionBar(barre);

        ArrayList<Lecon> lecons = Catalogue.lister(this);

        ListView liste = findViewById(R.id.listeLecons);
        View entete = getLayoutInflater().inflate(R.layout.entete_accueil, liste, false);
        entete.findViewById(R.id.ouvrirCarnet).setOnClickListener(v ->
                startActivity(new Intent(this, CarnetActivity.class)));
        entete.findViewById(R.id.ouvrirProgression).setOnClickListener(v ->
                startActivity(new Intent(this, ProgressionActivity.class)));
        entete.findViewById(R.id.ouvrirDictionnaire).setOnClickListener(v ->
                startActivity(new Intent(this, DictionnaireActivity.class)));
        liste.addHeaderView(entete, null, false);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.ligne_lecon,
                R.id.titreLigne, new ArrayList<>());
        liste.setAdapter(adapter);
        choixLangue = entete.findViewById(R.id.choixLangue);
        int[] langues = {R.string.langue_anglais, R.string.langue_espagnol};
        ArrayAdapter<String> languesAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{getString(langues[0]), getString(langues[1])});
        languesAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        choixLangue.setAdapter(languesAdapter);
        if (savedInstanceState != null) {
            choixLangue.setSelection(savedInstanceState.getInt("langueSelectionnee"));
        }
        afficherLecons(lecons, langues[choixLangue.getSelectedItemPosition()], adapter);
        choixLangue.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View vue, int position, long id) {
                afficherLecons(lecons, langues[position], adapter);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        liste.setOnItemClickListener((parent, vue, position, id) -> {
            Intent intent = new Intent(MainActivity.this, LeconActivity.class);
            int indexLecon = position - liste.getHeaderViewsCount();
            if (indexLecon < 0 || indexLecon >= leconsAffichees.size()) {
                return;
            }
            intent.putExtra(Catalogue.EXTRA_LECON, leconsAffichees.get(indexLecon).id);
            startActivity(intent);
        });
    }

    private void afficherLecons(ArrayList<Lecon> lecons, int langue, ArrayAdapter<String> adapter) {
        leconsAffichees.clear();
        adapter.clear();
        for (Lecon lecon : lecons) {
            if (lecon.langue == langue) {
                leconsAffichees.add(lecon);
                adapter.add(getString(lecon.titre));
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle etat) {
        etat.putInt("langueSelectionnee", choixLangue.getSelectedItemPosition());
        super.onSaveInstanceState(etat);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_accueil, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem element) {
        if (element.getItemId() == R.id.menuRappel) {
            startActivity(new Intent(this, RappelActivity.class));
            return true;
        }
        if (element.getItemId() == R.id.menuProgression) {
            startActivity(new Intent(this, ProgressionActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(element);
    }
}
