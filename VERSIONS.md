# Registre des versions

| Composant | Version / tag de référence | Remarque |
|---|---|---|
| Apache Kafka | 4.0.0 | KRaft, mono-nœud pour les premiers labs |
| Portainer CE | `portainer/portainer-ce:lts` | Canal LTS ; relever l'image/digest réellement téléchargé avant une session évaluée |
| Python | 3.12 | Environnement Jupyter |
| confluent-kafka | plage dans requirements.txt | Verrouiller la version résolue pour chaque session |
| Kafka UI | 0.7.2 | Interface d'inspection |
| Apicurio Registry | 3.0.6 | Profil intégration ; compatibilité à valider |
| Debezium Connect | 3.0 | Profil intégration ; plugins à vérifier |
| Java | 21+ | Laboratoires Kafka Streams |

Avant une session évaluée, effectuer un démarrage à neuf, vérifier les images, leurs empreintes, les versions des bibliothèques et les plugins réellement installés. Le tag LTS de Portainer suit son canal de maintenance : pour une reproduction stricte, relever le digest Docker utilisé et le consigner dans le rapport de session. Ne pas utiliser `latest` dans un environnement évalué.
