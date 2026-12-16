> [!WARNING]
> This is a student project. The code is not intended for production use.
> It is provided under the Apache 2.0 license. The documentation is in French.

# HAI704I - TP 3 : Services Web REST (Système de Réservation d'Hôtels Distribué)

**Université de Montpellier** - Master 1 Informatique (Parcours ICO)  
**UE HAI704I** : Architectures Logicielles Distribuées  
**Enseignant responsable** : Bachar Rima  
**Auteur** : Léonard ADAMO  
**Numéro étudiant** : 22517746  
**Dépôt GitHub** : [https://github.com/Juste-Leo2/HAI704I-TP3](https://github.com/Juste-Leo2/HAI704I-TP3)

---

## 1. Démonstration

La vidéo complète de démonstration (2 Hôtels, 2 Agences, Comparateur CLI et Interface Graphique Swing) est incluse dans le dépôt :

[![Démonstration Vidéo - Réservation d'Hôtels REST](video/preview.png)](video/demonstration.mp4)

- **[Visionner la vidéo de démonstration (video/demonstration.mp4)](video/demonstration.mp4)**  
  *(Également consultable sur GitHub : [video/demonstration.mp4](https://github.com/Juste-Leo2/HAI704I-TP3/blob/main/video/demonstration.mp4))*

---

## 2. Environnement et Prérequis

- **Java :** JDK **17** (validé sur `17.0.12`).
- **Maven :** Maven **3.9+** ( `.\mvnw.cmd` / `./mvnw` est fourni dans chaque dossier).
- **Outils :** `curl` (`curl.exe` sous Windows PowerShell) et Bruno (pour les requêtes A0).
- **IDE utilisé :** [Antigravity IDE](https://antigravity.google/product/antigravity-ide/).
- **Spring Boot :** `4.1.2` (`hotel/`) et `4.1.3` (`agence/`, `comparateur/`).
- **Dépendances par module (Spring Initializr → Maven) :**
  - `hotel/` : Spring Web (`spring-boot-starter-webmvc`), Validation (`spring-boot-starter-validation`), Spring Data JPA (`spring-boot-starter-data-jpa`), H2 Database (`h2` en `runtime` et `spring-boot-h2console`).
  - `agence/` : Spring Web (`spring-boot-starter-webmvc`), Validation (`spring-boot-starter-validation`), HTTP Client (`spring-boot-starter-restclient`).
  - `comparateur/` : HTTP Client (`spring-boot-starter-restclient`).

```powershell
# Vérification rapide de l'environnement
javac --version
curl.exe --version   # ou curl --version sous Linux / macOS / pwsh
```

---

## 3. Architecture et Rôle des Modules

Le système repose sur **trois processus indépendants** communicant en REST sur HTTP/JSON (sans code métier ni base de données partagés) :

- **[contrat.md](contrat.md)** : Spécification HTTP/JSON commune (routes, en-têtes et codes d'erreur) entre Hôtel et Agence.
- **`hotel/`** : Serveur REST fournisseur (ports `8081`+). Expose les offres, photos et réservations avec authentification agence, idempotence (`Idempotency-Key`), concurrence optimiste (`ETag` / `If-Match`) et persistance **JPA / H2**.
- **`agence/`** : Serveur REST intermédiaire et client des hôtels (ports `8091`+). Interroge plusieurs hôtels configurés, applique sa marge, gère les pannes partielles et relaie les réservations.
- **`comparateur/`** : Client final. Interroge plusieurs agences, agrège et trie les offres par prix croissant, et propose une **console CLI** (par défaut) ainsi qu'une **interface graphique Swing** (Partie F - Bonus).
- **`releves/`** : Traces HTTP des étapes A0, A2, A3 et A5 et interface CLI pour A8.
- **`bruno/`** : Collection Bruno (étape A0).
- **`video/`** : Vidéo de démonstration (`demonstration.mp4`).

```text
HAI704I-TP3/
├── Compte-Rendu.pdf
├── contrat.md                                  # Spécification HTTP commune (API Hôtel / Agence)
├── bruno/                                      # Collection Bruno (A0)
├── releves/                                    # Relevés HTTP (A0, A2, A3, A5, A8)
├── video/
│   ├── demonstration.mp4                       # Vidéo de démonstration
│   └── preview.png                             # Miniature vidéo
│
├── hotel/                                      # Serveur REST fournisseur (port 8081+, JPA/H2)
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── resources/application.properties
│       │   └── java/fr/umontpellier/hai704i/hotel/
│       │       ├── HotelApplication.java
│       │       ├── domain/                     # Modèle métier, ports & exceptions (sans Spring Web)
│       │       ├── persistence/                # Dépôts mémoire + entités/adaptateurs JPA/H2
│       │       └── web/                        # Contrôleurs REST, DTOs, Auth & RFC 9457
│       └── test/java/fr/umontpellier/hai704i/hotel/
│           ├── domain/ReservationServiceTest.java
│           ├── HotelApplicationTests.java
│           └── ReservationControllerTests.java
│
├── agence/                                     # Serveur REST intermédiaire (port 8091+)
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── resources/application.properties
│       │   └── java/fr/umontpellier/hai704i/agence/
│       │       ├── AgenceApplication.java
│       │       ├── VerificationA4Runner.java
│       │       ├── domain/                     # Logique métier, marge, modèles & ports
│       │       ├── client/                     # Client RestClient & DTOs hôtel
│       │       └── web/                        # Contrôleurs REST & AgenceExceptionHandler (RFC 9457)
│       └── test/java/fr/umontpellier/hai704i/agence/
│           ├── domain/AgenceServiceTest.java
│           └── AgenceApplicationTests.java
│
└── comparateur/                                # Client final (CLI par défaut + GUI Swing)
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── resources/application.properties
        │   └── java/fr/umontpellier/hai704i/comparateur/
        │       ├── ComparateurApplication.java
        │       ├── ComparateurRunner.java      # Mode A7 (--comparateur.mode=a7)
        │       ├── domain/                     # Agrégation, tri par prix et ports
        │       ├── client/                     # Client RestClient vers les agences
        │       ├── cli/                        # Console interactive (A8, par défaut)
        │       │   └── ConsoleComparateur.java
        │       └── gui/                        # Interface graphique Swing (Partie F - Bonus)
        │           ├── GuiRunner.java
        │           └── SwingUI.java
        └── test/java/fr/umontpellier/hai704i/comparateur/
            ├── domain/ComparateurServiceTest.java
            └── ComparateurApplicationTests.java
```

---

## 4. Compilation et Tests

> **Note (Windows / Linux) :** Les commandes ci-dessous sont écrites pour **Windows PowerShell** (`.\mvnw.cmd` et séparateur `;`). Sous **Linux / macOS**, remplacez `.\mvnw.cmd` par `./mvnw`, `;` par `&&`, et `curl.exe` par `curl`.

Exécuter dans l'ordre depuis la racine du dépôt :

```powershell
cd hotel       ; .\mvnw.cmd test ; cd ..
cd agence      ; .\mvnw.cmd test ; cd ..
cd comparateur ; .\mvnw.cmd test ; cd ..
```

Pour lancer uniquement les **tests unitaires métier (sans réseau ni base)** :

```powershell
cd hotel       ; .\mvnw.cmd test -Dtest=ReservationServiceTest ; cd ..
cd agence      ; .\mvnw.cmd test -Dtest=AgenceServiceTest ; cd ..
cd comparateur ; .\mvnw.cmd test -Dtest=ComparateurServiceTest ; cd ..
```

---

## 5. Configuration et Jeu de Données

- **Hôtels** (`hotel/src/main/resources/application.properties`) : Hotel du Parc sur le port 8081 par défaut (et Hotel-Belvedere sur 8082 en argument), authentification `agence1` / `secret123` et base H2 sur disque (`jdbc:h2:file:./donnees/hoteldb-${server.port}`). Pour repartir d'une base vide, arrêter les hôtels et supprimer le dossier `hotel/donnees/`.
  - Offre 1 : Montpellier, 2 personnes, du 2026-12-01 au 2026-12-05, 120.0 EUR.
  - Offre 2 : Montpellier, 4 personnes, du 2026-12-01 au 2026-12-10, 210.0 EUR.
  - Offre 3 : Paris, 1 personne, du 2026-12-03 au 2026-12-08, 95.0 EUR.
- **Agences** (`agence/src/main/resources/application.properties`) : Agence Soleil sur 8091 (marge 1.20) et Agence-Evasion sur 8092 (marge 1.35), configurées sur les hôtels 8081, 8082 et 8083 avec le secret envoyé aux hôtels.
- **Comparateur** (`comparateur/src/main/resources/application.properties`) : interroge Agence Soleil (8091) et Agence-Evasion (8092).

---

## 6. Démarrage et Exécution

Lancer les processus dans l'ordre dans des terminaux distincts :

### 1. Démarrer deux Hôtels (`8081` et `8082`)
```powershell
# Terminal 1 : Hôtel 1 (port 8081)
cd hotel ; .\mvnw.cmd spring-boot:run

# Terminal 2 : Hôtel 2 (port 8082)
cd hotel ; .\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8082 --hotel.nom=Hotel-Belvedere"
```

### 2. Démarrer deux Agences (`8091` et `8092`)
```powershell
# Terminal 3 : Agence Soleil (port 8091, marge 1.20)
cd agence ; .\mvnw.cmd spring-boot:run

# Terminal 4 : Agence-Evasion (port 8092, marge 1.35)
cd agence ; .\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8092 --agence.nom=Agence-Evasion --agence.marge=1.35"
```

### 3. Démarrer le Comparateur CLI (A8 : mode par défaut)
```powershell
# Terminal 5 : Console interactive
cd comparateur ; .\mvnw.cmd spring-boot:run
```
Menu : `1: chercher`, `2: reserver`, `3: consulter une reservation`, `4: quitter` (valeurs par défaut pré-remplies avec `Entrée`).

### 4. (Bonus - Partie F) Démarrer l'Interface Graphique Swing
```powershell
cd comparateur ; .\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--comparateur.mode=gui"
```

---

## 7. Arrêt Propre

- **Comparateur CLI :** saisir `4` (`quitter`).
- **Interface Graphique Swing :** fermer la fenêtre.
- **Agences et Hôtels :** `Ctrl + C` dans leurs terminaux respectifs.

---

## 8. Licence

Ce projet est distribué sous licence **Apache 2.0**. Consultez le fichier [LICENSE](LICENSE) pour plus de détails.
