package fourmiliere.modele;

/**
 * Identifie l'activité d'une ouvrière (pour les vues et les bilans).
 * Le comportement de chaque activité est dans les classes qui implémentent
 * {@link Activite}.
 *
 * L'activité est une dimension à part : une fourmi a un stade (adulte),
 * une catégorie (ouvrière) ET une activité (exploration ou retour).
 */
public enum TypeActivite {
	EXPLORATION,
	RETOUR
}
