package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Stack;

import org.junit.jupiter.api.Test;

public class TerminalSokobanGameTest
{
  private final Pa22Factory factory = Pa22Factory.eINSTANCE;

  private static class ScriptedInputEngine extends InputEngine
  {
    private final Deque<Action> actions = new ArrayDeque<Action>();
    private int fetchCount;

    void add(Action action)
    {
      actions.add(action);
    }

    @Override
    public Action fetchAction()
    {
      fetchCount++;
      if (actions.isEmpty())
      {
        throw new IllegalStateException("Unexpected fetch of input action");
      }
      return actions.poll();
    }
  }

  private static class RecordingRenderingEngine extends RenderingEngine
  {
    private final List<GameState> rendered = new ArrayList<GameState>();
    private final List<String> messages = new ArrayList<String>();

    @Override
    public void render(GameState state)
    {
      rendered.add(state);
    }

    @Override
    public void message(String content)
    {
      messages.add(content);
    }
  }

  private Position position(int x, int y)
  {
    Position p = factory.createPosition();
    p.setX(x);
    p.setY(y);
    return p;
  }

  private Player player(int id)
  {
    Player p = factory.createPlayer();
    p.setId(id);
    return p;
  }

  private Box box(int playerId)
  {
    Box b = factory.createBox();
    b.setPlayerId(playerId);
    return b;
  }

  private GameState newState(int width, int height)
  {
    GameState state = factory.createGameState();
    state.setEntities(new HashMap<Position, Entity>());
    state.setHistory(new Stack<GameStateTransition>());
    state.setCurrentTransition(factory.createGameStateTransition());
    state.setUndoQuota(-1);
    state.setBoardWidth(width);
    state.setBoardHeight(height);
    return state;
  }

  private TerminalSokobanGame newGame(GameState state, InputEngine input, RenderingEngine rendering)
  {
    TerminalSokobanGame game = factory.createTerminalSokobanGame();
    game.setState(state);
    game.setInputEngine(input);
    game.setRenderingEngine(rendering);
    return game;
  }

  @Test
  public void run_rendersInitialBoardProcessesExitAndStops()
  {
    GameState state = newState(3, 1);
    state.getEntities().put(position(0, 0), player(0));
    state.getEntities().put(position(1, 0), factory.createEmpty());
    state.getEntities().put(position(2, 0), factory.createEmpty());
    state.getDestinations().add(position(2, 0));
    ScriptedInputEngine input = new ScriptedInputEngine();
    Exit exit = factory.createExit();
    exit.setInitiator(-1);
    input.add(exit);
    RecordingRenderingEngine rendering = new RecordingRenderingEngine();
    TerminalSokobanGame game = newGame(state, input, rendering);

    game.run();

    assertEquals(1, input.fetchCount);
    assertTrue(game.isIsExitSpecified());
    assertEquals(2, rendering.rendered.size());
    assertSame(state, rendering.rendered.get(0));
    assertSame(state, rendering.rendered.get(1));
    assertTrue(rendering.messages.contains(StringResources.GAME_EXIT_MESSAGE));
  }

  @Test
  public void run_printsWinMessageAndStopsWhenActionWinsGame()
  {
    GameState state = newState(3, 1);
    state.getEntities().put(position(0, 0), player(0));
    state.getEntities().put(position(1, 0), box(0));
    state.getEntities().put(position(2, 0), factory.createEmpty());
    state.getDestinations().add(position(2, 0));
    ScriptedInputEngine input = new ScriptedInputEngine();
    Right right = factory.createRight();
    right.setInitiator(0);
    input.add(right);
    RecordingRenderingEngine rendering = new RecordingRenderingEngine();
    TerminalSokobanGame game = newGame(state, input, rendering);

    game.run();

    assertEquals(1, input.fetchCount);
    assertFalse(game.isIsExitSpecified());
    assertTrue(state.isWin());
    assertEquals(2, rendering.rendered.size());
    assertInstanceOf(Box.class, state.getEntity(position(2, 0)));
    assertEquals(0, ((Box) state.getEntity(position(2, 0))).getPlayerId());
    assertTrue(rendering.messages.contains(StringResources.WIN_MESSAGE));
  }

  @Test
  public void run_printsInvalidInputMessageAndContinuesUntilExit()
  {
    GameState state = newState(3, 1);
    state.getEntities().put(position(0, 0), player(0));
    state.getEntities().put(position(1, 0), factory.createEmpty());
    state.getEntities().put(position(2, 0), factory.createEmpty());
    state.getDestinations().add(position(2, 0));
    ScriptedInputEngine input = new ScriptedInputEngine();
    InvalidInput invalid = factory.createInvalidInput();
    invalid.setInitiator(-1);
    invalid.setMessage(StringResources.INVALID_INPUT_MESSAGE);
    input.add(invalid);
    Exit exit = factory.createExit();
    exit.setInitiator(-1);
    input.add(exit);
    RecordingRenderingEngine rendering = new RecordingRenderingEngine();
    TerminalSokobanGame game = newGame(state, input, rendering);

    game.run();

    assertEquals(2, input.fetchCount);
    assertTrue(game.isIsExitSpecified());
    assertEquals(3, rendering.rendered.size());
    assertTrue(rendering.messages.contains(StringResources.INVALID_INPUT_MESSAGE));
    assertTrue(rendering.messages.contains(StringResources.GAME_EXIT_MESSAGE));
  }
}
