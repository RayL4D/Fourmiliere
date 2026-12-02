package fourmiliere.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class FourmiTest {

	@Test
	public void testCreationFourmi() {
		Larve larve = new Larve();
		Fourmi fourmi = new Fourmi(7, larve);

		assertEquals(7, fourmi.getIdentifiant());
		assertEquals(0, fourmi.getAge());
		assertSame(larve, fourmi.getStade());
		assertEquals(TypeStade.LARVE, fourmi.getStade().getType());
	}

	@Test
	public void testUneFourmiNonAdulteNAPasDeCategorie() {
		Fourmi oeuf = new Fourmi(1, new Oeuf());
		Fourmi larve = new Fourmi(2, new Larve());
		Fourmi nymphe = new Fourmi(3, new Nymphe());

		assertFalse(oeuf.estAdulte());
		assertFalse(larve.estAdulte());
		assertFalse(nymphe.estAdulte());

		assertNull(oeuf.getStade().getRole());
		assertNull(larve.getStade().getRole());
		assertNull(nymphe.getStade().getRole());
	}

	@Test
	public void testUnAdulteAUneCategorie() {
		Fourmi fourmi = new Fourmi(1, new Adulte(new Ouvriere()));

		assertTrue(fourmi.estAdulte());
		assertEquals(TypeRole.OUVRIERE, fourmi.getStade().getRole().getType());
	}

	@Test
	public void testChangerDeStadeConserveLaMemeFourmi() {
		Fourmi fourmi = new Fourmi(5, new Oeuf());
		fourmi.setAge(3);

		fourmi.setStade(new Larve());

		assertEquals(TypeStade.LARVE, fourmi.getStade().getType());
		assertEquals(5, fourmi.getIdentifiant());
		assertEquals(3, fourmi.getAge());
	}

	@Test
	public void testUnAdulteSansCategorieEstRefuse() {
		assertThrows(IllegalArgumentException.class, () -> new Adulte(null));
	}

	@Test
	public void testUneFourmiSansStadeEstRefusee() {
		assertThrows(IllegalArgumentException.class, () -> new Fourmi(1, null));
	}

	@Test
	public void testOnNePeutPasEnleverLeStadeDUneFourmi() {
		Fourmi fourmi = new Fourmi(1, new Oeuf());
		assertThrows(IllegalArgumentException.class, () -> fourmi.setStade(null));
	}
}
