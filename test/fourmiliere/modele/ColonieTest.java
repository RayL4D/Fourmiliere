package fourmiliere.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class ColonieTest {

	@Test
	public void testUneColonieVideNAAucuneFourmi() {
		Colonie colonie = new Colonie();
		Recensement recensement = colonie.getRecensement();

		assertEquals(0, recensement.getNombreTotal());
		for (TypeStade typeStade : TypeStade.values()) {
			assertEquals(0, recensement.getNombre(typeStade));
		}
		for (TypeRole typeRole : TypeRole.values()) {
			assertEquals(0, recensement.getNombre(typeRole));
		}
	}

	@Test
	public void testChaqueFourmiRecoitUnIdentifiantDifferent() {
		Colonie colonie = new Colonie();
		Fourmi premiereFourmi = colonie.ajouterFourmi(new Oeuf());
		Fourmi deuxiemeFourmi = colonie.ajouterFourmi(new Oeuf());

		assertNotEquals(premiereFourmi.getIdentifiant(), deuxiemeFourmi.getIdentifiant());
	}

	@Test
	public void testLeRecensementCompteParStadeEtParCategorie() {
		Colonie colonie = new Colonie();
		colonie.ajouterFourmi(new Adulte(new Reine()));
		colonie.ajouterFourmi(new Oeuf());
		colonie.ajouterFourmi(new Oeuf());
		colonie.ajouterFourmi(new Larve());
		colonie.ajouterFourmi(new Nymphe());
		colonie.ajouterFourmi(new Adulte(new Ouvriere()));
		colonie.ajouterFourmi(new Adulte(new Ouvriere()));
		colonie.ajouterFourmi(new Adulte(new Soldat()));

		Recensement recensement = colonie.getRecensement();

		assertEquals(8, recensement.getNombreTotal());
		assertEquals(2, recensement.getNombre(TypeStade.OEUF));
		assertEquals(1, recensement.getNombre(TypeStade.LARVE));
		assertEquals(1, recensement.getNombre(TypeStade.NYMPHE));
		assertEquals(4, recensement.getNombre(TypeStade.ADULTE));
		assertEquals(1, recensement.getNombre(TypeRole.REINE));
		assertEquals(2, recensement.getNombre(TypeRole.OUVRIERE));
		assertEquals(1, recensement.getNombre(TypeRole.SOLDAT));
		assertEquals(0, recensement.getNombre(TypeRole.SEXUE));
	}

	@Test
	public void testLesCategoriesNeComptentQueLesAdultes() {
		Colonie colonie = new Colonie();
		colonie.ajouterFourmi(new Larve());
		colonie.ajouterFourmi(new Adulte(new Sexue()));

		Recensement recensement = colonie.getRecensement();

		int totalCategories = 0;
		for (TypeRole typeRole : TypeRole.values()) {
			totalCategories = totalCategories + recensement.getNombre(typeRole);
		}
		assertEquals(recensement.getNombre(TypeStade.ADULTE), totalCategories);
	}

	@Test
	public void testUnRecensementNeChangePlusApresSaCreation() {
		Colonie colonie = new Colonie();
		colonie.ajouterFourmi(new Oeuf());
		Recensement ancienRecensement = colonie.getRecensement();

		colonie.ajouterFourmi(new Oeuf());

		assertEquals(1, ancienRecensement.getNombreTotal());
		assertEquals(2, colonie.getRecensement().getNombreTotal());
	}

	@Test
	public void testOnRetrouveUneFourmiParSonIdentifiant() {
		Colonie colonie = new Colonie();
		colonie.ajouterFourmi(new Oeuf());
		Fourmi larve = colonie.ajouterFourmi(new Larve());

		assertSame(larve, colonie.getFourmi(larve.getIdentifiant()).get());
		assertTrue(colonie.getFourmi(99).isEmpty());
	}
}
