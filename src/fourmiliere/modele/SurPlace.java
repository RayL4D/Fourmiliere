package fourmiliere.modele;

import java.util.Random;

/**
 * La fourmi ne bouge jamais (ex. la reine, qui reste au nid).
 */
public class SurPlace implements StrategieDeplacement {

	@Override
	public Position prochainePosition(Position actuelle, Grille grille, Random hasard) {
		return actuelle;
	}
}
