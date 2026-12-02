package fourmiliere.modele;

/**
 * Catégorie reine : elle assure la ponte.
 */
public class Reine implements Role {

	@Override
	public TypeRole getType() {
		return TypeRole.REINE;
	}

	/**
	 * Chaque jour, la reine pond le nombre d'oeufs fixé par les paramètres.
	 * Les autres catégories gardent l'action par défaut de Role (ne rien faire) :
	 * c'est le polymorphisme qui choisit, sans test sur le type.
	 */
	@Override
	public void agir(Fourmi fourmi, Colonie colonie) {
		int nombreOeufs = colonie.getParametres().getOeufsParJour();
		for (int i = 0; i < nombreOeufs; i++) {
			colonie.pondre();
		}
	}

	/**
	 * La reine reste au nid : elle ne bouge jamais.
	 */
	@Override
	public StrategieDeplacement deplacement() {
		return new SurPlace();
	}
}
