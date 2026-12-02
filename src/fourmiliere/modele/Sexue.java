package fourmiliere.modele;

/**
 * Catégorie sexuée : destinée à la reproduction.
 */
public class Sexue implements Role {

	@Override
	public TypeRole getType() {
		return TypeRole.SEXUE;
	}
}
