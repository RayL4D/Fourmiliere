package fourmiliere.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

/**
 * Tests des règles de déplacement de l'étape 4 (T3) : exploration et retour
 * au nid, sur de petites grilles construites à la main.
 */
public class DeplacementsNourritureTest {

	private static final int NOMBRE_TIRAGES = 1000;

	/** Grille 30 x 30 tout en terre, nid en (10, 10). */
	private Grille grille() {
		return new Grille(30, 30, new Position(10, 10));
	}

	private void poserRocher(Grille grille, int x, int y) {
		grille.getCellule(new Position(x, y)).setNature(NatureCellule.ROCHER);
	}

	// --- Exploration ---

	@Test
	public void testLExplorationVaSurLaNourritureVoisine() {
		Grille grille = this.grille();
		Position depart = new Position(20, 20);
		Position tas = new Position(21, 19);
		grille.getCellule(tas).ajouterNourriture(5);
		Random hasard = new Random(3);
		StrategieDeplacement exploration = new DeplacementExploration();

		for (int i = 0; i < NOMBRE_TIRAGES; i++) {
			assertEquals(tas, exploration.prochainePosition(depart, grille, hasard));
		}
	}

	@Test
	public void testLExplorationSApprocheDeLaNourritureEnVue() {
		Grille grille = this.grille();
		Position tas = new Position(23, 22); // à 3 cases : en vue
		grille.getCellule(tas).ajouterNourriture(5);
		Random hasard = new Random(3);
		StrategieDeplacement exploration = new DeplacementExploration();
		Position position = new Position(20, 20);

		for (int pas = 1; pas <= 3; pas++) {
			position = exploration.prochainePosition(position, grille, hasard);
			assertEquals(3 - pas, position.distance(tas));
		}
	}

	@Test
	public void testLExplorationVaVersLeTasLePlusProche() {
		Grille grille = this.grille();
		Position proche = new Position(22, 20);
		grille.getCellule(proche).ajouterNourriture(5);
		grille.getCellule(new Position(17, 20)).ajouterNourriture(5);
		Random hasard = new Random(3);

		for (int i = 0; i < NOMBRE_TIRAGES; i++) {
			Position arrivee = new DeplacementExploration().prochainePosition(new Position(20, 20), grille, hasard);
			assertEquals(1, arrivee.distance(proche));
		}
	}

	@Test
	public void testAuDelaDeSaPerceptionElleNeVoitPasLaNourriture() {
		Grille grille = this.grille();
		Position depart = new Position(20, 20);
		grille.getCellule(new Position(20, 16)).ajouterNourriture(5); // à 4 cases, côté nid
		Random hasard = new Random(3);
		Set<Position> atteintes = new HashSet<Position>();

		for (int i = 0; i < NOMBRE_TIRAGES; i++) {
			atteintes.add(new DeplacementExploration().prochainePosition(depart, grille, hasard));
		}

		assertEquals(8, atteintes.size()); // marche au hasard, pas attirée par le tas
	}

	@Test
	public void testLExplorationSuitLaLigneDroiteVersSaDestination() {
		// Destination en (26, 13) depuis (10, 10) : pente de 3 / 16, loin des axes et des diagonales
		Grille grille = this.grille();
		Position depart = new Position(10, 10);
		Position destination = new Position(26, 13);
		StrategieDeplacement exploration = new DeplacementExploration(depart, destination);
		Random hasard = new Random(3);
		Position position = depart;
		int pasVersLaDestination = 0;

		for (int pas = 0; pas < 200 && !position.equals(destination); pas++) {
			Position suivante = exploration.prochainePosition(position, grille, hasard);
			if (suivante.distance(destination) < position.distance(destination)) {
				pasVersLaDestination = pasVersLaDestination + 1;
			}
			position = suivante;
		}

		assertEquals(destination, position);
		assertTrue(pasVersLaDestination >= 16);
	}

	@Test
	public void testSansHasardLeCheminEstUneLigneDroite() {
		// Le long du segment, elle ne s'en écarte jamais de plus d'une demi-case
		Grille grille = this.grille();
		Position depart = new Position(10, 10);
		Position destination = new Position(26, 13);
		DeplacementExploration exploration = new DeplacementExploration(depart, destination);
		Random sansHasard = new Random(3) {
			private static final long serialVersionUID = 1L;

			@Override
			public double nextDouble() {
				return 0; // toujours vers la destination
			}
		};
		Position position = depart;

		while (!position.equals(destination)) {
			position = exploration.prochainePosition(position, grille, sansHasard);
			double yIdeal = 10 + 3.0 * (position.getX() - 10) / 16;
			assertTrue(Math.abs(position.getY() - yIdeal) <= 0.5, "écart en " + position);
		}
	}

