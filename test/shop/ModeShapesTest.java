package shop;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

import engine.GameMode;
import entity.Ship.ShipType;

/**
 * Tests for the ship looks earned in each mode (Team ECE - KAN-81).
 */
public class ModeShapesTest {

	@Test
	public void eachModeHasThreeLooksWithRisingGoals() {
		Map<GameMode, Integer> count = new EnumMap<GameMode, Integer>(
				GameMode.class);
		Map<GameMode, Integer> last = new EnumMap<GameMode, Integer>(
				GameMode.class);
		for (ShapeSkin shape : ShapeSkin.values()) {
			if (!shape.isModeReward())
				continue;
			GameMode mode = shape.getGoal().getMode();
			Integer previous = last.get(mode);
			assertTrue(shape.name(), previous == null
					|| shape.getGoal().getTarget() > previous);
			last.put(mode, shape.getGoal().getTarget());
			count.put(mode, count.containsKey(mode) ? count.get(mode) + 1 : 1);
		}
		assertEquals(Integer.valueOf(3), count.get(GameMode.CLASSIC));
		assertEquals(Integer.valueOf(3), count.get(GameMode.SPACE_OPERA));
		assertEquals(Integer.valueOf(3), count.get(GameMode.SURVIVAL));
		assertEquals(Integer.valueOf(3), count.get(GameMode.DAILY));
	}

	@Test
	public void modeLooksAreForTheStandardShipAndNotSold() {
		for (ShapeSkin shape : ShapeSkin.values())
			if (shape.isModeReward()) {
				assertEquals(ShipType.STANDARD, shape.getShipType());
				assertNull(shape.name(), ShopCatalog.findByRef(
						ShopCategory.SHAPE, shape.name()));
			}
		List<ShapeSkin> standard = ShapeSkin.forShip(ShipType.STANDARD);
		assertEquals(12, standard.size());
	}

	@Test
	public void boughtLooksAreStillSold() {
		assertTrue(ShopCatalog.findByRef(ShopCategory.SHAPE,
				ShapeSkin.FAST_ATTACK_ARROW.name()) != null);
	}
}
