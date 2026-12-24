package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Scanner;
import java.util.Stack;

import org.junit.jupiter.api.Test;

public class TerminalGameRunTest
{
  private static final String LS = System.lineSeparator();
  private static final String EXIT_MAP = "3\n######\n#A.a@#\n######";
  private static final String WIN_MAP = "5\n#####\n#@aA#\n#####";
  private static final String PUSH_MAP = "10\n#######\n#..@..#\n#.aA..#\n#######";

  private static Position pos(int x, int y)
  {
    Position p = Pa22Factory.eINSTANCE.createPosition();
    p.setX(x);
    p.setY(y);
    return p;
  }

  private static GameState stateFrom(GameMap map)
  {
    GameState state = Pa22Factory.eINSTANCE.createGameState();
    state.setUndoQuota(map.getUndoLimit());
    state.setBoardWidth(map.getMaxWidth());
    state.setBoardHeight(map.getMaxHeight());
    state.getDestinations().addAll(map.getDestinations());
    state.setEntities(new HashMap<>(map.getMap()));
    state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
    state.setHistory(new Stack<>());
    return state;
  }

  private static final class RunFixture
  {
    TerminalSokobanGame game;
    Scanner scanner;
    ByteArrayOutputStream output;

    String outputText()
    {
      return output.toString(StandardCharsets.UTF_8);
    }
  }

  private static RunFixture createFixture(String mapText, String script, boolean exitAlready)
  {
    GameMap map = Pa22Factory.eINSTANCE.createPA22Helper().parseGameMap(mapText);
    GameState state = stateFrom(map);

    TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
    game.setState(state);
    if (exitAlready)
    {
      game.setIsExitSpecified(true);
    }

    TerminalInputEngine input = Pa22Factory.eINSTANCE.createTerminalInputEngine();
    Scanner scanner = new Scanner(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)));
    input.setTerminalScanner(scanner);
    game.setInputEngine(input);

    TerminalRenderingEngine rendering = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    rendering.setOutputStream(new PrintStream(output, true, StandardCharsets.UTF_8));
    game.setRenderingEngine(rendering);

    RunFixture fixture = new RunFixture();
    fixture.game = game;
    fixture.scanner = scanner;
    fixture.output = output;
    return fixture;
  }

  private static int countOccurrences(String text, String part)
  {
    int count = 0;
    int from = 0;
    while (true)
    {
      int index = text.indexOf(part, from);
      if (index < 0)
      {
        return count;
      }
      count++;
      from = index + part.length();
    }
  }

  private static String board(String... rows)
  {
    return String.join(LS, rows) + LS;
  }

  @Test
  public void alreadyStoppingGameRendersInitialBoardOnlyAndFetchesNoAction()
  {
    RunFixture fixture = createFixture(EXIT_MAP, "w\n", true);
    fixture.game.run();

    String initialBoard = board("######", "#A.a@#", "######");
    String output = fixture.outputText();
    assertTrue(output.contains(initialBoard));
    assertFalse(output.contains(StringResources.GAME_EXIT_MESSAGE));
    assertFalse(output.contains(StringResources.WIN_MESSAGE));
    assertTrue(fixture.scanner.hasNext());
    assertEquals("w", fixture.scanner.next());
  }

  @Test
  public void exitCommandPrintsExitFeedbackAndRendersBoardAgain()
  {
    RunFixture fixture = createFixture(EXIT_MAP, "exit\n", false);
    fixture.game.run();

    String initialBoard = board("######", "#A.a@#", "######");
    String output = fixture.outputText();

    assertTrue(fixture.game.isIsExitSpecified());
    assertTrue(fixture.game.shouldStop());
    assertTrue(output.contains(StringResources.GAME_EXIT_MESSAGE));
    assertEquals(2, countOccurrences(output, initialBoard));
    assertFalse(fixture.scanner.hasNext());
  }

  @Test
  public void winningPushPrintsWinFeedbackAndStopsWithoutFetchingMoreInput()
  {
    RunFixture fixture = createFixture(WIN_MAP, "a\nq\n", false);
    fixture.game.run();

    String initialBoard = board("#####", "#@aA#", "#####");
    String finalBoard = board("#####", "#aA.#", "#####");
    String output = fixture.outputText();
    GameState state = fixture.game.getState();

    assertTrue(state.isWin());
    assertTrue(fixture.game.shouldStop());
    assertEquals(pos(2, 1), state.getPlayerPositionById(0));
    assertTrue(state.getEntity(pos(1, 1)) instanceof Box);
    assertEquals(1, state.getHistory().size());
    assertEquals(5, state.getUndoQuota());

    assertTrue(output.contains(StringResources.WIN_MESSAGE));
    assertTrue(output.contains(initialBoard));
    assertEquals(1, countOccurrences(output, finalBoard));
    assertTrue(fixture.scanner.hasNext());
    assertEquals("q", fixture.scanner.next());
  }

  @Test
  public void pushUndoThenExitThroughTerminalLoopRestoresBoardAndDecrementsQuota()
  {
    RunFixture fixture = createFixture(PUSH_MAP, "a\nr\nexit\n", false);
    fixture.game.run();

    String initialBoard = board("#######", "#..@..#", "#.aA..#", "#######");
    String pushedBoard = board("#######", "#..@..#", "#aA...#", "#######");
    String output = fixture.outputText();
    GameState state = fixture.game.getState();

    assertTrue(fixture.game.isIsExitSpecified());
    assertTrue(fixture.game.shouldStop());
    assertEquals(pos(3, 2), state.getPlayerPositionById(0));
    assertTrue(state.getEntity(pos(2, 2)) instanceof Box);
    assertTrue(state.getEntity(pos(1, 2)) instanceof Empty);
    assertEquals(9, state.getUndoQuota());
    assertTrue(state.getHistory().isEmpty());
    assertFalse(state.isWin());

    assertTrue(output.contains(initialBoard));
    assertTrue(output.contains(pushedBoard));
    assertTrue(output.contains(StringResources.GAME_EXIT_MESSAGE));
  }
}
