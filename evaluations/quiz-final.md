# Évaluation finale — Kafka 4.0

Répondez sans consulter les leçons. Justifiez chaque réponse.

## Questions
1. Différence entre commande et événement ?
2. Quelles sont les trois capacités fondamentales de Kafka ?
3. Où l'ordre est-il garanti ?
4. Un offset est-il unique au niveau du topic ?
5. Que signifie RF=3 ?
6. Quel rôle joue le quorum KRaft ?
7. Différence entre acks=1 et acks=all ?
8. Pourquoi min.insync.replicas est-il important ?
9. Que déclenche l'arrivée d'un consommateur dans un groupe ?
10. Pourquoi le nombre de consommateurs actifs est-il limité par les partitions ?
11. Risque de l'auto-commit ?
12. Dans quel périmètre Kafka peut-il fournir l'exactly-once ?
13. Pourquoi rendre les effets externes idempotents ?
14. Différence entre backward et forward compatibility ?
15. Rôle de Schema Registry ?
16. Différence entre Source et Sink connector ?
17. Différence entre KStream et KTable ?
18. Pourquoi un script Python consume-transform-produce n'est-il pas Kafka Streams ?
19. Quels signaux examiner en plus du consumer lag ?
20. Pourquoi le mono-broker ne valide-t-il pas la haute disponibilité ?

## Corrigé formateur
1. Une commande exprime une intention ; un événement décrit un fait.
2. Publier/s'abonner, stocker durablement, traiter les flux.
3. Dans une partition.
4. Non, offset local à chaque partition.
5. Trois réplicas de chaque partition.
6. Gestion des métadonnées du cluster par quorum et journal KRaft.
7. Le premier attend l'écriture du leader ; le second attend les réplicas requis par ISR et configuration.
8. Il fixe le nombre minimal de réplicas synchronisés requis pour certaines écritures avec acks=all.
9. Une réaffectation des partitions (rebalance) peut avoir lieu.
10. Une partition ne peut être affectée qu'à un membre du groupe à la fois.
11. La position peut être commitée avant la fin du traitement.
12. Dans le périmètre des transactions Kafka et des clients configurés ; pas automatiquement dans les systèmes externes.
13. Un crash entre l'effet externe et le commit peut provoquer le rejeu.
14. Backward : nouveau lecteur avec anciens schémas ; forward : ancien lecteur avec nouveaux schémas, selon format et règles.
15. Stocker/versionner les schémas et appliquer les règles de compatibilité pour clients intégrés.
16. Source importe vers Kafka ; Sink exporte depuis Kafka.
17. KStream représente des événements ; KTable un état évolutif par clé.
18. Kafka Streams est une bibliothèque Java.
19. Débit, latence, rebalances, temps de traitement, downstream latency, état broker.
20. Un seul broker ne fournit pas de copies indépendantes ni de basculement à observer.

Barème : 1 point par question. Seuil recommandé 16/20 ; reprendre les questions 3, 5, 6, 7, 12 et 20 en cas d'erreur.
