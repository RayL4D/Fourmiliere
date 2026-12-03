package fourmiliere.modele;

import java.util.Optional;

/**
 * Catégorie ouvrière : elle cherche de la nourriture et la rapporte au nid.
 *
 * Chaque ouvrière a son propre objet Ouvriere (voir TypeRole.creerRole) :
 * il garde son activité courante. L'activité décide du déplacement et de
 * ce qui se passe après chaque pas (patron État) : ajouter une activité,
 * c'est écrire une classe de plus, sans toucher à l'ouvrière.
 */
public class Ouvriere implements Role {

	private Activite activite;

	/**
	 * Une nouvelle ouvrière part explorer.
	 */
	public Ouvriere() {
		this.activite = new Exploration();
	}

	@Override
	public TypeRole getType() {
		return TypeRole.OUVRIERE;
	}

	@Override
	public StrategieDeplacement deplacement() {
		return this.activite.deplacement();
	}

	@Override
	public void apresDeplacement(Fourmi fourmi, Colonie colonie) {
		this.activite = this.activite.apresDeplacement(fourmi, colonie);
	}

	@Override
	public Optional<TypeActivite> getTypeActivite() {
		return Optional.of(this.activite.getType());
	}
}
