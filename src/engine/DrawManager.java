package engine;

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import entity.EnemyShip;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import screen.MenuItem;
import screen.Screen;
import screen.Starfield;
import entity.Boss;
import entity.Coin;
import entity.DiamondDrop;
import entity.Entity;
import entity.Meteor;
import entity.Particle;
import entity.Ship;
import item.ItemAPI;
import item.ItemSystem;

/**
 * Manages screen drawing.
 *
 * @author <a href="mailto:RobertoIA1987@gmail.com">Roberto Izquierdo Amo</a>
 *
 */
public final class DrawManager {

	/** Singleton instance of the class. */
	private static DrawManager instance;
	/** Current frame. */
	private static Frame frame;
	/** FileManager instance. */
	private static FileManager fileManager;
	/** Application logger. */
	private static Logger logger;
	/** Graphics context. */
	private static Graphics graphics;
	/** Buffer Graphics. */
	private static Graphics backBufferGraphics;
	/** Buffer image. */
	private static BufferedImage backBuffer;
	/** Top of the item panel, right below the HUD line (Team CS). */
	private static final int ITEM_PANEL_TOP = 43;
	private static final int ITEM_SLOT_HEIGHT = 16;
	/** Item panel font size: small and fixed so the panel fits one line. */
	private static final float ITEM_FONT_SIZE = 9f;
	/** Item notice baseline, measured up from the bottom of the screen. */
	private static final int ITEM_NOTICE_BOTTOM_OFFSET = 60;
	/** The shield bubble blinks during this many last milliseconds. */
	private static final long SHIELD_BLINK_MILLIS = 2000;
	/** Current world offset X (screen shake). */
	private static int worldOffsetX;
	/** Current world offset Y (screen shake). */
	private static int worldOffsetY;
	/** Normal sized font. */
	private static Font fontRegular;
	/** Normal sized font properties. */
	private static FontMetrics fontRegularMetrics;
	/** Big sized font. */
	private static Font fontBig;
	/** Big sized font properties. */
	private static FontMetrics fontBigMetrics;

	/** Font used for the highlighted menu item. */
	private static Font fontSelected;
	/** Highlighted menu item font properties. */
	private static FontMetrics fontSelectedMetrics;

	/** Sprite types mapped to their images. */
	private static Map<SpriteType, boolean[][]> spriteMap;

	/** Sprite types. */
	public static enum SpriteType {
		/** Player ship. */
		Ship,
		/** Destroyed player ship. */
		ShipDestroyed,
		/** Player bullet. */
		Bullet,
		/** Enemy bullet. */
		EnemyBullet,
		/** First enemy ship - first form. */
		EnemyShipA1,
		/** First enemy ship - second form. */
		EnemyShipA2,
		/** Second enemy ship - first form. */
		EnemyShipB1,
		/** Second enemy ship - second form. */
		EnemyShipB2,
		/** Third enemy ship - first form. */
		EnemyShipC1,
		/** Third enemy ship - second form. */
		EnemyShipC2,
		/** Bonus ship. */
		EnemyShipSpecial,
		/** Destroyed enemy ship. */
		Explosion,
		/** Player ship with a high movement speed (Fast Move). */
		ShipFastMove,
		/** Player ship that shoots from two barrels (Two-Way Shot). */
		ShipTwoWay,
		/** Fast Attack player ship. */
		ShipFastAttack,
		/** Big Bullet player ship. */
		ShipBigBullet,

		/** First Flight achievement icon. */
		FirstFlight,
		/** Fleet Master achievement icon. */
		FleetMaster,
		/** Weakestship sprite. */
		Weakestship,
		/** Infinity Void achievement icon. */
		InfinityVoid,
		/** First Boss Kill achievement icon. */
		BossKill,
		/** Fast Attack skin A1 (Arrow). */
		ShipSkinA1,
		/** Fast Attack skin A2 (Twin Fang). */
		ShipSkinA2,
		/** Fast Attack skin A3 (Stealth). */
		ShipSkinA3,
		/** Big Bullet skin B1 (Cannon). */
		ShipSkinB1,
		/** Big Bullet skin B2 (Mortar). */
		ShipSkinB2,
		/** Big Bullet skin B3 (Fortress). */
		ShipSkinB3,
		/** Fast Move skin C1 (Jet). */
		ShipSkinC1,
		/** Fast Move skin C2 (Triple Thruster). */
		ShipSkinC2,
		/** Fast Move skin C3 (Stealth). */
		ShipSkinC3,
		/** Two-Way Shot skin D1 (Long Barrels). */
		ShipSkinD1,
		/** Two-Way Shot skin D2 (Twin Spike). */
		ShipSkinD2,
		/** Two-Way Shot skin D3 (Hollow). */
		ShipSkinD3,

		/** Achievement trophy icon. */
		Trophy,
		/** Enemies killed achievement icon. */
		Hunter,
		/** Accuracy target achievement icon. */
		Accuracytarget,
        /** Currency collected in one run achievement icon**/
        Looter,
        /** Item used achievement icon. */
		ItemCol,
		/** Bouncing boss animation frames. */
		MidBoss1,
		MidBoss2,
		FinalBoss1,
		FinalBoss2,
		/** Space Opera Lancer, first frame (Team ECE - KAN-80). */
		OperaLancer1,
		/** Space Opera Lancer, second frame (KAN-80). */
		OperaLancer2,
		/** Space Opera Warden, first frame (KAN-80). */
		OperaWarden1,
		/** Space Opera Warden, second frame (KAN-80). */
		OperaWarden2,
		/** Space Opera Spire, first frame (KAN-80). */
		OperaSpire1,
		/** Space Opera Spire, second frame (KAN-80). */
		OperaSpire2,
		/** Laser Base, ship look earned in a mode (Team ECE - KAN-81). */
		ShipClassic1,
		/** Twin Turret, ship look earned in a mode (Team ECE - KAN-81). */
		ShipClassic2,
		/** Arcade Ace, ship look earned in a mode (Team ECE - KAN-81). */
		ShipClassic3,
		/** Interceptor, ship look earned in a mode (Team ECE - KAN-81). */
		ShipOpera1,
		/** Strike Wing, ship look earned in a mode (Team ECE - KAN-81). */
		ShipOpera2,
		/** Vanguard, ship look earned in a mode (Team ECE - KAN-81). */
		ShipOpera3,
		/** Bulwark, ship look earned in a mode (Team ECE - KAN-81). */
		ShipSurvival1,
		/** Scrapper, ship look earned in a mode (Team ECE - KAN-81). */
		ShipSurvival2,
		/** Last Stand, ship look earned in a mode (Team ECE - KAN-81). */
		ShipSurvival3,
		/** Daybreak, ship look earned in a mode (Team ECE - KAN-81). */
		ShipDaily1,
		/** Comet, ship look earned in a mode (Team ECE - KAN-81). */
		ShipDaily2,
		/** Zenith, ship look earned in a mode (Team ECE - KAN-81). */
		ShipDaily3
	};

	/**
	 * Private constructor.
	 */
	private DrawManager() {
		fileManager = Core.getFileManager();
		logger = Core.getLogger();
		logger.info("Started loading resources.");

		try {
			spriteMap = new LinkedHashMap<SpriteType, boolean[][]>();

			// Order must match res/graphics exactly. Keep the same groups in
			// both files, and add a new sprite to the end of its team's group.

			// Base game
			spriteMap.put(SpriteType.Ship, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipDestroyed, new boolean[13][8]);
			spriteMap.put(SpriteType.Bullet, new boolean[3][5]);
			spriteMap.put(SpriteType.EnemyBullet, new boolean[3][5]);
			spriteMap.put(SpriteType.EnemyShipA1, new boolean[12][8]);
			spriteMap.put(SpriteType.EnemyShipA2, new boolean[12][8]);
			spriteMap.put(SpriteType.EnemyShipB1, new boolean[12][8]);
			spriteMap.put(SpriteType.EnemyShipB2, new boolean[12][8]);
			spriteMap.put(SpriteType.EnemyShipC1, new boolean[12][8]);
			spriteMap.put(SpriteType.EnemyShipC2, new boolean[12][8]);
			spriteMap.put(SpriteType.EnemyShipSpecial, new boolean[16][7]);
			spriteMap.put(SpriteType.Explosion, new boolean[13][7]);

			// Player ships (A1)
			spriteMap.put(SpriteType.ShipFastMove, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipTwoWay, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipFastAttack, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipBigBullet, new boolean[13][8]);

			// Achievements (Mantis)
			spriteMap.put(SpriteType.FirstFlight, new boolean[11][8]);
			spriteMap.put(SpriteType.FleetMaster, new boolean[23][23]);
			spriteMap.put(SpriteType.Weakestship, new boolean[11][11]);
			spriteMap.put(SpriteType.InfinityVoid, new boolean[11][11]);
			spriteMap.put(SpriteType.BossKill, new boolean[11][11]);
			spriteMap.put(SpriteType.Hunter, new boolean[13][12]);
			spriteMap.put(SpriteType.Trophy, new boolean[11][8]);
			spriteMap.put(SpriteType.Accuracytarget, new boolean[11][11]);
            spriteMap.put(SpriteType.Looter, new boolean[11][11]);
			spriteMap.put(SpriteType.ItemCol, new boolean[12][12]);
			spriteMap.put(SpriteType.MidBoss1, new boolean[16][10]);
			spriteMap.put(SpriteType.MidBoss2, new boolean[16][10]);
			spriteMap.put(SpriteType.FinalBoss1, new boolean[24][16]);
			spriteMap.put(SpriteType.FinalBoss2, new boolean[24][16]);

			// Player ship skins (A1)
			spriteMap.put(SpriteType.ShipSkinA1, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipSkinA2, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipSkinA3, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipSkinB1, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipSkinB2, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipSkinB3, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipSkinC1, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipSkinC2, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipSkinC3, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipSkinD1, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipSkinD2, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipSkinD3, new boolean[13][8]);

			// Space Opera fleet (Team ECE - KAN-80)
			spriteMap.put(SpriteType.OperaLancer1, new boolean[12][8]);
			spriteMap.put(SpriteType.OperaLancer2, new boolean[12][8]);
			spriteMap.put(SpriteType.OperaWarden1, new boolean[12][8]);
			spriteMap.put(SpriteType.OperaWarden2, new boolean[12][8]);
			spriteMap.put(SpriteType.OperaSpire1, new boolean[12][8]);
			spriteMap.put(SpriteType.OperaSpire2, new boolean[12][8]);

			// Ship looks earned in each mode (Team ECE - KAN-81)
			spriteMap.put(SpriteType.ShipClassic1, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipClassic2, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipClassic3, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipOpera1, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipOpera2, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipOpera3, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipSurvival1, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipSurvival2, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipSurvival3, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipDaily1, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipDaily2, new boolean[13][8]);
			spriteMap.put(SpriteType.ShipDaily3, new boolean[13][8]);

			fileManager.loadSprite(spriteMap);
			logger.info("Finished loading the sprites.");

			// Font loading.
			fontRegular = fileManager.loadFont(14f);
			fontBig = fileManager.loadFont(24f);
			logger.info("Finished loading the fonts.");

		} catch (IOException e) {
			logger.warning("Loading failed: " + e.getMessage());
			fontRegular = new Font(Font.MONOSPACED, Font.PLAIN, 14);
			fontBig = new Font(Font.MONOSPACED, Font.PLAIN, 24);
		} catch (FontFormatException e) {
			logger.warning("Font formating failed.");
			fontRegular = new Font(Font.MONOSPACED, Font.PLAIN, 14);
			fontBig = new Font(Font.MONOSPACED, Font.PLAIN, 24);
		}

		// Derived outside the try so it is set on the fallback path too.
		// While it was inside, a missing font file left it null and the game
		// died on the first frame.
		fontSelected = fontRegular.deriveFont(17f);
	}

	/**
	 * Returns shared instance of DrawManager.
	 *
	 * @return Shared instance of DrawManager.
	 */
	protected static DrawManager getInstance() {
		if (instance == null)
			instance = new DrawManager();
		return instance;
	}

	/**
	 * Sets the frame to draw the image on.
	 *
	 * @param currentFrame
	 *            Frame to draw on.
	 */
	public void setFrame(final Frame currentFrame) {
		frame = currentFrame;
	}

	/**
	 * First part of the drawing process. Initialices buffers, draws the
	 * background and prepares the images.
	 *
	 * @param screen
	 *            Screen to draw in.
	 */
	public void initDrawing(final Screen screen) {

		if (fontRegular == null) {
			fontRegular = new Font(Font.MONOSPACED, Font.PLAIN, 14);
		}
		if (fontBig == null) {
			fontBig = new Font(Font.MONOSPACED, Font.PLAIN, 24);
		}
		if (fontSelected == null) {
			fontSelected = fontRegular;
		}
		backBuffer = new BufferedImage(screen.getWidth(), screen.getHeight(),
				BufferedImage.TYPE_INT_RGB);

		graphics = frame.getGraphics();
		backBufferGraphics = backBuffer.getGraphics();
		worldOffsetX = 0;
		worldOffsetY = 0;

		backBufferGraphics.setColor(Color.BLACK);
		backBufferGraphics
				.fillRect(0, 0, screen.getWidth(), screen.getHeight());

		fontRegularMetrics = backBufferGraphics.getFontMetrics(fontRegular);
		fontBigMetrics = backBufferGraphics.getFontMetrics(fontBig);
		fontSelectedMetrics = backBufferGraphics.getFontMetrics(fontSelected);

		// drawBorders(screen);
		// drawGrid(screen);
	}

