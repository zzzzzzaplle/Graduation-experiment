package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.junit.jupiter.api.Test;

class TerminalSokobanGameRunTest {

  private GameState boardWithDestination(int quota) {
    GameState state = TestFixtures.state(5, 3, quota);
    Position dest = TestFixtures.pos(3, 1);
    state.getDestinations().add(dest);
    for (int x = 0; x < 5; x++) {
      TestFixtures.put(state, TestFixtures.pos(x, 0), TestFixtures.wall());
      TestFixtures.put(state, TestFixtures.pos(x, 2), TestFixtures.wall());
    }
    TestFixtures.put(state, TestFixtures.pos(0, 1), TestFixtures.wall());
    TestFixtures.put(state, TestFixtures.pos(1, 1), TestFixtures.player(0));
    TestFixtures.put(state, TestFixtures.pos(2, 1), TestFixtures.empty());
    TestFixtures.put(state, dest, TestFixtures.empty());
    TestFixtures.put(state, TestFixtures.pos(4, 1), TestFixtures.wall());
    return state;
  }

  private String run(GameState state, String script, TerminalSokobanGame[] holder, ByteArrayOutputStream baos) {
    PrintStream out = new PrintStream(baos, true, StandardCharsets.UTF_8);
    TerminalSokobanGame game = TestFixtures.game(state, script, out);
    holder[0] = game;
    game.run();
    out.flush();
    return baos.toString(StandardCharsets.UTF_8);
  }

  // 13_terminal_sokoban_game_run-01
  @Test
  void testRunValidMoveThenExit() {
    GameState state = boardWithDestination(1);
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    TerminalSokobanGame[] holder = new TerminalSokobanGame[1];
    String output = run(state, "d\nexit\n", holder, baos);

    String initialBoard = String.join(System.lineSeparator(), "#####", "#A.@#", "#####");
    String movedBoard = String.join(System.lineSeparator(), "#####", "#.A@#", "#####");
    assertTrue(output.startsWith(initialBoard));
    assertTrue(output.contains(movedBoard));
    assertTrue(output.contains(StringResources.GAME_EXIT_MESSAGE));
    assertTrue(holder[0].isIsExitSpecified());
    assertTrue(holder[0].shouldStop());
    Entity player = state.getEntity(TestFixtures.pos(2, 1));
    assertInstanceOf(Player.class, player);
    assertEquals(0, ((Player) player).getId());
  }

  // 13_terminal_sokoban_game_run-02
  @Test
  void testRunUndoWithZeroQuotaThenExit() {
    GameState state = boardWithDestination(0);
    Map<Position, Entity> before = TestFixtures.snapshot(state);
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    TerminalSokobanGame[] holder = new TerminalSokobanGame[1];
    String output = run(state, "r\nexit\n", holder, baos);

    assertTrue(output.contains(StringResources.UNDO_QUOTA_RUN_OUT) || output.contains("Undo Quota"));
    assertEquals(0, state.getUndoQuota());
    assertTrue(output.contains(StringResources.GAME_EXIT_MESSAGE));
    assertEquals(before, state.getEntities());
    assertInstanceOf(Player.class, state.getEntity(TestFixtures.pos(1, 1)));
    assertInstanceOf(Empty.class, state.getEntity(TestFixtures.pos(2, 1)));
  }

