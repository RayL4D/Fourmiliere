package fourmiliere.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Optional;
import java.util.Random;

import org.junit.jupiter.api.Test;

/**
 * Tests des activités de l'ouvrière (étape 4, T2) : exploration, collecte,
 * retour et dépôt au nid (patron État).
 */
public class ActivitesTest {

	private Colonie colonie;
	private Fourmi fourmi;
	private Ouvriere ouvriere;

	/**
	 * Colonie sans rocher ni nourriture : chaque test pose sa nourriture.
	 * L'ouvrière commence au centre du nid (50, 50).
	 */
	private void preparer(int chargeOuvriere) {
		Parametres parametres = new Parametres();
		parametres.setDensiteRochers(0);
		parametres.setNombreSources(0);
		parametres.setChargeOuvriere(chargeOuvriere);
		this.colonie = new Colonie(parametres, new Random(42));
		this.ouvriere = new Ouvriere();
		this.fourmi = this.colonie.ajouterFourmi(new Adulte(this.ouvriere));
	}

	/** Place la fourmi sur une case, puis l'ouvrière réagit à cette case. */
	private void allerEn(Position position) {
		this.fourmi.deplacer(position);
		this.ouvriere.apresDeplacement(this.fourmi, this.colonie);
	}

	private Cellule cellule(Position position) {
		return this.colonie.getGrille().getCellule(position);
	}

	private Optional<TypeActivite> activite() {
		return this.fourmi.getTypeActivite();
	}

	@Test
	public void testUneNouvelleOuvriereExplore() {
		this.preparer(1);
		assertEquals(Optional.of(TypeActivite.EXPLORATION), this.activite());
	}

	@Test
	public void testSurUneCaseVideElleContinueDeChercher() {
		this.preparer(1);
		this.allerEn(new Position(70, 70));
		assertEquals(Optional.of(TypeActivite.EXPLORATION), this.activite());
	}

	@Test
	public void testSurDeLaNourritureElleRamasseEtRentre() {
		this.preparer(2);
		Position tas = new Position(70, 70);
		this.cellule(tas).ajouterNourriture(5);

		this.allerEn(tas);

		assertEquals(Optional.of(TypeActivite.RETOUR), this.activite());
		assertEquals(3, this.cellule(tas).getNourriture()); // 5 - charge de 2
	}

	@Test
	public void testElleNePrendPasPlusQueLeTas() {
		this.preparer(4);
		Position tas = new Position(70, 70);
		this.cellule(tas).ajouterNourriture(1);

		this.allerEn(tas);
		this.allerEn(this.colonie.getGrille().getCentreNid());

		assertEquals(0, this.cellule(tas).getNourriture());
		assertEquals(1, this.colonie.getStockNourriture()); // 1 seule unité rapportée
	}

	@Test
	public void testHorsDuNidElleGardeSaCharge() {
		this.preparer(1);
		Position tas = new Position(70, 70);
		this.cellule(tas).ajouterNourriture(5);

		this.allerEn(tas);
		this.allerEn(new Position(60, 60)); // case de terre vide, hors du nid
		this.allerEn(new Position(55, 55));

		assertEquals(Optional.of(TypeActivite.RETOUR), this.activite());
		assertEquals(0, this.colonie.getStockNourriture());
		assertEquals(4, this.cellule(tas).getNourriture()); // elle n'a rien repris en passant
	}

	@Test
	public void testAuNidElleDeposeEtRepartExplorer() {
		this.preparer(1);
		Position tas = new Position(70, 70);
		this.cellule(tas).ajouterNourriture(5);

		this.allerEn(tas);
		this.allerEn(new Position(52, 50)); // bord du nid (rayon 3)

		assertEquals(1, this.colonie.getStockNourriture());
		assertEquals(Optional.of(TypeActivite.EXPLORATION), this.activite());
	}

	@Test
	public void testDeuxAllersRetoursRapportentDeuxCharges() {
		this.preparer(1);
		Position tas = new Position(70, 70);
		this.cellule(tas).ajouterNourriture(5);
		Position nid = this.colonie.getGrille().getCentreNid();

		this.allerEn(tas);
		this.allerEn(nid);
		this.allerEn(tas);
		this.allerEn(nid);

		assertEquals(2, this.colonie.getStockNourriture());
		assertEquals(3, this.cellule(tas).getNourriture());
	}

	@Test
	public void testLOuvriereResteLaMemeFourmi() {
		this.preparer(1);
		Position tas = new Position(70, 70);
		this.cellule(tas).ajouterNourriture(5);
		int identifiant = this.fourmi.getIdentifiant();

		this.allerEn(tas);
		this.allerEn(this.colonie.getGrille().getCentreNid());

		assertSame(this.fourmi, this.colonie.getFourmi(identifiant).get());
		assertEquals(TypeStade.ADULTE, this.fourmi.getTypeStade());
		assertEquals(Optional.of(TypeRole.OUVRIERE), this.fourmi.getTypeRole());
	}

	@Test
	public void testChaqueOuvriereASaPropreActivite() {
		this.preparer(1);
		Ouvriere autre = new Ouvriere();
		this.colonie.ajouterFourmi(new Adulte(autre));
		Position tas = new Position(70, 70);
		this.cellule(tas).ajouterNourriture(5);

		this.allerEn(tas); // seule la première ouvrière trouve le tas

		assertEquals(Optional.of(TypeActivite.RETOUR), this.ouvriere.getTypeActivite());
		assertEquals(Optional.of(TypeActivite.EXPLORATION), autre.getTypeActivite());
	}

	@Test
	public void testLeDeplacementDependDeLActivite() {
		this.preparer(1);
		assertEquals(DeplacementExploration.class, this.ouvriere.deplacement().getClass());
		Position tas = new Position(70, 70);
		this.cellule(tas).ajouterNourriture(5);

		this.allerEn(tas);

		assertEquals(RetourAuNid.class, this.ouvriere.deplacement().getClass());
	}

	@Test
	public void testSansRienTrouverElleRentreBredouille() {
		this.preparer(1);
		this.colonie.getParametres().setPasExploration(3);

		this.allerEn(new Position(60, 60));
		this.allerEn(new Position(61, 60));
		assertEquals(Optional.of(TypeActivite.EXPLORATION), this.activite());
		this.allerEn(new Position(62, 60)); // 3e pas sans nourriture

		assertEquals(Optional.of(TypeActivite.RETOUR), this.activite());
		this.allerEn(this.colonie.getGrille().getCentreNid());
		assertEquals(0, this.colonie.getStockNourriture()); // rien à déposer
		assertEquals(Optional.of(TypeActivite.EXPLORATION), this.activite()); // elle repart
	}

	@Test
	public void testLeCompteDesPasRepartAZeroAChaqueSortie() {
		this.preparer(1);
		this.colonie.getParametres().setPasExploration(3);
		Position tas = new Position(70, 70);
		this.cellule(tas).ajouterNourriture(5);

		this.allerEn(new Position(60, 60));
		this.allerEn(tas); // trouvée au 2e pas
		this.allerEn(this.colonie.getGrille().getCentreNid());
		this.allerEn(new Position(60, 60));
		this.allerEn(new Position(61, 60));

		assertEquals(Optional.of(TypeActivite.EXPLORATION), this.activite());
	}

	@Test
	public void testUneChargeNegativeEstRefusee() {
		assertThrows(IllegalArgumentException.class, () -> new Retour(-1));
	}
}
