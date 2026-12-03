package fourmiliere.vue;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Random;

import org.junit.jupiter.api.Test;

import fourmiliere.modele.Adulte;
import fourmiliere.modele.Colonie;
import fourmiliere.modele.Oeuf;
import fourmiliere.modele.Ouvriere;
import fourmiliere.modele.Parametres;
import fourmiliere.modele.Reine;
import fourmiliere.modele.TypeRole;

public class VueTexteTest {

	@Test
	public void testLeBilanAfficheLesEffectifsDeLaColonie() {
		Colonie colonie = new Colonie();
		colonie.ajouterFourmi(new Adulte(new Reine()));
		colonie.ajouterFourmi(new Oeuf());
		colonie.ajouterFourmi(new Oeuf());

		// On écrit dans un tampon au lieu de la console pour pouvoir vérifier le texte
		ByteArrayOutputStream tampon = new ByteArrayOutputStream();
		VueTexte vueTexte = new VueTexte(colonie, new PrintStream(tampon));
		vueTexte.afficherBilan();
		String texteAffiche = tampon.toString();

		assertTrue(texteAffiche.contains("3 individus"));
		assertTrue(texteAffiche.contains("OEUF : 2"));
		assertTrue(texteAffiche.contains("REINE : 1"));
		assertTrue(texteAffiche.contains("SOLDAT : 0"));
		// Paramètres par défaut : 20 tas de 50 unités, rien encore rapporté
		assertTrue(texteAffiche.contains("Stock au nid : 0"));
		assertTrue(texteAffiche.contains("Reste sur le terrain : 1000"));
	}

	@Test
	public void testLeBilanIndiqueLeJourEtRemetLesCompteursAZero() {
		Parametres parametres = new Parametres();
		parametres.setOeufsParJour(2);
		parametres.setDureeVie(TypeRole.OUVRIERE, 3);
		Colonie colonie = new Colonie(parametres, new Random(42));

		ByteArrayOutputStream tampon = new ByteArrayOutputStream();
		VueTexte vueTexte = new VueTexte(colonie, new PrintStream(tampon));

		// Installation initiale : ne compte pas comme une naissance
		colonie.ajouterFourmi(new Adulte(new Reine()));
		colonie.ajouterFourmi(new Adulte(new Ouvriere()));

		// Sur 3 jours :
		// - Reine pond 2 oeufs/jour pendant 3 jours = 6 naissances
		// - Ouvrière meurt au jour 3 = 1 décès
		// - Les 2 oeufs du jour 1 ont 2 jours au jour 3 (pas encore larves) -> 0 transition
		colonie.avancer(3);

		vueTexte.afficherBilan();
		String premierBilan = tampon.toString();

		assertTrue(premierBilan.contains("jour 3"));
		assertTrue(premierBilan.contains("Naissances : 6"));
		assertTrue(premierBilan.contains("Changements de stade : 0"));
		assertTrue(premierBilan.contains("Décès : 1"));

		// Un second bilan immédiat doit montrer des compteurs remis à zéro
		tampon.reset();
		vueTexte.afficherBilan();
		String secondBilan = tampon.toString();

		assertTrue(secondBilan.contains("jour 3"));
		assertTrue(secondBilan.contains("Naissances : 0"));
		assertTrue(secondBilan.contains("Changements de stade : 0"));
		assertTrue(secondBilan.contains("Décès : 0"));
		assertFalse(secondBilan.contains("Naissances : 6"));
	}
}
