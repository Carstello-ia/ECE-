package engine;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.URLDecoder;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.logging.Logger;

/**
 * Daily challenge (Team ECE - KAN-71). The date picks two twists and a
 * seed, so every player gets the same run on a given day. The run is
 * five stages long, ends on the mid-boss, and is always played at Normal.
 * Only the first run of the day goes on the daily leaderboard.
 */
public final class DailyChallenge {

	/** Changes to the normal stages, two of them each day. */
	public enum Twist {
		/** Formations move faster. */
		FAST_FORMATIONS("Fast formations"),
		/** Enemies shoot more often. */
		RAPID_FIRE("Rapid fire"),
		/** Divers from stage 1, twice as often. */
		DIVER_SWARM("Diver swarm"),
		/** Two more splitters on every stage. */
		SPLITTER_FLEET("Splitter fleet");

		/** Name shown on the mode menu. */
		private final String label;

		Twist(final String label) {
			this.label = label;
		}

		/** @return Name shown on the mode menu. */
		public String getLabel() {
			return this.label;
		}
	}

	/** Stages in a daily run: four waves, then the mid-boss. */
	public static final int LENGTH = 5;
	/** Twists picked each day. */
	public static final int TWISTS_PER_DAY = 2;
	/** Factor on the movement interval with fast formations. */
	static final double FAST_FACTOR = 0.75;
	/** Factor on the shooting interval with rapid fire. */
	static final double RAPID_FIRE_FACTOR = 0.7;
	/** Diver interval from stage 1 with the diver swarm, in ms. */
	static final int SWARM_FIRST_INTERVAL = 6000;
	/** Extra splitters with the splitter fleet. */
	static final int EXTRA_SPLITTERS = 2;
	/** File that remembers the last day a run was counted. */
	private static final String LAST_DAY_FILE = "daily-last";
	/** Mixes the day number into a seed. */
	private static final long SEED_MIX = 0x5DEECE66DL;

	/** Date of the challenge, fixed for the whole run. */
	private static LocalDate day = LocalDate.now();
	/** Whether to read and write the save file (off in unit tests). */
	private static boolean persistent = true;
	/** Last counted day when the save file is off. */
	private static LocalDate lastCountedInMemory;

	private DailyChallenge() {
	}

	/** Uses today's date for the next run. Called when the mode is picked. */
	public static void startToday() {
		day = LocalDate.now();
	}

	/** @return Date of the current challenge. */
	public static LocalDate day() {
		return day;
	}

	/**
	 * @param date
	 *            A day.
	 * @return Seed of that day, the same for every player.
	 */
	public static long seedFor(final LocalDate date) {
		return date.toEpochDay() * SEED_MIX + 11L;
	}

	/**
	 * @param date
	 *            A day.
	 * @return The two twists of that day.
	 */
	public static Set<Twist> twistsFor(final LocalDate date) {
		List<Twist> all = new ArrayList<Twist>();
		for (Twist twist : Twist.values())
			all.add(twist);
		java.util.Collections.shuffle(all, new Random(seedFor(date)));
		return EnumSet.copyOf(all.subList(0, TWISTS_PER_DAY));
	}

	/** @return Twists of the current challenge. */
	public static Set<Twist> twists() {
		return twistsFor(day);
	}

	/** @return "Today: twist + twist", shown on the mode menu. */
	public static String description() {
		StringBuilder text = new StringBuilder("Today: ");
		boolean first = true;
		for (Twist twist : twists()) {
			if (!first)
				text.append(" + ");
			text.append(twist.getLabel());
			first = false;
		}
		return text.toString();
	}

	/**
	 * @param level
	 *            Stage number.
	 * @return Random generator for the divers and splitters of that stage,
	 *         the same for every player on the day.
	 */
	public static Random randomFor(final int level) {
		return new Random(seedFor(day) + level);
	}

