package com.ayoubmlg.apprentissagelangues;

import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

import javax.net.ssl.HttpsURLConnection;

public final class DictionnaireApi {
    private static final String ADRESSE = "https://api.dictionaryapi.dev/api/v2/entries/en/";
    private static final int DELAI_MS = 8_000;
    private static final int LIMITE_DEFINITIONS = 6;

    private DictionnaireApi() {
    }

    public static ArrayList<String> rechercher(String mot) throws IOException, JSONException {
        URL url = new URL(ADRESSE + Uri.encode(mot));
        HttpsURLConnection connexion = (HttpsURLConnection) url.openConnection();
        connexion.setRequestMethod("GET");
        connexion.setConnectTimeout(DELAI_MS);
        connexion.setReadTimeout(DELAI_MS);
        connexion.setInstanceFollowRedirects(false);
        connexion.setRequestProperty("Accept", "application/json");

        try {
            int code = connexion.getResponseCode();
            if (code == HttpsURLConnection.HTTP_NOT_FOUND) {
                return new ArrayList<>();
            }
            if (code != HttpsURLConnection.HTTP_OK) {
                throw new JSONException("Réponse HTTP inattendue : " + code);
            }

            StringBuilder texte = new StringBuilder();
            try (BufferedReader lecteur = new BufferedReader(new InputStreamReader(
                    connexion.getInputStream(), StandardCharsets.UTF_8))) {
                char[] tampon = new char[4096];
                int longueur;
                while ((longueur = lecteur.read(tampon)) != -1) {
                    texte.append(tampon, 0, longueur);
                    if (texte.length() > 512_000) {
                        throw new JSONException("Réponse trop volumineuse");
                    }
                }
            }
            return lireDefinitions(new JSONArray(texte.toString()));
        } finally {
            connexion.disconnect();
        }
    }

    private static ArrayList<String> lireDefinitions(JSONArray entrees) throws JSONException {
        ArrayList<String> resultats = new ArrayList<>();
        for (int i = 0; i < entrees.length(); i++) {
            JSONArray sens = entrees.getJSONObject(i).getJSONArray("meanings");
            for (int j = 0; j < sens.length(); j++) {
                JSONObject sensCourant = sens.getJSONObject(j);
                String categorie = sensCourant.optString("partOfSpeech").trim();
                JSONArray definitions = sensCourant.getJSONArray("definitions");
                for (int k = 0; k < definitions.length(); k++) {
                    String definition = definitions.getJSONObject(k).optString("definition").trim();
                    if (definition.isEmpty()) {
                        continue;
                    }
                    if (definition.length() > 1_000) {
                        definition = definition.substring(0, 1_000) + "…";
                    }
                    String ligne = categorie.isEmpty() ? definition : categorie + "\n" + definition;
                    if (!resultats.contains(ligne)) {
                        resultats.add(ligne);
                        if (resultats.size() == LIMITE_DEFINITIONS) {
                            return resultats;
                        }
                    }
                }
            }
        }
        return resultats;
    }
}
