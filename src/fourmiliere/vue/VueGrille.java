package fourmiliere.vue;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Point;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JComponent;

import fourmiliere.modele.Colonie;
import fourmiliere.modele.Fourmi;
import fourmiliere.modele.Grille;
import fourmiliere.modele.NatureCellule;
import fourmiliere.modele.Position;
import fourmiliere.modele.Recensement;
import fourmiliere.modele.TypeActivite;
import fourmiliere.modele.TypeRole;
import fourmiliere.modele.TypeStade;
import nicellipse.component.NiEllipse;
import nicellipse.component.NiLabel;
import nicellipse.component.NiRectangle;
import nicellipse.component.NiSpace;

/**
 * Vue graphique 2D (Nicellipse) de la colonie et de son environnement.
 *
 * - le terrain : un NiRectangle par case, colorié selon sa nature ;
 * - la nourriture (étape 4) : les cases qui en ont sont vertes, d'autant
 *   plus pâles que le tas s'épuise ; elles redeviennent de la terre quand
 *   il est vide ;
 * - un NiEllipse par fourmi adulte, dont la couleur et la taille dépendent
 *   de sa catégorie (table EnumMap, sans switch) ; une ouvrière qui
 *   rentre au nid prend la couleur de son activité ;
 * - le couvain (oeufs, larves, nymphes), qui reste au nid, est résumé par
 *   un compteur posé sur le nid ;
 * - un panneau latéral : jour, pas, effectifs, nourriture et légende.
 *
 * La vue interroge le modèle à chaque appel de {@link #rafraichir()} et ne
 * le modifie jamais : elle n'utilise que des accesseurs publics en lecture
 * (getGrille, getFourmis, getRecensement, getJour, getPas,
 * getStockNourriture, getTypeActivite, getNourriture).
 * Ce n'est pas elle qui fait avancer la simulation : c'est le contrôleur.
 */
public class VueGrille {

	// Taille maximale de la zone du terrain, en pixels
	private static final int TAILLE_TERRAIN_MAX = 700;
	private static final int LARGEUR_PANNEAU = 230;
	private static final int HAUTEUR_COMMANDES = 45;
	private static final int MARGE = 10;
	private static final int HAUTEUR_LIGNE = 18;

	/**
	 * Apparence d'une catégorie d'adulte : couleur, diamètre (en fraction
	 * de la taille d'une case) et nom affiché dans la légende.
	 */
	private static final class Apparence {
		private final Color couleur;
		private final double tailleRelative;
		private final String libelle;

		private Apparence(Color couleur, double tailleRelative, String libelle) {
			this.couleur = couleur;
			this.tailleRelative = tailleRelative;
			this.libelle = libelle;
		}
	}

	// Ajouter une catégorie ou une nature = ajouter une ligne dans ces tables
	private static final Map<TypeRole, Apparence> APPARENCES = new EnumMap<TypeRole, Apparence>(TypeRole.class);
	private static final Map<NatureCellule, Color> COULEURS_TERRAIN = new EnumMap<NatureCellule, Color>(NatureCellule.class);
	private static final Map<NatureCellule, String> LIBELLES_TERRAIN = new EnumMap<NatureCellule, String>(NatureCellule.class);
	private static final Map<TypeStade, String> LIBELLES_STADES = new EnumMap<TypeStade, String>(TypeStade.class);
	// Couleur d'une ouvrière selon son activité ; absente de la table = couleur de sa catégorie
	private static final Map<TypeActivite, Color> COULEURS_ACTIVITES = new EnumMap<TypeActivite, Color>(TypeActivite.class);
	private static final Color COULEUR_NOURRITURE = new Color(40, 150, 40);

