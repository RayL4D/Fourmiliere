package fourmiliere.modele;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * La colonie : elle crée ses fourmis, les regroupe et fait avancer le temps.
 * Elle possède son environnement (la Grille), mais c'est la Grille qui gère
 * le terrain.
 *
 * Aucun affichage ici. Les vues demandent un Recensement
 * pour connaître la composition de la colonie, ou s'abonnent comme
 * EcouteurColonie pour être prévenues des évènements.
 */
public class Colonie {

	private final List<Fourmi> listeFourmis;
	private final List<EcouteurColonie> listeEcouteurs;
	private final Parametres parametres;
	private final AttributionRoles attributionRoles;
	private final Grille grille;
	private final Random hasard;
	private int prochainIdentifiant;
	private int jour;
	private int pas;
	private int stockNourriture; // unités rapportées au nid par les ouvrières

	/**
	 * Colonie avec les paramètres par défaut et un hasard non reproductible.
	 */
	public Colonie() {
		this(new Parametres(), new Random());
	}

	/**
	 * @param parametres valeurs de la simulation (durées, ponte, proportions)
	 * @param hasard     générateur aléatoire ; avec une graine fixe
	 *                   (new Random(42)) la simulation est reproductible
	 */
	public Colonie(Parametres parametres, Random hasard) {
		if (parametres == null || hasard == null) {
			throw new IllegalArgumentException("Une colonie a besoin de paramètres et d'un générateur aléatoire");
		}
		this.listeFourmis = new ArrayList<Fourmi>();
		this.listeEcouteurs = new ArrayList<EcouteurColonie>();
		this.parametres = parametres;
		this.attributionRoles = new AttributionRoles(parametres, hasard);
		this.grille = Grille.generer(parametres, hasard);
		this.hasard = hasard;
		this.prochainIdentifiant = 1;
		this.jour = 0;
		this.pas = 0;
		this.stockNourriture = 0;
	}

	/**
	 * Crée une nouvelle fourmi au stade donné, lui donne un identifiant
	 * unique et l'ajoute à la colonie (installation initiale, ce n'est pas
	 * une naissance). Toute fourmi commence au centre du nid.
	 */
	public Fourmi ajouterFourmi(Stade stade) {
		Fourmi nouvelleFourmi = new Fourmi(this.prochainIdentifiant, stade, this.grille.getCentreNid());
		this.prochainIdentifiant = this.prochainIdentifiant + 1;
		this.listeFourmis.add(nouvelleFourmi);
		return nouvelleFourmi;
	}

	/**
	 * Un pas de déplacement : chaque fourmi présente se déplace selon son
	 * stade. Tous les pasParJour pas, une journée passe (voir avancer()).
	 */
	public void avancerPas() {
		List<Fourmi> presentes = new ArrayList<Fourmi>(this.listeFourmis);
		for (Fourmi fourmi : presentes) {
			fourmi.seDeplacer(this);
		}

		this.pas = this.pas + 1;
		if (this.pas % this.parametres.getPasParJour() == 0) {
			this.avancer();
		}
	}

	/**
	 * Fait plusieurs pas de déplacement d'un coup.
	 */
	public void avancerPas(int nombreDePas) {
		if (nombreDePas < 0) {
			throw new IllegalArgumentException("Le nombre de pas ne peut pas être négatif : " + nombreDePas);
		}
		for (int i = 0; i < nombreDePas; i++) {
			this.avancerPas();
		}
	}

	/**
	 * Fait passer une journée, dans cet ordre :
	 * 1) chaque fourmi présente au début de la journée vit sa journée
	 *    (elle vieillit, puis son stade agit) ; les fourmis ajoutées pendant
	 *    la journée (ex. oeufs pondus) ne la vivent pas ;
	 * 2) les fourmis mortes pendant la journée sont retirées de la colonie.
	 */
	public void avancer() {
		this.jour = this.jour + 1;

		// On parcourt une copie : la liste peut grandir pendant la journée (ponte)
		List<Fourmi> presentesCeMatin = new ArrayList<Fourmi>(this.listeFourmis);
		for (Fourmi fourmi : presentesCeMatin) {
			TypeStade stadeAvant = fourmi.getTypeStade();
			fourmi.passerUnJour(this);
			TypeStade stadeApres = fourmi.getTypeStade();
			if (stadeApres != stadeAvant) {
				this.notifierChangementStade(fourmi, stadeAvant);
			}
		}

		this.retirerLesFourmisMortes();
	}

