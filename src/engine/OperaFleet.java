package engine;

import java.awt.Color;
import java.util.EnumMap;
import java.util.Map;

import engine.DrawManager.SpriteType;

/**
 * Ships of the Obsidian Dominion, the enemy fleet of the Space Opera mode
 * (Team ECE - KAN-80). Only the look changes: each invader row gets its own
 * Dominion ship and colour, and the bosses take the Dominion colours.
 * Classic, Survival and Daily keep the original invaders. The pictures
 * are at the end of res/graphics.
 */
public final class OperaFleet {

	/** Lancer hull colour. */
	public static final Color LANCER_COLOR = new Color(235, 70, 85);
	/** Warden hull colour. */
	public static final Color WARDEN_COLOR = new Color(175, 110, 255);
	/** Spire hull colour. */
	public static final Color SPIRE_COLOR = new Color(190, 200, 220);
	/** Mid-boss colour in Space Opera. */
	public static final Color MID_BOSS_COLOR = new Color(205, 45, 70);
	/** Final boss colour in Space Opera. */
	public static final Color FINAL_BOSS_COLOR = new Color(140, 90, 235);

	/** Classic invader sprite to Dominion sprite. */
	private static final Map<SpriteType, SpriteType> THEMED =
			new EnumMap<SpriteType, SpriteType>(SpriteType.class);

	/** Dominion colour of each invader sprite, replacing white. */
	private static final Map<SpriteType, Color> HULL =
			new EnumMap<SpriteType, Color>(SpriteType.class);
	/** Mid-boss sprites, whose orange becomes crimson. */
	private static final Map<SpriteType, Color> MID_BOSS =
			new EnumMap<SpriteType, Color>(SpriteType.class);
	/** Final boss sprites, whose grey becomes violet. */
	private static final Map<SpriteType, Color> FINAL_BOSS =
			new EnumMap<SpriteType, Color>(SpriteType.class);

	static {
		HULL.put(SpriteType.EnemyShipA1, LANCER_COLOR);
		HULL.put(SpriteType.EnemyShipA2, LANCER_COLOR);
		HULL.put(SpriteType.EnemyShipB1, WARDEN_COLOR);
		HULL.put(SpriteType.EnemyShipB2, WARDEN_COLOR);
		HULL.put(SpriteType.EnemyShipC1, SPIRE_COLOR);
		HULL.put(SpriteType.EnemyShipC2, SPIRE_COLOR);
		MID_BOSS.put(SpriteType.MidBoss1, MID_BOSS_COLOR);
		MID_BOSS.put(SpriteType.MidBoss2, MID_BOSS_COLOR);
		FINAL_BOSS.put(SpriteType.FinalBoss1, FINAL_BOSS_COLOR);
		FINAL_BOSS.put(SpriteType.FinalBoss2, FINAL_BOSS_COLOR);
		THEMED.put(SpriteType.EnemyShipA1, SpriteType.OperaLancer1);
		THEMED.put(SpriteType.EnemyShipA2, SpriteType.OperaLancer2);
		THEMED.put(SpriteType.EnemyShipB1, SpriteType.OperaWarden1);
		THEMED.put(SpriteType.EnemyShipB2, SpriteType.OperaWarden2);
		THEMED.put(SpriteType.EnemyShipC1, SpriteType.OperaSpire1);
		THEMED.put(SpriteType.EnemyShipC2, SpriteType.OperaSpire2);
	}

	private OperaFleet() {
	}

	/**
	 * Sprite drawn in Space Opera for an entity.
	 *
	 * @param base
	 *            Sprite the entity uses.
	 * @return The Dominion sprite for an invader, else the same sprite.
	 */
	public static SpriteType themed(final SpriteType base) {
		SpriteType themed = THEMED.get(base);
		return themed == null ? base : themed;
	}

	/**
	 * Colour drawn in Space Opera. Only the normal colours change, so the
	 * hit flash, splitters and boss warnings keep theirs.
	 *
	 * @param base
	 *            Sprite the entity uses.
	 * @param current
	 *            Colour the entity has now.
	 * @return Colour to draw with.
	 */
	public static Color recolor(final SpriteType base, final Color current) {
		Color target = Color.WHITE.equals(current) ? HULL.get(base)
				: Color.ORANGE.equals(current) ? MID_BOSS.get(base)
				: Color.GRAY.equals(current) ? FINAL_BOSS.get(base) : null;
		return target == null ? current : target;
	}
}
