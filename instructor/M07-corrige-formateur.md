# M07 — Corrigé formateur

## Résultats attendus
Worker héberge les connecteurs ; connector définit l'intégration ; tasks exécutent les unités de travail. Le plugin doit être inventorié via GET /connector-plugins. Topics config/offset/status coordonnent le mode distributed. Converter détermine représentation des clés/valeurs. Les garanties dépendent de la source, du connector, Kafka et du sink ; doublons possibles aux frontières de commit.

## Préparation
Capturer la liste de plugins de l'image réellement utilisée et choisir un connecteur présent. Ne pas présumer qu'un JDBC/File connector est inclus. Garder secrets hors dépôt.

## Barème /25
Inventaire (5), configuration (5), status/logs (5), reprise/offsets (5), sécurité/limites (5).
