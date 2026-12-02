package fourmiliere.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class ParametresTest {

	@Test
	public void testLesDureesDeStadeParDefautSontCellesDeLEnonce() {
		Parametres parametres = new Parametres();

		assertEquals(3, parametres.getDureeOeuf());
		assertEquals(10, parametres.getDureeLarve());
		assertEquals(17, parametres.getDureeNymphe());
	}

	@Test
	public void testLaDureeDeVieParDefautDependDeLaCategorie() {
		Parametres parametres = new Parametres();

		assertTrue(parametres.getDureeVie(TypeRole.REINE) > parametres.getDureeVie(TypeRole.OUVRIERE));
		assertTrue(parametres.getDureeVie(TypeRole.OUVRIERE) > parametres.getDureeVie(TypeRole.SOLDAT));
		assertTrue(parametres.getDureeVie(TypeRole.SOLDAT) > parametres.getDureeVie(TypeRole.SEXUE));
	}

	@Test
	public void testParDefautLaReineNEstJamaisTireeAuSort() {
		Parametres parametres = new Parametres();

		assertEquals(0.0, parametres.getProportion(TypeRole.REINE));
		assertTrue(parametres.getProportion(TypeRole.OUVRIERE) > parametres.getProportion(TypeRole.SOLDAT));
	}

	@Test
	public void testLesParametresSontModifiables() {
		Parametres parametres = new Parametres();

		parametres.setDureeOeuf(5);
		parametres.setDureeLarve(8);
		parametres.setDureeNymphe(12);
		parametres.setOeufsParJour(0);
		parametres.setDureeVie(TypeRole.SOLDAT, 42);
		parametres.setProportion(TypeRole.SEXUE, 0.5);

		assertEquals(5, parametres.getDureeOeuf());
		assertEquals(8, parametres.getDureeLarve());
		assertEquals(12, parametres.getDureeNymphe());
		assertEquals(0, parametres.getOeufsParJour());
		assertEquals(42, parametres.getDureeVie(TypeRole.SOLDAT));
		assertEquals(0.5, parametres.getProportion(TypeRole.SEXUE));
	}

	@Test
	public void testLesValeursIncoherentesSontRefusees() {
		Parametres parametres = new Parametres();

		assertThrows(IllegalArgumentException.class, () -> parametres.setDureeOeuf(0));
		assertThrows(IllegalArgumentException.class, () -> parametres.setDureeLarve(-1));
		assertThrows(IllegalArgumentException.class, () -> parametres.setDureeNymphe(0));
		assertThrows(IllegalArgumentException.class, () -> parametres.setDureeVie(TypeRole.REINE, 0));
		assertThrows(IllegalArgumentException.class, () -> parametres.setOeufsParJour(-1));
		assertThrows(IllegalArgumentException.class, () -> parametres.setProportion(TypeRole.SOLDAT, -0.1));
	}

	@Test
	public void testUneValeurRefuseeNeModifiePasLeParametre() {
		Parametres parametres = new Parametres();

		assertThrows(IllegalArgumentException.class, () -> parametres.setDureeOeuf(-3));

		assertEquals(3, parametres.getDureeOeuf());
	}

	@Test
	public void testLeSeuilDAdultesPourLesSexues() {
		Parametres parametres = new Parametres();
		assertEquals(50, parametres.getSeuilAdultesPourSexues());

		parametres.setSeuilAdultesPourSexues(0);
		assertEquals(0, parametres.getSeuilAdultesPourSexues());

		assertThrows(IllegalArgumentException.class, () -> parametres.setSeuilAdultesPourSexues(-1));
	}

	@Test
	public void testLaGrilleParDefautCouvreEnviron200MetresAutourDuNid() {
		Parametres parametres = new Parametres();

		int demiLargeurEnMetres = parametres.getLargeurGrille() / 2 * parametres.getMetresParCellule();
		assertEquals(200, demiLargeurEnMetres);
		assertEquals(100, parametres.getPasParJour());
	}

	@Test
	public void testLesParametresSpatiauxSontModifiables() {
		Parametres parametres = new Parametres();

		parametres.setLargeurGrille(30);
		parametres.setHauteurGrille(20);
		parametres.setMetresParCellule(2);
		parametres.setRayonNid(0);
		parametres.setDensiteRochers(0);
		parametres.setPasParJour(1);

		assertEquals(30, parametres.getLargeurGrille());
		assertEquals(20, parametres.getHauteurGrille());
		assertEquals(2, parametres.getMetresParCellule());
		assertEquals(0, parametres.getRayonNid());
		assertEquals(0.0, parametres.getDensiteRochers());
		assertEquals(1, parametres.getPasParJour());
	}

	@Test
	public void testLesParametresSpatiauxIncoherentsSontRefuses() {
		Parametres parametres = new Parametres();

		assertThrows(IllegalArgumentException.class, () -> parametres.setLargeurGrille(0));
		assertThrows(IllegalArgumentException.class, () -> parametres.setHauteurGrille(-5));
		assertThrows(IllegalArgumentException.class, () -> parametres.setMetresParCellule(0));
		assertThrows(IllegalArgumentException.class, () -> parametres.setRayonNid(-1));
		assertThrows(IllegalArgumentException.class, () -> parametres.setDensiteRochers(-0.1));
		assertThrows(IllegalArgumentException.class, () -> parametres.setDensiteRochers(1));
		assertThrows(IllegalArgumentException.class, () -> parametres.setPasParJour(0));
	}
}
