package fourmiliere.modele;

/**
 * Premier stade de développement d'une fourmi.
 */
public class Oeuf implements Stade {

	public Oeuf() {
	}

	@Override
	public TypeStade getType() {
		return TypeStade.OEUF;
	}

	@Override
	public Role getRole() {
		// Un oeuf n'a pas encore de catégorie
		return null;
	}
}
