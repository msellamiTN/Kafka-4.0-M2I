# Registre des versions — parcours Java-first

| Composant | Version de référence | Politique |
|---|---|---|
| Apache Kafka broker | 4.0.0 | image exacte |
| kafka-clients M03/M04 | 4.0.0 | APIs natives Producer/Consumer |
| kafka-clients M05 | 3.9.0 | exception explicite pour les SerDes Apicurio Registry 3.0.6 |
| kafka-streams | 4.0.0 | alignée sur le broker pour le cursus |
| JDK | 21 LTS | standard homogène de formation |
| Maven | 3.9.x | Maven Wrapper recommandé |
| JUnit Jupiter | 5.x | version via BOM / dependencyManagement |
| Spring Kafka | track dédiée | alignement via matrice officielle |
| Apicurio Registry | 3.0.6 | intégration conditionnée au serializer/wire format vérifié |
| Docker Compose | plugin v2 | version relevée par session |
| Kafka UI | 0.7.2 | inspection pédagogique |
| Portainer CE | LTS | relever digest pour sessions évaluées |
| Debezium Connect | 3.0 | plugins inventoriés avant le lab |

## Politique Java

Kafka 4.0 requiert Java 17 minimum pour broker, Connect et outils. Les clients et Kafka Streams prennent en charge Java 11+. Le cursus standardise JDK 21 pour réduire les variations, sans en faire une exigence minimale Kafka.

## Exception client M05

Apicurio Registry 3.0.6 gère ses SerDes avec Kafka Client 3.9.0. Le module M05 fixe donc explicitement `kafka-clients:3.9.0`, tandis que M03/M04/M06 utilisent les bibliothèques Kafka 4.0.0. La matrice officielle Apache indique que les clients Kafka 3.x sont compatibles avec le broker Kafka 4.0. Cette exception reste locale au projet M05.

- [Apicurio Registry 3.0.6 — Maven dependency management](https://github.com/Apicurio/apicurio-registry/blob/3.0.6/pom.xml)
- [Kafka 4.0 — Client/Broker compatibility](https://kafka.apache.org/40/getting-started/compatibility/)

## Politique dépendances

- Pinner les versions des plugins Maven.
- Ne jamais laisser une dépendance kafka-clients 3.x transitive arriver silencieusement dans un projet ciblant Kafka 4.0.
- Consigner `mvn dependency:tree`.
- Utiliser Maven Wrapper par projet.
- Vérifier la matrice de compatibilité du framework si Spring Kafka est employé.
- Relever les digests Docker pour les cohortes évaluées.
