package engine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import engine.DrawManager.SpriteType;
import entity.EnemyShip;

/** Parts moved out of GameScreen (KAN-75). */
public class GameScreenPartsTest {

	private static EnemyShip at(final int x, final int y) {
		return new EnemyShip(x, y, SpriteType.EnemyShipA1); // 24 x 16
	}

	@Test
	public void overlappingBoxesCollide() {
		assertTrue(Collisions.overlap(at(0, 0), at(10, 5)));
		assertTrue(Collisions.overlap(at(10, 5), at(0, 0)));
	}

	@Test
	public void touchingEdgesDoNotCollide() {
		assertFalse(Collisions.overlap(at(0, 0), at(24, 0)));
		assertFalse(Collisions.overlap(at(0, 0), at(0, 16)));
		assertTrue(Collisions.overlap(at(0, 0), at(23, 15)));
	}

	@Test
	public void sparklesAreAddedAndFadeAway() throws InterruptedException {
		ParticleField field = new ParticleField();
		field.sparkles(at(100, 100));
		assertEquals(ParticleField.KILL_SPARKLES, field.size());
		field.hitSparks(at(100, 100));
		field.bossBurst(at(100, 100));
		assertEquals(ParticleField.KILL_SPARKLES + ParticleField.HIT_SPARKS
				+ ParticleField.BOSS_SPARKLES, field.size());
		field.update(0, 448, 520);
		assertTrue(field.size() > 0);
		// Sparkles live 400 to 700 ms.
		Thread.sleep(750);
		field.update(0, 448, 520);
		assertEquals(0, field.size());
	}

	@Test
	public void sparklesOutsideThePlayAreaAreRemoved() {
		ParticleField field = new ParticleField();
		field.sparkles(at(100, 10));
		// Everything above y = 200 is outside the play area.
		field.update(200, 448, 520);
		assertEquals(0, field.size());
	}

	@Test
	public void stageClockSkipsTheCountdownAndPauses() {
		StageClock clock = new StageClock(1000, 3000);
		assertEquals(0, clock.played(2000));
		assertEquals(5000, clock.played(9000));
		clock.setPaused(true, 9000);
		assertEquals(5000, clock.played(20000));
		clock.setPaused(false, 20000);
		assertEquals(6000, clock.played(21000));
		assertEquals("0:06", clock.format(21000));
		assertEquals("1:05", clock.format(1000 + 3000 + 11000 + 65000));
	}

	@Test
	public void resumeWithoutPauseChangesNothing() {
		StageClock clock = new StageClock(0, 0);
		clock.setPaused(false, 5000);
		assertEquals(5000, clock.played(5000));
	}
}
