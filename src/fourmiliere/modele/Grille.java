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
	 * Construit l'environnement décrit par les paramètres, avec le nid au
	 * centre de la grille.
	 *
	 * Bouchon provisoire (étape 3, T1) : tout est en terre.
	 * T2 ajoute les cases du nid et les rochers.
	 */
	static Grille generer(Parametres parametres, Random hasard) {
		int largeur = parametres.getLargeurGrille();
		int hauteur = parametres.getHauteurGrille();
		Position centre = new Position(largeur / 2, hauteur / 2);
		return new Grille(largeur, hauteur, centre);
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
}
