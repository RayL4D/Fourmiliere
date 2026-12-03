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
	public void testLExplorationEloigneDuNidEnMoyenne() {
		Grille grille = this.grille();
		Position depart = new Position(15, 10); // à 5 cases à droite du nid
		Random hasard = new Random(3);
		StrategieDeplacement exploration = new DeplacementExploration();
		int eloignements = 0;

		for (int i = 0; i < NOMBRE_TIRAGES; i++) {
			Position arrivee = exploration.prochainePosition(depart, grille, hasard);
			if (arrivee.distance(grille.getCentreNid()) > depart.distance(grille.getCentreNid())) {
				eloignements = eloignements + 1;
			}
		}

		// 3 voisines sur 8 éloignent : 37 % au hasard, environ 81 % avec la préférence
		assertTrue(eloignements > 700, "éloignements : " + eloignements);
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
