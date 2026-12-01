package engine;

/**
 * How the game window is shown (Team ECE - KAN-76).
 */
public enum DisplayMode {
	/** Original window size. */
	WINDOW("Window"),
	/** Window as big as the screen allows. */
	LARGE("Large window"),
	/** Whole screen, no window border. */
	FULLSCREEN("Fullscreen");

	/** Name shown in the settings. */
	private final String label;

	/**
	 * @param label
	 *            Name shown in the settings.
	 */
	DisplayMode(final String label) {
		this.label = label;
	}

	/** @return Name shown in the settings. */
	public String getLabel() {
		return this.label;
	}

	/**
	 * Next or previous mode, stopping at both ends.
	 *
	 * @param direction
	 *            -1 for the previous mode, +1 for the next one.
	 * @return The new mode.
	 */
	public DisplayMode step(final int direction) {
		int index = Math.max(0, Math.min(values().length - 1,
				ordinal() + Integer.signum(direction)));
		return values()[index];
	}

	/**
	 * Mode reached with the F11 key: fullscreen, or back to the window.
	 *
	 * @return The new mode.
	 */
	public DisplayMode toggleFullscreen() {
		return this == FULLSCREEN ? WINDOW : FULLSCREEN;
	}

	/**
	 * Reads a saved mode.
	 *
	 * @param name
	 *            Saved name, may be null.
	 * @return The mode, or WINDOW when the name is unknown.
	 */
	public static DisplayMode fromName(final String name) {
		if (name != null)
			for (DisplayMode mode : values())
				if (mode.name().equalsIgnoreCase(name.trim()))
					return mode;
		return WINDOW;
	}
}
