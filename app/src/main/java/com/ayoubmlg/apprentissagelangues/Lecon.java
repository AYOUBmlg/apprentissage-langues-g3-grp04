package com.ayoubmlg.apprentissagelangues;

import android.content.Context;

import java.util.ArrayList;

public class Lecon {
    public final String id;
    public final int langue;
    public final int titre;
    public final int objectif;
    public final int[] expressions;
    public final int[] traductions;
    public final ArrayList<Question> questions;

    public Lecon(String id, int langue, int titre, int objectif, int[] expressions,
                int[] traductions, ArrayList<Question> questions) {
        this.id = id;
        this.langue = langue;
        this.titre = titre;
        this.objectif = objectif;
        this.expressions = expressions;
        this.traductions = traductions;
        this.questions = questions;
    }

    public String titreComplet(Context contexte) {
        return contexte.getString(R.string.titre_lecon_langue,
                contexte.getString(titre), contexte.getString(langue));
    }
}
