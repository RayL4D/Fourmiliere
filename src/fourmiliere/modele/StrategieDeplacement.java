package fourmiliere.modele;

import java.util.Random;

/**
 * Règle qui choisit la prochaine position d'une fourmi (patron Stratégie).
 *
 * Chaque règle est une classe à part (aléatoire, rester sur place, plus
 * tard suivre les phéromones...) : on peut en ajouter ou les comparer sans
 * modifier les fourmis.
 */
public interface StrategieDeplacement {

	/**
	 * @param actuelle position actuelle de la fourmi
	 * @param grille   le terrain (cases accessibles, voisinage)
	 * @param hasard   générateur aléatoire de la simulation
	 * @return la position actuelle ou une voisine accessible
	 */
	public Position prochainePosition(Position actuelle, Grille grille, Random hasard);
}
