package fourmiliere.modele;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/**
 * Choisit la catégorie d'une fourmi qui devient adulte.
 *
 * Règle retenue : tirage au sort pondéré par les proportions des Parametres.
 * Par exemple avec ouvrière 0.80, soldat 0.15, sexué 0.05 :
 * environ 80 % d'ouvrières, 15 % de soldats et 5 % de sexués.
 *
 * La règle dépend aussi du développement de la colonie : tant qu'elle compte
 * moins d'adultes que le seuil fixé dans les Parametres, aucun sexué n'est
 * produit (sauf si c'est la seule catégorie possible, pour ne pas bloquer
 * la simulation).
 *
 * Le générateur aléatoire est donné au constructeur : avec une graine fixe,
 * les tirages sont toujours les mêmes (tests et scénarios reproductibles).
 */
public class AttributionRoles {

	private final Parametres parametres;
	private final Random hasard;

	public AttributionRoles(Parametres parametres, Random hasard) {
		if (parametres == null || hasard == null) {
			throw new IllegalArgumentException("Il faut des paramètres et un générateur aléatoire");
		}
		this.parametres = parametres;
		this.hasard = hasard;
	}

	/**
	 * Tire au sort la catégorie d'un nouvel adulte.
	 *
	 * @param nombreAdultes nombre d'adultes actuellement dans la colonie
	 * @return la catégorie choisie (un nouvel objet)
	 * @throws IllegalStateException si toutes les proportions valent 0
	 */
	public Role choisirRole(int nombreAdultes) {
		Map<TypeRole, Double> poids = this.calculerPoids(nombreAdultes);
		double total = somme(poids);
		if (total <= 0) {
			throw new IllegalStateException("Aucune catégorie possible : toutes les proportions valent 0");
		}

		// Nombre entre 0 (inclus) et total (exclu)
		double tirage = this.hasard.nextDouble() * total;
		return tirerType(poids, tirage).creerRole();
	}

	/**
	 * Poids de chaque catégorie pour ce tirage : les proportions des
	 * paramètres, sans les sexués si la colonie est encore jeune.
	 */
	private Map<TypeRole, Double> calculerPoids(int nombreAdultes) {
		Map<TypeRole, Double> poids = new EnumMap<TypeRole, Double>(TypeRole.class);
		for (TypeRole typeRole : TypeRole.values()) {
			poids.put(typeRole, this.parametres.getProportion(typeRole));
		}

		boolean colonieJeune = nombreAdultes < this.parametres.getSeuilAdultesPourSexues();
		boolean autreCategoriePossible = somme(poids) > poids.get(TypeRole.SEXUE);
		if (colonieJeune && autreCategoriePossible) {
			poids.put(TypeRole.SEXUE, 0.0);
		}
		return poids;
	}

	/**
	 * On cumule les poids jusqu'à dépasser le tirage.
	 * Exemple avec 0.80 / 0.15 / 0.05 : tirage 0.50 -> ouvrière,
	 * tirage 0.90 -> soldat, tirage 0.97 -> sexué.
	 */
	private static TypeRole tirerType(Map<TypeRole, Double> poids, double tirage) {
		double cumul = 0;
		TypeRole dernierTypePossible = null;
		for (TypeRole typeRole : TypeRole.values()) {
			if (poids.get(typeRole) > 0) {
				cumul = cumul + poids.get(typeRole);
				dernierTypePossible = typeRole;
				if (tirage < cumul) {
					return typeRole;
				}
			}
		}
		// Sécurité pour les arrondis des nombres décimaux
		return dernierTypePossible;
	}

	private static double somme(Map<TypeRole, Double> poids) {
		double total = 0;
		for (double valeur : poids.values()) {
			total = total + valeur;
		}
		return total;
	}
}
