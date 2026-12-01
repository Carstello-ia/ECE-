package engine;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;

/**
 * Manages keyboard and mouse input for the provided screen.
 * 
 * @author <a href="mailto:RobertoIA1987@gmail.com">Roberto Izquierdo Amo</a>
 * 
 */
public final class InputManager implements KeyListener, MouseMotionListener, MouseListener {

	/** Number of recognised keys. */
	private static final int NUM_KEYS = 256;
	/** Array with the keys marked as pressed or not. */
	private static boolean[] keys;
	/** Singleton instance of the class. */
	private static InputManager instance;
	/** Current mouse X position. */
	private volatile int mouseX;
	/** Current mouse Y position. */
	private volatile int mouseY;
	/** Whether the mouse has moved since the last check. */
	private boolean isMoved = false;
	/** Whether a mouse button is currently held down. */
	private boolean isClick;
	/** Whether the left mouse button is held down. */
	private volatile boolean leftMousePressed;

	/**
	 * Private constructor.
	 */
	private InputManager() {
		keys = new boolean[NUM_KEYS];
	}

	/**
	 * Returns shared instance of InputManager.
	 * 
	 * @return Shared instance of InputManager.
	 */
	protected static InputManager getInstance() {
		if (instance == null)
			instance = new InputManager();
		return instance;
	}

	/**
	 * Returns true if the provided key is currently pressed.
	 * 
	 * @param keyCode
	 *            Key number to check.
	 * @return Key state.
	 */
	/** Last key pressed, or -1 (Team ECE - KAN-63). */
	private volatile int lastPressed = -1;
	/** F11 pressed and not handled yet (Team ECE - KAN-76). */
	private volatile boolean fullscreenRequested;
	/** Where the game picture is in the window, or null (KAN-76). */
	private volatile ViewScale view;

	public boolean isKeyDown(final int keyCode) {
		return keys[keyCode];
	}

	/**
	 * Changes the state of the key to pressed.
	 * 
	 * @param key
	 *            Key pressed.
	 */
	@Override
	public void keyPressed(final KeyEvent key) {
		if (key.getKeyCode() >= 0 && key.getKeyCode() < NUM_KEYS)
			keys[key.getKeyCode()] = true;
		this.lastPressed = key.getKeyCode();
		if (key.getKeyCode() == KeyEvent.VK_F11)
			this.fullscreenRequested = true;
	}

	/**
	 * Returns whether F11 was pressed since the last call, and forgets it
	 * (Team ECE - KAN-76).
	 *
	 * @return True when the player asked to switch fullscreen.
	 */
	public synchronized boolean takeFullscreenRequest() {
		boolean requested = this.fullscreenRequested;
		this.fullscreenRequested = false;
		return requested;
	}

	/**
	 * Sets where the game picture is, so mouse positions are converted to
	 * game positions in a large window or in fullscreen (KAN-76).
	 *
	 * @param newView
	 *            Current view, or null to keep window positions.
	 */
	public void setView(final ViewScale newView) {
		this.view = newView;
	}

	/**
	 * Stores the mouse position in game coordinates (KAN-76).
	 *
	 * @param e
	 *            Mouse event.
	 */
	private void storeMouse(final MouseEvent e) {
		ViewScale current = this.view;
		if (current == null) {
			mouseX = e.getX();
			mouseY = e.getY();
		} else {
			mouseX = current.toLogicalX(e.getX());
			mouseY = current.toLogicalY(e.getY());
		}
	}

	/**
	 * Returns the last key pressed and forgets it, for the key remapping
	 * in the settings (Team ECE - KAN-63).
	 *
	 * @return Key code, or -1 if no key was pressed since the last call.
	 */
	public synchronized int takeLastPressed() {
		int key = this.lastPressed;
		this.lastPressed = -1;
		return key;
	}

	/**
	 * Changes the state of the key to not pressed.
	 * 
	 * @param key
	 *            Key released.
	 */
	@Override
	public void keyReleased(final KeyEvent key) {
		if (key.getKeyCode() >= 0 && key.getKeyCode() < NUM_KEYS)
			keys[key.getKeyCode()] = false;
	}

	/**
	 * Does nothing.
	 * 
	 * @param key
	 *            Key typed.
	 */
	@Override
	public void keyTyped(final KeyEvent key) {

	}

	/**
	 * Returns the current mouse X position.
	 *
	 * @return Current mouse X position.
	 */
	public int getMouseX() {
		return mouseX;
	}

	/**
	 * Returns the current mouse Y position.
	 *
	 * @return Current mouse Y position.
	 */
	public int getMouseY() {
		return mouseY;
	}
	
	/**
	 * Returns whether a mouse button is currently held down.
	 *
	 * @return true if a mouse button is held down.
	 */
	public boolean isMousePressed() { 
		return isClick;
	}

	/**
	 * Updates the mouse position and records mouse movement.
	 *
	 * @param e
	 * 			Mouse movement event.
	 */
	@Override
	public void mouseMoved(final MouseEvent e) {
		storeMouse(e);
		isMoved = true;

	}

	/**
	 * Returns whether the mouse has moved since the last check
	 *
	 *  @return true if movement was recorded
	 */

	public boolean isMouseMoved() {
		boolean moved = isMoved;
		isMoved = false;
		return moved;
	}
	/**
	 * Updates the mouse position and records movement while dragging.
	 *
	 * @param e
	 *            Mouse drag event containing the current pointer position.
	 */
	@Override
	public void mouseDragged(final MouseEvent e) {
		mouseMoved(e);
	}
	/**
	 * Does nothing.
	 * 
	 * @param e Mouse event.
	 */
	@Override
	public void mouseClicked(final MouseEvent e) {
	}
	/**
	 * Marks the mouse button as pressed
	 * 
	 * @param e Mouse event containing button and position information.
	 */
	@Override
	public void mousePressed(final MouseEvent e) {
		storeMouse(e);
		isClick = true;
		if (e.getButton() == MouseEvent.BUTTON1)
			this.leftMousePressed = true;
	}
	/**
	 * Marks the mouse buttons as released
	 *
	 * @param e Mouse event containing button and position information.
	 */
	@Override
	public void mouseReleased(final MouseEvent e) {
		isClick = false;
		storeMouse(e);
		if (e.getButton() == MouseEvent.BUTTON1)
			this.leftMousePressed = false;
	}
	/**
	 * Does nothing.
	 * 
	 * @param e Mouse event.
	 *            
	 */
	@Override
	public void mouseEntered(final MouseEvent e) {

	}


	/**
	 * Clears the mouse button state when the mouse exits the component.
	 * 
	 * @param e Mouse event.
	 */
	@Override
	public void mouseExited(final MouseEvent e) {
		isClick = false;
		this.leftMousePressed = false;
	}

	/**
	 * Returns whether the left mouse button is currently held down.
	 *
	 * @return true if the left mouse button is held down.
	 */
	public boolean isLeftMousePressed() {
		return this.leftMousePressed;
	}
}
