package engine;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Tests for the display modes (Team ECE - KAN-76).
 */
public class DisplayModeTest {

	@Test
	public void stepStopsAtBothEnds() {
		assertEquals(DisplayMode.WINDOW, DisplayMode.WINDOW.step(-1));
		assertEquals(DisplayMode.LARGE, DisplayMode.WINDOW.step(1));
		assertEquals(DisplayMode.FULLSCREEN, DisplayMode.LARGE.step(1));
		assertEquals(DisplayMode.FULLSCREEN,
				DisplayMode.FULLSCREEN.step(1));
	}

	@Test
	public void f11GoesToFullscreenAndBackToWindow() {
		assertEquals(DisplayMode.FULLSCREEN,
				DisplayMode.WINDOW.toggleFullscreen());
		assertEquals(DisplayMode.FULLSCREEN,
				DisplayMode.LARGE.toggleFullscreen());
		assertEquals(DisplayMode.WINDOW,
				DisplayMode.FULLSCREEN.toggleFullscreen());
	}

	@Test
	public void savedNameIsReadBack() {
		assertEquals(DisplayMode.LARGE, DisplayMode.fromName(" large "));
		assertEquals(DisplayMode.WINDOW, DisplayMode.fromName("bogus"));
		assertEquals(DisplayMode.WINDOW, DisplayMode.fromName(null));
	}

	@Test
	public void labelsAreShownInSettings() {
		assertEquals("Fullscreen", DisplayMode.FULLSCREEN.getLabel());
	}
}
