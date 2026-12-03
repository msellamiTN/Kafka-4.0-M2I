# Standard de qualité pédagogique — DATA2AI Academy BIG-KAFKA 4.0

Version 1.0 · Périmètre T01–T07, M00–M09, évaluations et capstone.

## 1. Positionnement

Le cours est un parcours professionnel indépendant consacré à l’ingénierie du streaming événementiel avec Apache Kafka 4.0. Il doit permettre à l’apprenant de comprendre, construire, vérifier, diagnostiquer et défendre un pipeline événementiel.

Deux usages sont distingués :
- **Parcours autonome approfondi :** progression complète, pratique, journaux, défis et capstone. La durée indicative doit être recalibrée par chronométrage.
- **Parcours accéléré formateur :** sélection des concepts et démonstrations essentiels, sans prétendre couvrir en profondeur tous les laboratoires.

Le support présentiel de 14 heures est une source de séquences et d’exemples, pas une limite de durée imposée au parcours autonome.

## 2. Résultats d’apprentissage mesurables

À la fin du parcours, l’apprenant doit pouvoir :
1. expliquer broker/controller, KRaft, topics, partitions, segments, offsets et rétention ;
2. concevoir un topic à partir d’un besoin de débit, d’ordre, de rétention et de disponibilité ;
3. construire un producteur et un consommateur et justifier leurs paramètres ;
4. expliquer garanties de livraison, commits, rebalances, rejeux et limites d’idempotence ;
5. définir et faire évoluer un contrat d’événement, puis démontrer la résolution writer/reader ;
6. construire une topologie Kafka Streams en Java et distinguer cette bibliothèque d’un client consumer-producer ;
7. déployer et diagnostiquer un connecteur après vérification des plugins disponibles ;
8. mesurer un pipeline, interpréter ses signaux et proposer une remédiation argumentée ;
9. livrer un projet reproductible, documenté et défendu à partir de preuves.

Chaque résultat est relié à au moins une leçon, un exercice et un critère d’évaluation.

## 3. Modèle pédagogique obligatoire

Chaque leçon suit Learn → Observe → Predict → Practice → Validate → Reflect :
1. **Contexte métier :** problème concret, acteurs et conséquence d’une erreur.
2. **Objectifs :** verbes observables, périmètre et critères de réussite.
3. **Prérequis :** connaissances, outils, versions et état initial.
4. **Modèle mental :** définition, diagramme explicatif et vocabulaire.
5. **Exemple guidé :** scénario nominal avec explication des choix.
6. **Prédiction :** question à résoudre avant exécution.
7. **Laboratoire :** étapes atomiques, commandes complètes, fichiers concernés.
8. **Observation :** résultat attendu, résultat variable et signaux utiles.
9. **Validation :** assertion reproductible, y compris cas négatif si pertinent.
10. **Diagnostic :** symptôme, hypothèses, test discriminant, remède.
11. **Défi autonome :** tâche sans solution immédiate, indices progressifs.
12. **Réflexion :** décision, compromis, limites et transfert au contexte professionnel.
13. **Auto-évaluation :** quiz avec justification, pas seulement la bonne réponse.

## 4. Standard d’un laboratoire

Tout TP précise durée indicative, niveau, environnement, répertoire courant, état initial, remise à zéro, fichiers à créer/modifier, commandes exactes, contexte hôte/conteneur, résultats attendus, valeurs variables, vérifications automatisées et humaines, critères d’acceptation, dépannage, livrables et nettoyage.

Les commandes doivent être copiables, cohérentes avec les versions du dépôt et testées au niveau annoncé. Une commande destructive est signalée et accompagnée d’une vérification préalable.

## 5. Standard technique et preuve

Chaque affirmation technique est classée :
- **Fait documenté :** aligné sur la documentation/version ciblée.
- **Hypothèse pédagogique :** simplification explicitement annoncée.
- **Résultat observé :** exécuté et accompagné d’une preuve.
- **Limite connue :** non couvert ou non démontré.

