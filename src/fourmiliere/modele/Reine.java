package fourmiliere.modele;

/**
 * Catégorie reine : elle assure la ponte.
 */
public class Reine implements Role {

	public Reine() {
	}

	@Override
	public TypeRole getType() {
		return TypeRole.REINE;
	}
}
