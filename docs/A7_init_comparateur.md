# Initialisation du projet Comparateur (A7)

1. Aller sur https://start.spring.io/ et configurer le projet comme sur la capture ci-dessous (Maven, Java 17, Spring Boot 4.1.3, Group fr.umontpellier.hai704i, Artifact comparateur, dépendance HTTP Client).

![Configuration Spring Initializr](StartSpringA7.png)

2. Générer l'archive et la décompresser dans le dossier comparateur/ à la racine du dépôt.

3. Vérifier la compilation et les tests initiaux dans le terminal :
cd comparateur
./mvnw test

resultat attendu:

```bash
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 6.554 s -- in fr.umontpellier.hai704i.comparateur.ComparateurApplicationTests
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  15.645 s
[INFO] Finished at: 2026-11-30T13:49:21+01:00
[INFO] ------------------------------------------------------------------------
```