package fourmiliere.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

/**
 * Tests du tirage de la catégorie d'un nouvel adulte.
 */
public class AttributionRolesTest {

	/**
	 * Paramètres où toutes les proportions valent 0 : chaque test
	 * met ensuite seulement celles dont il a besoin.
	 */
	private Parametres creerParametresSansProportion() {
		Parametres parametres = new Parametres();
		for (TypeRole typeRole : TypeRole.values()) {
			parametres.setProportion(typeRole, 0);
		}
		return parametres;
	}

	@Test
	public void testUneSeuleCategoriePossibleEstToujoursChoisie() {
		Parametres parametres = this.creerParametresSansProportion();
		parametres.setProportion(TypeRole.SOLDAT, 1);
		AttributionRoles attribution = new AttributionRoles(parametres, new Random(42));

		for (int i = 0; i < 100; i++) {
			assertEquals(TypeRole.SOLDAT, attribution.choisirRole(100).getType());
		}
	}

	@Test
	public void testLesProportionsSontRespecteesEnMoyenne() {
		// Proportions par défaut : 80 % ouvrières, 15 % soldats, 5 % sexués
		AttributionRoles attribution = new AttributionRoles(new Parametres(), new Random(42));
		int nombreTirages = 10000;
		int nombreOuvrieres = 0;
		int nombreSoldats = 0;
		int nombreSexues = 0;
		int nombreReines = 0;

		for (int i = 0; i < nombreTirages; i++) {
			TypeRole typeRole = attribution.choisirRole(1000).getType();
			if (typeRole == TypeRole.OUVRIERE) {
				nombreOuvrieres = nombreOuvrieres + 1;
			} else if (typeRole == TypeRole.SOLDAT) {
				nombreSoldats = nombreSoldats + 1;
			} else if (typeRole == TypeRole.SEXUE) {
				nombreSexues = nombreSexues + 1;
			} else {
				nombreReines = nombreReines + 1;
			}
		}

		// On accepte un écart de 2 % autour de la proportion attendue
		assertTrue(nombreOuvrieres > 7800 && nombreOuvrieres < 8200, "ouvrières : " + nombreOuvrieres);
		assertTrue(nombreSoldats > 1300 && nombreSoldats < 1700, "soldats : " + nombreSoldats);
		assertTrue(nombreSexues > 300 && nombreSexues < 700, "sexués : " + nombreSexues);
		// Proportion de la reine à 0 par défaut : jamais tirée
		assertEquals(0, nombreReines);
	}

	@Test
	public void testLaMemeGraineDonneLesMemesTirages() {
		AttributionRoles premiere = new AttributionRoles(new Parametres(), new Random(7));
		AttributionRoles seconde = new AttributionRoles(new Parametres(), new Random(7));

		for (int i = 0; i < 200; i++) {
			assertEquals(premiere.choisirRole(1000).getType(), seconde.choisirRole(1000).getType());
		}
	}

	@Test
	public void testDesGrainesDifferentesDonnentDesTiragesDifferents() {
		AttributionRoles premiere = new AttributionRoles(new Parametres(), new Random(1));
		AttributionRoles seconde = new AttributionRoles(new Parametres(), new Random(2));

		String suitePremiere = "";
		String suiteSeconde = "";
		for (int i = 0; i < 200; i++) {
			suitePremiere = suitePremiere + premiere.choisirRole(1000).getType() + ",";
			suiteSeconde = suiteSeconde + seconde.choisirRole(1000).getType() + ",";
		}
		assertNotEquals(suitePremiere, suiteSeconde);
	}

	@Test
	public void testToutesLesProportionsAZeroLeveUneException() {
		AttributionRoles attribution = new AttributionRoles(this.creerParametresSansProportion(), new Random(42));

		assertThrows(IllegalStateException.class, () -> attribution.choisirRole(100));
	}

	@Test
	public void testPasDeSexuesDansUneJeuneColonie() {
		Parametres parametres = this.creerParametresSansProportion();
		parametres.setProportion(TypeRole.OUVRIERE, 1);
		parametres.setProportion(TypeRole.SEXUE, 1);
		AttributionRoles attribution = new AttributionRoles(parametres, new Random(42));

		// 49 adultes, seuil de 50 : jamais de sexué
		for (int i = 0; i < 1000; i++) {
			assertEquals(TypeRole.OUVRIERE, attribution.choisirRole(49).getType());
		}
	}

	@Test
	public void testDesSexuesApparaissentAuSeuil() {
		Parametres parametres = this.creerParametresSansProportion();
		parametres.setProportion(TypeRole.SEXUE, 1);
		AttributionRoles attribution = new AttributionRoles(parametres, new Random(42));

		// Exactement 50 adultes : le seuil est atteint
		assertEquals(TypeRole.SEXUE, attribution.choisirRole(50).getType());
	}

	@Test
	public void testSiSeulsLesSexuesSontPossiblesLeSeuilEstIgnore() {
		Parametres parametres = this.creerParametresSansProportion();
		parametres.setProportion(TypeRole.SEXUE, 1);
		AttributionRoles attribution = new AttributionRoles(parametres, new Random(42));

		// Colonie jeune, mais aucune autre catégorie possible : on ne bloque pas la simulation
		assertEquals(TypeRole.SEXUE, attribution.choisirRole(10).getType());
	}

	@Test
	public void testUneJeuneColonieOuSeulsLesSexuesSontPossiblesContinueDeVivre() {
		Parametres parametres = this.creerParametresSansProportion();
		parametres.setProportion(TypeRole.SEXUE, 1);
		Colonie colonie = new Colonie(parametres, new Random(42));
		Fourmi fourmi = colonie.ajouterFourmi(new Nymphe());

		colonie.avancer(17);

		assertEquals(TypeRole.SEXUE, fourmi.getTypeRole().get());
	}

	@Test
	public void testChaqueTypeCreeLaBonneCategorie() {
		for (TypeRole typeRole : TypeRole.values()) {
			assertEquals(typeRole, typeRole.creerRole().getType());
		}
	}

	@Test
	public void testChaqueTirageDonneUnNouvelObjetCategorie() {
		AttributionRoles attribution = new AttributionRoles(new Parametres(), new Random(42));

		assertNotSame(attribution.choisirRole(100), attribution.choisirRole(100));
	}

	@Test
	public void testUneNympheRecoitLaCategorieTireeParLaColonie() {
		Parametres parametres = this.creerParametresSansProportion();
		parametres.setProportion(TypeRole.SOLDAT, 1);
		Colonie colonie = new Colonie(parametres, new Random(42));
		Fourmi fourmi = colonie.ajouterFourmi(new Nymphe());

		colonie.avancer(17);

		assertEquals(TypeStade.ADULTE, fourmi.getTypeStade());
		assertEquals(TypeRole.SOLDAT, fourmi.getTypeRole().get());
	}

	@Test
	public void testAttributionSansParametresOuSansHasardEstRefusee() {
		assertThrows(IllegalArgumentException.class, () -> new AttributionRoles(null, new Random()));
		assertThrows(IllegalArgumentException.class, () -> new AttributionRoles(new Parametres(), null));
	}
}
