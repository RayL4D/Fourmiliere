# Fourmiliere

Simulation d'une fourmilière — projet POO Java (A. Plantec).

## Lancer
- Démo (vue texte) : `src/fourmiliere/controle/Main.java` → Run As > Java Application.
  Elle suit une colonie fondée par une reine (durée de vie réduite à 90 jours,
  graine 42) jusqu'à sa disparition, avec un bilan tous les 30 jours.
- Tests : clic droit sur `test` → Run As > JUnit Test (JUnit 5).
  Ils ne demandent aucune interface graphique.

## Organisation
- `fourmiliere.modele` : colonie, fourmis, stades, catégories, paramètres, grille (aucun affichage)
- `fourmiliere.vue` : vues (texte, puis graphique Nicellipse)
- `fourmiliere.controle` : initialisation et pilotage de la simulation

## Règles de simulation (étape 2)

**Temps.** Le vieillissement se compte en jours. `Colonie.avancer()` fait passer une journée
(à l'étape 3, `avancerPas()` l'appelle tous les `pasParJour` pas) :
1. chaque fourmi présente au début de la journée vieillit d'un jour, puis son stade agit ;
   les oeufs pondus ce jour-là ne vieillissent qu'à partir du lendemain ;
2. les fourmis mortes sont retirées en fin de journée.

**Développement.** Oeuf → Larve → Nymphe → Adulte, après un nombre de jours passé dans
chaque stade. La fourmi reste le même objet Java : seul son objet `Stade` est remplacé
(patron État).

**Catégorie.** Attribuée au passage nymphe → adulte par un tirage au sort pondéré par les
proportions. Une jeune colonie (moins de `seuilAdultesPourSexues` adultes) ne produit pas
de sexués, sauf si c'est la seule catégorie possible.

**Ponte.** Chaque jour, la reine vivante pond `oeufsParJour` oeufs.

**Mort.** Un adulte meurt quand le nombre de jours passés à l'âge adulte atteint la durée
de vie de sa catégorie. Les stades immatures ne meurent pas de vieillesse.

**Évènements.** La colonie prévient ses écouteurs (`EcouteurColonie`) des naissances,
changements de stade et décès ; `VueTexte` les compte pour son bilan périodique.

## Paramètres (classe `Parametres`)

Toutes les valeurs sont modifiables sans toucher aux traitements ; les valeurs incohérentes
(durée nulle ou négative, proportion négative…) sont refusées.

| Paramètre | Valeur par défaut | Origine |
|---|---|---|
| Durée oeuf / larve / nymphe | 3 / 10 / 17 jours | énoncé |
| Durée de vie adulte : reine / ouvrière / soldat / sexué | 15 ans / 365 j / 180 j / 14 j | choix de l'équipe |
| Oeufs pondus par jour | 2 | choix de l'équipe |
| Proportions reine / ouvrière / soldat / sexué | 0 / 0,80 / 0,15 / 0,05 | choix de l'équipe |
| Seuil d'adultes pour produire des sexués | 50 | choix de l'équipe |

Le générateur aléatoire est donné à la colonie (`new Colonie(parametres, new Random(42))`) :
avec une graine fixe, une simulation est reproductible.

## Environnement et déplacements (étape 3)

**Grille.** L'environnement est une `Grille` de cellules (NID, TERRE ou ROCHER ; un rocher est
inaccessible). Le nid est au centre. La grille gère le terrain ; elle ne connaît pas les fourmis :
chaque fourmi connaît sa `Position`.

**Deux échelles de temps.** `Colonie.avancerPas()` fait un pas de déplacement : chaque fourmi se
déplace selon son stade, d'au plus une case. Tous les `pasParJour` pas, une journée passe
(`avancer()`). Le couvain reste au nid.

| Paramètre | Valeur par défaut | Origine |
|---|---|---|
| Taille de la grille | 100 x 100 cases | choix de l'équipe |
| Taille d'une case | 4 m (soit environ 200 m autour du nid) | énoncé : ~200 m |
| Rayon du nid | 3 cases | choix de l'équipe |
| Densité de rochers | 5 % des cases hors du nid | choix de l'équipe |
| Pas de déplacement par jour | 100 (un pas ≈ 15 min) | choix de l'équipe |

## Simplifications
- Pas encore d'alimentation : la ponte et la survie ne dépendent pas des réserves.
- Pas de mort anticipée ; seul l'âge adulte compte pour la durée de vie.
- Les durées de vie sont comptées à partir du passage à l'âge adulte (autorisé par l'énoncé).
