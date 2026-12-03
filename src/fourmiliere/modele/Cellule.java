package fourmiliere.modele;

/**
 * Une case de l'environnement : une position et une nature.
 *
 * Elle accueillera plus tard des ressources et des phéromones.
 * Simplification : la cellule ne stocke pas les fourmis qui s'y trouvent,
 * c'est chaque fourmi qui connaît sa position.
 */
public class Cellule {

	private final Position position;
	private NatureCellule nature;

	Cellule(Position position, NatureCellule nature) {
		if (position == null || nature == null) {
			throw new IllegalArgumentException("Une cellule a besoin d'une position et d'une nature");
		}
		this.position = position;
		this.nature = nature;
	}

	public Position getPosition() {
		return this.position;
	}

	public NatureCellule getNature() {
		return this.nature;
	}

	public boolean estAccessible() {
		return this.nature.estAccessible();
	}

	/**
	 * Réservé au modèle (construction du terrain).
	 */
	void setNature(NatureCellule nature) {
		if (nature == null) {
			throw new IllegalArgumentException("Une cellule doit avoir une nature");
		}
		this.nature = nature;
	}
}
