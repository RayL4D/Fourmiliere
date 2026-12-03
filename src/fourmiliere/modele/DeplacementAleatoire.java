package fourmiliere.modele;

import java.util.List;
import java.util.Random;

/**
 * Marche aléatoire : la fourmi va sur une des cases voisines accessibles,
 * tirée au hasard. Si elle est encerclée (aucune voisine accessible), elle
 * reste sur place.
 */
public class DeplacementAleatoire implements StrategieDeplacement {

	@Override
	public Position prochainePosition(Position actuelle, Grille grille, Random hasard) {
		List<Position> voisines = grille.voisinesAccessibles(actuelle);
		if (voisines.isEmpty()) {
			return actuelle;
		}
		int indice = hasard.nextInt(voisines.size());
		return voisines.get(indice);
	}
}
