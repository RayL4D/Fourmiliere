package fourmiliere.modele;

/**
 * Troisième stade de développement d'une fourmi.
 */
public class Nymphe implements Stade {

	public Nymphe() {
	}

	@Override
	public TypeStade getType() {
		return TypeStade.NYMPHE;
	}

	@Override
	public Role getRole() {
		// Une nymphe n'a pas encore de catégorie
		return null;
	}
}
