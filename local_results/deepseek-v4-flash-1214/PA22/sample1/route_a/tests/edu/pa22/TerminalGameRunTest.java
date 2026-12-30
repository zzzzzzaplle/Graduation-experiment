package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class TerminalGameRunTest {

  private static final String SIMPLE_MAP = "1\n#####\n#A@a#\n#####";
  private static final String MOVE_MAP = "1\n######\n#A.@a#\n######";
  private static final String WIN_MAP = "1\n#####\n#Aa@#\n#####";

  private static class RunOutcome {
    TerminalSokobanGame game;
    String output;
  }

  private RunOutcome run(String mapText, String script) {
    GameState state = TestFixtures.parsedState(mapText);
    TerminalSokobanGame game = TestFixtures.game(state);
    TerminalInputEngine inputEngine = TestFixtures.inputEngine(script);
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    PrintStream printStream = new PrintStream(out, true, StandardCharsets.UTF_8);
    TerminalRenderingEngine renderingEngine = TestFixtures.renderingEngine(printStream);
    game.setInputEngine(inputEngine);
    game.setRenderingEngine(renderingEngine);

    game.run();

    printStream.flush();
    RunOutcome outcome = new RunOutcome();
    outcome.game = game;
    outcome.output = out.toString(StandardCharsets.UTF_8);
    return outcome;
  }

  private static int occurrences(String text, String needle) {
    int count = 0;
    int index = 0;
    while ((index = text.indexOf(needle, index)) >= 0) {
      count++;
      index += needle.length();
    }
    return count;
  }

  @Test
  void test24_terminal_game_run_01_exitFirst() {
    RunOutcome outcome = run(SIMPLE_MAP, "exit\n");

    assertTrue(outcome.output.contains("#A@a#"));
    assertTrue(outcome.output.contains(StringResources.GAME_EXIT_MESSAGE));
    assertTrue(outcome.game.isIsExitSpecified());
    assertTrue(outcome.game.shouldStop());
  }

  @Test
  void test24_terminal_game_run_02_winOnPush() {
    RunOutcome outcome = run(WIN_MAP, "d\n");

    assertTrue(outcome.game.getState().isWin());
    assertTrue(outcome.output.contains(StringResources.WIN_MESSAGE));
    assertTrue(outcome.game.shouldStop());
    assertFalse(outcome.game.isIsExitSpecified());
  }

  @Test
  void test24_terminal_game_run_03_moveThenExit() {
    RunOutcome outcome = run(MOVE_MAP, "d\nexit\n");

    assertEquals(TestFixtures.pos(2, 1), outcome.game.getState().getPlayerPositionById(0));
    assertTrue(outcome.output.contains("#A.@a#"));
    assertTrue(outcome.output.contains("#.A@a#"));
    assertTrue(outcome.output.contains(StringResources.GAME_EXIT_MESSAGE));
  }

  @Test
  void test24_terminal_game_run_04_invalidThenExit() {
    RunOutcome outcome = run(MOVE_MAP, "x\nexit\n");

    assertTrue(outcome.output.contains("#A.@a#"));
    assertTrue(outcome.output.contains(StringResources.INVALID_INPUT_MESSAGE));
    int invalidIndex = outcome.output.indexOf(StringResources.INVALID_INPUT_MESSAGE);
    assertTrue(outcome.output.substring(invalidIndex).contains("#A.@a#"));
    assertTrue(outcome.output.contains(StringResources.GAME_EXIT_MESSAGE));
    assertTrue(outcome.game.isIsExitSpecified());
  }

  @Test
  void test24_terminal_game_run_05_pushUndoThenExit() {
    String pushMap = "1\n######\n#Aa.@#\n######";
    RunOutcome outcome = run(pushMap, "d\nr\nexit\n");

    assertInstanceOf(Box.class, outcome.game.getState().getEntity(TestFixtures.pos(2, 1)));
    assertEquals(0, ((Box) outcome.game.getState().getEntity(TestFixtures.pos(2, 1))).getPlayerId());
    assertEquals(TestFixtures.pos(1, 1), outcome.game.getState().getPlayerPositionById(0));
    assertTrue(outcome.output.contains("#.Aa@#"));
    assertTrue(occurrences(outcome.output, "#Aa.@#") >= 2);
    assertTrue(outcome.output.contains(StringResources.GAME_EXIT_MESSAGE));
  }
}
