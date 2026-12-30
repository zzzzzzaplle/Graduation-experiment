package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

class TerminalRenderingEngineTest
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

  private static GameState newState(int width, int height)
  {
    GameState state = Pa22Factory.eINSTANCE.createGameState();
    state.setBoardWidth(width);
    state.setBoardHeight(height);
    state.setEntities(new HashMap<>());
    state.setHistory(new java.util.Stack<>());
    state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
    return state;
  }

  private static String render(GameState state)
  {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    TerminalRenderingEngine engine = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
    engine.setOutputStream(new PrintStream(out, true, StandardCharsets.UTF_8));
    engine.render(state);
    return out.toString(StandardCharsets.UTF_8);
  }

  private static List<String> lines(String output)
  {
    return output.lines().collect(Collectors.toList());
  }

  @Test
  void renderWritesBoardUsingMapSymbolsAndSpacesForNullCells()
  {
    GameState state = newState(4, 2);
    state.getDestinations().add(pos(2, 0));
    state.getEntities().put(pos(0, 0), Pa22Factory.eINSTANCE.createWall());
    state.getEntities().put(pos(1, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getEntities().put(pos(2, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getEntities().put(pos(3, 0), Pa22Factory.eINSTANCE.createWall());
    state.getEntities().put(pos(0, 1), player(0));
    state.getEntities().put(pos(1, 1), box(0));
    state.getEntities().put(pos(3, 1), Pa22Factory.eINSTANCE.createWall());

    String output = render(state);

    assertEquals(Arrays.asList("#.@#", "Aa #"), lines(output));
  }

  @Test
  void renderShowsBoxInsteadOfDestinationMarkerOnOccupiedDestination()
  {
    GameState state = newState(3, 1);
    state.getDestinations().add(pos(1, 0));
    state.getEntities().put(pos(0, 0), Pa22Factory.eINSTANCE.createWall());
    state.getEntities().put(pos(1, 0), box(1));
    state.getEntities().put(pos(2, 0), Pa22Factory.eINSTANCE.createEmpty());

    String output = render(state);

    assertEquals(Arrays.asList("#b."), lines(output));
  }

  @Test
  void renderShowsPlayerInsteadOfDestinationMarkerOnOccupiedDestination()
  {
    GameState state = newState(2, 1);
    state.getDestinations().add(pos(0, 0));
    state.getEntities().put(pos(0, 0), player(2));
    state.getEntities().put(pos(1, 0), Pa22Factory.eINSTANCE.createEmpty());

    String output = render(state);

    assertEquals(Arrays.asList("C."), lines(output));
  }

  @Test
  void renderRendersNullBoardCellsAsSpaces()
  {
    GameState state = newState(3, 2);

    String output = render(state);

    assertEquals(Arrays.asList("   ", "   "), lines(output));
  }
}
