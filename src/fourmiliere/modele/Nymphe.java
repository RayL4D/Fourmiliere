package fourmiliere.modele;

/**
 * Troisième stade de développement d'une fourmi.
 * Après dureeNymphe jours, la nymphe devient adulte : c'est à ce moment
 * que la colonie lui attribue une catégorie (reine, ouvrière, soldat, sexuée).
 */
public class Nymphe extends StadeImmature {

	@Override
	public TypeStade getType() {
		return TypeStade.NYMPHE;
	}

	@Override
	protected int getDuree(Parametres parametres) {
		return parametres.getDureeNymphe();
	}

	@Override
	protected Stade creerStadeSuivant(Colonie colonie) {
		Role roleChoisi = colonie.attribuerRole();
		return new Adulte(roleChoisi);
	}
}
