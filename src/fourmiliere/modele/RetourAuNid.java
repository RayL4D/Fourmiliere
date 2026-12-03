package fourmiliere.modele;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Règle de déplacement d'une ouvrière qui rapporte de la nourriture :
 * elle va sur la voisine accessible la plus proche du centre du nid (tirée
 * au hasard en cas d'égalité).
 *
 * Si aucune voisine ne la rapproche (un rocher lui barre la route), elle
 * va sur une voisine accessible au hasard : au pas suivant, elle repart
 * vers le nid depuis une autre case, ce qui lui fait contourner l'obstacle.
 * Si elle est encerclée, elle reste sur place.
 */
public class RetourAuNid implements StrategieDeplacement {

	@Override
	public Position prochainePosition(Position actuelle, Grille grille, Random hasard) {
		List<Position> voisines = grille.voisinesAccessibles(actuelle);
		if (voisines.isEmpty()) {
			return actuelle;
		}

		// Les voisines les plus proches du nid
		Position nid = grille.getCentreNid();
		int distanceMin = Integer.MAX_VALUE;
		List<Position> plusProches = new ArrayList<Position>();
		for (Position voisine : voisines) {
			int distance = voisine.distance(nid);
			if (distance < distanceMin) {
				distanceMin = distance;
				plusProches.clear();
			}
			if (distance == distanceMin) {
				plusProches.add(voisine);
			}
		}

		if (distanceMin < actuelle.distance(nid)) {
			return plusProches.get(hasard.nextInt(plusProches.size()));
		}
		// Bloquée par un obstacle : un pas de côté au hasard
		return voisines.get(hasard.nextInt(voisines.size()));
	}
}
