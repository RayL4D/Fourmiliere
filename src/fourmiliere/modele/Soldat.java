package fourmiliere.modele;

/**
 * Catégorie soldat : défense de la colonie.
 */
public class Soldat implements Role {

	public Soldat() {
	}

	@Override
	public TypeRole getType() {
		return TypeRole.SOLDAT;
	}
}
