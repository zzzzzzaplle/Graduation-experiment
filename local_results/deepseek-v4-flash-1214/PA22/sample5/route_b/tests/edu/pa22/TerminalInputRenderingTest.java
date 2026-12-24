package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Scanner;
import java.util.Stack;

import org.junit.jupiter.api.Test;

public class TerminalInputRenderingTest
{
  private static final String LS = System.lineSeparator();

  private static Position pos(int x, int y)
  {
    Position p = Pa22Factory.eINSTANCE.createPosition();
    p.setX(x);
    p.setY(y);
    return p;
  }

  private static TerminalInputEngine inputEngine(String script)
  {
    TerminalInputEngine input = Pa22Factory.eINSTANCE.createTerminalInputEngine();
    input.setTerminalScanner(new Scanner(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8))));
    return input;
  }

  private static void assertMove(Action action, Class<?> expectedType, int expectedInitiator)
  {
    assertTrue(expectedType.isInstance(action), "Expected " + expectedType.getSimpleName() + " but was " + action);
    assertEquals(expectedInitiator, action.getInitiator());
  }

  @Test
  public void fetchActionTranslatesAllCommandsCaseInsensitively()
  {
    TerminalInputEngine input = inputEngine("w A s D r K h J l U exit EXIT foo");

    assertMove(input.fetchAction(), Up.class, 0);
    assertMove(input.fetchAction(), Left.class, 0);
    assertMove(input.fetchAction(), Down.class, 0);
    assertMove(input.fetchAction(), Right.class, 0);
    assertMove(input.fetchAction(), Undo.class, 0);
    assertMove(input.fetchAction(), Up.class, 1);
    assertMove(input.fetchAction(), Left.class, 1);
    assertMove(input.fetchAction(), Down.class, 1);
    assertMove(input.fetchAction(), Right.class, 1);
    assertMove(input.fetchAction(), Undo.class, 1);

    Action exitLower = input.fetchAction();
    assertTrue(exitLower instanceof Exit);
    assertEquals(-1, exitLower.getInitiator());

    Action exitUpper = input.fetchAction();
    assertTrue(exitUpper instanceof Exit);
    assertEquals(-1, exitUpper.getInitiator());

    Action invalid = input.fetchAction();
    assertTrue(invalid instanceof InvalidInput);
    assertEquals(-1, invalid.getInitiator());
    String message = ((InvalidInput) invalid).getMessage();
    assertNotNull(message);
    assertFalse(message.isEmpty());
    assertFalse(input.getTerminalScanner().hasNext());
  }

  @Test
  public void fetchActionConsumesExactlyOneToken()
  {
    TerminalInputEngine input = inputEngine("w remainder");
    Action action = input.fetchAction();
    assertMove(action, Up.class, 0);
    assertTrue(input.getTerminalScanner().hasNext());
    assertEquals("remainder", input.getTerminalScanner().next());
  }

  @Test
  public void renderWritesBoardWithAllSymbolsIncludingNullAsSpace()
  {
    GameMap map = Pa22Factory.eINSTANCE.createGameMap();
    map.setMaxWidth(5);
    map.setMaxHeight(3);
    map.setUndoLimit(1);

    HashMap<Position, Entity> entities = new HashMap<>();
    for (int x = 0; x < 5; x++)
    {
      entities.put(pos(x, 0), Pa22Factory.eINSTANCE.createWall());
    }
    entities.put(pos(0, 1), Pa22Factory.eINSTANCE.createWall());
    Player player = Pa22Factory.eINSTANCE.createPlayer();
    player.setId(0);
    entities.put(pos(1, 1), player);
    entities.put(pos(2, 1), Pa22Factory.eINSTANCE.createEmpty());
    Box box = Pa22Factory.eINSTANCE.createBox();
    box.setPlayerId(0);
    entities.put(pos(3, 1), box);
    entities.put(pos(4, 1), Pa22Factory.eINSTANCE.createEmpty());

    entities.put(pos(0, 2), Pa22Factory.eINSTANCE.createWall());
    entities.put(pos(1, 2), Pa22Factory.eINSTANCE.createWall());
    // (2,2) is intentionally absent (null) and must render as a space
    entities.put(pos(3, 2), Pa22Factory.eINSTANCE.createWall());
    entities.put(pos(4, 2), Pa22Factory.eINSTANCE.createWall());

    map.setMap(entities);
    map.getDestinations().add(pos(2, 1));
    map.getDestinations().add(pos(3, 1));

    GameState state = Pa22Factory.eINSTANCE.createGameState();
    state.setUndoQuota(1);
    state.setBoardWidth(5);
    state.setBoardHeight(3);
    state.getDestinations().addAll(map.getDestinations());
    state.setEntities(new HashMap<>(map.getMap()));
    state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
    state.setHistory(new Stack<>());

    ByteArrayOutputStream out = new ByteArrayOutputStream();
    TerminalRenderingEngine engine = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
    engine.setOutputStream(new PrintStream(out, true, StandardCharsets.UTF_8));

    engine.render(state);

    String expected = "#####" + LS + "#A@a." + LS + "## ##" + LS;
    assertEquals(expected, out.toString(StandardCharsets.UTF_8));
  }

  @Test
  public void messagePrintsContentFollowedByNewline()
  {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    TerminalRenderingEngine engine = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
    engine.setOutputStream(new PrintStream(out, true, StandardCharsets.UTF_8));

    engine.message("hello");

    assertEquals("hello" + LS, out.toString(StandardCharsets.UTF_8));
  }
}
