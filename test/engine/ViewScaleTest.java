package engine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Tests for the picture placement in a large window or fullscreen
 * (Team ECE - KAN-76).
 */
public class ViewScaleTest {

	@Test
	public void identityKeepsPositions() {
		ViewScale view = ViewScale.identity(448, 520);
		assertTrue(view.isIdentity());
		assertEquals(100, view.toLogicalX(100));
		assertEquals(300, view.toLogicalY(300));
	}

	@Test
	public void fullHdScreenGetsBarsOnTheSides() {
		ViewScale view = ViewScale.fit(448, 520, 1920, 1080);
		assertFalse(view.isIdentity());
		assertEquals(1080, view.getHeight());
		assertEquals(930, view.getWidth());
		assertEquals(495, view.getX());
		assertEquals(0, view.getY());
	}

	@Test
	public void wideAreaKeepsShape() {
		ViewScale view = ViewScale.fit(448, 520, 896, 2000);
		assertEquals(896, view.getWidth());
		assertEquals(1040, view.getHeight());
		assertEquals(0, view.getX());
		assertEquals(480, view.getY());
	}

	@Test
	public void mouseIsConvertedBackToGamePositions() {
		ViewScale view = ViewScale.fit(448, 520, 896, 1040);
		assertEquals(0, view.toLogicalX(0));
		assertEquals(224, view.toLogicalX(448));
		assertEquals(260, view.toLogicalY(520));
		assertEquals(447, view.toLogicalX(895));
	}

	@Test
	public void mouseInTheBarIsOutsideTheGame() {
		ViewScale view = ViewScale.fit(448, 520, 1920, 1080);
		assertTrue(view.toLogicalX(10) < 0);
		assertTrue(view.toLogicalX(1910) >= 448);
	}

	@Test
	public void emptyAreaFallsBackToIdentity() {
		assertTrue(ViewScale.fit(448, 520, 0, 0).isIdentity());
	}
}
