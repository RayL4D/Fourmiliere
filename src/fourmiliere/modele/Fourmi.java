package fourmiliere.modele;

/**
 * Un individu de la colonie.
 *
 * La fourmi garde le même identifiant et reste le même objet toute sa vie.
 * Seul son stade (oeuf, larve, nymphe, adulte) change.
 */
public class Fourmi {

	private int identifiant;
	private int age; // en jours, depuis la ponte
	private Stade stade;

	public Fourmi(int identifiant, Stade stade) {
		if (stade == null) {
			throw new IllegalArgumentException("Une fourmi doit avoir un stade");
		}
		this.identifiant = identifiant;
		this.age = 0;
		this.stade = stade;
	}

	public int getIdentifiant() {
		return this.identifiant;
	}

	public int getAge() {
		return this.age;
	}

	public void setAge(int age) {
		this.age = age;
	}

	public Stade getStade() {
		return this.stade;
	}

	public void setStade(Stade stade) {
		if (stade == null) {
			throw new IllegalArgumentException("Une fourmi doit avoir un stade");
		}
		this.stade = stade;
	}

	/**
	 * Retourne vrai si la fourmi est au stade adulte.
	 */
	public boolean estAdulte() {
		return this.stade.getType() == TypeStade.ADULTE;
	}
}
