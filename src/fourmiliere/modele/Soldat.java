package fourmiliere.modele;

/**
 * Catégorie soldat : défense de la colonie.
 */
public class Soldat implements Role {

	@Override
	public TypeRole getType() {
		return TypeRole.SOLDAT;
	}
}
