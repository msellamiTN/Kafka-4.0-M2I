# Architecture pédagogique

```mermaid
flowchart LR
  subgraph Host[Ubuntu VM]
    J[JupyterLab + Python]
    UI[Kafka UI]
    PT[Portainer CE]
  end
  subgraph Compose[Réseau Docker Compose]
    K[Kafka 4.0 — KRaft]
    SR[Schema Registry — profil integration]
    C[Kafka Connect — profil integration]
  end
  PT -. administration Docker socket .-> Compose
  J -->|kafka:29092| K
  UI --> K
  SR --> K
  C --> K
  P[Producteurs Python] --> K
  K --> Q[Consommateurs Python]
  K --> S[Application Kafka Streams Java]
```

Le parcours commence par un seul nœud pour limiter les prérequis. Les labs avancés introduisent une topologie multi-brokers séparée pour observer la réplication et le comportement en cas de panne. Le mode mono-nœud ne doit jamais être qualifié de cluster hautement disponible.

Portainer CE fournit l'administration graphique du moteur Docker local. Il utilise le socket Docker hôte et doit donc être considéré comme une interface d'administration privilégiée, réservée à la VM de formation.