	static {
		APPARENCES.put(TypeRole.REINE, new Apparence(new Color(200, 30, 30), 2.2, "Reine"));
		APPARENCES.put(TypeRole.OUVRIERE, new Apparence(Color.BLACK, 1.0, "Ouvrière"));
		APPARENCES.put(TypeRole.SOLDAT, new Apparence(new Color(30, 60, 200), 1.5, "Soldat"));
		APPARENCES.put(TypeRole.SEXUE, new Apparence(new Color(230, 180, 0), 1.3, "Sexué"));

		COULEURS_TERRAIN.put(NatureCellule.NID, new Color(150, 95, 50));
		COULEURS_TERRAIN.put(NatureCellule.TERRE, new Color(225, 205, 160));
		COULEURS_TERRAIN.put(NatureCellule.ROCHER, new Color(110, 110, 110));

		LIBELLES_TERRAIN.put(NatureCellule.NID, "Nid");
		LIBELLES_TERRAIN.put(NatureCellule.TERRE, "Terre");
		LIBELLES_TERRAIN.put(NatureCellule.ROCHER, "Rocher (infranchissable)");

		LIBELLES_STADES.put(TypeStade.OEUF, "Oeufs");
		LIBELLES_STADES.put(TypeStade.LARVE, "Larves");
		LIBELLES_STADES.put(TypeStade.NYMPHE, "Nymphes");
		LIBELLES_STADES.put(TypeStade.ADULTE, "Adultes");

		COULEURS_ACTIVITES.put(TypeActivite.RETOUR, new Color(20, 120, 20));
	}

	private final Colonie colonie;
	private final int tailleCase; // en pixels
	private final NiSpace espace;
	private final NiRectangle terrain;
	private final NiRectangle calqueFourmis; // transparent, au-dessus du terrain
	private final NiRectangle[][] cases;
	private final Map<Integer, NiEllipse> ellipsesParIdentifiant;
	private final NiLabel compteurCouvain;
	// Cases qui avaient de la nourriture au départ, avec leur quantité initiale
	private final List<Position> casesNourriture;
	private final Map<Position, Integer> nourritureInitiale;

	// Panneau latéral
	private final NiLabel labelJour;
	private final NiLabel labelPas;
	private final NiLabel labelTotal;
	private final NiLabel labelStock;
	private final NiLabel labelRestante;
	private final Map<TypeStade, NiLabel> labelsStades;
	private final Map<TypeRole, NiLabel> labelsRoles;

