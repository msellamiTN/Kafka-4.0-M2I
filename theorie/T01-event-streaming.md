# T01 — Du messaging à l'event streaming

> **Question directrice :** comment partager des faits métier en continu entre des systèmes indépendants, sans coupler directement producteurs et consommateurs ?

![Architecture événementielle](../assets/event-streaming.svg)

## Objectifs

À la fin de cette leçon, vous pourrez distinguer événement, commande et requête ; expliquer publish/subscribe et le découplage temporel ; décrire les trois capacités de Kafka ; reconnaître les cas d'usage pertinents.

## 1. Penser en événements

Un événement décrit un fait qui s'est produit : OrderCreated, PaymentAuthorized, StockReserved. Il est généralement formulé au passé et porte les informations nécessaires à son interprétation : identifiant, type, horodatage, clé métier et données.

Une commande exprime une intention (CreateOrder). Une requête demande une information. Un événement est un fait publié que plusieurs applications peuvent interpréter indépendamment.

Dans une marketplace, le service de commande publie OrderCreated. Le paiement autorise la transaction, le stock réserve les articles, l'analytique calcule les ventes et la notification informe le client. Le producteur n'a pas besoin de connaître chaque consommateur.

## 2. Messaging classique et event streaming

Dans un modèle de file de messages, le message peut être consommé puis retiré selon le système. Dans Kafka, les événements sont ajoutés à un journal durable et restent consultables selon la politique de rétention. Chaque groupe de consommateurs suit sa progression avec ses offsets.

Cela rend possibles le traitement immédiat, le rejeu, l'ajout de nouveaux consommateurs, la reconstruction d'une vue métier et l'analyse historique dans la fenêtre de rétention.

## 3. Les trois capacités de Kafka

1. Publier et s'abonner à des flux d'événements.
2. Stocker durablement ces flux pour les relire plus tard.
3. Traiter les flux au fil de l'eau ou rétrospectivement.

Kafka est une plateforme distribuée d'event streaming, pas simplement une file de messages. Les brokers assurent le stockage et le transport ; les clients réalisent la publication, la lecture et le traitement.

## 4. Exemple de fait métier

Un événement OrderCreated peut contenir event_id, order_id, customer_id, amount, currency et occurred_at. La clé Kafka peut être order_id si l'objectif est de préserver l'ordre des événements d'une même commande dans une partition. Le choix de clé est une décision d'architecture.

## 5. Quand choisir l'event streaming ?

Cas favorables : intégration de nombreux systèmes, flux continus, besoin de rejeu, plusieurs consommateurs indépendants, traitement temps réel, collecte IoT, suivi de transactions et architectures événementielles.

Kafka n'est pas automatiquement le meilleur choix pour toute communication synchrone. Une requête-réponse immédiate ou un échange isolé peut nécessiter un autre mécanisme.

## À retenir

- Un événement est un fait ; une commande est une intention.
- Producteurs et consommateurs sont découplés.
- La lecture par un consommateur ne supprime pas les événements.
- La rétention et les offsets permettent plusieurs lectures indépendantes.
- L'ordre est garanti au niveau d'une partition, pas globalement.

## Auto-évaluation

1. Quelle différence entre CreateOrder et OrderCreated ?
2. Pourquoi deux applications peuvent-elles relire le même topic indépendamment ?
3. Citez deux cas où le rejeu est utile.
4. Quel risque apparaît si un producteur change arbitrairement la structure d'un événement ?

**Réponses attendues :** intention vs fait ; offsets de groupes indépendants ; reconstruction/audit/nouveau consommateur ; rupture du contrat consommateur-producteur.

## Pour approfondir

- [Kafka 4.0 — Introduction](https://kafka.apache.org/40/documentation/#introduction)
- [Confluent — Kafka fundamentals](https://docs.confluent.io/platform/current/get-started/kafka-basics.html)

## Approfondissement — concevoir les événements

Un événement peut être une notification légère, un transfert d'état (event-carried state transfer) ou un élément d'un modèle event sourcing. Event sourcing est un choix d'architecture applicative, pas une propriété automatique de Kafka. Un contrat robuste précise event_id, event_type, version, occurred_at, clé métier, producteur et sémantique des champs.

**Scénario :** OrderCreated → OrderPaid → OrderPacked → OrderShipped. Choisissez order_id comme clé si l'ordre par commande est l'invariant. Prévoyez déduplication par event_id et rejeu contrôlé pour reconstruire une projection.

**Pièges :** événements ambigus, champs sans unités, timestamps confondus, clés non stables, supposition d'un ordre global.

**Checkpoint :** expliquez pourquoi le producteur ne connaît pas ses consommateurs et quelles responsabilités restent aux applications.
