package engine;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import entity.Entity;
import entity.Particle;

/**
 * Sparkles of the game screen (Team ECE - KAN-75): the VFX team's kill
 * sparkles, the hit sparks and the boss explosion, with their update.
 * Moved out of GameScreen without changing what is drawn.
 */
public final class ParticleField {

	/** Colours the sparkles can have. AUTHORED BY: VFX TEAM (Effection) */
	static final Color[] SPARKLE_COLORS = { Color.WHITE, Color.YELLOW,
			Color.ORANGE, Color.CYAN };
	/** Sparkles when an enemy is destroyed. */
	static final int KILL_SPARKLES = 14;
	/** Sparks when a two-hit enemy survives a hit (KAN-66). */
	static final int HIT_SPARKS = 6;
	/** Sparkles when a boss is destroyed (KAN-66). */
	static final int BOSS_SPARKLES = 48;

	/** Sparkles on screen. */
	private final List<Particle> particles = new ArrayList<Particle>();

	/**
	 * Sparkles where an enemy was destroyed, in random colours. Must be
	 * called before the entity is removed, while its position is valid.
	 * AUTHORED BY: VFX TEAM (Effection)
	 *
	 * @param entity
	 *            Entity that was destroyed.
	 */
	public void sparkles(final Entity entity) {
		float centerX = centerX(entity);
		float centerY = entity.getPositionY() + entity.getHeight() / 2f;
		for (int i = 0; i < KILL_SPARKLES; i++) {
			Color color = SPARKLE_COLORS[(int) (Math.random()
					* SPARKLE_COLORS.length)];
			this.particles.add(new Particle(centerX, centerY, color));
		}
	}

	/**
	 * Small burst of sparks under a two-hit enemy that survived a hit
	 * (KAN-66).
	 *
	 * @param entity
	 *            Enemy that was hit.
	 */
	public void hitSparks(final Entity entity) {
		float bottomY = entity.getPositionY() + entity.getHeight();
		for (int i = 0; i < HIT_SPARKS; i++)
			this.particles.add(new Particle(centerX(entity), bottomY,
					i % 2 == 0 ? Color.WHITE : Color.YELLOW));
	}

	/**
	 * Large burst where a boss was destroyed (KAN-66).
	 *
	 * @param boss
	 *            Boss that was destroyed.
	 */
	public void bossBurst(final Entity boss) {
		float centerY = boss.getPositionY() + boss.getHeight() / 2f;
		for (int i = 0; i < BOSS_SPARKLES; i++)
			this.particles.add(new Particle(centerX(boss), centerY,
					SPARKLE_COLORS[i % SPARKLE_COLORS.length]));
	}

	/**
	 * Moves the sparkles and removes the ones that faded away or left the
	 * play area. Removal happens after the update loop, never during it.
	 * AUTHORED BY: VFX TEAM (Effection)
	 *
	 * @param top
	 *            Top of the play area.
	 * @param width
	 *            Width of the play area.
	 * @param height
	 *            Bottom of the play area.
	 */
	public void update(final int top, final int width, final int height) {
		for (Particle particle : this.particles)
			particle.update();
		this.particles.removeIf(particle -> particle.isDead()
				|| !particle.isInside(0, top, width, height));
	}

	/** @return Sparkles to draw. */
	public List<Particle> particles() {
		return this.particles;
	}

	/** @return Number of sparkles on screen. */
	public int size() {
		return this.particles.size();
	}

	/**
	 * @param entity
	 *            An entity.
	 * @return Horizontal centre of the entity.
	 */
	private static float centerX(final Entity entity) {
		return entity.getPositionX() + entity.getWidth() / 2f;
	}
}
