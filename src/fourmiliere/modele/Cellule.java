package fourmiliere.modele;

/**
 * Une case de l'environnement : une position, une nature et
 * éventuellement de la nourriture (étape 4).
 * Simplification : la cellule ne stocke pas les fourmis qui s'y trouvent,
 * c'est chaque fourmi qui connaît sa position.
 */
public class Cellule {

	private final Position position;
	private NatureCellule nature;
	private int nourriture; // unités de nourriture présentes sur la case

	Cellule(Position position, NatureCellule nature) {
		if (position == null || nature == null) {
			throw new IllegalArgumentException("Une cellule a besoin d'une position et d'une nature");
		}
		this.position = position;
		this.nature = nature;
		this.nourriture = 0;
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

	/**
	 * Nombre d'unités de nourriture sur la case (0 s'il n'y en a pas).
	 */
	public int getNourriture() {
		return this.nourriture;
	}

	/**
	 * Réservé au modèle : pose de la nourriture (génération du terrain).
	 */
	void ajouterNourriture(int quantite) {
		if (quantite <= 0) {
			throw new IllegalArgumentException("La quantité ajoutée doit être strictement positive : " + quantite);
		}
		if (!this.estAccessible()) {
			throw new IllegalStateException("Pas de nourriture sur une case inaccessible : " + this.position);
		}
		this.nourriture = this.nourriture + quantite;
	}

	/**
	 * Réservé au modèle : une fourmi prend de la nourriture sur la case.
	 * Elle ne peut pas prendre plus que ce qu'il y a.
	 *
	 * @param quantiteMax ce que la fourmi peut porter
	 * @return la quantité réellement prise (0 si la case est vide)
	 */
	int prelever(int quantiteMax) {
		if (quantiteMax <= 0) {
			throw new IllegalArgumentException("La quantité à prélever doit être strictement positive : " + quantiteMax);
		}
		int prise = Math.min(quantiteMax, this.nourriture);
		this.nourriture = this.nourriture - prise;
		return prise;
	}
}