Niveaux de validation :
| Niveau | Signification | Formulation autorisée |
|---|---|---|
| V0 — rédigé | Contenu ajouté, non vérifié | Préparé |
| V1 — statique | JSON, YAML, Python, shell ou Java vérifié statiquement | Syntaxe/structure validée |
| V2 — unitaire | Tests isolés exécutés | Tests unitaires passés |
| V3 — intégration | Services et interactions réellement testés | Intégration validée dans l’environnement indiqué |
| V4 — cible | Reproduit sur VM formateur/apprenant ciblée | Validé sur l’environnement cible |

Ne jamais présenter V0/V1/V2 comme un test Kafka en conditions réelles.

## 6. Exigences de qualité technique

Les supports préservent ces distinctions :
- l’ordre est garanti dans une partition, pas globalement sur un topic multi-partitions ;
- un offset est relatif à une partition ;
- le Compose mono-broker est un environnement d’apprentissage, pas une preuve de réplication/HA ;
- les essais de réplication se font dans l’environnement multi-nœuds prévu ;
- l’idempotence producteur traite les doublons liés aux retries dans son périmètre, pas les doubles soumissions métier ;
- acks=all s’explique avec RF, ISR et min.insync.replicas ;
- le commit d’offset et l’effet métier ne forment pas automatiquement une transaction atomique ;
- exactly-once Kafka ne couvre pas automatiquement SQL/HTTP ou un système externe ;
- Kafka Streams est une bibliothèque Java ; un pipeline Python consumer-transform-produce doit être nommé comme tel ;
- contrat Avro, schéma writer, schéma reader, règle de compatibilité du registre et wire format sont des notions distinctes ;
- un service Schema Registry et un sérialiseur ne sont compatibles que si API, protocole et format sont explicitement supportés ;
- Kafka Connect ne garantit pas la présence d’un connecteur JDBC, S3 ou autre : l’inventaire /connector-plugins fait foi pour l’image exécutée.

## 7. Évaluation

L’évaluation mesure exactitude conceptuelle, capacité à prédire et expliquer, qualité de l’expérimentation, lecture des preuves, diagnostic, justification des compromis, reproductibilité, documentation et runbook.

Un quiz seul ne valide pas une compétence d’exploitation. Les compétences critiques comportent une épreuve pratique ou une analyse de scénario.

## 8. Accessibilité et lisibilité

- Une idée principale par section.
- Titres orientés compétence ou question.
- Diagrammes légendés et commentés.
- Code court, cohérent, complet et annoté.
- Glossaire pour les acronymes au premier usage.
- Captures accompagnées d’une alternative textuelle et d’une action vérifiable.
- Corrigés formateur séparés du parcours apprenant.
- Français technique homogène ; termes anglais conservés lorsqu’ils correspondent à l’API ou au vocabulaire usuel.

## 9. Definition of Done d’un module

- [ ] objectifs mesurables et prérequis déclarés ;
- [ ] contenu théorique complet et exact pour la version ciblée ;
- [ ] diagrammes utiles et cohérents avec les commandes ;
- [ ] guide pas à pas autonome ;
- [ ] journal apprenant et preuves attendues ;
- [ ] code/configuration versionnés ;
- [ ] tests unitaires pertinents ;
- [ ] script de validation ;
- [ ] tests négatifs ou cas limites ;
- [ ] dépannage et remise à zéro ;
- [ ] quiz et corrigé formateur ;
- [ ] références et versionnage ;
- [ ] statut de validation déclaré honnêtement ;
- [ ] liens et index vérifiés.

## 10. Gouvernance du contenu

Chaque évolution technique met à jour ensemble le cours théorique, le laboratoire, le code, les tests, le corrigé formateur, les versions et l’index. Les différences entre support présentiel et parcours autonome sont explicites. Les dépendances externes, licences, plugins et images sont documentés et ne sont jamais supposés disponibles.
