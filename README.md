# Fourmiliere

Simulation d'une fourmilière — projet POO Java (A. Plantec).

## Lancer
- Démo (vue texte) : `src/fourmiliere/controle/Main.java` → Run As > Java Application.
  Elle suit une colonie fondée par une reine (durée de vie réduite à 90 jours,
  graine 42) jusqu'à sa disparition, avec un bilan tous les 30 jours.
- Démo graphique (étape 3) : `src/fourmiliere/controle/MainGraphique.java` → Run As > Java Application.
  Il faut le projet **Nicellipse** dans le workspace Eclipse (sous le nom `Nicellipse`, déjà
  référencé dans `.classpath`).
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

## Vue graphique et contrôle (étape 3, T4)

**`VueGrille` (paquetage `vue`).** Elle ne fait que lire le modèle : `getGrille()`, `getFourmis()`,
`getRecensement()`, `getJour()`, `getPas()`. Elle ne le modifie jamais et n'appelle jamais `avancerPas()`.
- Le terrain : un `NiRectangle` par case, colorié selon `NatureCellule` (nid marron, terre beige, rocher gris).
- Les adultes : un `NiEllipse` par fourmi, dont la couleur et la taille sont lues dans une `EnumMap<TypeRole, Apparence>`
  (reine rouge et grande, ouvrière noire, soldat bleu, sexué jaune). Il n'y a pas de `switch` : pour une nouvelle catégorie,
  il suffit d'ajouter une ligne à la table.
- Les ellipses sont retrouvées par l'identifiant de la fourmi. À chaque rafraîchissement, la vue crée l'ellipse des nouveaux
  adultes, déplace les autres et retire celle des fourmis mortes.
- Le couvain reste au nid : il est résumé par un compteur posé sur le nid.
- Un panneau latéral affiche le jour, le pas, les effectifs par stade et par catégorie, et la légende.

**Mise à jour.** La vue est rafraîchie par interrogation (*polling*), comme le propose l'énoncé (§ 8.4).
Pour le bilan de la console, la vue texte reste un `EcouteurColonie`. Les deux vues observent la même colonie.

**`MainGraphique` (paquetage `controle`).** Le contrôleur crée la colonie et les deux vues. Un `javax.swing.Timer`
(une image toutes les 40 ms) appelle `avancerPas()`, puis `vueGrille.rafraichir()`. On trouve aussi :
- un bouton Pause / Reprendre ;
- un curseur de vitesse, de 1 à 100 pas par image (100 pas = 1 jour) ;
- le bilan de `VueTexte` dans la console tous les 30 jours.

La démo commence avec une reine, 20 ouvrières, 5 soldats et 10 œufs (graine 42). Il s'agit d'une installation initiale,
pas de naissances.

**Tests.** Le modèle reste testé sans interface. `VueGrilleTest` construit la vue en mode sans écran (headless),
sans ouvrir de fenêtre. Il vérifie : une ellipse par adulte et aucune pour le couvain, la couleur des cases,
le fait que la vue ne modifie pas le modèle, et la disparition de l'ellipse d'une fourmi morte.
Si besoin, ajouter `-Djava.awt.headless=true` aux arguments de la VM de la configuration JUnit.

## Extension choisie : la nourriture (étape 4)

**Pourquoi.** En plus du socle (étapes 1 à 3), le sujet demande au moins un mécanisme significatif.
Nous avons choisi la recherche de nourriture :
- elle ajoute la troisième dimension du sujet, **l'activité**, séparée du stade et de la catégorie :
  une ouvrière adulte **explore**, puis **rapporte** ce qu'elle a trouvé ;
- elle réutilise le patron Stratégie de l'étape 3 : explorer et rentrer sont deux nouvelles
  `StrategieDeplacement`, sans modifier `Fourmi` ;
- le comportement se voit (tas, ouvrières chargées, stock) et se teste ;
- les phéromones pourraient s'y ajouter plus tard par une stratégie de plus.

**Règles.**
1. À la génération du terrain, `nombreSources` tas de `quantiteParSource` unités sont posés sur des cases
   de terre différentes, tirées au hasard (jamais dans le nid ni sur un rocher).
2. **Exploration** (`DeplacementExploration`) : si l'ouvrière voit de la nourriture (à 3 cases au plus), elle s'en
   approche. Sinon, elle se dirige en ligne droite vers une **destination tirée au hasard** sur la grille (une par
   sortie), avec un pas au hasard 3 fois sur 10. Une première version se contentait de « s'éloigner du nid » : sur
   une grille, les ouvrières partaient alors en croix, le long des axes, et n'allaient jamais dans les coins.
3. **Collecte** : sur une case de nourriture, elle prend au plus `chargeOuvriere` unités et passe en activité **retour**.
   Si elle n'a rien trouvé au bout de `pasExploration` pas, elle rentre **bredouille**, puis repart vers
   une autre destination : une ouvrière ne s'égare pas indéfiniment loin du nid.
4. **Retour** (`RetourAuNid`) : elle va sur la voisine la plus proche du centre du nid ; si un rocher la bloque,
   elle fait un pas de côté au hasard, ce qui lui fait contourner l'obstacle.
5. **Dépôt** : sur une case du nid, elle dépose sa charge (s'il y en a une) dans le stock de la colonie et repart explorer.
6. Reine, soldats et sexués ne changent pas.

**Conception.**
- `Activite` (patron État) : `Exploration` (qui compte ses pas) et `Retour` (qui garde sa charge, 0 si bredouille).
  Chaque sortie a sa propre `DeplacementExploration`, qui garde sa destination. Chaque `Ouvriere` garde son activité
  et lui délègue son déplacement et ce qui se passe après chaque pas ; l'activité rend l'activité suivante.
- `Role.apresDeplacement()` est appelé par `Adulte.seDeplacer` après chaque pas. Il ne fait rien pour les autres catégories.
- `TypeActivite` (EXPLORATION, RETOUR) sert aux vues, via `Fourmi.getTypeActivite()`.
- La nourriture est dans `Cellule` ; le stock dans `Colonie`. Seul le modèle peut les modifier (visibilité paquetage).

| Paramètre | Valeur par défaut | Origine |
|---|---|---|
| Nombre de tas de nourriture | 20 | choix de l'équipe |
| Unités par tas | 50 | choix de l'équipe |
| Unités portées par une ouvrière | 1 | choix de l'équipe |
| Pas d'exploration avant de rentrer bredouille | 100 (assez pour atteindre les coins) | choix de l'équipe |

**Vues.** Dans `VueGrille`, une case de nourriture est verte, de plus en plus pâle quand le tas s'épuise, et redevient
de la terre quand il est vide. Une ouvrière qui rentre au nid est verte foncée. Le panneau affiche le stock du nid
et la nourriture restante. Le bilan de `VueTexte` donne les mêmes chiffres.

**Tests.** `RessourcesTest` (pose des tas, prélèvement, stock, paramètres), `ActivitesTest` (collecte, retour, dépôt,
même objet `Fourmi`), `DeplacementsNourritureTest` (règles d'exploration et de retour sur des grilles faites à la main).

## Simplifications
- La nourriture rapportée s'accumule : la ponte et la survie ne dépendent pas encore des réserves.
- Une ouvrière voit la nourriture à 3 cases, sans mémoire du chemin ; pas encore de phéromones.
- Pas de mort anticipée ; seul l'âge adulte compte pour la durée de vie.
- Les durées de vie sont comptées à partir du passage à l'âge adulte (autorisé par l'énoncé).
