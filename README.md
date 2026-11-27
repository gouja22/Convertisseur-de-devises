# CurrencyConverter

Application Android (Kotlin) réalisée dans le cadre du TP « Convertisseur de devises ».
Elle convertit un montant d'une devise vers une autre à partir de taux de change, en utilisant
**l'euro comme devise pivot**.

## Fonctionnalités

- Interface en `ConstraintLayout` : zone turquoise (#2BB8E8) en haut, clavier numérique en bas.
- Deux `Spinner` (`USD, EUR, TND, GBP, JPY, CAD`) alimentés depuis `res/values/strings.xml`.
- Clavier numérique personnalisé en `TableLayout` (4 lignes × 3 colonnes) : touches 0-9, `.` et `C`.
- Saisie limitée à 10 caractères, un seul point décimal, premier chiffre qui remplace le `0` initial.
- Bouton **Convertir** avec `Toast` « Veuillez saisir un montant » si le montant vaut 0.
- Bouton d'inversion des devises (avec reconversion si un résultat est déjà affiché).
- Résultat arrondi à 2 décimales, formaté avec un point décimal (`Locale.US`).
- Vue liée par **View Binding** ; état conservé dans un **ViewModel**.

## Bonus implémentés

| Bonus | Où le trouver |
| --- | --- |
| Conversion automatique dès qu'un chiffre ou une devise change | `CONVERSION_AUTO = true` dans `MainActivity.kt` |
| Taux réels via API + repli sur les taux fixes | `TauxChange.kt` et `UTILISER_TAUX_REELS` dans `MainActivity.kt` |
| Conservation de l'état après rotation | `ConvertisseurViewModel.kt` |

> **Important :** `UTILISER_TAUX_REELS` vaut `false` par défaut pour que les 4 cas de test du TP
> donnent exactement les résultats attendus avec les taux fixes. Passer la constante à `true`
> active l'appel à `https://open.er-api.com/v6/latest/EUR` (coroutines + `HttpURLConnection`) ;
> en cas d'absence de réseau, les taux fixes sont utilisés automatiquement.

## Taux utilisés (pour 1 EUR)

| EUR | USD | TND | GBP | JPY | CAD |
| --- | --- | --- | --- | --- | --- |
| 1.00 | 1.17 | 3.40 | 0.87 | 172.50 | 1.62 |

`résultat = (montant / taux_source) × taux_cible`

## Construction et exécution

1. Ouvrir le dossier `CurrencyConverter` dans Android Studio (Java 17+, SDK Android 36).
2. Synchroniser Gradle puis lancer l'application sur un émulateur ou un appareil (API 24+).
3. En ligne de commande : `./gradlew assembleDebug` (Windows : `gradlew.bat assembleDebug`).

Le SDK peut être renseigné dans `local.properties` (fichier exclu du dépôt) :

```properties
sdk.dir=C\:\\Users\\<vous>\\AppData\\Local\\Android\\Sdk
```

## Cas de test du TP

| Montant | Source | Cible | Résultat attendu |
| --- | --- | --- | --- |
| 120 | USD | EUR | 102.56 |
| 100 | EUR | TND | 340.00 |
| 50 | GBP | USD | 67.24 |
| 10 | EUR | EUR | 10.00 |

Les captures correspondantes se trouvent dans `screenshots/` et sont commentées dans le compte
rendu `rapport_TP.pdf`.

## Structure

```
app/src/main/
├── AndroidManifest.xml            # portrait + permission INTERNET
├── java/com/example/currencyconverter/
│   ├── MainActivity.kt             # interface, clavier, conversion, inversion
│   ├── ConvertisseurViewModel.kt   # état conservé après rotation
│   └── TauxChange.kt               # récupération des taux réels avec repli
└── res/
    ├── layout/activity_main.xml    # interface complète
    ├── values/{strings,colors,styles}.xml
    └── drawable/                   # icônes et fonds
```
