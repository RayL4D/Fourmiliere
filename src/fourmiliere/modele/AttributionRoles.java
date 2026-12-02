package fourmiliere.modele;

import java.util.Random;

/**
 * Choisit la catégorie d'une fourmi qui devient adulte.
 *
 * Règle retenue : tirage au sort pondéré par les proportions des Parametres.
 * Par exemple avec ouvrière 0.80, soldat 0.15, sexué 0.05 :
 * environ 80 % d'ouvrières, 15 % de soldats et 5 % de sexués.
 *
 * La règle dépend aussi du développement de la colonie : tant qu'elle compte
 * moins d'adultes que le seuil fixé dans les Parametres, aucun sexué n'est produit.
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
	 * @return la catégorie choisie
	 * @throws IllegalStateException si aucune catégorie n'est possible
	 *                               (toutes les proportions valent 0)
	 */
	public Role choisirRole(int nombreAdultes) {
		// 1. Calcul du total des poids des catégories possibles
		double total = 0;
		for (TypeRole typeRole : TypeRole.values()) {
			total = total + this.getPoids(typeRole, nombreAdultes);
		}
		if (total <= 0) {
			throw new IllegalStateException("Aucune catégorie possible : toutes les proportions valent 0");
		}

		// 2. Tirage d'un nombre entre 0 (inclus) et total (exclu)
		double tirage = this.hasard.nextDouble() * total;

		// 3. On cumule les poids jusqu'à dépasser le tirage.
		// Exemple avec 0.80 / 0.15 / 0.05 : tirage 0.50 -> ouvrière,
		// tirage 0.90 -> soldat, tirage 0.97 -> sexué
		double cumul = 0;
		TypeRole dernierTypePossible = null;
		for (TypeRole typeRole : TypeRole.values()) {
			double poids = this.getPoids(typeRole, nombreAdultes);
			if (poids > 0) {
				cumul = cumul + poids;
				dernierTypePossible = typeRole;
				if (tirage < cumul) {
					return this.creerRole(typeRole);
				}
			}
		}

		// Sécurité pour les arrondis des nombres décimaux : on prend la dernière catégorie possible
		return this.creerRole(dernierTypePossible);
	}

	/**
	 * Poids d'une catégorie pour ce tirage : sa proportion, sauf pour les
	 * sexués quand la colonie n'a pas encore assez d'adultes.
	 */
	private double getPoids(TypeRole typeRole, int nombreAdultes) {
		if (typeRole == TypeRole.SEXUE && nombreAdultes < this.parametres.getSeuilAdultesPourSexues()) {
			return 0;
		}
		return this.parametres.getProportion(typeRole);
	}

	/**
	 * Crée l'objet catégorie correspondant au type tiré.
	 * C'est le seul endroit du programme qui transforme un TypeRole en objet Role.
	 */
	private Role creerRole(TypeRole typeRole) {
		switch (typeRole) {
		case REINE:
			return new Reine();
		case OUVRIERE:
			return new Ouvriere();
		case SOLDAT:
			return new Soldat();
		case SEXUE:
			return new Sexue();
		default:
			throw new IllegalArgumentException("Catégorie inconnue : " + typeRole);
		}
	}
}
