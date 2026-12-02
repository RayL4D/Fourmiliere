package fourmiliere.modele;

import java.util.Optional;

/**
 * Dernier stade de développement d'une fourmi.
 *
 * C'est le seul stade qui possède une catégorie (reine, ouvrière, soldat
 * ou sexuée). Une ouvrière est donc forcément un adulte.
 */
public class Adulte implements Stade {

	private final Role role;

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
	public Optional<Role> getRole() {
		return Optional.of(this.role);
	}

	@Override
	public void passerUnJour(Fourmi fourmi, Colonie colonie) {
		// T3 : mort à la fin de la durée de vie, sinon la catégorie agit
	}
}
