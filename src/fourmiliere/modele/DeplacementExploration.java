package fourmiliere.modele;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Règle de déplacement d'une ouvrière qui cherche de la nourriture :
 * 1) si elle voit de la nourriture (à RAYON_PERCEPTION cases au plus), elle
 *    va sur la voisine qui la rapproche le plus du tas le plus proche ;
 * 2) sinon, elle se dirige en ligne droite vers sa destination : une case
 *    de la grille tirée au hasard au premier pas (et à nouveau quand elle
 *    l'atteint). Dans PREFERENCE_DESTINATION des cas, parmi les voisines qui
 *    la rapprochent de sa destination, elle prend la plus proche du segment
 *    « point de départ → destination » ; sinon une voisine au hasard.
 *
 * La destination fait partir chaque ouvrière dans sa propre direction, y
 * compris vers les coins. (Une première version se contentait de « s'éloigner
 * du nid » : sur une grille, les ouvrières partaient alors en croix, le long
 * des axes.) Le hasard lui fait contourner les rochers et couvrir plus de terrain.
 *
 * Cette stratégie garde sa destination : chaque sortie d'une ouvrière a sa
 * propre instance (voir Exploration). Si elle est encerclée (aucune voisine
 * accessible), elle reste sur place.
 */
public class DeplacementExploration implements StrategieDeplacement {

	/** Probabilité d'aller vers la destination plutôt qu'au hasard. */
	public static final double PREFERENCE_DESTINATION = 0.7;

	/** Distance (en cases) à laquelle une ouvrière voit la nourriture. */
	public static final int RAYON_PERCEPTION = 3;

	private Position depart; // d'où elle est partie vers sa destination
	private Position destination; // null tant qu'elle n'est pas tirée

	public DeplacementExploration() {
		this.depart = null;
		this.destination = null;
	}

	/**
	 * Départ et destination imposés (pour les tests).
	 */
	DeplacementExploration(Position depart, Position destination) {
		this.depart = depart;
		this.destination = destination;
	}

	@Override
	public Position prochainePosition(Position actuelle, Grille grille, Random hasard) {
		List<Position> voisines = grille.voisinesAccessibles(actuelle);
		if (voisines.isEmpty()) {
			return actuelle;
		}

		// 1) De la nourriture en vue : elle s'en approche
		Position nourriture = nourritureLaPlusProche(actuelle, grille);
		if (nourriture != null) {
			return versLaCible(voisines, nourriture, hasard);
		}

		// 2) Sinon, vers sa destination (une nouvelle si elle y est)
		if (this.destination == null || this.destination.equals(actuelle)) {
			this.depart = actuelle;
			this.destination = new Position(hasard.nextInt(grille.getLargeur()), hasard.nextInt(grille.getHauteur()));
		}
		if (hasard.nextDouble() < PREFERENCE_DESTINATION) {
			Position suivante = this.leLongDuSegment(actuelle, voisines, hasard);
			if (suivante != null) {
				return suivante;
			}
		}
		return voisines.get(hasard.nextInt(voisines.size()));
	}

	/**
	 * Parmi les voisines qui rapprochent de la destination, celle qui s'écarte
	 * le moins du segment départ → destination (tirée au hasard en cas
	 * d'égalité). C'est ainsi qu'on trace une ligne droite sur une grille :
	 * sans cela, la fourmi irait d'abord en diagonale, puis tout droit.
	 * Rend null si aucune voisine ne la rapproche (un rocher la bloque).
	 */
	private Position leLongDuSegment(Position actuelle, List<Position> voisines, Random hasard) {
		int ecartMin = Integer.MAX_VALUE;
		List<Position> meilleures = new ArrayList<Position>();
		for (Position voisine : voisines) {
			if (distanceAuCarre(voisine, this.destination) < distanceAuCarre(actuelle, this.destination)) {
				int ecart = this.ecartAuSegment(voisine);
				if (ecart < ecartMin) {
					ecartMin = ecart;
					meilleures.clear();
				}
				if (ecart == ecartMin) {
					meilleures.add(voisine);
				}
			}
		}
		if (meilleures.isEmpty()) {
			return null;
		}
		return meilleures.get(hasard.nextInt(meilleures.size()));
	}

	/**
	 * Écart de la position à la droite départ → destination, à un facteur
	 * près (produit vectoriel) : 0 si elle est exactement dessus.
	 */
	private int ecartAuSegment(Position position) {
		int segmentX = this.destination.getX() - this.depart.getX();
		int segmentY = this.destination.getY() - this.depart.getY();
		int versPositionX = position.getX() - this.depart.getX();
		int versPositionY = position.getY() - this.depart.getY();
		return Math.abs(segmentX * versPositionY - segmentY * versPositionX);
	}

	/**
	 * La case de nourriture la plus proche à moins de RAYON_PERCEPTION cases,
	 * ou null s'il n'y en a pas. Les cases sont parcourues dans un ordre fixe.
	 */
	private static Position nourritureLaPlusProche(Position actuelle, Grille grille) {
		Position plusProche = null;
		for (int dx = -RAYON_PERCEPTION; dx <= RAYON_PERCEPTION; dx++) {
			for (int dy = -RAYON_PERCEPTION; dy <= RAYON_PERCEPTION; dy++) {
				Position vue = new Position(actuelle.getX() + dx, actuelle.getY() + dy);
				if (grille.contient(vue) && grille.getCellule(vue).getNourriture() > 0
						&& (plusProche == null || actuelle.distance(vue) < actuelle.distance(plusProche))) {
					plusProche = vue;
				}
			}
		}
		return plusProche;
	}

	/**
	 * La voisine la plus proche de la cible à vol d'oiseau (tirée au hasard
	 * en cas d'égalité). Sert pour un tas en vue, à 3 cases au plus.
	 */
	private static Position versLaCible(List<Position> voisines, Position cible, Random hasard) {
		int distanceMin = Integer.MAX_VALUE;
		List<Position> meilleures = new ArrayList<Position>();
		for (Position voisine : voisines) {
			int distance = distanceAuCarre(voisine, cible);
			if (distance < distanceMin) {
				distanceMin = distance;
				meilleures.clear();
			}
			if (distance == distanceMin) {
				meilleures.add(voisine);
			}
		}
		return meilleures.get(hasard.nextInt(meilleures.size()));
	}

	/**
	 * Carré de la distance à vol d'oiseau (Pythagore, sans racine carrée :
	 * on ne fait que comparer).
	 */
	private static int distanceAuCarre(Position a, Position b) {
		int ecartX = a.getX() - b.getX();
		int ecartY = a.getY() - b.getY();
		return ecartX * ecartX + ecartY * ecartY;
	}
}
