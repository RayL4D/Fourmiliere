package fourmiliere.modele;

import java.util.Optional;

/**
 * Stade de développement d'une fourmi (oeuf, larve, nymphe ou adulte).
 *
 * Une fourmi possède un stade. Quand elle change de stade, on remplace
 * cet objet Stade, mais la fourmi reste le même objet (patron État).
 * Les comportements propres à chaque stade seront ajoutés à l'étape 2.
 */
public interface Stade {

	/**
	 * Retourne le type du stade (utile pour les bilans).
	 */
	public TypeStade getType();

	/**
	 * Retourne la catégorie de la fourmi.
	 * Seul un adulte a une catégorie : pour les autres stades, l'Optional est vide.
	 */
	public Optional<Role> getRole();
}
