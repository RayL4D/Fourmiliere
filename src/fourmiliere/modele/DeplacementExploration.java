package fourmiliere.modele;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Règle de déplacement d'une ouvrière qui cherche de la nourriture :
 * 1) si elle voit de la nourriture (à RAYON_PERCEPTION cases au plus), elle
 *    va sur la voisine qui la rapproche le plus du tas le plus proche ;
 * 2) sinon, elle marche au hasard en préférant s'éloigner du nid : dans
 *    PREFERENCE_ELOIGNEMENT des cas, elle choisit parmi les voisines plus
 *    loin du nid que sa case, sinon parmi toutes les voisines accessibles.
 *
 * Le hasard évite que toutes les ouvrières suivent le même chemin ; la
 * préférence les fait sortir du nid au lieu de tourner autour.
 * Si elle est encerclée (aucune voisine accessible), elle reste sur place.
 */
public class DeplacementExploration implements StrategieDeplacement {

	/** Probabilité de choisir une case qui éloigne du nid, quand il y en a une. */
	public static final double PREFERENCE_ELOIGNEMENT = 0.7;

	/** Distance (en cases) à laquelle une ouvrière voit la nourriture. */
	public static final int RAYON_PERCEPTION = 3;

	@Override
	public Position prochainePosition(Position actuelle, Grille grille, Random hasard) {
		List<Position> voisines = grille.voisinesAccessibles(actuelle);
		if (voisines.isEmpty()) {
			return actuelle;
		}

		// 1) De la nourriture en vue : elle s'en approche
		Position cible = nourritureLaPlusProche(actuelle, grille);
		if (cible != null) {
			return versLaCible(voisines, cible, hasard);
		}

		// 2) Sinon, de préférence plus loin du nid
		Position nid = grille.getCentreNid();
		List<Position> plusLoin = new ArrayList<Position>();
		for (Position voisine : voisines) {
			if (voisine.distance(nid) > actuelle.distance(nid)) {
				plusLoin.add(voisine);
			}
		}
		if (!plusLoin.isEmpty() && hasard.nextDouble() < PREFERENCE_ELOIGNEMENT) {
			return tirer(plusLoin, hasard);
		}
		return tirer(voisines, hasard);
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
	 * La voisine la plus proche de la cible (tirée au hasard en cas d'égalité).
	 */
	private static Position versLaCible(List<Position> voisines, Position cible, Random hasard) {
		int distanceMin = Integer.MAX_VALUE;
		List<Position> meilleures = new ArrayList<Position>();
		for (Position voisine : voisines) {
			int distance = voisine.distance(cible);
			if (distance < distanceMin) {
				distanceMin = distance;
				meilleures.clear();
			}
			if (distance == distanceMin) {
				meilleures.add(voisine);
			}
		}
		return tirer(meilleures, hasard);
	}

	private static Position tirer(List<Position> positions, Random hasard) {
		return positions.get(hasard.nextInt(positions.size()));
	}
}