	public VueGrille(Colonie colonie) {
		if (colonie == null) {
			throw new IllegalArgumentException("La colonie ne peut pas être null");
		}
		this.colonie = colonie;
		Grille grille = colonie.getGrille();
		this.tailleCase = Math.max(2, Math.min(TAILLE_TERRAIN_MAX / grille.getLargeur(),
				TAILLE_TERRAIN_MAX / grille.getHauteur()));
		int largeurTerrain = grille.getLargeur() * this.tailleCase;
		int hauteurTerrain = grille.getHauteur() * this.tailleCase;
		int hauteurZone = Math.max(hauteurTerrain, 520);

		this.espace = new NiSpace("Fourmilière", new Dimension(
				largeurTerrain + LARGEUR_PANNEAU + 3 * MARGE, hauteurZone + HAUTEUR_COMMANDES + 2 * MARGE));

		// Calque des fourmis : ajouté AVANT le terrain pour être dessiné par-dessus
		// (avec un placement libre, Swing dessine en dernier le premier composant ajouté)
		this.calqueFourmis = new NiRectangle();
		this.calqueFourmis.setBorder(null);
		this.calqueFourmis.setOpaque(false);
		this.calqueFourmis.setBounds(MARGE, MARGE, largeurTerrain, hauteurTerrain);
		this.espace.add(this.calqueFourmis);

		this.terrain = new NiRectangle();
		this.terrain.setBorder(null);
		this.terrain.setBounds(MARGE, MARGE, largeurTerrain, hauteurTerrain);
		this.espace.add(this.terrain);
		this.cases = new NiRectangle[grille.getLargeur()][grille.getHauteur()];
		this.casesNourriture = new ArrayList<Position>();
		this.nourritureInitiale = new HashMap<Position, Integer>();
		this.construireTerrain(grille);

		this.ellipsesParIdentifiant = new HashMap<Integer, NiEllipse>();

		this.compteurCouvain = new NiLabel("");
		this.compteurCouvain.setOpaque(true);
		this.compteurCouvain.setBackground(new Color(255, 255, 255, 220));
		this.compteurCouvain.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
		this.calqueFourmis.add(this.compteurCouvain);

		this.labelsStades = new EnumMap<TypeStade, NiLabel>(TypeStade.class);
		this.labelsRoles = new EnumMap<TypeRole, NiLabel>(TypeRole.class);
		NiRectangle panneau = new NiRectangle();
		panneau.setBackground(new Color(245, 245, 245));
		panneau.setBounds(largeurTerrain + 2 * MARGE, MARGE, LARGEUR_PANNEAU, hauteurZone);
		this.espace.add(panneau);
		int y = MARGE;
		this.labelJour = ajouterLigne(panneau, "", y, true);
		y += HAUTEUR_LIGNE;
		this.labelPas = ajouterLigne(panneau, "", y, false);
		y += HAUTEUR_LIGNE;
		this.labelTotal = ajouterLigne(panneau, "", y, false);
		y += HAUTEUR_LIGNE + 8;
		ajouterLigne(panneau, "Nourriture", y, true);
		y += HAUTEUR_LIGNE;
		this.labelStock = ajouterLigne(panneau, "", y, false);
		y += HAUTEUR_LIGNE;
		this.labelRestante = ajouterLigne(panneau, "", y, false);
		y += HAUTEUR_LIGNE + 8;
		ajouterLigne(panneau, "Par stade", y, true);
		y += HAUTEUR_LIGNE;
		for (TypeStade typeStade : TypeStade.values()) {
			this.labelsStades.put(typeStade, ajouterLigne(panneau, "", y, false));
			y += HAUTEUR_LIGNE;
		}
		y += 8;
		ajouterLigne(panneau, "Adultes par catégorie", y, true);
		y += HAUTEUR_LIGNE;
		for (TypeRole typeRole : TypeRole.values()) {
			panneau.add(creerPastille(APPARENCES.get(typeRole).couleur, MARGE, y + 3, 12, true));
			NiLabel label = ajouterLigne(panneau, "", y, false);
			label.setLocation(MARGE + 18, y);
			this.labelsRoles.put(typeRole, label);
			y += HAUTEUR_LIGNE;
		}
		y += 8;
		ajouterLigne(panneau, "Terrain", y, true);
		y += HAUTEUR_LIGNE;
		for (NatureCellule nature : NatureCellule.values()) {
			panneau.add(creerPastille(COULEURS_TERRAIN.get(nature), MARGE, y + 3, 12, false));
			NiLabel label = ajouterLigne(panneau, LIBELLES_TERRAIN.get(nature), y, false);
			label.setLocation(MARGE + 18, y);
			y += HAUTEUR_LIGNE;
		}
		panneau.add(creerPastille(COULEUR_NOURRITURE, MARGE, y + 3, 12, false));
		ajouterLigne(panneau, "Nourriture", y, false).setLocation(MARGE + 18, y);
		y += HAUTEUR_LIGNE;
		panneau.add(creerPastille(COULEURS_ACTIVITES.get(TypeActivite.RETOUR), MARGE, y + 3, 12, true));
		ajouterLigne(panneau, "Ouvrière qui rentre au nid", y, false).setLocation(MARGE + 18, y);
		y += HAUTEUR_LIGNE;
		y += 8;
		ajouterLigne(panneau, "Le cadre blanc sur le nid", y, false);
		y += HAUTEUR_LIGNE;
		ajouterLigne(panneau, "compte le couvain.", y, false);

		this.rafraichir();
	}

	/**
	 * Un NiRectangle par case, colorié selon sa nature. La nature des cases
	 * ne change pas pendant la simulation : elle est coloriée une seule fois.
	 * On retient les cases de nourriture : ce sont les seules à recolorier.
	 */
	private void construireTerrain(Grille grille) {
		for (int x = 0; x < grille.getLargeur(); x++) {
			for (int y = 0; y < grille.getHauteur(); y++) {
				NiRectangle rectangle = new NiRectangle();
				rectangle.setBorder(null);
				NatureCellule nature = grille.getCellule(new Position(x, y)).getNature();
				rectangle.setBackground(COULEURS_TERRAIN.get(nature));
				rectangle.setBounds(x * this.tailleCase, y * this.tailleCase, this.tailleCase, this.tailleCase);
				this.cases[x][y] = rectangle;
				this.terrain.add(rectangle);
				int nourriture = grille.getCellule(new Position(x, y)).getNourriture();
				if (nourriture > 0) {
					this.casesNourriture.add(new Position(x, y));
					this.nourritureInitiale.put(new Position(x, y), nourriture);
				}
			}
		}
	}

