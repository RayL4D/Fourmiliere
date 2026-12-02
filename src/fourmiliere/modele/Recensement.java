package fourmiliere.modele;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Bilan de la composition d'une colonie à un instant donné.
 *
 * C'est cet objet que les vues consultent : elles n'ont pas accès
 * directement à la liste des fourmis de la colonie.
 * Les nombres sont calculés une seule fois, à la création du recensement.
 */
public class Recensement {

	private final Map<TypeStade, Integer> nombreParStade;
	private final Map<TypeRole, Integer> nombreParRole;
	private final int nombreTotal;

	/**
	 * Créé uniquement par la colonie.
	 */
	Recensement(List<Fourmi> listeFourmis) {
		this.nombreParStade = new EnumMap<TypeStade, Integer>(TypeStade.class);
		this.nombreParRole = new EnumMap<TypeRole, Integer>(TypeRole.class);
		this.nombreTotal = listeFourmis.size();

		// On commence par mettre tous les compteurs à zéro
		for (TypeStade typeStade : TypeStade.values()) {
			this.nombreParStade.put(typeStade, 0);
		}
		for (TypeRole typeRole : TypeRole.values()) {
			this.nombreParRole.put(typeRole, 0);
		}

		// Puis on compte chaque fourmi
		for (Fourmi fourmi : listeFourmis) {
			TypeStade typeStade = fourmi.getTypeStade();
			this.nombreParStade.put(typeStade, this.nombreParStade.get(typeStade) + 1);

			// L'Optional est vide pour les fourmis qui ne sont pas adultes
			Optional<TypeRole> typeRole = fourmi.getTypeRole();
			if (typeRole.isPresent()) {
				this.nombreParRole.put(typeRole.get(), this.nombreParRole.get(typeRole.get()) + 1);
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
