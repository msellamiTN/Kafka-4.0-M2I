# M08 — Qualité logicielle, observabilité et fiabilité

**Durée cible : 4 h** · **Stack :** Java, JUnit, Kafka, outils de métriques retenus.

## Objectifs

Élaborer une pyramide de tests, mesurer un flux, diagnostiquer le lag et les erreurs, traiter les signaux du broker et construire un runbook.

## Pyramide

```mermaid
flowchart TB
 U[Unit tests: JUnit, MockProducer, MockConsumer]
 I[Topology tests: TopologyTestDriver]
 C[Integration: Kafka/Testcontainers]
 E[E2E: pipeline sur VM cible]
 U --> I --> C --> E
```

Les mocks valident le comportement de code en isolation ; ils ne prouvent pas le comportement du broker. TopologyTestDriver valide la topologie Kafka Streams sans broker réel. Les tests d'intégration doivent exécuter les dépendances réelles compatibles avec Kafka 4.0.

## Signaux de référence

- Throughput entrant/sortant.
- Latence producer et consumer.
- Errors, retries, timeouts et taux de désérialisation.
- Consumer lag par partition et sa tendance.
- Rebalances et partitions non assignées.
- ISR, partitions sous-répliquées, état du quorum.
- CPU, mémoire, GC, disque et réseau.
- État des tasks Kafka Connect.

## Arbre de diagnostic du lag

1. Toutes les partitions ou une seule ?
2. Hausse du débit entrant ?
3. Consumer vivant/stable ?
4. Traitement métier lent ou bloqué ?
5. Rebalances fréquents ?
6. Clé déséquilibrée ou partition chaude ?
7. Système aval limité ?
8. Erreurs de désérialisation/retries ?

Ne pas ajouter des consumers avant de comparer leur nombre au nombre de partitions et de vérifier la capacité du système aval.

## Atelier panne

Sur cluster M02, arrêter un broker à la fois, observer leader/ISR, puis comparer la capacité à écrire selon acks et min.insync.replicas. Ne pas utiliser le Compose mono-broker pour conclure sur la réplication.

## Livrables

Rapport de tests unitaires/intégration, baseline, métriques, diagnostic, runbook, hypothèses et risques résiduels.