	/**
	 * Draws the completed drawing on screen.
	 *
	 * @param screen
	 *            Screen to draw on.
	 */
	public void completeDrawing(final Screen screen) {
		setWorldOffset(0, 0);
		if (graphics == null)
			return;
		int left = frame.getInsets().left;
		int top = frame.getInsets().top;
		ViewScale view = frame.getView();
		if (view == null || view.isIdentity()) {
			graphics.drawImage(backBuffer, left, top, frame);
			return;
		}
		// Large window or fullscreen: stretch the picture, sharp pixels,
		// black bars around it (Team ECE - KAN-76).
		Graphics2D g2d = (Graphics2D) graphics;
		g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
				RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
		int x = left + view.getX();
		int y = top + view.getY();
		g2d.drawImage(backBuffer, x, y, view.getWidth(), view.getHeight(),
				frame);
		int areaWidth = frame.getContentPane().getWidth();
		int areaHeight = frame.getContentPane().getHeight();
		g2d.setColor(Color.BLACK);
		g2d.fillRect(left, top, view.getX(), areaHeight);
		g2d.fillRect(x + view.getWidth(), top,
				areaWidth - view.getX() - view.getWidth(), areaHeight);
		g2d.fillRect(left, top, areaWidth, view.getY());
		g2d.fillRect(left, y + view.getHeight(), areaWidth,
				areaHeight - view.getY() - view.getHeight());
	}

	/**
	 * AUTHORED BY: VFX TEAM (Effection)
	 *
	 * Moves everything drawn after this call by the given offset.
	 * Used for screen shake. Call setWorldOffset(0, 0) before the HUD.
	 *
	 * @param offsetX
	 *            X offset in pixels.
	 * @param offsetY
	 *            Y offset in pixels.
	 */
	public void setWorldOffset(final int offsetX, final int offsetY) {
		backBufferGraphics.translate(offsetX - worldOffsetX,
				offsetY - worldOffsetY);
		worldOffsetX = offsetX;
		worldOffsetY = offsetY;
	}

	/**
	 * Draws an entity, using the apropiate image.
	 *
	 * @param entity
	 *            Entity to be drawn.
	 * @param positionX
	 *            Coordinates for the left side of the image.
	 * @param positionY
	 *            Coordinates for the upper side of the image.
	 */
	public void drawEntity(final Entity entity, final int positionX,
						   final int positionY) {
		// Enemy ships can be see-through while flickering / fading out.
		float alpha = 1f;
		if (entity instanceof EnemyShip)
			alpha = ((EnemyShip) entity).getAlpha();
		if (alpha <= 0f)
			return;

		Graphics2D g2d = (Graphics2D) backBufferGraphics;
		// Combine with the alpha already in use (e.g. the HUD opacity,
		// Team ECE - KAN-28) and put it back afterwards.
		java.awt.Composite previous = g2d.getComposite();
		float baseAlpha = previous instanceof AlphaComposite
				? ((AlphaComposite) previous).getAlpha() : 1f;
		g2d.setComposite(AlphaComposite.getInstance(
				AlphaComposite.SRC_OVER, alpha * baseAlpha));

		// If the entity is a Bullet fired by the PLAYER (speed < 0), stretch its sprite to match its actual dimensions.
		// Space Opera: shots are glowing laser bolts (Team ECE - KAN-57).
		if (entity instanceof entity.Bullet && this.playerLaserColor != null) {
			boolean player = ((entity.Bullet) entity).getSpeed() < 0;
			drawLaserBolt(g2d, positionX, positionY, entity.getWidth(),
					entity.getHeight(), player ? this.playerLaserColor
							: this.enemyLaserColor, alpha * baseAlpha);
			g2d.setComposite(previous);
			return;
		}

		if (entity instanceof entity.Bullet && ((entity.Bullet) entity).getSpeed() < 0) {
			boolean[][] image = spriteMap.get(entity.getSpriteType());
			if (image != null && image.length > 0) {
				// Calculate how much to stretch each pixel of the sprite
				double scaleX = (double) entity.getWidth() / image.length;
				double scaleY = (double) entity.getHeight() / image[0].length;

				backBufferGraphics.setColor(this.playerLaserColor != null
						? this.playerLaserColor : entity.getColor());
				for (int i = 0; i < image.length; i++) {
					for (int j = 0; j < image[i].length; j++) {
						if (image[i][j]) {
							backBufferGraphics.fillRect(
									positionX + (int)(i * scaleX),
									positionY + (int)(j * scaleY),
									(int)Math.ceil(scaleX),
									(int)Math.ceil(scaleY));
						}
					}
				}
			}
		} else {
			// For all other entities (ships, enemies, and ENEMY bullets), use the standard 2x pixel drawing
			Color color = entity.getColor();
			// Space Opera: enemy shots are red lasers (Team ECE - KAN-55).
			if (this.enemyLaserColor != null
					&& entity instanceof entity.Bullet)
				color = this.enemyLaserColor;
			SpriteType sprite = entity.getSpriteType();
			// Space Opera: the Dominion fleet and colours (KAN-80).
			if (this.operaFleet) {
				color = OperaFleet.recolor(sprite, color);
				sprite = OperaFleet.themed(sprite);
			}
			drawSprite(sprite, positionX, positionY, color);
		}

		g2d.setComposite(previous); // back to what it was
	}

	/**
	 * Draws a sprite using the game's standard two-pixel scale.
	 *
	 * @param spriteType Sprite to draw.
	 * @param positionX Coordinates for the left side of the image.
	 * @param positionY Coordinates for the upper side of the image.
	 * @param color Color used for filled pixels.
	 */
	public void drawSprite(final SpriteType spriteType, final int positionX,
						   final int positionY, final Color color) {
		boolean[][] image = spriteMap.get(spriteType);

		backBufferGraphics.setColor(color);

		for (int i = 0; i < image.length; i++)
			for (int j = 0; j < image[i].length; j++)
				if (image[i][j])
					backBufferGraphics.drawRect(
							positionX + i * 2,
							positionY + j * 2,
							1, 1);
	}
	/**
	 * Draws regular text at an exact position, left aligned.
	 *
	 * @param string    Text to draw.
	 * @param positionX Horizontal position of the left edge.
	 * @param positionY Vertical position of the baseline.
	 * @param color     Colour of the text.
	 */
	public void drawRegularString(final String string, final int positionX,
								  final int positionY, final Color color) {
		backBufferGraphics.setFont(fontRegular);
		backBufferGraphics.setColor(color);
		backBufferGraphics.drawString(string, positionX, positionY);
	}

	/**
	 * Draws an empty rectangle outline.
	 *
	 * @param positionX Horizontal position of the left edge.
	 * @param positionY Vertical position of the top edge.
	 * @param width     Width of the box.
	 * @param height    Height of the box.
	 * @param color     Colour of the outline.
	 */
	public void drawBox(final int positionX, final int positionY,
						final int width, final int height, final Color color) {
		backBufferGraphics.setColor(color);
		backBufferGraphics.drawRect(positionX, positionY, width, height);
	}

	/**
	 * Draws a dropped coin as a filled circle (GoG - Currency System).
	 * Coins have no entry in the shared sprite file, so they are drawn
	 * here instead of through drawEntity().
	 *
	 * @param coin
	 *            Coin to be drawn.
	 * @param positionX
	 *            Coordinates for the left side of the coin.
	 * @param positionY
	 *            Coordinates for the upper side of the coin.
	 */
	public void drawCoin(final Coin coin, final int positionX,
						 final int positionY) {
		backBufferGraphics.setColor(coin.getColor());
		backBufferGraphics.fillOval(positionX, positionY, coin.getWidth(),
				coin.getHeight());
	}

	/** Draws the bonus meteor. AUTHORED BY: VFX TEAM (Effection) */
	public void drawMeteor(final Meteor meteor) {
		MeteorManager.drawMeteor(backBufferGraphics, meteor);
	}

	/** Draws a meteor diamond. AUTHORED BY: VFX TEAM (Effection) */
	public void drawDiamondDrop(final DiamondDrop drop) {
		MeteorManager.drawDiamond(backBufferGraphics, drop, fontRegular);
	}

	/**
	 * Draws the item drops on the field (Team CS - Item System). Drops have
	 * no entry in the shared sprite file yet, so the item system draws
	 * placeholder shapes on the back buffer.
	 *
	 * @param items
	 *            Item system of the current run.
	 */
	public void drawItemDrops(final ItemSystem items) {
		backBufferGraphics.setFont(fontRegular);
		items.drawDrops(backBufferGraphics);
	}

	/**
	 * Draws the shield item around the player ship while it is active
	 * (Team CS - Item System): a cyan bubble that blinks during its last
	 * seconds.
	 *
	 * @param ship
	 *            Player ship.
	 * @param items
	 *            Item system of the current run.
	 */
	public void drawItemShield(final Entity ship, final ItemSystem items) {
		ItemAPI.EffectView shield = items.shield();
		if (shield == null)
			return;
		long remaining = shield.remainingMillis == null ? Long.MAX_VALUE
				: shield.remainingMillis;
		if (remaining < SHIELD_BLINK_MILLIS
				&& (System.currentTimeMillis() / 150) % 2 == 0)
			return;
		int padding = 6;
		int x = ship.getPositionX() - padding;
		int y = ship.getPositionY() - padding;
		int width = ship.getWidth() + padding * 2;
		int height = ship.getHeight() + padding * 2;
		Color color = ItemSystem.colorOf(shield.item.effectKind);
		backBufferGraphics.setColor(new Color(color.getRed(),
				color.getGreen(), color.getBlue(), 60));
		backBufferGraphics.fillOval(x, y, width, height);
		backBufferGraphics.setColor(color);
		backBufferGraphics.drawOval(x, y, width, height);
	}

	/**
	 * Draws the item panel right below the HUD line (Team CS - Item System):
	 * inventory slots on the left, each with the number key that uses it,
	 * and running effects on the right with stacks or seconds left. The
	 * latest item notice is shown above the player ship.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param items
	 *            Item system of the current run.
	 */
	public void drawItemHud(final Screen screen, final ItemSystem items) {
		ItemAPI.View view = items.api().getView();
		// Small fixed font with two-letter labels, so four slots and every
		// effect fit one line even with the wide pixel font.
		Font font = fontRegular.deriveFont(ITEM_FONT_SIZE);
		FontMetrics metrics = backBufferGraphics.getFontMetrics(font);
		backBufferGraphics.setFont(font);
		int baseline = ITEM_PANEL_TOP + ITEM_SLOT_HEIGHT - 4;
		int boxWidth = metrics.stringWidth("WW") + 8;

		// Slots: "1 [SH]" ... an empty slot is a dark box.
		int x = 6;
		for (int i = 0; i < view.slots.size(); i++) {
			ItemAPI.ItemInfo item = view.slots.get(i);
			backBufferGraphics.setColor(Color.GRAY);
			backBufferGraphics.drawString(Integer.toString(i + 1), x, baseline);
			x += metrics.stringWidth("0") + 3;
			backBufferGraphics.setColor(item == null ? Color.DARK_GRAY
					: ItemSystem.colorOf(item.effectKind));
			backBufferGraphics.drawRect(x, ITEM_PANEL_TOP, boxWidth,
					ITEM_SLOT_HEIGHT);
			if (item != null) {
				String label = shortItemName(item.effectKind);
				backBufferGraphics.drawString(label, x + (boxWidth
						- metrics.stringWidth(label)) / 2, baseline);
			}
			x += boxWidth + 6;
		}

		// Effects, right-aligned and compact: "RFx2 SH8s". The equipped item is
		// not listed here; the countdown hint names it.
		int right = screen.getWidth() - 6;
		for (int i = view.effects.size() - 1; i >= 0; i--) {
			ItemAPI.EffectView effect = view.effects.get(i);
			if (effect.item.activationMode == ItemAPI.ActivationMode.EQUIPPED)
				continue;
			String label = shortItemName(effect.item.effectKind);
			if (effect.stacks != null)
				label += "x" + effect.stacks;
			else if (effect.remainingMillis != null)
				label += (effect.remainingMillis + 999) / 1000 + "s";
			right -= metrics.stringWidth(label);
			backBufferGraphics.setColor(ItemSystem
					.colorOf(effect.item.effectKind));
			backBufferGraphics.drawString(label, right, baseline);
			right -= 8;
		}

		String notice = items.getNotice();
		if (notice != null) {
			backBufferGraphics.setColor(Color.YELLOW);
			drawCenteredRegularString(screen, notice, screen.getHeight()
					- ITEM_NOTICE_BOTTOM_OFFSET);
		}
	}

	/**
	 * Explains the items while the level countdown runs and names the
	 * equipped item (Team CS - Item System).
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param items
	 *            Item system of the current run.
	 */
	/**
	 * Right edge of the item slots drawn by {@link #drawItemHud}, with the
	 * same geometry, so other HUD elements can keep clear of them
	 * (KAN-34). Read-only: it does not change the Item System HUD.
	 *
	 * @param items
	 *            Item system of the current run.
	 * @return X just right of the last slot, plus a small gap.
	 */
	public int getItemSlotsRight(final ItemSystem items) {
		if (items == null || backBufferGraphics == null)
			return 0;
		FontMetrics metrics = backBufferGraphics.getFontMetrics(
				fontRegular.deriveFont(ITEM_FONT_SIZE));
		int boxWidth = metrics.stringWidth("WW") + 8;
		int perSlot = metrics.stringWidth("0") + 3 + boxWidth + 6;
		return 6 + perSlot * items.api().getView().slots.size()
				+ HudLayout.WAVE_MIN_GAP;
	}

	public void drawItemHint(final Screen screen, final ItemSystem items) {
		int slots = items.api().getView().slots.size();
		backBufferGraphics.setColor(Color.GRAY);
		drawCenteredRegularString(screen, "Catch item drops with your ship",
				screen.getHeight() * 2 / 3);
		drawCenteredRegularString(screen, "Keys 1-" + slots
				+ " use stored items", screen.getHeight() * 2 / 3
				+ fontRegularMetrics.getHeight());
		ItemAPI.ItemInfo equipped = items.equippedThisRun();
		if (equipped != null)
			drawCenteredRegularString(screen, "Equipped: " + equipped.displayName,
					screen.getHeight() * 2 / 3 + fontRegularMetrics.getHeight() * 2);
	}

	/**
	 * Short label for a running item effect in the HUD.
	 *
	 * @param kind
	 *            Effect kind.
	 * @return Two-letter label.
	 */
	private static String shortItemName(final ItemAPI.EffectKind kind) {
		switch (kind) {
			case RAPID_FIRE:
				return "RF";
			case BULLET_SPEED:
				return "BS";
			case SHIELD:
				return "SH";
			case FREEZE:
				return "FZ";
			case BOOST:
				return "BO";
			case SCORE_BOOST:
				return "SC";
			default:
				return kind.name();
		}
	}