	/**
	 * Recolorie les cases de nourriture selon ce qu'il reste du tas.
	 */
	private void rafraichirNourriture() {
		Grille grille = this.colonie.getGrille();
		for (Position position : this.casesNourriture) {
			int restante = grille.getCellule(position).getNourriture();
			Color couleur = couleurNourriture(restante, this.nourritureInitiale.get(position));
			this.cases[position.getX()][position.getY()].setBackground(couleur);
		}
	}

	/**
	 * Vert franc pour un tas plein, de plus en plus pâle quand il s'épuise,
	 * couleur de la terre quand il est vide.
	 */
	static Color couleurNourriture(int restante, int initiale) {
		Color terre = COULEURS_TERRAIN.get(NatureCellule.TERRE);
		if (restante <= 0) {
			return terre;
		}
		double part = 0.35 + 0.65 * restante / initiale; // jamais trop pâle tant qu'il en reste
		return new Color(
				(int) Math.round(terre.getRed() + (COULEUR_NOURRITURE.getRed() - terre.getRed()) * part),
				(int) Math.round(terre.getGreen() + (COULEUR_NOURRITURE.getGreen() - terre.getGreen()) * part),
				(int) Math.round(terre.getBlue() + (COULEUR_NOURRITURE.getBlue() - terre.getBlue()) * part));
	}

	private static NiLabel ajouterLigne(NiRectangle panneau, String texte, int y, boolean titre) {
		NiLabel label = new NiLabel(texte);
		if (titre) {
			label.setFont(label.getFont().deriveFont(java.awt.Font.BOLD));
		}
		label.setBounds(MARGE, y, LARGEUR_PANNEAU - 2 * MARGE, HAUTEUR_LIGNE);
		panneau.add(label);
		return label;
	}

	private static JComponent creerPastille(Color couleur, int x, int y, int taille, boolean ronde) {
		if (ronde) {
			NiEllipse pastille = new NiEllipse();
			pastille.setBackground(couleur);
			pastille.setBounds(x, y, taille, taille);
			return pastille;
		}
		NiRectangle pastille = new NiRectangle();
		pastille.setBackground(couleur);
		pastille.setBounds(x, y, taille, taille);
		return pastille;
	}

	/**
	 * Relit l'état du modèle et met à jour l'affichage :
	 * ellipses des adultes, compteur du couvain, panneau.
	 * Ne modifie jamais le modèle.
	 */
	public void rafraichir() {
		this.rafraichirNourriture();
		this.rafraichirFourmis();
		Recensement recensement = this.colonie.getRecensement();
		this.rafraichirCouvain(recensement);
		this.rafraichirPanneau(recensement);
		this.espace.repaint();
	}

	/**
	 * Une ellipse par adulte vivant, retrouvée par l'identifiant de la
	 * fourmi : on crée celles des nouveaux adultes, on déplace les autres et
	 * on retire celles des fourmis disparues.
	 */
	private void rafraichirFourmis() {
		Set<Integer> presents = new HashSet<Integer>();
		for (Fourmi fourmi : this.colonie.getFourmis()) {
			Optional<TypeRole> typeRole = fourmi.getTypeRole();
			if (typeRole.isPresent()) { // seuls les adultes ont une catégorie
				presents.add(fourmi.getIdentifiant());
				NiEllipse ellipse = this.ellipsesParIdentifiant.get(fourmi.getIdentifiant());
				if (ellipse == null) {
					ellipse = this.creerEllipse(APPARENCES.get(typeRole.get()));
					this.ellipsesParIdentifiant.put(fourmi.getIdentifiant(), ellipse);
					this.calqueFourmis.add(ellipse);
				}
				ellipse.setCenter(this.centreDeLaCase(fourmi.getPosition()));
				ellipse.setBackground(couleurFourmi(typeRole.get(), fourmi.getTypeActivite()));
			}
		}
		// Retirer les ellipses des fourmis mortes
		this.ellipsesParIdentifiant.entrySet().removeIf(entree -> {
			if (presents.contains(entree.getKey())) {
				return false;
			}
			this.calqueFourmis.remove(entree.getValue());
			return true;
		});
	}

	/**
	 * Couleur de la catégorie, sauf si l'activité de l'ouvrière a sa propre
	 * couleur (ex. une ouvrière qui rentre au nid).
	 */
	static Color couleurFourmi(TypeRole typeRole, Optional<TypeActivite> activite) {
		if (activite.isPresent() && COULEURS_ACTIVITES.containsKey(activite.get())) {
			return COULEURS_ACTIVITES.get(activite.get());
		}
		return APPARENCES.get(typeRole).couleur;
	}

