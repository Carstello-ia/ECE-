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
import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;
import java.util.logging.Logger;

/**
 * How far the player got in each game mode, kept between sessions (Team
 * ECE - KAN-81). It unlocks the ship looks earned by playing a mode:
 * stage reached in Classic, sectors cleared in Space Opera, loops
 * survived in Survival and daily challenges completed.
 */
public final class ModeProgress {

	/** Save file, next to the scores. */
	private static final String FILE_NAME = "mode-progress";
	/** Shared instance. */
	private static ModeProgress instance;

	/** Progress per mode. */
	private final Map<GameMode, Integer> progress =
			new EnumMap<GameMode, Integer>(GameMode.class);
	/** Last day a daily challenge was counted, e.g. 2026-12-02. */
	private String lastDailyDay = "";
	/** Whether changes are written to disk. */
	private final boolean persistent;
	/** Logger. */
	private final Logger logger = Core.getLogger();

	/**
	 * Progress kept in memory only, for tests.
	 *
	 * @param persistent
	 *            True to read and write the save file.
	 */
	ModeProgress(final boolean persistent) {
		this.persistent = persistent;
		if (persistent)
			load();
	}

	/**
	 * @return The saved progress.
	 */
	public static synchronized ModeProgress getInstance() {
		if (instance == null)
			instance = new ModeProgress(true);
		return instance;
	}

	/**
	 * @param mode
	 *            Game mode.
	 * @return Progress in that mode.
	 */
	public int progress(final GameMode mode) {
		Integer value = this.progress.get(mode);
		return value == null ? 0 : value;
	}

	/**
	 * @param goal
	 *            Goal of a ship look.
	 * @return True once the goal is reached.
	 */
	public boolean isEarned(final ModeGoal goal) {
		return progress(goal.getMode()) >= goal.getTarget();
	}

	/**
	 * A stage starts. In Classic, reaching a stage is what counts.
	 *
	 * @param mode
	 *            Game mode.
	 * @param level
	 *            Stage that starts.
	 */
	public void stageStarted(final GameMode mode, final int level) {
		if (mode == GameMode.CLASSIC)
			raise(mode, level);
	}

	/**
	 * A stage is cleared.
	 *
	 * @param mode
	 *            Game mode.
	 * @param level
	 *            Stage cleared.
	 * @param day
	 *            Today, e.g. 2026-12-02, so a daily challenge counts once.
	 */
	public void stageCleared(final GameMode mode, final int level,
			final String day) {
		switch (mode) {
		case SPACE_OPERA:
			raise(mode, level);
			break;
		case SURVIVAL:
			raise(mode, level / GameMode.RUN_LENGTH);
			break;
		case BOSS_RUSH:
			raise(mode, progress(mode) + 1);
			break;
		case DAILY:
			if (level >= DailyChallenge.LENGTH && !day.equals(this.lastDailyDay)) {
				this.lastDailyDay = day;
				raise(mode, progress(mode) + 1);
			}
			break;
		default:
			raise(mode, level + 1);
			break;
		}
	}

	/**
	 * Keeps the best value and saves it.
	 *
	 * @param mode
	 *            Game mode.
	 * @param value
	 *            New value.
	 */
	private void raise(final GameMode mode, final int value) {
		if (value <= progress(mode))
			return;
		this.progress.put(mode, value);
		save();
	}

	/** @return The save file next to the running game. */
	private File saveFile() throws IOException {
		String path = ModeProgress.class.getProtectionDomain()
				.getCodeSource().getLocation().getPath();
		path = URLDecoder.decode(path, "UTF-8");
		return new File(new File(path).getParent(), FILE_NAME);
	}

	/** Reads the saved progress. A missing or broken file means none. */
	private void load() {
		try {
			File file = saveFile();
			if (!file.exists())
				return;
			Properties properties = new Properties();
			try (BufferedReader reader = new BufferedReader(
					new InputStreamReader(new FileInputStream(file),
							Charset.forName("UTF-8")))) {
				properties.load(reader);
			}
			for (GameMode mode : GameMode.values()) {
				String value = properties.getProperty(mode.name());
				if (value != null)
					this.progress.put(mode,
							Math.max(0, Integer.parseInt(value.trim())));
			}
			this.lastDailyDay = properties.getProperty("daily.last", "");
		} catch (IOException | NumberFormatException e) {
			this.logger.warning("Couldn't load mode progress.");
		}
	}

	/** Writes the progress. A failed save is logged and the game goes on. */
	private void save() {
		if (!this.persistent)
			return;
		try {
			Properties properties = new Properties();
			for (Map.Entry<GameMode, Integer> entry : this.progress.entrySet())
				properties.setProperty(entry.getKey().name(),
						Integer.toString(entry.getValue()));
			properties.setProperty("daily.last", this.lastDailyDay);
			try (BufferedWriter writer = new BufferedWriter(
					new OutputStreamWriter(new FileOutputStream(saveFile()),
							Charset.forName("UTF-8")))) {
				properties.store(writer, "Progress in each game mode");
			}
		} catch (IOException e) {
			this.logger.warning("Couldn't save mode progress: "
					+ e.getMessage());
		}
	}
}