	/**
	 * Draws a coin balance as a small coin icon followed by the amount,
	 * centered along the top bar of the screen (GoG - Currency System).
	 * Used by the in-game HUD and the shop.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param coins
	 *            Coin balance to display.
	 */
	public void drawCoinBalance(final Screen screen, final int coins) {
		drawCoinBalance(screen, coins, 25);
	}

	/**
	 * Draws a coin balance as a small coin icon followed by the amount,
	 * centered horizontally at the given baseline (GoG - Currency System).
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param coins
	 *            Coin balance to display.
	 * @param positionY
	 *            Baseline Y coordinate of the text.
	 */
	public void drawCoinBalance(final Screen screen, final int coins,
								final int positionY) {
		drawCoinBalance(screen, coins, positionY, Color.WHITE);
	}

	/**
	 * Same as {@link #drawCoinBalance(Screen, int, int)} with a custom
	 * colour for the amount, used by the HUD to flash it on a gain
	 * (Requirement 8 - Gameplay HUD).
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param coins
	 *            Coin balance to display.
	 * @param positionY
	 *            Baseline Y coordinate of the text.
	 * @param textColor
	 *            Colour of the amount.
	 */
	public void drawCoinBalance(final Screen screen, final int coins,
								final int positionY, final Color textColor) {
		final int iconSize = 14;
		final int iconTextGap = 6;

		backBufferGraphics.setFont(fontRegular);
		String balanceString = Integer.toString(coins);
		int totalWidth = iconSize + iconTextGap
				+ fontRegularMetrics.stringWidth(balanceString);
		int startX = (screen.getWidth() - totalWidth) / 2;

		backBufferGraphics.setColor(Color.YELLOW);
		backBufferGraphics.fillOval(startX, positionY - iconSize + 1,
				iconSize, iconSize);
		backBufferGraphics.setColor(textColor);
		backBufferGraphics.drawString(balanceString, startX + iconSize
				+ iconTextGap, positionY);
	}

	/**
	 * Draws a diamond balance as a small diamond icon followed by the
	 * amount, centered horizontally at the given baseline, so it can be
	 * stacked with the coin balance (GoG - Currency System).
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param diamonds
	 *            Diamond balance to display.
	 * @param positionY
	 *            Baseline Y coordinate of the text.
	 */
	public void drawDiamondBalance(final Screen screen, final int diamonds,
								   final int positionY) {
		final int iconSize = 14;
		final int iconTextGap = 6;

		backBufferGraphics.setFont(fontRegular);
		String balanceString = Integer.toString(diamonds);
		int totalWidth = iconSize + iconTextGap
				+ fontRegularMetrics.stringWidth(balanceString);
		int startX = (screen.getWidth() - totalWidth) / 2;
		int iconTop = positionY - iconSize + 1;

		int[] xPoints = { startX + iconSize / 2, startX + iconSize,
				startX + iconSize / 2, startX };
		int[] yPoints = { iconTop, iconTop + iconSize / 2,
				iconTop + iconSize, iconTop + iconSize / 2 };

		backBufferGraphics.setColor(Color.CYAN);
		backBufferGraphics.fillPolygon(xPoints, yPoints, 4);
		backBufferGraphics.setColor(Color.WHITE);
		backBufferGraphics.drawString(balanceString, startX + iconSize
				+ iconTextGap, positionY);
	}

/** Width of the boss health bar, as a fraction of the screen width. */
	private static final double BOSS_BAR_WIDTH_RATIO = 0.5;
	/** Height, in pixels, of the boss health bar. */
	private static final int BOSS_BAR_HEIGHT = 8;
	/** Gap between the "BOSS" label baseline and the top of the bar. */
	private static final int BOSS_BAR_GAP = 4;
	
	/** Draws the current boss's remaining health as a labelled bar below the item HUD, so the player can track a Stage 5 (MidBoss) or Stage 10 (FinalBoss) encounter at a glance (Requirement 8 - Gameplay HUD). Boss may be null when the stage has no boss or it has already been defeated. */
	public void drawBossHealthBar(final Screen screen, final Boss boss, final int positionY) {
		if (boss == null || boss.isDestroyed())
			return;
		
		int maxHp = Math.max(1, boss.getMaxHp());
		int hp = Math.max(0, Math.min(boss.getHp(), maxHp));
		
		int barWidth = (int) (screen.getWidth() * BOSS_BAR_WIDTH_RATIO);
		int barX = (screen.getWidth() - barWidth) / 2;
		int barY = positionY + BOSS_BAR_GAP;
		int filledWidth = barWidth * hp / maxHp;
		
		backBufferGraphics.setFont(fontRegular);
		backBufferGraphics.setColor(Color.WHITE);
		drawCenteredRegularString(screen, "BOSS", positionY);
		
		backBufferGraphics.setColor(Color.RED);
		backBufferGraphics.drawRect(barX, barY, barWidth, BOSS_BAR_HEIGHT);
		if (filledWidth > 0)
			backBufferGraphics.fillRect(barX, barY, filledWidth, BOSS_BAR_HEIGHT);
	}
	
	/**
	 * Draws the boss health bar split into phases (Requirement 8 -
	 * Gameplay HUD, KAN-20): "BOSS  PHASE n/m" above a bar with a divider
	 * between phases, a fill colour per phase, a light trail that shows the
	 * HP just lost, a white flash on each hit, and a cyan shield gauge on
	 * top when the boss has a shield.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param boss
	 *            Boss of the stage.
	 * @param positionY
	 *            Baseline Y of the label; the bar sits right under it.
	 * @param hud
	 *            Phase, trail, flash and shield state.
	 * @param now
	 *            Current time in ms.
	 */
	public void drawBossHud(final Screen screen, final Boss boss,
			final int positionY, final BossHud hud, final long now) {
		if (boss == null || boss.isDestroyed())
			return;
		int maxHp = Math.max(1, boss.getMaxHp());
		int hp = Math.max(0, Math.min(boss.getHp(), maxHp));
		int phases = hud.getPhaseCount();
		int phase = hud.getPhase();

		int barWidth = (int) (screen.getWidth() * BOSS_BAR_WIDTH_RATIO);
		int barX = (screen.getWidth() - barWidth) / 2;
		int barY = positionY + BOSS_BAR_GAP;

		backBufferGraphics.setFont(fontRegular);
		backBufferGraphics.setColor(hud.isPhasePulseOn(now) ? Color.YELLOW
				: Color.WHITE);
		drawCenteredRegularString(screen, (this.bossName != null
				? this.bossName : "BOSS") + "  PHASE " + phase + "/"
				+ phases, positionY);

		// Damage trail, then the HP fill on top of it.
		int trailWidth = Math.round(barWidth
				* Math.min(maxHp, hud.getTrailHp(now)) / maxHp);
		int fillWidth = barWidth * hp / maxHp;
		backBufferGraphics.setColor(new Color(255, 190, 190));
		if (trailWidth > fillWidth)
			backBufferGraphics.fillRect(barX + fillWidth, barY,
					trailWidth - fillWidth, BOSS_BAR_HEIGHT);
		Color fill = hud.isHitFlashOn(now) ? Color.WHITE
				: HudLayout.BOSS_PHASE_COLORS[Math.min(
						HudLayout.BOSS_PHASE_COLORS.length, phase) - 1];
		backBufferGraphics.setColor(fill);
		if (fillWidth > 0)
			backBufferGraphics.fillRect(barX, barY, fillWidth,
					BOSS_BAR_HEIGHT);

		backBufferGraphics.setColor(Color.RED);
		backBufferGraphics.drawRect(barX, barY, barWidth, BOSS_BAR_HEIGHT);
		// Dividers between phases.
		backBufferGraphics.setColor(Color.BLACK);
		for (int i = 1; i < phases; i++) {
			int x = barX + barWidth * i / phases;
			backBufferGraphics.fillRect(x - 1, barY + 1, 2,
					BOSS_BAR_HEIGHT - 1);
		}

		float shield = hud.getShieldRatio();
		if (shield >= 0f) {
			int shieldY = barY - 3;
			backBufferGraphics.setColor(new Color(20, 60, 80));
			backBufferGraphics.fillRect(barX, shieldY, barWidth, 2);
			backBufferGraphics.setColor(Color.CYAN);
			backBufferGraphics.fillRect(barX, shieldY,
					Math.round(barWidth * shield), 2);
		}
	}

	/**
	 * Draws a sparkle, see-through according to its age.
	 * AUTHORED BY: VFX TEAM (Effection)
	 *
	 * @param particle
	 *            Particle to draw.
	 */
	public void drawParticle(final Particle particle) {
		java.awt.Graphics2D g2d = (java.awt.Graphics2D) backBufferGraphics;
		g2d.setComposite(java.awt.AlphaComposite.getInstance(
				java.awt.AlphaComposite.SRC_OVER, particle.getAlpha()));
		g2d.setColor(particle.getColor());
		g2d.fillRect(particle.getX(), particle.getY(), particle.getSize(),
				particle.getSize());
		g2d.setComposite(java.awt.AlphaComposite.SrcOver);
	}
	/**
	 * Draws all sparkles, clipped to the play area below the HUD line.
	 * Call while the world offset is applied so they shake with the world.
	 * AUTHORED BY: VFX TEAM (Effection)
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param particles
	 *            Particles to draw.
	 * @param topY
	 *            Y of the HUD separation line; nothing is drawn above it.
	 */
	public void drawParticles(final Screen screen,
							  final java.util.List<Particle> particles, final int topY) {
		java.awt.Shape oldClip = backBufferGraphics.getClip();
		// Undo the shake offset so the clip stays fixed on screen.
		backBufferGraphics.clipRect(-worldOffsetX, topY - worldOffsetY,
				screen.getWidth(), screen.getHeight() - topY);
		for (Particle particle : particles)
			drawParticle(particle);
		backBufferGraphics.setClip(oldClip);
	}

	/**
	 * For debugging purpouses, draws the canvas borders.
	 *
	 * @param screen
	 *            Screen to draw in.
	 */
	@SuppressWarnings("unused")
	private void drawBorders(final Screen screen) {
		backBufferGraphics.setColor(Color.GREEN);
		backBufferGraphics.drawLine(0, 0, screen.getWidth() - 1, 0);
		backBufferGraphics.drawLine(0, 0, 0, screen.getHeight() - 1);
		backBufferGraphics.drawLine(screen.getWidth() - 1, 0,
				screen.getWidth() - 1, screen.getHeight() - 1);
		backBufferGraphics.drawLine(0, screen.getHeight() - 1,
				screen.getWidth() - 1, screen.getHeight() - 1);
	}

	/**
	 * For debugging purpouses, draws a grid over the canvas.
	 *
	 * @param screen
	 *            Screen to draw in.
	 */
	@SuppressWarnings("unused")
	private void drawGrid(final Screen screen) {
		backBufferGraphics.setColor(Color.DARK_GRAY);
		for (int i = 0; i < screen.getHeight() - 1; i += 2)
			backBufferGraphics.drawLine(0, i, screen.getWidth() - 1, i);
		for (int j = 0; j < screen.getWidth() - 1; j += 2)
			backBufferGraphics.drawLine(j, 0, j, screen.getHeight() - 1);
	}


	/**
	 * Draws the current score in the top-right corner, arcade-style: no
	 * border, just the "SCORE" label in white followed by the value in
	 * green, right-aligned so it stays anchored to the same edge as the
	 * digit count grows.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param score
	 *            Current score.
	 */
	public void drawScore(final Screen screen, final int score) {
		drawScore(screen, score, Color.GREEN);
	}

	/**
	 * Same as {@link #drawScore(Screen, int)} with a custom colour for the
	 * value, used by the HUD to flash it when the score goes up.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param score
	 *            Score to display.
	 * @param valueColor
	 *            Colour of the value.
	 */
	public void drawScore(final Screen screen, final int score,
			final Color valueColor) {
		int textY = HudLayout.TOP_ROW_BASELINE;

		backBufferGraphics.setFont(fontRegular);
		String label = "SCORE";
		String scoreString = Integer.toString(score);

		int scoreWidth = fontRegularMetrics.stringWidth(scoreString);
		int labelWidth = fontRegularMetrics.stringWidth(label);
		int scoreX = screen.getWidth() - HudLayout.SCORE_ZONE_MARGIN - scoreWidth;
		int labelX = scoreX - HudLayout.SCORE_LABEL_GAP - labelWidth;

		backBufferGraphics.setColor(Color.WHITE);
		backBufferGraphics.drawString(label, labelX, textY);

		backBufferGraphics.setColor(valueColor);
		backBufferGraphics.drawString(scoreString, scoreX, textY);
	}

	/**
	 * Draws number of remaining lives on screen.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param lives
	 *            Current lives.
	 */

	public void drawLives(final Screen screen, final int lives) {
		drawLives(screen, lives, Color.WHITE, -1, -1);
	}

	/**
	 * Draws the lives counter with HUD feedback (Requirement 8 - Gameplay
	 * HUD): a custom label colour for the low-life warning, one icon that
	 * can be hidden so a freshly gained life blinks in, and a red frame on
	 * the slot of a life that was just lost.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param lives
	 *            Current lives.
	 * @param labelColor
	 *            Colour of the "LIVES" label.
	 * @param hiddenSlot
	 *            Slot index (0-based) not to draw this frame, or -1.
	 * @param lostSlot
	 *            Slot index (0-based) to frame in red this frame, or -1.
	 */
	public void drawLives(final Screen screen, final int lives,
			final Color labelColor, final int hiddenSlot,
			final int lostSlot) {
		backBufferGraphics.setFont(fontRegular);
		backBufferGraphics.setColor(labelColor);
		backBufferGraphics.drawString("LIVES", HudLayout.LIVES_X,
				HudLayout.TOP_ROW_BASELINE);

		Ship dummyShip = new Ship(0, 0, Core.getSelectedShipType());
		// Life icons use the ship look chosen in Customize (A1).
		shop.ShapeSkin shape = PurchaseManager.getInstance()
				.getSelectedShape(dummyShip.getType());
		dummyShip.setShapeSprite(shape == null ? null : shape.getSprite());
		for (int i = 0; i < lives; i++)
			if (i != hiddenSlot)
				drawEntity(dummyShip, HudLayout.LIVES_ICONS_X
						+ HudLayout.LIVES_ICON_SPACING * i,
						HudLayout.LIVES_ICON_Y);

		if (lostSlot >= 0) {
			backBufferGraphics.setColor(Color.RED);
			backBufferGraphics.drawRect(HudLayout.LIVES_ICONS_X
					+ HudLayout.LIVES_ICON_SPACING * lostSlot - 2,
					HudLayout.LIVES_ICON_Y - 2,
					dummyShip.getWidth() + 3, dummyShip.getHeight() + 3);
		}
	}


