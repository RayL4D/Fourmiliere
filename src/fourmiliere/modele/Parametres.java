package fourmiliere.modele;

import java.util.EnumMap;
import java.util.Map;

/**
 * Toutes les valeurs numériques de la simulation, modifiables sans toucher
 * aux traitements.
 *
 * Deux échelles de temps :
 * - le jour, pour le vieillissement et les stades (Colonie.avancer) ;
 * - le pas de déplacement (Colonie.avancerPas) : une fourmi se déplace d'au
 *   plus une case par pas, et pasParJour pas font une journée.
 * Les valeurs par défaut des stades sont celles de l'énoncé ; les autres
 * valeurs sont des choix de l'équipe.
 * Les dimensions de la grille sont lues à la création de la colonie.
 */
public class Parametres {

	private int dureeOeuf;
	private int dureeLarve;
	private int dureeNymphe;
	private int oeufsParJour;
	private int seuilAdultesPourSexues;
	private int largeurGrille;
	private int hauteurGrille;
	private int metresParCellule;
	private int rayonNid;
	private double densiteRochers;
	private int pasParJour;
	private int nombreSources;
	private int quantiteParSource;
	private int chargeOuvriere;
	private int pasExploration;
	private final Map<TypeRole, Integer> dureesVie;
	private final Map<TypeRole, Double> proportions;

	public Parametres() {
		this.dureeOeuf = 3;
		this.dureeLarve = 10;
		this.dureeNymphe = 17;
		this.oeufsParJour = 2;

		// Une jeune colonie ne produit pas de sexués : il faut d'abord assez d'adultes
		this.seuilAdultesPourSexues = 50;

		// Grille de 100 x 100 cases de 4 m : environ 200 m autour du nid (énoncé)
		this.largeurGrille = 100;
		this.hauteurGrille = 100;
		this.metresParCellule = 4;
		this.rayonNid = 3;
		this.densiteRochers = 0.05;

		// 100 pas de déplacement par jour (un pas dure environ 15 minutes)
		this.pasParJour = 100;

		// Nourriture (étape 4) : 20 tas de 50 unités ; une ouvrière porte 1 unité
		// et rentre au nid si elle n'a rien trouvé au bout de 100 pas (assez pour
		// atteindre les coins de la grille, à 50 cases du nid)
		this.nombreSources = 20;
		this.quantiteParSource = 50;
		this.chargeOuvriere = 1;
		this.pasExploration = 100;

		// Durée de vie adulte en jours, comptée à partir du passage à l'âge adulte
		this.dureesVie = new EnumMap<TypeRole, Integer>(TypeRole.class);
		this.dureesVie.put(TypeRole.REINE, 15 * 365);
		this.dureesVie.put(TypeRole.OUVRIERE, 365);
		this.dureesVie.put(TypeRole.SOLDAT, 180);
		this.dureesVie.put(TypeRole.SEXUE, 14);

		// Poids de chaque catégorie lors de l'attribution au passage adulte
		this.proportions = new EnumMap<TypeRole, Double>(TypeRole.class);
		this.proportions.put(TypeRole.REINE, 0.0);
		this.proportions.put(TypeRole.OUVRIERE, 0.80);
		this.proportions.put(TypeRole.SOLDAT, 0.15);
		this.proportions.put(TypeRole.SEXUE, 0.05);
	}

	public int getDureeOeuf() {
		return this.dureeOeuf;
	}

	public void setDureeOeuf(int jours) {
		verifierStrictementPositif(jours);
		this.dureeOeuf = jours;
	}

	public int getDureeLarve() {
		return this.dureeLarve;
	}

	public void setDureeLarve(int jours) {
		verifierStrictementPositif(jours);
		this.dureeLarve = jours;
	}

	public int getDureeNymphe() {
		return this.dureeNymphe;
	}

	public void setDureeNymphe(int jours) {
		verifierStrictementPositif(jours);
		this.dureeNymphe = jours;
	}

	public int getOeufsParJour() {
		return this.oeufsParJour;
	}

	public void setOeufsParJour(int nombre) {
		if (nombre < 0) {
			throw new IllegalArgumentException("Le nombre d'oeufs par jour ne peut pas être négatif : " + nombre);
		}
		this.oeufsParJour = nombre;
	}

	/**
	 * Nombre minimal d'adultes dans la colonie pour que des sexués
	 * puissent être produits (la proportion des catégories dépend
	 * du développement de la colonie).
	 */
	public int getSeuilAdultesPourSexues() {
		return this.seuilAdultesPourSexues;
	}

