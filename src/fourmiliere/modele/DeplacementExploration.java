package fourmiliere.modele;

import java.util.Random;

/**
 * Règle de déplacement d'une ouvrière qui cherche de la nourriture.
 *
 * Version provisoire (T1) : marche aléatoire. La vraie règle est écrite en T3.
 */
public class DeplacementExploration implements StrategieDeplacement {

	@Override
	public Position prochainePosition(Position actuelle, Grille grille, Random hasard) {
		return Role.MARCHE_ALEATOIRE.prochainePosition(actuelle, grille, hasard);
	}
}
