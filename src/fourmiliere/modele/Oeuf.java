package fourmiliere.modele;

/**
 * Premier stade de développement d'une fourmi.
 * Après dureeOeuf jours, l'oeuf devient une larve.
 */
public class Oeuf extends StadeImmature {

	@Override
	public TypeStade getType() {
		return TypeStade.OEUF;
	}

	@Override
	protected int getDuree(Parametres parametres) {
		return parametres.getDureeOeuf();
	}

	@Override
	protected Stade creerStadeSuivant(Colonie colonie) {
		return new Larve();
	}
}
