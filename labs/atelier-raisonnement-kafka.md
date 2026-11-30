# Atelier transversal — raisonner, expérimenter et diagnostiquer Kafka

**Durée indicative :** 2 h 30 à 3 h  
**Mode :** travail individuel ou binôme  
**Cas métier :** marketplace Retail Real-Time Intelligence  
**Pré-requis :** M00 à M04 ; environnement Docker démarré

Cet atelier complète les modules M01–M08. Il ne remplace pas leurs manipulations techniques. Il entraîne les réflexes d'ingénierie sur des situations ouvertes.

## Contrat de travail

Pour chaque mission, remplissez un journal avec quatre colonnes : **prédiction**, **observation**, **explication**, **décision**. Ne lancez pas l'expérience avant d'avoir écrit la prédiction. N'inventez pas une preuve : si l'environnement mono-broker ne permet pas de tester une propriété, indiquez-le et décrivez le laboratoire complémentaire nécessaire.

## Mission A — Où est l'ordre ?

Le métier exige que les événements d'une même commande soient traités dans l'ordre : commande créée, paiement accepté, commande expédiée.

1. Proposez une clé de partitionnement et justifiez-la.
2. Prédisez ce qui se passe si deux événements d'une même commande ont des clés différentes.
3. Décrivez comment vous prouveriez l'ordre à l'échelle d'une partition.
4. Expliquez pourquoi cette preuve ne garantit pas un ordre global entre toutes les commandes.

**Livrable :** schéma du topic, clé choisie, prédiction et preuve expérimentale.

**Critères d'acceptation :** la clé métier est explicite ; la portée de la garantie d'ordre est correctement limitée ; le cas de clés incohérentes est traité.

## Mission B — Pourquoi le consommateur retraitera-t-il des événements ?

Un consommateur écrit une commande dans une base externe. Le processus s'arrête après l'écriture mais avant la validation de l'offset.

1. Décrivez le scénario de panne étape par étape.
2. Prédisez le comportement au redémarrage.
3. Comparez auto-commit, commit manuel après traitement et traitement idempotent.
4. Proposez une protection côté système externe.

**Livrable :** diagramme de séquence et note de décision.

**Critères d'acceptation :** distinction claire entre position du consommateur et effet externe ; scénario de rejeu expliqué ; stratégie idempotente vérifiable.

## Mission C — Le lag augmente : est-ce forcément Kafka ?

Le tableau de bord montre un consumer lag croissant.

1. Énumérez au moins quatre causes possibles, côté producteur, broker, consommateur et dépendance aval.
2. Définissez les métriques et logs à collecter avant de modifier le nombre de consommateurs.
3. Construisez un arbre de diagnostic avec une première vérification par hypothèse.
4. Expliquez pourquoi ajouter des consommateurs au-delà du nombre de partitions peut ne pas améliorer le débit.

**Livrable :** arbre de diagnostic et runbook court.

**Critères d'acceptation :** diagnostic fondé sur des observations ; absence de remède automatique ; limites liées aux partitions identifiées.

## Mission D — Le schéma évolue

Le product owner demande d'ajouter un champ `delivery_zone` au schéma d'une commande déjà consommée par plusieurs applications.

1. Identifiez les producteurs et consommateurs impactés.
2. Déterminez les règles de compatibilité adaptées au scénario de déploiement.
3. Proposez une séquence de déploiement producteur/consommateur.
4. Testez au moins un cas compatible et un cas incompatible dans le registre disponible.

**Livrable :** matrice de compatibilité et plan de migration.

**Critères d'acceptation :** règles expliquées selon les lecteurs/écrivains concernés ; aucune promesse de compatibilité sans test du registre et du sérialiseur réellement utilisés.

## Mission E — Une promesse de disponibilité

Un architecte propose RF=3 et affirme que le cluster résistera à la perte de deux brokers.

1. Expliquez pourquoi RF=3 ne suffit pas à lui seul pour valider cette affirmation.
2. Reliez ISR, `acks=all` et `min.insync.replicas` au comportement d'écriture.
3. Décrivez une matrice de tests de panne sur un cluster multi-brokers.
4. Distinguez disponibilité de lecture, disponibilité d'écriture et perte potentielle de données.

**Livrable :** matrice de tests et limites d'architecture.

**Critères d'acceptation :** aucune conclusion tirée du Compose mono-broker ; les hypothèses et le périmètre de chaque garantie sont documentés.

## Défi final — défendre une décision

Choisissez une des missions et présentez en cinq minutes :
- le besoin métier ;
- les faits observés ;
- les hypothèses écartées ;
- la décision retenue et une alternative rejetée ;
- la preuve reproductible ;
- les limites et le prochain test nécessaire.

## Journal d'expérience à compléter

| Essai | Hypothèse | Variable changée | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|---|
| 1 | À compléter | Une seule | À compléter | À compléter | À compléter |
| 2 | À compléter | Une seule | À compléter | À compléter | À compléter |

## Règle de sécurité du laboratoire

Ne provoquez une panne que dans l'environnement local d'apprentissage. Ne supprimez pas de volumes ou de données sans avoir identifié leur rôle. Conservez les sorties utiles avant toute remise à zéro.
