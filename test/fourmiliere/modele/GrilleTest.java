package fourmiliere.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

public class GrilleTest {

	private Grille petiteGrille() {
		return new Grille(10, 8, new Position(5, 4));
	}

	@Test
	public void testLaGrilleContientSeulementLesPositionsDansSesBornes() {
		Grille grille = petiteGrille();

		assertTrue(grille.contient(new Position(0, 0)));
		assertTrue(grille.contient(new Position(9, 7)));
		assertFalse(grille.contient(new Position(-1, 0)));
		assertFalse(grille.contient(new Position(10, 0)));
		assertFalse(grille.contient(new Position(0, 8)));
	}

	@Test
	public void testUneCaseHorsGrilleEstRefusee() {
		Grille grille = petiteGrille();

		assertThrows(IllegalArgumentException.class, () -> grille.getCellule(new Position(10, 0)));
	}

	@Test
	public void testChaqueCelluleConnaitSaPosition() {
		Grille grille = petiteGrille();
		Position position = new Position(3, 6);

		assertEquals(position, grille.getCellule(position).getPosition());
	}

	@Test
	public void testParDefautToutEstDeLaTerreAccessible() {
		Grille grille = petiteGrille();

		for (int x = 0; x < grille.getLargeur(); x++) {
			for (int y = 0; y < grille.getHauteur(); y++) {
				Cellule cellule = grille.getCellule(new Position(x, y));
				assertEquals(NatureCellule.TERRE, cellule.getNature());
				assertTrue(cellule.estAccessible());
			}
		}
	}

	@Test
	public void testUnRocherEtLeHorsGrilleSontInaccessibles() {
		Grille grille = petiteGrille();
		Position rocher = new Position(2, 2);
		grille.getCellule(rocher).setNature(NatureCellule.ROCHER);

		assertFalse(grille.estAccessible(rocher));
		assertFalse(grille.estAccessible(new Position(-1, 3)));
		assertTrue(grille.estAccessible(new Position(3, 3)));
	}

	@Test
	public void testAuCentreIlYAHuitVoisinesAccessibles() {
		assertEquals(8, petiteGrille().voisinesAccessibles(new Position(4, 4)).size());
	}

	@Test
	public void testDansUnCoinIlNYAQueTroisVoisines() {
		assertEquals(3, petiteGrille().voisinesAccessibles(new Position(0, 0)).size());
	}

	@Test
	public void testUnRocherNEstPasUneVoisineAccessible() {
		Grille grille = petiteGrille();
		grille.getCellule(new Position(1, 1)).setNature(NatureCellule.ROCHER);

		assertEquals(2, grille.voisinesAccessibles(new Position(0, 0)).size());
		assertFalse(grille.voisinesAccessibles(new Position(0, 0)).contains(new Position(1, 1)));
	}

	@Test
	public void testDesDimensionsOuUnNidInvalidesSontRefuses() {
		assertThrows(IllegalArgumentException.class, () -> new Grille(0, 5, new Position(0, 0)));
		assertThrows(IllegalArgumentException.class, () -> new Grille(5, -1, new Position(0, 0)));
		assertThrows(IllegalArgumentException.class, () -> new Grille(5, 5, new Position(7, 0)));
		assertThrows(IllegalArgumentException.class, () -> new Grille(5, 5, null));
	}

	@Test
	public void testLaGrilleGenereeALaTailleDesParametresEtLeNidAuCentre() {
		Parametres parametres = new Parametres();
		parametres.setLargeurGrille(21);
		parametres.setHauteurGrille(11);

		Grille grille = Grille.generer(parametres, new Random(1));

		assertEquals(21, grille.getLargeur());
		assertEquals(11, grille.getHauteur());
		assertEquals(new Position(10, 5), grille.getCentreNid());
	}
}
