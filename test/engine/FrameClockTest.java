package engine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Fixed-schedule game loop (KAN-74). */
public class FrameClockTest {

	private static final long MS = 1_000_000L;

	@Test
	public void waitsForTheRestOfTheFrame() {
		FrameClock clock = new FrameClock(60, 0);
		assertEquals(16 * MS, clock.getPeriod());
		// The first frame took 4 ms.
		clock.tick(4 * MS);
		assertEquals(clock.getPeriod() - 4 * MS, clock.waitTime(4 * MS));
	}

	@Test
	public void lateFramesAreCaughtUp() {
		FrameClock clock = new FrameClock(60, 0);
		long period = clock.getPeriod();
		// A frame that takes 40 ms: the next two are due at once.
		long now = 40 * MS;
		clock.tick(now);
		assertEquals(0, clock.waitTime(now));
		clock.tick(now);
		assertEquals(0, clock.waitTime(now));
		clock.tick(now);
		assertEquals(3 * period - now, clock.waitTime(now));
	}

	@Test
	public void coarseSleepKeepsTheAverageRate() {
		// Sleeps that last 15.6 ms more than asked, like on Windows.
		FrameClock clock = new FrameClock(60, 0);
		long now = 0;
		int frames = 0;
		while (now < 1000 * MS) {
			now += MS; // the frame itself
			frames++;
			clock.tick(now);
			long wait = clock.waitTime(now);
			if (wait > 0)
				now += Math.max(wait, 15_600_000L);
		}
		assertTrue("frames: " + frames, frames >= 60 && frames <= 64);
	}

	@Test
	public void longStallStartsAgainFromNow() {
		FrameClock clock = new FrameClock(60, 0);
		long now = 2000 * MS;
		clock.tick(now);
		assertEquals(clock.getPeriod(), clock.waitTime(now));
	}
}
