package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class TerminalSokobanGameTest
{
  private static final class ScriptedInputEngine extends InputEngine
  {
    private final Deque<Action> actions = new ArrayDeque<>();
    private int fetchCount;

    ScriptedInputEngine(final Action... scripted)
    {
      actions.addAll(Arrays.asList(scripted));
    }

    @Override
    public Action fetchAction()
    {
      fetchCount++;
      if (actions.isEmpty())
      {
        throw new AssertionError("fetchAction called more times than scripted");
      }
      return actions.removeFirst();
    }
  }

  private static final class RecordingRenderingEngine extends RenderingEngine
  {
    private final List<GameState> renderedStates = new ArrayList<>();
    private final List<String> messages = new ArrayList<>();

    @Override
    public void render(final GameState state)
    {
      renderedStates.add(state);
    }

    @Override
    public void message(final String content)
    {
      messages.add(content);
    }

    private boolean hasMessageContaining(final String fragment)
    {
      return messages.stream().anyMatch(message -> message != null && message.contains(fragment));
    }
  }

  private static TerminalSokobanGame gameWith(
      final GameState state,
      final InputEngine input,
      final RenderingEngine rendering)
  {
    final TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
    game.setState(state);
    game.setInputEngine(input);
    game.setRenderingEngine(rendering);
    return game;
  }

  private static Action exitAction()
  {
    final Exit exit = Pa22Factory.eINSTANCE.createExit();
    exit.setInitiator(-1);
    return exit;
  }

  private static Action moveAction(final int initiator)
  {
    final Right right = Pa22Factory.eINSTANCE.createRight();
    right.setInitiator(initiator);
    return right;
  }

  @Test
  void runOnAlreadyWonGameRendersOnlyOnceAndFetchesNothing()
  {
    final Position destination = TestFixtures.pos(1, 0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(TestFixtures.pos(0, 0), TestFixtures.player(0));
    map.put(destination, TestFixtures.box(0));
    final GameState state = TestFixtures.state(2, 1, -1, map, destination);
    final ScriptedInputEngine input = new ScriptedInputEngine();
    final RecordingRenderingEngine rendering = new RecordingRenderingEngine();
    final TerminalSokobanGame game = gameWith(state, input, rendering);

    game.run();

    assertEquals(0, input.fetchCount);
    assertEquals(1, rendering.renderedStates.size());
    assertSame(state, rendering.renderedStates.get(0));
    assertTrue(rendering.messages.isEmpty());
  }

  @Test
  void runExitActionPrintsExitMessageAndStops()
  {
    final Position destination = TestFixtures.pos(2, 0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(TestFixtures.pos(0, 0), TestFixtures.player(0));
    map.put(destination, TestFixtures.empty());
    final GameState state = TestFixtures.state(3, 1, -1, map, destination);
    final ScriptedInputEngine input = new ScriptedInputEngine(exitAction());
    final RecordingRenderingEngine rendering = new RecordingRenderingEngine();
    final TerminalSokobanGame game = gameWith(state, input, rendering);

    game.run();

    assertEquals(1, input.fetchCount);
    assertTrue(game.isIsExitSpecified());
    assertTrue(game.shouldStop());
    assertEquals(2, rendering.renderedStates.size());
    assertTrue(rendering.hasMessageContaining(StringResources.GAME_EXIT_MESSAGE));
  }

  @Test
  void runSuccessfulMoveReportsUndoQuotaAndRendersUpdatedBoard()
  {
    final Position playerFrom = TestFixtures.pos(0, 0);
    final Position playerTo = TestFixtures.pos(1, 0);
    final Position destination = TestFixtures.pos(2, 0);
    final Player player = TestFixtures.player(0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(playerFrom, player);
    map.put(playerTo, TestFixtures.empty());
    map.put(destination, TestFixtures.empty());
    final GameState state = TestFixtures.state(3, 1, -1, map, destination);
    final ScriptedInputEngine input = new ScriptedInputEngine(moveAction(0), exitAction());
    final RecordingRenderingEngine rendering = new RecordingRenderingEngine();
    final TerminalSokobanGame game = gameWith(state, input, rendering);

    game.run();

    assertEquals(2, input.fetchCount);
    assertEquals(3, rendering.renderedStates.size());
    assertSame(player, state.getEntity(playerTo));
    assertTrue(state.getEntity(playerFrom) instanceof Empty);
    assertTrue(rendering.hasMessageContaining("Undo Quota"));
    assertTrue(rendering.hasMessageContaining(StringResources.GAME_EXIT_MESSAGE));
  }

  @Test
  void runWinningPushPrintsWinMessageAndDoesNotFetchFurtherActions()
  {
    final Position playerFrom = TestFixtures.pos(0, 0);
    final Position boxFrom = TestFixtures.pos(1, 0);
    final Position destination = TestFixtures.pos(2, 0);
    final Player player = TestFixtures.player(0);
    final Box box = TestFixtures.box(0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(playerFrom, player);
    map.put(boxFrom, box);
    map.put(destination, TestFixtures.empty());
    final GameState state = TestFixtures.state(3, 1, -1, map, destination);
    final ScriptedInputEngine input = new ScriptedInputEngine(moveAction(0));
    final RecordingRenderingEngine rendering = new RecordingRenderingEngine();
    final TerminalSokobanGame game = gameWith(state, input, rendering);

    game.run();

    assertEquals(1, input.fetchCount);
    assertTrue(state.isWin());
    assertTrue(game.shouldStop());
    assertFalse(game.isIsExitSpecified());
    assertSame(box, state.getEntity(destination));
    assertSame(player, state.getEntity(boxFrom));
    assertEquals(2, rendering.renderedStates.size());
    assertTrue(rendering.hasMessageContaining(StringResources.WIN_MESSAGE));
  }

  @Test
  void runFailedActionPrintsFailureReasonAndContinues()
  {
    final Position destination = TestFixtures.pos(2, 0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(TestFixtures.pos(0, 0), TestFixtures.player(0));
    map.put(destination, TestFixtures.empty());
    final GameState state = TestFixtures.state(3, 1, -1, map, destination);
    final InvalidInput invalid = Pa22Factory.eINSTANCE.createInvalidInput();
    invalid.setInitiator(-1);
    invalid.setMessage(StringResources.INVALID_INPUT_MESSAGE);
    final ScriptedInputEngine input = new ScriptedInputEngine(invalid, exitAction());
    final RecordingRenderingEngine rendering = new RecordingRenderingEngine();
    final TerminalSokobanGame game = gameWith(state, input, rendering);

    game.run();

    assertEquals(2, input.fetchCount);
    assertEquals(3, rendering.renderedStates.size());
    assertTrue(rendering.hasMessageContaining(StringResources.INVALID_INPUT_MESSAGE));
    assertTrue(rendering.hasMessageContaining(StringResources.GAME_EXIT_MESSAGE));
  }
}
