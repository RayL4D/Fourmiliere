package fourmiliere.modele;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * L'environnement de la colonie : une grille rectangulaire de cellules,
 * avec le nid au centre.
 *
 * La grille connaît le terrain (bornes, cases accessibles, voisinage) ;
 * elle ne connaît pas les fourmis.
 */
public class Grille {

	private final Cellule[][] cellules; // cellules[x][y]
	private final Position centreNid;

	/**
	 * Grille entièrement en terre. Réservé au modèle et aux tests :
	 * la colonie utilise {@link #generer(Parametres, Random)}.
	 */
	Grille(int largeur, int hauteur, Position centreNid) {
		if (largeur <= 0 || hauteur <= 0) {
			throw new IllegalArgumentException("Dimensions de grille invalides : " + largeur + " x " + hauteur);
		}
		this.cellules = new Cellule[largeur][hauteur];
		for (int x = 0; x < largeur; x++) {
			for (int y = 0; y < hauteur; y++) {
				this.cellules[x][y] = new Cellule(new Position(x, y), NatureCellule.TERRE);
			}
		}
		if (centreNid == null || !this.contient(centreNid)) {
			throw new IllegalArgumentException("Le centre du nid doit être dans la grille : " + centreNid);
		}
		this.centreNid = centreNid;
	}

	/**
	 * Construit l'environnement décrit par les paramètres, en quatre étapes :
	 * 1) une grille entièrement en terre, avec le centre du nid au milieu ;
	 * 2) les cases du nid : un disque de rayon rayonNid autour du centre ;
	 * 3) les rochers : chaque case hors du nid devient un rocher avec une
	 *    probabilité égale à densiteRochers (le nid n'a jamais de rocher) ;
	 * 4) la nourriture : nombreSources tas de quantiteParSource unités, chacun
	 *    sur une case de terre différente tirée au hasard (jamais dans le nid
	 *    ni sur un rocher). S'il y a moins de cases de terre que de tas, chaque
	 *    case de terre reçoit un tas.
	 *
	 * Les cases sont parcourues toujours dans le même ordre : avec la même
	 * graine, on obtient exactement le même terrain.
	 *
	 * @throws IllegalArgumentException si le nid ne tient pas dans la grille
	 */
	static Grille generer(Parametres parametres, Random hasard) {
		int largeur = parametres.getLargeurGrille();
		int hauteur = parametres.getHauteurGrille();
		int rayonNid = parametres.getRayonNid();
		Position centre = new Position(largeur / 2, hauteur / 2);

		verifierQueLeNidTientDansLaGrille(largeur, hauteur, centre, rayonNid);

		// 1) Tout en terre
		Grille grille = new Grille(largeur, hauteur, centre);

		// 2) Le nid
		for (int x = 0; x < largeur; x++) {
			for (int y = 0; y < hauteur; y++) {
				Position position = new Position(x, y);
				if (estDansLeDisque(position, centre, rayonNid)) {
					grille.getCellule(position).setNature(NatureCellule.NID);
				}
			}
		}

		// 3) Les rochers, jamais dans le nid
		double densiteRochers = parametres.getDensiteRochers();
		for (int x = 0; x < largeur; x++) {
			for (int y = 0; y < hauteur; y++) {
				Cellule cellule = grille.getCellule(new Position(x, y));
				if (cellule.getNature() != NatureCellule.NID) {
					double tirage = hasard.nextDouble(); // nombre entre 0 et 1
					if (tirage < densiteRochers) {
						cellule.setNature(NatureCellule.ROCHER);
					}
				}
			}
		}

		// 4) La nourriture, sur des cases de terre toutes différentes
		poserLaNourriture(grille, parametres, hasard);

		return grille;
	}

