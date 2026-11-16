## A2

```bash
cd hotel
./mvnw spring-boot:run
```

Pour validé A2, il faut tester l'API

**list des offres:**

```bash
curl -i "http://localhost:8081/api/v1/offres"
```

**list des offres avec filtre:**

```bash
curl -i "http://localhost:8081/api/v1/offres?ville=Montpellier&nbPersonnes=3"
```

**offre 1:**

```bash
curl -i "http://localhost:8081/api/v1/offres/1"
```

**offre 999:**

```bash
curl -i "http://localhost:8081/api/v1/offres/999"
```

**photo offre 1:**

```bash
curl -i -o /dev/null "http://localhost:8081/api/v1/offres/1/photo"
```

**photo offre 1 avec content-type json:**

```bash
curl -i -H "Accept: application/json" "http://localhost:8081/api/v1/offres/1/photo"
```