package fourmiliere.modele;

/**
 * Activité d'une ouvrière (patron État) : explorer pour trouver de la
 * nourriture, ou la rapporter au nid.
 *
 * L'ouvrière garde son activité courante et lui délègue son déplacement.
 * Après chaque pas, l'activité regarde où se trouve la fourmi et rend
 * l'activité suivante (elle-même, ou une nouvelle si la fourmi change
 * d'activité) : l'ouvrière reste le même objet, seule son activité change.
 */
public interface Activite {

	/**
	 * Retourne le type de l'activité (utile pour les vues).
	 */
	public TypeActivite getType();

	/**
	 * Règle de déplacement suivie pendant cette activité.
	 */
	public StrategieDeplacement deplacement();

	/**
	 * Appelée après chaque pas de la fourmi.
	 *
	 * @return l'activité de la fourmi pour le pas suivant
	 */
	public Activite apresDeplacement(Fourmi fourmi, Colonie colonie);
}
