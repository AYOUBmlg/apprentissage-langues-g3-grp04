# Application mobile d’apprentissage des langues

Projet de développement mobile de la classe **G3**, groupe de projet **4**.

## Équipe

- Taha Ajaroud
- Ayoub Maalagh
- Hamza Ablaoui

## État du dépôt

Lingua 1.1 propose deux parcours de niveau débutant, en anglais et en espagnol. Chaque parcours contient trois leçons sur les salutations, les nombres et la vie quotidienne, avec cinq cartes et cinq questions par leçon. La progression réunit les six leçons et distingue les scores par langue. Le carnet de vocabulaire et les tentatives sont enregistrés dans SQLite.

## Ouvrir dans Android Studio

1. Ouvrir le dossier racine du dépôt avec **File → Open** et laisser Gradle se synchroniser. Le projet utilise le SDK Android 36 et un JDK compatible avec Gradle, par exemple le JDK fourni avec Android Studio.
2. Choisir la configuration `app` et sélectionner un émulateur ou un téléphone Android (Android 7.0 ou ultérieur).
3. Cliquer sur **Run**, choisir **Anglais** ou **Espagnol** dans la liste déroulante, puis ouvrir une leçon et terminer son quiz. Ouvrir **Progression** pour retrouver le score. Dans **Carnet**, ajouter un mot, puis faire un appui long sur sa ligne pour afficher **Modifier le mot** et **Supprimer**.
4. Ouvrir **Dictionnaire** et chercher « hello ». Essayer un mot inventé, puis couper temporairement Internet dans l’émulateur et relancer une recherche pour vérifier les messages d’erreur.
5. Dans le menu **⋮** de l’accueil, ouvrir **Rappel de révision**. Sélectionner un délai rapide ou appuyer sur **Choisir une date et une heure**, puis autoriser les notifications. Android peut livrer le rappel après l’heure choisie. Pour tester le partage, terminer un quiz puis toucher **Partager le score**.
6. Sur un émulateur API 26 ou ultérieure, ouvrir **View → Tool Windows → App Inspection**. Dans **Database Inspector**, sélectionner le processus de Lingua, puis ouvrir `lingua.db` et examiner la table `mots` avant et après une modification du carnet.

## Lire le code pour la soutenance

| Fichier Java | Ce qu’il faut expliquer |
|---|---|
| `MainActivity.java` | Le `Spinner` sélectionne une langue. Un `ArrayAdapter` transforme les titres filtrés en lignes du `ListView`. Un clic transmet l’identifiant de la leçon à l’écran suivant avec `Intent` et `putExtra`. |
| `LeconActivity.java` | `findViewById` récupère les composants du XML. Les boutons changent la carte ou la visibilité de la traduction. |
| `QuizActivity.java` | Un `RadioGroup` limite le choix à une seule réponse. Le tableau `reponses` retient les choix validés. `onSaveInstanceState` permet de retrouver la question et les choix après rotation. |
| `ResultatActivity.java` | Une boucle compare chaque choix à la bonne réponse, calcule le score et affiche la correction. |
| `Catalogue.java`, `Lecon.java`, `Question.java` | Le catalogue associe chaque leçon à une langue et à un identifiant. Les cartes et les questions de traduction utilisent les textes de `res/values/strings.xml` et `res/values/vocabulaire.xml`. |
| `BaseLingua.java` | `SQLiteOpenHelper` crée les tables `mots` et `tentatives`. `rawQuery` renvoie les mots dans un `Cursor` avec l’alias `id AS _id`, attendu par `SimpleCursorAdapter`. |
| `CarnetActivity.java` | `SimpleCursorAdapter` associe les colonnes `mot` et `traduction` aux deux `TextView` d’une ligne. `changeCursor` actualise la liste et ferme l’ancien curseur. Un `PopupMenu` s’ouvre par appui long et un `AlertDialog` confirme la suppression. |
| `ProgressionActivity.java` | Une boucle récupère le meilleur score de chaque leçon. Chaque leçon validée compte une fois, même après plusieurs tentatives. |
| `DictionnaireActivity.java` | Un `ExecutorService` lance la recherche sur un thread secondaire. La `ProgressBar` indique l’attente et `runOnUiThread` actualise la liste ou le message d’erreur. |
| `DictionnaireApi.java` | Une requête HTTPS GET interroge [Free Dictionary API](https://dictionaryapi.dev/). Les boucles parcourent le JSON pour trouver les définitions du Wiktionnaire anglais et leur catégorie grammaticale. |
| `MainActivity.java` et `menu_accueil.xml` | `setActionBar` active la `Toolbar` du layout. `onCreateOptionsMenu` charge le menu XML et `onOptionsItemSelected` ouvre l’écran sélectionné. |
| `RappelActivity.java`, `RappelRevision.java` et `RappelReceiver.java` | `DatePickerDialog` choisit le jour, puis `TimePickerDialog` choisit l’heure. `AlarmManager` programme le rappel et le `BroadcastReceiver` affiche la notification. |
| Partage dans `ResultatActivity.java` | L’`Intent` implicite `ACTION_SEND` contient le titre de la leçon et le score. Android propose une application de destination. |

Pour la soutenance, ajoute un mot, ferme et relance l’application, puis montre qu’il est toujours dans le carnet. Refais ensuite le quiz avec un score plus faible pour montrer que l’historique grandit et que le meilleur score est conservé. Une tentative garde le même identifiant si Android recrée l’écran du résultat lors d’une rotation.

## Objectif du projet

Créer une application Android permettant aux débutants francophones d’apprendre des langues à travers des leçons interactives, des quiz et un suivi de progression.

## Fonctionnalités

- Choisir une langue : anglais ou espagnol.
- Consulter trois leçons par langue : salutations, nombres et vie quotidienne.
- Apprendre du vocabulaire et révéler les traductions.
- Répondre à un quiz de cinq questions par leçon.
- Consulter la correction et le score obtenu.
- Retrouver les leçons validées, les meilleurs scores et l’historique des tentatives.
- Créer et réviser son carnet de vocabulaire.
- Chercher une définition dans le dictionnaire anglais en ligne.
- Programmer un rappel de révision et partager un résultat.

## Technologies

- Android Studio
- Java et interfaces XML
- Activity et Intent pour la navigation
- ListView avec ArrayAdapter pour les leçons et SimpleCursorAdapter pour le carnet
- SQLite pour conserver les résultats et la progression
- HTTPS, JSON et Java pour la recherche dans le dictionnaire

## Organisation du dépôt

- `README.md` : présentation et état du projet.
- `.gitignore` : exclusion des fichiers locaux et des fichiers générés.
- `.gitattributes` : gestion des fins de ligne des fichiers texte.
- `apk/` : version installable de l’application.
- `app/src/main/` : code Java, écrans XML et ressources.

## Fichier APK

L’[APK Lingua 1.1](apk/Lingua-G3-04-v1.1.apk) s’installe sur Android 7.0 ou ultérieur. Pour le régénérer dans Android Studio, utiliser **Build → Generate Bundle(s) / APK(s) → Generate APK(s)**. La variante debug signée pour les tests se trouve dans `app/build/outputs/apk/debug/`.
