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
}
