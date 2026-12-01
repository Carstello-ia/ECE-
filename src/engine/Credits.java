package engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Text of the credits screen and how fast it scrolls (Team ECE - KAN-78).
 * Every team of the course and what it brought to the game, kept in one
 * place so the screen only has to draw it.
 */
public final class Credits {

	/** Kind of line, which sets its font and color. */
	public enum Kind {
		/** Game title, big green text. */
		TITLE,
		/** Section heading, green. */
		HEADING,
		/** Normal line, white. */
		LINE,
		/** Empty line between sections. */
		GAP
	}

	/** One line of the credits. */
	public static final class Line {
		/** How the line is drawn. */
		private final Kind kind;
		/** Text, empty for a gap. */
		private final String text;

		/**
		 * @param kind
		 *            How the line is drawn.
		 * @param text
		 *            Text of the line.
		 */
		Line(final Kind kind, final String text) {
			this.kind = kind;
			this.text = text;
		}

		/** @return How the line is drawn. */
		public Kind getKind() {
			return this.kind;
		}

		/** @return Text of the line. */
		public String getText() {
			return this.text;
		}
	}

	/** Course teams and their part of the game. */
	public static final String[][] TEAMS = {
			{ "A1", "Player ships" },
			{ "Team CS", "Item system" },
			{ "GoG", "Currency and shop" },
			{ "Effection", "Visual effects" },
			{ "HanyangSpace", "Sound effects" },
			{ "KFC", "Levels and bosses" },
			{ "Mantis", "Records and achievements" },
			{ "Hello World", "Main menu" },
			{ "ECE", "Gameplay HUD and game modes" } };

	/** Members of Team ECE. */
	public static final String[] ECE_MEMBERS = { "Robin Senechal",
			"Maxence Morcillo", "Thomas Duval", "Thomas Favre",
			"Hugo Fedoroff", "Roch Le Pere De Graveron", "Eliott Siquier",
			"Ghali Benharbit" };

	/** Course staff. */
	public static final String[] INSTRUCTORS = { "Scott Uk-Jin Lee",
			"Seungho Kim" };

	/** Distance between two lines, in pixels. */
	public static final int LINE_SPACING = 24;
	/** Normal scrolling speed, in pixels per second. */
	public static final double SPEED = 30;
	/** Speed multiplier while space is held. */
	public static final double FAST_FACTOR = 5;

	private Credits() {
	}

	/**
	 * @return Every line of the credits, top to bottom.
	 */
	public static List<Line> lines() {
		List<Line> lines = new ArrayList<Line>();
		lines.add(new Line(Kind.TITLE, "INVADERS"));
		lines.add(new Line(Kind.LINE, "Space Invaders IC-PBL"));
		lines.add(new Line(Kind.LINE, "CSE2024 Software Development"));
		lines.add(new Line(Kind.LINE, "Practices"));
		lines.add(new Line(Kind.GAP, ""));
		lines.add(new Line(Kind.HEADING, "Course teams"));
		for (String[] team : TEAMS)
			lines.add(new Line(Kind.LINE, team[0] + " - " + team[1]));
		lines.add(new Line(Kind.GAP, ""));
		lines.add(new Line(Kind.HEADING, "Team ECE"));
		for (String member : ECE_MEMBERS)
			lines.add(new Line(Kind.LINE, member));
		lines.add(new Line(Kind.GAP, ""));
		lines.add(new Line(Kind.HEADING, "Instructors"));
		for (String instructor : INSTRUCTORS)
			lines.add(new Line(Kind.LINE, instructor));
		lines.add(new Line(Kind.GAP, ""));
		lines.add(new Line(Kind.HEADING, "Thanks for playing!"));
		return Collections.unmodifiableList(lines);
	}

	/**
	 * @return Height of all the lines, in pixels.
	 */
	public static int contentHeight() {
		return lines().size() * LINE_SPACING;
	}

	/**
	 * Moves the credits up.
	 *
	 * @param offset
	 *            Current offset, in pixels.
	 * @param elapsedMs
	 *            Time since the last frame.
	 * @param fast
	 *            True while space is held.
	 * @return New offset.
	 */
	public static double scroll(final double offset, final long elapsedMs,
			final boolean fast) {
		double speed = fast ? SPEED * FAST_FACTOR : SPEED;
		return offset + speed * Math.max(0, elapsedMs) / 1000.0;
	}

	/**
	 * @param offset
	 *            Current offset, in pixels.
	 * @param viewHeight
	 *            Height of the screen.
	 * @return True once the last line has left the top of the screen.
	 */
	public static boolean isOver(final double offset, final int viewHeight) {
		return offset > viewHeight + contentHeight();
	}
}
