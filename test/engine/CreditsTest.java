package engine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.List;

import org.junit.Test;

/**
 * Tests for the credits text and scrolling (Team ECE - KAN-78).
 */
public class CreditsTest {

	/**
	 * Counts the lines that contain a text.
	 *
	 * @param text
	 *            Text to look for.
	 * @return Number of lines.
	 */
	private static int linesWith(final String text) {
		int count = 0;
		for (Credits.Line line : Credits.lines())
			if (line.getText().contains(text))
				count++;
		return count;
	}

	@Test
	public void startsWithTheTitleAndEndsWithThanks() {
		List<Credits.Line> lines = Credits.lines();
		assertEquals(Credits.Kind.TITLE, lines.get(0).getKind());
		assertEquals("Thanks for playing!",
				lines.get(lines.size() - 1).getText());
	}

	@Test
	public void everyTeamIsCreditedOnce() {
		assertEquals(9, Credits.TEAMS.length);
		for (String[] team : Credits.TEAMS)
			assertEquals(team[0], 1, linesWith(team[0] + " - "));
	}

	@Test
	public void everyTeamPageInTheRepositoryIsCredited() {
		String[][] pages = { { "A1.md", "A1" }, { "team-cs.md", "Team CS" },
				{ "GoG.md", "GoG" }, { "Effection.md", "Effection" },
				{ "HanyangSpace.md", "HanyangSpace" }, { "KFC.md", "KFC" },
				{ "Mantis.md", "Mantis" }, { "HelloWorld.md", "Hello World" },
				{ "teamsECE.md", "ECE" } };
		for (String[] page : pages) {
			File file = new File("teams", page[0]);
			if (file.exists())
				assertEquals(page[1], 1, linesWith(page[1] + " - "));
		}
	}

	@Test
	public void allEceMembersAreListed() {
		assertEquals(8, Credits.ECE_MEMBERS.length);
		for (String member : Credits.ECE_MEMBERS)
			assertEquals(member, 1, linesWith(member));
	}

	@Test
	public void spaceScrollsFaster() {
		double normal = Credits.scroll(0, 1000, false);
		double fast = Credits.scroll(0, 1000, true);
		assertEquals(Credits.SPEED, normal, 0.001);
		assertEquals(Credits.SPEED * Credits.FAST_FACTOR, fast, 0.001);
		assertEquals(10, Credits.scroll(10, -50, false), 0.001);
	}

	@Test
	public void endsOnceTheLastLineIsGone() {
		int height = 500;
		assertFalse(Credits.isOver(0, height));
		assertFalse(Credits.isOver(height + Credits.contentHeight(), height));
		assertTrue(Credits.isOver(height + Credits.contentHeight() + 1,
				height));
	}

	@Test
	public void fullRollTakesAboutHalfAMinute() {
		double seconds = (520 + Credits.contentHeight()) / Credits.SPEED;
		assertTrue(seconds > 20 && seconds < 60);
	}
}
