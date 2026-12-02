package fourmiliere.vue;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.Test;

import fourmiliere.modele.Adulte;
import fourmiliere.modele.Colonie;
import fourmiliere.modele.Oeuf;
import fourmiliere.modele.Reine;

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
	}
}