	/**
	 * Fait passer plusieurs journées d'un coup.
	 */
	public void avancer(int nombreDeJours) {
		if (nombreDeJours < 0) {
			throw new IllegalArgumentException("Le nombre de jours ne peut pas être négatif : " + nombreDeJours);
		}
		for (int i = 0; i < nombreDeJours; i++) {
			this.avancer();
		}
	}

	private void retirerLesFourmisMortes() {
		Iterator<Fourmi> iterateur = this.listeFourmis.iterator();
		while (iterateur.hasNext()) {
			Fourmi fourmi = iterateur.next();
			if (!fourmi.estVivante()) {
				iterateur.remove();
				this.notifierDeces(fourmi);
			}
		}
	}

	/**
	 * Abonne un écouteur aux évènements de la colonie.
	 */
	public void ajouterEcouteur(EcouteurColonie ecouteur) {
		if (ecouteur == null) {
			throw new IllegalArgumentException("L'écouteur ne peut pas être null");
		}
		this.listeEcouteurs.add(ecouteur);
	}

	/**
	 * Nombre de jours écoulés depuis le début de la simulation.
	 */
	public int getJour() {
		return this.jour;
	}

	/**
	 * Nombre de pas de déplacement depuis le début de la simulation.
	 */
	public int getPas() {
		return this.pas;
	}

	public Parametres getParametres() {
		return this.parametres;
	}

	/**
	 * L'environnement de la colonie (consultation par les vues).
	 */
	public Grille getGrille() {
		return this.grille;
	}

	/**
	 * Copie non modifiable de la population, pour les vues (positions,
	 * catégories). Les fourmis ne montrent publiquement que des accesseurs
	 * en lecture : une vue ne peut rien changer.
	 */
	public List<Fourmi> getFourmis() {
		return Collections.unmodifiableList(new ArrayList<Fourmi>(this.listeFourmis));
	}

	/**
	 * Retrouve une fourmi de la colonie par son identifiant.
	 */
	public Optional<Fourmi> getFourmi(int identifiant) {
		for (Fourmi fourmi : this.listeFourmis) {
			if (fourmi.getIdentifiant() == identifiant) {
				return Optional.of(fourmi);
			}
		}
		return Optional.empty();
	}

	/**
	 * Unités de nourriture rapportées au nid depuis le début.
	 */
	public int getStockNourriture() {
		return this.stockNourriture;
	}

	/**
	 * Une ouvrière dépose au nid la nourriture qu'elle rapporte.
	 */
	void deposerNourriture(int quantite) {
		if (quantite <= 0) {
			throw new IllegalArgumentException("La quantité déposée doit être strictement positive : " + quantite);
		}
		this.stockNourriture = this.stockNourriture + quantite;
	}

	/**
	 * Retourne le bilan de la colonie à cet instant.
	 */
	public Recensement getRecensement() {
		return new Recensement(this.listeFourmis);
	}

	/**
	 * Ponte d'un nouvel oeuf (appelée par la reine, T3).
	 */
	Fourmi pondre() {
		Fourmi oeuf = this.ajouterFourmi(new Oeuf());
		this.notifierNaissance(oeuf);
		return oeuf;
	}

	private void notifierNaissance(Fourmi fourmi) {
		for (EcouteurColonie ecouteur : new ArrayList<EcouteurColonie>(this.listeEcouteurs)) {
			ecouteur.naissance(fourmi);
		}
	}

	private void notifierChangementStade(Fourmi fourmi, TypeStade ancienStade) {
		for (EcouteurColonie ecouteur : new ArrayList<EcouteurColonie>(this.listeEcouteurs)) {
			ecouteur.changementStade(fourmi, ancienStade);
		}
	}

	private void notifierDeces(Fourmi fourmi) {
		for (EcouteurColonie ecouteur : new ArrayList<EcouteurColonie>(this.listeEcouteurs)) {
			ecouteur.deces(fourmi);
		}
	}

	/**
	 * Catégorie donnée à une nymphe qui devient adulte : tirage au sort
	 * selon les proportions, qui tient compte du nombre d'adultes de la colonie.
	 */
	Role attribuerRole() {
		int nombreAdultes = this.getRecensement().getNombre(TypeStade.ADULTE);
		return this.attributionRoles.choisirRole(nombreAdultes);
	}

	/**
	 * Générateur aléatoire de la simulation, pour les stratégies de
	 * déplacement (étape 3, T3).
	 */
	Random getHasard() {
		return this.hasard;
	}
}
