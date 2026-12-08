package com.ayoubmlg.apprentissagelangues;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BaseLingua extends SQLiteOpenHelper {
    private static BaseLingua instance;
    private final ExecutorService fileDeTravail = Executors.newSingleThreadExecutor();

    private BaseLingua(Context contexte) {
        super(contexte, "lingua.db", null, 1);
    }

    public static synchronized BaseLingua ouvrir(Context contexte) {
        if (instance == null) {
            instance = new BaseLingua(contexte.getApplicationContext());
        }
        return instance;
    }

    // Les lectures et écritures SQLite passent par un thread secondaire.
    public void executer(Runnable operation) {
        fileDeTravail.execute(operation);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE tentatives (id TEXT PRIMARY KEY NOT NULL, "
                + "lecon_id TEXT NOT NULL, score INTEGER NOT NULL, total INTEGER NOT NULL, "
                + "date_ms INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE mots (id INTEGER PRIMARY KEY, "
                + "mot TEXT NOT NULL, traduction TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int ancienneVersion, int nouvelleVersion) {
        // Ajouter une migration ici si le schéma de la base évolue.
        throw new IllegalStateException("Migration SQLite manquante");
    }

    public void enregistrerTentative(String id, String leconId, int score, int total, long date) {
        ContentValues valeurs = new ContentValues();
        valeurs.put("id", id);
        valeurs.put("lecon_id", leconId);
        valeurs.put("score", score);
        valeurs.put("total", total);
        valeurs.put("date_ms", date);
        // L'identifiant reste le même si l'écran de résultat est recréé.
        getWritableDatabase().insertWithOnConflict("tentatives", null, valeurs,
                SQLiteDatabase.CONFLICT_IGNORE);
    }

    public ArrayList<TentativeQuiz> listerTentatives() {
        ArrayList<TentativeQuiz> tentatives = new ArrayList<>();
        String[] colonnes = {"lecon_id", "score", "total", "date_ms"};
        try (Cursor cursor = getReadableDatabase().query("tentatives", colonnes,
                null, null, null, null, "date_ms DESC, rowid DESC")) {
            while (cursor.moveToNext()) {
                tentatives.add(new TentativeQuiz(cursor.getString(0), cursor.getInt(1),
                        cursor.getInt(2), cursor.getLong(3)));
            }
        }
        return tentatives;
    }

    public Cursor listerMots() {
        // SimpleCursorAdapter utilise la colonne _id comme identifiant de ligne.
        return getReadableDatabase().rawQuery(
                "SELECT id AS _id, mot, traduction FROM mots ORDER BY mot COLLATE NOCASE, id", null);
    }

    public void ajouterMot(String mot, String traduction) {
        getWritableDatabase().insertOrThrow("mots", null, valeursMot(mot, traduction));
    }

    public void modifierMot(long id, String mot, String traduction) {
        getWritableDatabase().update("mots", valeursMot(mot, traduction),
                "id = ?", new String[]{String.valueOf(id)});
    }

    public void supprimerMot(long id) {
        getWritableDatabase().delete("mots", "id = ?", new String[]{String.valueOf(id)});
    }

    private ContentValues valeursMot(String mot, String traduction) {
        ContentValues valeurs = new ContentValues();
        valeurs.put("mot", mot);
        valeurs.put("traduction", traduction);
        return valeurs;
    }
}
