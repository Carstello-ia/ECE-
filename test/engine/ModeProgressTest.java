package engine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Tests for the progress kept per game mode (Team ECE - KAN-81).
 */
public class ModeProgressTest {

	/** Today, for the daily challenge. */
	private static final String DAY = "2026-12-02";

	@Test
	public void classicCountsTheStageReached() {
		ModeProgress progress = new ModeProgress(false);
		progress.stageStarted(GameMode.CLASSIC, 3);
		assertEquals(3, progress.progress(GameMode.CLASSIC));
		progress.stageCleared(GameMode.CLASSIC, 3, DAY);
		assertEquals(4, progress.progress(GameMode.CLASSIC));
		assertTrue(progress.isEarned(new ModeGoal(GameMode.CLASSIC, 4)));
		assertFalse(progress.isEarned(new ModeGoal(GameMode.CLASSIC, 7)));
	}

	@Test
	public void bestProgressIsKept() {
		ModeProgress progress = new ModeProgress(false);
		progress.stageStarted(GameMode.CLASSIC, 8);
		progress.stageStarted(GameMode.CLASSIC, 2);
		assertEquals(8, progress.progress(GameMode.CLASSIC));
	}

	@Test
	public void spaceOperaCountsSectorsCleared() {
		ModeProgress progress = new ModeProgress(false);
		progress.stageStarted(GameMode.SPACE_OPERA, 6);
		assertEquals(0, progress.progress(GameMode.SPACE_OPERA));
		progress.stageCleared(GameMode.SPACE_OPERA, 6, DAY);
		assertTrue(progress.isEarned(new ModeGoal(GameMode.SPACE_OPERA, 6)));
		assertEquals(0, progress.progress(GameMode.CLASSIC));
	}

	@Test
	public void survivalCountsFullLoops() {
		ModeProgress progress = new ModeProgress(false);
		progress.stageCleared(GameMode.SURVIVAL, 9, DAY);
		assertEquals(0, progress.progress(GameMode.SURVIVAL));
		progress.stageCleared(GameMode.SURVIVAL, 10, DAY);
		assertEquals(1, progress.progress(GameMode.SURVIVAL));
		progress.stageCleared(GameMode.SURVIVAL, 20, DAY);
		assertEquals(2, progress.progress(GameMode.SURVIVAL));
	}

	@Test
	public void dailyCountsOnceADayAndOnlyWhenFinished() {
		ModeProgress progress = new ModeProgress(false);
		progress.stageCleared(GameMode.DAILY, DailyChallenge.LENGTH - 1, DAY);
		assertEquals(0, progress.progress(GameMode.DAILY));
		progress.stageCleared(GameMode.DAILY, DailyChallenge.LENGTH, DAY);
		progress.stageCleared(GameMode.DAILY, DailyChallenge.LENGTH, DAY);
		assertEquals(1, progress.progress(GameMode.DAILY));
		progress.stageCleared(GameMode.DAILY, DailyChallenge.LENGTH,
				"2026-12-03");
		assertEquals(2, progress.progress(GameMode.DAILY));
	}

	@Test
	public void goalsDescribeWhatToDo() {
		assertEquals("Reach stage 7 in Classic",
				new ModeGoal(GameMode.CLASSIC, 7).describe());
		assertEquals("Clear sector 3 in Space Opera",
				new ModeGoal(GameMode.SPACE_OPERA, 3).describe());
		assertEquals("Survive 1 loop in Survival",
				new ModeGoal(GameMode.SURVIVAL, 1).describe());
		assertEquals("Complete 3 daily challenges",
				new ModeGoal(GameMode.DAILY, 3).describe());
	}
}
