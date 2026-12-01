package engine;

import java.awt.Color;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

import javax.swing.JFrame;

import screen.Screen;

/**
 * Implements a frame to show screens on.
 * 
 * @author <a href="mailto:RobertoIA1987@gmail.com">Roberto Izquierdo Amo</a>
 * 
 */
@SuppressWarnings("serial")
public class Frame extends JFrame {

	/** Frame width. */
	private int width;
	/** Frame height. */
	private int height;
	/** Window width asked at start (Team ECE - KAN-76). */
	private final int windowWidth;
	/** Window height asked at start (Team ECE - KAN-76). */
	private final int windowHeight;
	/** Screen currently shown. */
	private Screen currentScreen;
	/** Current display mode (Team ECE - KAN-76). */
	private DisplayMode mode = DisplayMode.WINDOW;
	/** Where the game picture is drawn (Team ECE - KAN-76). */
	private volatile ViewScale view;

	/**
	 * Initializes the new frame.
	 * 
	 * @param width
	 *            Frame width.
	 * @param height
	 *            Frame height.
	 */
	public Frame(final int width, final int height) {
		this.windowWidth = width;
		this.windowHeight = height;
		setSize(width, height);
		setResizable(false);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		getContentPane().setBackground(Color.BLACK);

		setLocationRelativeTo(null);
		setVisible(true);

		Insets insets = getInsets();
		this.width = width - insets.left - insets.right;
		this.height = height - insets.top + insets.bottom;
		this.view = ViewScale.identity(this.width, this.height);
		setTitle("Invaders");

		addKeyListener(Core.getInputManager());

		getContentPane().addMouseMotionListener(Core.getInputManager());
		getContentPane().addMouseListener(Core.getInputManager());
		getContentPane().addComponentListener(new ComponentAdapter() {
			@Override
			public void componentResized(final ComponentEvent e) {
				updateView();
			}
		});
	}

	/**
	 * Shows the game in a window, a large window or fullscreen (Team ECE -
	 * KAN-76). The game keeps drawing at the same size; only the picture
	 * is stretched. Called from the game loop, between two frames.
	 *
	 * @param newMode
	 *            Display mode to use.
	 */
	public final void applyDisplay(final DisplayMode newMode) {
		GraphicsDevice device = getGraphicsConfiguration().getDevice();
		if (device.getFullScreenWindow() == this)
			device.setFullScreenWindow(null);
		dispose();
		this.mode = newMode;
		setUndecorated(newMode == DisplayMode.FULLSCREEN);

		if (newMode == DisplayMode.FULLSCREEN) {
			if (device.isFullScreenSupported()) {
				device.setFullScreenWindow(this);
			} else {
				setBounds(device.getDefaultConfiguration().getBounds());
				setVisible(true);
			}
		} else if (newMode == DisplayMode.LARGE) {
			setVisible(true);
			Insets insets = getInsets();
			Rectangle usable = GraphicsEnvironment
					.getLocalGraphicsEnvironment().getMaximumWindowBounds();
			ViewScale fit = ViewScale.fit(this.width, this.height,
					usable.width - insets.left - insets.right,
					usable.height - insets.top - insets.bottom);
			setSize(fit.getWidth() + insets.left + insets.right,
					fit.getHeight() + insets.top + insets.bottom);
			setLocationRelativeTo(null);
		} else {
			setSize(this.windowWidth, this.windowHeight);
			setLocationRelativeTo(null);
			setVisible(true);
		}
		validate();
		updateView();
		toFront();
		requestFocus();
	}

	/**
	 * Recomputes where the picture goes, after a change of window size.
	 */
	private void updateView() {
		if (this.mode == DisplayMode.WINDOW)
			this.view = ViewScale.identity(this.width, this.height);
		else
			this.view = ViewScale.fit(this.width, this.height,
					getContentPane().getWidth(),
					getContentPane().getHeight());
		Core.getInputManager().setView(
				this.view.isIdentity() ? null : this.view);
	}

	/**
	 * @return Where the game picture is drawn (Team ECE - KAN-76).
	 */
	public final ViewScale getView() {
		return this.view;
	}

	/**
	 * @return Current display mode (Team ECE - KAN-76).
	 */
	public final DisplayMode getDisplayMode() {
		return this.mode;
	}

	/**
	 * Sets current screen.
	 * 
	 * @param screen
	 *            Screen to show.
	 * @return Return code of the finished screen.
	 */
	public final int setScreen(final Screen screen) {
		currentScreen = screen;
		currentScreen.initialize();
		return currentScreen.run();
	}

	/**
	 * Getter for frame width.
	 * 
	 * @return Frame width.
	 */
	public final int getWidth() {
		return this.width;
	}

	/**
	 * Getter for frame height.
	 * 
	 * @return Frame height.
	 */

	public final int getHeight() {
		return this.height;
	}
}
