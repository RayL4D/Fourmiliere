package fourmiliere.controle;

import java.util.Random;

import fourmiliere.modele.Adulte;
import fourmiliere.modele.Colonie;
import fourmiliere.modele.Parametres;
import fourmiliere.modele.Reine;
import fourmiliere.modele.TypeRole;
import fourmiliere.vue.VueTexte;

/**
 * Étape 2 (T4) : démo complète suivant une colonie fondée par une reine
 * (durée de vie courte et graine fixe) jusqu'à la disparition de tous ses
 * individus, avec un bilan tous les 30 jours.
 */
public class Main {

	private static final int JOURS_ENTRE_BILANS = 30;
	// Sécurité : la démo s'arrête même si la colonie ne disparaît jamais
	// (par exemple avec la durée de vie par défaut de la reine, 15 ans)
	private static final int JOURS_MAXIMUM = 5 * 365;

	public static void main(String[] args) {
		Parametres parametres = new Parametres();
		// Reine à durée de vie courte (90 jours) pour observer la fin de la colonie
		parametres.setDureeVie(TypeRole.REINE, 90);

		Colonie colonie = new Colonie(parametres, new Random(42));
		colonie.ajouterFourmi(new Adulte(new Reine()));

		VueTexte vueTexte = new VueTexte(colonie);

		// Bilan initial au jour 0
		vueTexte.afficherBilan();

		// Progression par tranches de 30 jours jusqu'à la disparition complète
		while (colonie.getRecensement().getNombreTotal() > 0 && colonie.getJour() < JOURS_MAXIMUM) {
			colonie.avancer(JOURS_ENTRE_BILANS);
			vueTexte.afficherBilan();
		}
	}
}
