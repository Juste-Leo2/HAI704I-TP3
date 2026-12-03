# HAI704I - TP 3 : Services web REST (Système de réservation d'hôtels)

**Université de Montpellier** - Master 1 Informatique (Parcours ICO)  
**UE HAI704I** : Architectures Logicielles Distribuées  
**Enseignant responsable** : Bachar Rima  
**Auteur** : Léonard ADAMO  
**Numéro étudiant** : 22517746  
**Dépôt GitHub** : [https://github.com/Juste-Leo2/HAI704I-TP3](https://github.com/Juste-Leo2/HAI704I-TP3)

---

## 1. Introduction

Pour le moment, ce TP est en cours de construction.  
Il implémente un système distribué de réservation d'hôtels basé sur l'architecture **REST sur HTTP**, découpé en trois processus indépendants : hotel (API REST fournisseur), agence (API REST intermédiaire) et comparateur (client CLI).

---

## A0 - Mise en route : consommer une API publique à la main

### A0.1 & A0.2 — Échanges en ligne de commande (curl)

Les commandes et relevés HTTP complets sont archivés dans [releves/A0_echanges.txt](releves/A0_echanges.txt) :

- **A0.1 — IGN Géoplateforme (data.geopf.fr)** :
  - Appel nominal GET (200 OK, ETag, corps GeoJSON) et inspection client (curl -v montrant Accept: */*).
  - Paramètre q manquant -> 400 Bad Request avec détail du champ requis.
  - Requête conditionnelle If-None-Match -> 304 Not Modified sans corps.
- **A0.2 — Protocole (api.github.com & httpbingo.org)** :
  - En-têtes ETag, Cache-Control, X-RateLimit-*, rejeu 304 Not Modified, et 404 Not Found sur dépôt inexistant.
  - Les 5 verbes HTTP (GET, POST, PUT, PATCH, DELETE) et codes d'erreur délibérés (409, 422, 503).

### A0.3 — Le même échange en graphique (Bruno)

| Capture | Observation rapide |
| :--- | :--- |
| ![Bruno Recherche](docs/A0_3recherche.png) | 200 OK dans Bruno : méthode, URL, paramètres (q, limit) et corps JSON. |
| ![Bruno 304](docs/A0_3-304.png) | 304 Not Modified avec le header If-None-Match (corps 0B). |
| ![Bruno 404](docs/A0_3_404.png) | 404 Not Found sur dépôt inexistant. |

---

## A1 - Du besoin aux ressources : concevoir avant de coder

*(Étape purement de conception, sans code ni capture.)*

### Architecture actuelle du dépôt (jusqu'à A3)

```text
HAI704I-TP3/
├── contrat.md                                  # Spécification HTTP commune (API Hôtel / Agence)
├── bruno/                                      # Collection Bruno (relevés A0)
├── docs/                                       # Captures UI (Bruno, Spring Initializr) et guides
├── releves/
│   ├── A0_echanges.txt                         # Relevés curl A0 (IGN, GitHub, httpbingo)
│   ├── A2_hotel.txt                            # Relevés curl A2 (offres, filtre, photo, 404, 406)
│   ├── A3_erreurs.txt                          # Relevés curl A3 (erreurs ProblemDetail)
│   └── A5_reservations.txt                     # Relevés curl A5.1 (création, lecture, auth, erreurs)
└── hotel/
    ├── pom.xml                                 # Spring Boot 4.1.2 (webmvc, validation, data-jpa, h2)
    └── src/main/java/fr/umontpellier/hai704i/hotel/
        ├── HotelApplication.java
        ├── domain/                             # Modèle métier & exceptions (aucun import Spring Web)
        │   ├── Offre.java
        │   ├── OffreRepository.java
        │   ├── OffreService.java
        │   ├── OffreIntrouvableException.java
        │   ├── ValidationMetierException.java
        │   └── ConflitException.java
        ├── persistence/                        # Implémentation mémoire (avant JPA/H2 en A8)
        │   └── InMemoryOffreRepository.java
        └── web/                                # Adaptateur REST, DTOs et gestion d'erreurs
            ├── OffreController.java
            ├── OffreDto.java
            ├── OffresResponseDto.java
            └── GlobalExceptionHandler.java
```

### 1. Conception de l'API (Hôtel & Agence)

- **Comparateur (CLI)** : client pur qui interroge les agences en HTTP.
- **Agence de voyage** : cliente des hôtels et serveur REST pour le comparateur (applique sa marge, IDs composites hotelId:offreId).
- **Hôtel** : serveur REST fournisseur (offres, photos, réservations). Détail complet des JSON dans [contrat.md](contrat.md).

**API de l'Hôtel (préfixe /api/v1) :**

| Ressource / URI | Méthode | Sûre | Idempotente | Codes HTTP | Rôle |
| :--- | :---: | :---: | :---: | :---: | :--- |
| /api/v1/offres | GET | Oui | Oui | 200, 400, 422 | Liste filtrable (ville, dateDebut, dateFin, nbPersonnes) sous enveloppe JSON. |
| /api/v1/offres/{id} | GET | Oui | Oui | 200, 404 | Détail d'une offre (expose photoUrl, masque photoNom interne). |
| /api/v1/offres/{id}/photo | GET | Oui | Oui | 200, 304, 404, 406 | Image binaire (image/png) avec Content-Length et ETag. |
| /api/v1/reservations | POST | Non | Oui* | 201, 200, 400, 401, 404, 409, 422 | Création authentifiée (X-Agency-Id / X-Agency-Secret) + Idempotency-Key. |
| /api/v1/reservations/{id} | GET | Oui | Oui | 200, 304, 401, 404 | Consultation d'une réservation avec ETag. |
| /api/v1/reservations/{id} | PUT | Non | Oui | 200, 400, 401, 404, 412 | Modification conditionnelle via If-Match. |
| /api/v1/reservations/{id} | DELETE | Non | Oui | 204 / 200, 401, 404 | Annulation idempotente. |

*\*L'idempotence du POST est assurée applicativement via Idempotency-Key.*

### 2. Anti-modèle RPC (POST /chercherOffres, POST /reserverChambre, POST /annulerReservation)

Utiliser POST avec des verbes d'action fait perdre les propriétés natives d'HTTP :
- **Cache et intermédiaires** : POST n'est pas sûr, les proxies/navigateurs ne peuvent pas mettre en cache une recherche.
- **Signets / partage** : sans URI de ressource (GET /offres?...), impossible de mettre en favori ou de pointer directement vers une offre/réservation.
- **Rejeu sans risque** : POST n'est pas idempotent par nature, un rejeu réseau risque de réserver deux fois.
- **Quand POST reste pertinent** : pour créer une ressource dans une collection (POST /reservations) ou déclencher un traitement non idempotent sans ressource naturelle (ex. déclenchement d'un paiement ou d'un calcul ponctuel).

---

## A2 - L'API de l'hôtel : lecture, et une photo

### A2.1 — Initialisation et lecture des offres

- Projet généré avec Spring Boot 4.1.2 et Java 17 (voir [docs/A2_init_hotel.md](docs/A2_init_hotel.md)).
- Séparation nette en 3 couches :
  - web (OffreController, OffreDto, OffresResponseDto) : expose l'enveloppe JSON { "offres": [...] } et les filtres sur GET /api/v1/offres, ainsi que GET /api/v1/offres/{id}.
  - domain (Offre, OffreService, OffreRepository) : règles métier et filtrage, sans dépendance HTTP.
  - persistence (InMemoryOffreRepository) : stockage en mémoire initial.
- Le champ interne photoNom reste dans Offre et n'est jamais exposé : OffreDto publie uniquement le lien photoUrl (/api/v1/offres/{id}/photo).

Initialisation Spring Initializr : ![Configuration Spring Initializr](docs/StartSpring.png)

Lancement du serveur :
```powershell
cd hotel
.\mvnw.cmd spring-boot:run
```

### A2.2 — La photo de la chambre et vérification curl

- Sous-ressource GET /api/v1/offres/{id}/photo : renvoie les octets PNG avec Content-Type: image/png, Content-Length: 179 et ETag: "1-179".
- Avec Accept: application/json, Spring renvoie 406 Not Acceptable car le contrôleur déclare produces = MediaType.IMAGE_PNG_VALUE.

Commandes de vérification (voir le guide [docs/tuto_hotel.md](docs/tuto_hotel.md) et le relevé complet dans [releves/A2_hotel.txt](releves/A2_hotel.txt)) :
```powershell
curl.exe -i "http://localhost:8081/api/v1/offres"
curl.exe -i "http://localhost:8081/api/v1/offres?ville=Montpellier&nbPersonnes=3"
curl.exe -i "http://localhost:8081/api/v1/offres/1"
curl.exe -i "http://localhost:8081/api/v1/offres/999"
curl.exe -i -o NUL "http://localhost:8081/api/v1/offres/1/photo"
curl.exe -i -H "Accept: application/json" "http://localhost:8081/api/v1/offres/1/photo"
```

---

## A3 - Quand l'hôtel refuse : la sémantique HTTP des erreurs

Centralisation des erreurs dans GlobalExceptionHandler (@RestControllerAdvice étendant ResponseEntityExceptionHandler) au format **RFC 9457** (application/problem+json avec type, title, status, detail, instance) :

- **400 Bad Request** (MethodArgumentTypeMismatchException) : paramètre syntaxiquement invalide (nbPersonnes=abc).
- **404 Not Found** (OffreIntrouvableException) : ressource absente (/api/v1/offres/999).
- **405 Method Not Allowed** (géré par ResponseEntityExceptionHandler) : verbe non supporté (DELETE /api/v1/offres), avec en-tête automatique Allow: GET.
- **422 Unprocessable Entity** (ValidationMetierException / MethodArgumentNotValidException) : requête syntaxiquement valide mais métier invalide (nbPersonnes <= 0 ou dateDebut > dateFin).
- **409 Conflict** (ConflitException) : prêt dans le handler pour les conflits d'état (réservations A5).

Commandes et réponses HTTP complètes archivées dans [releves/A3_erreurs.txt](releves/A3_erreurs.txt) :
```powershell
curl.exe -i "http://localhost:8081/api/v1/offres?nbPersonnes=abc"
curl.exe -i "http://localhost:8081/api/v1/offres/999"
curl.exe -i -X DELETE "http://localhost:8081/api/v1/offres"
curl.exe -i "http://localhost:8081/api/v1/offres?nbPersonnes=0"
curl.exe -i "http://localhost:8081/api/v1/offres?dateDebut=2026-12-10&dateFin=2026-12-01"
```

---

## A4 - L'agence : un client REST explicite

- Projet Maven séparé agence/ (Spring Boot 4.1.3, Java 17, port 8091, sans dépendance vers hotel/ — voir [docs/A4_init_agence.md](docs/A4_init_agence.md)).
- Séparation domain/ (AgenceService, HotelClient, OffreAgence, IncidentFournisseur, ResultatRecherche, sans import Spring Web) et client/ (RestHotelClient et DTOs miroir).
- RestClient injecté par constructeur avec timeouts explicites (2000 ms connexion, 3000 ms lecture), lecture du code de statut et du Content-Type, et traduction des échecs (4xx en refus métier, 5xx, TIMEOUT, INJOIGNABLE).

Initialisation Spring Initializr : ![Configuration Spring Initializr Agence](docs/StartSpringA4.png)

Lancement en deux processus séparés :
```powershell
cd hotel  ; .\mvnw.cmd spring-boot:run   # Terminal 1 (port 8081)
cd agence ; .\mvnw.cmd spring-boot:run   # Terminal 2 (port 8091)
```

| Capture | Observation |
| :--- | :--- |
| ![A4 - Succès et refus 422](docs/A4_1.png) | Hôtel allumé (8081) : récupération des 2 offres de Montpellier et interception propre du refus métier 422 (nbPersonnes=0). |
| ![A4 - Hôtel arrêté](docs/A4_2.png) | Hôtel éteint : INCIDENT [INJOIGNABLE] immédiat, sans blocage ni stacktrace brute. |

---

## A5 - Réserver : écriture, authentification, idempotence et concurrence

### A5.1 — Création, lecture et authentification des réservations

- **Modèle et stockage** (domain / persistence) : ajout de Reservation (avec compteur de version int), ReservationRepository, ReservationService et InMemoryReservationRepository (identifiants res-101, res-102, ...).
- **Authentification agence** : AgenceAuthInterceptor (enregistré via WebConfig sur /api/v1/reservations/**) vérifie les en-têtes X-Agency-Id et X-Agency-Secret. En cas d'échec, GlobalExceptionHandler renvoie 401 Unauthorized avec l'en-tête WWW-Authenticate: Agency au format ProblemDetail.
- **Création et lecture** (ReservationController) :
  - POST /api/v1/reservations valide le corps (422 si invalide) et renvoie 201 Created avec Location: /api/v1/reservations/{id} et ETag: "1".
  - GET /api/v1/reservations/{id} renvoie 200 OK avec l'ETag courant.
- **Justification 404 vs 409** : une offre inexistante (999) correspond à une ressource absente (404 Not Found), tandis qu'une offre existante mais déjà réservée correspond à un conflit d'état métier sur la ressource (409 Conflict).

Commandes de vérification (relevé complet archivé dans [releves/A5_reservations.txt](releves/A5_reservations.txt)) :
```bash
# 401 Unauthorized (sans en-têtes d'authentification)
curl -i -X POST "http://localhost:8081/api/v1/reservations" -H "Content-Type: application/json" -d '{"offreId":"1","nomClient":"Dupont","prenomClient":"Jean","emailClient":"jean.dupont@exemple.fr"}'

# 201 Created (création authentifiée -> Location + ETag)
curl -i -X POST "http://localhost:8081/api/v1/reservations" -H "Content-Type: application/json" -H "X-Agency-Id: agence1" -H "X-Agency-Secret: secret123" -d '{"offreId":"1","nomClient":"Dupont","prenomClient":"Jean","emailClient":"jean.dupont@exemple.fr"}'

# 200 OK (lecture via l'URI Location)
curl -i "http://localhost:8081/api/v1/reservations/res-101" -H "X-Agency-Id: agence1" -H "X-Agency-Secret: secret123"

# 409 Conflict (offre déjà réservée)
curl -i -X POST "http://localhost:8081/api/v1/reservations" -H "Content-Type: application/json" -H "X-Agency-Id: agence1" -H "X-Agency-Secret: secret123" -d '{"offreId":"1","nomClient":"Martin","prenomClient":"Paul","emailClient":"paul.martin@exemple.fr"}'

# 404 Not Found (offre inexistante)
curl -i -X POST "http://localhost:8081/api/v1/reservations" -H "Content-Type: application/json" -H "X-Agency-Id: agence1" -H "X-Agency-Secret: secret123" -d '{"offreId":"999","nomClient":"Dupont","prenomClient":"Jean","emailClient":"jean.dupont@exemple.fr"}'

# 422 Unprocessable Entity (données invalides)
curl -i -X POST "http://localhost:8081/api/v1/reservations" -H "Content-Type: application/json" -H "X-Agency-Id: agence1" -H "X-Agency-Secret: secret123" -d '{"offreId":"2","nomClient":"","prenomClient":"Jean","emailClient":"invalide"}'
```

### A5.2 — Idempotence (Idempotency-Key) et propagation via l'agence

- **Côté hôtel** : ReservationController lit l'en-tête Idempotency-Key et l'associe à l'agence (agencyId:idempotencyKey) dans InMemoryReservationRepository. Avant toute vérification de conflit (409), ReservationService vérifie si cette clé existe déjà : si oui, il renvoie la réservation existante avec 200 OK au lieu de 201 Created, sans créer de doublon.
- **Côté agence** : AgenceReservationController (POST /api/v1/reservations sur le port 8091) extrait l'identifiant d'offre depuis l'ID composite (hotel1:2 -> 2), transmet Idempotency-Key à RestHotelClient, applique la marge (x 1.20) et restitue le statut exact (201 ou 200).

Commandes de vérification (archivées à la suite dans [releves/A5_reservations.txt](releves/A5_reservations.txt)) :
```bash
# 201 Created puis rejeu 200 OK sur hotel
curl -i -X POST "http://localhost:8081/api/v1/reservations" -H "Content-Type: application/json" -H "X-Agency-Id: agence1" -H "X-Agency-Secret: secret123" -H "Idempotency-Key: 550e8400-e29b-41d4-a716-446655440000" -d '{"offreId":"1","nomClient":"Dupont","prenomClient":"Jean","emailClient":"jean.dupont@exemple.fr"}'
curl -i -X POST "http://localhost:8081/api/v1/reservations" -H "Content-Type: application/json" -H "X-Agency-Id: agence1" -H "X-Agency-Secret: secret123" -H "Idempotency-Key: 550e8400-e29b-41d4-a716-446655440000" -d '{"offreId":"1","nomClient":"Dupont","prenomClient":"Jean","emailClient":"jean.dupont@exemple.fr"}'

# 201 Created puis rejeu 200 OK via agence (propagation de Idempotency-Key)
curl -i -X POST "http://localhost:8091/api/v1/reservations" -H "Content-Type: application/json" -H "Idempotency-Key: 11111111-2222-3333-4444-555555555555" -d '{"offreId":"hotel1:2","nomClient":"Durand","prenomClient":"Claire","emailClient":"claire.durand@exemple.fr"}'
curl -i -X POST "http://localhost:8091/api/v1/reservations" -H "Content-Type: application/json" -H "Idempotency-Key: 11111111-2222-3333-4444-555555555555" -d '{"offreId":"hotel1:2","nomClient":"Durand","prenomClient":"Claire","emailClient":"claire.durand@exemple.fr"}'
```

### A5.3 — Modification conditionnelle (ETag / If-Match) et annulation idempotente

- **Concurrence optimiste (PUT /api/v1/reservations/{id})** : ReservationService compare l'en-tête If-Match à l'ETag courant. S'il correspond, la réservation est modifiée, sa version est incrémentée et la réponse renvoie 200 OK avec le nouvel ETag ("2"). S'il est absent ou périmé, PreconditionEchoueeException déclenche un 412 Precondition Failed sans modifier la ressource.
- **Annulation (DELETE /api/v1/reservations/{id})** : passe la réservation au statut ANNULEE (ce qui libère l'offre) et renvoie 204 No Content. Si la réservation est déjà annulée, l'appel ne modifie plus rien et reste idempotent. Un effet idempotent garantit le même état final côté serveur après 1 ou N appels, même si une API choisit de renvoyer des codes différents (par exemple 204 puis 404/410, ou 204 à chaque fois).

Commandes de vérification (archivées à la suite dans [releves/A5_reservations.txt](releves/A5_reservations.txt)) :
```bash
# 200 OK avec If-Match valide -> nouvel ETag "2"
curl -i -X PUT "http://localhost:8081/api/v1/reservations/res-101" -H "Content-Type: application/json" -H "X-Agency-Id: agence1" -H "X-Agency-Secret: secret123" -H 'If-Match: "1"' -d '{"nomClient":"Dupont","prenomClient":"Marc","emailClient":"marc.dupont@exemple.fr"}'

# 412 Precondition Failed avec ETag périmé "1"
curl -i -X PUT "http://localhost:8081/api/v1/reservations/res-101" -H "Content-Type: application/json" -H "X-Agency-Id: agence1" -H "X-Agency-Secret: secret123" -H 'If-Match: "1"' -d '{"nomClient":"Dupont","prenomClient":"Luc","emailClient":"luc.dupont@exemple.fr"}'

# 204 No Content (annulation répétée deux fois)
curl -i -X DELETE "http://localhost:8081/api/v1/reservations/res-101" -H "X-Agency-Id: agence1" -H "X-Agency-Secret: secret123"
curl -i -X DELETE "http://localhost:8081/api/v1/reservations/res-101" -H "X-Agency-Id: agence1" -H "X-Agency-Secret: secret123"
```

---

## A6 - Plusieurs hôtels : composer, et survivre aux défaillances

- **Configuration sans recompilation** : la liste des hôtels (hotel1 sur 8081, hotel2 sur 8082, hotel3 sur 8083) est définie dans agence/src/main/resources/application.properties via HotelsProperties.
- **Tolérance aux pannes et résultat partiel** : GET /api/v1/offres sur l'agence (8091) interroge tous les hôtels configurés, applique la marge (x 1.20) et préfixe les identifiants (hotel1:1). Si un hôtel échoue (timeout, injoignable, ou erreur 500), l'agence renvoie quand même 200 OK avec les offres disponibles et la liste nommée des incidents. Si tous les hôtels échouent, elle renvoie 502 Bad Gateway ou 504 Gateway Timeout.

| Capture | Observation |
| :--- | :--- |
| ![A6 - Multi-hôtels et tolérance aux pannes](docs/A6_multi_hotels.jpg) | hotel1 (8081) normal, hotel2 (8082) lent (delai-ms=5000) et hotel3 (8083) arrêté : l'agence (8091) renvoie 200 OK avec les 2 offres de hotel1 et les incidents de hotel2 (timeout) et hotel3 (injoignable). |

---

## A7 - L'API de l'agence, et le comparateur

- **Projet séparé `comparateur/`** : processus client distinct qui interroge plusieurs agences configurées dans `comparateur/src/main/resources/application.properties` (`AgencesProperties` : `Agence Soleil` sur `8091`, `Agence Evasion` sur `8092`).
- **Agrégation, marges et tolérance aux pannes** : `ComparateurService` appelle les agences via `RestAgenceClient`, regroupe les offres et les trie par prix croissant (`144.0` vs `162.0 EUR` pour une même chambre selon la marge de l'agence). Si une agence est arrêtée, le comparateur rend les offres disponibles et signale l'incident.

Commandes PowerShell pour lancer les 5 processus en parallèle (2 hôtels, 2 agences aux marges différentes, 1 comparateur) :
```powershell
# Terminal 1 : Hôtel 1 (port 8081)
cd hotel ; .\mvnw.cmd spring-boot:run

# Terminal 2 : Hôtel 2 (port 8082)
cd hotel ; .\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8082 --hotel.nom=Hotel-Belvedere"

# Terminal 3 : Agence Soleil (port 8091, marge 1.20)
cd agence ; .\mvnw.cmd spring-boot:run

# Terminal 4 : Agence Evasion (port 8092, marge 1.35)
cd agence ; .\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8092 --agence.nom=Agence-Evasion --agence.marge=1.35"

# Terminal 5 : Comparateur
cd comparateur ; .\mvnw.cmd spring-boot:run
```

| Capture | Observation |
| :--- | :--- |
| ![A7 - Deux hôtels, deux agences, deux prix](docs/A7_1.jpg) | Les 5 processus tournent simultanément : les 8 offres sont triées par prix et la même chambre apparaît à deux tarifs selon l'agence (`144.0` vs `162.0 EUR`, `252.0` vs `283.5 EUR`). |
| ![A7 - Une agence arrêtée](docs/A7_2.jpg) | `Agence-Evasion` (`8092`) arrêtée : le comparateur rend toujours les 4 offres d'`Agence Soleil` et signale `! Agence Evasion : Agence injoignable`. |

---

## A8 - Une application utilisable, et sa persistance

### A8.1 — De la mémoire à JPA/H2

- **Persistance JPA/H2** (hotel/persistence) : ajout des entités OffreEntity, ReservationEntity et IdempotencyKeyEntity, des dépôts Spring Data JPA (SpringDataOffreRepository, SpringDataReservationRepository, SpringDataIdempotencyRepository) et des adaptateurs JpaOffreRepository et JpaReservationRepository derrière les interfaces existantes OffreRepository et ReservationRepository.
- **Séparation stricte** : aucune classe de domain/ ni de web/ n'a été modifiée pour ce passage en base, et aucune entité @Entity n'est exposée dans les réponses HTTP.
- **Survie au redémarrage** : la base H2 est stockée sur disque (jdbc:h2:file:./donnees/hoteldb-${server.port} avec spring.jpa.hibernate.ddl-auto=update) et JpaReservationRepository persiste et recharge les réservations depuis la table reservations :

```java
@Repository
@ConditionalOnProperty(name = "hotel.persistence", havingValue = "jpa", matchIfMissing = true)
public class JpaReservationRepository implements ReservationRepository
{
    @Override
    public Reservation save(Reservation reservation)
    {
        ReservationEntity saved = reservationJpa.save(ReservationEntity.fromDomain(reservation));
        return saved.toDomain();
    }

    @Override
    public Reservation findById(String id)
    {
        ReservationEntity entity = reservationJpa.findById(id).orElse(null);
        return entity == null ? null : entity.toDomain();
    }
}
```

### A8.2 — L'interface en ligne de commande (CLI)

- **Relais consultation côté agence** : ajout de GET /api/v1/reservations/{idComposite} dans AgenceReservationController (et RestHotelClient) pour retrouver une réservation par sa référence.
- **Console interactive** (ConsoleComparateur dans comparateur/cli, inspirée des TP1 et TP2) : menu en boucle (1: chercher, 2: reserver, 3: consulter une reservation, 4: quitter) sans aucune construction d'URL ni manipulation de codes HTTP (gérés dans RestAgenceClient).
- **Coexistence avec A7** : ComparateurRunner reste activable via --comparateur.mode=a7, tandis que la CLI interactive se lance par défaut (trace complète archivée dans [releves/A8_trace.txt](releves/A8_trace.txt)).

```bash
# Lancer la CLI interactive (mode par défaut)
cd comparateur && ./mvnw spring-boot:run

# Relancer la vérification automatique A7
cd comparateur && ./mvnw spring-boot:run -Dspring-boot.run.arguments="--comparateur.mode=a7"
```

---

## Licence

Ce projet est distribué sous licence **Apache 2.0**. Consultez le fichier [LICENSE](LICENSE) pour plus de détails.
