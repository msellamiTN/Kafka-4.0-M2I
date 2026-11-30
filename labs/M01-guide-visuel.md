# M01 — Laboratoire pas à pas : comprendre Kafka 4.0 et KRaft

> **Mission Retail :** suivre un événement de commande depuis le producteur jusqu'au journal Kafka, identifier sa partition et son offset, puis expliquer le rôle de KRaft.  
> **Durée indicative :** 3 h · **Niveau :** intermédiaire · **Mode :** autonome et guidé.

## Comment utiliser ce laboratoire

Pour chaque expérience : **lire → prédire → exécuter → observer → expliquer → valider**. Ne passez pas à l'étape suivante tant que vous ne savez pas expliquer votre résultat. Les sorties affichées sont des exemples de forme : partitions, offsets et identifiants réels peuvent différer.

## 0. Objectifs et architecture

À la fin, vous saurez créer un topic, produire des événements avec une clé, les lire, interpréter partitions et offsets, inspecter le quorum KRaft et distinguer rétention et compaction.

![Routage d'un record vers le journal Kafka](../assets/diagrams/m01-record-routing.svg)

![Rôles broker et contrôleur KRaft](../assets/diagrams/m01-kraft-roles.svg)

```mermaid
flowchart LR
 A["Commande métier<br/>order-42"] --> B["Producteur"]
 B -->|"clé = order-42"| C["Partition choisie"]
 C --> D["Journal append-only"]
 D --> E["Offset local à la partition"]
 E --> F["Consommateur"]
```

Un topic est composé de partitions. Chaque partition est un journal ordonné. Un offset identifie la position d'un record dans une partition, pas dans le topic entier.

## 1. Préparer l'environnement

### 1.1 Ouvrir le dépôt

Ouvrez un terminal dans le dossier qui contient `docker-compose.yml` :

```bash
pwd
ls
```

Vous devez voir notamment `docker-compose.yml`, `Dockerfile.jupyter`, `src/`, `notebooks/` et `scripts/`. Si ce n'est pas le cas, utilisez `cd` pour rejoindre le dossier cloné.

### 1.2 Vérifier les prérequis

```bash
docker --version
docker compose version
docker compose config --quiet
```

Les deux premières commandes doivent afficher une version. La troisième doit terminer sans erreur. Si la configuration échoue, corrigez-la avant de démarrer les conteneurs.

### 1.3 Configurer et démarrer

Si `.env.example` est présent :

```bash
cp .env.example .env
```

Ouvrez `.env` dans votre éditeur et remplacez le jeton Jupyter de démonstration par une valeur personnelle. Ne publiez jamais ce fichier ni un secret dans Git.

Démarrez la plateforme :

```bash
docker compose up -d --build
docker compose ps
```

Kafka doit devenir `healthy` ou `running`. Jupyter, Kafka UI et Portainer doivent démarrer. Les statuts peuvent prendre quelques secondes.

- Kafka UI : http://localhost:8080
- JupyterLab : http://localhost:8888
- Portainer : https://localhost:9443

**Sécurité :** Portainer contrôle Docker par le socket local. Réservez son accès à l'administrateur de la VM ; ne publiez pas cette interface sur Internet.

### 1.4 Vérifier le broker

```bash
docker compose exec -T kafka /opt/kafka/bin/kafka-broker-api-versions.sh --bootstrap-server kafka:29092
```

Résultat attendu : une liste de versions d'API Kafka. En cas d'échec :

```bash
docker compose ps
docker compose logs --tail=100 kafka
```

Attendez que Kafka soit sain avant de poursuivre.

> **Deux adresses réseau à ne pas confondre :** depuis le terminal de la VM, utilisez `localhost:9092`. Depuis un conteneur Compose (Jupyter, Kafka UI), utilisez `kafka:29092`.

## 2. Comprendre le vocabulaire

| Terme | Signification | Exemple |
|---|---|---|
| Broker | Serveur Kafka qui stocke et sert les données | Service `kafka` |
| Topic | Flux logique d'événements | `retail.orders` |
| Partition | Journal ordonné d'un topic | Partition 0, 1 ou 2 |
| Record | Clé, valeur et métadonnées | `order-42:created` |
| Clé | Valeur utilisée par le partitionneur | `order-42` |
| Offset | Position dans une partition | 0, 1, 2… |
| Controller KRaft | Gère métadonnées et quorum | Rôle du processus Kafka |

**Prédisez avant d'exécuter :** si trois événements d'une même commande portent la même clé, quelle propriété de routage attendez-vous ?

## 3. Créer le topic

### 3.1 Créer `retail.orders`

```bash
docker compose exec -T kafka /opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server kafka:29092 \
  --create --if-not-exists \
  --topic retail.orders \
  --partitions 3 \
  --replication-factor 1
```

Explication :
- `--topic` : nom du flux.
- `--partitions 3` : trois journaux indépendants.
- `--replication-factor 1` : une copie, car le cluster de base n'a qu'un broker.
- `--if-not-exists` : permet de relancer la commande si le topic existe déjà.

### 3.2 Inspecter les métadonnées

```bash
docker compose exec -T kafka /opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server kafka:29092 \
  --describe --topic retail.orders
```

Exemple de forme de sortie (valeurs illustratives) :

```text
Topic: retail.orders  PartitionCount: 3  ReplicationFactor: 1
Topic: retail.orders  Partition: 0  Leader: 1  Replicas: 1  Isr: 1
Topic: retail.orders  Partition: 1  Leader: 1  Replicas: 1  Isr: 1
Topic: retail.orders  Partition: 2  Leader: 1  Replicas: 1  Isr: 1
```

Vérifiez trois lignes de partition et RF=1. Notez les leaders et ISR réellement affichés.

> **Limite importante :** trois partitions ne signifient pas trois copies. Avec un seul broker et RF=1, aucune tolérance à la panne du broker n'est démontrée. La réplication est étudiée en M02.

## 4. Produire des événements avec une clé

### 4.1 Exécuter le producteur console

Les trois premiers événements concernent `order-42`, le quatrième `order-77`.

```bash
docker compose exec -T kafka /opt/kafka/bin/kafka-console-producer.sh \
  --bootstrap-server kafka:29092 \
  --topic retail.orders \
  --property parse.key=true \
  --property key.separator=: <<'EOF'
order-42:created
order-42:paid
order-42:shipped
order-77:created
EOF
```

- `parse.key=true` sépare la clé de la valeur.
- `key.separator=:` utilise le caractère deux-points comme séparateur.
- Pour la première ligne, clé = `order-42`, valeur = `created`.

Résultat attendu : quatre lignes sont acceptées et la commande revient au prompt sans erreur. Cette commande n'affiche pas les offsets.

### 4.2 Comprendre le choix de clé

Une clé stable permet au partitionneur par défaut de router les événements associés vers la même partition, sous réserve de conserver la même configuration de partitionnement. Cela permet de préserver leur ordre relatif dans cette partition.

**TIP métier :** choisissez la clé selon l'entité dont les événements doivent être ordonnés. `order_id` pour le cycle de vie d'une commande ; `customer_id` pour un flux ordonné par client. Une clé métier peut toutefois créer une partition chaude si une entité domine le trafic.

## 5. Lire les événements et vérifier les offsets

Dans un second terminal, exécutez :

```bash
docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server kafka:29092 \
  --topic retail.orders \
  --from-beginning \
  --property print.key=true \
  --property print.partition=true \
  --property print.offset=true
```

La commande lit depuis le début. Arrêtez avec **Ctrl+C** après observation.

Exemple de forme de sortie (numéros illustratifs) :

```text
Partition:2 Offset:0 Key:order-42 Value:created
Partition:2 Offset:1 Key:order-42 Value:paid
Partition:2 Offset:2 Key:order-42 Value:shipped
Partition:0 Offset:0 Key:order-77 Value:created
```

Répondez dans votre journal :

1. Les trois événements `order-42` sont-ils dans la même partition ?
2. Leurs offsets sont-ils croissants dans cette partition ?
3. `order-77` doit-il nécessairement être dans une autre partition ?
4. Pourquoi offset 2 de la partition 2 et offset 0 de la partition 0 ne définissent-ils pas un ordre global ?

**À retenir :** Kafka garantit l'ordre à l'intérieur d'une partition, pas un ordre total entre les partitions.

### 5.1 Observer avec Kafka UI

1. Ouvrez http://localhost:8080.
2. Sélectionnez le cluster `data2ai-local`.
3. Ouvrez **Topics**, puis `retail.orders`.
4. Consultez partitions et messages.
5. Comparez les clés, valeurs et offsets avec le terminal.

Si aucun message n'apparaît, vérifiez d'abord le topic et la réussite de la production.

## 6. Inspecter KRaft

```bash
docker compose exec -T kafka /opt/kafka/bin/kafka-metadata-quorum.sh \
  --bootstrap-server kafka:29092 describe --status
```

Relevez l'identifiant du cluster et les informations de leader/quorum affichées par cette version.

- KRaft remplace ZooKeeper pour la gestion des métadonnées Kafka.
- Le broker sert les opérations de données.
- Le contrôleur gère les métadonnées et le quorum.
- Dans le Compose de base, un seul processus cumule broker et controller.

KRaft ne signifie pas automatiquement haute disponibilité : ce laboratoire reste mono-nœud.

## 7. Examiner la rétention

```bash
docker compose exec -T kafka /opt/kafka/bin/kafka-configs.sh \
  --bootstrap-server kafka:29092 \
  --entity-type topics \
  --entity-name retail.orders \
  --describe
```

Si aucune configuration spécifique n'est affichée, certaines propriétés héritent des valeurs du broker.

- **Rétention temporelle** (`retention.ms`) : durée de conservation des segments avant suppression selon la politique de nettoyage.
- **Rétention par taille** (`retention.bytes`) : limite de taille par partition.
- **Compaction** (`cleanup.policy=compact`) : conserve les dernières valeurs connues par clé au fil de la compaction ; ce n'est pas un historique immuable complet.

**TIP :** expérimentez sur un topic dédié, jamais sur un topic partagé ou contenant des données à conserver.

## 8. Exécuter le script de validation

```bash
bash scripts/validate-m01.sh
echo $?
```

Le script contrôle la disponibilité du broker et décrit `retail.orders`. Le résultat attendu est un code de retour `0`. Une autre valeur indique qu'une commande a échoué : lisez le premier message d'erreur et revenez à l'étape concernée.

Ce script ne prouve ni la haute disponibilité ni la correction de votre conception métier. Pour vérifier ses droits : `ls -l scripts/validate-m01.sh`. L'appel avec `bash` fonctionne même sans bit exécutable.

## 9. Dépannage guidé

| Symptôme | Diagnostic | Action |
|---|---|---|
| `Connection refused` | `docker compose ps`, puis `docker compose logs --tail=100 kafka` | Attendre le healthcheck ou corriger l'état du broker |
| Connexion impossible depuis Jupyter | Vérifier `KAFKA_BOOTSTRAP_SERVERS` | Utiliser `kafka:29092`, pas `localhost:9092` |
| Topic inconnu | Lister les topics avec `kafka-topics.sh --list` | Créer le topic ou corriger son nom |
| RF supérieur au nombre de brokers | `kafka-topics.sh --describe` | RF=1 dans ce lab ; M02 pour la réplication |
| Clé non affichée | Vérifier `parse.key=true` et `key.separator=:` | Rejouer la commande de production |
| Aucune donnée affichée | Vérifier topic, producteur et `--from-beginning` | Rejouer la production puis la lecture |
| Commande Kafka introuvable | Vérifier que la commande est lancée dans le conteneur Kafka | Utiliser `docker compose exec kafka ...` |

Ne relancez pas toutes les commandes à l'aveugle : identifiez le composant en échec, consultez ses logs et appliquez une correction ciblée.

## 10. Défi autonome — concevoir deux topics

Concevez `retail.payments` et `retail.inventory`. Pour chacun, documentez :

1. la clé métier et la contrainte d'ordre ;
2. le nombre initial de partitions et les hypothèses ;
3. le facteur de réplication cible pour un cluster multi-brokers ;
4. la politique de rétention et sa justification ;
5. les consommateurs et leur parallélisme ;
6. les mesures à recueillir pour confirmer le dimensionnement.

**Indices gradués :**
- Indice 1 : identifiez l'entité métier dont les événements doivent rester ordonnés.
- Indice 2 : l'ordre est-il requis par paiement, commande, SKU ou entrepôt ?
- Indice 3 : estimez débit, taille moyenne des événements, concurrence et croissance avant de fixer les partitions.

Aucun nombre optimal de partitions ne peut être déduit des seules informations de l'énoncé.

## 11. Journal et preuves à remettre

Complétez le [journal apprenant M01](M01-journal.md). Joignez :
- [ ] La sortie de `docker compose ps`.
- [ ] La description du topic `retail.orders`.
- [ ] La sortie consommateur avec clés, partitions et offsets.
- [ ] La sortie de la commande KRaft.
- [ ] Le résultat du script de validation.
- [ ] Une réponse argumentée au défi `payments` et `inventory`.

### Auto-évaluation

Vous avez terminé M01 si vous pouvez expliquer sans relire le guide : pourquoi un topic est réparti en partitions ; pourquoi les offsets sont locaux ; comment la clé influence le routage ; pourquoi l'ordre n'est pas global ; ce que KRaft contrôle ; pourquoi le lab mono-broker ne démontre pas la haute disponibilité.

**Ne passez à M02 que lorsque vous savez expliquer vos propres sorties, pas seulement recopier les commandes.**
