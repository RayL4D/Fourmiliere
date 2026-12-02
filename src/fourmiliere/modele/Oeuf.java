package fourmiliere.modele;

import java.util.Optional;

/**
 * Premier stade de développement d'une fourmi.
 */
public class Oeuf implements Stade {

	@Override
	public TypeStade getType() {
		return TypeStade.OEUF;
	}

	@Override
	public Optional<Role> getRole() {
		// Pas encore de catégorie avant l'âge adulte
		return Optional.empty();
	}

	@Override
	public void passerUnJour(Fourmi fourmi, Colonie colonie) {
		// T2 : devient larve après dureeOeuf jours
	}
}
