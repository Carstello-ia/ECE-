package engine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** Daily challenge (KAN-71). */
public class DailyChallengeTest {

	private static final LocalDate DAY = LocalDate.of(2026, 11, 29);
	private final GameSettings stage = new GameSettings(5, 4, 40, 2000);

	@Before
	public void setUp() {
		DailyChallenge.useMemoryOnly(DAY);
		Difficulty.useMemoryOnly();
	}

	@After
	public void tearDown() {
		GameMode.select(GameMode.CLASSIC);
	}

	@Test
	public void sameDaySameRun() {
		assertEquals(DailyChallenge.seedFor(DAY),
				DailyChallenge.seedFor(LocalDate.of(2026, 11, 29)));
		assertEquals(DailyChallenge.twistsFor(DAY),
				DailyChallenge.twistsFor(LocalDate.of(2026, 11, 29)));
		assertEquals(DailyChallenge.randomFor(3).nextInt(),
				DailyChallenge.randomFor(3).nextInt());
	}

	@Test
	public void twoTwistsEachDayAndTheyChange() {
		Set<Set<DailyChallenge.Twist>> seen = new HashSet<Set<DailyChallenge.Twist>>();
		for (int i = 0; i < 30; i++) {
			Set<DailyChallenge.Twist> twists = DailyChallenge
					.twistsFor(DAY.plusDays(i));
			assertEquals(DailyChallenge.TWISTS_PER_DAY, twists.size());
			seen.add(twists);
		}
		assertTrue(seen.size() > 1);
		assertNotEquals(DailyChallenge.seedFor(DAY),
				DailyChallenge.seedFor(DAY.plusDays(1)));
	}

	@Test
	public void descriptionNamesTheTwists() {
		String text = DailyChallenge.description();
		assertTrue(text.startsWith("Today: "));
		for (DailyChallenge.Twist twist : DailyChallenge.twists())
			assertTrue(text.contains(twist.getLabel()));
		assertEquals(text, GameMode.DAILY.getDescription());
	}

	@Test
	public void twistsChangeTheStage() {
		GameSettings fast = DailyChallenge.apply(stage,
				EnumSet.of(DailyChallenge.Twist.FAST_FORMATIONS,
						DailyChallenge.Twist.RAPID_FIRE));
		assertEquals(30, fast.getBaseSpeed());
		assertEquals(1400, fast.getShootingFrecuency());
		assertSame(stage, DailyChallenge.apply(stage,
				EnumSet.of(DailyChallenge.Twist.DIVER_SWARM)));
	}

	@Test
	public void swarmAndFleetChangeTheEnemies() {
		Set<DailyChallenge.Twist> none = EnumSet.noneOf(DailyChallenge.Twist.class);
		assertEquals(0, DailyChallenge.diverInterval(1, none));
		assertEquals(DailyChallenge.SWARM_FIRST_INTERVAL, DailyChallenge
				.diverInterval(1, EnumSet.of(DailyChallenge.Twist.DIVER_SWARM)));
		assertEquals(3500, DailyChallenge
				.diverInterval(3, EnumSet.of(DailyChallenge.Twist.DIVER_SWARM)));
		assertEquals(0, DailyChallenge.splitterCount(1, none));
		assertEquals(2, DailyChallenge.splitterCount(1,
				EnumSet.of(DailyChallenge.Twist.SPLITTER_FLEET)));
	}

	@Test
	public void fiveStagesEndingOnTheMidBoss() {
		assertTrue(GameMode.DAILY.hasLevel(1));
		assertTrue(GameMode.DAILY.hasLevel(5));
		assertFalse(GameMode.DAILY.hasLevel(6));
		assertEquals(1, GameMode.DAILY.firstLevel());
		assertFalse(GameMode.DAILY.showsTutorial());
	}

	@Test
	public void alwaysPlayedAtNormal() {
		Difficulty.select(Difficulty.HARD);
		assertSame(Difficulty.NORMAL, GameMode.DAILY.difficulty());
		assertSame(Difficulty.HARD, GameMode.CLASSIC.difficulty());
	}

	@Test
	public void onlyTheFirstRunOfTheDayCounts() {
		assertFalse(DailyChallenge.isCountedToday());
		DailyChallenge.markCounted();
		assertTrue(DailyChallenge.isCountedToday());
		DailyChallenge.useMemoryOnly(DAY.plusDays(1));
		assertFalse(DailyChallenge.isCountedToday());
	}

	@Test
	public void oneLeaderboardPerDay() {
		assertEquals("scores-daily-20261129", DailyChallenge.scoresFileName());
		assertEquals("scores-daily-20261129",
				FileManager.scoresFileName(GameMode.DAILY));
	}
}
