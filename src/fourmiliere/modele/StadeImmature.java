package fourmiliere.modele;

import java.util.Optional;

/**
 * Stade avant l'âge adulte : oeuf, larve ou nymphe (patron Méthode patron).
 *
 * Ces trois stades fonctionnent de la même façon : chaque jour, on compte
 * un jour de plus dans le stade, et quand la durée du stade est atteinte,
 * la fourmi passe au stade suivant.
 *
 * Cette logique commune est écrite une seule fois ici. Chaque stade
 * fournit seulement ce qui lui est propre : sa durée et son stade suivant.
 */
public abstract class StadeImmature implements Stade {

	private int joursDansLeStade;

	public StadeImmature() {
		this.joursDansLeStade = 0;
	}

	@Override
	public void passerUnJour(Fourmi fourmi, Colonie colonie) {
		this.joursDansLeStade = this.joursDansLeStade + 1;

		int dureeDuStade = this.getDuree(colonie.getParametres());

		// >= plutôt que == : si la durée est raccourcie en cours de simulation,
		// une fourmi qui a déjà dépassé la nouvelle durée change quand même de stade
		if (this.joursDansLeStade >= dureeDuStade) {
			Stade stadeSuivant = this.creerStadeSuivant(colonie);
			// La fourmi reste le même objet : seul son stade est remplacé
			fourmi.changerStade(stadeSuivant);
		}
	}

	@Override
	public Optional<Role> getRole() {
		// Aucun stade immature n'a de catégorie
		return Optional.empty();
	}

	/**
	 * Nombre de jours déjà passés dans ce stade.
	 */
	public int getJoursDansLeStade() {
		return this.joursDansLeStade;
	}

	/**
	 * Durée du stade en jours, lue dans les paramètres de la simulation.
	 */
	protected abstract int getDuree(Parametres parametres);

	/**
	 * Crée le stade qui suit celui-ci.
	 */
	protected abstract Stade creerStadeSuivant(Colonie colonie);
}
