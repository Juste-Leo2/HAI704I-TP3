# Initialisation du projet Agence (A4)

1. Aller sur https://start.spring.io/ et configurer le projet comme sur la capture ci-dessous (Maven, Java 17, Spring Boot 4.1.3, Group fr.umontpellier.hai704i, Artifact agence, dépendances Spring Web, Validation, HTTP Client).

![Configuration Spring Initializr](StartSpringA4.png)

2. Générer l'archive et la décompresser dans le dossier agence/ à la racine du dépôt.

3. Vérifier la compilation et les tests initiaux dans le terminal :
cd agence
./mvnw test

resultat attendu:

```bash
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 6.166 s -- in fr.umontpellier.hai704i.agence.AgenceApplicationTests
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  24.020 s
[INFO] Finished at: 2026-11-29T17:34:50+01:00
[INFO] ------------------------------------------------------------------------
```