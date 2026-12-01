package engine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Test;

/**
 * Tests for the destructible bunkers (Team ECE - KAN-77).
 */
public class BunkerTest {

	/** Cells of a full bunker, from its shape. */
	private static final int FULL = 8 + 10 + 12 * 3 + 6 + 4;

	@Test
	public void newBunkerHasTheClassicShape() {
		Bunker bunker = new Bunker(0, 0);
		assertEquals(FULL, bunker.standingCells());
		assertFalse(bunker.isStanding(0, 0));
		assertTrue(bunker.isStanding(0, 2));
		assertFalse(bunker.isStanding(Bunker.ROWS - 1, 5));
	}

	@Test
	public void rowIsSpreadEvenlyInsideTheScreen() {
		List<Bunker> row = Bunker.row(448, 400, 4);
		assertEquals(4, row.size());
		int gap = row.get(0).getX();
		for (int i = 1; i < 4; i++)
			assertEquals(gap, row.get(i).getX() - row.get(i - 1).getX()
					- Bunker.WIDTH);
		assertTrue(row.get(3).getX() + Bunker.WIDTH <= 448);
		assertEquals(400, row.get(2).getY());
	}

	@Test
	public void bulletMissingTheBunkerIsNotStopped() {
		Bunker bunker = new Bunker(100, 100);
		assertFalse(bunker.hit(50, 100, 3, 6, true));
		assertFalse(bunker.hit(100, 130, 3, 6, true));
		assertEquals(FULL, bunker.standingCells());
	}

	@Test
	public void playerBulletChipsTheBottomFirst() {
		Bunker bunker = new Bunker(100, 100);
		// Column 0 stands on rows 2 to 6.
		assertTrue(bunker.hit(100, 100, 1, Bunker.HEIGHT, true));
		assertFalse(bunker.isStanding(6, 0));
		assertFalse(bunker.isStanding(5, 0));
		assertTrue(bunker.isStanding(2, 0));
	}

	@Test
	public void enemyBulletChipsTheTopFirst() {
		Bunker bunker = new Bunker(100, 100);
		assertTrue(bunker.hit(100 + 5 * Bunker.CELL, 98, 1, 6, false));
		assertFalse(bunker.isStanding(0, 5));
		assertFalse(bunker.isStanding(0, 4));
		assertFalse(bunker.isStanding(0, 6));
		assertFalse(bunker.isStanding(1, 5));
		assertTrue(bunker.isStanding(2, 5));
	}

	@Test
	public void repeatedShotsDigAHoleThrough() {
		Bunker bunker = new Bunker(0, 0);
		int col = 2 * Bunker.CELL;
		int hits = 0;
		while (bunker.hit(col, 0, 1, Bunker.HEIGHT, true))
			hits++;
		assertTrue(hits > 0 && hits <= Bunker.ROWS);
		for (int row = 0; row < Bunker.ROWS; row++)
			assertFalse(bunker.isStanding(row, 2));
	}

	@Test
	public void bulletGoesThroughTheArch() {
		Bunker bunker = new Bunker(0, 0);
		// Under the arch, below row 4, column 5 is empty.
		assertFalse(bunker.hit(5 * Bunker.CELL, 5 * Bunker.CELL, 1,
				2 * Bunker.CELL, true));
	}

	@Test
	public void enemyFlyingThroughErasesWhatItTouches() {
		Bunker bunker = new Bunker(0, 0);
		int erased = bunker.erase(0, 0, Bunker.WIDTH, 2 * Bunker.CELL);
		assertEquals(8 + 10, erased);
		assertEquals(FULL - erased, bunker.standingCells());
		assertEquals(0, bunker.erase(0, 0, Bunker.WIDTH, 2 * Bunker.CELL));
	}
}
