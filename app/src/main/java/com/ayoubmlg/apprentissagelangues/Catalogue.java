package com.ayoubmlg.apprentissagelangues;

import android.content.Context;

import java.util.ArrayList;
import java.util.Locale;

// Les leçons et questions sont intégrées à l'application pour fonctionner hors ligne.
public final class Catalogue {
    public static final String EXTRA_LECON = "lecon";
    public static final String EXTRA_REPONSES = "reponses";
    public static final String EXTRA_TENTATIVE_ID = "tentative_id";
    public static final String EXTRA_TENTATIVE_DATE = "tentative_date";
    public static final int SEUIL_REUSSITE = 4;

    private Catalogue() {
    }

    public static ArrayList<Lecon> lister(Context contexte) {
        int anglais = R.string.langue_anglais;
        int espagnol = R.string.langue_espagnol;
        int[] nombres = {R.string.fr_un, R.string.fr_deux, R.string.fr_trois,
                R.string.fr_quatre, R.string.fr_cinq};
        int[] vieQuotidienne = {R.string.fr_jai_faim, R.string.fr_jai_soif, R.string.fr_ou_gare,
                R.string.fr_combien_coute, R.string.fr_besoin_aide};

        ArrayList<Lecon> lecons = new ArrayList<>();
        lecons.add(salutationsAnglaises(contexte));
        lecons.add(creerLecon(contexte, "anglais-nombres", anglais, R.string.nombres,
                R.string.objectif_nombres_anglais, new int[]{R.string.en_one, R.string.en_two,
                        R.string.en_three, R.string.en_four, R.string.en_five}, nombres));
        lecons.add(creerLecon(contexte, "anglais-vie-quotidienne", anglais, R.string.vie_quotidienne,
                R.string.objectif_vie_anglais, new int[]{R.string.en_hungry, R.string.en_thirsty,
                        R.string.en_where_station, R.string.en_how_much, R.string.en_need_help}, vieQuotidienne));
        lecons.add(creerLecon(contexte, "espagnol-salutations", espagnol, R.string.salutations,
                R.string.objectif_salutations_espagnol, new int[]{R.string.es_hola, R.string.es_gracias,
                        R.string.es_buenas_noches, R.string.es_hasta_luego, R.string.es_adios},
                new int[]{R.string.fr_bonjour, R.string.fr_merci, R.string.fr_bonne_nuit,
                        R.string.fr_a_plus_tard, R.string.fr_au_revoir}));
        lecons.add(creerLecon(contexte, "espagnol-nombres", espagnol, R.string.nombres,
                R.string.objectif_nombres_espagnol, new int[]{R.string.es_uno, R.string.es_dos,
                        R.string.es_tres, R.string.es_cuatro, R.string.es_cinco}, nombres));
        lecons.add(creerLecon(contexte, "espagnol-vie-quotidienne", espagnol, R.string.vie_quotidienne,
                R.string.objectif_vie_espagnol, new int[]{R.string.es_hambre, R.string.es_sed,
                        R.string.es_donde_estacion, R.string.es_cuanto_cuesta, R.string.es_necesito_ayuda}, vieQuotidienne));
        return lecons;
    }

    private static Lecon salutationsAnglaises(Context contexte) {
        ArrayList<Question> questions = new ArrayList<>();
        questions.add(question(contexte, R.string.question_hello,
                new int[]{R.string.fr_bonne_nuit, R.string.fr_bonjour, R.string.fr_merci,
                        R.string.fr_a_bientot}, 1, R.string.explication_hello));
        questions.add(question(contexte, R.string.question_thank_you,
                new int[]{R.string.en_good_night, R.string.en_good_morning,
                        R.string.en_see_you_soon, R.string.en_thank_you},
                3, R.string.explication_thank_you));
        questions.add(question(contexte, R.string.question_good_morning,
                new int[]{R.string.en_good_morning, R.string.en_see_you_soon,
                        R.string.en_thank_you, R.string.en_good_night},
                0, R.string.explication_good_morning));
        questions.add(question(contexte, R.string.question_good_night,
                new int[]{R.string.fr_merci, R.string.fr_a_bientot, R.string.fr_bonne_nuit,
                        R.string.fr_bonjour}, 2, R.string.explication_good_night));
        questions.add(question(contexte, R.string.question_see_you_soon,
                new int[]{R.string.en_hello, R.string.en_see_you_soon, R.string.en_thank_you,
                        R.string.en_good_morning}, 1, R.string.explication_see_you_soon));

        return new Lecon("anglais-salutations", R.string.langue_anglais, R.string.salutations,
                R.string.objectif_salutations,
                new int[]{R.string.en_hello, R.string.en_good_morning, R.string.en_good_night,
                        R.string.en_thank_you, R.string.en_see_you_soon},
                new int[]{R.string.fr_bonjour, R.string.fr_bonjour, R.string.fr_bonne_nuit,
                        R.string.fr_merci, R.string.fr_a_bientot}, questions);
    }

    private static Question question(Context contexte, int enonce, int[] choix, int bonneReponse, int explication) {
        String[] textes = new String[choix.length];
        for (int i = 0; i < choix.length; i++) {
            textes[i] = contexte.getString(choix[i]);
        }
        return new Question(contexte.getString(enonce), textes, bonneReponse, contexte.getString(explication));
    }

    private static Lecon creerLecon(Context contexte, String id, int langue, int titre, int objectif,
                                    int[] expressions, int[] traductions) {
        ArrayList<Question> questions = new ArrayList<>();
        String nomLangue = contexte.getString(langue).toLowerCase(Locale.ROOT);
        for (int i = 0; i < expressions.length; i++) {
            boolean versFrancais = i % 2 == 0;
            int[] reponses = versFrancais ? traductions : expressions;
            String expression = contexte.getString(expressions[i]);
            String traduction = contexte.getString(traductions[i]);
            String enonce = versFrancais
                    ? contexte.getString(R.string.question_vers_francais, expression)
                    : contexte.getString(R.string.question_vers_langue, traduction, nomLangue);
            String explication = contexte.getString(R.string.explication_traduction, expression, traduction);

            // Chaque carte donne une question. Les trois autres choix viennent des cartes voisines.
            String[] choix = new String[4];
            int bonneReponse = (i + 1) % choix.length;
            choix[bonneReponse] = contexte.getString(reponses[i]);
            int autreCarte = i;
            for (int j = 0; j < choix.length; j++) {
                if (j != bonneReponse) {
                    autreCarte = (autreCarte + 1) % expressions.length;
                    choix[j] = contexte.getString(reponses[autreCarte]);
                }
            }
            questions.add(new Question(enonce, choix, bonneReponse, explication));
        }
        return new Lecon(id, langue, titre, objectif, expressions, traductions, questions);
    }

    public static Lecon trouver(Context contexte, String id) {
        for (Lecon lecon : lister(contexte)) {
            if (lecon.id.equals(id)) {
                return lecon;
            }
        }
        return null;
    }
}
