package fourmiliere.vue;

import java.io.PrintStream;

import fourmiliere.modele.Colonie;
import fourmiliere.modele.Recensement;
import fourmiliere.modele.TypeRole;
import fourmiliere.modele.TypeStade;

/**
 * Vue textuelle : affiche le bilan de la colonie sur la console.
 *
 * C'est la seule classe qui écrit à l'écran. Elle récupère les chiffres
 * auprès du modèle (le Recensement) et s'occupe seulement de la mise en forme.
 */
public class VueTexte {

	private Colonie colonie;
	private PrintStream sortie;

	/**
	 * Vue qui écrit sur la console.
	 */
	public VueTexte(Colonie colonie) {
		this.colonie = colonie;
		this.sortie = System.out;
	}

	/**
	 * Vue qui écrit dans la sortie donnée (utile pour les tests).
	 */
	public VueTexte(Colonie colonie, PrintStream sortie) {
		this.colonie = colonie;
		this.sortie = sortie;
	}

	public void afficherBilan() {
		Recensement recensement = this.colonie.getRecensement();

		this.sortie.println("=== Bilan de la colonie : " + recensement.getNombreTotal() + " individus ===");

		this.sortie.println("Par stade :");
		for (TypeStade typeStade : TypeStade.values()) {
			this.sortie.println("  " + typeStade + " : " + recensement.getNombre(typeStade));
		}

		this.sortie.println("Adultes par categorie :");
		for (TypeRole typeRole : TypeRole.values()) {
			this.sortie.println("  " + typeRole + " : " + recensement.getNombre(typeRole));
		}
	}
}
