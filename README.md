# Horloge Rigolote 🕐

Projet Android (Kotlin) d'une **horloge rigolote** avec :

- **7 styles de cadran** (Classique, Néon, Cartoon, Minimal, Or, Pastel, Réglisse)
- Une **galerie d'images** : enregistrez plusieurs images (un proche, un animal,
  un logo, un paysage…), choisissez celle affichée au centre, supprimez-les,
  avec **aperçu en direct** et une option pour ne pas les assombrir
- Un **widget** par écran d'accueil, chacun pouvant afficher un **style et une
  image différents**
- Des **alarmes multiples** avec **répétition par jour de semaine**, nom
  personnalisé, report et sonnerie plein écran

> ⚠️ Ce dossier contient le **code source** du projet, pas l'APK compilé.
> Vous devez l'ouvrir dans Android Studio pour générer l'APK (voir ci-dessous).

---

## 📁 Structure du projet

```
FunnyClock/
├── settings.gradle.kts
├── build.gradle.kts            (config Gradle racine)
├── gradle.properties
├── gradle/wrapper/             (gradle-wrapper.properties)
├── gradlew / gradlew.bat
└── app/
    ├── build.gradle.kts        (config du module app)
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/example/funnyclock/
        │   ├── clock/          (rendu de l'horloge + styles)
        │   ├── data/           (préférences + stockage des photos)
        │   ├── alarm/          (alarmes, sonnerie, redémarrage)
        │   ├── ui/             (écrans : accueil, photo, alarmes)
        │   └── widget/         (widget écran d'accueil)
        └── res/                (layouts, couleurs, icônes, etc.)
```

---

## 🛠️ Comment compiler l'APK

1. Installez **Android Studio** (version récente, Hedgehog/Koala ou plus).
2. Assurez-vous d'avoir un **JDK 17** (Android Studio en embarque un).
3. `Fichier > Ouvrir…` et sélectionnez le dossier **FunnyClock**.
4. À la première ouverture, Android Studio télécharge automatiquement Gradle
   et les dépendances (connexion Internet requise).
5. Laissez la synchronisation Gradle se terminer.
6. Branchez un téléphone (mode développeur + débogage USB) **ou** lancez un
   émulateur, puis cliquez sur **Run ▶**.
   - Pour générer un fichier `.apk` : `Build > Build Bundle(s) / APK(s) > Build APK(s)`.
   - L'APK se trouve ensuite dans `app/build/outputs/apk/debug/`.

### ⚙️ À propos du Gradle Wrapper

Pour garder l'archive légère, le binaire `gradle/wrapper/gradle-wrapper.jar`
**n'est pas inclus**. Ce n'est pas un problème :

- **Android Studio** régénère ce fichier automatiquement à l'ouverture, **ou**
- en ligne de commande, lancez une fois :
  ```
  gradle wrapper --gradle-version 8.7
  ```
  (nécessite Gradle installé sur votre machine).

Aucun fichier `local.properties` n'est inclus non plus : Android Studio le crée
tout seul avec le chemin de votre SDK.

---

## 🖼️ Ajouter VOS propres images (aiguilles et cadres)

Vous pouvez remplacer le dessin automatique par vos propres images.

1. Déposez vos fichiers **PNG** dans :
   ```
   app/src/main/res/drawable/
   ```
   (par ex. `mon_cadre.png`, `mon_aiguille_heure.png`, etc.)

2. Ouvrez `clock/ClockStyles.kt` et décommentez/adaptez le style d'exemple
   « perso » en bas du fichier, en référençant vos images avec `R.drawable.*` :
   ```kotlin
   frameRes = R.drawable.mon_cadre,
   hourHandRes = R.drawable.mon_aiguille_heure,
   minuteHandRes = R.drawable.mon_aiguille_minute,
   secondHandRes = R.drawable.mon_aiguille_seconde
   ```

### 📐 Convention pour les images d'aiguilles

Pour que la rotation soit correcte, chaque PNG d'aiguille doit :

- **pointer vers le haut** (midi / 12 h) ;
- avoir son **point de pivot au centre** de l'image (l'aiguille est centrée
  verticalement sur le milieu de l'image) ;
