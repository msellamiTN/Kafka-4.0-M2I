# T05 — Sérialisation, contrats de données et Schema Registry

## 1. Pourquoi sérialiser ?

Kafka transporte des octets. Producteur et consommateur doivent partager une convention pour encoder et interpréter clés et valeurs. JSON est lisible, mais une structure non gouvernée peut dériver. Avro, JSON Schema et Protobuf apportent des modèles structurés et des règles d'évolution.

## 2. Schéma et contrat

Un schéma décrit la structure attendue : noms de champs, types et contraintes. Un contrat de données peut aller au-delà en documentant sémantique métier, propriété, règles de qualité, sensibilité, compatibilité et engagements de disponibilité.

Le schéma ne suffit pas à garantir que le montant est en euros ou que l'horodatage représente l'heure métier. Ces éléments doivent être explicités.

## 3. Schema Registry

Schema Registry est un service séparé des brokers Kafka. Il expose une API pour enregistrer et récupérer des schémas, gérer leurs versions et appliquer des règles de compatibilité. Les clients équipés des sérialiseurs adaptés peuvent enregistrer ou récupérer les schémas lors de la production et de la consommation.

Ne pas confondre le schéma Avro, le sujet (subject), l'identifiant de schéma, le format binaire sérialisé et la valeur métier décodée.

## 4. Évolution et compatibilité

Les modes de compatibilité déterminent si un nouveau schéma peut être lu par des producteurs ou consommateurs utilisant d'autres versions. Les modes usuels incluent backward, forward, full et leurs variantes transitive.

Ajouter un champ avec valeur par défaut peut être compatible dans certaines conditions Avro et selon la direction de compatibilité. Supprimer ou changer le type d'un champ peut casser les consommateurs. Tester l'évolution avec la configuration effective du registre.

## 5. Le registre de ce cours

Le dépôt référence Apicurio Registry comme option d'intégration. Apicurio et Confluent Schema Registry ne doivent pas être considérés comme interchangeables sans vérifier API, wire formats et sérialiseurs. Les exercices déclarent explicitement le registre et le client choisis.

## À retenir

Kafka stocke des octets ; les applications ont besoin d'un contrat. Le schéma n'exprime pas toute la sémantique métier. Schema Registry est séparé du broker. La compatibilité dépend du sens de lecture/écriture et de la politique configurée.

## Auto-évaluation

1. Pourquoi un schéma n'est-il pas un contrat complet ?
2. Quelle différence entre subject et schema ID ?
3. Pourquoi un changement de type est-il risqué ?
4. Pourquoi les registres ne sont-ils pas automatiquement interchangeables ?

## Pour approfondir

- [Confluent — Schema Registry fundamentals](https://docs.confluent.io/platform/current/schema-registry/fundamentals/index.html)
- [Confluent — Schema evolution](https://docs.confluent.io/platform/current/schema-registry/fundamentals/schema-evolution.html)

## Approfondissement — évolution des contrats

![Évolution de schéma](../assets/diagrams/schema-evolution.svg)

Un contrat décrit plus que les types : sémantique, unités, nullabilité, règles qualité, propriétaire et sensibilité. Backward signifie nouveau lecteur avec anciennes données ; forward signifie ancien lecteur avec nouvelles données ; full vise les deux directions. Les variantes transitive examinent plusieurs versions précédentes. Le résultat dépend du format, des règles et du mode configuré.

**Exercice :** v1 contient order_id et amount ; v2 ajoute currency. Définissez une évolution compatible, testez-la avec le registre choisi et vérifiez les deux consommateurs.

Ne supposez pas que Confluent Schema Registry et Apicurio sont interchangeables : vérifier API, wire format, converters et sérialiseurs.