	/**
	 * Draws the current wave/level number on screen, top-centre, so the
	 * player can see it at a glance during play.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param level
	 *            Current game level.
	 */
	public void drawLevel(final Screen screen, final int level) {
		drawLevel(screen, level, Color.GREEN);
	}

	/**
	 * Same as {@link #drawLevel(Screen, int)} with a custom colour for the
	 * value, used by the HUD to pulse it when the level starts.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param level
	 *            Current game level.
	 * @param valueColor
	 *            Colour of the value.
	 */
	public void drawLevel(final Screen screen, final int level,
			final Color valueColor) {
		String label = "LEVEL";
		String valueString = Integer.toString(level);

		backBufferGraphics.setFont(fontRegular);
		int labelWidth = fontRegularMetrics.stringWidth(label);
		int valueWidth = fontRegularMetrics.stringWidth(valueString);
		int gap = 6;
		int totalWidth = labelWidth + gap + valueWidth;
		int labelX = (screen.getWidth() - totalWidth) / 2;
		int valueX = labelX + labelWidth + gap;

		backBufferGraphics.setColor(Color.WHITE);
		backBufferGraphics.drawString(label, labelX, HudLayout.LEVEL_INDICATOR_Y);
		backBufferGraphics.setColor(valueColor);
		backBufferGraphics.drawString(valueString, valueX, HudLayout.LEVEL_INDICATOR_Y);
	}

	/**
	 * Draws the score to beat above the current score (Requirement 8 -
	 * Gameplay HUD, KAN-24): "BEST 1234" in grey, gold once the run has
	 * passed it, and a blinking "NEW BEST!" right after.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param best
	 *            Best score to show.
	 * @param beaten
	 *            True once the run has passed the saved best score.
	 * @param newBestShowing
	 *            True while the "NEW BEST!" text replaces the value.
	 * @param flashOn
	 *            True on the "on" frames of the "NEW BEST!" blink.
	 */
	public void drawBestScore(final Screen screen, final int best,
			final boolean beaten, final boolean newBestShowing,
			final boolean flashOn) {
		String text = newBestShowing ? "NEW BEST!" : "BEST " + best;
		if (newBestShowing && !flashOn)
			return;
		int x = screen.getWidth() - HudLayout.SCORE_ZONE_MARGIN
				- getSmallStringWidth(text);
		drawSmallString(text, x, HudLayout.BEST_SCORE_Y,
				beaten ? HudLayout.RECORD_GOLD : Color.GRAY);
	}


	/**
	 * Draws the progress toward the next extra life as a thin bar under the
	 * life icons (Requirement 8 - Gameplay HUD, KAN-25). It flashes white
	 * when a life is earned.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param progress
	 *            Progress toward the next extra life, from 0 to 1.
	 * @param flashOn
	 *            True on the "on" frames of the earned-life flash.
	 */
	public void drawExtraLifeBar(final Screen screen, final float progress,
			final boolean flashOn) {
		int x = HudLayout.LIVES_ICONS_X;
		int fill = Math.round(HudLayout.EXTRA_LIFE_BAR_WIDTH
				* Math.max(0f, Math.min(1f, progress)));

		backBufferGraphics.setColor(new Color(40, 60, 40));
		backBufferGraphics.fillRect(x, HudLayout.EXTRA_LIFE_BAR_Y,
				HudLayout.EXTRA_LIFE_BAR_WIDTH, HudLayout.EXTRA_LIFE_BAR_HEIGHT);
		backBufferGraphics.setColor(flashOn ? Color.WHITE : Color.GREEN);
		if (flashOn)
			fill = HudLayout.EXTRA_LIFE_BAR_WIDTH;
		backBufferGraphics.fillRect(x, HudLayout.EXTRA_LIFE_BAR_Y, fill,
				HudLayout.EXTRA_LIFE_BAR_HEIGHT);
	}


