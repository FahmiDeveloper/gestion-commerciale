# Logiciel de Gestion Commerciale (Tunisie)

Application web complète de gestion commerciale (stock, achats, ventes, facturation, paiements, TVA, retenue à la source, rapports) avec **Angular** (frontend), **Spring Boot** (backend) et **PostgreSQL** (base de données).

## Fonctionnalités couvertes (cahier des charges)

- **Stock / Articles** : référence, désignation, code-barres, famille, unité, prix achat HT, prix vente HT/TTC, TVA, quantité, stock minimum, mouvements de stock, ajustement inventaire, alertes stock faible.
- **Clients** : particuliers/professionnels, matricule fiscal, coordonnées, plafond d'encours, fiche mouvement client (documents + paiements + solde).
- **Fournisseurs** : fiche fournisseur (MF, coordonnées, RIB, conditions de règlement).
- **Ventes** : Devis, Bon de Livraison, Facture, Avoir. Conversion Devis → BL/Facture, BL → Facture. Validation avec impact stock (BL/Facture décrémente, Avoir ré-incrémente). Calcul HT/TVA/Timbre/Net à payer, retenue à la source.
- **Achats** : Commande fournisseur, Bon de réception, Facture d'achat. Validation BR/Facture achat incrémente le stock et met à jour le PMP (prix moyen pondéré).
- **Paiements / Trésorerie** : encaissements clients / paiements fournisseurs, modes (espèces, chèque, traite, virement, carte), statut (reçu/remis/encaissé/impayé), retenue à la source.
- **Rapports** : tableau de bord (CA jour/mois/année, marge brute, créances/dettes, alertes stock), déclaration TVA mensuelle (collectée/déductible/à payer/crédit), journal des ventes, journal des achats, recette journalière, certificat de retenue à la source imprimable.
- **Administration** : authentification JWT, rôles (ADMIN, COMMERCIAL, COMPTABLE), paramètres société (MF, RNE, RIB, timbre fiscal, etc.).
- **Impression** : aperçu imprimable (Devis/BL/Facture/Avoir, documents achats, certificat RS, recette/journaux via impression navigateur).

## Structure du projet

```
gestion-commerciale/
  .vscode/                 # Tâches VS Code (DB/backend/frontend), launch, extensions, workspace
  backend/                 # Spring Boot 3 (Java 17), API REST, JPA/Hibernate, JWT
    .mvn/wrapper/          # Maven Wrapper
    mvnw / mvnw.cmd        # Maven Wrapper (Windows/Linux)
  frontend/                # Angular 17 (standalone components), UI responsive
    .vscode/               # Config VS Code Angular
    public/                # manifest/icon
  database/init.sql        # Script SQL d'aide (init)
  setup-database.ps1       # Script PowerShell de création de la base PostgreSQL
  README.md
```

## Prérequis

- **Java 17+** (JDK)
- **Node.js 18+** et npm
- **PostgreSQL 14+**
- Maven est optionnel si vous utilisez le wrapper fourni (`mvnw.cmd`)

## Démarrage rapide (Windows / VS Code)

1. Ouvrir le dossier `gestion-commerciale` dans VS Code.
2. Installer les extensions recommandées (VS Code le proposera).
3. Créer la base PostgreSQL :
   - via script : exécuter `setup-database.ps1` (ou la tâche VS Code **"DB : creer gestion_commerciale"**)
   - ou manuellement :

```sql
CREATE DATABASE gestion_commerciale;
```

4. Configurer les identifiants DB si nécessaire dans `backend/src/main/resources/application.yml` (ou variables d'environnement `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`).

5. Démarrer le backend :

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

6. Installer les dépendances frontend puis démarrer :

```powershell
cd frontend
npm install
npm start
```

7. Ouvrir : `http://localhost:4200`

### Tâches VS Code disponibles

- `DB : creer gestion_commerciale`
- `Backend : demarrer Spring Boot`
- `Frontend : installer dependances`
- `Frontend : demarrer Angular (ng serve)`
- `Tout demarrer (Backend + Frontend)`

## Configuration

### Backend (`backend/src/main/resources/application.yml`)

Valeurs par défaut (surchargeables par variables d'environnement) :

- `DB_URL` (défaut `jdbc:postgresql://localhost:5432/gestion_commerciale`)
- `DB_USERNAME` (défaut `postgres`)
- `DB_PASSWORD` (défaut `postgres`)
- `SERVER_PORT` (défaut `8080`)
- `JWT_SECRET` (à changer en production)

> Les tables sont créées automatiquement au démarrage (`spring.jpa.hibernate.ddl-auto=update`).

### Frontend

- API dev : `frontend/src/environments/environment.ts` (`http://localhost:8080/api`)
- API prod : `frontend/src/environments/environment.prod.ts` (`/api`)

## Compte par défaut

Créé automatiquement au premier démarrage du backend :
- **Utilisateur :** `admin`
- **Mot de passe :** `admin123`

⚠️ Changez ce mot de passe après la première connexion.

## Build production

### Backend
```powershell
cd backend
.\mvnw.cmd clean package
java -jar target/gestion-commerciale-1.0.0.jar
```

### Frontend
```powershell
cd frontend
npm install
npm run build
```

Les fichiers générés sont dans `frontend/dist/frontend/browser/` (ou `frontend/dist/frontend/` selon la config Angular). Ils peuvent être servis par Nginx/Apache, avec un reverse proxy `/api` vers le backend.

## Déploiement (exemple)

- **Option serveur local (LAN)** : PostgreSQL + backend (service) + frontend servi par Nginx sur le poste serveur.
- **Option VPS/cloud** : Nginx (HTTPS) + reverse proxy vers Spring Boot + PostgreSQL avec sauvegardes.
- **Nom de domaine** : configurer un domaine (ex. `gestion-votreentreprise.tn`) pointant vers le serveur et activer HTTPS (Let's Encrypt).

### Sauvegarde PostgreSQL (quotidienne)

```bash
pg_dump -U postgres -d gestion_commerciale > backup_gestion_YYYYMMDD.sql
```

## Notes importantes / personnalisation

- **Timbre fiscal** : valeur par défaut paramétrable dans Paramètres.
- **Retenue à la source** : taux configurable par document/paiement; certificat imprimable dans Rapports > Retenue à la source.
- **Numérotation** : générée automatiquement (DV/BL/FAC/AV/BR/FA/BCF + année + séquence).
- **Stock** : la validation d'un BL/Facture décrémente le stock; une Facture créée depuis un BL ne re-décrémente pas le stock (anti double-mouvement). L'avoir ré-incrémente.
- **Sécurité** : JWT + rôles. Pour la production, changez `JWT_SECRET`, utilisez un mot de passe DB fort, activez HTTPS, et restreignez CORS.
- **Données initiales** : saisie via l'interface (import Excel/CSV peut être ajouté si besoin).

## Rôles

- **ADMIN** : accès complet, gestion utilisateurs, suppressions.
- **COMMERCIAL** : opérations commerciales courantes.
- **COMPTABLE** : consultation/finance/rapports (selon configuration).

(La politique exacte peut être ajustée dans `backend/src/main/java/com/entreprise/gestion/config/SecurityConfig.java`.)
