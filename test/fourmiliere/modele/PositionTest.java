package fourmiliere.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.Test;

public class PositionTest {

	@Test
	public void testUnePositionAHuitVoisinesDistinctes() {
		Position centre = new Position(5, 5);
		List<Position> voisines = centre.voisines();

		assertEquals(8, voisines.size());
		assertEquals(8, new HashSet<Position>(voisines).size());
		assertFalse(voisines.contains(centre));
	}

	@Test
	public void testChaqueVoisineEstAUnPas() {
		Position centre = new Position(5, 5);
		for (Position voisine : centre.voisines()) {
			assertEquals(1, centre.distance(voisine));
		}
	}

	@Test
	public void testLaDistanceCompteLesPasEnHuitDirections() {
		assertEquals(0, new Position(2, 3).distance(new Position(2, 3)));
		assertEquals(4, new Position(0, 0).distance(new Position(4, 2)));
		assertEquals(4, new Position(4, 2).distance(new Position(0, 0)));
	}

	@Test
	public void testDeuxPositionsDeMemesCoordonneesSontEgales() {
		assertEquals(new Position(1, 2), new Position(1, 2));
		assertEquals(new Position(1, 2).hashCode(), new Position(1, 2).hashCode());
		assertNotEquals(new Position(1, 2), new Position(2, 1));
	}
}
