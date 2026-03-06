# Cahier des Charges — SellMate

- **Application**: Android (mobile + tablette)
- **Version**: 1.0 (Draft consolidé)
- **Date**: Mars 2026
- **Statut**: Base de travail produit + technique

## 1. Vision produit

SellMate est une application Android pour une petite équipe de revendeurs (2 à 5 personnes) qui permet de:

- structurer un catalogue d'articles avec un référencement interne fiable;
- piloter un modèle achat/revente (coûts, prix, marges, rotation);
- préparer et publier des annonces sur LeBonCoin, eBay et Vinted;
- collaborer à plusieurs comptes avec rôles.

## 2. Objectifs V1

### 2.1 Objectifs métier

- Réduire le temps de création d'annonce.
- Fiabiliser le suivi des coûts et marges.
- Unifier les pratiques d'équipe (référence, statut, historique).

### 2.2 KPI cibles

- Temps moyen création + export d'un article: < 3 minutes.
- Chargement catalogue (500+ articles): < 2 secondes.
- 100% des articles publiés avec coût d'achat renseigné.

## 3. Périmètre

### 3.1 Inclus en V1 (MVP)

- Catalogue article complet (CRUD + photos + statuts + notes internes).
- Références automatiques par catégorie (`[CODE][NNN]`).
- Gestion achat/revente unitaire et par lot.
- Prix de vente par plateforme + calcul de marge.
- Export annonces via partage Android / copier-coller formaté.
- Authentification locale avec rôles `Admin` et `Vendeur`.
- Recherche, filtres et tri sur catalogue.
- Tableaux de bord financiers de base.

### 3.2 Hors V1 (V2+)

- Synchronisation cloud temps réel multi-appareil.
- Connexion API native complète à chaque marketplace (si API publique disponible).
- Automatisations avancées de republication.
- Analytics avancées (cohortes, prévisions).

## 4. Exigences fonctionnelles

### 4.1 Catalogue

