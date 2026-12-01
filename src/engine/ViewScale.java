package engine;

/**
 * Where the game picture goes inside the window, and how a point of the
 * window maps back to the game (Team ECE - KAN-76). The game always draws
 * at the same size; in a large window or in fullscreen the picture is
 * stretched to fit, keeping its shape, with black bars on the sides.
 */
public final class ViewScale {

	/** Width the game draws at. */
	private final int logicalWidth;
	/** Height the game draws at. */
	private final int logicalHeight;
	/** Left edge of the picture in the window. */
	private final int x;
	/** Top edge of the picture in the window. */
	private final int y;
	/** Width of the picture in the window. */
	private final int width;
	/** Height of the picture in the window. */
	private final int height;

	/**
	 * Builds a view.
	 *
	 * @param logicalWidth
	 *            Width the game draws at.
	 * @param logicalHeight
	 *            Height the game draws at.
	 * @param x
	 *            Left edge of the picture.
	 * @param y
	 *            Top edge of the picture.
	 * @param width
	 *            Width of the picture.
	 * @param height
	 *            Height of the picture.
	 */
	private ViewScale(final int logicalWidth, final int logicalHeight,
			final int x, final int y, final int width, final int height) {
		this.logicalWidth = logicalWidth;
		this.logicalHeight = logicalHeight;
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
	}

	/**
	 * Picture drawn as it is, in the top left corner.
	 *
	 * @param logicalWidth
	 *            Width the game draws at.
	 * @param logicalHeight
	 *            Height the game draws at.
	 * @return View with no scaling.
	 */
	public static ViewScale identity(final int logicalWidth,
			final int logicalHeight) {
		return new ViewScale(logicalWidth, logicalHeight, 0, 0,
				logicalWidth, logicalHeight);
	}

	/**
	 * Biggest picture that fits the area without changing its shape,
	 * centered.
	 *
	 * @param logicalWidth
	 *            Width the game draws at.
	 * @param logicalHeight
	 *            Height the game draws at.
	 * @param areaWidth
	 *            Width available.
	 * @param areaHeight
	 *            Height available.
	 * @return Centered view.
	 */
	public static ViewScale fit(final int logicalWidth,
			final int logicalHeight, final int areaWidth,
			final int areaHeight) {
		if (areaWidth <= 0 || areaHeight <= 0)
			return identity(logicalWidth, logicalHeight);
		double scale = Math.min(areaWidth / (double) logicalWidth,
				areaHeight / (double) logicalHeight);
		int w = Math.max(1, (int) Math.round(logicalWidth * scale));
		int h = Math.max(1, (int) Math.round(logicalHeight * scale));
		return new ViewScale(logicalWidth, logicalHeight,
				(areaWidth - w) / 2, (areaHeight - h) / 2, w, h);
	}

	/**
	 * @return True when the picture is drawn as it is.
	 */
	public boolean isIdentity() {
		return this.x == 0 && this.y == 0 && this.width == this.logicalWidth
				&& this.height == this.logicalHeight;
	}

	/**
	 * Converts a window position to a game position.
	 *
	 * @param windowX
	 *            Horizontal position in the window.
	 * @return Horizontal position in the game.
	 */
	public int toLogicalX(final int windowX) {
		return (int) Math.floor((windowX - this.x)
				* (double) this.logicalWidth / this.width);
	}

	/**
	 * Converts a window position to a game position.
	 *
	 * @param windowY
	 *            Vertical position in the window.
	 * @return Vertical position in the game.
	 */
	public int toLogicalY(final int windowY) {
		return (int) Math.floor((windowY - this.y)
				* (double) this.logicalHeight / this.height);
	}

	/** @return Left edge of the picture. */
	public int getX() {
		return this.x;
	}

	/** @return Top edge of the picture. */
	public int getY() {
		return this.y;
	}

	/** @return Width of the picture. */
	public int getWidth() {
		return this.width;
	}

	/** @return Height of the picture. */
	public int getHeight() {
		return this.height;
	}
}