	public void setSeuilAdultesPourSexues(int nombreAdultes) {
		if (nombreAdultes < 0) {
			throw new IllegalArgumentException("Le seuil d'adultes ne peut pas être négatif : " + nombreAdultes);
		}
		this.seuilAdultesPourSexues = nombreAdultes;
	}

	public int getDureeVie(TypeRole typeRole) {
		return this.dureesVie.get(typeRole);
	}

	public void setDureeVie(TypeRole typeRole, int jours) {
		verifierStrictementPositif(jours);
		this.dureesVie.put(typeRole, jours);
	}

	/**
	 * Poids relatif de la catégorie. La somme des poids n'a pas besoin de
	 * valoir 1 : seules les proportions entre catégories comptent.
	 */
	public double getProportion(TypeRole typeRole) {
		return this.proportions.get(typeRole);
	}

	public void setProportion(TypeRole typeRole, double poids) {
		if (poids < 0) {
			throw new IllegalArgumentException("Une proportion ne peut pas être négative : " + poids);
		}
		this.proportions.put(typeRole, poids);
	}

	public int getLargeurGrille() {
		return this.largeurGrille;
	}

	public void setLargeurGrille(int cases) {
		verifierStrictementPositif(cases);
		this.largeurGrille = cases;
	}

	public int getHauteurGrille() {
		return this.hauteurGrille;
	}

	public void setHauteurGrille(int cases) {
		verifierStrictementPositif(cases);
		this.hauteurGrille = cases;
	}

	/**
	 * Échelle : taille réelle d'une case en mètres (utilisée par les vues).
	 */
	public int getMetresParCellule() {
		return this.metresParCellule;
	}

	public void setMetresParCellule(int metres) {
		verifierStrictementPositif(metres);
		this.metresParCellule = metres;
	}

	/**
	 * Rayon du nid en cases autour du centre (0 = nid d'une seule case).
	 */
	public int getRayonNid() {
		return this.rayonNid;
	}

	public void setRayonNid(int cases) {
		if (cases < 0) {
			throw new IllegalArgumentException("Le rayon du nid ne peut pas être négatif : " + cases);
		}
		this.rayonNid = cases;
	}

	/**
	 * Probabilité qu'une case hors du nid soit un rocher (inaccessible).
	 */
	public double getDensiteRochers() {
		return this.densiteRochers;
	}

	public void setDensiteRochers(double densite) {
		if (densite < 0 || densite >= 1) {
			throw new IllegalArgumentException("La densité de rochers doit être dans [0, 1[ : " + densite);
		}
		this.densiteRochers = densite;
	}

	/**
	 * Nombre de pas de déplacement qui font une journée.
	 */
	public int getPasParJour() {
		return this.pasParJour;
	}

	public void setPasParJour(int pas) {
		verifierStrictementPositif(pas);
		this.pasParJour = pas;
	}

	/**
	 * Nombre de tas de nourriture posés sur la terre à la création du terrain
	 * (0 = pas de nourriture).
	 */
	public int getNombreSources() {
		return this.nombreSources;
	}

	public void setNombreSources(int nombre) {
		if (nombre < 0) {
			throw new IllegalArgumentException("Le nombre de sources ne peut pas être négatif : " + nombre);
		}
		this.nombreSources = nombre;
	}

	/**
	 * Unités de nourriture dans chaque tas au départ.
	 */
	public int getQuantiteParSource() {
		return this.quantiteParSource;
	}

	public void setQuantiteParSource(int unites) {
		verifierStrictementPositif(unites);
		this.quantiteParSource = unites;
	}

	/**
	 * Unités de nourriture qu'une ouvrière peut porter en une fois.
	 */
	public int getChargeOuvriere() {
		return this.chargeOuvriere;
	}

	public void setChargeOuvriere(int unites) {
		verifierStrictementPositif(unites);
		this.chargeOuvriere = unites;
	}

	/**
	 * Nombre de pas qu'une ouvrière explore sans rien trouver avant de
	 * rentrer au nid (bredouille).
	 */
	public int getPasExploration() {
		return this.pasExploration;
	}

	public void setPasExploration(int pas) {
		verifierStrictementPositif(pas);
		this.pasExploration = pas;
	}

	private static void verifierStrictementPositif(int valeur) {
		if (valeur <= 0) {
			throw new IllegalArgumentException("La valeur doit être strictement positive : " + valeur);
		}
	}
}
