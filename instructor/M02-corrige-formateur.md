# M02 — Corrigé formateur

## Attendus essentiels
- Le Compose principal a un seul broker : RF supérieur à 1 ne peut pas y être créé.
- L'augmentation du nombre de partitions ne redistribue pas rétroactivement les anciens records et peut modifier le routage futur des clés.
- retention.ms est une configuration de rétention temporelle ; le nettoyage n'est pas instantané.
- CURRENT-OFFSET et LOG-END-OFFSET décrivent des positions distinctes ; LAG est un écart observé, pas une cause racine.
- En RF=3, une partition possède trois réplicas configurés ; ISR peut être inférieur à RF.
- Avec acks=all, l'acquittement est attendu de tous les réplicas dans l'ISR ; min.insync.replicas impose un seuil minimal d'ISR pour les écritures concernées.

## Observation du test de panne
Après l'arrêt d'un seul broker, les partitions dont le réplica était hébergé sur ce broker doivent conserver un leader disponible si les autres conditions du quorum et de réplication sont réunies. L'ISR peut passer de trois à deux membres. L'apprenant doit relever les valeurs réelles, pas recopier une sortie attendue figée.

Après redémarrage, le réplica peut nécessiter un délai de rattrapage avant de réintégrer l'ISR. Le délai dépend de l'environnement et du volume de données.

## Points de vigilance
- Ne pas conclure que RF=3 tolère toujours deux pannes : cela dépend de min ISR, acks, placement, état réel des ISR, disponibilité du quorum et scénario testé.
- Les nœuds de ce lab sont combinés broker/controller. La perte de deux nœuds compromet aussi le quorum controller ; ne pas en faire un test générique de disponibilité des écritures.
- Les sorties exactes (leaders, placement, offsets, ISR) varient selon le cluster initialisé.
- Ne pas supprimer les volumes avant que les apprenants aient sauvegardé les preuves.

## Critères de réussite
L'apprenant distingue configuration et état réel, explique les observations, formule un diagnostic avec des preuves et propose une action réversible.
