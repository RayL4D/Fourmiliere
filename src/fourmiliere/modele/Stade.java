package fourmiliere.modele;

import java.util.Optional;

/**
 * Stade de développement d'une fourmi (oeuf, larve, nymphe ou adulte).
 *
 * Une fourmi possède un stade. Quand elle change de stade, on remplace
 * cet objet Stade, mais la fourmi reste le même objet (patron État).
 * Chaque fourmi a sa propre instance de Stade (ne pas la partager) :
 * un stade peut mémoriser des informations, comme ses jours écoulés.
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

	/**
	 * Comportement du stade pendant une journée. Le stade peut faire changer
	 * la fourmi de stade (fourmi.changerStade) ou la faire mourir (fourmi.mourir).
	 */
	public void passerUnJour(Fourmi fourmi, Colonie colonie);

	/**
	 * Déplacement éventuel de la fourmi pendant un pas de simulation.
	 * Par défaut, la fourmi ne bouge pas (c'est le cas du couvain, qui reste
	 * au nid). Un stade qui se déplace redéfinit cette méthode.
	 */
	public default void seDeplacer(Fourmi fourmi, Colonie colonie) {
	}
}
