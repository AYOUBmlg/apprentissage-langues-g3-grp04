package com.ayoubmlg.apprentissagelangues;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

public final class RappelRevision {
    static final String CANAL = "revisions";
    static final String ACTION_RAPPEL = "com.ayoubmlg.apprentissagelangues.RAPPEL_REVISION";
    static final String DATE_RAPPEL = "date_rappel";
    private static final int CODE_ALARME = 1;

    private RappelRevision() {
    }

    public static void programmer(Context contexte, long date) {
        PendingIntent action = creerAction(contexte, PendingIntent.FLAG_UPDATE_CURRENT, date);
        AlarmManager alarmes = contexte.getSystemService(AlarmManager.class);
        // Une révision peut être rappelée un peu plus tard selon l'état de la batterie.
        alarmes.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, date, action);
        preferences(contexte).edit().putLong(DATE_RAPPEL, date).apply();
    }

    public static void annuler(Context contexte) {
        PendingIntent action = creerAction(contexte, PendingIntent.FLAG_NO_CREATE, 0);
        if (action != null) {
            contexte.getSystemService(AlarmManager.class).cancel(action);
            action.cancel();
        }
        preferences(contexte).edit().remove(DATE_RAPPEL).apply();
    }

    public static long prochainRappel(Context contexte) {
        if (creerAction(contexte, PendingIntent.FLAG_NO_CREATE, 0) == null) {
            return 0;
        }
        return preferences(contexte).getLong(DATE_RAPPEL, 0);
    }

    static SharedPreferences preferences(Context contexte) {
        return contexte.getSharedPreferences("revision", Context.MODE_PRIVATE);
    }

    static void creerCanal(Context contexte) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(CANAL,
                    contexte.getString(R.string.rappel_canal), NotificationManager.IMPORTANCE_DEFAULT);
            contexte.getSystemService(NotificationManager.class).createNotificationChannel(canal);
        }
    }

    static boolean notificationsActives(Context contexte) {
        NotificationManager gestionnaire = contexte.getSystemService(NotificationManager.class);
        if (!gestionnaire.areNotificationsEnabled()) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = gestionnaire.getNotificationChannel(CANAL);
            return canal == null || canal.getImportance() != NotificationManager.IMPORTANCE_NONE;
        }
        return true;
    }

    private static PendingIntent creerAction(Context contexte, int mode, long date) {
        Intent intent = new Intent(contexte, RappelReceiver.class);
        intent.setAction(ACTION_RAPPEL);
        intent.putExtra(DATE_RAPPEL, date);
        return PendingIntent.getBroadcast(contexte, CODE_ALARME, intent,
                mode | PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_ONE_SHOT);
    }
}
