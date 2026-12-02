package fourmiliere.modele;

/**
 * Deuxième stade de développement d'une fourmi.
 */
public class Larve implements Stade {

	public Larve() {
	}

	@Override
	public TypeStade getType() {
		return TypeStade.LARVE;
	}

	@Override
	public Role getRole() {
		// Une larve n'a pas encore de catégorie
		return null;
	}
}
