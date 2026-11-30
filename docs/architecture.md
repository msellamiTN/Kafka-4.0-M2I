# Architecture pédagogique

```mermaid
flowchart LR
  subgraph Host[Ubuntu]
    J[JupyterLab + Python]
    UI[Kafka UI]
  end
  subgraph Compose[Réseau Docker Compose]
    K[Kafka 4.0 — KRaft]
    SR[Schema Registry — profil integration]
    C[Kafka Connect — profil integration]
  end
  J -->|kafka:29092| K
  UI --> K
  SR --> K
  C --> K
  P[Producteurs Python] --> K
  K --> Q[Consommateurs Python]
  K --> S[Application Kafka Streams Java]
```

Le parcours commence par un seul nœud pour limiter les prérequis. Les labs avancés introduisent une topologie multi-brokers séparée pour observer la réplication et le comportement en cas de panne. Le mode mono-nœud ne doit jamais être qualifié de cluster hautement disponible.
