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

	// Propre à cette sortie : la stratégie garde la destination de l'ouvrière
	private final StrategieDeplacement chercher;

	private int pas; // pas faits depuis le départ du nid

	public Exploration() {
		this.chercher = new DeplacementExploration();
		this.pas = 0;
	}

	@Override
	public TypeActivite getType() {
		return TypeActivite.EXPLORATION;
	}

	@Override
	public StrategieDeplacement deplacement() {
		return this.chercher;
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