- avoir un **fond transparent** ;
- l'image est mise à l'échelle pour que sa hauteur = le diamètre de l'horloge.

Si vous fournissez une image de **cadre**, le rendu automatique (contour, traits
des minutes, chiffres) est ignoré pour ce style : votre cadre les remplace.

> 💡 Astuce : `decodeResource` ne fonctionne **qu'avec des images bitmap (PNG/WebP)**,
> pas avec des images vectorielles (`.xml`). Utilisez donc des **PNG** pour vos
> aiguilles et cadres.

---

## ⏰ Notes sur les alarmes et le widget

- **Alarmes exactes** : sur Android 12+ (API 31+), l'application demande
  l'autorisation « Alarmes et rappels ». Sans elle, les alarmes restent
  approximatives. Un raccourci vers les réglages est proposé automatiquement.
- **Notifications** : sur Android 13+ (API 33+), l'autorisation de notification
  est demandée au premier lancement de l'écran des alarmes.
- **Widget** : il se met à jour chaque minute (l'aiguille des secondes n'est pas
  affichée pour préserver la batterie). Un appui sur le widget ouvre l'appli.
- **Redémarrage** : les alarmes sont reprogrammées automatiquement après un
  redémarrage du téléphone.

---

## 🚀 Déposer sur GitHub et compiler l'APK automatiquement

Ce projet contient un workflow GitHub Actions
(`.github/workflows/build-apk.yml`) qui **compile l'APK dans le cloud**, sans
rien installer sur votre ordinateur. À la fin, l'APK est téléchargeable.

### Méthode simple (1 fichier à envoyer)

1. Créez un compte sur [github.com](https://github.com) puis un **nouveau dépôt**
   (bouton « New », donnez-lui un nom, laissez-le public ou privé).
2. Sur la page du dépôt : **Add file → Upload files**, et déposez l'archive
   **`FunnyClock.zip`** telle quelle. Validez (« Commit changes »).
3. Toujours sur le dépôt : **Add file → Create new file**. Dans le nom du
   fichier, tapez exactement :
   ```
   .github/workflows/build-apk.yml
   ```
   (GitHub crée les dossiers automatiquement.) Collez-y le contenu du fichier
   `build-apk.yml` fourni, puis validez.
4. Allez dans l'onglet **Actions** : le build démarre tout seul. Attendez le ✅
   vert (quelques minutes).
5. Cliquez sur le build terminé puis, en bas, téléchargez l'artefact
   **`horloge-rigolote-debug-apk`** : il contient votre `.apk`.

> Le workflow **décompresse l'archive**, régénère le `gradle-wrapper.jar`
> manquant, installe le SDK Android + JDK 17, puis lance `assembleDebug`.

### Méthode avancée (pousser les sources directement)

Si vous savez utiliser `git`, extrayez l'archive et poussez **le contenu** du
dossier `FunnyClock/` à la racine du dépôt (le dossier `.github/` doit se
retrouver à la racine). Le workflow est déjà inclus : il se lancera au premier
push, détectera qu'aucune archive n'est présente, et compilera directement les
sources.

### Depuis un téléphone avec Termux

Vous pouvez tout faire depuis le téléphone (sans ordinateur) en poussant le
projet avec **Termux**. Le pas-à-pas complet est dans **`TERMUX.md`**, et un
script d'aide est fourni (`push-to-github.sh`).

### Installer l'APK sur le téléphone

L'APK produit est un build **debug** non signé pour le Play Store, mais
installable directement : copiez le `.apk` sur le téléphone et ouvrez-le
(autorisez « installer des applications inconnues » si demandé).

---

## 📦 Détails techniques

| Élément              | Valeur                         |
|----------------------|--------------------------------|
| Langage              | Kotlin                         |
| UI                   | Vues classiques + ViewBinding  |
| minSdk               | 24 (Android 7.0)               |
| target / compileSdk  | 34 (Android 14)                |
| Gradle               | 8.7                            |
| Android Gradle Plugin| 8.5.2                          |
| Kotlin               | 1.9.24                         |
| JDK                  | 17                             |

Bon bricolage ! 🎉
