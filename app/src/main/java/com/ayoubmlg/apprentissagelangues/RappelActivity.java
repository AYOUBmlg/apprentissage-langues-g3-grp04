package com.ayoubmlg.apprentissagelangues;

import android.Manifest;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class RappelActivity extends Activity {
    private static final int DEMANDE_NOTIFICATIONS = 1;
    private long dateEnAttente;
    private TextView etatRappel;
    private View avisNotifications;
    private View parametres;
    private Button annuler;
    private final SharedPreferences.OnSharedPreferenceChangeListener changementRappel =
            (preferences, cle) -> afficherEtat();

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.activity_rappel);
        Ecran.respecterBarresSysteme(this);
        if (etat != null) {
            dateEnAttente = etat.getLong("dateEnAttente");
        }

        RadioGroup delai = findViewById(R.id.delaiRappel);
        etatRappel = findViewById(R.id.etatRappel);
        avisNotifications = findViewById(R.id.avisNotifications);
        parametres = findViewById(R.id.parametresNotifications);
        annuler = findViewById(R.id.annulerRappel);

        findViewById(R.id.retour).setOnClickListener(v -> finish());
        findViewById(R.id.programmerRappel).setOnClickListener(v -> {
            int choix = delai.getCheckedRadioButtonId();
            int minutes = 15;
            if (choix == R.id.rappelUneMinute) {
                minutes = 1;
            } else if (choix == R.id.rappelUneHeure) {
                minutes = 60;
            }
            demanderRappel(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(minutes));
        });
        findViewById(R.id.choisirDateHeure).setOnClickListener(v -> choisirDateHeure());
        annuler.setOnClickListener(v -> {
            RappelRevision.annuler(this);
            afficherEtat();
            Toast.makeText(this, R.string.rappel_annule, Toast.LENGTH_SHORT).show();
        });
        parametres.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
                intent.putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        RappelRevision.preferences(this).registerOnSharedPreferenceChangeListener(changementRappel);
    }

    @Override
    protected void onResume() {
        super.onResume();
        afficherEtat();
    }

    @Override
    protected void onStop() {
        RappelRevision.preferences(this).unregisterOnSharedPreferenceChangeListener(changementRappel);
        super.onStop();
    }

    private void choisirDateHeure() {
        Calendar maintenant = Calendar.getInstance();
        Calendar proposition = (Calendar) maintenant.clone();
        proposition.add(Calendar.MINUTE, 15);
        DatePickerDialog calendrier = new DatePickerDialog(this, (vue, annee, mois, jour) -> {
            new TimePickerDialog(this, (horloge, heure, minute) -> {
                Calendar date = Calendar.getInstance();
                date.set(annee, mois, jour, heure, minute, 0);
                date.set(Calendar.MILLISECOND, 0);
                demanderRappel(date.getTimeInMillis());
            }, proposition.get(Calendar.HOUR_OF_DAY), proposition.get(Calendar.MINUTE), true).show();
        }, proposition.get(Calendar.YEAR), proposition.get(Calendar.MONTH),
                proposition.get(Calendar.DAY_OF_MONTH));
        calendrier.getDatePicker().setMinDate(maintenant.getTimeInMillis());
        calendrier.show();
    }

    private void demanderRappel(long date) {
        if (date <= System.currentTimeMillis()) {
            Toast.makeText(this, R.string.rappel_date_passee, Toast.LENGTH_SHORT).show();
            return;
        }
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            dateEnAttente = date;
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, DEMANDE_NOTIFICATIONS);
            return;
        }
        programmer(date);
    }

    private void programmer(long date) {
        RappelRevision.creerCanal(this);
        if (!RappelRevision.notificationsActives(this)) {
            afficherEtat();
            Toast.makeText(this, R.string.rappel_notifications_desactivees, Toast.LENGTH_LONG).show();
            return;
        }
        RappelRevision.programmer(this, date);
        afficherEtat();
    }

    private void afficherEtat() {
        long date = RappelRevision.prochainRappel(this);
        if (date != 0) {
            DateFormat format = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, Locale.FRANCE);
            etatRappel.setText(getString(R.string.rappel_programme, format.format(new Date(date))));
        } else {
            etatRappel.setText(R.string.rappel_inactif);
        }
        annuler.setVisibility(date == 0 ? View.GONE : View.VISIBLE);
        boolean bloquees = !RappelRevision.notificationsActives(this);
        avisNotifications.setVisibility(bloquees ? View.VISIBLE : View.GONE);
        parametres.setVisibility(bloquees && Build.VERSION.SDK_INT >= 26 ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onRequestPermissionsResult(int demande, String[] permissions, int[] resultats) {
        super.onRequestPermissionsResult(demande, permissions, resultats);
        if (demande == DEMANDE_NOTIFICATIONS) {
            long date = dateEnAttente;
            dateEnAttente = 0;
            if (date != 0 && resultats.length > 0 && resultats[0] == PackageManager.PERMISSION_GRANTED) {
                demanderRappel(date);
            } else {
                afficherEtat();
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle etat) {
        etat.putLong("dateEnAttente", dateEnAttente);
        super.onSaveInstanceState(etat);
    }
}