	@Test
	public void testLesOuvrieresNePartentPasEnCroix() {
		// 1000 sorties de 30 pas depuis le nid. On regarde la direction d'arrivée :
		// à ±10° près d'un axe, ou à ±10° près d'une diagonale.
		Grille grille = new Grille(101, 101, new Position(50, 50));
		Random hasard = new Random(3);
		int presDesAxes = 0;
		int presDesDiagonales = 0;

		for (int sortie = 0; sortie < 1000; sortie++) {
			StrategieDeplacement exploration = new DeplacementExploration();
			Position position = grille.getCentreNid();
			for (int pas = 0; pas < 30; pas++) {
				position = exploration.prochainePosition(position, grille, hasard);
			}
			double degres = Math.toDegrees(Math.atan2(position.getY() - 50, position.getX() - 50));
			double dansLeQuart = ((degres % 90) + 90) % 90; // 0 = axe, 45 = diagonale
			if (dansLeQuart < 10 || dansLeQuart > 80) {
				presDesAxes = presDesAxes + 1;
			} else if (dansLeQuart > 35 && dansLeQuart < 55) {
				presDesDiagonales = presDesDiagonales + 1;
			}
		}

		// Avec l'ancienne règle (« s'éloigner du nid ») : 75 % près des axes, 0 % près des diagonales
		assertTrue(presDesAxes < 300, "près des axes : " + presDesAxes);
		assertTrue(presDesDiagonales > 150, "près des diagonales : " + presDesDiagonales);
	}

	@Test
	public void testLExplorationGardeUnePartDeHasard() {
		Grille grille = this.grille();
		Position depart = new Position(15, 10);
		Random hasard = new Random(3);
		StrategieDeplacement exploration = new DeplacementExploration();
		Set<Position> atteintes = new HashSet<Position>();

		for (int i = 0; i < NOMBRE_TIRAGES; i++) {
			atteintes.add(exploration.prochainePosition(depart, grille, hasard));
		}

		assertEquals(8, atteintes.size()); // même les cases qui rapprochent du nid
	}

	@Test
	public void testLExplorationNeVaJamaisSurUnRocher() {
		Grille grille = this.grille();
		poserRocher(grille, 16, 9);
		poserRocher(grille, 16, 10);
		poserRocher(grille, 16, 11);
		Position depart = new Position(15, 10);
		Random hasard = new Random(3);
		StrategieDeplacement exploration = new DeplacementExploration();

		for (int i = 0; i < NOMBRE_TIRAGES; i++) {
			Position arrivee = exploration.prochainePosition(depart, grille, hasard);
			assertTrue(grille.estAccessible(arrivee));
			assertEquals(1, depart.distance(arrivee));
		}
	}

	@Test
	public void testEncercleeElleResteSurPlace() {
		Grille grille = this.grille();
		Position depart = new Position(20, 20);
		for (Position voisine : depart.voisines()) {
			poserRocher(grille, voisine.getX(), voisine.getY());
		}
		Random hasard = new Random(3);

		assertEquals(depart, new DeplacementExploration().prochainePosition(depart, grille, hasard));
		assertEquals(depart, new RetourAuNid().prochainePosition(depart, grille, hasard));
	}

	// --- Retour au nid ---

	@Test
	public void testLeRetourRapprocheToujoursDuNid() {
		Grille grille = this.grille();
		Random hasard = new Random(3);
		StrategieDeplacement retour = new RetourAuNid();

		for (int i = 0; i < NOMBRE_TIRAGES; i++) {
			Position depart = new Position(hasard.nextInt(30), hasard.nextInt(30));
			if (!depart.equals(grille.getCentreNid())) {
				Position arrivee = retour.prochainePosition(depart, grille, hasard);
				assertEquals(depart.distance(grille.getCentreNid()) - 1, arrivee.distance(grille.getCentreNid()));
			}
		}
	}

	@Test
	public void testLeRetourArriveAuNidEnLigneDroite() {
		Grille grille = this.grille();
		Position position = new Position(25, 22);
		Random hasard = new Random(3);
		StrategieDeplacement retour = new RetourAuNid();

		int pas = 0;
		while (!position.equals(grille.getCentreNid())) {
			position = retour.prochainePosition(position, grille, hasard);
			pas = pas + 1;
		}

		assertEquals(15, pas); // distance de départ : max(15, 12)
	}

	@Test
	public void testLeRetourContourneUnMurDeRochers() {
		// Un mur vertical de 7 rochers entre la fourmi et le nid
		Grille grille = this.grille();
		for (int y = 7; y <= 13; y++) {
			poserRocher(grille, 14, y);
		}
		Random hasard = new Random(3);
		StrategieDeplacement retour = new RetourAuNid();
		Position position = new Position(16, 10);

		int pas = 0;
		while (!position.equals(grille.getCentreNid()) && pas < 200) {
			Position suivante = retour.prochainePosition(position, grille, hasard);
			assertTrue(grille.estAccessible(suivante));
			assertTrue(position.distance(suivante) <= 1);
			position = suivante;
			pas = pas + 1;
		}

		assertEquals(grille.getCentreNid(), position, "toujours bloquée après " + pas + " pas");
	}
}
