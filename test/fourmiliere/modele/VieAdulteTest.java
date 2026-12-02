package fourmiliere.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

/**
 * Tests de T3 : vie adulte, mort et ponte.
 *
 * Les durées de vie sont réduites dans les paramètres pour que les tests
 * restent courts.
 */
public class VieAdulteTest {

	private Parametres parametres() {
		Parametres parametres = new Parametres();
		parametres.setDureeVie(TypeRole.OUVRIERE, 5);
		parametres.setDureeVie(TypeRole.SOLDAT, 3);
		parametres.setDureeVie(TypeRole.REINE, 100);
		parametres.setDureeVie(TypeRole.SEXUE, 100);
		return parametres;
	}

	private Colonie nouvelleColonie(Parametres parametres) {
		return new Colonie(parametres, new Random(1));
	}

	@Test
	public void testUneOuvriereMeurtEnAtteignantSaDureeDeVie() {
		Colonie colonie = nouvelleColonie(parametres());
		Fourmi ouvriere = colonie.ajouterFourmi(new Adulte(new Ouvriere()));

		colonie.avancer(4); // durée de vie - 1
		assertTrue(ouvriere.estVivante());
		assertTrue(colonie.getFourmi(ouvriere.getIdentifiant()).isPresent());

		colonie.avancer(); // durée de vie atteinte
		assertFalse(ouvriere.estVivante());
		assertFalse(colonie.getFourmi(ouvriere.getIdentifiant()).isPresent());
	}

	@Test
	public void testLaDureeDeVieDependDeLaCategorie() {
		Colonie colonie = nouvelleColonie(parametres());
		Fourmi soldat = colonie.ajouterFourmi(new Adulte(new Soldat()));
		Fourmi ouvriere = colonie.ajouterFourmi(new Adulte(new Ouvriere()));

		colonie.avancer(3);

		assertFalse(soldat.estVivante());
		assertTrue(ouvriere.estVivante());
	}

	@Test
	public void testLaDureeDeVieSeCompteDepuisLePassageAdulte() {
		Colonie colonie = nouvelleColonie(parametres());
		Fourmi fourmi = colonie.ajouterFourmi(new Larve());
		colonie.avancer(10); // 10 jours avant de devenir adulte
		fourmi.changerStade(new Adulte(new Ouvriere()));

		colonie.avancer(4);
		assertTrue(fourmi.estVivante()); // âge 14, mais seulement 4 jours d'adulte

		colonie.avancer();
		assertFalse(fourmi.estVivante());
	}

	@Test
	public void testLaReinePondLeNombreDOeufsPrevu() {
		Parametres parametres = parametres();
		parametres.setOeufsParJour(3);
		Colonie colonie = nouvelleColonie(parametres);
		colonie.ajouterFourmi(new Adulte(new Reine()));

		colonie.avancer();

		assertEquals(3, colonie.getRecensement().getNombre(TypeStade.OEUF));
		assertEquals(4, colonie.getRecensement().getNombreTotal());
	}

	@Test
	public void testLesOeufsOntZeroJourLeJourDeLaPonte() {
		Parametres parametres = parametres();
		parametres.setOeufsParJour(2);
		Colonie colonie = nouvelleColonie(parametres);
		Fourmi reine = colonie.ajouterFourmi(new Adulte(new Reine()));

		colonie.avancer();

		// Les oeufs pondus ont les identifiants qui suivent celui de la reine
		for (int i = 1; i <= 2; i++) {
			Fourmi oeuf = colonie.getFourmi(reine.getIdentifiant() + i).get();
			assertEquals(TypeStade.OEUF, oeuf.getTypeStade());
			assertEquals(0, oeuf.getAge());
		}
	}

	@Test
	public void testAvecZeroOeufParJourRienNEstPondu() {
		Parametres parametres = parametres();
		parametres.setOeufsParJour(0);
		Colonie colonie = nouvelleColonie(parametres);
		colonie.ajouterFourmi(new Adulte(new Reine()));

		colonie.avancer(5);

		assertEquals(1, colonie.getRecensement().getNombreTotal());
	}

	@Test
	public void testSeuleLaReinePond() {
		Parametres parametres = parametres();
		parametres.setDureeVie(TypeRole.SOLDAT, 100);
		Colonie colonie = nouvelleColonie(parametres);
		colonie.ajouterFourmi(new Adulte(new Soldat()));
		colonie.ajouterFourmi(new Adulte(new Ouvriere()));
		colonie.ajouterFourmi(new Adulte(new Sexue()));

		colonie.avancer(2);

		assertEquals(3, colonie.getRecensement().getNombreTotal());
	}

	@Test
	public void testUneReineMorteNePondPlus() {
		Parametres parametres = parametres();
		parametres.setDureeVie(TypeRole.REINE, 2);
		parametres.setOeufsParJour(1);
		Colonie colonie = nouvelleColonie(parametres);
		Fourmi reine = colonie.ajouterFourmi(new Adulte(new Reine()));

		colonie.avancer(); // jour 1 : la reine pond un oeuf
		colonie.avancer(); // jour 2 : elle atteint sa durée de vie et meurt
		assertFalse(reine.estVivante());
		assertEquals(1, colonie.getRecensement().getNombreTotal());

		colonie.avancer(3);
		assertEquals(1, colonie.getRecensement().getNombreTotal());
	}
}
