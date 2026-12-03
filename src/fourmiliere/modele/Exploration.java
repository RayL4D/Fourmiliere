package fourmiliere.modele;

/**
 * Activité d'une ouvrière qui cherche de la nourriture.
 *
 * Elle suit la règle {@link DeplacementExploration}. Dès qu'elle arrive sur
 * une case de terre qui contient de la nourriture, elle en prend autant
 * qu'elle peut en porter (chargeOuvriere) et passe en activité {@link Retour}.
 * Si elle n'a rien trouvé au bout de pasExploration pas, elle rentre au nid
 * bredouille (Retour sans charge), puis repart : elle ne se perd pas au loin.
 */
public class Exploration implements Activite {

	/** Partagée par toutes les ouvrières (une stratégie sans état). */
	private static final StrategieDeplacement CHERCHER = new DeplacementExploration();

	private int pas; // pas faits depuis le départ du nid

	@Override
	public TypeActivite getType() {
		return TypeActivite.EXPLORATION;
	}

	@Override
	public StrategieDeplacement deplacement() {
		return CHERCHER;
	}

	/**
	 * La nourriture du nid n'est pas ramassée : seules les cases de terre en
	 * ont (voir Grille.generer).
	 */
	@Override
	public Activite apresDeplacement(Fourmi fourmi, Colonie colonie) {
		Cellule cellule = colonie.getGrille().getCellule(fourmi.getPosition());
		if (cellule.getNourriture() == 0) {
			this.pas = this.pas + 1;
			if (this.pas >= colonie.getParametres().getPasExploration()) {
				return new Retour(0); // trop loin trop longtemps : elle rentre bredouille
			}
			return this; // rien ici : elle continue de chercher
		}
		int charge = cellule.prelever(colonie.getParametres().getChargeOuvriere());
		return new Retour(charge);
	}
}
