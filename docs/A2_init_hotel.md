# Initialisation du projet Hôtel (A2.1)

1. Aller sur https://start.spring.io/ et configurer le projet comme sur la capture ci-dessous (Maven, Java 17, Spring Boot 4.1.2, Group fr.umontpellier.hai704i, Artifact hotel, dépendances Spring Web, Validation, Spring Data JPA, H2 Database).

![Configuration Spring Initializr](StartSpring.png)

2. Générer l'archive et la décompresser dans le dossier hotel/ à la racine du dépôt.

3. Vérifier la compilation et les tests initiaux dans le terminal :
cd hotel && ./mvnw test

resultat attendu:

```bash
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 13.49 s -- in fr.umontpellier.hai704i.hotel.HotelApplicationTests
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  39.998 s
[INFO] Finished at: 2026-11-16T08:55:30+01:00
[INFO] ------------------------------------------------------------------------
```