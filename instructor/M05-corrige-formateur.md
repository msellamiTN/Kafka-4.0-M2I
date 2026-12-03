# M05 — Corrigé formateur — Avro Java et Apicurio Registry

## Résultats attendus

- Le record Avro encode les données selon le schéma writer.
- Le lecteur résout le record avec le schéma writer et le schéma reader.
- v1 writer → v2 reader est résolu parce que le champ ajouté `channel` possède une union avec `null` et un défaut `null`.
- v2 writer → v1 reader ignore le champ additionnel inconnu au lecteur.
- Le changement `amount_minor: long → string` ne se résout pas dans le scénario de test.
- La compatibilité du Registry est distincte de la résolution Avro exercée avec `GenericDatumReader`.
- L'API native utilisée est Apicurio Registry v3 ; le client est `AvroKafkaSerializer` / `AvroKafkaDeserializer`.

## Vérification formateur

1. Contrôler les schémas sous `schemas/` et `java/schema-avro/src/main/resources/avro/`.
2. Exécuter `mvn test` sous `java/schema-avro`.
3. Démarrer le service Apicurio 3.0.6 avec le profil `integration`.
4. Vérifier l'API native `/apis/registry/v3`.
5. Vérifier que le topic `retail.orders-avro` existe.
6. Produire puis consommer quelques records.
7. Examiner les artefacts/version enregistrés dans Registry via l'API de la version 3.0.6.
8. Vérifier que les valeurs sont cohérentes avec le contrat Retail (snake_case logique, montant en centimes, horodatage ISO-8601).

Le Registry mémoire sert au laboratoire. Il ne fournit pas la persistance attendue en production.

## Points d'attention

- Ne pas confondre schéma JSON Avro et message Avro binaire.
- Ne pas confondre schema ID, numéro de version du contrat métier et version d'artefact.
- Ne pas déclarer un champ « compatible » sans donner le sens writer/reader.
- Ne pas confondre Apicurio Registry API native et Confluent compatibility API.
- Ne pas déclarer la compatibilité Registry à partir des seuls tests Avro unitaires.
- L'auto-registration est activée pour faciliter le lab ; en production, les schémas sont gouvernés et enregistrés par CI/CD.

## Barème /25

| Critère | Points |
|---|---:|
| Modèle Avro et schéma v1 | 5 |
| Tests writer/reader v1/v2 | 5 |
| Détection du changement incompatible | 5 |
| Intégration Apicurio/Kafka réelle | 5 |
| Explication compatibilité et limites | 5 |

## Erreurs bloquantes

- prétendre qu'un schéma compatible est automatiquement valide métier ;
- confondre API Confluent avec API native Apicurio ;
- annoncer un test Kafka/Registry alors que seuls les tests unitaires sont exécutés ;
- considérer le Registry mémoire comme un stockage durable.