	/**
	 * On fait la liste des cases de terre (toujours dans le même ordre), puis
	 * on en tire une au hasard pour chaque tas, en la retirant de la liste
	 * pour ne pas poser deux tas au même endroit.
	 */
	private static void poserLaNourriture(Grille grille, Parametres parametres, Random hasard) {
		List<Cellule> casesDeTerre = new ArrayList<Cellule>();
		for (int x = 0; x < grille.getLargeur(); x++) {
			for (int y = 0; y < grille.getHauteur(); y++) {
				Cellule cellule = grille.getCellule(new Position(x, y));
				if (cellule.getNature() == NatureCellule.TERRE) {
					casesDeTerre.add(cellule);
				}
			}
		}
		int nombreTas = Math.min(parametres.getNombreSources(), casesDeTerre.size());
		for (int i = 0; i < nombreTas; i++) {
			Cellule tiree = casesDeTerre.remove(hasard.nextInt(casesDeTerre.size()));
			tiree.ajouterNourriture(parametres.getQuantiteParSource());
		}
	}

	/**
	 * Vrai si la position est dans le disque de centre et de rayon donnés.
	 * On compare les carrés des distances (théorème de Pythagore) pour
	 * éviter la racine carrée : dx² + dy² <= rayon².
	 */
	private static boolean estDansLeDisque(Position position, Position centre, int rayon) {
		int ecartX = position.getX() - centre.getX();
		int ecartY = position.getY() - centre.getY();
		return ecartX * ecartX + ecartY * ecartY <= rayon * rayon;
	}

	/**
	 * Le nid doit tenir entièrement dans la grille : du centre, on doit
	 * pouvoir aller de rayonNid cases dans chaque direction sans sortir.
	 * Cette vérification est faite ici et pas dans Parametres, car elle
	 * dépend de plusieurs paramètres à la fois (largeur, hauteur, rayon) :
	 * on ne peut la faire qu'une fois qu'ils sont tous fixés.
	 */
	private static void verifierQueLeNidTientDansLaGrille(int largeur, int hauteur, Position centre, int rayonNid) {
		boolean tientEnLargeur = centre.getX() - rayonNid >= 0 && centre.getX() + rayonNid < largeur;
		boolean tientEnHauteur = centre.getY() - rayonNid >= 0 && centre.getY() + rayonNid < hauteur;
		if (!tientEnLargeur || !tientEnHauteur) {
			throw new IllegalArgumentException("Le nid de rayon " + rayonNid
					+ " ne tient pas dans une grille de " + largeur + " x " + hauteur);
		}
	}

	public int getLargeur() {
		return this.cellules.length;
	}

	public int getHauteur() {
		return this.cellules[0].length;
	}

	public Position getCentreNid() {
		return this.centreNid;
	}

	/**
	 * Vrai si la position est dans les bornes de la grille.
	 */
	public boolean contient(Position position) {
		return position.getX() >= 0 && position.getX() < this.getLargeur()
				&& position.getY() >= 0 && position.getY() < this.getHauteur();
	}

	/**
	 * @throws IllegalArgumentException si la position est hors de la grille
	 */
	public Cellule getCellule(Position position) {
		if (!this.contient(position)) {
			throw new IllegalArgumentException("Position hors de la grille : " + position);
		}
		return this.cellules[position.getX()][position.getY()];
	}

	/**
	 * Vrai si une fourmi peut aller sur cette position : elle est dans la
	 * grille et sa cellule est praticable.
	 */
	public boolean estAccessible(Position position) {
		return this.contient(position) && this.getCellule(position).estAccessible();
	}

	/**
	 * Les voisines de la position où une fourmi peut aller.
	 */
	public List<Position> voisinesAccessibles(Position position) {
		List<Position> accessibles = new ArrayList<Position>();
		for (Position voisine : position.voisines()) {
			if (this.estAccessible(voisine)) {
				accessibles.add(voisine);
			}
		}
		return accessibles;
	}

	/**
	 * Total des unités de nourriture encore sur le terrain.
	 */
	public int getNourritureRestante() {
		int total = 0;
		for (int x = 0; x < this.getLargeur(); x++) {
			for (int y = 0; y < this.getHauteur(); y++) {
				total = total + this.cellules[x][y].getNourriture();
			}
		}
		return total;
	}
}
