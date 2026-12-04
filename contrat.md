# Contrat d'API commun (Hôtel, Agence, Comparateur)

Ce document fixe le contrat exact (routes, en-têtes et formats JSON) entre l'Hôtel, l'Agence et le Comparateur.

---

## 1. En-têtes HTTP communs

- Authentification (Agence -> Hôtel) :
  - `X-Agency-Id: agence1`
  - `X-Agency-Secret: secret123`
  - Si absent ou invalide : l'hôtel renvoie `401 Unauthorized` avec `WWW-Authenticate: Agency`.
- Idempotence (Comparateur -> Agence -> Hôtel sur `POST /api/v1/reservations`) :
  - `Idempotency-Key: <uuid>` (ex: `550e8400-e29b-41d4-a716-446655440000`)
- Concurrence (sur `GET` et `PUT /api/v1/reservations/{id}`) :
  - Serveur renvoie `ETag: "1"` (entre guillemets, incrémenté à chaque modification).
  - Client envoie `If-Match: "1"` pour modifier (sinon `412 Precondition Failed`).

---

## 2. API de l'Hôtel (Serveur fournisseur)

Préfixe : `/api/v1`

### 2.1. Lister les offres
`GET /api/v1/offres?ville=Montpellier&dateDebut=2026-12-01&dateFin=2026-12-05&nbPersonnes=2`
(Tous les paramètres de filtre sont optionnels).

Réponse `200 OK` :
```json
{
  "offres": [
    {
      "id": "1",
      "nomHotel": "Hotel du Parc",
      "ville": "Montpellier",
      "dateDebut": "2026-12-01",
      "dateFin": "2026-12-05",
      "nbPersonnes": 2,
      "prix": 120.0,
      "photoUrl": "/api/v1/offres/1/photo"
    }
  ]
}
```

### 2.2. Détail d'une offre
`GET /api/v1/offres/{id}`

Réponse `200 OK` :
```json
{
  "id": "1",
  "nomHotel": "Hotel du Parc",
  "ville": "Montpellier",
  "dateDebut": "2026-12-01",
  "dateFin": "2026-12-05",
  "nbPersonnes": 2,
  "prix": 120.0,
  "photoUrl": "/api/v1/offres/1/photo"
}
```
Si inconnue : `404 Not Found`.

### 2.3. Photo d'une offre
`GET /api/v1/offres/{id}/photo`

- Réponse `200 OK` : octets bruts de l'image + headers `Content-Type: image/jpeg` (ou `image/png`), `Content-Length`, `ETag`.
- Si le client envoie `Accept: application/json` : `406 Not Acceptable`.
- Si offre inconnue : `404 Not Found`.

### 2.4. Créer une réservation
`POST /api/v1/reservations`
Headers requis : `X-Agency-Id`, `X-Agency-Secret`, `Idempotency-Key`.

Corps envoyé :
```json
{
  "offreId": "1",
  "nomClient": "Dupont",
  "prenomClient": "Jean",
  "emailClient": "jean.dupont@exemple.fr"
}
```

Réponse `201 Created` (avec header `Location: /api/v1/reservations/res-101` et `ETag: "1"`) :
(Si rejeu avec le même `Idempotency-Key` : renvoie `200 OK` avec le même corps sans recréer).
```json
{
  "id": "res-101",
  "offreId": "1",
  "nomClient": "Dupont",
  "prenomClient": "Jean",
  "emailClient": "jean.dupont@exemple.fr",
  "prixTotal": 120.0,
  "statut": "CONFIRMEE"
}
```
Codes d'échec : `400` (JSON invalide), `401` (auth), `404` (offre inexistante), `409` (offre déjà réservée), `422` (champ vide/invalide).

### 2.5. Consulter une réservation
`GET /api/v1/reservations/{id}`
Headers requis : `X-Agency-Id`, `X-Agency-Secret`.

Réponse `200 OK` (avec header `ETag: "1"`) :
```json
{
  "id": "res-101",
  "offreId": "1",
  "nomClient": "Dupont",
  "prenomClient": "Jean",
  "emailClient": "jean.dupont@exemple.fr",
  "prixTotal": 120.0,
  "statut": "CONFIRMEE"
}
```

### 2.6. Modifier une réservation
`PUT /api/v1/reservations/{id}`
Headers requis : `X-Agency-Id`, `X-Agency-Secret`, `If-Match: "1"`.

Corps envoyé :
```json
{
  "nomClient": "Dupont",
  "prenomClient": "Marc",
  "emailClient": "marc.dupont@exemple.fr"
}
```

Réponse `200 OK` (avec nouveau `ETag: "2"`) : même format JSON que la consultation.
Si `If-Match` ne correspond pas : `412 Precondition Failed`.

### 2.7. Annuler une réservation
`DELETE /api/v1/reservations/{id}`
Headers requis : `X-Agency-Id`, `X-Agency-Secret`.

Réponse : `204 No Content` (la réservation passe au statut `ANNULEE` en base et libère l'offre). Doit rester idempotent si appelé plusieurs fois.

---

## 3. API de l'Agence (Serveur intermédiaire pour le Comparateur)

Préfixe : `/api/v1`

### 3.1. Lister les offres (avec marge et gestion des pannes)
`GET /api/v1/offres?ville=Montpellier&dateDebut=2026-12-01&dateFin=2026-12-05&nbPersonnes=2`

Réponse `200 OK` (même en cas de panne partielle d'un hôtel) :
- Note : `id` est composite (ex: `hotel1:1`) pour éviter les collisions entre hôtels.
- Note : `prix` inclut la marge de l'agence (le prix de l'hôtel ne doit pas apparaître).

```json
{
  "offres": [
    {
      "id": "hotel1:1",
      "nomAgence": "Agence Soleil",
      "nomHotel": "Hotel du Parc",
      "ville": "Montpellier",
      "dateDebut": "2026-12-01",
      "dateFin": "2026-12-05",
      "nbPersonnes": 2,
      "prix": 144.0
    }
  ],
  "incidents": [
    {
      "fournisseur": "hotel2",
      "cause": "Delai d'attente depasse (timeout)"
    }
  ]
}
```
Si tous les hôtels sont en panne : `502 Bad Gateway` (ou `504 Gateway Timeout`).

### 3.2. Détail d'une offre agence
`GET /api/v1/offres/{idComposite}`

Réponse `200 OK` : même objet offre que dans la liste.

### 3.3. Créer une réservation via l'agence
`POST /api/v1/reservations`
Header transmis : `Idempotency-Key: <uuid>`.

Corps envoyé par le comparateur :
```json
{
  "offreId": "hotel1:1",
  "nomClient": "Dupont",
  "prenomClient": "Jean",
  "emailClient": "jean.dupont@exemple.fr"
}
```

Réponse `201 Created` (ou `200 OK` si rejeu) :
```json
{
  "id": "hotel1:res-101",
  "offreId": "hotel1:1",
  "nomClient": "Dupont",
  "prenomClient": "Jean",
  "emailClient": "jean.dupont@exemple.fr",
  "prixTotal": 144.0,
  "statut": "CONFIRMEE"
}
```

### 3.4. Consulter une réservation via l'agence
`GET /api/v1/reservations/{idComposite}`

Réponse `200 OK` : même objet réservation que ci-dessus.

---

## 4. Format des erreurs (RFC 9457 ProblemDetail)

Toutes les erreurs retournées par les serveurs (Hôtel et Agence) utilisent le type MIME `application/problem+json` :

```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "L'offre demandee (id=99) n'existe pas."
}
```

