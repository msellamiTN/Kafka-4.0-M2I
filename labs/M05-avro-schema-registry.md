# M05 — Sérialisation, Avro et Schema Registry

**Durée :** 3 h — **Mission :** gouverner le contrat d'événement OrderCreated.

## TP guidé
- Comparer JSON et Avro.
- Étudier `schemas/order.avsc`.
- Démarrer le profil intégration et vérifier l'API du registre.
- Enregistrer un schéma et examiner sujet/version.
- Produire et consommer avec sérialiseur/désérialiseur compatibles avec le registre retenu.
- Tester une évolution compatible puis une évolution incompatible.

## Note de compatibilité
Apicurio Registry est proposé comme service de laboratoire. Les API, formats de wire et sérialiseurs Confluent ne sont pas automatiquement interchangeables avec toute configuration Apicurio. Le parcours doit expliciter le registre retenu et valider le client correspondant. Pour enseigner le wire format Confluent, choisir une distribution Schema Registry compatible et vérifier ses conditions d'utilisation.

## Défi
Ajouter un champ optionnel avec valeur par défaut et expliquer l'impact sur la compatibilité.
