package fourmiliere.modele;

import java.util.function.Supplier;

/**
 * Identifie une catégorie d'adulte (pour les bilans, le comptage).
 * Les comportements propres à chaque catégorie sont dans les classes
 * qui implémentent {@link Role}.
 *
 * Chaque constante sait aussi créer son objet catégorie (Reine::new veut
 * dire « appeler new Reine() »). Ajouter une catégorie = écrire sa classe
 * et ajouter une ligne ici, sans switch ailleurs dans le programme.
 */
public enum TypeRole {
	REINE(Reine::new),
	OUVRIERE(Ouvriere::new),
	SOLDAT(Soldat::new),
	SEXUE(Sexue::new);

	private final Supplier<Role> fabrique;

	TypeRole(Supplier<Role> fabrique) {
		this.fabrique = fabrique;
	}

	/**
	 * Crée un nouvel objet catégorie de ce type (un objet par fourmi).
	 */
	Role creerRole() {
		return this.fabrique.get();
	}
}
