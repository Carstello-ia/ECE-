package engine;

/**
 * What a player must do in a game mode to earn a ship look (Team ECE -
 * KAN-81). Each mode counts its own progress: the stage reached in
 * Classic, sectors cleared in Space Opera, loops survived in Survival and
 * daily challenges completed.
 */
public final class ModeGoal {

	/** Mode to play. */
	private final GameMode mode;
	/** Amount of progress needed. */
	private final int target;

	/**
	 * @param mode
	 *            Mode to play.
	 * @param target
	 *            Amount of progress needed, at least 1.
	 */
	public ModeGoal(final GameMode mode, final int target) {
		this.mode = mode;
		this.target = Math.max(1, target);
	}

	/** @return Mode to play. */
	public GameMode getMode() {
		return this.mode;
	}

	/** @return Amount of progress needed. */
	public int getTarget() {
		return this.target;
	}

	/**
	 * @return What to do, e.g. "Clear sector 6 in Space Opera".
	 */
	public String describe() {
		switch (this.mode) {
		case SPACE_OPERA:
			return "Clear sector " + this.target + " in Space Opera";
		case SURVIVAL:
			return "Survive " + this.target + " loop"
					+ (this.target > 1 ? "s" : "") + " in Survival";
		case DAILY:
			return "Complete " + this.target + " daily challenge"
					+ (this.target > 1 ? "s" : "");
		case BOSS_RUSH:
			return "Beat " + this.target + " boss"
					+ (this.target > 1 ? "es" : "") + " in Boss Rush";
		default:
			return "Reach stage " + this.target + " in "
					+ this.mode.getTitle();
		}
	}
}