	/**
	 * Draws the kill combo right-aligned under the HUD (Requirement 8 -
	 * Gameplay HUD, KAN-23): "COMBO 7 x2", coloured by multiplier, growing
	 * briefly on a new tier, with a thin bar for the time left before the
	 * combo ends, and fading out once it ends.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param combo
	 *            Combo to show, 0 to draw nothing.
	 * @param multiplier
	 *            Score multiplier of that combo (1 to 4).
	 * @param alpha
	 *            Opacity, from 0 to 1.
	 * @param scale
	 *            Text scale (1 = normal size).
	 * @param timeLeft
	 *            Share of the combo window left, from 0 to 1.
	 * @param baseline
	 *            Baseline Y of the text.
	 */
	public void drawCombo(final Screen screen, final int combo,
			final int multiplier, final float alpha, final float scale,
			final float timeLeft, final int baseline) {
		if (combo <= 0 || alpha <= 0f)
			return;
		Graphics2D g2d = (Graphics2D) backBufferGraphics;
		java.awt.Composite oldComposite = g2d.getComposite();
		float baseAlpha = oldComposite instanceof AlphaComposite
				? ((AlphaComposite) oldComposite).getAlpha() : 1f;
		g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
				Math.min(1f, alpha) * baseAlpha));

		Color color = HudLayout.COMBO_COLORS[Math.max(0,
				Math.min(HudLayout.COMBO_COLORS.length, multiplier) - 1)];
		Font font = fontRegular.deriveFont(fontRegular.getSize2D() * scale);
		FontMetrics metrics = g2d.getFontMetrics(font);
		String label = "COMBO " + combo;
		String mult = multiplier > 1 ? " x" + multiplier : "";
		int right = screen.getWidth() - HudLayout.SCORE_ZONE_MARGIN;
		int width = metrics.stringWidth(label + mult);
		int x = right - width;

		g2d.setFont(font);
		g2d.setColor(Color.WHITE);
		g2d.drawString(label, x, baseline);
		g2d.setColor(color);
		g2d.drawString(mult, x + metrics.stringWidth(label), baseline);

		if (timeLeft > 0f) {
			int barWidth = Math.round(width * timeLeft);
			g2d.fillRect(right - barWidth, baseline + 3, barWidth, 2);
		}
		g2d.setComposite(oldComposite);
	}


	/**
	 * Draws the player's current diamond balance, left-aligned under the
	 * score (same start X), as a small diamond icon followed by the amount
	 * - pure display, no game logic (the Currency team's DiamondManager /
	 * CashOutScreen own the actual Cash Out / Continue choice and the
	 * persisted balance).
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param diamonds
	 *            Current diamond balance to display.
	 */
	public void drawDiamonds(final Screen screen, final int diamonds) {
		drawDiamonds(screen, diamonds, Color.WHITE);
	}

	/**
	 * Same as {@link #drawDiamonds(Screen, int)} with a custom colour for
	 * the amount, used by the HUD to flash it on a gain.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param diamonds
	 *            Current diamond balance to display.
	 * @param textColor
	 *            Colour of the amount.
	 */
	public void drawDiamonds(final Screen screen, final int diamonds,
			final Color textColor) {
		String valueString = Integer.toString(diamonds);
		int textY = HudLayout.TOP_ROW_BASELINE + HudLayout.DIAMONDS_Y_OFFSET;
		int startX = screen.getWidth() - 60;
		int iconTop = textY - HudLayout.DIAMOND_ICON_SIZE + 1;

		int[] xPoints = { startX + HudLayout.DIAMOND_ICON_SIZE / 2, startX + HudLayout.DIAMOND_ICON_SIZE,
				startX + HudLayout.DIAMOND_ICON_SIZE / 2, startX };
		int[] yPoints = { iconTop, iconTop + HudLayout.DIAMOND_ICON_SIZE / 2,
				iconTop + HudLayout.DIAMOND_ICON_SIZE, iconTop + HudLayout.DIAMOND_ICON_SIZE / 2 };

		backBufferGraphics.setColor(Color.CYAN);
		backBufferGraphics.fillPolygon(xPoints, yPoints, 4);
		backBufferGraphics.setFont(fontRegular);
		backBufferGraphics.setColor(textColor);
		backBufferGraphics.drawString(valueString, startX + HudLayout.DIAMOND_ICON_SIZE
				+ HudLayout.DIAMOND_ICON_GAP, textY);
	}

	/**
	 * Draws the in-game pause menu: a boxed panel over the frozen game,
	 * same look as the exit confirmation, with a "PAUSED" title and a
	 * vertical list of options. The selected option is green with a
	 * leading cursor, like the main menu.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param options
	 *            Option labels, in the order they are listed.
	 * @param selectedIndex
	 *            Index of the option the cursor is on.
	 */
	public void drawPauseMenu(final Screen screen, final String[] options,
							  final int selectedIndex) {
		drawPauseMenu(screen, "PAUSED", options, selectedIndex);
	}

	/**
	 * Draws the pause menu box with a title, for the settings and
	 * confirmation panels (Team ECE - KAN-69).
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param title
	 *            Title of the box.
	 * @param options
	 *            Lines of the box.
	 * @param selectedIndex
	 *            Line the cursor is on.
	 */
	public void drawPauseMenu(final Screen screen, final String title,
			final String[] options, final int selectedIndex) {

		int spacing = menuItemSpacing();
		int boxWidth = screen.getWidth() * 3 / 4;
		int boxHeight = spacing * (options.length + 3);
		int boxX = (screen.getWidth() - boxWidth) / 2;
		int boxY = (screen.getHeight() - boxHeight) / 2;

		backBufferGraphics.setColor(Color.BLACK);
		backBufferGraphics.fillRect(boxX, boxY, boxWidth, boxHeight);
		backBufferGraphics.setColor(Color.GREEN);
		backBufferGraphics.drawRect(boxX, boxY, boxWidth, boxHeight);

		backBufferGraphics.setColor(Color.GREEN);
		drawCenteredBigString(screen, title, boxY + spacing * 3 / 2);

		for (int i = 0; i < options.length; i++) {
			boolean selected = i == selectedIndex;
			String line = (selected ? "> " : " ") + options[i];
			backBufferGraphics.setColor(selected ? Color.GREEN : Color.WHITE);
			drawCenteredRegularString(screen, line,
					boxY + spacing * (i + 3));
		}
	}

	/**
	 * Draws a summary of the run under the pause menu (Requirement 8 -
	 * Gameplay HUD, KAN-27), in the same style as the menu box.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param labels
	 *            Name of each stat.
	 * @param values
	 *            Value of each stat, same order as the labels.
	 * @param optionCount
	 *            Number of options in the pause menu above, to place the
	 *            summary right under it.
	 */
	public void drawPauseSummary(final Screen screen, final String[] labels,
			final String[] values, final int optionCount) {
		int spacing = menuItemSpacing();
		int boxWidth = screen.getWidth() * 3 / 4;
		int menuHeight = spacing * (optionCount + 3);
		int boxX = (screen.getWidth() - boxWidth) / 2;
		int boxY = (screen.getHeight() + menuHeight) / 2 + 8;
		int lineHeight = getSmallLineHeight() + 2;
		int boxHeight = lineHeight * labels.length + 16;

		backBufferGraphics.setColor(Color.BLACK);
		backBufferGraphics.fillRect(boxX, boxY, boxWidth, boxHeight);
		backBufferGraphics.setColor(Color.DARK_GRAY);
		backBufferGraphics.drawRect(boxX, boxY, boxWidth, boxHeight);

		for (int i = 0; i < labels.length; i++) {
			int baseline = boxY + 12 + lineHeight * i + lineHeight / 2;
			drawSmallString(labels[i], boxX + 14, baseline, Color.GRAY);
			drawSmallString(values[i], boxX + boxWidth - 14
					- getSmallStringWidth(values[i]), baseline, Color.WHITE);
		}
	}

	/**
	 * Draws an outline for each life the player could still have, up to
	 * the run's max lives (Requirement 8 - Gameplay HUD, KAN-33). The max
	 * comes from the Item System (base lives plus the Max Life equipped
	 * item), so the HUD reflects the selected loadout. Only the slots the
	 * top bar has room for are drawn.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param lives
	 *            Current lives.
	 * @param maxLives
	 *            Lives cap of the run.
	 */
	public void drawEmptyLifeSlots(final Screen screen, final int lives,
			final int maxLives) {
		Ship dummyShip = new Ship(0, 0, Core.getSelectedShipType());
		int slots = Math.min(maxLives, HudLayout.LIFE_SLOTS_SHOWN);
		backBufferGraphics.setColor(HudLayout.EMPTY_LIFE_SLOT_COLOR);
		for (int i = Math.max(0, lives); i < slots; i++)
			backBufferGraphics.drawRect(HudLayout.LIVES_ICONS_X
					+ HudLayout.LIVES_ICON_SPACING * i, HudLayout.LIVES_ICON_Y,
					dummyShip.getWidth() - 1, dummyShip.getHeight() - 1);
	}

	/**
	 * Draws the shop hint next to the coin balance (Requirement 8 -
	 * Gameplay HUD, KAN-40): a small "$" that pulses when the coins cover
	 * the cheapest thing still for sale in the shop.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param pulseOn
	 *            True on the bright frames of the pulse.
	 */
	public void drawShopHint(final Screen screen, final boolean pulseOn) {
		drawSmallString("$", HudLayout.SHOP_HINT_X, HudLayout.SHOP_HINT_Y,
				pulseOn ? Color.YELLOW : new Color(120, 100, 20));
	}

	/** Composite in use before {@link #beginHud}, restored by endHud. */
	private java.awt.Composite hudOldComposite;
	/** Transform in use before {@link #beginHudScale}. */
	private java.awt.geom.AffineTransform hudOldTransform;

	/**
	 * Starts drawing the gameplay HUD with the player's opacity
	 * (Requirement 8 - Gameplay HUD, KAN-28). Every HUD element drawn until
	 * {@link #endHud} is blended with it.
	 *
	 * @param opacity
	 *            Opacity from 0 to 1.
	 */
	public void beginHud(final float opacity) {
		Graphics2D g2d = (Graphics2D) backBufferGraphics;
		this.hudOldComposite = g2d.getComposite();
		if (opacity < 1f)
			g2d.setComposite(AlphaComposite.getInstance(
					AlphaComposite.SRC_OVER, Math.max(0f, opacity)));
	}

	/** Ends the HUD started by {@link #beginHud}. */
	public void endHud() {
		if (this.hudOldComposite != null)
			((Graphics2D) backBufferGraphics)
					.setComposite(this.hudOldComposite);
		this.hudOldComposite = null;
	}

	/**
	 * Scales the top HUD bar around its top centre (KAN-28), so a smaller
	 * HUD stays centred and leaves more room on the sides.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param scale
	 *            Scale factor (1 = normal size).
	 */
	public void beginHudScale(final Screen screen, final float scale) {
		Graphics2D g2d = (Graphics2D) backBufferGraphics;
		this.hudOldTransform = g2d.getTransform();
		if (scale != 1f) {
			double centerX = screen.getWidth() / 2.0;
			g2d.translate(centerX, 0);
			g2d.scale(scale, scale);
			g2d.translate(-centerX, 0);
		}
	}

	/** Ends the scaling started by {@link #beginHudScale}. */
	public void endHudScale() {
		if (this.hudOldTransform != null)
			((Graphics2D) backBufferGraphics)
					.setTransform(this.hudOldTransform);
		this.hudOldTransform = null;
	}


	/**
	 * Draws the background of the top HUD bar (Requirement 8 - Gameplay
	 * HUD, KAN-26): a dark green strip with a light top edge and two thin
	 * separators, between the lives and the level, and between the level
	 * and the score, so the three zones read as one bar.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param height
	 *            Height of the bar (the separation line's Y).
	 */
	public void drawHudPanel(final Screen screen, final int height) {
		int width = screen.getWidth();
		backBufferGraphics.setColor(HudLayout.HUD_PANEL_COLOR);
		backBufferGraphics.fillRect(0, 0, width, height);
		backBufferGraphics.setColor(HudLayout.HUD_SEPARATOR_COLOR);
		backBufferGraphics.drawLine(0, 0, width, 0);

		// Separators follow the HUD size, so they stay between the zones.
		float scale = HudSettings.getInstance().getSize().getScale();
		int left = HudLayout.LIVES_ICONS_X + HudLayout.LIVES_ICON_SPACING * 3 + 4;
		int right = width - (left - 8);
		for (int x : new int[] { left, right }) {
			x = Math.round(width / 2f + (x - width / 2f) * scale);
			backBufferGraphics.drawLine(x, 6, x, height - 7);
		}
	}

	/**
	 * Draws a thick line from side to side of the screen.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param positionY
	 *            Y coordinate of the line.
	 */
	public void drawHorizontalLine(final Screen screen, final int positionY) {
		backBufferGraphics.setColor(Color.GREEN);
		backBufferGraphics.drawLine(0, positionY, screen.getWidth(), positionY);
		backBufferGraphics.drawLine(0, positionY + 1, screen.getWidth(),
				positionY + 1);
	}

	/**
	 * Draws game title.
	 *
	 * @param screen
	 *            Screen to draw on.
	 */
	public void drawTitle(final Screen screen) {
		String titleString = "Invaders";

		backBufferGraphics.setColor(Color.GREEN);
		drawCenteredBigString(screen, titleString, screen.getHeight() / 3);
	}

	/**
	 * Draws the main menu, one row per item, through drawMenuRow so the
	 * main menu and every other screen share one selected-row style.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param selected
	 *            Item the cursor is on.
	 */
	public void drawMenu(final Screen screen, final MenuItem selected) {
		for (MenuItem item : MenuItem.values())
			drawMenuRow(screen, item.getTitle(),
					menuItemBaseline(screen, item.ordinal()),
					item == selected, item.isEnabled());
	}

	/**
	 * Finds the menu item drawn at a given height. Each item owns a full-width
	 * row as tall as the spacing between items, so the whole row is clickable,
	 * not just the text.
	 *
	 * @param screen
	 *            Screen the menu is drawn on.
	 * @param positionY
	 *            Height to check, in screen coordinates.
	 * @return Item on that row, or null if there is none or nothing has been
	 *         drawn yet.
	 */
	public MenuItem menuItemAt(final Screen screen, final int positionY) {
		if (fontRegularMetrics == null)
			return null;
		int spacing = menuItemSpacing();
		for (MenuItem item : MenuItem.values()) {
			if (isOnMenuRow(menuItemBaseline(screen, item.ordinal()),
					spacing, positionY))
				return item;
		}
		return null;
	}

	/**
	 * Checks whether a height falls on a row of regular text. The row is
	 * centred on the text and as tall as the gap to the next row, so rows
	 * touch and the whole width is hoverable, not just the glyphs. Screens
	 * pass the same baseline they draw at, so drawing and hit-testing
	 * cannot drift apart.
	 *
	 * @param baseline
	 *            Baseline the row's text is drawn at.
	 * @param rowHeight
	 *            Distance between this row and the next one.
	 * @param positionY
	 *            Height to check, in screen coordinates.
	 * @return True if the height is on the row, false otherwise or if
	 *         nothing has been drawn yet.
	 */
	public boolean isOnMenuRow(final int baseline, final int rowHeight,
							   final int positionY) {
		if (fontRegularMetrics == null)
			return false;
		int top = baseline - fontRegularMetrics.getAscent()
				- (rowHeight - fontRegularMetrics.getHeight()) / 2;
		return positionY >= top && positionY < top + rowHeight;
	}

	/**
	 * Height of the baseline of a menu item. Drawing and hit-testing both use
	 * this, so they cannot drift apart.
	 *
	 * @param screen
	 *            Screen the menu is drawn on.
	 * @param index
	 *            Position of the item in the menu, from the top.
	 * @return Baseline of the item's text.
	 */
	private int menuItemBaseline(final Screen screen, final int index) {
		// Starts at mid-height so the 9 items (with "Modes" and "Credits")
		// stay clear of the key hints (Team ECE - game modes, KAN-78).
		return screen.getHeight() / 2 + menuItemSpacing() * index;
	}

	/**
	 * Distance between two menu items.
	 *
	 * @return Spacing, in pixels.
	 */
	private int menuItemSpacing() {
		return fontRegularMetrics.getHeight() * 5 / 4;
	}

	/**
	 * Draws the keys available on the current screen, one line along the
	 * bottom.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param hints
	 *            Keys to show, already worded for the current state.
	 */
	public void drawKeyHints(final Screen screen, final String hints) {
		Font hintFont = fontRegular;
		FontMetrics metrics = fontRegularMetrics;
		int maxWidth = screen.getWidth() - 20;
		int textWidth = metrics.stringWidth(hints);
		if (textWidth > maxWidth) {
			hintFont = fontRegular.deriveFont(
					fontRegular.getSize2D() * maxWidth / textWidth);
			metrics = backBufferGraphics.getFontMetrics(hintFont);
		}
		backBufferGraphics.setFont(hintFont);
		backBufferGraphics.setColor(Color.GRAY);
		backBufferGraphics.drawString(hints,
				(screen.getWidth() - metrics.stringWidth(hints)) / 2,
				screen.getHeight() - fontRegularMetrics.getHeight() * 2);
	}

	/**
	 * Draws the exit confirmation over the menu. Filled first so the menu
	 * behind it does not show through.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param yesSelected
	 *            Whether the cursor is on Yes.
	 */
	public void drawExitConfirm(final Screen screen,
								final boolean yesSelected) {
		String question = "Really quit?";
		String yesString = "Yes";
		String noString = "No";

		int spacing = menuItemSpacing();
		int boxWidth = exitConfirmBoxWidth(screen);
		int boxX = exitConfirmBoxX(screen);
		int boxY = exitConfirmBoxY(screen);

		backBufferGraphics.setColor(Color.BLACK);
		backBufferGraphics.fillRect(boxX, boxY, boxWidth, spacing * 4);
		backBufferGraphics.setColor(Color.GRAY);
		backBufferGraphics.drawRect(boxX, boxY, boxWidth, spacing * 4);

		backBufferGraphics.setColor(Color.WHITE);
		drawCenteredRegularString(screen, question, boxY + spacing * 3 / 2);

		// Yes and No sit either side of the centre, so they need their own
		// x positions rather than the centred helper.
		int answerY = exitConfirmAnswerBaseline(screen);
		int yesX = screen.getWidth() / 2 - boxWidth / 4
				- fontRegularMetrics.stringWidth(yesString) / 2;
		int noX = screen.getWidth() / 2 + boxWidth / 4
				- fontRegularMetrics.stringWidth(noString) / 2;

		backBufferGraphics.setFont(fontRegular);
		backBufferGraphics.setColor(yesSelected ? Color.GREEN : Color.WHITE);
		backBufferGraphics.drawString(yesString, yesX, answerY);
		backBufferGraphics.setColor(yesSelected ? Color.WHITE : Color.GREEN);
		backBufferGraphics.drawString(noString, noX, answerY);
	}

	/**
	 * Finds the answer the exit confirmation offers at a given point. Each
	 * answer owns half the width of the box on the answer row, so the whole
	 * half is clickable, not just the text.
	 *
	 * @param screen
	 *            Screen the confirmation is drawn on.
	 * @param positionX
	 *            Horizontal position to check, in screen coordinates.
	 * @param positionY
	 *            Height to check, in screen coordinates.
	 * @return True for Yes, false for No, or null when the point is outside
	 *         the answer row or nothing has been drawn yet.
	 */
	public Boolean exitConfirmAnswerAt(final Screen screen,
									   final int positionX, final int positionY) {
		if (fontRegularMetrics == null)
			return null;
		int spacing = menuItemSpacing();
		int top = exitConfirmAnswerBaseline(screen)
				- fontRegularMetrics.getAscent()
				- (spacing - fontRegularMetrics.getHeight()) / 2;
		if (positionY < top || positionY >= top + spacing)
			return null;
		int boxX = exitConfirmBoxX(screen);
		if (positionX < boxX
				|| positionX >= boxX + exitConfirmBoxWidth(screen))
			return null;
		return positionX < screen.getWidth() / 2;
	}

	/**
	 * Width of the exit confirmation box. Drawing and hit-testing both use
	 * this, so they cannot drift apart.
	 *
	 * @param screen
	 *            Screen the confirmation is drawn on.
	 * @return Width of the box, in pixels.
	 */
	private int exitConfirmBoxWidth(final Screen screen) {
		return screen.getWidth() / 2;
	}

	/**
	 * Left edge of the exit confirmation box.
	 *
	 * @param screen
	 *            Screen the confirmation is drawn on.
	 * @return X coordinate of the left edge.
	 */
	private int exitConfirmBoxX(final Screen screen) {
		return (screen.getWidth() - exitConfirmBoxWidth(screen)) / 2;
	}

	/**
	 * Top edge of the exit confirmation box.
	 *
	 * @param screen
	 *            Screen the confirmation is drawn on.
	 * @return Y coordinate of the top edge.
	 */
	private int exitConfirmBoxY(final Screen screen) {
		return (screen.getHeight() - menuItemSpacing() * 4) / 2;
	}

	/**
	 * Baseline of the row the Yes and No answers sit on.
	 *
	 * @param screen
	 *            Screen the confirmation is drawn on.
	 * @return Baseline of the answer row.
	 */
	private int exitConfirmAnswerBaseline(final Screen screen) {
		return exitConfirmBoxY(screen) + menuItemSpacing() * 3;
	}

	/**
	 * Draws an achievement-unlocked popup over the game.
	 *
	 * @param screen Screen where the popup is drawn.
	 * @param achievement Newly unlocked achievement.
	 * @param elapsedMilliseconds Time since the popup started.
	 * @param durationMilliseconds Total popup duration.
	 * @param slideInMilliseconds Slide-in duration.
	 * @param slideOutMilliseconds Slide-out duration.
	 */
	public void drawAchievementUnlocked(final Screen screen,
										final Achievement achievement, final long elapsedMilliseconds,
										final int durationMilliseconds, final int slideInMilliseconds,
										final int slideOutMilliseconds) {
		int boxWidth = 218;
		int boxHeight = 44;
		int visibleX = screen.getWidth() - boxWidth - 6;
		int hiddenX = screen.getWidth() + 2;
		int boxY = 46;
		int boxX = visibleX;

		if (elapsedMilliseconds < slideInMilliseconds)
			boxX = hiddenX - (hiddenX - visibleX) * (int) elapsedMilliseconds
					/ slideInMilliseconds;
		else if (elapsedMilliseconds > durationMilliseconds
				- slideOutMilliseconds)
			boxX = visibleX + (hiddenX - visibleX) * (int) (elapsedMilliseconds
					- (durationMilliseconds - slideOutMilliseconds))
					/ slideOutMilliseconds;

		backBufferGraphics.setColor(Color.BLACK);
		backBufferGraphics.fillRect(boxX, boxY, boxWidth, boxHeight);
		backBufferGraphics.setColor(Color.GREEN);
		backBufferGraphics.drawRect(boxX, boxY, boxWidth, boxHeight);
		backBufferGraphics.setColor(Color.GREEN);
		backBufferGraphics.drawString("ACHIEVEMENT UNLOCKED", boxX + 34,
				boxY + 16);
		if (achievement.getSpriteType() == SpriteType.FleetMaster) {
			drawSmallSprite(
					achievement.getSpriteType(),
					boxX + 8,
					boxY + (boxHeight - 23) / 2,
					Color.WHITE);
		} else {
			drawSprite(
					achievement.getSpriteType(),
					boxX + 8,
					boxY + 20,
					achievement.getIconColor());
		}
		backBufferGraphics.setColor(Color.WHITE);
		backBufferGraphics.drawString(achievement.getName(), boxX + 34,
				boxY + 35);
	}

	/**
	 * Draws an achievement icon alongside its name, status, and description.
	 *
	 * @param screen Screen where the achievement is drawn.
	 * @param achievement Achievement to display.
	 */
	public void drawAchievement(final Screen screen,
								final Achievement achievement) {
		int iconX = screen.getWidth() / 5;
		int contentX = iconX + 40;
		int nameY = screen.getHeight() / 2;
		String status = achievement.isUnlocked() ? "UNLOCKED" : "LOCKED";
		drawSprite(achievement.getSpriteType(),
				iconX, nameY - 20,
				achievement.isUnlocked() ? achievement.getIconColor() : Color.DARK_GRAY);
		backBufferGraphics.setFont(fontRegular);
		backBufferGraphics.setColor(achievement.isUnlocked() ? Color.WHITE
				: Color.GRAY);
		backBufferGraphics.drawString(achievement.getName() + " - " + status,
				contentX, nameY);
		backBufferGraphics.setColor(Color.GRAY);
		backBufferGraphics.drawString(Core.getAchievementManager()
						.getRequirementText(achievement), contentX,
				nameY + fontRegularMetrics.getHeight() * 2);
	}
	/**Draw smaller sprite in achievement
	 *
	 */
	public void drawSmallSprite(final SpriteType spriteType,
								final int positionX, final int positionY, final Color color) {

		boolean[][] image = spriteMap.get(spriteType);
		backBufferGraphics.setColor(color);

		for (int x = 0; x < image.length; x++) {
			for (int y = 0; y < image[x].length; y++) {
				if (image[x][y]) {
					backBufferGraphics.fillRect(
							positionX + x,
							positionY + y,
							1, 1);
				}
			}
		}
	}


	/**
	 * Draws the scrolling stars behind the main menu. Call it right after
	 * initDrawing so everything else is drawn on top.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param starfield
	 *            Stars to draw.
	 */
	public void drawStarfield(final Screen screen, final Starfield starfield) {
		for (int i = 0; i < starfield.getCount(); i++) {
			int size = starfield.getSize(i);
			backBufferGraphics.setColor(starfield.getColor(i));
			backBufferGraphics.fillRect(starfield.getX(i), starfield.getY(i),
					size, size);
		}
	}

	/**
	 * Draws the title of a screen reached from the main menu, in the same
	 * colour and place on every screen. Sets its own colour, so it does not
	 * depend on what was drawn before it.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param title
	 *            Title to draw.
	 */
	public void drawScreenTitle(final Screen screen, final String title) {
		backBufferGraphics.setColor(Color.GREEN);
		drawCenteredBigString(screen, title, screen.getHeight() / 8);
	}

	/**
	 * Draws game results.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param score
	 *            Score obtained.
	 * @param livesRemaining
	 *            Lives remaining when finished.
	 * @param shipsDestroyed
	 *            Total ships destroyed.
	 * @param accuracy
	 *            Total accuracy.
	 * @param isNewRecord
	 *            If the score is a new high score.
	 */
	public void drawResults(final Screen screen, final int score,
							final int livesRemaining, final int shipsDestroyed,
							final float accuracy, final boolean isNewRecord) {
		String scoreString = String.format("score %04d", score);
		String livesRemainingString = "lives remaining " + livesRemaining;
		String shipsDestroyedString = "enemies destroyed " + shipsDestroyed;
		String accuracyString = String
				.format("accuracy %.2f%%", accuracy * 100);

		int height = isNewRecord ? 4 : 2;

		backBufferGraphics.setColor(Color.WHITE);
		drawCenteredRegularString(screen, scoreString, screen.getHeight()
				/ height);
		drawCenteredRegularString(screen, livesRemainingString,
				screen.getHeight() / height + fontRegularMetrics.getHeight()
						* 2);
		drawCenteredRegularString(screen, shipsDestroyedString,
				screen.getHeight() / height + fontRegularMetrics.getHeight()
						* 4);
		drawCenteredRegularString(screen, accuracyString, screen.getHeight()
				/ height + fontRegularMetrics.getHeight() * 6);
	}

	/**
	 * Draws interactive characters for name input.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param name
	 *            Current name selected.
	 * @param nameCharSelected
	 *            Current character selected for modification.
	 */
	public void drawNameInput(final Screen screen, final char[] name,
							  final int nameCharSelected) {
		String newRecordString = "New Record!";
		String introduceNameString = "Introduce name:";

		backBufferGraphics.setColor(Color.GREEN);
		drawCenteredRegularString(screen, newRecordString, screen.getHeight()
				/ 4 + fontRegularMetrics.getHeight() * 10);
		backBufferGraphics.setColor(Color.WHITE);
		drawCenteredRegularString(screen, introduceNameString,
				screen.getHeight() / 4 + fontRegularMetrics.getHeight() * 12);

		// 3 letters name.
		int positionX = screen.getWidth()
				/ 2
				- (fontRegularMetrics.getWidths()[name[0]]
				+ fontRegularMetrics.getWidths()[name[1]]
				+ fontRegularMetrics.getWidths()[name[2]]
				+ fontRegularMetrics.getWidths()[' ']) / 2;

		for (int i = 0; i < 3; i++) {
			if (i == nameCharSelected)
				backBufferGraphics.setColor(Color.GREEN);
			else
				backBufferGraphics.setColor(Color.WHITE);

			positionX += fontRegularMetrics.getWidths()[name[i]] / 2;
			positionX = i == 0 ? positionX
					: positionX
					+ (fontRegularMetrics.getWidths()[name[i - 1]]
					+ fontRegularMetrics.getWidths()[' ']) / 2;

			backBufferGraphics.drawString(Character.toString(name[i]),
					positionX,
					screen.getHeight() / 4 + fontRegularMetrics.getHeight()
							* 14);
		}
	}

	/**
	 * Draws basic content of game over screen.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param acceptsInput
	 *            If the screen accepts input.
	 * @param isNewRecord
	 *            If the score is a new high score.
	 */
	public void drawGameOver(final Screen screen, final boolean acceptsInput,
							 final boolean isNewRecord) {
		String gameOverString = "Game Over";
		String continueOrExitString =
				"Press Space to play again, Escape to exit";

		int height = isNewRecord ? 4 : 2;

		backBufferGraphics.setColor(Color.GREEN);
		drawCenteredBigString(screen, gameOverString, screen.getHeight()
				/ height - fontBigMetrics.getHeight() * 2);

		if (acceptsInput)
			backBufferGraphics.setColor(Color.GREEN);
		else
			backBufferGraphics.setColor(Color.GRAY);
		drawCenteredRegularString(screen, continueOrExitString,
				screen.getHeight() / 2 + fontRegularMetrics.getHeight() * 10);
	}

	/**
	 * Draws high score screen title and instructions.
	 *
	 * @param screen
	 *            Screen to draw on.
	 */
	public void drawHighScoreMenu(final Screen screen) {
		String highScoreString = "High Scores";
		String instructionsString = "Press Space to return";

		backBufferGraphics.setColor(Color.GREEN);
		drawCenteredBigString(screen, highScoreString, screen.getHeight() / 8);

		backBufferGraphics.setColor(Color.GRAY);
		drawCenteredRegularString(screen, instructionsString,
				screen.getHeight() / 5);
	}

	/**
	 * Draws high scores.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param highScores
	 *            List of high scores.
	 */
	public void drawHighScores(final Screen screen,
							   final List<Score> highScores) {
		backBufferGraphics.setColor(Color.WHITE);
		int i = 0;
		String scoreString = "";

		if (highScores == null || highScores.isEmpty()) {
			drawCenteredRegularString(screen, "No scores yet",
					screen.getHeight() / 4 + fontRegularMetrics.getHeight() * 2);
			return;
		}
		for (Score score : highScores) {
			// Survival also shows the stage reached (Team ECE - KAN-59).
			scoreString = score.getStage() > 0
					? String.format("%s    %04d    ST %d", score.getName(),
							score.getScore(), score.getStage())
					: String.format("%s        %04d", score.getName(),
							score.getScore());
			// Difficulty letter when it is not Normal (Team ECE - KAN-68).
			if (score.getDifficulty() != Difficulty.NORMAL)
				scoreString += "  " + score.getDifficulty().getLetter();
			drawCenteredRegularString(screen, scoreString, screen.getHeight()
					/ 4 + fontRegularMetrics.getHeight() * (i + 1) * 2);
			i++;
		}
	}

	/**
	 * Draws a centered string on regular font.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param string
	 *            String to draw.
	 * @param height
	 *            Height of the drawing.
	 */
	public void drawCenteredRegularString(final Screen screen,
										  final String string, final int height) {
		backBufferGraphics.setFont(fontRegular);
		backBufferGraphics.drawString(string, screen.getWidth() / 2
				- fontRegularMetrics.stringWidth(string) / 2, height);
	}

	/**
	 * Draws the end-of-run stats under the results, with "NEW RECORD"
	 * next to the best combo or the run time when the run beats them
	 * (Team ECE - KAN-58).
	 *
	 * @param screen
	 *            Score screen.
	 * @param summary
	 *            Stats of the run.
	 * @param isNewRecord
	 *            True when the high score name input is shown.
	 */
	public void drawRunSummary(final Screen screen, final RunSummary summary,
			final boolean isNewRecord) {
		if (summary == null)
			return;
		// Just under the accuracy line of drawResults.
		int y = screen.getHeight() / (isNewRecord ? 4 : 2)
				+ fontRegularMetrics.getHeight() * 7 + 4;
		drawCenteredSmallString(screen, summary.firstLine(), y,
				summary.isTimeRecord() ? Color.YELLOW : Color.LIGHT_GRAY);
		drawCenteredSmallString(screen, summary.secondLine(), y + 14,
				summary.isComboRecord() ? Color.YELLOW : Color.LIGHT_GRAY);
		String records = summary.isTimeRecord() && summary.isComboRecord()
				? "NEW RECORDS: LONGEST RUN AND BEST COMBO"
				: summary.isTimeRecord() ? "NEW RECORD: LONGEST RUN"
						: summary.isComboRecord() ? "NEW RECORD: BEST COMBO"
								: null;
		if (records != null)
			drawCenteredSmallString(screen, records, y + 28, Color.YELLOW);
	}

	/**
	 * Draws invaders and bosses as the Dominion fleet, for Space Opera
	 * (Team ECE - KAN-80).
	 *
	 * @param on
	 *            True in Space Opera, false in the other modes.
	 */
	public void setOperaFleet(final boolean on) {
		this.operaFleet = on;
	}

	/**
	 * Colours both sides' shots, or null to keep the bullets' own colours
	 * (Team ECE - KAN-55, Space Opera lasers).
	 *
	 * @param player
	 *            Colour of the player's shots, or null.
	 * @param enemy
	 *            Colour of the enemies' shots, or null.
	 */
	public void setLaserColors(final Color player, final Color enemy) {
		this.playerLaserColor = player;
		this.enemyLaserColor = enemy;
	}

	/**
	 * Name shown above the boss bar instead of "BOSS" (Team ECE - KAN-55).
	 *
	 * @param name
	 *            Boss name, or null for "BOSS".
	 */
	public void setBossName(final String name) {
		this.bossName = name;
	}

	/**
	 * Draws the deep-space background of the Space Opera mode, with the
	 * stars stretched into streaks during the hyperspace jump (Team ECE -
	 * KAN-55).
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param starfield
	 *            Stars to draw.
	 * @param streak
	 *            Streak length factor, 0 for plain stars.
	 */
	/**
	 * Draws one laser bolt: a soft coloured glow around a thin, almost
	 * white core, longer than the bullet so it reads as a beam (Team ECE -
	 * KAN-57).
	 */
	private static void drawLaserBolt(final Graphics2D g2d, final int x,
			final int y, final int width, final int height, final Color color,
			final float alpha) {
		int length = Math.max(12, height + 6);
		int centerX = x + width / 2;
		int top = y + height / 2 - length / 2;
		g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
				0.35f * alpha));
		g2d.setColor(color);
		g2d.fillRoundRect(centerX - 3, top - 2, 6, length + 4, 6, 6);
		g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
				alpha));
		g2d.fillRoundRect(centerX - 2, top, 4, length, 4, 4);
		g2d.setColor(new Color(Math.min(255, color.getRed() + 150),
				Math.min(255, color.getGreen() + 150),
				Math.min(255, color.getBlue() + 150)));
		g2d.fillRect(centerX - 1, top + 1, 2, length - 2);
	}

	/**
	 * Draws the far scenery of the Space Opera mode behind the stars: a
	 * nebula, a ringed planet and its moon, drifting slowly (Team ECE -
	 * KAN-57).
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param now
	 *            Current time in ms, for the slow drift.
	 */
	public void drawSpaceScenery(final Screen screen, final long now) {
		Graphics2D g2d = (Graphics2D) backBufferGraphics;
		java.awt.Composite previous = g2d.getComposite();
		java.awt.Paint previousPaint = g2d.getPaint();
		java.awt.RenderingHints hints = g2d.getRenderingHints();
		g2d.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
				java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
		int w = screen.getWidth();
		int h = screen.getHeight();
		float drift = (now / 120) % 4000 / 4000f;

		// Nebula: a few large, very faint colour clouds.
		float[][] clouds = { { 0.25f, 0.30f, 170, 0.10f }, { 0.75f, 0.20f, 140, 0.08f },
				{ 0.55f, 0.55f, 190, 0.06f } };
		Color[] cloudColors = { new Color(110, 40, 160), new Color(30, 90, 170),
				new Color(150, 40, 80) };
		for (int i = 0; i < clouds.length; i++) {
			int r = (int) clouds[i][2];
			int cx = (int) (clouds[i][0] * w);
			int cy = (int) (clouds[i][1] * h + drift * 40);
			g2d.setPaint(new java.awt.RadialGradientPaint(cx, cy, r,
					new float[] { 0f, 1f }, new Color[] {
							new Color(cloudColors[i].getRed(),
									cloudColors[i].getGreen(),
									cloudColors[i].getBlue(),
									(int) (255 * clouds[i][3])),
							new Color(0, 0, 0, 0) }));
			g2d.fillOval(cx - r, cy - r, 2 * r, 2 * r);
		}

		// Ringed planet, half out of the screen in the lower right.
		int pr = 110;
		int px = w - 60;
		int py = h - 120 + (int) (drift * 20);
		g2d.setPaint(new java.awt.RadialGradientPaint(px - pr / 3,
				py - pr / 3, pr * 1.4f, new float[] { 0f, 0.6f, 1f },
				new Color[] { new Color(200, 120, 70), new Color(110, 50, 40),
						new Color(20, 10, 20) }));
		g2d.fillOval(px - pr, py - pr, 2 * pr, 2 * pr);
		g2d.setPaint(previousPaint);
		g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
				0.55f));
		g2d.setStroke(new java.awt.BasicStroke(3f));
		g2d.setColor(new Color(230, 190, 140));
		g2d.drawOval(px - pr - 70, py - 18, 2 * pr + 140, 36);
		g2d.setStroke(new java.awt.BasicStroke(1f));

		// Small grey moon on the other side.
		g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
				0.8f));
		int mx = 60;
		int my = 320 + (int) (drift * 30);
		g2d.setPaint(new java.awt.RadialGradientPaint(mx - 5, my - 5, 26,
				new float[] { 0f, 1f }, new Color[] { new Color(170, 170, 180),
						new Color(40, 40, 50) }));
		g2d.fillOval(mx - 16, my - 16, 32, 32);

		g2d.setPaint(previousPaint);
		g2d.setComposite(previous);
		g2d.setRenderingHints(hints);
	}

	public void drawSpaceBackground(final Screen screen,
			final screen.Starfield starfield, final float streak) {
		int centerX = screen.getWidth() / 2;
		int centerY = screen.getHeight() / 2;
		for (int i = 0; i < starfield.getCount(); i++) {
			int x = starfield.getX(i);
			int y = starfield.getY(i);
			int size = starfield.getSize(i);
			Color base = starfield.getColor(i);
			// Slightly blue, like distant suns.
			Color tint = new Color(base.getRed() * 3 / 4, base.getGreen() * 4 / 5,
					Math.min(255, base.getBlue() + 30));
			backBufferGraphics.setColor(tint);
			if (streak <= 0f) {
				backBufferGraphics.fillRect(x, y, size, size);
			} else {
				// Lines pointing away from the centre, longer for near stars.
				float k = streak * (0.35f + 0.25f * size);
				backBufferGraphics.drawLine(x, y,
						x + Math.round((x - centerX) * k),
						y + Math.round((y - centerY) * k));
			}
		}
		if (streak > 0.85f) {
			// White flash at the peak of the jump.
			Graphics2D g2d = (Graphics2D) backBufferGraphics;
			java.awt.Composite previous = g2d.getComposite();
			g2d.setComposite(AlphaComposite.getInstance(
					AlphaComposite.SRC_OVER, (streak - 0.85f) * 2f));
			g2d.setColor(new Color(200, 220, 255));
			g2d.fillRect(0, 0, screen.getWidth(), screen.getHeight());
			g2d.setComposite(previous);
		}
	}

	/**
	 * Draws the Space Opera sector card during the countdown: the sector
	 * below the countdown, and on the first stage the two sides above it
	 * (Team ECE - KAN-55).
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param sector
	 *            "SECTOR n - NAME".
	 * @param factions
	 *            "SIDE A  VS  SIDE B", or null.
	 */
	public void drawSectorCard(final Screen screen, final String sector,
			final String factions) {
		int lowerLine = screen.getHeight() / 2 + screen.getHeight() / 12;
		int upperLine = screen.getHeight() / 2 - screen.getHeight() / 12;
		drawCenteredSmallString(screen, sector, lowerLine + 20,
				new Color(120, 200, 255));
		if (factions != null)
			drawCenteredSmallString(screen, factions, upperLine - 14,
					new Color(255, 210, 90));
	}

	/**
	 * Draws a centered string in the small HUD font (Team ECE - game
	 * modes: mode descriptions, sector names).
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param string
	 *            String to draw.
	 * @param height
	 *            Baseline of the text.
	 * @param color
	 *            Colour of the text.
	 */
	public void drawCenteredSmallString(final Screen screen,
			final String string, final int height, final Color color) {
		Font font = smallFont();
		backBufferGraphics.setFont(font);
		backBufferGraphics.setColor(color);
		backBufferGraphics.drawString(string, screen.getWidth() / 2
				- backBufferGraphics.getFontMetrics(font).stringWidth(string)
						/ 2, height);
	}

	/**
	 * Draws one line of the credits: the title big, headings green, other
	 * lines white (Team ECE - KAN-78).
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param line
	 *            Line to draw.
	 * @param baseline
	 *            Height of the text baseline.
	 */
	public void drawCreditsLine(final Screen screen, final Credits.Line line,
			final int baseline) {
		backBufferGraphics.setColor(line.getKind() == Credits.Kind.LINE
				? Color.WHITE : Color.GREEN);
		if (line.getKind() == Credits.Kind.TITLE)
			drawCenteredBigString(screen, line.getText(), baseline);
		else
			drawCenteredRegularString(screen, line.getText(), baseline);
	}

	/**
	 * Draws a centered string on big font.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param string
	 *            String to draw.
	 * @param height
	 *            Height of the drawing.
	 */
	public void drawCenteredBigString(final Screen screen, final String string,
									  final int height) {
		backBufferGraphics.setFont(fontBig);
		backBufferGraphics.drawString(string, screen.getWidth() / 2
				- fontBigMetrics.stringWidth(string) / 2, height);
	}

	/**
	 * AUTHORED BY: VFX TEAM (Effection)
	 * Any further inquiries please contact us.
	 * Draws an entity shrunk around its center and faded, used when enemies
	 * disappear on game over.
	 *
	 * @param entity
	 *            Entity to be drawn.
	 * @param scale
	 *            Size of the entity, from 0 (gone) to 1 (normal size).
	 */
	public void drawEntityShrunk(final Entity entity, final double scale) {
		if (scale <= 0)
			return;
		SpriteType sprite = entity.getSpriteType();
		Color color = entity.getColor();
		if (this.operaFleet) {
			color = OperaFleet.recolor(sprite, color);
			sprite = OperaFleet.themed(sprite);
		}
		boolean[][] image = spriteMap.get(sprite);
		int alpha = (int) (255 * Math.min(1, scale));

		double centerX = entity.getPositionX() + entity.getWidth() / 2.0;
		double centerY = entity.getPositionY() + entity.getHeight() / 2.0;
		int pixelSize = Math.max(1, (int) Math.round(2 * scale));

		backBufferGraphics.setColor(new Color(color.getRed(),
				color.getGreen(), color.getBlue(), alpha));
		for (int i = 0; i < image.length; i++)
			for (int j = 0; j < image[i].length; j++)
				if (image[i][j])
					backBufferGraphics.fillRect(
							(int) (centerX + (i * 2 - entity.getWidth()
									/ 2.0) * scale),
							(int) (centerY + (j * 2 - entity.getHeight()
									/ 2.0) * scale),
							pixelSize, pixelSize);
	}

	/**
	 * AUTHORED BY: VFX TEAM (Effection)
	 * Any further inquiries please contact us.
	 * Draws the game over banner shown on the game screen, typed out up to
	 * the given number of characters. The text stays centered as a whole so
	 * letters do not shift while typing.
	 *
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param text
	 *            Full banner text.
	 * @param visibleChars
	 *            Number of characters typed so far.
	 */
	public void drawGameOverBanner(final Screen screen, final String text,
								   final int visibleChars) {
		backBufferGraphics.setColor(Color.GREEN);
		backBufferGraphics.setFont(fontBig);
		backBufferGraphics.drawString(
				text.substring(0, Math.min(visibleChars, text.length())),
				screen.getWidth() / 2 - fontBigMetrics.stringWidth(text) / 2,
				screen.getHeight() / 2);
	}

	/**
	 * Covers the screen with a translucent black layer, used to fade out.
	 * AUTHORED BY: VFX TEAM (Effection)
	 * Any further inquiries please contact us.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param alpha
	 *            Opacity of the layer, from 0 (clear) to 255 (black).
	 */
	public void drawFadeOverlay(final Screen screen, final int alpha) {
		backBufferGraphics.setColor(new Color(0, 0, 0,
				Math.max(0, Math.min(255, alpha))));
		backBufferGraphics.fillRect(0, 0, screen.getWidth(),
				screen.getHeight());
	}

	/**
	 * Countdown to game start.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param level
	 *            Game difficulty level.
	 * @param number
	 *            Countdown number.
	 * @param bonusLife
	 *            Checks if a bonus life is received.
	 */
	public void drawCountDown(final Screen screen, final int level,
							  final int number, final boolean bonusLife) {
		int rectWidth = screen.getWidth();
		int rectHeight = screen.getHeight() / 6;
		backBufferGraphics.setColor(Color.BLACK);
		backBufferGraphics.fillRect(0, screen.getHeight() / 2 - rectHeight / 2,
				rectWidth, rectHeight);
		backBufferGraphics.setColor(Color.GREEN);
		if (number >= 4)
			if (!bonusLife) {
				drawCenteredBigString(screen, "Level " + level,
						screen.getHeight() / 2
								+ fontBigMetrics.getHeight() / 3);
			} else {
				drawCenteredBigString(screen, "Level " + level
								+ " - Bonus life!",
						screen.getHeight() / 2
								+ fontBigMetrics.getHeight() / 3);
			}
		else if (number != 0)
			drawCenteredBigString(screen, Integer.toString(number),
					screen.getHeight() / 2 + fontBigMetrics.getHeight() / 3);
		else
			drawCenteredBigString(screen, "GO!", screen.getHeight() / 2
					+ fontBigMetrics.getHeight() / 3);
	}

	/**
	 * Draws a centered row of text in the menu style, as enabled. See the
	 * five-argument version.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param string
	 *            Text to draw.
	 * @param height
	 *            Height of the drawing.
	 * @param selected
	 *            Whether the row is currently selected.
	 */
	public void drawMenuRow(final Screen screen, final String string,
			final int height, final boolean selected) {
		drawMenuRow(screen, string, height, selected, true);
	}

	/**
	 * Draws a centered row of text in the menu style shared by every screen,
	 * the main menu included: the selected row is green, in the larger font
	 * and between "> <" markers; a disabled row is dark grey; any other row
	 * is white.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param string
	 *            Text to draw.
	 * @param height
	 *            Height of the drawing.
	 * @param selected
	 *            Whether the row is currently selected.
	 * @param enabled
	 *            Whether the row can be chosen.
	 */
	public void drawMenuRow(final Screen screen, final String string,
			final int height, final boolean selected,
			final boolean enabled) {
		if (selected) {
			String text = "> " + string + " <";
			backBufferGraphics.setColor(Color.GREEN);
			backBufferGraphics.setFont(fontSelected);
			backBufferGraphics.drawString(text,
					(screen.getWidth()
							- fontSelectedMetrics.stringWidth(text)) / 2,
					height);
		} else {
			backBufferGraphics.setColor(
					enabled ? Color.WHITE : Color.DARK_GRAY);
			drawCenteredRegularString(screen, string, height);
		}
	}
	/**
	 * Draws the damage dim overlay when the player is hit.
	 *AUTHORED BY: VFX TEAM (Effection)
	 *Any further inquiries please contact us.
	 * @param screen
	 *            Screen to draw on.
	 * @param effect
	 *            Dim effect to draw.
	 */
	public void drawDamageDim(final Screen screen,
							  final DamageDimEffect effect) {
		if (effect != null)
			effect.draw(backBufferGraphics, screen.getWidth(),
					screen.getHeight());
	}

	/**
	 * Draws the comet trail behind a player bullet.
	 * AUTHORED BY: VFX TEAM (Effection)
	 *
	 * @param bullet Player bullet.
	 */
	public void drawBulletTrail(final Entity bullet) {
		if (bullet != null)
			BulletTrail.draw(backBufferGraphics, bullet.getPositionX(),
					bullet.getPositionY(), bullet.getWidth(),
					bullet.getHeight());
	}

	/**
	 * Draws the Lightning Chain kill effect.
	 * AUTHORED BY: VFX TEAM (Effection)
	 *
	 * @param effect
	 *            Effect to draw.
	 */
	public void drawLightningChain(final LightningChain effect) {
		if (effect != null)
			effect.draw(backBufferGraphics);
	}

	/**
	 * Draws the low-health glitch effect.
	 * AUTHORED BY: VFX TEAM (Effection)
	 *Any further inquiries please contact us.
	 *
	 * @param screen Screen to draw on.
	 * @param effect Glitch effect to draw.
	 */
	public void drawGlitch(final Screen screen, final GlitchEffect effect) {
		if (effect != null)
			effect.draw(backBuffer, backBufferGraphics);
	}


	/**
	 * Draws the points shown when enemies are destroyed.
	 * AUTHORED BY: VFX TEAM (Effection)
	 * Any further inquiries please contact us.
	 *
	 * @param screen Screen to draw on.
	 * @param effect Points effect to draw.
	 */
	public void drawPointsEffect(final Screen screen,
								 final PointsEffect effect) {
		if (effect != null)
			effect.draw(backBufferGraphics, screen.getWidth(), fontRegular);
	}

	/**
	 * Draws the animated in-game coin and diamond balances (Team ECE -
	 * KAN-10). The shop and Cash Out screens keep using drawCoinBalance /
	 * drawDiamondBalance.
	 *
	 * @param screen Screen to draw on.
	 * @param hud    Balance HUD state, updated by the game screen.
	 */
	public void drawCurrencyHud(final Screen screen, final CurrencyHud hud) {
		if (hud != null)
			hud.draw(backBufferGraphics, screen.getWidth(), fontRegular,
					System.currentTimeMillis());
	}

	/**
	 * Draws the run timer and the kill counter in the bottom-left corner
	 * (Requirement 8 - Gameplay HUD, KAN-37).
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param playMillis
	 *            Play time of the run, in ms.
	 * @param kills
	 *            Enemies destroyed during the run.
	 * @param killFlash
	 *            True to flash the kill counter after a kill.
	 */
	public void drawRunStats(final Screen screen, final long playMillis,
			final int kills, final boolean killFlash) {
		Font font = smallFont();
		backBufferGraphics.setFont(font);
		FontMetrics metrics = backBufferGraphics.getFontMetrics(font);
		int y = screen.getHeight() - HudLayout.RUN_STATS_BOTTOM_MARGIN;
		int x = HudLayout.RUN_STATS_X;

		String timeLabel = "TIME ";
		String timeValue = RunStats.format(playMillis);
		backBufferGraphics.setColor(Color.GRAY);
		backBufferGraphics.drawString(timeLabel, x, y);
		x += metrics.stringWidth(timeLabel);
		backBufferGraphics.setColor(Color.WHITE);
		backBufferGraphics.drawString(timeValue, x, y);
		x += metrics.stringWidth(timeValue) + HudLayout.RUN_STATS_GAP;

		String killLabel = "KILLS ";
		backBufferGraphics.setColor(Color.GRAY);
		backBufferGraphics.drawString(killLabel, x, y);
		x += metrics.stringWidth(killLabel);
		backBufferGraphics.setColor(killFlash ? Color.YELLOW : Color.WHITE);
		backBufferGraphics.drawString(Integer.toString(kills), x, y);
	}

	/**
	 * Draws the "+N" pickup popups flying to the currency HUD
	 * (Requirement 8 - Gameplay HUD, KAN-39).
	 *
	 * @param popups
	 *            Popups to draw.
	 * @param now
	 *            Current time in ms.
	 */
	public void drawPickupPopups(final PickupPopups popups, final long now) {
		if (popups == null)
			return;
		java.util.List<PickupPopups.Popup> active = popups.getActive(now);
		if (active.isEmpty())
			return;
		Graphics2D g2d = (Graphics2D) backBufferGraphics;
		java.awt.Composite oldComposite = g2d.getComposite();
		float baseAlpha = oldComposite instanceof AlphaComposite
				? ((AlphaComposite) oldComposite).getAlpha() : 1f;
		Font font = smallFont();
		g2d.setFont(font);
		FontMetrics metrics = g2d.getFontMetrics(font);
		for (PickupPopups.Popup popup : active) {
			float alpha = popup.getAlpha(now) * baseAlpha;
			if (alpha <= 0f)
				continue;
			g2d.setComposite(AlphaComposite.getInstance(
					AlphaComposite.SRC_OVER, alpha));
			int x = popup.getX(now) - metrics.stringWidth(popup.getText()) / 2;
			int y = popup.getY(now);
			g2d.setColor(Color.BLACK);
			g2d.drawString(popup.getText(), x + 1, y + 1);
			g2d.setColor(popup.getColor());
			g2d.drawString(popup.getText(), x, y);
		}
		g2d.setComposite(oldComposite);
	}

	/**
	 * Draws the Warp In effect while the ship beams in.
	 * AUTHORED BY: VFX TEAM (Effection)
	 *
	 * @param warpIn Warp In effect, may be null.
	 * @param ship   Player ship.
	 * @param color  Ship colour this frame.
	 * @param topY   Top of the play area.
	 */
	public void drawWarpIn(final WarpIn warpIn, final Ship ship,
			final Color color, final int topY) {
		if (warpIn != null)
			warpIn.draw((Graphics2D) backBufferGraphics,
					spriteMap.get(ship.getIdleSprite()), ship,
					color, topY);
	}

	/**
	 * Draws the looping Warp In preview for the shop.
	 * AUTHORED BY: VFX TEAM (Effection)
	 *
	 * @param shipSprite Sprite of the selected ship.
	 * @param color      Colour of the selected skin.
	 * @param centerX    Centre of the preview.
	 * @param top        Top of the preview.
	 */
	public void drawWarpInPreview(final SpriteType shipSprite,
			final Color color, final int centerX, final int top) {
		WarpIn.drawPreview((Graphics2D) backBufferGraphics,
				spriteMap.get(shipSprite), color, centerX, top, 50);
	}

	/** Invaders drawn as the Dominion fleet (Team ECE - KAN-80). */
	private boolean operaFleet;
	/** Space Opera laser colours, null outside that mode (KAN-55). */
	private Color playerLaserColor;
	/** See {@link #playerLaserColor}. */
	private Color enemyLaserColor;
	/** Name above the boss bar, null for "BOSS" (KAN-55). */
	private String bossName;

	/** Point size of the small text used in the shop and Customize panels. */
	private static final float SMALL_FONT_SIZE = 8f;
	/** Small version of the regular game font, made on first use. */
	private static Font fontSmall;

	/**
	 * @return Small version of the regular game font.
	 */
	private static Font smallFont() {
		if (fontSmall == null
				|| !fontSmall.getFamily().equals(fontRegular.getFamily()))
			fontSmall = fontRegular.deriveFont(SMALL_FONT_SIZE);
		return fontSmall;
	}

	/**
	 * Draws a filled rectangle, e.g. a highlighted tab or row.
	 *
	 * @param positionX Horizontal position of the left edge.
	 * @param positionY Vertical position of the top edge.
	 * @param width     Width of the box.
	 * @param height    Height of the box.
	 * @param color     Fill colour.
	 */
	public void fillBox(final int positionX, final int positionY,
						final int width, final int height, final Color color) {
		backBufferGraphics.setColor(color);
		backBufferGraphics.fillRect(positionX, positionY, width, height);
	}

	/**
	 * Measures text in the regular font, for centring and right-aligning.
	 *
	 * @param string Text to measure.
	 * @return Width in pixels; an estimate before the first frame is drawn.
	 */
	public int getRegularStringWidth(final String string) {
		if (fontRegularMetrics == null)
			return string.length() * 10;
		return fontRegularMetrics.stringWidth(string);
	}

	/**
	 * Draws small text at an exact position, left aligned.
	 *
	 * @param string    Text to draw.
	 * @param positionX Horizontal position of the left edge.
	 * @param positionY Vertical position of the baseline.
	 * @param color     Colour of the text.
	 */
	public void drawSmallString(final String string, final int positionX,
								final int positionY, final Color color) {
		backBufferGraphics.setFont(smallFont());
		backBufferGraphics.setColor(color);
		backBufferGraphics.drawString(string, positionX, positionY);
	}

	/**
	 * Measures text in the small font.
	 *
	 * @param string Text to measure.
	 * @return Width in pixels; an estimate before the first frame is drawn.
	 */
	public int getSmallStringWidth(final String string) {
		if (backBufferGraphics == null)
			return string.length() * 7;
		return backBufferGraphics.getFontMetrics(smallFont())
				.stringWidth(string);
	}

	/**
	 * @return Distance between two lines of small text, in pixels.
	 */
	public int getSmallLineHeight() {
		if (backBufferGraphics == null)
			return 12;
		return backBufferGraphics.getFontMetrics(smallFont()).getHeight()
				+ 2;
	}

	/**
	 * Draws a coin or diamond icon in the same colours as the balance HUD.
	 *
	 * @param positionX Horizontal position of the left edge.
	 * @param baseline  Baseline of the text the icon sits next to.
	 * @param diamond   true for a diamond, false for a coin.
	 * @param size      Icon size in pixels.
	 */
	public void drawCurrencyIcon(final int positionX, final int baseline,
								 final boolean diamond, final int size) {
		int top = baseline - size + 1;
		if (diamond) {
			int[] xPoints = { positionX + size / 2, positionX + size,
					positionX + size / 2, positionX };
			int[] yPoints = { top, top + size / 2, top + size,
					top + size / 2 };
			backBufferGraphics.setColor(Color.CYAN);
			backBufferGraphics.fillPolygon(xPoints, yPoints, 4);
		} else {
			backBufferGraphics.setColor(Color.YELLOW);
			backBufferGraphics.fillOval(positionX, top, size, size);
		}
	}

	/**
	 * Draws a sprite with square pixels of any size, for big previews.
	 *
	 * @param spriteType Sprite to draw.
	 * @param positionX  Horizontal position of the left edge.
	 * @param positionY  Vertical position of the top edge.
	 * @param pixelSize  Size of one sprite pixel on screen (2 = in game).
	 * @param color      Colour of the filled pixels.
	 */
	public void drawSpriteScaled(final SpriteType spriteType,
								 final int positionX, final int positionY, final int pixelSize,
								 final Color color) {
		boolean[][] image = spriteMap.get(spriteType);
		if (image == null)
			return;
		backBufferGraphics.setColor(color);
		for (int i = 0; i < image.length; i++)
			for (int j = 0; j < image[i].length; j++)
				if (image[i][j])
					backBufferGraphics.fillRect(positionX + i * pixelSize,
							positionY + j * pixelSize, pixelSize, pixelSize);
	}

	/**
	 * @param spriteType Sprite to measure.
	 * @return Sprite width and height in sprite pixels, {0, 0} if unknown.
	 */
	public int[] getSpriteSize(final SpriteType spriteType) {
		boolean[][] image = spriteMap == null ? null
				: spriteMap.get(spriteType);
		if (image == null || image.length == 0)
			return new int[] { 0, 0 };
		return new int[] { image.length, image[0].length };
	}


	/**
	 * Draws the wave progress in the middle of the item HUD row
	 * (Requirement 8 - Gameplay HUD, KAN-29): "ENEMIES 12/40" with a thin
	 * bar that fills as the wave is destroyed.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param remaining
	 *            Enemies still alive.
	 * @param total
	 *            Enemies in the wave.
	 * @param progress
	 *            Share of the wave destroyed, from 0 to 1.
	 */
	public void drawWaveProgress(final Screen screen, final int remaining,
			final int total, final float progress) {
		drawWaveProgress(screen, remaining, total, progress, 0);
	}

	/**
	 * Same as {@link #drawWaveProgress(Screen, int, int, float)}, kept to
	 * the right of the item slots when an equipped item adds slots and they
	 * would reach the centre (KAN-34).
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param remaining
	 *            Enemies still alive.
	 * @param total
	 *            Enemies in the wave.
	 * @param progress
	 *            Share of the wave destroyed, from 0 to 1.
	 * @param minLeft
	 *            Left X the counter must not go past (0 for none).
	 */
	public void drawWaveProgress(final Screen screen, final int remaining,
			final int total, final float progress, final int minLeft) {
		if (total <= 0)
			return;
		String text = "ENEMIES " + remaining + "/" + total;
		int halfWidth = Math.max(getSmallStringWidth(text),
				HudLayout.WAVE_BAR_WIDTH) / 2;
		int centerX = Math.max(screen.getWidth() / 2, minLeft + halfWidth);
		drawSmallString(text, centerX - getSmallStringWidth(text) / 2,
				HudLayout.WAVE_TEXT_Y, Color.WHITE);

		int barX = centerX - HudLayout.WAVE_BAR_WIDTH / 2;
		int barY = HudLayout.WAVE_TEXT_Y + 3;
		backBufferGraphics.setColor(new Color(60, 60, 60));
		backBufferGraphics.fillRect(barX, barY, HudLayout.WAVE_BAR_WIDTH, 2);
		backBufferGraphics.setColor(remaining <= total / 5 ? Color.YELLOW
				: Color.GREEN);
		backBufferGraphics.fillRect(barX, barY, Math.round(HudLayout.WAVE_BAR_WIDTH
				* Math.max(0f, Math.min(1f, progress))), 2);
	}

	/**
	 * Draws the end-of-stage banner (Requirement 8 - Gameplay HUD,
	 * KAN-30): "STAGE X CLEAR" slides in from the left with the points
	 * earned during the stage, then "NEXT: STAGE Y" (or "ALL STAGES
	 * CLEAR" after the last one) appears.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param level
	 *            Stage just cleared.
	 * @param lastLevel
	 *            True if it was the last stage.
	 * @param stagePoints
	 *            Points earned during the stage.
	 * @param slide
	 *            How far the banner has slid in, from 0 to 1.
	 * @param showNext
	 *            True to show the "NEXT" line.
	 */
	public void drawStageClear(final Screen screen, final int level,
			final boolean lastLevel, final int stagePoints, final float slide,
			final boolean showNext) {
		int bandHeight = screen.getHeight() / 5;
		int bandY = screen.getHeight() / 2 - bandHeight / 2;
		int offset = Math.round((1f - slide) * -screen.getWidth());

		backBufferGraphics.setColor(Color.BLACK);
		backBufferGraphics.fillRect(offset, bandY, screen.getWidth(),
				bandHeight);
		backBufferGraphics.setColor(Color.GREEN);
		backBufferGraphics.drawLine(offset, bandY, offset + screen.getWidth(),
				bandY);
		backBufferGraphics.drawLine(offset, bandY + bandHeight,
				offset + screen.getWidth(), bandY + bandHeight);

		String title = "STAGE " + level + " CLEAR";
		backBufferGraphics.setFont(fontBig);
		backBufferGraphics.setColor(Color.GREEN);
		backBufferGraphics.drawString(title, offset + (screen.getWidth()
				- fontBigMetrics.stringWidth(title)) / 2, bandY + 34);

		String points = "+" + stagePoints + " PTS";
		backBufferGraphics.setFont(fontRegular);
		backBufferGraphics.setColor(Color.YELLOW);
		backBufferGraphics.drawString(points, offset + (screen.getWidth()
				- fontRegularMetrics.stringWidth(points)) / 2, bandY + 56);

		if (showNext) {
			String next = lastLevel ? "ALL STAGES CLEAR!"
					: "NEXT: STAGE " + (level + 1);
			backBufferGraphics.setColor(Color.WHITE);
			backBufferGraphics.drawString(next, offset + (screen.getWidth()
					- fontRegularMetrics.stringWidth(next)) / 2,
					bandY + 76);
		}
	}

	/**
	 * Draws the boss warning above the level countdown (Requirement 8 -
	 * Gameplay HUD, KAN-31): a blinking "WARNING" between two red striped
	 * bars, and "BOSS INCOMING" under it.
	 *
	 * @param screen
	 *            Screen to draw on.
	 * @param blinkOn
	 *            True on the "on" frames of the blink.
	 */
	public void drawBossWarning(final Screen screen, final boolean blinkOn) {
		int countdownTop = screen.getHeight() / 2 - screen.getHeight() / 12;
		int bottom = countdownTop - 14;
		int top = bottom - 64;
		Color red = new Color(220, 30, 30);

		backBufferGraphics.setColor(Color.BLACK);
		backBufferGraphics.fillRect(0, top, screen.getWidth(), bottom - top);
		for (int y : new int[] { top, bottom - 6 }) {
			for (int x = -6; x < screen.getWidth(); x += 16) {
				backBufferGraphics.setColor(red);
				backBufferGraphics.fillPolygon(new int[] { x, x + 8, x + 14,
						x + 6 }, new int[] { y + 6, y + 6, y, y }, 4);
			}
		}

		if (blinkOn) {
			backBufferGraphics.setColor(red);
			drawCenteredBigString(screen, "WARNING", top + 36);
		}
		backBufferGraphics.setColor(Color.WHITE);
		drawCenteredRegularString(screen, "BOSS INCOMING", top + 52);
	}
}
