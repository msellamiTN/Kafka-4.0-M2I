# M02 — Journal de laboratoire

**Apprenant :**  
**Date :**  
**Commit du dépôt :**  
**OS / Docker :**  

## A. Cycle de vie du topic

| Contrôle | Valeur observée |
|---|---|
| Topic | m02.admin.sandbox |
| Partitions initiales | |
| RF | |
| Partitions après augmentation | |
| Changement de routage futur attendu | |

## B. Configuration et rétention

| Étape | Configuration observée | Preuve |
|---|---|---|
| Avant surcharge | | |
| Après retention.ms=86400000 | | |
| Après suppression de la surcharge | | |

Pourquoi la suppression de segments n'est-elle pas instantanée ?

## C. Consumer group

| Partition | CURRENT-OFFSET | LOG-END-OFFSET | LAG |
|---|---:|---:|---:|
| | | | |

Le lag observé prouve-t-il à lui seul une lenteur du broker ? Expliquez.

## D. Diagnostic opérationnel

- Symptôme :
- Faits horodatés :
- Hypothèse :
- Test discriminant :
- Action :
- Résultat après action :

## E. Cluster M02 à trois nœuds

- Résultat de `docker compose ... ps` :
- Identifiant / leader quorum KRaft :
- Voters observés :
- Topic répliqué :
- RF :
- min.insync.replicas :

### État nominal

| Partition | Leader | Replicas | ISR |
|---|---|---|---|
| 0 | | | |
| 1 | | | |
| 2 | | | |

### Après arrêt de kafka-3

| Partition | Leader | Replicas | ISR |
|---|---|---|---|
| 0 | | | |
| 1 | | | |
| 2 | | | |

- Écriture avec acks=all réussie ou refusée ?
- Justification à partir de l'ISR et min ISR :
- Quel niveau de redondance a été perdu ?

### Après redémarrage de kafka-3

| Partition | Leader | Replicas | ISR |
|---|---|---|---|
| 0 | | | |
| 1 | | | |
| 2 | | | |

- Le réplica est-il revenu dans l'ISR ?
- Combien de temps l'observation a-t-elle pris ?
- Quelles preuves permettent de conclure à la restauration ?

## F. Runbook de rétention

- Symptôme :
- Mesures à collecter :
- Configuration topic/broker :
- Hypothèses :
- Action réversible :
- Validation après action :
- Rollback :

## G. Validation finale

- Commande de validation :
- Code de retour :
- Résultat :
- Erreurs rencontrées et corrections :

## H. Conclusion personnelle

1. Quelle différence entre RF et ISR ?
2. Que garantit et ne garantit pas acks=all ?
3. Pourquoi un cluster de trois nœuds combinés ne permet-il pas de généraliser toutes les garanties de production ?
4. Quelle expérience complémentaire souhaiteriez-vous effectuer ?
