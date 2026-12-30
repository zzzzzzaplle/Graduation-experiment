package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Scanner;
import java.util.Stack;

import org.junit.jupiter.api.Test;

class TerminalIoTest
{
  private static Position pos(final int x, final int y)
  {
    final Position p = Pa22Factory.eINSTANCE.createPosition();
    p.setX(x);
    p.setY(y);
    return p;
  }

  private static GameState stateFrom(final String mapText)
  {
    final GameMap map = Pa22Factory.eINSTANCE.createPA22Helper().parseGameMap(mapText);
    final GameState state = Pa22Factory.eINSTANCE.createGameState();
    state.setUndoQuota(map.getUndoLimit());
    state.setBoardWidth(map.getMaxWidth());
    state.setBoardHeight(map.getMaxHeight());
    state.getDestinations().addAll(map.getDestinations());
    state.setEntities(new HashMap<Position, Entity>(map.getMap()));
    state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
    state.setHistory(new Stack<GameStateTransition>());
    return state;
  }

  private static TerminalInputEngine inputFor(final String script)
  {
    final TerminalInputEngine engine = Pa22Factory.eINSTANCE.createTerminalInputEngine();
    engine.setTerminalScanner(new Scanner(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8))));
    return engine;
  }

  @Test
  void fetchActionMapsAllCommandsCaseInsensitively()
  {
    final TerminalInputEngine input = inputFor("W\nA\nS\nD\nK\nH\nJ\nL\nr\nU\nExIt\nq\n");

    final Action w = input.fetchAction();
    assertTrue(w instanceof Up);
    assertEquals(0, w.getInitiator());

    final Action a = input.fetchAction();
    assertTrue(a instanceof Left);
    assertEquals(0, a.getInitiator());

    final Action s = input.fetchAction();
    assertTrue(s instanceof Down);
    assertEquals(0, s.getInitiator());

    final Action d = input.fetchAction();
    assertTrue(d instanceof Right);
    assertEquals(0, d.getInitiator());

    final Action k = input.fetchAction();
    assertTrue(k instanceof Up);
    assertEquals(1, k.getInitiator());

    final Action h = input.fetchAction();
    assertTrue(h instanceof Left);
    assertEquals(1, h.getInitiator());

    final Action j = input.fetchAction();
    assertTrue(j instanceof Down);
    assertEquals(1, j.getInitiator());

    final Action l = input.fetchAction();
    assertTrue(l instanceof Right);
    assertEquals(1, l.getInitiator());

    final Action r = input.fetchAction();
    assertTrue(r instanceof Undo);
    assertEquals(0, r.getInitiator());

    final Action u = input.fetchAction();
    assertTrue(u instanceof Undo);
    assertEquals(1, u.getInitiator());

    final Action exit = input.fetchAction();
    assertTrue(exit instanceof Exit);
    assertEquals(-1, exit.getInitiator());
    assertFalse(exit instanceof InvalidInput);

    final Action invalid = input.fetchAction();
    assertTrue(invalid instanceof InvalidInput);
    assertEquals(-1, invalid.getInitiator());
    assertEquals(StringResources.INVALID_INPUT_MESSAGE, ((InvalidInput) invalid).getMessage());
  }

  @Test
  void renderWritesExactRectangularBoardAndPreservesExistingContent()
  {
    final GameState state = stateFrom("0\n#####\n#A.a\n#@..#\n#####\n");
    final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    final PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
    out.print("HEADER" + System.lineSeparator());

    final TerminalRenderingEngine renderer = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
    renderer.setOutputStream(out);
    renderer.render(state);
    out.flush();

    final String lineSep = System.lineSeparator();
    final String expectedBoard = String.join(lineSep,
        "#####",
        "#A.a ",
        "#@..#",
        "#####") + lineSep;
    final String actual = bytes.toString(StandardCharsets.UTF_8);

    assertEquals("HEADER" + lineSep + expectedBoard, actual);

    final String boardPart = actual.substring(("HEADER" + lineSep).length());
    final String[] lines = boardPart.split("\\R", -1);
    assertEquals(5, lines.length);
    for (int i = 0; i < 4; i++)
    {
      assertEquals(5, lines[i].length(), "row " + i + " width");
    }
    assertEquals("", lines[4], "only one trailing newline");
  }

  @Test
  void renderReflectsEntityStateAfterMove()
  {
    final GameState state = stateFrom("0\n#####\n#A.a\n#@..#\n#####\n");
    state.move(pos(1, 1), pos(2, 1));

    final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    final PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
    final TerminalRenderingEngine renderer = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
    renderer.setOutputStream(out);
    renderer.render(state);
    out.flush();

    final String lineSep = System.lineSeparator();
    final String expected = String.join(lineSep,
        "#####",
        "#.Aa ",
        "#@..#",
        "#####") + lineSep;
    assertEquals(expected, bytes.toString(StandardCharsets.UTF_8));
  }
}
