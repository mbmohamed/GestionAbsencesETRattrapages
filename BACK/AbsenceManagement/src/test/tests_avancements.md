# Rapport d'Avancement QA - Projet AbsenceManagement

**Date:** 28 Novembre 2025

**Auteur:** mohamed Ben Madhi

**Version:** 2.0

**Statut:** 🟢 STABLE

---

## 1. Synthèse Exécutive

Ce rapport détaille l'état d'avancement des tests automatisés pour le backend `AbsenceManagement`. La stratégie de test suit la pyramide des tests avec une forte base unitaire (Services) et une couche d'intégration (Contrôleurs) en cours de développement.

| Métrique | Valeur | Détails |
| :--- | :---: | :--- |
| **Total Tests Exécutés** | **78** | 73 Unitaires + 5 Intégration |
| **Taux de Succès** | **100%** | 0 Échecs, 0 Skipped |
| **Couverture Services** | **100%** | 10/10 Services couverts |
| **Couverture Contrôleurs** | **30%** | 3/10 Contrôleurs couverts |
| **Conformité Java 25** | ✅ | Patch ByteBuddy appliqué |

---

## 2. Organisation par Sprints (Historique)

###  Sprint 1 : Cœur Métier & Services (Unit Testing)
**Objectif :** Valider la logique métier isolée (Service Layer) en utilisant `Mockito` pour isoler les dépendances (Repositories).

*   **Composants Testés :**
    *   `RattrapageService` : Logique complexe de validation et notification.
    *   `EmploiTempsService` : Récupération des données temporelles.
    *   `UserService` : Gestion des inscriptions et rôles.
    *   `SallesDispoService` : Algorithme de recherche de créneaux (Contournement technique Java 25).
    *   `AppUserDetailsService` : Sécurité et chargement utilisateurs.

###  Sprint 2 : Entités & Modèles (Unit Testing)
**Objectif :** Valider les contraintes de données, les constructeurs et les méthodes utilitaires des DTOs et Enums.

*   **Composants Testés :**
    *   **DTOs** : `SeanceDTO`, `AbsenceDTO`, `EtudiantDTO`, `Salle`.
    *   **Enums** : `JourEnum` (Mapping jours anglais/français), `NumSeanceEnum`.

###  Sprint 3 : API & Intégration Web (Integration Testing) - *EN COURS*
**Objectif :** Valider les endpoints REST avec `MockMvc`. Simulation des requêtes HTTP sans démarrer le serveur complet. Utilisation de **Jeux de Données Tunisiens** pour les fixtures.

*   **Composants Testés :**
    *   `StudentController` : CRUD complet Étudiants (GET, PUT).
    *   `EnseignantController` : Listing Enseignants.
    *   `SalleController` : Listing Salles.

---

## 3. Registre Détaillé des Tests (Mapping Test Plan)

Ce tableau fait le lien entre le Plan de Test initial (`PLAN-LAST-VERSION.csv`) et les tests implémentés.

| ID Plan | Composant / Classe | Description du Scénario | Type | Niveau | Outil | Statut |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **TC-UT-FCT-01** | `SallesDispoService` | Validation disponibilité salle (Libre/Occupée) | Fonctionnel | Unitaire | JUnit/Mockito | ✅ |
| **TC-UT-FCT-02** | `RattrapageService` | Création demande rattrapage (Happy Path) | Fonctionnel | Unitaire | JUnit/Mockito | ✅ |
| **TC-UT-FCT-03** | `RattrapageService` | Refus demande rattrapage (Changement statut) | Fonctionnel | Unitaire | JUnit/Mockito | ✅ |
| **TC-UT-FCT-04** | `UserService` | Inscription nouvel utilisateur (Admin/Prof/Etudiant) | Fonctionnel | Unitaire | JUnit/Mockito | ✅ |
| **TC-UT-FCT-05** | `AppUserDetailsService`| Chargement utilisateur par username | Fonctionnel | Unitaire | JUnit/Mockito | ✅ |
| **TC-UT-NF-01** | `SallesDispoService` | Performance recherche créneaux (Algorithme) | Performance | Unitaire | JUnit | ✅ |
| **TC-UT-STR-01** | `SeanceService` | Vérification getters/setters DTOs | Structurel | Unitaire | JUnit | ✅ |
| **TC-INT-API-01** | `StudentController` | `GET /api/admin/students` (Liste complète) | Fonctionnel | Intégration | MockMvc | ✅ |
| **TC-INT-API-02** | `StudentController` | `GET /api/etudiantt/{id}` (Détails Étudiant) | Fonctionnel | Intégration | MockMvc | ✅ |
| **TC-INT-API-03** | `StudentController` | `GET /api/etudiantt/{id}` (Cas 404 Not Found) | Fonctionnel | Intégration | MockMvc | ✅ |
| **TC-INT-API-04** | `StudentController` | `PUT /api/etudiant/{id}` (Mise à jour profil) | Fonctionnel | Intégration | MockMvc | ✅ |
| **TC-INT-API-05** | `StudentController` | `PUT /api/etudiant/{id}` (Validation 400 Bad Request) | Fonctionnel | Intégration | MockMvc | ✅ |
| **TC-INT-API-06** | `EnseignantController`| `GET /api/admin/enseignants` (Liste Profs) | Fonctionnel | Intégration | MockMvc | ✅ |
| **TC-INT-API-07** | `SalleController` | `GET /api/Salles` (Liste Salles) | Fonctionnel | Intégration | MockMvc | ✅ |

*(Légende : TC-UT = Test Case Unit Test, TC-INT = Test Case Integration)*

---

## 4. Prochaines Étapes (Backlog QA)

1.  **Finalisation Sprint 3** :
    *   Intégrer `AbsenceController` (Actuellement désactivé pour config sécu).
    *   Intégrer `RattrapageController`.
2.  **Sprint 4 : Sécurité** :
    *   Réactiver les filtres de sécurité dans les tests d'intégration.
    *   Valider les accès par rôle (Admin vs Prof vs Étudiant).
3.  **Reporting** :
    *   Automatisation de l'envoi des rapports vers Kiwi TCMS (Scripts Python prêts).

---
* le 28/11/2025 par l'équipe projet Test.*