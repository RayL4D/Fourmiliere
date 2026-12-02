package fourmiliere.modele;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * La colonie : elle crée ses fourmis et les regroupe.
 *
 * Aucun affichage ici. Les vues demandent un Recensement
 * pour connaître la composition de la colonie.
 */
public class Colonie {

	private final List<Fourmi> listeFourmis;
	private int prochainIdentifiant;

	public Colonie() {
		this.listeFourmis = new ArrayList<Fourmi>();
		this.prochainIdentifiant = 1;
	}

	/**
	 * Crée une nouvelle fourmi au stade donné, lui donne un identifiant
	 * unique et l'ajoute à la colonie.
	 */
	public Fourmi ajouterFourmi(Stade stade) {
		Fourmi nouvelleFourmi = new Fourmi(this.prochainIdentifiant, stade);
		this.prochainIdentifiant = this.prochainIdentifiant + 1;
		this.listeFourmis.add(nouvelleFourmi);
		return nouvelleFourmi;
	}

	/**
	 * Retrouve une fourmi de la colonie par son identifiant.
	 */
	public Optional<Fourmi> getFourmi(int identifiant) {
		for (Fourmi fourmi : this.listeFourmis) {
			if (fourmi.getIdentifiant() == identifiant) {
				return Optional.of(fourmi);
			}
		}
		return Optional.empty();
	}

	/**
	 * Retourne le bilan de la colonie à cet instant.
	 */
	public Recensement getRecensement() {
		return new Recensement(this.listeFourmis);
	}
}