- **FR-CAT-001**: L'utilisateur peut créer un article avec titre, description, catégorie, état, photos, notes internes.
- **FR-CAT-002**: Une référence unique est générée automatiquement au format `[CODE_CATEGORIE][NNN]` (ex: `LIV001`).
- **FR-CAT-003**: La référence article est non modifiable après création.
- **FR-CAT-004**: Les catégories (code + libellé) sont paramétrables par `Admin` (ajout/modification/suppression sous contraintes d'usage).
- **FR-CAT-005**: Les statuts supportés sont `EN_STOCK`, `PUBLIE`, `VENDU`, `ARCHIVE`.
- **FR-CAT-006**: Un article `VENDU` ne peut pas être supprimé; il peut être archivé.

### 4.2 Achat/Revente

- **FR-FIN-001**: Le prix d'achat est obligatoire pour tout article publiable.
- **FR-FIN-002**: L'utilisateur peut créer un lot (quantité + coût total).
- **FR-FIN-003**: Le coût lot est répartissable automatiquement (égalitaire) ou manuellement par article.
- **FR-FIN-004**: Le prix de vente est définissable par plateforme (`LeBonCoin`, `eBay`, `Vinted`).
- **FR-FIN-005**: La marge brute et le pourcentage de marge sont calculés automatiquement.
- **FR-FIN-006**: Le dashboard affiche investi, ventes, bénéfice net estimé, taux de rotation.

### 4.3 Export plateformes

- **FR-EXP-001**: Export unitaire ou multiple d'articles.
- **FR-EXP-002**: Sélection d'une ou plusieurs plateformes cible.
- **FR-EXP-003**: Génération d'un payload formaté (titre, description, prix, photos) avec adaptation par plateforme.
- **FR-EXP-004**: Publication via Intent Android (partage) et copie formatée.
- **FR-EXP-005**: Historique de publication par article (date, plateforme, prix, statut tentative).
- **FR-EXP-006**: Re-publication possible depuis l'historique.

### 4.4 Multi-utilisateurs & droits

- **FR-AUTH-001**: Connexion par email + mot de passe.
- **FR-AUTH-002**: Rôle `Admin`: accès complet (catalogue, finances, paramètres, utilisateurs).
- **FR-AUTH-003**: Rôle `Vendeur`: création/édition article, export, consultation dashboard selon permissions.
- **FR-AUTH-004**: Les données sensibles (coûts/marges) sont restreintes au rôle `Admin`.

### 4.5 Recherche & filtres

- **FR-SRH-001**: Recherche plein texte par référence, titre, catégorie, statut.
- **FR-SRH-002**: Filtres combinables: catégorie, statut, plateforme publiée, plage de prix.
- **FR-SRH-003**: Tris: date d'ajout, prix, marge, statut.

## 5. Règles métier

- **BR-001 (Référence unique)**: une référence interne unique par article.
- **BR-002 (Lot)**: un lot contient N articles, chaque article conserve une référence propre.
- **BR-003 (Coût obligatoire)**: publication interdite sans prix d'achat.
- **BR-004 (Photos export)**: minimum 1 photo pour autoriser l'export.
- **BR-005 (Suppression)**: article `VENDU` non supprimable.

### Arbitrage V1 sur la règle photo

Le draft contient une ambiguïté ("minimum 5 photos par article" et "minimum 1 photo pour export").  
Pour V1, la règle exécutable retenue est:

- création article: 0+ photo autorisée;
- export: au moins 1 photo obligatoire;
- objectif qualité recommandé: 5 photos par article.

## 6. Exigences non fonctionnelles

- **NFR-001 (Plateforme)**: Android 10+ (API 29+).
- **NFR-002 (Offline-first)**: application utilisable sans réseau sur base locale Room.
- **NFR-003 (Performance)**: catalogue 500+ articles chargé en moins de 2 secondes sur terminal cible.
- **NFR-004 (Sécurité)**: mots de passe hashés; contrôle d'accès par rôle; séparation données sensibles.
- **NFR-005 (Photo)**: compression automatique avant stockage.
- **NFR-006 (UX)**: support tablette adaptatif (responsive Compose).

## 7. Modèle de données (niveau conceptuel)

- `User` (id, email, passwordHash, role, actif)
- `Category` (id, code, label, actif)
- `Article` (id, reference, title, description, condition, categoryId, purchasePrice, status, notes, createdBy, createdAt, updatedAt)
- `Photo` (id, articleId, uri, order, compressedSize)
- `Lot` (id, label, totalCost, quantity, allocationMode, createdAt)
- `LotAllocation` (id, lotId, articleId, allocatedCost)
- `ListingPrice` (id, articleId, platform, price)
- `Publication` (id, articleId, platform, publishedPrice, payloadSnapshot, publishedAt, resultStatus)

## 8. Parcours écrans V1

- Connexion
- Tableau de bord
- Catalogue (liste + recherche + filtres)
- Fiche article
- Créer/éditer article
- Gestion lots
- Export + prévisualisation
- Statistiques
- Paramètres (catégories, utilisateurs)

## 9. Contraintes techniques

- UI: Jetpack Compose.
- Persistance: Room (SQLite).
- Architecture recommandée: `UI -> ViewModel -> Repository -> Room`.
- Tâches asynchrones export/photo: coroutines + WorkManager (si opérations longues).
- Partage externe: Intent Android + formats spécifiques par plateforme.

## 10. Critères d'acceptation (extraits)

- **CA-001**: À la création d'un article en catégorie `LIV`, la référence suit la séquence `LIVNNN` sans doublon.
- **CA-002**: Un utilisateur `Vendeur` ne voit pas les marges/coûts.
- **CA-003**: Un article sans photo ne peut pas être exporté.
- **CA-004**: Un article `VENDU` ne peut pas être supprimé depuis l'UI.
- **CA-005**: Le format export diffère selon la plateforme cible.

## 11. Livrables

- APK Android installable.
- Code source.
- Base initiale avec catégories préconfigurées.
- Documentation utilisateur (guide rapide + FAQ).
- Document de recette (checklist des critères d'acceptation).

## 12. Plan de livraison recommandé

- **Sprint 1**: Auth, catégories, CRUD article, référence auto.
- **Sprint 2**: Lots, coûts, marges, dashboard financier.
- **Sprint 3**: Export multi-plateforme + historique publication.
- **Sprint 4**: Durcissement sécurité, performance, recette, packaging APK.
