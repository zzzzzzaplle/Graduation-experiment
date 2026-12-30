package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.eclipse.emf.common.util.BasicEList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ConsolePlayerTest
{
  private InputStream originalIn;
  private PrintStream originalOut;

  @BeforeEach
  void captureStreams()
  {
    originalIn = System.in;
    originalOut = System.out;
  }

  @AfterEach
  void restoreStreams()
  {
    System.setIn(originalIn);
    System.setOut(originalOut);
  }

  private void provideInput(String text)
  {
    System.setIn(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
  }

  private ByteArrayOutputStream captureOutput()
  {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    System.setOut(new PrintStream(out));
    return out;
  }

  private JesonMor validGame()
  {
    ConsolePlayer p1 = TestSupport.player("Alice", Color.BLACK);
    ConsolePlayer p2 = TestSupport.player("Bob", Color.RED);
    return TestSupport.game(5, 0, p1, p2);
  }

  @Test
  void readsValidMoveInCoordinateFormat()
  {
    JesonMor game = validGame();
    ConsolePlayer player = TestSupport.player("Alice", Color.BLACK);
    Move expected = TestSupport.move(0, 0, 1, 1);
    BasicEList<Move> available = TestSupport.moveList(expected);
    provideInput("a1->b2\n");
    captureOutput();

    Move result = player.nextMove(game, available);

    assertNotNull(result);
    assertEquals(0, result.getSource().getX());
    assertEquals(0, result.getSource().getY());
    assertEquals(1, result.getDestination().getX());
    assertEquals(1, result.getDestination().getY());
  }

  @Test
  void retriesAfterMalformedAndIllegalInputsThenReturnsValidMove()
  {
    JesonMor game = validGame();
    ConsolePlayer player = TestSupport.player("Alice", Color.BLACK);
    Move expected = TestSupport.move(0, 0, 1, 1);
    BasicEList<Move> available = TestSupport.moveList(expected);
    provideInput("not-a-move\nz9->q7\na1->c3\na1->b2\n");
    ByteArrayOutputStream output = captureOutput();

    Move result = player.nextMove(game, available);

    assertNotNull(result);
    assertEquals(expected.getSource().getX(), result.getSource().getX());
    assertEquals(expected.getSource().getY(), result.getSource().getY());
    assertEquals(expected.getDestination().getX(), result.getDestination().getX());
    assertEquals(expected.getDestination().getY(), result.getDestination().getY());
    assertTrue(output.size() > 0);
  }

  @Test
  void selectsCorrectMoveAmongMultipleAvailableMoves()
  {
    JesonMor game = validGame();
    ConsolePlayer player = TestSupport.player("Alice", Color.BLACK);
    Move m1 = TestSupport.move(0, 0, 1, 0);
    Move m2 = TestSupport.move(2, 2, 2, 3);
    BasicEList<Move> available = TestSupport.moveList(m1, m2);
    provideInput("c3->c4\n");
    captureOutput();

    Move result = player.nextMove(game, available);

    assertNotNull(result);
    assertEquals(2, result.getSource().getX());
    assertEquals(2, result.getSource().getY());
    assertEquals(2, result.getDestination().getX());
    assertEquals(3, result.getDestination().getY());
  }

  @Test
  void nextMoveDoesNotChangeGameState()
  {
    JesonMor game = validGame();
    ConsolePlayer player = TestSupport.player("Alice", Color.BLACK);
    Move expected = TestSupport.move(0, 0, 1, 1);
    BasicEList<Move> available = TestSupport.moveList(expected);
    provideInput("a1->b2\n");
    captureOutput();

    int movesBefore = game.getNumMoves();
    Piece[][] before = TestSupport.copyBoard(game.getBoard(), 5);
    player.nextMove(game, available);

    assertEquals(movesBefore, game.getNumMoves());
    for (int x = 0; x < 5; x++)
    {
      for (int y = 0; y < 5; y++)
      {
        assertEquals(before[x][y], game.getPiece(x, y));
      }
    }
  }
}
