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

class TerminalGameLoopTest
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

  private static TerminalSokobanGame buildGame(final GameState state, final String script, final ByteArrayOutputStream bytes)
  {
    final TerminalInputEngine input = Pa22Factory.eINSTANCE.createTerminalInputEngine();
    input.setTerminalScanner(new Scanner(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8))));

    final TerminalRenderingEngine renderer = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
    renderer.setOutputStream(new PrintStream(bytes, true, StandardCharsets.UTF_8));

    final TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
    game.setState(state);
    game.setInputEngine(input);
    game.setRenderingEngine(renderer);
    return game;
  }

  private static int countOccurrences(final String haystack, final String needle)
  {
    int count = 0;
    int index = 0;
    while ((index = haystack.indexOf(needle, index)) >= 0)
    {
      count++;
      index += needle.length();
    }
    return count;
  }

  private static String board(final String... rows)
  {
    return String.join(System.lineSeparator(), rows) + System.lineSeparator();
  }

  @Test
  void runRendersInitialBoardHandlesExitAndStopsBeforeNextAction()
  {
    final GameState state = stateFrom("2\n#####\n#A..#\n#@a.#\n#####\n");
    final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    final TerminalSokobanGame game = buildGame(state, "exit\ns\n", bytes);

    game.run();
    final String output = bytes.toString(StandardCharsets.UTF_8);

    assertTrue(game.isIsExitSpecified());
    assertTrue(game.shouldStop());
    assertTrue(output.contains(StringResources.GAME_EXIT_MESSAGE));
    final String initialBoard = board("#####", "#A..#", "#@a.#", "#####");
    assertEquals(2, countOccurrences(output, initialBoard),
        "initial board plus board rendered after exit");

    assertEquals(pos(1, 1), state.getPlayerPositionById(0),
        "trailing move after exit must not be processed");
    assertTrue(state.getEntity(pos(1, 1)) instanceof Player);
    assertTrue(state.getEntity(pos(2, 2)) instanceof Box);
  }

  @Test
  void runStopsOnWinAndDoesNotProcessTrailingInput()
  {
    final GameState state = stateFrom("1\n#####\n#Aa@#\n#####\n");
    final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    final TerminalSokobanGame game = buildGame(state, "d\ns\n", bytes);

    game.run();
    final String output = bytes.toString(StandardCharsets.UTF_8);

    assertTrue(state.isWin());
    assertTrue(game.shouldStop());
    assertTrue(output.contains(StringResources.WIN_MESSAGE));
    assertFalse(output.contains(StringResources.GAME_EXIT_MESSAGE));

    final String initialBoard = board("#####", "#Aa@#", "#####");
    assertEquals(1, countOccurrences(output, initialBoard));

    assertTrue(state.getEntity(pos(3, 1)) instanceof Box, "box pushed onto destination");
    assertTrue(state.getEntity(pos(2, 1)) instanceof Player, "player behind box");
    assertEquals(pos(2, 1), state.getPlayerPositionById(0),
        "trailing move after win must not be processed");
    assertEquals(1, state.getHistory().size());
  }

  @Test
  void runPrintsUndoQuotaAndFailureReasonThenExit()
  {
    final GameState state = stateFrom("2\n######\n#Aa..#\n#..@.#\n######\n");
    final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    final TerminalSokobanGame game = buildGame(state, "d\nr\nz\nexit\n", bytes);

    game.run();
    final String output = bytes.toString(StandardCharsets.UTF_8);

    assertTrue(output.contains(String.format(StringResources.UNDO_QUOTA_TEMPLATE, 1)),
        "finite undo quota status after successful undo");
    assertTrue(output.contains(StringResources.INVALID_INPUT_MESSAGE),
        "failure reason for invalid input");
    assertTrue(output.contains(StringResources.GAME_EXIT_MESSAGE));
    assertTrue(game.isIsExitSpecified());
    assertTrue(game.shouldStop());

    assertEquals(1, state.getUndoQuota());
    assertEquals(0, state.getHistory().size());
    assertTrue(state.getEntity(pos(1, 1)) instanceof Player, "push undone");
    assertTrue(state.getEntity(pos(2, 1)) instanceof Box, "box restored after undo");

    final String initialBoard = board("######", "#Aa..#", "#..@.#", "######");
    assertTrue(countOccurrences(output, initialBoard) >= 3,
        "board re-rendered after undo, invalid input and exit");
  }
}
