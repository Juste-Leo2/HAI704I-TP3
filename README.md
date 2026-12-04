# HAI704I - TP 3 : Services Web REST (Système de Réservation d'Hôtels Distribué)

**Université de Montpellier** - Master 1 Informatique (Parcours ICO)  
**UE HAI704I** : Architectures Logicielles Distribuées  
**Enseignant responsable** : Bachar Rima  
**Auteur** : Léonard ADAMO  
**Numéro étudiant** : 22517746  
**Dépôt GitHub** : [https://github.com/Juste-Leo2/HAI704I-TP3](https://github.com/Juste-Leo2/HAI704I-TP3)

---

## 1. Démonstration

Une vidéo complète de démonstration multi-processus (2 Hôtels, 2 Agences, Comparateur CLI et Interface Graphique Swing) est incluse dans le dépôt :

[![Démonstration Vidéo - Réservation d'Hôtels REST](video/preview.png)](video/demonstration.mp4)

- **[Visionner la vidéo de démonstration (video/demonstration.mp4)](video/demonstration.mp4)**  
  *(Également consultable sur GitHub : [video/demonstration.mp4](https://github.com/Juste-Leo2/HAI704I-TP3/blob/main/video/demonstration.mp4))*

---

## 2. Environnement et Prérequis

- **Java :** JDK **17** (validé sur `17.0.12`).
- **Maven :** Maven **3.9+** (le wrapper `.\mvnw.cmd` / `./mvnw` est fourni dans chaque projet).
- **Outils :** `curl` (`curl.exe` sous Windows PowerShell) et Bruno (pour les requêtes A0).
- **IDE utilisé :** [Antigravity IDE](https://antigravity.google/product/antigravity-ide/).
- **Spring Boot :** `4.1.2` (`hotel/`) et `4.1.3` (`agence/`, `comparateur/`).

```powershell
# Vérification rapide de l'environnement
javac --version
curl.exe --version   # ou curl --version sous Linux / macOS / pwsh
```

---

## 3. Architecture et Rôle des Modules

Le système repose sur **trois processus indépendants** communicant en REST sur HTTP/JSON (sans code métier ni base de données partagés) :

- **`hotel/`** : Serveur REST fournisseur (ports `8081`+). Expose les offres, photos et réservations avec authentification agence, idempotence (`Idempotency-Key`), concurrence optimiste (`ETag` / `If-Match`) et persistance **JPA / H2**.
- **`agence/`** : Serveur REST intermédiaire et client des hôtels (ports `8091`+). Interroge plusieurs hôtels configurés, applique sa marge, gère les pannes partielles et relaie les réservations.
- **`comparateur/`** : Client final. Interroge plusieurs agences, agrège et trie les offres par prix croissant, et propose une **console CLI** (par défaut) ainsi qu'une **interface graphique Swing** (Partie F — Bonus).
- **`releves/`** : Traces HTTP `curl` des étapes A0, A2, A3, A5 et A8.
- **`bruno/`** : Collection Bruno (étape A0).
- **`video/`** : Vidéo de démonstration (`demonstration.mp4`).

```text
HAI704I-TP3/
├── contrat.md                                  # Spécification HTTP commune (API Hôtel / Agence)
├── bruno/                                      # Collection Bruno (A0)
├── releves/                                    # Relevés HTTP (A0, A2, A3, A5, A8)
├── video/
│   ├── demonstration.mp4                       # Vidéo de démonstration
│   └── preview.png                             # Miniature vidéo
│
├── hotel/                                      # Serveur REST fournisseur (port 8081+, JPA/H2)
│   ├── pom.xml
│   └── src/main/
│       ├── resources/application.properties
│       └── java/fr/umontpellier/hai704i/hotel/
│           ├── HotelApplication.java
│           ├── domain/                         # Modèle métier, ports & exceptions (sans Spring Web)
│           ├── persistence/                    # Dépôts mémoire + entités/adaptateurs JPA/H2
│           └── web/                            # Contrôleurs REST, DTOs, Auth & RFC 9457
│
├── agence/                                     # Serveur REST intermédiaire (port 8091+)
│   ├── pom.xml
│   └── src/main/
│       ├── resources/application.properties
│       └── java/fr/umontpellier/hai704i/agence/
│           ├── AgenceApplication.java
│           ├── VerificationA4Runner.java
│           ├── domain/                         # Logique métier, marge, modèles & ports
│           ├── client/                         # Client RestClient & DTOs hôtel
│           └── web/                            # Contrôleurs REST (/api/v1/offres, /reservations)
│
└── comparateur/                                # Client final (CLI par défaut + GUI Swing)
    ├── pom.xml
    └── src/main/
        ├── resources/application.properties
        └── java/fr/umontpellier/hai704i/comparateur/
            ├── ComparateurApplication.java
            ├── ComparateurRunner.java          # Mode A7 (--comparateur.mode=a7)
            ├── domain/                         # Agrégation, tri par prix et ports
            ├── client/                         # Client RestClient vers les agences
            ├── cli/                            # Console interactive (A8, par défaut)
            │   └── ConsoleComparateur.java
            └── gui/                            # Interface graphique Swing (Partie F - Bonus)
                ├── GuiRunner.java
                └── SwingUI.java
```

---

## 4. Compilation et Tests

Exécuter dans l'ordre depuis la racine du dépôt :

```powershell
cd hotel       ; .\mvnw.cmd test ; cd ..
cd agence      ; .\mvnw.cmd test ; cd ..
cd comparateur ; .\mvnw.cmd test ; cd ..
```

---

## 5. Configuration et Jeu de Données

- **Hôtels (`hotel/src/main/resources/application.properties`) :**
  - Port par défaut : `8081` (`Hotel du Parc`, `Montpellier`).
  - Offres initialisées automatiquement si la base est vide : offre `1` (Montpellier, 2 pers., `120.0 EUR`), offre `2` (Montpellier, 4 pers., `210.0 EUR`), offre `3` (Paris, 1 pers., `95.0 EUR`).
  - Secret d'agence : `hotel.auth.agency-id=agence1`, `hotel.auth.agency-secret=secret123`.
  - Base H2 (mode fichier) : `jdbc:h2:file:./donnees/hoteldb-${server.port}` (`hotel.persistence=jpa`).  
    *Pour repartir d'une base vide :* arrêter les serveurs hôtel et supprimer le dossier `hotel/donnees/`.
- **Agences (`agence/src/main/resources/application.properties`) :**
  - Port par défaut : `8091` (`Agence Soleil`, marge `1.20`).
  - Liste des hôtels : `agence.hotels[0..2]` (`8081`, `8082`, `8083`).
  - Secret envoyé aux hôtels : `agence.auth.agency-id` et `agence.auth.agency-secret`.
- **Comparateur (`comparateur/src/main/resources/application.properties`) :**
  - Liste des agences : `Agence Soleil` (`http://localhost:8091`) et `Agence-Evasion` (`http://localhost:8092`).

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

### 3. Démarrer le Comparateur CLI (A8 — mode par défaut)
```powershell
# Terminal 5 : Console interactive
cd comparateur ; .\mvnw.cmd spring-boot:run
```
Menu : `1: chercher`, `2: reserver`, `3: consulter une reservation`, `4: quitter` (valeurs par défaut pré-remplies avec `Entrée`).

### 4. (Bonus — Partie F) Démarrer l'Interface Graphique Swing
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