	/**
	 * Applies the movement and shooting twists to a stage.
	 *
	 * @param settings
	 *            Settings of the stage.
	 * @param twists
	 *            Twists of the day.
	 * @return Settings with the twists.
	 */
	public static GameSettings apply(final GameSettings settings,
			final Set<Twist> twists) {
		int speed = settings.getBaseSpeed();
		int shooting = settings.getShootingFrecuency();
		if (twists.contains(Twist.FAST_FORMATIONS))
			speed = Math.max(1, (int) Math.round(speed * FAST_FACTOR));
		if (twists.contains(Twist.RAPID_FIRE))
			shooting = Math.max(GameMode.MIN_SHOOTING_INTERVAL,
					(int) Math.round(shooting * RAPID_FIRE_FACTOR));
		if (speed == settings.getBaseSpeed()
				&& shooting == settings.getShootingFrecuency())
			return settings;
		return new GameSettings(settings.getFormationWidth(),
				settings.getFormationHeight(), speed, shooting,
				settings.isDiagonalMovement(),
				settings.getTwoHitEnemyCount());
	}

	/**
	 * @param level
	 *            Stage number.
	 * @param twists
	 *            Twists of the day.
	 * @return Time between two divers in ms, 0 for none.
	 */
	public static int diverInterval(final int level, final Set<Twist> twists) {
		int normal = EnemyVariants.diverInterval(level);
		if (!twists.contains(Twist.DIVER_SWARM))
			return normal;
		return normal == 0 ? SWARM_FIRST_INTERVAL : Math.max(
				EnemyVariants.MIN_DIVER_INTERVAL / 2, normal / 2);
	}

	/**
	 * @param level
	 *            Stage number.
	 * @param twists
	 *            Twists of the day.
	 * @return Number of splitters in the formation.
	 */
	public static int splitterCount(final int level, final Set<Twist> twists) {
		int normal = EnemyVariants.splitterCount(level);
		return twists.contains(Twist.SPLITTER_FLEET)
				? normal + EXTRA_SPLITTERS : normal;
	}

	/** @return Name of the leaderboard file of the current day. */
	public static String scoresFileName() {
		return "scores-daily-" + day.toString().replace("-", "");
	}

	/** @return True when a run already counted for the current day. */
	public static synchronized boolean isCountedToday() {
		LocalDate last = persistent ? loadLastDay() : lastCountedInMemory;
		return day.equals(last);
	}

	/** Remembers that the current day's run has been counted. */
	public static synchronized void markCounted() {
		if (!persistent) {
			lastCountedInMemory = day;
			return;
		}
		try (BufferedWriter writer = new BufferedWriter(
				new OutputStreamWriter(new FileOutputStream(saveFile()),
						Charset.forName("UTF-8")))) {
			writer.write(day.toString());
		} catch (IOException e) {
			Logger.getLogger(DailyChallenge.class.getName())
					.warning("Couldn't save the daily challenge day.");
		}
	}

	/**
	 * Turns the save file off and sets the date, for unit tests.
	 *
	 * @param date
	 *            Date of the challenge.
	 */
	static synchronized void useMemoryOnly(final LocalDate date) {
		persistent = false;
		lastCountedInMemory = null;
		day = date;
	}

	/** @return The last counted day, or null. */
	private static LocalDate loadLastDay() {
		try {
			File file = saveFile();
			if (!file.exists())
				return null;
			try (BufferedReader reader = new BufferedReader(
					new InputStreamReader(new FileInputStream(file),
							Charset.forName("UTF-8")))) {
				String line = reader.readLine();
				return line == null ? null : LocalDate.parse(line.trim());
			}
		} catch (IOException | java.time.format.DateTimeParseException e) {
			return null;
		}
	}

	/** @return The save file next to the running game. */
	private static File saveFile() throws IOException {
		String path = DailyChallenge.class.getProtectionDomain()
				.getCodeSource().getLocation().getPath();
		path = URLDecoder.decode(path, "UTF-8");
		return new File(new File(path).getParent(), LAST_DAY_FILE);
	}
}
