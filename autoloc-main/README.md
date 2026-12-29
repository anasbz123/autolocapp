# AutoLoc

Implémentation des ateliers fournis : entités et associations JPA, affectation/désaffectation, DTO avec MapStruct, 18 recherches par Keywords et 4 requêtes JPQL. Java 17, Spring Boot 4.1.1, Maven et MySQL.

## Démarrer

Configurer un JDK 17 ou supérieur dans IntelliJ (Project SDK et Maven Runner). Réimporter le projet Maven et activer le traitement des annotations pour Lombok et MapStruct.

Depuis PowerShell, avec JAVA_HOME pointant vers le JDK installé :

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

L'API écoute sur http://localhost:8080. Le profil normal utilise la base MySQL `autoloc_db`, avec utilisateur `root` et mot de passe vide par défaut. Les variables `DB_URL`, `DB_USERNAME` et `DB_PASSWORD` permettent de personnaliser la connexion.

## Essayer les ateliers avec les données de démonstration

Démarrer MySQL, puis :

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Le profil `demo` utilise une **base séparée** nommée `autoloc_demo` (personnalisable par `DEMO_DB_URL`). Sur une base sans agence, il ajoute deux agences, quatre véhicules, un client, un employé, un équipement, une réservation et une maintenance. Les identifiants utiles sont affichés dans les logs. Les données existantes ne sont pas réinitialisées au redémarrage.

Importer `docs/AutoLoc.postman_collection.json` dans Postman. Ajuster les identifiants de la collection selon les logs si la base n'est pas neuve. Exécuter les dossiers dans l'ordre : DTO, Affectation, Keywords, JPQL. Les requêtes de mutation modifient uniquement les objets visés ; la collection peut être rejouée.

Les données de dates sont fixes, en juin 2026, afin de rendre les filtres reproductibles.

## DTO

- `POST /api/clients` : nom et prénom obligatoires, email et téléphone facultatifs. Retour 201 avec en-tête Location.
- `GET /api/clients/{id}` : identifiant, nom, prénom et téléphone ; email non exposé.
- `GET /api/reservations` : toutes les réservations avec nom/prénom du client et marque/modèle/immatriculation du véhicule.
- `GET /api/reservations/client/{idClient}` : mêmes DTO, filtrés par client.

Exemple de création minimale :

```json
{"nom": "Ben Ali", "prenom": "Amine"}
```

La date d'inscription est renseignée par le service. Le permis reste nullable à l'inscription, puisque le DTO demandé ne le contient pas ; il devra être renseigné avant une location dans un futur workflow métier. Les chaînes optionnelles vides sont normalisées en null. L'email reste unique lorsqu'il est fourni.

Les mappers Client et Reservation sont générés par MapStruct. Les API ne renvoient pas d'entités JPA directement. Le mapping des collections LAZY s'effectue dans les transactions des services, avec `open-in-view=false`.

## Affectation et désaffectation

- `DELETE /api/employes/{id}/agence` : désaffecter un employé.
- `PUT /api/employes/{id}/agence/{idAgence}` : affecter un employé déjà désaffecté.
- `PUT /api/vehicules/{id}/agence/{idAgence}` : rattacher un véhicule à une agence.
- `PUT /api/vehicules/{id}/equipements/{idEquipement}` : installer un équipement.
- `DELETE /api/vehicules/{id}/equipements/{idEquipement}` : retirer un équipement.

Les cinq signatures de l'énoncé restent dans RHservice. Les repositories sont injectés par constructeur. Chaque opération est transactionnelle et synchronise les deux côtés de l'association. Une affectation d'employé déjà rattaché retourne 409 ; il faut d'abord le désaffecter. Installer deux fois le même équipement ne crée pas de doublon.

## Keywords

Toutes les routes suivantes sont des GET préfixés par `/api/recherches`. Elles appellent exclusivement des méthodes dérivées Spring Data JPA ; aucune requête JPQL ou SQL native n'est utilisée pour ces scénarios.

