package engine;

import static org.junit.Assert.assertEquals;

import java.awt.Color;

import org.junit.Test;

import engine.DrawManager.SpriteType;

/**
 * Tests for the Space Opera enemy fleet (Team ECE - KAN-80).
 */
public class OperaFleetTest {

	@Test
	public void everyInvaderHasADominionShip() {
		assertEquals(SpriteType.OperaLancer1,
				OperaFleet.themed(SpriteType.EnemyShipA1));
		assertEquals(SpriteType.OperaLancer2,
				OperaFleet.themed(SpriteType.EnemyShipA2));
		assertEquals(SpriteType.OperaWarden1,
				OperaFleet.themed(SpriteType.EnemyShipB1));
		assertEquals(SpriteType.OperaWarden2,
				OperaFleet.themed(SpriteType.EnemyShipB2));
		assertEquals(SpriteType.OperaSpire1,
				OperaFleet.themed(SpriteType.EnemyShipC1));
		assertEquals(SpriteType.OperaSpire2,
				OperaFleet.themed(SpriteType.EnemyShipC2));
	}

	@Test
	public void otherSpritesAreUnchanged() {
		assertEquals(SpriteType.Ship, OperaFleet.themed(SpriteType.Ship));
		assertEquals(SpriteType.MidBoss1,
				OperaFleet.themed(SpriteType.MidBoss1));
		assertEquals(SpriteType.EnemyShipSpecial,
				OperaFleet.themed(SpriteType.EnemyShipSpecial));
	}

	@Test
	public void eachRowGetsItsOwnColour() {
		assertEquals(OperaFleet.LANCER_COLOR,
				OperaFleet.recolor(SpriteType.EnemyShipA1, Color.WHITE));
		assertEquals(OperaFleet.WARDEN_COLOR,
				OperaFleet.recolor(SpriteType.EnemyShipB2, Color.WHITE));
		assertEquals(OperaFleet.SPIRE_COLOR,
				OperaFleet.recolor(SpriteType.EnemyShipC1, Color.WHITE));
	}

	@Test
	public void hitFlashSplittersAndWarningsKeepTheirColour() {
		assertEquals(Color.YELLOW,
				OperaFleet.recolor(SpriteType.EnemyShipA1, Color.YELLOW));
		assertEquals(Color.MAGENTA,
				OperaFleet.recolor(SpriteType.EnemyShipB1, Color.MAGENTA));
		assertEquals(Color.RED,
				OperaFleet.recolor(SpriteType.FinalBoss1, Color.RED));
	}

	@Test
	public void bossesTakeTheDominionColours() {
		assertEquals(OperaFleet.MID_BOSS_COLOR,
				OperaFleet.recolor(SpriteType.MidBoss2, Color.ORANGE));
		assertEquals(OperaFleet.FINAL_BOSS_COLOR,
				OperaFleet.recolor(SpriteType.FinalBoss1, Color.GRAY));
	}
}