	private NiEllipse creerEllipse(Apparence apparence) {
		NiEllipse ellipse = new NiEllipse();
		int diametre = Math.max(3, (int) Math.round(apparence.tailleRelative * this.tailleCase));
		ellipse.setBackground(apparence.couleur);
		ellipse.setBorderColor(Color.WHITE);
		ellipse.setDimension(new Dimension(diametre, diametre));
		return ellipse;
	}

	private Point centreDeLaCase(Position position) {
		return new Point(position.getX() * this.tailleCase + this.tailleCase / 2,
				position.getY() * this.tailleCase + this.tailleCase / 2);
	}

	private void rafraichirCouvain(Recensement recensement) {
		int couvain = recensement.getNombre(TypeStade.OEUF) + recensement.getNombre(TypeStade.LARVE)
				+ recensement.getNombre(TypeStade.NYMPHE);
		this.compteurCouvain.setText(" Couvain : " + couvain + " ");
		Dimension taille = this.compteurCouvain.getPreferredSize();
		this.compteurCouvain.setSize(taille);
		// Posé juste au-dessus du centre du nid, pour ne pas cacher la reine
		Point centre = this.centreDeLaCase(this.colonie.getGrille().getCentreNid());
		this.compteurCouvain.setLocation(centre.x - taille.width / 2, centre.y - 2 * this.tailleCase - taille.height);
	}

	private void rafraichirPanneau(Recensement recensement) {
		int pasParJour = this.colonie.getParametres().getPasParJour();
		ecrire(this.labelJour, "Jour " + this.colonie.getJour());
		ecrire(this.labelPas, "Pas " + this.colonie.getPas() + " (" + pasParJour + " pas / jour)");
		ecrire(this.labelTotal, "Population : " + recensement.getNombreTotal());
		ecrire(this.labelStock, "Au nid : " + this.colonie.getStockNourriture());
		ecrire(this.labelRestante, "Sur le terrain : " + this.colonie.getGrille().getNourritureRestante());
		for (TypeStade typeStade : TypeStade.values()) {
			ecrire(this.labelsStades.get(typeStade), LIBELLES_STADES.get(typeStade) + " : " + recensement.getNombre(typeStade));
		}
		for (TypeRole typeRole : TypeRole.values()) {
			ecrire(this.labelsRoles.get(typeRole), APPARENCES.get(typeRole).libelle + " : " + recensement.getNombre(typeRole));
		}
	}

	/**
	 * NiLabel.setText réduit l'étiquette à 1 x 1 pixel (elle ne retrouve sa
	 * taille qu'au dessin suivant) : on lui redonne tout de suite sa taille,
	 * sinon le texte disparaît à chaque mise à jour.
	 */
	private static void ecrire(NiLabel label, String texte) {
		if (texte.equals(label.getText())) {
			return;
		}
		label.setText(texte);
		label.setSize(LARGEUR_PANNEAU - 2 * MARGE - (label.getX() - MARGE), HAUTEUR_LIGNE);
	}

	/**
	 * Place un panneau de commandes (fourni par le contrôleur) sous le terrain.
	 */
	public void ajouterCommandes(JComponent commandes) {
		int y = this.espace.getPreferredSize().height - HAUTEUR_COMMANDES - MARGE;
		commandes.setBounds(MARGE, y, this.espace.getPreferredSize().width - 2 * MARGE, HAUTEUR_COMMANDES);
		this.espace.add(commandes);
	}

	/**
	 * Ouvre la fenêtre (fermer la fenêtre arrête le programme).
	 */
	public void ouvrir() {
		this.espace.openInWindow();
	}

	// --- Accès réservés aux tests du paquetage vue (mode sans écran) ---

	int getNombreEllipses() {
		return this.ellipsesParIdentifiant.size();
	}

	Color getCouleurCase(Position position) {
		return this.cases[position.getX()][position.getY()].getBackground();
	}

	static Color getCouleur(NatureCellule nature) {
		return COULEURS_TERRAIN.get(nature);
	}

	String getTexteCouvain() {
		return this.compteurCouvain.getText();
	}

	String getTexteJour() {
		return this.labelJour.getText();
	}

	String getTexteStock() {
		return this.labelStock.getText();
	}
}
