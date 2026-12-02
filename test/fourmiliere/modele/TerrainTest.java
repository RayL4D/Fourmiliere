package fourmiliere.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

/**
 * Tests de la génération du terrain : nid au centre et rochers au hasard.
 */
public class TerrainTest {

	/**
	 * Compte les cases d'une nature donnée dans toute la grille.
	 */
	private int compter(Grille grille, NatureCellule nature) {
		int nombre = 0;
		for (int x = 0; x < grille.getLargeur(); x++) {
			for (int y = 0; y < grille.getHauteur(); y++) {
				if (grille.getCellule(new Position(x, y)).getNature() == nature) {
					nombre = nombre + 1;
				}
			}
		}
		return nombre;
	}

	/**
	 * Décrit tout le terrain en une chaîne (une lettre par case),
	 * pour comparer facilement deux terrains.
	 */
	private String decrire(Grille grille) {
		String description = "";
		for (int x = 0; x < grille.getLargeur(); x++) {
			for (int y = 0; y < grille.getHauteur(); y++) {
				description = description + grille.getCellule(new Position(x, y)).getNature().name().charAt(0);
			}
		}
		return description;
	}

	// ---------- Le nid ----------

	@Test
	public void testLeNidEstUnDisqueAuCentre() {
		Parametres parametres = new Parametres();
		parametres.setLargeurGrille(21);
		parametres.setHauteurGrille(21);
		parametres.setRayonNid(3);
		parametres.setDensiteRochers(0);

		Grille grille = Grille.generer(parametres, new Random(42));
		Position centre = grille.getCentreNid();

		assertEquals(new Position(10, 10), centre);
		assertEquals(NatureCellule.NID, grille.getCellule(centre).getNature());
		// À 3 cases en ligne droite : encore dans le nid
		assertEquals(NatureCellule.NID, grille.getCellule(new Position(13, 10)).getNature());
		assertEquals(NatureCellule.NID, grille.getCellule(new Position(10, 7)).getNature());
		// À 4 cases : en dehors
		assertEquals(NatureCellule.TERRE, grille.getCellule(new Position(14, 10)).getNature());
		// Le coin (13, 13) est à 3 cases en x et en y : 3² + 3² = 18 > 9, hors du disque
		assertEquals(NatureCellule.TERRE, grille.getCellule(new Position(13, 13)).getNature());
		// Un disque de rayon 3 sur une grille compte 29 cases
		assertEquals(29, this.compter(grille, NatureCellule.NID));
	}

	@Test
	public void testUnNidDeRayonZeroFaitUneSeuleCase() {
		Parametres parametres = new Parametres();
		parametres.setRayonNid(0);

		Grille grille = Grille.generer(parametres, new Random(42));

		assertEquals(1, this.compter(grille, NatureCellule.NID));
		assertEquals(NatureCellule.NID, grille.getCellule(grille.getCentreNid()).getNature());
	}

	@Test
	public void testUnNidTropGrandEstRefuse() {
		Parametres parametres = new Parametres();
		parametres.setLargeurGrille(10);
		parametres.setHauteurGrille(10);
		// Centre en (5, 5) : un rayon de 5 irait jusqu'à x = 10, hors de la grille
		parametres.setRayonNid(5);

		assertThrows(IllegalArgumentException.class, () -> Grille.generer(parametres, new Random(42)));
	}

	@Test
	public void testUnNidQuiToucheJusteLeBordEstAccepte() {
		Parametres parametres = new Parametres();
		parametres.setLargeurGrille(10);
		parametres.setHauteurGrille(10);
		parametres.setRayonNid(4); // de x = 1 à x = 9 : tient dans la grille

		Grille grille = Grille.generer(parametres, new Random(42));

		assertEquals(NatureCellule.NID, grille.getCellule(new Position(9, 5)).getNature());
	}

	@Test
	public void testUnNidTropHautEstRefuse() {
		Parametres parametres = new Parametres();
		parametres.setLargeurGrille(50);
		parametres.setHauteurGrille(6);
		parametres.setRayonNid(4); // centre en y = 3 : 3 - 4 < 0

		assertThrows(IllegalArgumentException.class, () -> Grille.generer(parametres, new Random(42)));
	}

	// ---------- Les rochers ----------

	@Test
	public void testSansDensiteIlNYAAucunRocher() {
		Parametres parametres = new Parametres();
		parametres.setDensiteRochers(0);

		Grille grille = Grille.generer(parametres, new Random(42));

		assertEquals(0, this.compter(grille, NatureCellule.ROCHER));
	}

	@Test
	public void testLaDensiteDeRochersEstRespecteeEnMoyenne() {
		Parametres parametres = new Parametres(); // grille 100 x 100
		parametres.setDensiteRochers(0.30);

		Grille grille = Grille.generer(parametres, new Random(42));

		int casesHorsNid = 100 * 100 - this.compter(grille, NatureCellule.NID);
		int rochers = this.compter(grille, NatureCellule.ROCHER);
		double proportion = (double) rochers / casesHorsNid;
		// On accepte 2 % d'écart autour des 30 % attendus
		assertTrue(proportion > 0.28 && proportion < 0.32, "proportion de rochers : " + proportion);
	}

	@Test
	public void testLeNidNAJamaisDeRocher() {
		Parametres parametres = new Parametres();
		parametres.setRayonNid(5);
		parametres.setDensiteRochers(0.99); // presque tout en rochers

		Grille grille = Grille.generer(parametres, new Random(42));

		// Toutes les cases du disque sont restées du nid (un disque de rayon 5 compte 81 cases)
		assertEquals(81, this.compter(grille, NatureCellule.NID));
		assertTrue(grille.estAccessible(grille.getCentreNid()));
	}

	// ---------- Reproductibilité ----------

	@Test
	public void testLaMemeGraineDonneLeMemeTerrain() {
		Parametres parametres = new Parametres();
		parametres.setDensiteRochers(0.2);

		Grille premiere = Grille.generer(parametres, new Random(7));
		Grille seconde = Grille.generer(parametres, new Random(7));

		assertEquals(this.decrire(premiere), this.decrire(seconde));
	}

	@Test
	public void testDesGrainesDifferentesDonnentDesTerrainsDifferents() {
		Parametres parametres = new Parametres();
		parametres.setDensiteRochers(0.2);

		Grille premiere = Grille.generer(parametres, new Random(1));
		Grille seconde = Grille.generer(parametres, new Random(2));

		assertNotEquals(this.decrire(premiere), this.decrire(seconde));
	}

	// ---------- Avec la colonie ----------

	@Test
	public void testLesFourmisCommencentSurUneCaseDuNid() {
		Parametres parametres = new Parametres();
		parametres.setDensiteRochers(0.5);
		Colonie colonie = new Colonie(parametres, new Random(42));

		Fourmi fourmi = colonie.ajouterFourmi(new Oeuf());

		Cellule caseDeDepart = colonie.getGrille().getCellule(fourmi.getPosition());
		assertEquals(NatureCellule.NID, caseDeDepart.getNature());
	}
}
