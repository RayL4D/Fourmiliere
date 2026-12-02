package fourmiliere.modele;

import java.util.HashMap;
import java.util.List;

/**
 * Bilan de la composition d'une colonie à un instant donné.
 *
 * C'est cet objet que les vues consultent : elles n'ont pas accès
 * directement à la liste des fourmis de la colonie.
 * Les nombres sont calculés une seule fois, à la création du recensement.
 */
public class Recensement {

	private HashMap<TypeStade, Integer> nombreParStade;
	private HashMap<TypeRole, Integer> nombreParRole;
	private int nombreTotal;

	public Recensement(List<Fourmi> listeFourmis) {
		this.nombreParStade = new HashMap<TypeStade, Integer>();
		this.nombreParRole = new HashMap<TypeRole, Integer>();
		this.nombreTotal = 0;

		// On commence par mettre tous les compteurs à zéro
		for (TypeStade typeStade : TypeStade.values()) {
			this.nombreParStade.put(typeStade, 0);
		}
		for (TypeRole typeRole : TypeRole.values()) {
			this.nombreParRole.put(typeRole, 0);
		}

		// Puis on compte chaque fourmi
		for (Fourmi fourmi : listeFourmis) {
			this.nombreTotal = this.nombreTotal + 1;

			TypeStade typeStade = fourmi.getStade().getType();
			int ancienNombreStade = this.nombreParStade.get(typeStade);
			this.nombreParStade.put(typeStade, ancienNombreStade + 1);

			// Seuls les adultes ont une catégorie
			if (fourmi.estAdulte()) {
				TypeRole typeRole = fourmi.getStade().getRole().getType();
				int ancienNombreRole = this.nombreParRole.get(typeRole);
				this.nombreParRole.put(typeRole, ancienNombreRole + 1);
			}
		}
	}

	public int getNombre(TypeStade typeStade) {
		return this.nombreParStade.get(typeStade);
	}

	public int getNombre(TypeRole typeRole) {
		return this.nombreParRole.get(typeRole);
	}

	public int getNombreTotal() {
		return this.nombreTotal;
	}
}
