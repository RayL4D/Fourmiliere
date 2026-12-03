package fourmiliere.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

/**
 * Tests des ressources (étape 4, T1) : nourriture sur les cases, pose des
 * tas à la génération du terrain, stock de la colonie, paramètres.
 */
public class RessourcesTest {

	private Parametres parametres(int nombreSources, int quantiteParSource) {
		Parametres parametres = new Parametres();
		parametres.setLargeurGrille(30);
		parametres.setHauteurGrille(30);
		parametres.setRayonNid(3);
		parametres.setDensiteRochers(0.2);
		parametres.setNombreSources(nombreSources);
		parametres.setQuantiteParSource(quantiteParSource);
		return parametres;
	}

	private int compterCasesAvecNourriture(Grille grille) {
		int nombre = 0;
		for (int x = 0; x < grille.getLargeur(); x++) {
			for (int y = 0; y < grille.getHauteur(); y++) {
				if (grille.getCellule(new Position(x, y)).getNourriture() > 0) {
					nombre = nombre + 1;
				}
			}
		}
		return nombre;
	}

	// ---------- Nourriture d'une case ----------

	@Test
	public void testUneCaseNeuveNAPasDeNourriture() {
		Cellule cellule = new Cellule(new Position(0, 0), NatureCellule.TERRE);
		assertEquals(0, cellule.getNourriture());
	}

	@Test
	public void testOnNePrelevePasPlusQueCeQuIlYA() {
		Cellule cellule = new Cellule(new Position(0, 0), NatureCellule.TERRE);
		cellule.ajouterNourriture(3);

		assertEquals(2, cellule.prelever(2));
		assertEquals(1, cellule.getNourriture());
		assertEquals(1, cellule.prelever(5)); // il ne reste qu'une unité
		assertEquals(0, cellule.getNourriture());
		assertEquals(0, cellule.prelever(5)); // case vide : rien à prendre
	}

	@Test
	public void testDesQuantitesInvalidesSontRefusees() {
		Cellule cellule = new Cellule(new Position(0, 0), NatureCellule.TERRE);
		assertThrows(IllegalArgumentException.class, () -> cellule.ajouterNourriture(0));
		assertThrows(IllegalArgumentException.class, () -> cellule.prelever(0));
	}

	@Test
	public void testPasDeNourritureSurUnRocher() {
		Cellule rocher = new Cellule(new Position(0, 0), NatureCellule.ROCHER);
		assertThrows(IllegalStateException.class, () -> rocher.ajouterNourriture(5));
	}

	// ---------- Pose des tas à la génération ----------

	@Test
	public void testIlYAUnTasParSourceAvecLaBonneQuantite() {
		Grille grille = Grille.generer(this.parametres(12, 40), new Random(42));

		assertEquals(12, this.compterCasesAvecNourriture(grille));
		assertEquals(12 * 40, grille.getNourritureRestante());
	}

	@Test
	public void testLesTasSontToujoursSurDeLaTerre() {
		for (int graine = 0; graine < 20; graine++) {
			Grille grille = Grille.generer(this.parametres(30, 10), new Random(graine));
			for (int x = 0; x < grille.getLargeur(); x++) {
				for (int y = 0; y < grille.getHauteur(); y++) {
					Cellule cellule = grille.getCellule(new Position(x, y));
					if (cellule.getNourriture() > 0) {
						assertEquals(NatureCellule.TERRE, cellule.getNature());
					}
				}
			}
		}
	}

	@Test
	public void testSansSourceIlNYAAucuneNourriture() {
		Grille grille = Grille.generer(this.parametres(0, 40), new Random(42));
		assertEquals(0, grille.getNourritureRestante());
	}

	@Test
	public void testPlusDeSourcesQueDeCasesDeTerre() {
		// Grille 7 x 7 sans rocher : 49 cases dont 29 de nid, donc 20 de terre
		Parametres parametres = this.parametres(100, 5);
		parametres.setLargeurGrille(7);
		parametres.setHauteurGrille(7);
		parametres.setDensiteRochers(0);

		Grille grille = Grille.generer(parametres, new Random(42));

		assertEquals(20, this.compterCasesAvecNourriture(grille));
		assertEquals(20 * 5, grille.getNourritureRestante());
	}

	@Test
	public void testLaMemeGraineDonneLaMemeNourriture() {
		Grille premiere = Grille.generer(this.parametres(15, 10), new Random(7));
		Grille seconde = Grille.generer(this.parametres(15, 10), new Random(7));
		for (int x = 0; x < premiere.getLargeur(); x++) {
			for (int y = 0; y < premiere.getHauteur(); y++) {
				Position position = new Position(x, y);
				assertEquals(premiere.getCellule(position).getNourriture(),
						seconde.getCellule(position).getNourriture());
			}
		}
	}

	// ---------- Stock de la colonie ----------

	@Test
	public void testLeStockCommenceAZeroEtAugmenteAuDepot() {
		Colonie colonie = new Colonie(new Parametres(), new Random(42));
		assertEquals(0, colonie.getStockNourriture());

		colonie.deposerNourriture(3);
		colonie.deposerNourriture(2);

		assertEquals(5, colonie.getStockNourriture());
		assertThrows(IllegalArgumentException.class, () -> colonie.deposerNourriture(0));
	}

	// ---------- Paramètres ----------

	@Test
	public void testParametresDeNourritureParDefaut() {
		Parametres parametres = new Parametres();
		assertEquals(20, parametres.getNombreSources());
		assertEquals(50, parametres.getQuantiteParSource());
		assertEquals(1, parametres.getChargeOuvriere());
		assertEquals(100, parametres.getPasExploration());
	}

	@Test
	public void testParametresDeNourritureInvalidesRefuses() {
		Parametres parametres = new Parametres();
		assertThrows(IllegalArgumentException.class, () -> parametres.setNombreSources(-1));
		assertThrows(IllegalArgumentException.class, () -> parametres.setQuantiteParSource(0));
		assertThrows(IllegalArgumentException.class, () -> parametres.setChargeOuvriere(0));
		assertThrows(IllegalArgumentException.class, () -> parametres.setPasExploration(0));
	}

	// ---------- Activité (contrat pour T2) ----------

	@Test
	public void testLeCouvainEtLesAutresCategoriesNOntPasDActivite() {
		Colonie colonie = new Colonie(new Parametres(), new Random(42));
		Fourmi oeuf = colonie.ajouterFourmi(new Oeuf());
		Fourmi reine = colonie.ajouterFourmi(new Adulte(new Reine()));
		Fourmi soldat = colonie.ajouterFourmi(new Adulte(new Soldat()));

		assertFalse(oeuf.getTypeActivite().isPresent());
		assertFalse(reine.getTypeActivite().isPresent());
		assertFalse(soldat.getTypeActivite().isPresent());
		assertTrue(reine.getTypeRole().isPresent());
	}
}
