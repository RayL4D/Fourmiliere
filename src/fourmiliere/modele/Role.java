package fourmiliere.modele;

/**
 * Catégorie d'une fourmi adulte (reine, ouvrière, soldat ou sexuée).
 *
 * La catégorie est différente du stade (on est adulte ET ouvrière)
 * et de l'activité (qui sera ajoutée plus tard pour les ouvrières).
 */
public interface Role {

	/**
	 * Retourne le type de la catégorie (utile pour les bilans).
	 */
	public TypeRole getType();

	/**
	 * Action quotidienne d'un adulte selon sa catégorie (ex. la reine pond).
	 * Ne fait rien par défaut.
	 */
	public default void agir(Fourmi fourmi, Colonie colonie) {
	}

	/**
	 * Stratégie de déplacement de la catégorie : marche aléatoire par défaut.
	 * Une catégorie qui se déplace autrement (ex. la reine) la redéfinit.
	 */
	public default StrategieDeplacement deplacement() {
		return new DeplacementAleatoire();
	}
}
