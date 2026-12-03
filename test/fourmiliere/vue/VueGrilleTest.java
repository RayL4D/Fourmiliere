package fourmiliere.vue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.util.Optional;
import java.util.Random;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import fourmiliere.modele.Adulte;
import fourmiliere.modele.Colonie;
import fourmiliere.modele.Grille;
import fourmiliere.modele.Larve;
import fourmiliere.modele.NatureCellule;
import fourmiliere.modele.Oeuf;
import fourmiliere.modele.Ouvriere;
import fourmiliere.modele.Parametres;
import fourmiliere.modele.Position;
import fourmiliere.modele.Reine;
import fourmiliere.modele.Soldat;
import fourmiliere.modele.TypeActivite;
import fourmiliere.modele.TypeRole;

/**
 * Tests de la vue graphique en mode sans écran (headless) : on construit
 * les composants Nicellipse sans jamais ouvrir de fenêtre.
 */
class VueGrilleTest {

	@BeforeAll
	static void modeSansEcran() {
		System.setProperty("java.awt.headless", "true");
	}

	private static Colonie petiteColonie() {
		Parametres parametres = new Parametres();
		parametres.setLargeurGrille(20);
		parametres.setHauteurGrille(20);
		parametres.setDensiteRochers(0.2);
		return new Colonie(parametres, new Random(42));
	}

	@Test
	void uneEllipseParAdulteEtPasPourLeCouvain() {
		Colonie colonie = petiteColonie();
		colonie.ajouterFourmi(new Adulte(new Reine()));
		colonie.ajouterFourmi(new Adulte(new Ouvriere()));
		colonie.ajouterFourmi(new Adulte(new Soldat()));
		colonie.ajouterFourmi(new Oeuf());
		colonie.ajouterFourmi(new Larve());

		VueGrille vue = new VueGrille(colonie);

		assertEquals(3, vue.getNombreEllipses());
		assertTrue(vue.getTexteCouvain().contains("Couvain : 2"));
	}

	@Test
	void leTerrainEstColorieSelonLaNatureDesCases() {
		Colonie colonie = petiteColonie();
		VueGrille vue = new VueGrille(colonie);
		Grille grille = colonie.getGrille();

		int casesDeNourriture = 0;
		for (int x = 0; x < grille.getLargeur(); x++) {
			for (int y = 0; y < grille.getHauteur(); y++) {
				Position position = new Position(x, y);
				int nourriture = grille.getCellule(position).getNourriture();
				if (nourriture > 0) {
					casesDeNourriture = casesDeNourriture + 1;
					assertEquals(VueGrille.couleurNourriture(nourriture, nourriture), vue.getCouleurCase(position));
				} else {
					assertEquals(VueGrille.getCouleur(grille.getCellule(position).getNature()), vue.getCouleurCase(position));
				}
			}
		}
		assertEquals(colonie.getParametres().getNombreSources(), casesDeNourriture);
	}

	@Test
	void unTasPalitQuandIlSEpuiseEtDisparaitQuandIlEstVide() {
		Color terre = VueGrille.getCouleur(NatureCellule.TERRE);
		Color plein = VueGrille.couleurNourriture(50, 50);
		Color moitie = VueGrille.couleurNourriture(25, 50);

		assertNotEquals(terre, plein);
		assertTrue(plein.getGreen() - plein.getRed() > moitie.getGreen() - moitie.getRed());
		assertEquals(terre, VueGrille.couleurNourriture(0, 50));
	}

	@Test
	void uneOuvriereQuiRentreChangeDeCouleur() {
		Color exploratrice = VueGrille.couleurFourmi(TypeRole.OUVRIERE, Optional.of(TypeActivite.EXPLORATION));
		Color chargee = VueGrille.couleurFourmi(TypeRole.OUVRIERE, Optional.of(TypeActivite.RETOUR));

		assertEquals(VueGrille.couleurFourmi(TypeRole.OUVRIERE, Optional.empty()), exploratrice);
		assertNotEquals(exploratrice, chargee);
	}

	@Test
	void lePanneauAfficheLeStockDuNid() {
		VueGrille vue = new VueGrille(petiteColonie());
		assertEquals("Au nid : 0", vue.getTexteStock());
	}

	@Test
	void rafraichirNeModifiePasLeModele() {
		Colonie colonie = petiteColonie();
		colonie.ajouterFourmi(new Adulte(new Reine()));
		VueGrille vue = new VueGrille(colonie);

		vue.rafraichir();
		vue.rafraichir();

		assertEquals(0, colonie.getPas());
		assertEquals(0, colonie.getJour());
		assertEquals(1, colonie.getRecensement().getNombreTotal());
	}

	@Test
	void laVueSuitLeModeleQuandLaSimulationAvance() {
		Parametres parametres = new Parametres();
		parametres.setLargeurGrille(20);
		parametres.setHauteurGrille(20);
		parametres.setDureeVie(fourmiliere.modele.TypeRole.OUVRIERE, 1);
		Colonie colonie = new Colonie(parametres, new Random(42));
		colonie.ajouterFourmi(new Adulte(new Ouvriere()));
		VueGrille vue = new VueGrille(colonie);
		assertEquals(1, vue.getNombreEllipses());

		// L'ouvrière meurt au bout d'un jour : son ellipse doit disparaître
		colonie.avancerPas(parametres.getPasParJour());
		vue.rafraichir();

		assertEquals(0, vue.getNombreEllipses());
		assertEquals("Jour 1", vue.getTexteJour());
	}
}
