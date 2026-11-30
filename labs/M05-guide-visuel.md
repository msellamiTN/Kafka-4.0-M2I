# M05 — Contrats d'événements, Avro et Schema Registry

> Mission : faire évoluer `OrderCreated` sans casser les applications déjà déployées.

![Évolution](../assets/diagrams/schema-evolution.svg)

## Objectifs
Distinguer sérialisation et gouvernance ; lire Avro ; comprendre subject/version/compatibility ; tester une évolution ; vérifier le registre et le sérialiseur réellement compatibles.

## 1. Lire le contrat
```bash
cat schemas/order.avsc
```
Repérez record, namespace, champs, types et valeurs par défaut. Avro encode les données selon un schéma ; la résolution reader/writer conditionne la lecture.

## 2. Démarrer le profil intégration
```bash
docker compose --profile integration up -d
docker compose ps
curl -i http://localhost:8081/
```
Apicurio Registry est proposé comme service de laboratoire. L'URL racine ne prouve pas la compatibilité de l'API utilisée par le sérialiseur.

## 3. Gate obligatoire d'interopérabilité
Registre, sérialiseur et wire format forment un ensemble. Les API et formats Confluent ne sont pas automatiquement interchangeables avec toutes les configurations Apicurio. Avant le code : consulter la documentation de la version déployée ; choisir API native ou mode compatibilité explicitement pris en charge ; utiliser le sérialiseur correspondant ; vérifier les dépendances ; tester producteur et consommateur bout en bout. Ne validez pas le TP sur la seule présence du conteneur.

## 4. Expérience de compatibilité
Créez `order-v2.avsc`, ajoutez un champ optionnel avec union null et défaut null, par exemple `{"name":"channel","type":["null","string"],"default":null}`. Validez le JSON. Proposez ensuite une modification incompatible (suppression, renommage ou type incompatible). Une règle BACKWARD/FORWARD/FULL/NONE dépend du produit, de la configuration et du périmètre global/subject : documentez la règle effective.

## 5. Questions
Pourquoi JSON lisible ne prouve-t-il pas le contrat ? Quelle différence entre compatibilité de schéma et validité métier ? Comment planifier le déploiement producteur/consommateur v1/v2 ?

## Défi
Livrez une note de migration v1→v2, matrice reader/writer, stratégie de déploiement progressif et preuve de sérialisation/désérialisation avec le registre retenu.

## Dépannage
| Symptôme | Contrôle |
|---|---|
| API 404 | Endpoint/version incorrects |
| Sérialiseur refuse | Client, mode API, format |
| Consumer ne décode pas | Wire format, schema ID, accès registre |
| Champ absent | Défaut et schéma reader |
| Schéma refusé | Règle effective et subject |

## Preuves
Schémas v1/v2, validation JSON, version/API du registre, test bout en bout, note de compatibilité. Marquer explicitement non testé tout composant non exécuté.
