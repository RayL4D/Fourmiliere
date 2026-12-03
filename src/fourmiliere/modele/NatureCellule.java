package fourmiliere.modele;

/**
 * Nature d'une case de l'environnement. C'est une simple donnée : elle dit
 * seulement si une fourmi peut se trouver sur la case.
 */
public enum NatureCellule {
	NID(true),
	TERRE(true),
	ROCHER(false);

	private final boolean accessible;

	NatureCellule(boolean accessible) {
		this.accessible = accessible;
	}

	public boolean estAccessible() {
		return this.accessible;
	}
}
