package fourmiliere.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

/**
 * Tests des changements de stade : oeuf -> larve -> nymphe -> adulte.
 * Durées par défaut (énoncé) : oeuf 3 jours, larve 10 jours, nymphe 17 jours.
 */
public class TransitionsTest {

	/**
	 * Colonie avec les paramètres par défaut et une graine fixe
	 * (les résultats sont les mêmes à chaque lancement).
	 */
	private Colonie creerColonie() {
		return new Colonie(new Parametres(), new Random(42));
	}

	// ---------- Limites exactes de chaque stade ----------

	@Test
	public void testUnOeufResteOeufAvantTroisJours() {
		Colonie colonie = creerColonie();
		Fourmi fourmi = colonie.ajouterFourmi(new Oeuf());

		colonie.avancer(2);

		assertEquals(TypeStade.OEUF, fourmi.getTypeStade());
	}

	@Test
	public void testUnOeufDevientLarveAuTroisiemeJour() {
		Colonie colonie = creerColonie();
		Fourmi fourmi = colonie.ajouterFourmi(new Oeuf());

		colonie.avancer(3);

		assertEquals(TypeStade.LARVE, fourmi.getTypeStade());
	}

	@Test
	public void testUneLarveDevientNympheAuDixiemeJour() {
		Colonie colonie = creerColonie();
		Fourmi fourmi = colonie.ajouterFourmi(new Larve());

		colonie.avancer(9);
		assertEquals(TypeStade.LARVE, fourmi.getTypeStade());

		colonie.avancer(1);
		assertEquals(TypeStade.NYMPHE, fourmi.getTypeStade());
	}

	@Test
	public void testUneNympheDevientAdulteAuDixSeptiemeJour() {
		Colonie colonie = creerColonie();
		Fourmi fourmi = colonie.ajouterFourmi(new Nymphe());

		colonie.avancer(16);
		assertEquals(TypeStade.NYMPHE, fourmi.getTypeStade());

		colonie.avancer(1);
		assertEquals(TypeStade.ADULTE, fourmi.getTypeStade());
	}

	// ---------- Identité ----------

	@Test
	public void testCycleCompletLaFourmiResteLeMemeObjet() {
		Colonie colonie = creerColonie();
		Fourmi fourmi = colonie.ajouterFourmi(new Oeuf());
		int identifiant = fourmi.getIdentifiant();

		// 3 + 10 + 17 = 30 jours : la veille, elle est encore nymphe
		colonie.avancer(29);
		assertEquals(TypeStade.NYMPHE, fourmi.getTypeStade());

		colonie.avancer(1);
		assertEquals(TypeStade.ADULTE, fourmi.getTypeStade());

		// C'est toujours le même objet, avec le même identifiant et tout son âge
		assertSame(fourmi, colonie.getFourmi(identifiant).get());
		assertEquals(identifiant, fourmi.getIdentifiant());
		assertEquals(30, fourmi.getAge());
		assertEquals(1, colonie.getRecensement().getNombreTotal());
	}

	@Test
	public void testUnNouvelAdulteAUneCategorie() {
		Colonie colonie = creerColonie();
		Fourmi fourmi = colonie.ajouterFourmi(new Nymphe());

		colonie.avancer(17);

		assertTrue(fourmi.getTypeRole().isPresent());
	}

	@Test
	public void testLeCompteurDeJoursRepartAZeroAuNouveauStade() {
		Colonie colonie = creerColonie();
		Fourmi fourmi = colonie.ajouterFourmi(new Oeuf());

		colonie.avancer(3); // devient larve ce jour-là
		colonie.avancer(9); // 9 jours de larve : pas encore nymphe

		assertEquals(TypeStade.LARVE, fourmi.getTypeStade());
	}

	// ---------- Durées modifiées par les paramètres ----------

	@Test
	public void testLaDureeDuStadeVientDesParametres() {
		Parametres parametres = new Parametres();
		parametres.setDureeOeuf(5);
		Colonie colonie = new Colonie(parametres, new Random(42));
		Fourmi fourmi = colonie.ajouterFourmi(new Oeuf());

		colonie.avancer(4);
		assertEquals(TypeStade.OEUF, fourmi.getTypeStade());

		colonie.avancer(1);
		assertEquals(TypeStade.LARVE, fourmi.getTypeStade());
	}

	@Test
	public void testUneDureeRaccourcieEnCoursDeRouteEstPriseEnCompte() {
		Parametres parametres = new Parametres();
		Colonie colonie = new Colonie(parametres, new Random(42));
		Fourmi fourmi = colonie.ajouterFourmi(new Larve());

		colonie.avancer(7);
		parametres.setDureeLarve(5); // déjà 7 jours >= 5 : doit passer au jour suivant
		colonie.avancer(1);

		assertEquals(TypeStade.NYMPHE, fourmi.getTypeStade());
	}
}
