package fourmiliere.modele;

/**
 * Dernier stade de développement d'une fourmi.
 *
 * C'est le seul stade qui possède une catégorie (reine, ouvrière, soldat
 * ou sexuée). Une ouvrière est donc forcément un adulte.
 */
public class Adulte implements Stade {

	private Role role;

	public Adulte(Role role) {
		if (role == null) {
			throw new IllegalArgumentException("Un adulte doit avoir une catégorie");
		}
		this.role = role;
	}

	@Override
	public TypeStade getType() {
		return TypeStade.ADULTE;
	}

	@Override
	public Role getRole() {
		return this.role;
	}
}
