package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;

import org.junit.jupiter.api.Test;

public class TerminalRenderingEngineTest
{
  private final Pa22Factory factory = Pa22Factory.eINSTANCE;

  private Position position(int x, int y)
  {
    Position p = factory.createPosition();
    p.setX(x);
    p.setY(y);
    return p;
  }

  private String render(GameState state)
  {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    PrintStream stream = new PrintStream(bytes, true, StandardCharsets.UTF_8);
    TerminalRenderingEngine engine = factory.createTerminalRenderingEngine();
    engine.setOutputStream(stream);

    engine.render(state);
    stream.flush();
    return bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
  }

  @Test
  public void render_writesExactGridWithSymbolsDestinationsAndAbsentCells()
  {
    GameState state = factory.createGameState();
    state.setBoardWidth(3);
    state.setBoardHeight(2);
    state.setEntities(new HashMap<Position, Entity>());
    state.getDestinations().add(position(2, 0));
    state.getDestinations().add(position(1, 1));

    Position wallPos = position(0, 0);
    Position playerPos = position(1, 0);
    Position boxPos = position(2, 0);
    Position emptyPos = position(0, 1);
    Position destPos = position(1, 1);

    Wall wall = factory.createWall();
    Player p = factory.createPlayer();
    p.setId(0);
    Box b = factory.createBox();
    b.setPlayerId(0);
    Empty empty = factory.createEmpty();
    Empty destEmpty = factory.createEmpty();

    state.getEntities().put(wallPos, wall);
    state.getEntities().put(playerPos, p);
    state.getEntities().put(boxPos, b);
    state.getEntities().put(emptyPos, empty);
    state.getEntities().put(destPos, destEmpty);

    String output = render(state);

    assertEquals("#Aa\n.@ \n", output);
    assertSame(wall, state.getEntity(wallPos));
    assertSame(p, state.getEntity(playerPos));
    assertSame(b, state.getEntity(boxPos));
    assertSame(empty, state.getEntity(emptyPos));
    assertSame(destEmpty, state.getEntity(destPos));
    assertEquals(3, state.getBoardWidth());
    assertEquals(2, state.getBoardHeight());
  }

  @Test
  public void render_usesCaseEncodedLettersForDifferentPlayerAndBoxIds()
  {
    GameState state = factory.createGameState();
    state.setBoardWidth(5);
    state.setBoardHeight(1);
    state.setEntities(new HashMap<Position, Entity>());

    Player p = factory.createPlayer();
    p.setId(25);
    Box box25 = factory.createBox();
    box25.setPlayerId(25);
    Box box1 = factory.createBox();
    box1.setPlayerId(1);

    state.getEntities().put(position(0, 0), p);
    state.getEntities().put(position(1, 0), box25);
    state.getEntities().put(position(2, 0), box1);
    state.getEntities().put(position(3, 0), factory.createEmpty());

    String output = render(state);

    assertEquals("Zzb. \n", output);
  }

  @Test
  public void render_rendersEmptyDestinationAsAtSignAndEmptyAsDot()
  {
    GameState state = factory.createGameState();
    state.setBoardWidth(2);
    state.setBoardHeight(1);
    state.setEntities(new HashMap<Position, Entity>());
    state.getDestinations().add(position(1, 0));
    state.getEntities().put(position(0, 0), factory.createEmpty());
    state.getEntities().put(position(1, 0), factory.createEmpty());

    String output = render(state);

    assertEquals(".@\n", output);
  }
}
