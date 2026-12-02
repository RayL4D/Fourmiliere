package fourmiliere.modele;

/**
 * Catégorie sexuée : destinée à la reproduction.
 */
public class Sexue implements Role {

	public Sexue() {
	}

	@Override
	public TypeRole getType() {
		return TypeRole.SEXUE;
	}
}
