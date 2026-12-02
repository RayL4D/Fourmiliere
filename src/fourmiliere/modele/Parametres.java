package fourmiliere.modele;

import java.util.EnumMap;
import java.util.Map;

/**
 * Toutes les valeurs numériques de la simulation, modifiables sans toucher
 * aux traitements.
 *
 * Unité de temps : 1 pas de simulation = 1 jour.
 * Les valeurs par défaut des stades sont celles de l'énoncé ; les durées de
 * vie, la ponte et les proportions sont des choix de l'équipe.
 */
public class Parametres {

	private int dureeOeuf;
	private int dureeLarve;
	private int dureeNymphe;
	private int oeufsParJour;
	private int seuilAdultesPourSexues;
	private final Map<TypeRole, Integer> dureesVie;
	private final Map<TypeRole, Double> proportions;

	public Parametres() {
		this.dureeOeuf = 3;
		this.dureeLarve = 10;
		this.dureeNymphe = 17;
		this.oeufsParJour = 2;

		// Une jeune colonie ne produit pas de sexués : il faut d'abord assez d'adultes
		this.seuilAdultesPourSexues = 50;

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

	private static void verifierStrictementPositif(int jours) {
		if (jours <= 0) {
			throw new IllegalArgumentException("Une durée doit être strictement positive : " + jours);
		}
	}
}
