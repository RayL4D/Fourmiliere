package fourmiliere.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

/**
 * Tests des déplacements (T3) : stratégies aléatoire et sur place,
 * déplacement des adultes, couvain et reine immobiles.
 */
public class DeplacementsTest {

	private static final int NOMBRE_TIRAGES = 1000;

	/** Catégorie fautive qui saute de deux cases vers la droite. */
	private static class RoleQuiSaute implements Role {
		@Override
		public TypeRole getType() {
			return TypeRole.OUVRIERE;
		}

		@Override
		public StrategieDeplacement deplacement() {
			return (actuelle, grille, hasard) -> new Position(actuelle.getX() + 2, actuelle.getY());
		}
	}

	/** Catégorie fautive qui va toujours sur la case de droite (rocher dans le test). */
	private static class RoleQuiVaADroite implements Role {
		@Override
		public TypeRole getType() {
			return TypeRole.OUVRIERE;
		}

		@Override
		public StrategieDeplacement deplacement() {
			return (actuelle, grille, hasard) -> new Position(actuelle.getX() + 1, actuelle.getY());
		}
	}

	private Grille grilleVide() {
		return new Grille(20, 20, new Position(10, 10));
	}

	private Parametres parametresSansRochers() {
		Parametres parametres = new Parametres();
		parametres.setDensiteRochers(0);
		parametres.setPasParJour(100);
		return parametres;
	}

	// --- DeplacementAleatoire ---

	@Test
	public void testLaFourmiVaToujoursSurUneVoisineAccessible() {
		Grille grille = grilleVide();
		Position depart = new Position(5, 5);
		Random hasard = new Random(3);
		StrategieDeplacement strategie = new DeplacementAleatoire();

		for (int i = 0; i < NOMBRE_TIRAGES; i++) {
			Position arrivee = strategie.prochainePosition(depart, grille, hasard);
			assertEquals(1, depart.distance(arrivee));
			assertTrue(grille.estAccessible(arrivee));
		}
	}

	@Test
	public void testLesHuitVoisinesSontAtteignables() {
		Grille grille = grilleVide();
		Position depart = new Position(5, 5);
		Random hasard = new Random(3);
		StrategieDeplacement strategie = new DeplacementAleatoire();
		Set<Position> atteintes = new HashSet<Position>();

		for (int i = 0; i < NOMBRE_TIRAGES; i++) {
			atteintes.add(strategie.prochainePosition(depart, grille, hasard));
		}

		assertEquals(8, atteintes.size());
	}

	@Test
	public void testLaFourmiNeSortPasDUnCoin() {
		Grille grille = grilleVide();
		Position coin = new Position(0, 0);
		Random hasard = new Random(3);
		StrategieDeplacement strategie = new DeplacementAleatoire();
		Set<Position> atteintes = new HashSet<Position>();

		for (int i = 0; i < NOMBRE_TIRAGES; i++) {
			Position arrivee = strategie.prochainePosition(coin, grille, hasard);
			assertTrue(grille.contient(arrivee));
			atteintes.add(arrivee);
		}

		assertEquals(3, atteintes.size());
	}

	@Test
	public void testLaFourmiEncercleeResteSurPlace() {
		Grille grille = grilleVide();
		Position centre = new Position(5, 5);
		for (Position voisine : centre.voisines()) {
			grille.getCellule(voisine).setNature(NatureCellule.ROCHER);
		}

		Position arrivee = new DeplacementAleatoire().prochainePosition(centre, grille, new Random(3));

		assertEquals(centre, arrivee);
	}

	@Test
	public void testMemeGraineMemeTrajet() {
		assertEquals(trajet(42), trajet(42));
	}

	private List<Position> trajet(long graine) {
		Grille grille = grilleVide();
		Random hasard = new Random(graine);
		StrategieDeplacement strategie = new DeplacementAleatoire();
		List<Position> trajet = new ArrayList<Position>();
		Position position = new Position(10, 10);
		for (int i = 0; i < 50; i++) {
			position = strategie.prochainePosition(position, grille, hasard);
			trajet.add(position);
		}
		return trajet;
	}

