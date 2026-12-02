package fourmiliere.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class FourmiTest {

	@Test
	public void testCreationFourmi() {
		Colonie colonie = new Colonie();
		Fourmi fourmi = colonie.ajouterFourmi(new Larve());

		assertEquals(1, fourmi.getIdentifiant());
		assertEquals(0, fourmi.getAge());
		assertEquals(TypeStade.LARVE, fourmi.getTypeStade());
	}

	@Test
	public void testUneFourmiNonAdulteNAPasDeCategorie() {
		Colonie colonie = new Colonie();

		assertTrue(colonie.ajouterFourmi(new Oeuf()).getTypeRole().isEmpty());
		assertTrue(colonie.ajouterFourmi(new Larve()).getTypeRole().isEmpty());
		assertTrue(colonie.ajouterFourmi(new Nymphe()).getTypeRole().isEmpty());
	}

	@Test
	public void testUnAdulteAUneCategorie() {
		Colonie colonie = new Colonie();
		Fourmi fourmi = colonie.ajouterFourmi(new Adulte(new Ouvriere()));

		assertEquals(TypeStade.ADULTE, fourmi.getTypeStade());
		assertEquals(TypeRole.OUVRIERE, fourmi.getTypeRole().get());
	}

	@Test
	public void testChangerDeStadeConserveLaMemeFourmi() {
		Colonie colonie = new Colonie();
		Fourmi fourmi = colonie.ajouterFourmi(new Nymphe());
		int identifiant = fourmi.getIdentifiant();

		fourmi.changerStade(new Adulte(new Soldat()));

		// La colonie contient toujours le même objet, pas une copie
		assertSame(fourmi, colonie.getFourmi(identifiant).get());
		assertEquals(identifiant, fourmi.getIdentifiant());
		assertEquals(TypeStade.ADULTE, fourmi.getTypeStade());
		assertEquals(TypeRole.SOLDAT, fourmi.getTypeRole().get());
		assertEquals(1, colonie.getRecensement().getNombreTotal());
		assertEquals(1, colonie.getRecensement().getNombre(TypeRole.SOLDAT));
	}

	@Test
	public void testUnAdulteSansCategorieEstRefuse() {
		assertThrows(IllegalArgumentException.class, () -> new Adulte(null));
	}

	@Test
	public void testUneFourmiSansStadeEstRefusee() {
		Colonie colonie = new Colonie();
		assertThrows(IllegalArgumentException.class, () -> colonie.ajouterFourmi(null));
	}

	@Test
	public void testOnNePeutPasEnleverLeStadeDUneFourmi() {
		Fourmi fourmi = new Colonie().ajouterFourmi(new Oeuf());
		assertThrows(IllegalArgumentException.class, () -> fourmi.changerStade(null));
		assertEquals(TypeStade.OEUF, fourmi.getTypeStade());
	}
}
