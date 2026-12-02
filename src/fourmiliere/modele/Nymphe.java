package fourmiliere.modele;

import java.util.Optional;

/**
 * Troisième stade de développement d'une fourmi.
 */
public class Nymphe implements Stade {

	@Override
	public TypeStade getType() {
		return TypeStade.NYMPHE;
	}

	@Override
	public Optional<Role> getRole() {
		// Pas encore de catégorie avant l'âge adulte
		return Optional.empty();
	}

	@Override
	public void passerUnJour(Fourmi fourmi, Colonie colonie) {
		// T2 : devient adulte après dureeNymphe jours
	}
}
