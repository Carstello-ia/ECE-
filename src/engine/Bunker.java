package engine;

import java.util.ArrayList;
import java.util.List;

/**
 * Shield between the player and the enemies, made of small cells that
 * break one by one (Team ECE - KAN-77). Bullets from both sides chip it
 * away where they hit; enemies flying through it erase what they touch.
 * Pure logic, drawn by GameScreen.
 */
public final class Bunker {

	/** Size of one cell, in pixels. */
	public static final int CELL = 3;
	/** Cells across. */
	public static final int COLUMNS = 12;
	/** Cells down. */
	public static final int ROWS = 7;
	/** Bunker width in pixels. */
	public static final int WIDTH = COLUMNS * CELL;
	/** Bunker height in pixels. */
	public static final int HEIGHT = ROWS * CELL;

	/** Classic shape: cut top corners and an arch underneath. */
	private static final String[] SHAPE = {
			"..########..",
			".##########.",
			"############",
			"############",
			"############",
			"###......###",
			"##........##" };

	/** Left edge in pixels. */
	private final int x;
	/** Top edge in pixels. */
	private final int y;
	/** Cells still standing, [row][column]. */
	private final boolean[][] cells = new boolean[ROWS][COLUMNS];

	/**
	 * Builds a full bunker.
	 *
	 * @param x
	 *            Left edge.
	 * @param y
	 *            Top edge.
	 */
	public Bunker(final int x, final int y) {
		this.x = x;
		this.y = y;
		for (int row = 0; row < ROWS; row++)
			for (int col = 0; col < COLUMNS; col++)
				this.cells[row][col] = SHAPE[row].charAt(col) == '#';
	}

	/**
	 * Places bunkers evenly across the screen.
	 *
	 * @param screenWidth
	 *            Width of the play area.
	 * @param top
	 *            Top edge of the row.
	 * @param count
	 *            Number of bunkers.
	 * @return The bunkers, left to right.
	 */
	public static List<Bunker> row(final int screenWidth, final int top,
			final int count) {
		List<Bunker> bunkers = new ArrayList<Bunker>();
		int gap = (screenWidth - count * WIDTH) / (count + 1);
		for (int i = 0; i < count; i++)
			bunkers.add(new Bunker(gap + i * (WIDTH + gap), top));
		return bunkers;
	}

	/**
	 * A bullet reaches the bunker. When its box touches a standing cell,
	 * the first cell in its path breaks with a small crater around it, and
	 * the bullet should be removed.
	 *
	 * @param left
	 *            Bullet left edge.
	 * @param top
	 *            Bullet top edge.
	 * @param width
	 *            Bullet width.
	 * @param height
	 *            Bullet height.
	 * @param goingUp
	 *            True for a player bullet, which hits the lowest cell
	 *            first; false for an enemy bullet, which hits the highest.
	 * @return True when the bullet hit the bunker.
	 */
	public boolean hit(final int left, final int top, final int width,
			final int height, final boolean goingUp) {
		int firstCol = Math.max(0, (left - this.x) / CELL);
		int lastCol = Math.min(COLUMNS - 1,
				(left + width - 1 - this.x) / CELL);
		int firstRow = Math.max(0, (top - this.y) / CELL);
		int lastRow = Math.min(ROWS - 1, (top + height - 1 - this.y) / CELL);
		if (left + width <= this.x || left >= this.x + WIDTH
				|| top + height <= this.y || top >= this.y + HEIGHT)
			return false;

		for (int step = 0; step <= lastRow - firstRow; step++) {
			int row = goingUp ? lastRow - step : firstRow + step;
			for (int col = firstCol; col <= lastCol; col++)
				if (this.cells[row][col]) {
					crater(row, col, goingUp);
					return true;
				}
		}
		return false;
	}

	/**
	 * Breaks the cell hit and its neighbours on the side the bullet came
	 * from and one cell deeper.
	 *
	 * @param row
	 *            Row of the cell hit.
	 * @param col
	 *            Column of the cell hit.
	 * @param goingUp
	 *            Direction of the bullet.
	 */
	private void crater(final int row, final int col, final boolean goingUp) {
		int deeper = goingUp ? row - 1 : row + 1;
		breakCell(row, col);
		breakCell(row, col - 1);
		breakCell(row, col + 1);
		breakCell(deeper, col);
	}

	/**
	 * Breaks one cell, ignoring positions outside the bunker.
	 *
	 * @param row
	 *            Row.
	 * @param col
	 *            Column.
	 */
	private void breakCell(final int row, final int col) {
		if (row >= 0 && row < ROWS && col >= 0 && col < COLUMNS)
			this.cells[row][col] = false;
	}

	/**
	 * Erases every cell under a box, for an enemy flying through.
	 *
	 * @param left
	 *            Box left edge.
	 * @param top
	 *            Box top edge.
	 * @param width
	 *            Box width.
	 * @param height
	 *            Box height.
	 * @return Number of cells erased.
	 */
	public int erase(final int left, final int top, final int width,
			final int height) {
		int erased = 0;
		for (int row = 0; row < ROWS; row++)
			for (int col = 0; col < COLUMNS; col++) {
				int cellX = this.x + col * CELL;
				int cellY = this.y + row * CELL;
				if (this.cells[row][col] && cellX < left + width
						&& cellX + CELL > left && cellY < top + height
						&& cellY + CELL > top) {
					this.cells[row][col] = false;
					erased++;
				}
			}
		return erased;
	}

	/**
	 * @param row
	 *            Row.
	 * @param col
	 *            Column.
	 * @return True when the cell is still standing.
	 */
	public boolean isStanding(final int row, final int col) {
		return this.cells[row][col];
	}

	/**
	 * @return Number of cells still standing.
	 */
	public int standingCells() {
		int count = 0;
		for (boolean[] row : this.cells)
			for (boolean cell : row)
				if (cell)
					count++;
		return count;
	}

	/** @return Left edge in pixels. */
	public int getX() {
		return this.x;
	}

	/** @return Top edge in pixels. */
	public int getY() {
		return this.y;
	}
}
