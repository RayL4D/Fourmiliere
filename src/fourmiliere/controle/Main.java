package fourmiliere.controle;

import fourmiliere.modele.Adulte;
import fourmiliere.modele.Colonie;
import fourmiliere.modele.Larve;
import fourmiliere.modele.Nymphe;
import fourmiliere.modele.Oeuf;
import fourmiliere.modele.Ouvriere;
import fourmiliere.modele.Reine;
import fourmiliere.modele.Soldat;
import fourmiliere.vue.VueTexte;

/**
 * Étape 1 : crée une colonie d'exemple et affiche son bilan.
 */
public class Main {

	public static void main(String[] args) {
		Colonie colonie = new Colonie();

		// Une reine
		colonie.ajouterFourmi(new Adulte(new Reine()));

		// 5 oeufs
		for (int i = 0; i < 5; i++) {
			colonie.ajouterFourmi(new Oeuf());
		}

		// 3 larves
		for (int i = 0; i < 3; i++) {
			colonie.ajouterFourmi(new Larve());
		}

		// 1 nymphe
		colonie.ajouterFourmi(new Nymphe());

		// 4 ouvrières
		for (int i = 0; i < 4; i++) {
			colonie.ajouterFourmi(new Adulte(new Ouvriere()));
		}

		// 1 soldat
		colonie.ajouterFourmi(new Adulte(new Soldat()));

		VueTexte vueTexte = new VueTexte(colonie);
		vueTexte.afficherBilan();
	}
}
