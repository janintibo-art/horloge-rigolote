#!/data/data/com.termux/files/usr/bin/bash
#
# Aide à envoyer le projet Horloge Rigolote sur GitHub depuis Termux.
# Usage :  bash push-to-github.sh
#
set -e

echo "== Envoi vers GitHub =="

# 1) Vérifie que git est installé
if ! command -v git >/dev/null 2>&1; then
    echo "git n'est pas installé. Lancez : pkg install git"
    exit 1
fi

# 2) Identité git (demandée si absente)
if [ -z "$(git config --global user.name 2>/dev/null)" ]; then
    read -r -p "Votre nom (pour les commits) : " GIT_NAME
    git config --global user.name "$GIT_NAME"
fi
if [ -z "$(git config --global user.email 2>/dev/null)" ]; then
    read -r -p "Votre e-mail (pour les commits) : " GIT_EMAIL
    git config --global user.email "$GIT_EMAIL"
fi

# 3) Dépôt local
if [ ! -d .git ]; then
    git init -b main
fi
git add .
git commit -m "Horloge Rigolote" || echo "(rien de nouveau à committer)"
git branch -M main

# 4) Dépôt distant
read -r -p "URL du dépôt GitHub (https://github.com/USER/REPO.git) : " REPO_URL
if [ -z "$REPO_URL" ]; then
    echo "Aucune URL fournie. Abandon."
    exit 1
fi
if git remote get-url origin >/dev/null 2>&1; then
    git remote set-url origin "$REPO_URL"
else
    git remote add origin "$REPO_URL"
fi

# 5) Envoi (Git demandera l'identifiant + le jeton d'accès personnel)
echo
echo "Git va demander votre identifiant GitHub puis un mot de passe :"
echo "  -> collez votre JETON d'accès personnel (PAT), pas votre mot de passe."
echo
git push -u origin main

echo
echo "Terminé ! Ouvrez l'onglet 'Actions' de votre dépôt :"
echo "la compilation de l'APK démarre automatiquement."
