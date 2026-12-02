package fourmiliere.modele;

/**
 * Reçoit les évènements de la colonie (patron Observateur).
 *
 * Le modèle ne connaît que cette interface, jamais les vues concrètes.
 * Les méthodes sont vides par défaut : un écouteur ne redéfinit que
 * celles qui l'intéressent.
 */
public interface EcouteurColonie {

	/**
	 * Une fourmi vient d'être pondue.
	 */
	public default void naissance(Fourmi fourmi) {
	}

	/**
	 * La fourmi vient de quitter le stade ancienStade ; son nouveau stade
	 * est donné par fourmi.getTypeStade().
	 */
	public default void changementStade(Fourmi fourmi, TypeStade ancienStade) {
	}

	/**
	 * La fourmi vient de mourir et a été retirée de la colonie.
	 */
	public default void deces(Fourmi fourmi) {
	}
}
