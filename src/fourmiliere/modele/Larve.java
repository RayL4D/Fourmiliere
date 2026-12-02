package fourmiliere.modele;

import java.util.Optional;

/**
 * Deuxième stade de développement d'une fourmi.
 */
public class Larve implements Stade {

	@Override
	public TypeStade getType() {
		return TypeStade.LARVE;
	}

	@Override
	public Optional<Role> getRole() {
		// Pas encore de catégorie avant l'âge adulte
		return Optional.empty();
	}

	@Override
	public void passerUnJour(Fourmi fourmi, Colonie colonie) {
		// T2 : devient nymphe après dureeLarve jours
	}
}
