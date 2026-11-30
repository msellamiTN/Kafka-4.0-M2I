# Installation de l'environnement de formation

## Prérequis
- Ubuntu 22.04/24.04 ou système Linux pris en charge.
- Docker Engine et plugin Docker Compose.
- 4 vCPU, 8 Go RAM et 20 Go libres minimum pour le parcours de base.
- 12 Go RAM recommandés pour le cluster M02 et le profil integration.
- Ports hôte disponibles : 8080, 8888, 9092, 9443 ; 8081/8083 pour integration ; 19092/29092/39092 pour M02.
- Java 21+ et Maven pour M06.
- Accès aux registres Docker et dépôts Maven/Python pour les téléchargements initiaux.

## Démarrage
1. Copier `.env.example` en `.env` et remplacer le jeton Jupyter.
2. Exécuter `docker compose up -d --build`.
3. Vérifier `docker compose ps` et `docker compose logs kafka`.
4. Ouvrir Portainer `https://localhost:9443`, Kafka UI `http://localhost:8080` et JupyterLab `http://localhost:8888`.
5. Exécuter `bash scripts/validate_environment.sh` puis `bash scripts/validate-course.sh`.

## Portainer — administration Docker
Portainer CE est ajouté au Compose principal :
- URL : `https://localhost:9443` (certificat TLS auto-signé en environnement local).
- Stockage persistant : volume Docker `portainer-data`.
- Endpoint local : socket Docker `/var/run/docker.sock`.
- Image : `portainer/portainer-ce:lts`.

Lors de la première connexion, créez le compte administrateur Portainer. Définissez un mot de passe robuste et ne publiez jamais les identifiants dans le dépôt.

**Avertissement de sécurité :** le montage du socket Docker donne à Portainer un contrôle très étendu sur le moteur Docker hôte. Toute personne disposant de privilèges administrateur Portainer peut potentiellement lancer des conteneurs privilégiés et accéder aux ressources de l'hôte. Réservez cette interface à la VM de formation, ne l'exposez pas directement sur Internet et limitez l'accès réseau (pare-feu, VPN ou tunnel SSH). Le port 8000 d'Edge Agent n'est pas exposé car ce laboratoire n'utilise pas Edge Agents.

## Réseau Docker
Depuis Ubuntu, le broker est annoncé sur `localhost:9092`. Depuis un conteneur du réseau Compose, utiliser `kafka:29092`. `localhost` dans un conteneur désigne ce conteneur lui-même.

## Profils optionnels
- Registry/Connect : `docker compose --profile integration up -d`.
- Cluster pédagogique 3 nœuds : `docker compose -f labs/m02/docker-compose.yml up -d`.
Les profils sont indépendants. Le cluster M02 combine rôles broker/controller pour l'apprentissage ; ce n'est pas une recommandation de production. Ne pas démarrer tous les profils simultanément sur une VM sous-dimensionnée.

## Validation
`scripts/validate-course.sh` contrôle configuration Compose, compilation syntaxique Python, structure JSON des notebooks et build Maven si Maven est présent. Ce contrôle statique ne remplace pas les tests d'intégration Kafka, Registry, Connect et failover.

## Nettoyage
`docker compose down` conserve les volumes. Pour réinitialiser Kafka et Portainer : `docker compose down -v` (les données Kafka et la configuration Portainer seront supprimées). Pour M02, utiliser le même fichier Compose avec `down -v`.

## Limites
Configuration pédagogique mono-broker, sans TLS/SASL, sans haute disponibilité. Portainer utilise HTTPS local avec certificat auto-signé et accès direct au socket Docker ; les services optionnels et plugins doivent être vérifiés dans les versions réellement démarrées.