  // 13_terminal_sokoban_game_run-03
  @Test
  void testRunBoxPushWinsBeforeExit() {
    GameState state = TestFixtures.state(5, 3, -1);
    Position dest = TestFixtures.pos(3, 1);
    state.getDestinations().add(dest);
    for (int x = 0; x < 5; x++) {
      TestFixtures.put(state, TestFixtures.pos(x, 0), TestFixtures.wall());
      TestFixtures.put(state, TestFixtures.pos(x, 2), TestFixtures.wall());
    }
    TestFixtures.put(state, TestFixtures.pos(0, 1), TestFixtures.wall());
    TestFixtures.put(state, TestFixtures.pos(1, 1), TestFixtures.player(0));
    TestFixtures.put(state, TestFixtures.pos(2, 1), TestFixtures.box(0));
    TestFixtures.put(state, dest, TestFixtures.empty());
    TestFixtures.put(state, TestFixtures.pos(4, 1), TestFixtures.wall());

    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    TerminalSokobanGame[] holder = new TerminalSokobanGame[1];
    String output = run(state, "d\nexit\n", holder, baos);

    assertTrue(output.contains(StringResources.WIN_MESSAGE));
    assertTrue(state.isWin());
    assertTrue(holder[0].shouldStop());
    TerminalInputEngine inputEngine = (TerminalInputEngine) holder[0].getInputEngine();
    assertTrue(inputEngine.getTerminalScanner().hasNextLine());
    assertEquals("exit", inputEngine.getTerminalScanner().nextLine());
  }

  // 13_terminal_sokoban_game_run-04
  @Test
  void testRunInvalidCommandThenExit() {
    GameState state = boardWithDestination(1);
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    TerminalSokobanGame[] holder = new TerminalSokobanGame[1];
    String output = run(state, "z\nexit\n", holder, baos);

    String initialBoard = String.join(System.lineSeparator(), "#####", "#A.@#", "#####");
    assertTrue(output.contains(initialBoard));
    assertTrue(output.contains(StringResources.INVALID_INPUT_MESSAGE));
    assertTrue(output.contains(StringResources.GAME_EXIT_MESSAGE));
    assertInstanceOf(Player.class, state.getEntity(TestFixtures.pos(1, 1)));
    assertInstanceOf(Empty.class, state.getEntity(TestFixtures.pos(2, 1)));
    assertTrue(holder[0].isIsExitSpecified());
  }

  // 13_terminal_sokoban_game_run-05
  @Test
  void testRunBoxPushThenUndoWithUnlimitedQuota() {
    GameState state = TestFixtures.state(5, 4, -1);
    Position dest = TestFixtures.pos(1, 2);
    state.getDestinations().add(dest);
    for (int x = 0; x < 5; x++) {
      TestFixtures.put(state, TestFixtures.pos(x, 0), TestFixtures.wall());
      TestFixtures.put(state, TestFixtures.pos(x, 3), TestFixtures.wall());
    }
    TestFixtures.put(state, TestFixtures.pos(0, 1), TestFixtures.wall());
    TestFixtures.put(state, TestFixtures.pos(1, 1), TestFixtures.player(0));
    TestFixtures.put(state, TestFixtures.pos(2, 1), TestFixtures.box(0));
    TestFixtures.put(state, TestFixtures.pos(3, 1), TestFixtures.empty());
    TestFixtures.put(state, TestFixtures.pos(4, 1), TestFixtures.wall());
    TestFixtures.put(state, TestFixtures.pos(0, 2), TestFixtures.wall());
    TestFixtures.put(state, dest, TestFixtures.empty());
    TestFixtures.put(state, TestFixtures.pos(2, 2), TestFixtures.empty());
    TestFixtures.put(state, TestFixtures.pos(3, 2), TestFixtures.empty());
    TestFixtures.put(state, TestFixtures.pos(4, 2), TestFixtures.wall());

    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    TerminalSokobanGame[] holder = new TerminalSokobanGame[1];
    String output = run(state, "d\nr\nexit\n", holder, baos);

    String initialRow = "#Aa.#";
    String pushedRow = "#.Aa#";
    assertTrue(output.contains(initialRow));
    assertTrue(output.contains(pushedRow));
    assertTrue(output.contains(StringResources.GAME_EXIT_MESSAGE));
    assertInstanceOf(Box.class, state.getEntity(TestFixtures.pos(2, 1)));
    assertInstanceOf(Player.class, state.getEntity(TestFixtures.pos(1, 1)));
    assertEquals(-1, state.getUndoQuota());
  }
}
