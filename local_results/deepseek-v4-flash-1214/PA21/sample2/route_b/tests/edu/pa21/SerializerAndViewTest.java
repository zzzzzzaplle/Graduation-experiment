package edu.pa21;

import static edu.pa21.TestSupport.assertCellEmpty;
import static edu.pa21.TestSupport.assertCellHasEntity;
import static edu.pa21.TestSupport.assertPos;
import static edu.pa21.TestSupport.newController;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.io.StringWriter;

import org.junit.jupiter.api.Test;

class SerializerAndViewTest
{
  @Test
  void loadViewMoveAndSaveRoundTrip() throws Exception
  {
    String text = "4\n5\n2\nWWWWW\nWP.G.\nW.M..\nWWWWW\n";
    GameState state = GameStateSerializer.loadFrom(new BufferedReader(new StringReader(text)));
    GameBoard board = state.getGameBoard();

    assertEquals(4, board.getNumRows());
    assertEquals(5, board.getNumCols());
    assertEquals(2, state.getNumLives());
    assertFalse(state.hasUnlimitedLives());
    assertEquals(1, board.getNumGems());
    assertFalse(state.hasWon());

    Player loadedPlayer = null;
    for (int r = 0; r < board.getNumRows(); r++)
    {
      for (int c = 0; c < board.getNumCols(); c++)
      {
        Cell cell = board.getBoard()[r][c];
        if (cell instanceof EntityCell && ((EntityCell) cell).getEntity() instanceof Player)
        {
          loadedPlayer = (Player) ((EntityCell) cell).getEntity();
        }
      }
    }
    assertNotNull(loadedPlayer);
    board.setPlayer(loadedPlayer);
    state.setInitialNumOfGems(1);

    GameBoardView view = state.getGameBoardView();
    assertNotNull(view);
    assertSame(board, view.getGameBoard());

    ByteArrayOutputStream captured = new ByteArrayOutputStream();
    PrintStream originalOut = System.out;
    System.setOut(new PrintStream(captured, true, "UTF-8"));
    try
    {
      view.output(false);
    }
    finally
    {
      System.setOut(originalOut);
    }
    String rendered = captured.toString("UTF-8").replace("\r\n", "\n");
    assertEquals("WWWWW\nW@.*.\nW.X..\nWWWWW\n", rendered);

    GameController controller = newController(state);
    MoveResult result = controller.processMove(Direction.RIGHT);
    assertInstanceOf(Alive.class, result);
    Alive alive = (Alive) result;
    assertPos(alive.getOrigPosition(), 1, 1);
    assertPos(alive.getNewPosition(), 1, 4);
    assertEquals(1, alive.getCollectedGems().size());
    assertPos(alive.getCollectedGems().get(0), 1, 3);

    assertSame(loadedPlayer, TestSupport.entityCellAt(board, 1, 4).getEntity());
    assertCellEmpty(board, 1, 3);
    assertCellHasEntity(board, 2, 2, Mine.class);
    assertEquals(1, state.getNumMoves());
    assertEquals(2, state.getNumLives());
    assertEquals(0, state.getNumGems());
    assertTrue(state.hasWon());
    assertEquals(20 + 10 - 1, state.getScore());

    StringWriter out = new StringWriter();
    BufferedWriter writer = new BufferedWriter(out);
    GameStateSerializer.writeTo(state, writer);
    writer.flush();
    String saved = out.toString().replace("\r\n", "\n");
    assertEquals("4\n5\n2\nWWWWW\nWS..P\nW.M..\nWWWWW\n", saved);
  }

  @Test
  void loadAndSaveUnlimitedLivesState() throws Exception
  {
    String text = "2\n3\n\nWWW\nWP.\n";
    GameState state = GameStateSerializer.loadFrom(new BufferedReader(new StringReader(text)));
    GameBoard board = state.getGameBoard();

    assertEquals(2, board.getNumRows());
    assertEquals(3, board.getNumCols());
    assertEquals(-1, state.getNumLives());
    assertTrue(state.hasUnlimitedLives());
    assertEquals(Integer.MAX_VALUE, state.getnumLives());
    assertEquals(0, board.getNumGems());
    assertTrue(state.hasWon());

    StringWriter out = new StringWriter();
    BufferedWriter writer = new BufferedWriter(out);
    GameStateSerializer.writeTo(state, writer);
    writer.flush();
    assertEquals("2\n3\n\nWWW\nWP.\n", out.toString().replace("\r\n", "\n"));
  }
}
