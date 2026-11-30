# M00 — Préparer l'environnement

**Durée :** 1 h 30 — **Mission :** disposer d'un atelier Kafka reproductible.

## Objectifs
- Installer et vérifier Docker Engine et Compose.
- Démarrer Kafka 4.0 en KRaft et JupyterLab.
- Expliquer la différence entre réseau hôte et réseau de conteneurs.

## Pré-vol
Ubuntu à jour, Docker opérationnel, 8 Go RAM recommandés, ports 8080/8888/9092 libres.

## TP guidé
1. Copier `.env.example` vers `.env` et changer le jeton.
2. Lancer `docker compose up -d --build`.
3. Observer `docker compose ps` et `docker compose logs kafka`.
4. Ouvrir JupyterLab et Kafka UI.
5. Lancer `bash scripts/validate_environment.sh`.
6. Tester `localhost:9092` depuis l'hôte et `kafka:29092` depuis Jupyter.

## Défi autonome
Expliquer et démontrer pourquoi `localhost:9092` ne désigne pas le broker depuis le conteneur Jupyter.

## Validation
Services actifs, endpoint Kafka joignable, ports expliqués, preuve de connexion sauvegardée.

## Dépannage
- Port occupé : identifier le processus et modifier le mapping si nécessaire.
- Broker non sain : examiner les logs avant de redémarrer.
- Mauvaise adresse annoncée : distinguer listener hôte et listener inter-conteneurs.
