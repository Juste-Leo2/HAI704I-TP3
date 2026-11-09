# HAI704I - TP 3 : Services web REST

Université de Montpellier - Master 1 Informatique (Parcours ICO)  
UE HAI704I : Architectures Logicielles Distribuées  
Enseignant responsable : Bachar Rima  
Auteur : Léonard ADAMO  
Numéro étudiant : 22517746  
Dépôt GitHub : https://github.com/Juste-Leo2/HAI704I-TP3

---

## 1. Introduction

Ce projet implémente un système distribué de réservation d'hôtels basé sur l'architecture REST sur HTTP, découpé en trois niveaux indépendants : hôtels, agences de voyage et comparateur.

---

## A0 - Mise en route : Consommer une API publique à la main

### A0.1 — API Publique IGN (Géocodage)

| Capture | Observation rapide |
| :--- | :--- |
| ![curl -i](docs/A0_1curl-i.png) | Appel nominal (200 OK) : Réception du code de statut HTTP/2 200, des en-têtes (notamment l'ETag W/"1eb-...") et du corps GeoJSON pour la recherche de Montpellier. |
| ![curl -v 1](docs/A0_1curl-v1.png)<br>![curl -v 2](docs/A0_1curl-v2.png) | Inspection client (curl -v) : Visualisation des étapes de connexion TLS et des en-têtes envoyés par le client (notamment Accept: */* et le User-Agent). |
| ![curl -i sans q](docs/A0_1_curl-i_wq.png) | Absence de paramètre obligatoire (400 Bad Request) : Le serveur refuse la requête et indique précisément l'élément manquant dans le corps JSON (q: required param) au lieu d'un message générique. |
| ![curl conditionnel 304](docs/A0_1curl-i-etag.png) | Requête conditionnelle (304 Not Modified) : En renvoyant l'ETag via le header If-None-Match, le serveur confirme que la ressource n'a pas changé. Aucun corps n'est renvoyé (gain de bande passante). |

---

### A0.2 — Observer le protocole (GitHub & Httpbingo)

| Capture | Observation rapide |
| :--- | :--- |
| ![GitHub info](docs/A0_2curl-i1.png) | Inspection GitHub (200 OK) : Présence du Cache-Control (public, max-age=60), de l'ETag et des compteurs de rate limit (x-ratelimit-remaining: 0). |
| ![GitHub 304](docs/A0_2curl-i-304.png) | Rejeu conditionnel GitHub (304 Not Modified) : Réponse 304 sans corps grâce au header If-None-Match. |
| ![GitHub 404](docs/A0_2curl-i-inconnu.png) | Ressource inexistante (404 Not Found) : Retour du statut 404 avec un corps JSON explicatif guidant le client (message: Not Found et lien vers la documentation). |
| ![GET](docs/A0_2curl-sGET.png)<br>![POST](docs/A0_2curl-sPOST.png)<br>![PUT](docs/A0_2curl-sPUT.png)<br>![PATCH](docs/A0_2curl-sPATCH.png)<br>![DELETE](docs/A0_2curl-sDELETE.png) | Les 5 méthodes HTTP sur httpbingo.org : Vérification en miroir de ce que curl émet pour chaque verbe HTTP (GET, POST, PUT, PATCH, DELETE) ainsi que les en-têtes et le corps transmis. |
| ![Codes d'erreur](docs/A0_2curl-i-409-422-503.png) | Codes d'erreur délibérés : Observation des statuts 409 Conflict, 422 Unprocessable Entity et 503 Service Unavailable. |

---

### A0.3 — Le même échange en graphique (Bruno)

| Capture | Observation rapide |
| :--- | :--- |
| ![Bruno Recherche](docs/A0_3recherche.png) | 200 OK dans l'UI : Correspondance visuelle avec curl -i : méthode GET, URL, paramètres q et limit dans l'onglet Params, statut vert 200 OK (204ms) et rendu du JSON. |
| ![Bruno 304](docs/A0_3-304.png) | 304 Not Modified dans l'UI : Ajout du header de requête If-None-Match dans l'onglet Headers. Le statut passe à 304 Not Modified avec une taille de réponse de 0B. |
| ![Bruno 404](docs/A0_3_404.png) | 404 Not Found dans l'UI : Requête sur le dépôt inexistant affichant le statut rouge 404 Not Found et le corps JSON d'erreur. |

---

## A1 - Du besoin aux ressources : Concevoir avant de coder

### 1. Rôles des composants

- Comparateur (CLI) : Client pur qui interroge les agences en HTTP.
- Agence de voyage : Client des hôtels et serveur API REST pour le comparateur (applique sa marge).
- Hôtel : Serveur API REST pur (catalogue d'offres, photos, réservations et persistance).

---

### 2. Conception de l'API de l'Hôtel (Serveur fournisseur)

Chaque instance d'hôtel est un processus distinct écoutant sur son propre port. Les URI sont préfixées par /api/v1.

| Ressource / URI | Méthode | Sûre | Idempotente | Codes HTTP (Succès / Échecs) | Description métier |
| :--- | :---: | :---: | :---: | :---: | :--- |
| /api/v1/offres | GET | Oui | Oui | 200 OK<br>400, 422 | Liste les offres disponibles sous une enveloppe JSON. Filtrable par ville, dateDebut, dateFin, nbPersonnes. |
| /api/v1/offres/{id} | GET | Oui | Oui | 200 OK<br>404 Not Found | Consulte le détail d'une offre unitaire. |
| /api/v1/offres/{id}/photo | GET | Oui | Oui | 200 OK, 304 Not Modified<br>404, 406 Not Acceptable | Sous-ressource binaire (image/jpeg ou image/png) avec ETag et Content-Length. Refus 406 si Accept: application/json. |
| /api/v1/reservations | POST | Non | Oui* | 201 Created (avec Location), 200 OK<br>400, 401, 404, 409, 422 | Crée une réservation. Authentification de l'agence requise via header (401 + WWW-Authenticate). Idempotence assurée via header (Idempotency-Key) : rejeu sans duplication renvoyant 200 OK. Conflit si déjà réservée (409). |
| /api/v1/reservations/{id} | GET | Oui | Oui | 200 OK, 304 Not Modified<br>401, 404 Not Found | Consulte une réservation existante avec son ETag. |
| /api/v1/reservations/{id} | PUT | Non | Oui | 200 OK<br>400, 401, 404, 412 Precondition Failed | Modification conditionnelle d'une réservation avec If-Match: ETag. Refus 412 si périmé. |
| /api/v1/reservations/{id} | DELETE | Non | Oui | 204 No Content ou 200 OK<br>401, 404 Not Found | Annule une réservation existante de manière idempotente. |

* L'idempotence du POST est garantie au niveau applicatif par le mécanisme de clé d'idempotence (Idempotency-Key).

---

### 3. Conception de l'API de l'Agence de voyage (Intermédiaire)

L'agence agit en tant que serveur API pour le comparateur tout en étant cliente des hôtels :

| Ressource / URI | Méthode | Sûre | Idempotente | Codes HTTP (Succès / Échecs) | Description métier |
| :--- | :---: | :---: | :---: | :---: | :--- |
| /api/v1/offres | GET | Oui | Oui | 200 OK, 502 Bad Gateway<br>400, 422 | Interroge les hôtels partenaires, applique sa marge financière sur les prix et fusionne les offres. En cas de panne d'un hôtel, retourne les offres disponibles et la liste des hôtels défaillants. |
| /api/v1/offres/{idComposite} | GET | Oui | Oui | 200 OK<br>404 Not Found | Consulte le détail d'une offre agence avec ID composite (pour éviter les collisions d'IDs entre hôtels différents). |
| /api/v1/reservations | POST | Non | Oui* | 201 Created, 200 OK<br>400, 404, 409, 502 | Transmet la réservation à l'hôtel adéquat et propage la clé d'idempotence. |
| /api/v1/reservations/{idComposite} | GET | Oui | Oui | 200 OK<br>404, 502 | Retrouve la réservation auprès de l'hôtel partenaire concerné. |

---

### 4. Le Comparateur (Client final CLI)

Le comparateur n'expose aucune API REST. Il s'agit d'un programme console (CLI) qui :
- Interroge plusieurs agences en parallèle via des requêtes HTTP GET et POST.
- Agrège et ordonne les offres (par prix croissant).
- Guide interactivement l'utilisateur pour effectuer et retrouver ses réservations.
