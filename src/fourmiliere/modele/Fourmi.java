package fourmiliere.modele;

import java.util.Optional;

/**
 * Un individu de la colonie.
 *
 * La fourmi garde le même identifiant et reste le même objet toute sa vie.
 * Seul son stade (oeuf, larve, nymphe, adulte) change.
 *
 * Seul le modèle peut créer une fourmi, changer son stade ou la déplacer
 * (visibilité paquetage) : une vue ne peut que la consulter.
 */
public class Fourmi {

	private final int identifiant;
	private int age; // en jours, depuis la ponte (ou l'installation dans la colonie)
	private Stade stade;
	private boolean vivante;
	private Position position;

	/**
	 * Appelé uniquement par la colonie, qui garantit des identifiants uniques.
	 */
	Fourmi(int identifiant, Stade stade, Position position) {
		if (stade == null) {
			throw new IllegalArgumentException("Une fourmi doit avoir un stade");
		}
		if (position == null) {
			throw new IllegalArgumentException("Une fourmi doit avoir une position");
		}
		this.identifiant = identifiant;
		this.age = 0;
		this.stade = stade;
		this.vivante = true;
		this.position = position;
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

	/**
	 * Retourne l'activité de la fourmi (exploration ou retour), ou un
	 * Optional vide si ce n'est pas une ouvrière adulte.
	 */
	public Optional<TypeActivite> getTypeActivite() {
		Optional<Role> role = this.stade.getRole();
		if (role.isPresent()) {
			return role.get().getTypeActivite();
		}
		return Optional.empty();
	}

	public boolean estVivante() {
		return this.vivante;
	}

	public Position getPosition() {
		return this.position;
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
	 * Un pas de déplacement : c'est le stade qui décide (le couvain ne bouge
	 * pas, un adulte suit sa stratégie). Une fourmi morte ne bouge plus.
	 */
	void seDeplacer(Colonie colonie) {
		if (!this.vivante) {
			return;
		}
		this.stade.seDeplacer(this, colonie);
	}

	/**
	 * Place la fourmi sur une nouvelle position (appelé par son stade).
	 */
	void deplacer(Position nouvellePosition) {
		if (nouvellePosition == null) {
			throw new IllegalArgumentException("Une fourmi doit avoir une position");
		}
		this.position = nouvellePosition;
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
