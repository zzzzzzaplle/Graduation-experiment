package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

import org.junit.jupiter.api.Test;

class TerminalSokobanGameTest {
  private static class ScriptedInputEngine extends InputEngine {
    private final Deque<Action> actions;
    int fetchCount = 0;

    ScriptedInputEngine(Action... actions) {
      this.actions = new ArrayDeque<>(Arrays.asList(actions));
    }

    @Override
    public Action fetchAction() {
      fetchCount++;
      if (actions.isEmpty()) {
        return Pa22Factory.eINSTANCE.createExit();
      }
      return actions.removeFirst();
    }
  }

  private static class RecordingRenderingEngine extends RenderingEngine {
    int renderCount = 0;
    final List<GameState> renderedStates = new ArrayList<>();
    final List<String> messages = new ArrayList<>();

    @Override
    public void render(GameState state) {
      renderCount++;
      renderedStates.add(state);
    }

    @Override
    public void message(String content) {
      messages.add(content);
    }
  }

  private static final String STEP_MAP = "0\n######\n#A.@a#\n######";
  private static final String WIN_MAP = "0\n#####\n#Aa@#\n#####";

  @Test
  void runRendersInitialBoardAndStopsWithoutFetchingWhenExitAlreadySpecified() {
    GameState state = TestFixtures.stateFromMap(STEP_MAP);
    TerminalSokobanGame game = TestFixtures.gameFor(state);
    ScriptedInputEngine input = new ScriptedInputEngine(TestFixtures.exitAction());
    RecordingRenderingEngine rendering = new RecordingRenderingEngine();
    game.setInputEngine(input);
    game.setRenderingEngine(rendering);
    game.setIsExitSpecified(true);

    game.run();

    assertEquals(1, rendering.renderCount);
    assertEquals(0, input.fetchCount);
    assertFalse(rendering.messages.contains(StringResources.GAME_EXIT_MESSAGE));
    assertFalse(rendering.messages.contains(StringResources.WIN_MESSAGE));
    assertTrue(game.isIsExitSpecified());
  }

  @Test
  void runStopsWithoutFetchingWhenStateInitiallyWinning() {
    GameState state = TestFixtures.newState(3, 3, 0);
    state.getDestinations().add(TestFixtures.pos(1, 1));
    state.getEntities().put(TestFixtures.pos(1, 1), TestFixtures.box(0));
    TerminalSokobanGame game = TestFixtures.gameFor(state);
    ScriptedInputEngine input = new ScriptedInputEngine(TestFixtures.exitAction());
    RecordingRenderingEngine rendering = new RecordingRenderingEngine();
    game.setInputEngine(input);
    game.setRenderingEngine(rendering);

    game.run();

    assertEquals(1, rendering.renderCount);
    assertEquals(1, rendering.renderedStates.size());
    assertEquals(0, input.fetchCount);
    assertFalse(rendering.messages.contains(StringResources.GAME_EXIT_MESSAGE));
    assertFalse(rendering.messages.contains(StringResources.WIN_MESSAGE));
    assertTrue(state.isWin());
  }

  @Test
  void runProcessesExitThenStopsAndFetchesNoMoreActions() {
    GameState state = TestFixtures.stateFromMap(STEP_MAP);
    TerminalSokobanGame game = TestFixtures.gameFor(state);
    ScriptedInputEngine input = new ScriptedInputEngine(TestFixtures.exitAction(), TestFixtures.exitAction());
    RecordingRenderingEngine rendering = new RecordingRenderingEngine();
    game.setInputEngine(input);
    game.setRenderingEngine(rendering);

    game.run();

    assertEquals(1, input.fetchCount);
    assertEquals(2, rendering.renderCount);
    assertTrue(game.isIsExitSpecified());
    assertTrue(rendering.messages.contains(StringResources.GAME_EXIT_MESSAGE));
  }

  @Test
  void runPrintsFeedbackForInvalidInputAndContinuesUntilExit() {
    GameState state = TestFixtures.stateFromMap(STEP_MAP);
    TerminalSokobanGame game = TestFixtures.gameFor(state);
    InvalidInput invalid = Pa22Factory.eINSTANCE.createInvalidInput();
    invalid.setInitiator(-1);
    invalid.setMessage(StringResources.INVALID_INPUT_MESSAGE);
    ScriptedInputEngine input = new ScriptedInputEngine(invalid, TestFixtures.exitAction());
    RecordingRenderingEngine rendering = new RecordingRenderingEngine();
    game.setInputEngine(input);
    game.setRenderingEngine(rendering);

    game.run();

    assertEquals(2, input.fetchCount);
    assertEquals(3, rendering.renderCount);
    assertTrue(rendering.messages.contains(StringResources.INVALID_INPUT_MESSAGE));
    assertTrue(rendering.messages.contains(StringResources.GAME_EXIT_MESSAGE));
  }

  @Test
  void runStopsWhenPushWinsAndPrintsWinMessageWithoutExit() {
    GameState state = TestFixtures.stateFromMap(WIN_MAP);
    TerminalSokobanGame game = TestFixtures.gameFor(state);
    ScriptedInputEngine input = new ScriptedInputEngine(
        TestFixtures.rightMove(0), TestFixtures.exitAction());
    RecordingRenderingEngine rendering = new RecordingRenderingEngine();
    game.setInputEngine(input);
    game.setRenderingEngine(rendering);

    game.run();

    assertEquals(1, input.fetchCount);
    assertEquals(2, rendering.renderCount);
    assertTrue(state.isWin());
    assertFalse(game.isIsExitSpecified());
    assertTrue(rendering.messages.contains(StringResources.WIN_MESSAGE));
    assertFalse(rendering.messages.contains(StringResources.GAME_EXIT_MESSAGE));
  }

  @Test
  void runPrintsFeedbackForFailedUndoWithoutStopping() {
    GameState state = TestFixtures.stateFromMap(STEP_MAP);
    TerminalSokobanGame game = TestFixtures.gameFor(state);
    ScriptedInputEngine input = new ScriptedInputEngine(
        TestFixtures.undoAction(0), TestFixtures.exitAction());
    RecordingRenderingEngine rendering = new RecordingRenderingEngine();
    game.setInputEngine(input);
    game.setRenderingEngine(rendering);

    game.run();

    assertEquals(2, input.fetchCount);
    assertEquals(3, rendering.renderCount);
    assertTrue(rendering.messages.size() >= 2);
    assertTrue(rendering.messages.contains(StringResources.GAME_EXIT_MESSAGE));
  }
}
