package fourmiliere.controle;

import java.awt.FlowLayout;
import java.util.Random;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import fourmiliere.modele.Adulte;
import fourmiliere.modele.Colonie;
import fourmiliere.modele.Oeuf;
import fourmiliere.modele.Ouvriere;
import fourmiliere.modele.Parametres;
import fourmiliere.modele.Reine;
import fourmiliere.modele.Soldat;
import fourmiliere.vue.VueGrille;
import fourmiliere.vue.VueTexte;

/**
 * Démo graphique (étape 3, puis nourriture à l'étape 4).
 *
 * Le contrôleur crée la colonie et les deux vues, puis pilote la simulation :
 * un Timer Swing fait avancer le modèle (avancerPas) et demande à la vue
 * graphique de se rafraîchir. Les deux vues observent le MÊME modèle :
 * la vue texte affiche son bilan dans la console tous les 30 jours.
 *
 * Commandes : bouton Pause / Reprendre et curseur de vitesse
 * (nombre de pas de simulation effectués à chaque image).
 */
public class MainGraphique {

	private static final int JOURS_ENTRE_BILANS = 30;
	private static final int DELAI_IMAGE_MS = 40; // environ 25 images par seconde
	private static final int VITESSE_MIN = 1;
	private static final int VITESSE_MAX = 100; // 100 pas = 1 jour par image
	private static final int VITESSE_INITIALE = 5;
	private static final long GRAINE = 42;

	// Population de départ (installation initiale, ce ne sont pas des naissances)
	private static final int OUVRIERES_INITIALES = 20;
	private static final int SOLDATS_INITIAUX = 5;
	private static final int OEUFS_INITIAUX = 10;

	private final Colonie colonie;
	private final VueGrille vueGrille;
	private final VueTexte vueTexte;
	private final Timer timer;
	private final JButton boutonPause;
	private int pasParImage;
	private int prochainBilan;

	public MainGraphique(Parametres parametres, Random hasard) {
		this.colonie = new Colonie(parametres, hasard);
		this.installerPopulation();

		this.vueTexte = new VueTexte(this.colonie);
		this.vueGrille = new VueGrille(this.colonie);
		this.pasParImage = VITESSE_INITIALE;
		this.prochainBilan = JOURS_ENTRE_BILANS;

		this.timer = new Timer(DELAI_IMAGE_MS, evenement -> this.uneImage());
		this.boutonPause = new JButton("Pause");
		this.vueGrille.ajouterCommandes(this.creerCommandes());
	}

	private void installerPopulation() {
		this.colonie.ajouterFourmi(new Adulte(new Reine()));
		for (int i = 0; i < OUVRIERES_INITIALES; i++) {
			this.colonie.ajouterFourmi(new Adulte(new Ouvriere()));
		}
		for (int i = 0; i < SOLDATS_INITIAUX; i++) {
			this.colonie.ajouterFourmi(new Adulte(new Soldat()));
		}
		for (int i = 0; i < OEUFS_INITIAUX; i++) {
			this.colonie.ajouterFourmi(new Oeuf());
		}
	}

	/**
	 * Appelée par le Timer (dans le thread Swing) : fait avancer le modèle,
	 * affiche les bilans dus, puis rafraîchit la vue graphique.
	 */
	private void uneImage() {
		for (int i = 0; i < this.pasParImage; i++) {
			this.colonie.avancerPas();
			if (this.colonie.getJour() >= this.prochainBilan) {
				this.vueTexte.afficherBilan();
				this.prochainBilan = this.prochainBilan + JOURS_ENTRE_BILANS;
			}
		}
		this.vueGrille.rafraichir();

		if (this.colonie.getRecensement().getNombreTotal() == 0) {
			this.timer.stop();
			this.boutonPause.setText("Colonie éteinte");
			this.boutonPause.setEnabled(false);
			this.vueTexte.afficherBilan();
		}
	}

	private JPanel creerCommandes() {
		JPanel commandes = new JPanel(new FlowLayout(FlowLayout.LEFT));

		this.boutonPause.addActionListener(evenement -> {
			if (this.timer.isRunning()) {
				this.timer.stop();
				this.boutonPause.setText("Reprendre");
			} else {
				this.timer.start();
				this.boutonPause.setText("Pause");
			}
		});

		JLabel labelVitesse = new JLabel();
		JSlider curseurVitesse = new JSlider(JSlider.HORIZONTAL, VITESSE_MIN, VITESSE_MAX, VITESSE_INITIALE);
		curseurVitesse.addChangeListener(evenement -> {
			this.pasParImage = curseurVitesse.getValue();
			labelVitesse.setText(texteVitesse(this.pasParImage));
		});
		labelVitesse.setText(texteVitesse(VITESSE_INITIALE));

		commandes.add(this.boutonPause);
		commandes.add(new JLabel("   Vitesse :"));
		commandes.add(curseurVitesse);
		commandes.add(labelVitesse);
		return commandes;
	}

	private static String texteVitesse(int pasParImage) {
		return pasParImage + " pas par image";
	}

	public void demarrer() {
		this.vueTexte.afficherBilan(); // bilan du jour 0
		this.vueGrille.ouvrir();
		this.timer.start();
	}

	public static void main(String[] args) {
		// Swing : l'interface se construit et vit dans son propre thread
		SwingUtilities.invokeLater(() -> new MainGraphique(new Parametres(), new Random(GRAINE)).demarrer());
	}
}
