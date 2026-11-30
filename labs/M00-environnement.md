# M00 — Préparer l'environnement

**Durée :** 1 h 30 — **Mission :** disposer d'un atelier Kafka reproductible.

## Objectifs
- Vérifier Docker Engine et Compose.
- Démarrer Kafka 4.0 en KRaft et JupyterLab.
- Expliquer réseau hôte et réseau de conteneurs.

## Pré-vol
Ubuntu, Docker opérationnel, 8 Go RAM recommandés, ports 8080/8888/9092 libres.

## TP guidé
1. Copier `.env.example` vers `.env` et changer le jeton.
2. Lancer `docker compose up -d --build`.
3. Observer `docker compose ps` et `docker compose logs kafka`.
4. Ouvrir JupyterLab et Kafka UI.
5. Lancer `bash scripts/validate_environment.sh`.
6. Tester `localhost:9092` depuis l'hôte et `kafka:29092` depuis Jupyter.

## Défi
Expliquer pourquoi localhost dans le conteneur Jupyter ne désigne pas le broker.

## Validation
Services actifs, endpoint Kafka joignable, explication des listeners et preuve sauvegardée.

## Dépannage
Port occupé : identifier le processus. Broker non sain : consulter les logs. Erreur d'adresse : distinguer listener hôte et listener inter-conteneurs.
