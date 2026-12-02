package fourmiliere.modele;

import java.util.ArrayList;
import java.util.List;

/**
 * Coordonnées d'une case de la grille : x = colonne, y = ligne.
 *
 * Une position ne change jamais (immuable) : se déplacer, c'est prendre
 * une autre position. Deux positions de mêmes coordonnées sont égales.
 */
public final class Position {

	private final int x;
	private final int y;

	public Position(int x, int y) {
		this.x = x;
		this.y = y;
	}

	public int getX() {
		return this.x;
	}

	public int getY() {
		return this.y;
	}

	/**
	 * Les 8 positions qui touchent celle-ci (diagonales comprises).
	 * Certaines peuvent être en dehors de la grille : c'est la grille qui trie.
	 */
	public List<Position> voisines() {
		List<Position> voisines = new ArrayList<Position>();
		for (int dx = -1; dx <= 1; dx++) {
			for (int dy = -1; dy <= 1; dy++) {
				if (dx != 0 || dy != 0) {
					voisines.add(new Position(this.x + dx, this.y + dy));
				}
			}
		}
		return voisines;
	}

	/**
	 * Nombre minimal de pas pour aller d'une position à l'autre, en se
	 * déplaçant d'une case par pas dans les 8 directions.
	 */
	public int distance(Position autre) {
		int ecartX = Math.abs(this.x - autre.x);
		int ecartY = Math.abs(this.y - autre.y);
		return Math.max(ecartX, ecartY);
	}

	@Override
	public boolean equals(Object autre) {
		if (this == autre) {
			return true;
		}
		if (autre == null || autre.getClass() != this.getClass()) {
			return false;
		}
		Position autrePosition = (Position) autre;
		return this.x == autrePosition.x && this.y == autrePosition.y;
	}

	@Override
	public int hashCode() {
		return 31 * this.x + this.y;
	}

	@Override
	public String toString() {
		return "(" + this.x + ", " + this.y + ")";
	}
}
