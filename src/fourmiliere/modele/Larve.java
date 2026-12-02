package fourmiliere.modele;

/**
 * Deuxième stade de développement d'une fourmi.
 * Après dureeLarve jours, la larve devient une nymphe.
 */
public class Larve extends StadeImmature {

	@Override
	public TypeStade getType() {
		return TypeStade.LARVE;
	}

	@Override
	protected int getDuree(Parametres parametres) {
		return parametres.getDureeLarve();
	}

	@Override
	protected Stade creerStadeSuivant(Colonie colonie) {
		return new Nymphe();
	}
}
