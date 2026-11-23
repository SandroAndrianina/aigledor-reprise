# RH — Étape 1 : inventaire de l'existant

Légende : ✅ vérifié (vu dans DBeaver ou dans le `ls`) · 🔶 hypothèse (à vérifier)

## Objectif du devoir
Module de gestion RH avec le framework APJ, un minimum de nouveau code.
- Deux types de données travailleur : **personnelles** et **professionnelles**
- Événements : **embauche, débauche, renvoi** + **changement de poste** (ajout perso)
- **Historique** de tout
- Évaluation : le prof ajoute une fonctionnalité, à faire en 15–20 min **sans IA**

## Ce qui existe en base (PostgreSQL, DBeaver)
| Élément | Type | État |
|---|---|---|
| `paie_info_personnel` | table | ✅ table RH principale (probable) |
| `personnel` | table | ✅ existe, rôle à vérifier |
| `poste` | table | ✅ existe (utile pour « changement de poste ») |
| `fiche_poste` | table | ✅ existe |
| `type_contrat` | table | ✅ existe |
| `utilisateur_personnel` | table | ✅ existe |
| `historique`, `histoinsert` | tables | ✅ historique technique (APJ) |
| `paie_info_embauche` | **vue** | ✅ c'est une vue, pas une table |
| `dernier_debauche_by_employe` | **vue** | ✅ c'est une vue, pas une table |

Conclusions :
- ✅ Pas de table dédiée embauche/débauche : ces données viennent d'ailleurs.
- 🔶 Elles sont dans des colonnes de `paie_info_personnel` ou dans des lignes liées (à confirmer avec `pg_get_viewdef`).
- 🔶 Aucune table d'historique de carrière (promotions) vue : à créer probablement.

## Ce qui existe en code
Backend : `socobis-ejb/src/java/paie/employe/`
Web : `socobis-war/web/pages/paie/employe/`

| Couche | Fichier | État |
|---|---|---|
| Classe | `PaieInfoPersonnel.java` | 🔶 modèle de la table principale |
| Classe de lecture (vue) | `PaieInfoPersonnelLib.java` | 🔶 pattern `...Lib` |
| Événements ? | `DecDecision.java`, `DecDecisionType.java` | 🔶 d'après le nom seulement |
| Contrat / avenant | `EmployeContratTravail.java`, `EmployeAvenant.java` | 🔶 d'après le nom |
| Sanctions | dossier `sanction/` | 🔶 |
| Saisie | `infopersonnel-saisie.jsp` | 🔶 |
| Liste | `infopersonnel-liste.jsp` | 🔶 |
| Fiche | `personnel-fiche.jsp` | 🔶 |
| Validation | `personnelnonvalide-*.jsp` | 🔶 |

## À faire pour clore l'étape 1
- [ ] Colonnes de `paie_info_personnel` (quelles colonnes = personnel / professionnel ?)
- [ ] Définition de `paie_info_embauche`
- [ ] Définition de `dernier_debauche_by_employe`
- [ ] Zip `hr-slice.zip` pour lecture des classes et pages

## Règle pour l'examen
Chaque fichier lu avec les 4 questions : rôle, entrée, sortie, suite.
Le code final, c'est toi qui l'écris (IA = tuteur seulement).