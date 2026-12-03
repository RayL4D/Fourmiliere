package fourmiliere.modele;

/**
 * Activité d'une ouvrière qui rentre au nid, avec de la nourriture ou
 * bredouille (charge 0).
 *
 * Elle suit la règle {@link RetourAuNid}. Dès qu'elle arrive sur une case
 * du nid, elle dépose sa charge dans le stock de la colonie et repart en
 * {@link Exploration}.
 */
public class Retour implements Activite {

	/** Partagée par toutes les ouvrières (une stratégie sans état). */
	private static final StrategieDeplacement RENTRER = new RetourAuNid();

	private final int charge; // unités de nourriture portées (0 = bredouille)

	public Retour(int charge) {
		if (charge < 0) {
			throw new IllegalArgumentException("La charge ne peut pas être négative : " + charge);
		}
		this.charge = charge;
	}

	public int getCharge() {
		return this.charge;
	}

	@Override
	public TypeActivite getType() {
		return TypeActivite.RETOUR;
	}

	@Override
	public StrategieDeplacement deplacement() {
		return RENTRER;
	}

	@Override
	public Activite apresDeplacement(Fourmi fourmi, Colonie colonie) {
		Cellule cellule = colonie.getGrille().getCellule(fourmi.getPosition());
		if (cellule.getNature() != NatureCellule.NID) {
			return this; // pas encore arrivée
		}
		if (this.charge > 0) {
			colonie.deposerNourriture(this.charge);
		}
		return new Exploration();
	}
}
