package fourmiliere.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Optional;
import java.util.Random;

import org.junit.jupiter.api.Test;

/**
 * Tests du socle de l'étape 3 : position des fourmis, pas de déplacement,
 * lien entre pas et jours, accès des vues.
 *
 * Les faux stades ci-dessous testent le contrat Stade.seDeplacer sans
 * dépendre des vraies stratégies de déplacement (T3).
 */
public class PasEtPositionsTest {

	/** Faux stade qui avance d'une case vers la droite à chaque pas. */
	private static class StadeQuiAvanceADroite implements Stade {
		int pasFaits = 0;

		@Override
		public TypeStade getType() {
			return TypeStade.ADULTE;
		}

		@Override
		public Optional<Role> getRole() {
			return Optional.empty();
		}

		@Override
		public void passerUnJour(Fourmi fourmi, Colonie colonie) {
		}

		@Override
		public void seDeplacer(Fourmi fourmi, Colonie colonie) {
			this.pasFaits = this.pasFaits + 1;
			Position actuelle = fourmi.getPosition();
			fourmi.deplacer(new Position(actuelle.getX() + 1, actuelle.getY()));
		}
	}

	private Parametres parametres(int pasParJour) {
		Parametres parametres = new Parametres();
		parametres.setPasParJour(pasParJour);
		return parametres;
	}

	@Test
	public void testToutesLesFourmisCommencentAuCentreDuNid() {
		Colonie colonie = new Colonie(parametres(10), new Random(1));
		Position nid = colonie.getGrille().getCentreNid();

		assertEquals(nid, colonie.ajouterFourmi(new Oeuf()).getPosition());
		assertEquals(nid, colonie.ajouterFourmi(new Adulte(new Soldat())).getPosition());
	}

	@Test
	public void testLesOeufsPondusSontAuNid() {
		Colonie colonie = new Colonie(parametres(10), new Random(1));
		Fourmi oeuf = colonie.pondre();

		assertEquals(colonie.getGrille().getCentreNid(), oeuf.getPosition());
	}

	@Test
	public void testLaGrilleDeLaColonieSuitLesParametres() {
		Parametres parametres = parametres(10);
		parametres.setLargeurGrille(40);
		parametres.setHauteurGrille(30);
		Colonie colonie = new Colonie(parametres, new Random(1));

		assertEquals(40, colonie.getGrille().getLargeur());
		assertEquals(30, colonie.getGrille().getHauteur());
		assertEquals(new Position(20, 15), colonie.getGrille().getCentreNid());
	}

	@Test
	public void testUnJourPasseTousLesPasParJourPas() {
		Colonie colonie = new Colonie(parametres(10), new Random(1));

		colonie.avancerPas(9);
		assertEquals(0, colonie.getJour());
		assertEquals(9, colonie.getPas());

		colonie.avancerPas(1);
		assertEquals(1, colonie.getJour());
		assertEquals(10, colonie.getPas());

		colonie.avancerPas(20);
		assertEquals(3, colonie.getJour());
	}

	@Test
	public void testAvancerDeZeroPasNeChangeRienEtUnNombreNegatifEstRefuse() {
		Colonie colonie = new Colonie(parametres(10), new Random(1));

		colonie.avancerPas(0);
		assertEquals(0, colonie.getPas());
		assertThrows(IllegalArgumentException.class, () -> colonie.avancerPas(-1));
	}

	@Test
	public void testLeCycleDeVieSuitLeRythmeDesPas() {
		Colonie colonie = new Colonie(parametres(10), new Random(1));
		Fourmi fourmi = colonie.ajouterFourmi(new Oeuf());

		colonie.avancerPas(3 * 10 - 1);
		assertEquals(TypeStade.OEUF, fourmi.getTypeStade());

		colonie.avancerPas(1);
		assertEquals(TypeStade.LARVE, fourmi.getTypeStade());
		assertSame(fourmi, colonie.getFourmi(fourmi.getIdentifiant()).get());
	}

	@Test
	public void testChaqueFourmiFaitUnPasParPas() {
		Colonie colonie = new Colonie(parametres(100), new Random(1));
		StadeQuiAvanceADroite stade = new StadeQuiAvanceADroite();
		Fourmi fourmi = colonie.ajouterFourmi(stade);
		Position depart = fourmi.getPosition();

		colonie.avancerPas(3);

		assertEquals(3, stade.pasFaits);
		assertEquals(new Position(depart.getX() + 3, depart.getY()), fourmi.getPosition());
	}

	@Test
	public void testLeCouvainNeBougePas() {
		Colonie colonie = new Colonie(parametres(100), new Random(1));
		Fourmi oeuf = colonie.ajouterFourmi(new Oeuf());
		Fourmi larve = colonie.ajouterFourmi(new Larve());
		Fourmi nymphe = colonie.ajouterFourmi(new Nymphe());
		Position nid = colonie.getGrille().getCentreNid();

		colonie.avancerPas(50);

		assertEquals(nid, oeuf.getPosition());
		assertEquals(nid, larve.getPosition());
		assertEquals(nid, nymphe.getPosition());
	}

	@Test
	public void testUneFourmiMorteNeSeDeplacePlus() {
		Colonie colonie = new Colonie(parametres(100), new Random(1));
		StadeQuiAvanceADroite stade = new StadeQuiAvanceADroite();
		Fourmi fourmi = colonie.ajouterFourmi(stade);
		fourmi.mourir();
		Position avant = fourmi.getPosition();

		fourmi.seDeplacer(colonie);

		assertEquals(avant, fourmi.getPosition());
		assertEquals(0, stade.pasFaits);
	}

	@Test
	public void testUneFourmiNePeutPasPerdreSaPosition() {
		Fourmi fourmi = new Colonie(parametres(10), new Random(1)).ajouterFourmi(new Oeuf());

		assertThrows(IllegalArgumentException.class, () -> fourmi.deplacer(null));
	}

	@Test
	public void testLaListeDesFourmisEstUneCopieEnLectureSeule() {
		Colonie colonie = new Colonie(parametres(10), new Random(1));
		colonie.ajouterFourmi(new Oeuf());
		List<Fourmi> fourmis = colonie.getFourmis();

		assertThrows(UnsupportedOperationException.class, () -> fourmis.clear());

		colonie.ajouterFourmi(new Oeuf());
		assertEquals(1, fourmis.size());
		assertEquals(2, colonie.getFourmis().size());
	}
}
