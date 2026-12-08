package com.ayoubmlg.apprentissagelangues;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

public class RappelReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context contexte, Intent intent) {
        if (!RappelRevision.ACTION_RAPPEL.equals(intent.getAction())) {
            return;
        }
        SharedPreferences preferences = RappelRevision.preferences(contexte);
        long date = intent.getLongExtra(RappelRevision.DATE_RAPPEL, 0);
        if (date == 0 || date != preferences.getLong(RappelRevision.DATE_RAPPEL, 0)) {
            return;
        }
        preferences.edit().remove(RappelRevision.DATE_RAPPEL).apply();
        if (Build.VERSION.SDK_INT >= 33
                && contexte.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        if (!RappelRevision.notificationsActives(contexte)) {
            return;
        }
        RappelRevision.creerCanal(contexte);

        Intent accueil = new Intent(contexte, MainActivity.class);
        accueil.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent ouvrir = PendingIntent.getActivity(contexte, 2, accueil,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification.Builder notification;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notification = new Notification.Builder(contexte, RappelRevision.CANAL);
        } else {
            notification = new Notification.Builder(contexte).setDefaults(Notification.DEFAULT_ALL);
        }
        notification.setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(contexte.getString(R.string.rappel_notification_titre))
                .setContentText(contexte.getString(R.string.rappel_notification_texte))
                .setCategory(Notification.CATEGORY_REMINDER)
                .setContentIntent(ouvrir)
                .setAutoCancel(true);
        contexte.getSystemService(NotificationManager.class).notify(1, notification.build());
    }
}
