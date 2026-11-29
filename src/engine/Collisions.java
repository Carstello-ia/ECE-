package engine;

import entity.Entity;

/**
 * Hit test between two entities, moved out of GameScreen so it can be
 * tested on its own (Team ECE - KAN-75). Same rule as before: two boxes
 * touch when their centres are closer than half their sizes added up, on
 * both axes.
 */
public final class Collisions {

	private Collisions() {
	}

	/**
	 * @param a
	 *            First entity, usually the bullet.
	 * @param b
	 *            Second entity, usually the ship.
	 * @return True when the two boxes overlap.
	 */
	public static boolean overlap(final Entity a, final Entity b) {
		int centerAX = a.getPositionX() + a.getWidth() / 2;
		int centerAY = a.getPositionY() + a.getHeight() / 2;
		int centerBX = b.getPositionX() + b.getWidth() / 2;
		int centerBY = b.getPositionY() + b.getHeight() / 2;
		int maxDistanceX = a.getWidth() / 2 + b.getWidth() / 2;
		int maxDistanceY = a.getHeight() / 2 + b.getHeight() / 2;
		return Math.abs(centerAX - centerBX) < maxDistanceX
				&& Math.abs(centerAY - centerBY) < maxDistanceY;
	}
}
