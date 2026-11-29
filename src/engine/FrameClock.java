package engine;

/**
 * Keeps the game loop on a fixed schedule (Team ECE - KAN-74). The old
 * loop slept "1000 / fps - time spent" after each frame, so any late
 * frame or coarse sleep (about 15 ms on many Windows machines) slowed the
 * whole game down, since movement is counted in frames. This clock aims
 * at absolute tick times instead: when a frame is late, the next ones run
 * without waiting until the game is back on time, so the game speed stays
 * the same. After a long stall it starts again from now rather than
 * rushing through dozens of frames.
 */
public final class FrameClock {

	/** Most frames the loop may run late before it gives up catching up. */
	public static final int MAX_CATCH_UP = 5;

	/** Time between two frames, in ns. */
	private final long period;
	/** Time the next frame is due, in ns (the first one is due now). */
	private long nextTick;

	/**
	 * @param fps
	 *            Frames per second wanted.
	 * @param now
	 *            Time of the first frame, in ns.
	 */
	public FrameClock(final int fps, final long now) {
		// Same frame length as the old loop (whole milliseconds), so the
		// game keeps the pace it was balanced at.
		this.period = (1000L / Math.max(1, fps)) * 1_000_000L;
		this.nextTick = now;
	}

	/** @return Time between two frames, in ns. */
	public long getPeriod() {
		return this.period;
	}

	/**
	 * Called after each frame: schedules the next one.
	 *
	 * @param now
	 *            Current time, in ns.
	 */
	public void tick(final long now) {
		this.nextTick += this.period;
		if (now - this.nextTick > MAX_CATCH_UP * this.period)
			this.nextTick = now + this.period;
	}

	/**
	 * @param now
	 *            Current time, in ns.
	 * @return Time to wait before the next frame, in ns; 0 when it is
	 *         already due.
	 */
	public long waitTime(final long now) {
		return Math.max(0, this.nextTick - now);
	}
}
