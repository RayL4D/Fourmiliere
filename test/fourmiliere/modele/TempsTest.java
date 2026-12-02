package fourmiliere.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.Random;

import org.junit.jupiter.api.Test;

/**
 * Tests du socle de l'étape 2 : avancement du temps, vieillissement,
 * ordre de la journée, retrait des mortes et ponte.
 *
 * Les faux stades ci-dessous permettent de tester ces règles sans dépendre
 * des vraies transitions (T2) ni de la vie adulte (T3).
 */
public class TempsTest {

	/** Faux stade qui compte combien de fois il a vécu une journée. */
	private static class StadeCompteur implements Stade {
		int joursVecus = 0;

		@Override
		public TypeStade getType() {
			return TypeStade.LARVE;
		}

		@Override
		public Optional<Role> getRole() {
			return Optional.empty();
		}

		@Override
		public void passerUnJour(Fourmi fourmi, Colonie colonie) {
			this.joursVecus = this.joursVecus + 1;
		}
	}

	/** Faux stade qui pond un oeuf chaque jour. */
	private static class StadeQuiPond extends StadeCompteur {
		@Override
		public void passerUnJour(Fourmi fourmi, Colonie colonie) {
			colonie.pondre();
		}
	}

	/** Faux stade qui meurt au bout d'un nombre de jours donné. */
	private static class StadeQuiMeurt extends StadeCompteur {
		private final int joursAvantMort;

		StadeQuiMeurt(int joursAvantMort) {
			this.joursAvantMort = joursAvantMort;
		}

		@Override
		public void passerUnJour(Fourmi fourmi, Colonie colonie) {
			super.passerUnJour(fourmi, colonie);
			if (this.joursVecus >= this.joursAvantMort) {
				fourmi.mourir();
			}
		}
	}

	private Colonie nouvelleColonie() {
		return new Colonie(new Parametres(), new Random(1));
	}

	@Test
	public void testUneNouvelleColonieEstAuJourZero() {
		assertEquals(0, nouvelleColonie().getJour());
	}

	@Test
	public void testAvancerFaitPasserLesJours() {
		Colonie colonie = nouvelleColonie();

		colonie.avancer();
		assertEquals(1, colonie.getJour());

		colonie.avancer(6);
		assertEquals(7, colonie.getJour());
	}

	@Test
	public void testAvancerDeZeroJourNeChangeRien() {
		Colonie colonie = nouvelleColonie();
		Fourmi fourmi = colonie.ajouterFourmi(new Oeuf());

		colonie.avancer(0);

		assertEquals(0, colonie.getJour());
		assertEquals(0, fourmi.getAge());
	}

	@Test
	public void testOnNePeutPasAvancerDUnNombreNegatifDeJours() {
		Colonie colonie = nouvelleColonie();

		assertThrows(IllegalArgumentException.class, () -> colonie.avancer(-1));
		assertEquals(0, colonie.getJour());
	}

	@Test
	public void testChaqueFourmiVieillitDUnJourParJour() {
		Colonie colonie = nouvelleColonie();
		Fourmi oeuf = colonie.ajouterFourmi(new Oeuf());
		Fourmi reine = colonie.ajouterFourmi(new Adulte(new Reine()));

		colonie.avancer(2);

		assertEquals(2, oeuf.getAge());
		assertEquals(2, reine.getAge());
	}

	@Test
	public void testLeStadeAgitUneFoisParJour() {
		Colonie colonie = nouvelleColonie();
		StadeCompteur stade = new StadeCompteur();
		colonie.ajouterFourmi(stade);

		colonie.avancer(5);

		assertEquals(5, stade.joursVecus);
	}

	@Test
	public void testUneFourmiPondueNeVitPasSaPremiereJournee() {
		Colonie colonie = nouvelleColonie();
		colonie.ajouterFourmi(new StadeQuiPond());

		colonie.avancer();

		// L'oeuf a été pondu pendant le jour 1 : il est là mais n'a pas encore vieilli
		Fourmi oeuf = colonie.getFourmi(2).get();
		assertEquals(TypeStade.OEUF, oeuf.getTypeStade());
		assertEquals(0, oeuf.getAge());
		assertEquals(2, colonie.getRecensement().getNombreTotal());
	}

	@Test
	public void testLaPonteChaqueJourFaitGrandirLaColonie() {
		Colonie colonie = nouvelleColonie();
		colonie.ajouterFourmi(new StadeQuiPond());

		colonie.avancer(3);

		assertEquals(3, colonie.getRecensement().getNombre(TypeStade.OEUF));
		assertEquals(4, colonie.getRecensement().getNombreTotal());
	}

	@Test
	public void testUneFourmiMorteEstRetireeEnFinDeJournee() {
		Colonie colonie = nouvelleColonie();
		Fourmi fourmi = colonie.ajouterFourmi(new StadeQuiMeurt(2));

		colonie.avancer();
		assertTrue(fourmi.estVivante());
		assertSame(fourmi, colonie.getFourmi(fourmi.getIdentifiant()).get());

		colonie.avancer();
		assertFalse(fourmi.estVivante());
		assertTrue(colonie.getFourmi(fourmi.getIdentifiant()).isEmpty());
		assertEquals(0, colonie.getRecensement().getNombreTotal());
	}

	@Test
	public void testUneFourmiMorteNeVieillitPlus() {
		Colonie colonie = nouvelleColonie();
		Fourmi fourmi = colonie.ajouterFourmi(new StadeQuiMeurt(1));
		colonie.avancer();

		fourmi.passerUnJour(colonie);

		assertEquals(1, fourmi.getAge());
	}

	@Test
	public void testLesAutresFourmisNeSontPasToucheesParUnDeces() {
		Colonie colonie = nouvelleColonie();
		colonie.ajouterFourmi(new StadeQuiMeurt(1));
		Fourmi survivante = colonie.ajouterFourmi(new Larve());

		colonie.avancer();

		assertEquals(1, colonie.getRecensement().getNombreTotal());
		assertSame(survivante, colonie.getFourmi(survivante.getIdentifiant()).get());
	}

	@Test
	public void testLaColonieUtiliseLesParametresDonnes() {
		Parametres parametres = new Parametres();
		Colonie colonie = new Colonie(parametres, new Random(1));

		assertSame(parametres, colonie.getParametres());
	}

	@Test
	public void testUneColonieSansParametresOuSansHasardEstRefusee() {
		assertThrows(IllegalArgumentException.class, () -> new Colonie(null, new Random()));
		assertThrows(IllegalArgumentException.class, () -> new Colonie(new Parametres(), null));
	}

	@Test
	public void testOnNePeutPasAbonnerUnEcouteurNull() {
		assertThrows(IllegalArgumentException.class, () -> nouvelleColonie().ajouterEcouteur(null));
	}

	@Test
	public void testUneFourmiEstVivanteASaCreation() {
		assertTrue(nouvelleColonie().ajouterFourmi(new Oeuf()).estVivante());
	}
}
