package fourmiliere.vue;

import java.io.PrintStream;

import fourmiliere.modele.Colonie;
import fourmiliere.modele.EcouteurColonie;
import fourmiliere.modele.Fourmi;
import fourmiliere.modele.Recensement;
import fourmiliere.modele.TypeRole;
import fourmiliere.modele.TypeStade;

/**
 * Vue textuelle : affiche le bilan périodique de la colonie sur la console.
 *
 * C'est la seule classe qui écrit à l'écran. Elle récupère les chiffres
 * auprès du modèle (le Recensement) et compte les évènements survenus
 * depuis le bilan précédent grâce à {@link EcouteurColonie}.
 */
public final class VueTexte implements EcouteurColonie {

	private final Colonie colonie;
	private final PrintStream sortie;
	private int naissances;
	private int changementsStade;
	private int deces;

	/**
	 * Vue qui écrit sur la console.
	 */
	public VueTexte(Colonie colonie) {
		this(colonie, System.out);
	}

	/**
	 * Vue qui écrit dans la sortie donnée (utile pour les tests).
	 */
	public VueTexte(Colonie colonie, PrintStream sortie) {
		if (colonie == null) {
			throw new IllegalArgumentException("La colonie ne peut pas être null");
		}
		if (sortie == null) {
			throw new IllegalArgumentException("Le flux de sortie ne peut pas être null");
		}
		this.colonie = colonie;
		this.sortie = sortie;
		this.naissances = 0;
		this.changementsStade = 0;
		this.deces = 0;
		this.colonie.ajouterEcouteur(this);
	}

	@Override
	public void naissance(Fourmi fourmi) {
		this.naissances = this.naissances + 1;
	}

	@Override
	public void changementStade(Fourmi fourmi, TypeStade ancienStade) {
		this.changementsStade = this.changementsStade + 1;
	}

	@Override
	public void deces(Fourmi fourmi) {
		this.deces = this.deces + 1;
	}

	public void afficherBilan() {
		Recensement recensement = this.colonie.getRecensement();

		this.sortie.println("=== Bilan au jour " + this.colonie.getJour() + " : " + recensement.getNombreTotal() + " individus ===");

		this.sortie.println("Par stade :");
		for (TypeStade typeStade : TypeStade.values()) {
			this.sortie.println("  " + typeStade + " : " + recensement.getNombre(typeStade));
		}

		this.sortie.println("Adultes par catégorie :");
		for (TypeRole typeRole : TypeRole.values()) {
			this.sortie.println("  " + typeRole + " : " + recensement.getNombre(typeRole));
		}

		this.sortie.println("Nourriture :");
		this.sortie.println("  Stock au nid : " + this.colonie.getStockNourriture());
		this.sortie.println("  Reste sur le terrain : " + this.colonie.getGrille().getNourritureRestante());

		this.sortie.println("Évènements depuis le dernier bilan :");
		this.sortie.println("  Naissances : " + this.naissances);
		this.sortie.println("  Changements de stade : " + this.changementsStade);
		this.sortie.println("  Décès : " + this.deces);

		this.reinitialiserCompteurs();
	}

	private void reinitialiserCompteurs() {
		this.naissances = 0;
		this.changementsStade = 0;
		this.deces = 0;
	}
}
