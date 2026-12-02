package fourmiliere.modele;

/**
 * Catégorie ouvrière : nourriture, soin du couvain, entretien du nid.
 */
public class Ouvriere implements Role {

	@Override
	public TypeRole getType() {
		return TypeRole.OUVRIERE;
	}
}
