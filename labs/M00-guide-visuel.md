# M00 — Préparer l'environnement de laboratoire

> **Mission :** obtenir un environnement reproductible avant de commencer Kafka. Ne commencez pas les modules techniques tant que les contrôles bloquants ne sont pas verts.

## Prérequis de la VM formateur
- Ubuntu 22.04/24.04 ou distribution Linux prise en charge.
- 4 vCPU et 8 Go RAM minimum pour le parcours de base ; 12 Go recommandés pour les profils intégration et le cluster M02.
- 20 Go libres au minimum ; davantage si les images Docker et volumes persistent.
- Ports hôte disponibles : 8080 (Kafka UI), 8888 (Jupyter), 9092 (Kafka), 8081 (Registry), 8083 (Connect), 19092/29092/39092 (M02).
- Accès réseau aux registres d'images et dépôts Maven/Python au moment du premier téléchargement.
- Compte utilisateur autorisé à utiliser Docker.

## 1. Vérifier l'hôte
```bash
uname -a
lsb_release -a || cat /etc/os-release
nproc
free -h
df -h .
docker --version
docker compose version
```
Si `docker` n'est pas accessible sans sudo, corrigez les droits Docker selon la politique de la VM ; ne poursuivez pas avec des commandes aléatoirement exécutées sous des utilisateurs différents.

## 2. Récupérer le dépôt
```bash
git clone https://github.com/msellamiTN/Kafka-4.0-M2I.git
cd Kafka-4.0-M2I
git status --short
git log -1 --oneline
```
Conservez le SHA du commit testé dans le rapport de validation.

## 3. Configurer le jeton Jupyter
```bash
cp .env.example .env
```
Éditez `.env` et remplacez le jeton par une valeur aléatoire propre à la session. Ne publiez pas `.env`, ne copiez pas le jeton dans un ticket ou une capture.

## 4. Démarrer l'environnement de base
```bash
docker compose up -d --build
docker compose ps
docker compose logs --tail=100 kafka
```
Attendez le healthcheck Kafka. Accès : Kafka UI `http://localhost:8080`, JupyterLab `http://localhost:8888`.

## 5. Valider
```bash
bash scripts/validate_environment.sh
bash scripts/validate-course.sh
```
La validation de cours vérifie configuration Compose, syntaxe Python, structure JSON des notebooks et build Maven si disponible. Elle ne valide pas à elle seule les parcours Registry, Connect ou les pannes multi-brokers.

## 6. Comprendre les adresses
- Depuis Ubuntu : `localhost:9092`.
- Depuis les conteneurs du même réseau Compose : `kafka:29092`.
- `localhost` dans un conteneur désigne ce conteneur lui-même, pas la VM.

## 7. Profils optionnels
- Registry et Connect : `docker compose --profile integration up -d`.
- Cluster trois nœuds M02 : `docker compose -f labs/m02/docker-compose.yml up -d`.
Ne lancez pas inutilement les deux environnements si les ressources VM sont limitées. Ils sont indépendants du Compose principal.

## 8. Nettoyage
`docker compose down` conserve les volumes. `docker compose down -v` supprime les données Kafka/Jupyter persistées par les volumes concernés : à utiliser uniquement après sauvegarde ou en réinitialisation volontaire. Pour M02 : `docker compose -f labs/m02/docker-compose.yml down -v`.

## Checklist avant formation
- [ ] SHA Git consigné.
- [ ] Ports libres.
- [ ] Jeton Jupyter personnalisé et non partagé.
- [ ] Images téléchargées.
- [ ] Broker healthy.
- [ ] Kafka UI et Jupyter accessibles.
- [ ] Scripts de validation exécutés.
- [ ] Python dependencies disponibles.
- [ ] Java 21/Maven validés pour M06.
- [ ] Profils integration et M02 testés séparément si requis.

## Limites connues
Compose de base = broker unique, sans sécurité TLS/SASL, sans haute disponibilité. Profil intégration = configuration pédagogique à valider avec versions/plugins exacts. Cette VM n'est pas un environnement de production.
