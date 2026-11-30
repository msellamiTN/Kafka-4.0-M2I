# Installation de l'environnement de formation

## Prérequis
- Ubuntu 24.04 ou version prise en charge.
- Docker Engine et plugin Docker Compose.
- 4 cœurs CPU et 8 Go de RAM recommandés.
- Ports 8080, 8888 et 9092 disponibles.

## Démarrage
1. Copier `.env.example` en `.env` et remplacer le jeton Jupyter.
2. Exécuter `docker compose up -d --build`.
3. Vérifier `docker compose ps` et `docker compose logs kafka`.
4. Ouvrir JupyterLab sur `http://localhost:8888` et Kafka UI sur `http://localhost:8080`.
5. Exécuter `bash scripts/validate_environment.sh`.

## Réseau Docker
Depuis Ubuntu, le broker est annoncé sur `localhost:9092`. Depuis un autre conteneur du réseau Compose, utiliser `kafka:29092`. `localhost` dans un conteneur désigne ce conteneur lui-même, et non l'hôte ou le conteneur Kafka.

## Profils d'intégration
Le profil `integration` ajoute Schema Registry et Kafka Connect : `docker compose --profile integration up -d --build`. Il faut vérifier l'API du registre, les sérialiseurs et les plugins réellement présents dans le worker Connect avant le TP. La configuration de démonstration n'est pas une matrice de compatibilité certifiée.

## Nettoyage
`docker compose down` conserve les données du volume. Pour réinitialiser le laboratoire et perdre les données : `docker compose down -v`.

## Limites
La configuration de base est mono-broker et non sécurisée pour un usage de production. Elle ne prouve ni réplication, ni disponibilité élevée, ni résistance à la perte du broker.
