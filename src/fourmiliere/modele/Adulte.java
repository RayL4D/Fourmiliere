package fourmiliere.modele;

import java.util.Optional;

/**
 * Dernier stade de développement d'une fourmi.
 *
 * C'est le seul stade qui possède une catégorie (reine, ouvrière, soldat
 * ou sexuée). Une ouvrière est donc forcément un adulte.
 */
public class Adulte implements Stade {

	private final Role role;
	private int joursAdulte; // jours vécus depuis le passage à l'âge adulte

	public Adulte(Role role) {
		if (role == null) {
			throw new IllegalArgumentException("Un adulte doit avoir une catégorie");
		}
		this.role = role;
		this.joursAdulte = 0;
	}

	@Override
	public TypeStade getType() {
		return TypeStade.ADULTE;
	}

	@Override
	public Optional<Role> getRole() {
		return Optional.of(this.role);
	}

	/**
	 * Une journée d'adulte : la fourmi meurt quand elle atteint la durée de
	 * vie de sa catégorie (comptée depuis le passage adulte), sinon sa
	 * catégorie agit (ex. la reine pond).
	 */
	@Override
	public void passerUnJour(Fourmi fourmi, Colonie colonie) {
		this.joursAdulte = this.joursAdulte + 1;
		int dureeVie = colonie.getParametres().getDureeVie(this.role.getType());
		if (this.joursAdulte >= dureeVie) {
			fourmi.mourir();
		} else {
			this.role.agir(fourmi, colonie);
		}
	}

	/**
	 * Un pas d'adulte : la stratégie de sa catégorie choisit la prochaine
	 * case. Une case hors grille, inaccessible (rocher) ou à plus d'une case
	 * de distance est refusée. Une fois arrivée, la catégorie réagit à la
	 * case (ex. une ouvrière ramasse ou dépose de la nourriture).
	 */
	@Override
	public void seDeplacer(Fourmi fourmi, Colonie colonie) {
		Grille grille = colonie.getGrille();
		Position actuelle = fourmi.getPosition();
		Position prochaine = this.role.deplacement()
				.prochainePosition(actuelle, grille, colonie.getHasard());
		if (prochaine == null || !grille.estAccessible(prochaine)
				|| actuelle.distance(prochaine) > 1) {
			throw new IllegalStateException(
					"Déplacement refusé : " + actuelle + " -> " + prochaine);
		}
		fourmi.deplacer(prochaine);
		this.role.apresDeplacement(fourmi, colonie);
	}
}
