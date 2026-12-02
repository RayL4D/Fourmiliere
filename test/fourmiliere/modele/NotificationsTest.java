package fourmiliere.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

/**
 * Tests de T4 : notifications aux écouteurs (naissance, changement de stade,
 * décès) et scénario complet de la ponte à la disparition de la colonie.
 */
public class NotificationsTest {

	/**
	 * Faux écouteur (« espion ») qui enregistre tous les évènements reçus.
	 */
	private static class EspionColonie implements EcouteurColonie {

		final List<Fourmi> naissances = new ArrayList<Fourmi>();
		final List<Fourmi> fourmisAyantChangeDeStade = new ArrayList<Fourmi>();
		final List<TypeStade> anciensStades = new ArrayList<TypeStade>();
		final List<Fourmi> deces = new ArrayList<Fourmi>();
		boolean presenteDansLaColonieLorsDuDeces = false;

		private final Colonie colonie;

		EspionColonie(Colonie colonie) {
			this.colonie = colonie;
		}

		@Override
		public void naissance(Fourmi fourmi) {
			this.naissances.add(fourmi);
		}

		@Override
		public void changementStade(Fourmi fourmi, TypeStade ancienStade) {
			this.fourmisAyantChangeDeStade.add(fourmi);
			this.anciensStades.add(ancienStade);
		}

		@Override
		public void deces(Fourmi fourmi) {
			this.deces.add(fourmi);
			// Vérifie que la fourmi a déjà été retirée au moment de la notification
			if (this.colonie.getFourmi(fourmi.getIdentifiant()).isPresent()) {
				this.presenteDansLaColonieLorsDuDeces = true;
			}
		}
	}

	private Colonie nouvelleColonie(Parametres parametres) {
		return new Colonie(parametres, new Random(42));
	}

	@Test
	public void testInstallationInitialeNEstPasUneNaissance() {
		Colonie colonie = nouvelleColonie(new Parametres());
		EspionColonie espion = new EspionColonie(colonie);
		colonie.ajouterEcouteur(espion);

		colonie.ajouterFourmi(new Adulte(new Reine()));
		colonie.ajouterFourmi(new Oeuf());
		colonie.ajouterFourmi(new Adulte(new Ouvriere()));

		assertEquals(0, espion.naissances.size());
	}

	@Test
	public void testLaPonteEstSignaleeCommeNaissance() {
		Parametres parametres = new Parametres();
		parametres.setOeufsParJour(2);
		Colonie colonie = nouvelleColonie(parametres);
		EspionColonie espion = new EspionColonie(colonie);
		colonie.ajouterEcouteur(espion);

		colonie.ajouterFourmi(new Adulte(new Reine()));
		assertEquals(0, espion.naissances.size());

		colonie.avancer();

		assertEquals(2, espion.naissances.size());
		assertEquals(TypeStade.OEUF, espion.naissances.get(0).getTypeStade());
		assertEquals(TypeStade.OEUF, espion.naissances.get(1).getTypeStade());
	}

	@Test
	public void testUnChangementDeStadeEstSignaleUneSeuleFois() {
		Colonie colonie = nouvelleColonie(new Parametres());
		EspionColonie espion = new EspionColonie(colonie);
		colonie.ajouterEcouteur(espion);

		Fourmi fourmi = colonie.ajouterFourmi(new Oeuf());

		// Jours 1 et 2 : pas de transition
		colonie.avancer(2);
		assertEquals(0, espion.fourmisAyantChangeDeStade.size());

		// Jour 3 : Oeuf -> Larve (1 seule notification)
		colonie.avancer();
		assertEquals(1, espion.fourmisAyantChangeDeStade.size());
		assertSame(fourmi, espion.fourmisAyantChangeDeStade.get(0));
		assertEquals(TypeStade.OEUF, espion.anciensStades.get(0));
		assertEquals(TypeStade.LARVE, fourmi.getTypeStade());

		// Jours 4 à 12 : pas de nouvelle transition
		colonie.avancer(9);
		assertEquals(1, espion.fourmisAyantChangeDeStade.size());

		// Jour 13 : Larve -> Nymphe
		colonie.avancer();
		assertEquals(2, espion.fourmisAyantChangeDeStade.size());
		assertEquals(TypeStade.LARVE, espion.anciensStades.get(1));

		// Jour 30 : Nymphe -> Adulte
		colonie.avancer(17);
		assertEquals(3, espion.fourmisAyantChangeDeStade.size());
		assertEquals(TypeStade.NYMPHE, espion.anciensStades.get(2));
		assertEquals(TypeStade.ADULTE, fourmi.getTypeStade());
	}

	@Test
	public void testLeDecesEstSignaleApresRetraitDeLaColonie() {
		Parametres parametres = new Parametres();
		parametres.setDureeVie(TypeRole.OUVRIERE, 2);
		Colonie colonie = nouvelleColonie(parametres);
		EspionColonie espion = new EspionColonie(colonie);
		colonie.ajouterEcouteur(espion);

		Fourmi ouvriere = colonie.ajouterFourmi(new Adulte(new Ouvriere()));

		colonie.avancer();
		assertEquals(0, espion.deces.size());

		colonie.avancer();
		assertEquals(1, espion.deces.size());
		assertSame(ouvriere, espion.deces.get(0));
		assertFalse(espion.presenteDansLaColonieLorsDuDeces);
	}

	@Test
	public void testScenarioCompletDeLaPonteALaDisparition() {
		Parametres parametres = new Parametres();
		parametres.setDureeVie(TypeRole.REINE, 15);
		parametres.setDureeVie(TypeRole.OUVRIERE, 20);
		parametres.setDureeVie(TypeRole.SOLDAT, 20);
		parametres.setDureeVie(TypeRole.SEXUE, 10);
		parametres.setOeufsParJour(2);

		Colonie colonie = nouvelleColonie(parametres);
		EspionColonie espion = new EspionColonie(colonie);
		colonie.ajouterEcouteur(espion);

		colonie.ajouterFourmi(new Adulte(new Reine()));

		int maxJours = 200;
		while (colonie.getRecensement().getNombreTotal() > 0 && colonie.getJour() < maxJours) {
			colonie.avancer();
		}

		// La colonie s'est bien développée puis complètement éteinte
		assertEquals(0, colonie.getRecensement().getNombreTotal());
		assertTrue(colonie.getJour() < maxJours);
		// La reine vit 15 jours (14 pontes de 2 oeufs = 28 naissances, mort au jour 15)
		assertEquals(28, espion.naissances.size());
		// 1 reine initiale + 28 fourmis nées = 29 décès au total
		assertEquals(29, espion.deces.size());
		// Chaque fourmi née a traversé 3 transitions (oeuf->larve->nymphe->adulte)
		assertEquals(28 * 3, espion.fourmisAyantChangeDeStade.size());
	}
}