- 01 Marque : `/vehicules/marque?marque=Toyota`
- 02 Catégorie : `/vehicules/categorie?categorie=SUV`
- 03 Disponibles : `/vehicules/disponibles`
- 04 Ville : `/agences/ville?ville=Tunis`
- 05 Marque contient : `/vehicules/marque-contient?texte=oy`
- 06 Modèle commence : `/vehicules/modele-commence?texte=Cor`
- 07 Nom agence termine : `/agences/nom-termine?texte=Tunis`
- 08 Tarif supérieur à 100 : `/vehicules/tarif-superieur`
- 09 Tarif inférieur à 50 : `/vehicules/tarif-inferieur`
- 10 Tarif minimum 80 : `/vehicules/tarif-minimum`
- 11 Marque disponible : `/vehicules/marque-disponible?marque=Toyota`
- 12 SUV ou berline : `/vehicules/suv-ou-berline`
- 13 Marque tarif inférieur à 100 : `/vehicules/marque-tarif-inferieur?marque=Renault`
- 14 Réservations début après : `/reservations/debut-apres?date=2026-06-01`
- 15 Réservations fin avant : `/reservations/fin-avant?date=2026-06-30`
- 16 Maintenances fin entre : `/maintenances/fin-entre?debut=2026-06-01&fin=2026-06-30`
- 17 Disponibles tarif croissant : `/vehicules/disponibles-tarif-croissant`
- 18 Tarif décroissant : `/vehicules/tarif-decroissant`

Les seuils 100, 50 et 80 sont les valeurs par défaut de l'énoncé ; ils peuvent être remplacés avec `?tarif=...`. Les comparaisons supérieur/inférieur et après/avant sont strictes ; BETWEEN inclut les deux bornes. Les dates sont au format AAAA-MM-JJ. Les catégories utilisent CITADINE, BERLINE, SUV ou UTILITAIRE.

## JPQL

- `GET /api/jpql/agences/{id}/vehicules`
- `GET /api/jpql/clients/{id}/reservations`
- `GET /api/jpql/statistiques/vehicules-par-agence`
- `GET /api/jpql/statistiques/reservations-par-client`

Les quatre méthodes et leurs signatures sont dans VehiculeRepository et ReservationRepository. Les agrégations retournent `List<Object[]>` dans les repositories, converties en `{id, nombre}` pour l'API. Les jointures externes incluent les agences/clients dont le compteur vaut zéro. Les filtres JPQL retournent une liste vide sans résultat.

## Erreurs HTTP

- 400 : données obligatoires manquantes, email invalide, JSON/paramètre mal formé ou intervalle de dates inversé.
- 404 : client ou ressource à affecter introuvable.
- 409 : employé déjà affecté, email dupliqué ou autre contrainte d'intégrité.

Les erreurs utilisent ProblemDetail et ne divulguent pas de SQL.

## Tests

`mvnw.cmd test` utilise exclusivement une base H2 en mémoire, en mode MySQL, avec un schéma jetable. Les tests n'accèdent pas à MySQL.

Les tests couvrent les limites de tarifs et dates des 18 recherches, les quatre requêtes JPQL (y compris les compteurs à zéro), les DTO et leur validation HTTP, les cinq affectations, la persistance des décimales et dates de paiement, la suppression en cascade et les données de démonstration. Les tests HTTP s'exécutent sans transaction englobante pour détecter les problèmes de chargement LAZY après fermeture des services.

## Base MySQL déjà existante

Le code corrige les IDs en Long, les montants en BigDecimal à deux décimales, la date de paiement manquante, les enums stockées en texte et les contraintes trop restrictives.

`ddl-auto=update` ne garantit pas la suppression des anciens index uniques ni la conversion des valeurs ordinales d'enums existantes. Pour essayer immédiatement cette version, utiliser la base séparée du profil demo. Pour conserver une ancienne base, prévoir une migration adaptée à son schéma réel : IDs et clés étrangères en BIGINT ; email/téléphone/permis client et agence employé nullables ; suppression des unicités de nom/prénom/date d'inscription client et ville agence ; conversion des enums numériques en leurs libellés ; ajout/remplissage de date_paiement ; montants DECIMAL(10,2). Ne pas supprimer les données pour contourner ces ajustements.

Le nom historique de table `Paiment` est conservé pour éviter de créer une seconde table sans migration.

## Périmètre

Cette livraison couvre les documents d'ateliers fournis. Les fonctionnalités générales évoquées pour les séances ultérieures (tarification Strategy, workflow complet de réservation/contrat, Scheduler, AOP et SonarQube) ne sont pas implémentées ici. La collection Postman sert de support d'essai des API ; Swagger n'est pas requis pour ces ateliers.

