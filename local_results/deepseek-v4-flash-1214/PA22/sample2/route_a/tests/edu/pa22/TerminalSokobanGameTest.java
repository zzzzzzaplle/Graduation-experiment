package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Stack;

import org.junit.jupiter.api.Test;

class TerminalSokobanGameTest
{
  private static Position pos(int x, int y)
  {
    Position p = Pa22Factory.eINSTANCE.createPosition();
    p.setX(x);
    p.setY(y);
    return p;
  }

  private static Player player(int id)
  {
    Player p = Pa22Factory.eINSTANCE.createPlayer();
    p.setId(id);
    return p;
  }

  private static Box box(int id)
  {
    Box b = Pa22Factory.eINSTANCE.createBox();
    b.setPlayerId(id);
    return b;
  }

  private static GameState newState(int width, int height, int quota)
  {
    GameState state = Pa22Factory.eINSTANCE.createGameState();
    state.setBoardWidth(width);
    state.setBoardHeight(height);
    state.setUndoQuota(quota);
    state.setEntities(new HashMap<>());
    state.setHistory(new Stack<>());
    state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
    return state;
  }

  private static Right right(int initiator)
  {
    Right action = Pa22Factory.eINSTANCE.createRight();
    action.setInitiator(initiator);
    return action;
  }

  private static Exit exit()
  {
    Exit action = Pa22Factory.eINSTANCE.createExit();
    action.setInitiator(-1);
    return action;
  }

  private static class ScriptedInputEngine extends InputEngine
  {
    private final List<Action> actions;
    private int index;
    private int fetchCount;

    ScriptedInputEngine(Action... actions)
    {
      this.actions = new ArrayList<>(Arrays.asList(actions));
    }

    @Override
    public Action fetchAction()
    {
      fetchCount++;
      if (index >= actions.size())
      {
        throw new IllegalStateException("No more scripted actions");
      }
      return actions.get(index++);
    }

    int getFetchCount()
    {
      return fetchCount;
    }
  }

  private static class RecordingRenderingEngine extends RenderingEngine
  {
    private final List<String> messages = new ArrayList<>();
    private final List<GameState> renderedStates = new ArrayList<>();

    @Override
    public void render(GameState state)
    {
      renderedStates.add(state);
    }

    @Override
    public void message(String content)
    {
      messages.add(content);
    }

    int renderCount()
    {
      return renderedStates.size();
    }

    List<String> getMessages()
    {
      return messages;
    }

    List<GameState> getRenderedStates()
    {
      return renderedStates;
    }
  }

  private static TerminalSokobanGame newGame(GameState state, InputEngine inputEngine, RenderingEngine renderingEngine)
  {
    TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
    game.setState(state);
    game.setInputEngine(inputEngine);
    game.setRenderingEngine(renderingEngine);
    return game;
  }

