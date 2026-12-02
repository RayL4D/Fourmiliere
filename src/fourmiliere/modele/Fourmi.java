package fourmiliere.modele;

import java.util.Optional;

/**
 * Un individu de la colonie.
 *
 * La fourmi garde le même identifiant et reste le même objet toute sa vie.
 * Seul son stade (oeuf, larve, nymphe, adulte) change.
 *
 * Seul le modèle peut créer une fourmi ou changer son stade (visibilité
 * paquetage) : une vue ne peut que la consulter.
 */
public class Fourmi {

	private final int identifiant;
	private int age; // en jours, depuis la ponte (ou l'installation dans la colonie)
	private Stade stade;
	private boolean vivante;

	/**
	 * Appelé uniquement par la colonie, qui garantit des identifiants uniques.
	 */
	Fourmi(int identifiant, Stade stade) {
		if (stade == null) {
			throw new IllegalArgumentException("Une fourmi doit avoir un stade");
		}
		this.identifiant = identifiant;
		this.age = 0;
		this.stade = stade;
		this.vivante = true;
	}

	public int getIdentifiant() {
		return this.identifiant;
	}

	public int getAge() {
		return this.age;
	}

	public TypeStade getTypeStade() {
		return this.stade.getType();
	}

	/**
	 * Retourne la catégorie de la fourmi, ou un Optional vide si elle n'est
	 * pas encore adulte.
	 */
	public Optional<TypeRole> getTypeRole() {
		Optional<Role> role = this.stade.getRole();
		if (role.isPresent()) {
			return Optional.of(role.get().getType());
		}
		return Optional.empty();
	}

	public boolean estVivante() {
		return this.vivante;
	}

	/**
	 * Une journée de la vie de la fourmi : elle vieillit d'un jour, puis son
	 * stade agit. Une fourmi morte ne fait plus rien.
	 */
	void passerUnJour(Colonie colonie) {
		if (!this.vivante) {
			return;
		}
		this.age = this.age + 1;
		this.stade.passerUnJour(this, colonie);
	}

	/**
	 * La fourmi meurt ; la colonie la retirera à la fin de la journée.
	 */
	void mourir() {
		this.vivante = false;
	}

	/**
	 * Remplace le stade : la fourmi reste le même objet (patron État).
	 * Appelé par les stades lors des transitions.
	 */
	void changerStade(Stade nouveauStade) {
		if (nouveauStade == null) {
			throw new IllegalArgumentException("Une fourmi doit avoir un stade");
		}
		this.stade = nouveauStade;
	}
}
