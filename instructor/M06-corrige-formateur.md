# M06 — Corrigé formateur

## Résultats attendus
Kafka Streams est une bibliothèque Java officielle ; Python consume-transform-produce n'est pas Kafka Streams. KStream = flux d'enregistrements ; KTable = vue mise à jour par clé. Event time dépend du timestamp extractor ; processing time dépend du moment d'exécution. Agrégation = clé, état, fenêtre et politique de retard. Exactly-once Kafka Streams couvre les opérations Kafka dans le périmètre configuré, pas des effets arbitraires externes.

## Barème /25
Modèle temporel (5), topologie/clé (5), fenêtre/grace (5), build/test (5), portée garanties (5).

## Questions
Que se passe-t-il si event_id est publié deux fois ? Pourquoi convertir amount en centimes ? Différence entre fermeture fenêtre et arrivée tardive ?
