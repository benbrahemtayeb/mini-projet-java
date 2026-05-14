# 🌱 ThinkGreen – Calculatrice Empreinte Carbone

Application JavaFX + JDBC permettant à un utilisateur de calculer et suivre son empreinte carbone
sur trois catégories : **Transport**, **Alimentation**, **Énergie**.

---

## Prérequis

| Outil | Version minimale |
|---|---|
| Java JDK | 17 |
| Apache Maven | 3.8 |
| MariaDB / MySQL | 10.4+ |

---

## Installation

### 1. Base de données

```sql
-- Dans phpMyAdmin ou la CLI MySQL :
SOURCE chemin/vers/thinkgreen_carbon.sql;   -- crée les tables
SOURCE chemin/vers/data.sql;                -- insère les données d'exemple
```

### 2. Configurer la connexion

Éditer `src/main/java/com/thinkgreen/util/DatabaseConnection.java` :

```java
private static final String DB_URL  = "jdbc:mysql://localhost:3306/thinkgreen_carbon?...";
private static final String DB_USER = "root";
private static final String DB_PASS = "";   // votre mot de passe
```

### 3. Lancer l'application

```bash
cd thinkgreen-carbon
mvn javafx:run
```

### 4. Compte de démonstration

| Champ | Valeur |
|---|---|
| Email | demo@thinkgreen.fr |
| Mot de passe | demo123 |

---

## Architecture

```
com.thinkgreen/
├── App.java                        ← Point d'entrée JavaFX
├── util/
│   ├── DatabaseConnection.java     ← Singleton JDBC
│   ├── Session.java                ← Utilisateur connecté
│   └── SceneManager.java           ← Navigation entre vues
├── model/
│   ├── emission/
│   │   ├── EmissionCategory.java   ← Classe abstraite (POO)
│   │   ├── TransportEmission.java  ← Héritage + polymorphisme
│   │   ├── FoodEmission.java       ← + facteur gaspillage 15%
│   │   └── EnergyEmission.java
│   ├── User.java
│   ├── EmissionFactor.java         ← Factory method toCategory()
│   ├── CarbonReport.java
│   └── ReportItem.java
├── dao/
│   ├── UserDAO.java
│   ├── EmissionFactorDAO.java
│   ├── CarbonReportDAO.java
│   └── ReportItemDAO.java
└── controller/
    ├── LoginController.java
    ├── RegisterController.java
    ├── DashboardController.java    ← BarChart CO2 par catégorie
    ├── NewReportController.java    ← Ajout dynamique d'items
    └── HistoryController.java      ← CRUD rapports
```

## Concepts POO illustrés

- **Abstraction** : `EmissionCategory` impose le contrat `calculateCO2()` et `getEcoTip()`
- **Héritage** : `TransportEmission`, `FoodEmission`, `EnergyEmission`
- **Polymorphisme** : `EmissionFactor.toCategory().calculateCO2(qty)` appelle la bonne logique selon la catégorie
- **Encapsulation** : tous les champs sont privés, accès via getters/setters
- **Factory Method** : `EmissionFactor.toCategory()` retourne la bonne sous-classe

## Remarque sécurité

Les mots de passe sont stockés en clair (suffisant pour un projet académique).
En production, utiliser **BCrypt** : `spring-security-crypto` ou `jBCrypt`.
