package engine;

/**
 * Play time of a stage shown in the HUD (Team ECE - KAN-27), moved out of
 * GameScreen (KAN-75). It starts after the countdown and does not count
 * the time spent in the pause menu.
 */
public final class StageClock {

	/** Time the stage started, in ms. */
	private final long start;
	/** Countdown before play, in ms. */
	private final long countdown;
	/** Time the game was paused, or -1. */
	private long pausedAt = -1;
	/** Total paused time, in ms. */
	private long pausedTotal;

	/**
	 * @param start
	 *            Time the stage started, in ms.
	 * @param countdown
	 *            Countdown before play, in ms.
	 */
	public StageClock(final long start, final long countdown) {
		this.start = start;
		this.countdown = countdown;
	}

	/**
	 * Called on each pause toggle.
	 *
	 * @param paused
	 *            True when the game was just paused.
	 * @param now
	 *            Current time, in ms.
	 */
	public void setPaused(final boolean paused, final long now) {
		if (paused) {
			this.pausedAt = now;
		} else if (this.pausedAt >= 0) {
			this.pausedTotal += now - this.pausedAt;
			this.pausedAt = -1;
		}
	}

	/**
	 * @param now
	 *            Current time, in ms.
	 * @return Time played, in ms.
	 */
	public long played(final long now) {
		long end = this.pausedAt >= 0 ? this.pausedAt : now;
		return Math.max(0, end - this.start - this.countdown
				- this.pausedTotal);
	}

	/**
	 * @param now
	 *            Current time, in ms.
	 * @return Time played as m:ss.
	 */
	public String format(final long now) {
		long seconds = played(now) / 1000;
		return String.format("%d:%02d", seconds / 60, seconds % 60);
	}
}