  @Test
  void runRendersInitialBoardAndStopsAfterExit()
  {
    GameState state = newState(3, 1, -1);
    state.getEntities().put(pos(0, 0), player(0));
    state.getEntities().put(pos(1, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getDestinations().add(pos(2, 0));
    state.getEntities().put(pos(2, 0), Pa22Factory.eINSTANCE.createEmpty());
    ScriptedInputEngine input = new ScriptedInputEngine(exit());
    RecordingRenderingEngine rendering = new RecordingRenderingEngine();
    TerminalSokobanGame game = newGame(state, input, rendering);

    game.run();

    assertTrue(rendering.renderCount() >= 1);
    assertSame(state, rendering.getRenderedStates().get(0));
    assertEquals(1, input.getFetchCount());
    assertTrue(rendering.getMessages().contains(StringResources.GAME_EXIT_MESSAGE));
    assertTrue(game.isIsExitSpecified());
  }

  @Test
  void runReportsInvalidInputAndContinuesUntilExit()
  {
    GameState state = newState(3, 1, -1);
    state.getEntities().put(pos(0, 0), player(0));
    state.getEntities().put(pos(1, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getDestinations().add(pos(2, 0));
    state.getEntities().put(pos(2, 0), Pa22Factory.eINSTANCE.createEmpty());
    InvalidInput invalid = Pa22Factory.eINSTANCE.createInvalidInput();
    invalid.setInitiator(-1);
    invalid.setMessage("bogus");
    ScriptedInputEngine input = new ScriptedInputEngine(invalid, exit());
    RecordingRenderingEngine rendering = new RecordingRenderingEngine();
    TerminalSokobanGame game = newGame(state, input, rendering);

    game.run();

    assertEquals(2, input.getFetchCount());
    assertTrue(rendering.getMessages().contains(StringResources.INVALID_INPUT_MESSAGE));
    assertTrue(rendering.renderCount() >= 1);
  }

  @Test
  void runStopsAndReportsWinWhenMovePushesBoxOntoDestination()
  {
    GameState state = newState(4, 1, -1);
    state.getEntities().put(pos(0, 0), player(0));
    state.getEntities().put(pos(1, 0), box(0));
    state.getEntities().put(pos(2, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getDestinations().add(pos(2, 0));
    state.getEntities().put(pos(3, 0), Pa22Factory.eINSTANCE.createWall());
    ScriptedInputEngine input = new ScriptedInputEngine(right(0));
    RecordingRenderingEngine rendering = new RecordingRenderingEngine();
    TerminalSokobanGame game = newGame(state, input, rendering);

    game.run();

    assertEquals(1, input.getFetchCount());
    assertTrue(rendering.renderCount() >= 2);
    assertTrue(rendering.getMessages().contains(StringResources.WIN_MESSAGE));
    assertInstanceOf(Empty.class, state.getEntities().get(pos(0, 0)));
    assertInstanceOf(Player.class, state.getEntities().get(pos(1, 0)));
    assertInstanceOf(Box.class, state.getEntities().get(pos(2, 0)));
  }

  @Test
  void runRendersUpdatedBoardAfterSuccessfulMove()
  {
    GameState state = newState(3, 1, -1);
    state.getEntities().put(pos(0, 0), player(0));
    state.getEntities().put(pos(1, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getDestinations().add(pos(2, 0));
    state.getEntities().put(pos(2, 0), Pa22Factory.eINSTANCE.createEmpty());
    ScriptedInputEngine input = new ScriptedInputEngine(right(0), exit());
    RecordingRenderingEngine rendering = new RecordingRenderingEngine();
    TerminalSokobanGame game = newGame(state, input, rendering);

    game.run();

    assertEquals(2, input.getFetchCount());
    assertTrue(rendering.renderCount() >= 2);
    GameState lastRendered = rendering.getRenderedStates().get(rendering.renderCount() - 1);
    assertSame(state, lastRendered);
    assertInstanceOf(Player.class, state.getEntities().get(pos(1, 0)));
    assertInstanceOf(Empty.class, state.getEntities().get(pos(0, 0)));
  }

  @Test
  void runReportsUndoQuotaErrorWhenUndoDisallowed()
  {
    GameState state = newState(3, 1, 0);
    state.getEntities().put(pos(0, 0), player(0));
    state.getEntities().put(pos(1, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getDestinations().add(pos(2, 0));
    state.getEntities().put(pos(2, 0), Pa22Factory.eINSTANCE.createEmpty());
    Undo undo = Pa22Factory.eINSTANCE.createUndo();
    undo.setInitiator(0);
    ScriptedInputEngine input = new ScriptedInputEngine(undo, exit());
    RecordingRenderingEngine rendering = new RecordingRenderingEngine();
    TerminalSokobanGame game = newGame(state, input, rendering);

    game.run();

    assertEquals(2, input.getFetchCount());
    assertTrue(rendering.getMessages().stream().anyMatch(m -> m.toLowerCase().contains("quota")));
  }
}
