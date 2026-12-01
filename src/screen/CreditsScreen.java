package screen;

import java.awt.event.KeyEvent;
import java.util.List;

import engine.Credits;

/**
 * Credits rolling over the stars: every course team and what it brought to
 * the game (Team ECE - KAN-78). Space speeds it up, esc goes back, and the
 * screen closes on its own at the end.
 */
public class CreditsScreen extends Screen {

	/** Space kept free under the top edge. */
	private static final int TOP_MARGIN = 40;
	/** Space kept free above the key hints. */
	private static final int BOTTOM_MARGIN = 60;

	/** Lines to show. */
	private final List<Credits.Line> lines = Credits.lines();
	/** Stars behind the text. */
	private final Starfield starfield;
	/** How far the text has scrolled, in pixels. */
	private double offset;
	/** Time of the previous frame. */
	private long lastFrame;

	/**
	 * Constructor, establishes the properties of the screen.
	 *
	 * @param width
	 *            Screen width.
	 * @param height
	 *            Screen height.
	 * @param fps
	 *            Frames per second, frame rate at which the game is run.
	 */
	public CreditsScreen(final int width, final int height, final int fps) {
		super(width, height, fps);
		this.returnCode = 1;
		this.starfield = new Starfield(width, height);
		this.lastFrame = System.currentTimeMillis();
	}

	/**
	 * Starts the action.
	 *
	 * @return Next screen code.
	 */
	@Override
	public final int run() {
		super.run();
		return this.returnCode;
	}

	/**
	 * Scrolls the text and checks for esc.
	 */
	@Override
	protected final void update() {
		super.update();
		long now = System.currentTimeMillis();
		this.starfield.update();
		boolean fast = this.inputManager.isKeyDown(KeyEvent.VK_SPACE);
		this.offset = Credits.scroll(this.offset, now - this.lastFrame, fast);
		this.lastFrame = now;

		if (this.inputDelay.checkFinished()
				&& this.inputManager.isKeyDown(KeyEvent.VK_ESCAPE)) {
			engine.soundEngine.MenuSounds.playCancel();
			this.isRunning = false;
		}
		if (Credits.isOver(this.offset, this.getHeight()))
			this.isRunning = false;
		draw();
	}

	/**
	 * Draws the stars, the visible lines and the key hints.
	 */
	private void draw() {
		this.drawManager.initDrawing(this);
		this.drawManager.drawStarfield(this, this.starfield);
		int start = this.getHeight() - (int) this.offset;
		for (int i = 0; i < this.lines.size(); i++) {
			int y = start + i * Credits.LINE_SPACING;
			if (y > TOP_MARGIN && y < this.getHeight() - BOTTOM_MARGIN)
				this.drawManager.drawCreditsLine(this, this.lines.get(i), y);
		}
		this.drawManager.drawKeyHints(this, "space faster, esc back");
		this.drawManager.completeDrawing(this);
	}
}
