# Déposer le projet sur GitHub depuis Termux 📱

Ce guide explique comment envoyer **Horloge Rigolote** sur GitHub directement
depuis votre téléphone avec **Termux**, puis récupérer l'APK compilé par GitHub.

> Vous n'avez **pas** besoin de compiler dans Termux (c'est lourd et capricieux).
> Le projet contient déjà un workflow GitHub Actions
> (`.github/workflows/build-apk.yml`) : dès que le code est poussé, GitHub
> **compile l'APK pour vous** et le met en téléchargement.

---

## 0. Installer Termux

Installez Termux depuis **F-Droid** (la version du Play Store est obsolète) :
https://f-droid.org/packages/com.termux/

---

## 1. Préparer Termux

Dans Termux, lancez :

```bash
pkg update && pkg upgrade -y
pkg install -y git unzip gh
termux-setup-storage
```

La dernière commande demande l'autorisation d'accéder au stockage : **acceptez**.
Elle crée le dossier `~/storage` qui pointe vers la mémoire du téléphone.

---

## 2. Récupérer et décompresser l'archive

Vous avez téléchargé `FunnyClock.zip` (normalement dans **Download**). Copiez-le
dans Termux puis décompressez-le :

```bash
cd ~
cp ~/storage/downloads/FunnyClock.zip .
unzip FunnyClock.zip
cd FunnyClock
```

> Si le fichier n'est pas dans Download, cherchez-le :
> `find ~/storage -name 'FunnyClock.zip' 2>/dev/null`

---

## 3. Identité Git (une seule fois)

```bash
git config --global user.name "Votre Nom"
git config --global user.email "vous@exemple.com"
```

---

## 4. Envoyer sur GitHub

### Méthode A — avec `gh` (recommandée, la plus simple)

`gh` crée le dépôt **et** pousse le code en une commande.

```bash
gh auth login
# Choisissez : GitHub.com  →  HTTPS  →  "Login with a web browser"
# (ou collez un jeton). Suivez les instructions.

git init -b main
git add .
git commit -m "Horloge Rigolote"

gh repo create horloge-rigolote --public --source=. --remote=origin --push
```

C'est fait : le dépôt est créé et le code envoyé.

### Méthode B — Git « à la main » (avec un jeton)

1. Créez un dépôt **vide** sur github.com (bouton « New », **sans** README).
2. Créez un **jeton d'accès personnel** : GitHub → Settings → Developer settings
   → *Personal access tokens* → *Tokens (classic)* → cochez la portée **repo**.
   Copiez le jeton (il ne s'affiche qu'une fois).
3. Dans Termux :

```bash
git init -b main
git add .
git commit -m "Horloge Rigolote"
git remote add origin https://github.com/VOTRE_USER/VOTRE_REPO.git
git push -u origin main
```

Quand Git demande :
- **Username** → votre identifiant GitHub
- **Password** → **collez le jeton** (et non votre mot de passe)

> Astuce : un petit script est fourni pour automatiser l'étape 4 :
> `bash push-to-github.sh`

---

## 5. Récupérer l'APK compilé

1. Sur le téléphone, ouvrez votre dépôt sur **github.com** → onglet **Actions**.
2. Attendez la fin du build (coche verte ✅, quelques minutes).
3. Ouvrez le build, puis en bas téléchargez l'artefact
   **`horloge-rigolote-debug-apk`** (un `.zip` contenant le `.apk`).
4. Décompressez-le et ouvrez le `.apk` pour l'installer (autorisez
   « installer des applications inconnues » si demandé).

> L'APK est un build **debug** : parfait pour un usage perso, mais non destiné
> au Play Store.

---

## Mettre à jour le projet plus tard

Après avoir modifié des fichiers :

```bash
cd ~/FunnyClock
git add .
git commit -m "Mes modifications"
git push
```

Chaque push relance automatiquement la compilation de l'APK.
