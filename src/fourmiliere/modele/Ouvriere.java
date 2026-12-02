package fourmiliere.modele;

/**
 * Catégorie ouvrière : nourriture, soin du couvain, entretien du nid.
 */
public class Ouvriere implements Role {

	public Ouvriere() {
	}

	@Override
	public TypeRole getType() {
		return TypeRole.OUVRIERE;
	}
}