	// --- SurPlace ---

	@Test
	public void testSurPlaceNeBougeJamais() {
		Position depart = new Position(5, 5);

		assertEquals(depart, new SurPlace().prochainePosition(depart, grilleVide(), new Random(3)));
	}

	@Test
	public void testLesStrategiesSontPartageesEntreLesFourmis() {
		assertSame(new Soldat().deplacement(), new Sexue().deplacement());
		// Une ouvrière qui explore garde sa propre destination : pas de partage
		assertNotSame(new Ouvriere().deplacement(), new Ouvriere().deplacement());
		assertSame(new Reine().deplacement(), new Reine().deplacement());
	}

	// --- Déplacements dans la colonie ---

	@Test
	public void testLeCouvainEtLaReineRestentAuNid() {
		Colonie colonie = new Colonie(parametresSansRochers(), new Random(5));
		Position nid = colonie.getGrille().getCentreNid();
		List<Fourmi> immobiles = new ArrayList<Fourmi>();
		immobiles.add(colonie.ajouterFourmi(new Oeuf()));
		immobiles.add(colonie.ajouterFourmi(new Larve()));
		immobiles.add(colonie.ajouterFourmi(new Nymphe()));
		immobiles.add(colonie.ajouterFourmi(new Adulte(new Reine())));

		colonie.avancerPas(20);

		for (Fourmi fourmi : immobiles) {
			assertEquals(nid, fourmi.getPosition());
		}
	}

	@Test
	public void testLesAutresAdultesAvancentDUneCaseParPas() {
		Colonie colonie = new Colonie(parametresSansRochers(), new Random(5));
		List<Fourmi> mobiles = new ArrayList<Fourmi>();
		mobiles.add(colonie.ajouterFourmi(new Adulte(new Ouvriere())));
		mobiles.add(colonie.ajouterFourmi(new Adulte(new Soldat())));
		mobiles.add(colonie.ajouterFourmi(new Adulte(new Sexue())));

		for (int pas = 0; pas < 20; pas++) {
			List<Position> avant = new ArrayList<Position>();
			for (Fourmi fourmi : mobiles) {
				avant.add(fourmi.getPosition());
			}
			colonie.avancerPas();
			for (int i = 0; i < mobiles.size(); i++) {
				assertEquals(1, avant.get(i).distance(mobiles.get(i).getPosition()));
			}
		}
	}

	@Test
	public void testUneFourmiNeMarcheJamaisSurUnRocher() {
		Parametres parametres = new Parametres();
		parametres.setDensiteRochers(0.4);
		parametres.setPasParJour(1000);
		Colonie colonie = new Colonie(parametres, new Random(7));
		Fourmi ouvriere = colonie.ajouterFourmi(new Adulte(new Ouvriere()));

		for (int pas = 0; pas < 500; pas++) {
			colonie.avancerPas();
			assertTrue(colonie.getGrille().estAccessible(ouvriere.getPosition()));
		}
	}

	@Test
	public void testUneStrategieQuiSauteEstRefusee() {
		Colonie colonie = new Colonie(parametresSansRochers(), new Random(5));
		colonie.ajouterFourmi(new Adulte(new RoleQuiSaute()));

		assertThrows(IllegalStateException.class, () -> colonie.avancerPas());
	}

	@Test
	public void testUneStrategieQuiVaSurUnRocherEstRefusee() {
		Colonie colonie = new Colonie(parametresSansRochers(), new Random(5));
		Position nid = colonie.getGrille().getCentreNid();
		Position droite = new Position(nid.getX() + 1, nid.getY());
		colonie.getGrille().getCellule(droite).setNature(NatureCellule.ROCHER);
		colonie.ajouterFourmi(new Adulte(new RoleQuiVaADroite()));

		assertThrows(IllegalStateException.class, () -> colonie.avancerPas());
	}
}
