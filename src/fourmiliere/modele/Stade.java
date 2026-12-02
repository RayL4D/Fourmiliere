package fourmiliere.modele;

/**
 * Stade de développement d'une fourmi (oeuf, larve, nymphe ou adulte).
 *
 * Une fourmi possède un stade. Quand elle change de stade, on remplace
 * cet objet Stade, mais la fourmi reste le même objet (patron État).
 */
public interface Stade {

	/**
	 * Retourne le type du stade (utile pour les bilans).
	 */
	public TypeStade getType();

	/**
	 * Retourne la catégorie de la fourmi.
	 * Seul un adulte a une catégorie : pour les autres stades, on retourne null.
	 */
	public Role getRole();
}
