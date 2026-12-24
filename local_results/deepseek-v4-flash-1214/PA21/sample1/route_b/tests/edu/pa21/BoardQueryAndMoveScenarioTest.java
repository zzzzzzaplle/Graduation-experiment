package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import java.io.BufferedReader;
import java.io.StringReader;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class BoardQueryAndMoveScenarioTest
{
  private static GameState loadGame(final String text) throws Exception
  {
    final GameState gameState = GameStateSerializer.loadFrom(new BufferedReader(new StringReader(text)));
    final GameBoard board = gameState.getGameBoard();
    int gems = 0;
    Player player = null;
    for (int r = 0; r < board.getNumRows(); ++r)
    {
      for (int c = 0; c < board.getNumCols(); ++c)
      {
        final Cell cell = board.getBoard()[r][c];
        if (cell instanceof EntityCell)
        {
          final Entity entity = ((EntityCell) cell).getEntity();
          if (entity instanceof Gem)
          {
            ++gems;
          }
          else if (entity instanceof Player)
          {
            player = (Player) entity;
          }
        }
      }
    }
    board.setPlayer(player);
    gameState.setInitialNumOfGems(gems);
    gameState.setMoveStack(Pa21Factory.eINSTANCE.createMoveStack());
    return gameState;
  }

  private static Position position(final int row, final int col)
  {
    final Position p = Pa21Factory.eINSTANCE.createPosition();
    p.setRow(row);
    p.setCol(col);
    return p;
  }

  @Test
  void boardQueriesReturnCellsOrNullAndReflectMoveUndo() throws Exception
  {
    final GameState gameState = loadGame("4\n5\n3\nWWWWW\nWPG.W\nW..MW\nWWWWW\n");
    final GameBoard board = gameState.getGameBoard();

    assertEquals(4, board.getNumRows());
    assertEquals(5, board.getNumCols());

    final EList<Cell> row1 = board.getRow(1);
    assertEquals(5, row1.size());
    assertTrue(row1.get(0) instanceof Wall);
    assertTrue(row1.get(1) instanceof EntityCell);
    assertTrue(((EntityCell) row1.get(2)).getEntity() instanceof Gem);
    assertTrue(row1.get(4) instanceof Wall);

    final EList<Cell> col2 = board.getCol(2);
    assertEquals(4, col2.size());
    assertTrue(((EntityCell) col2.get(1)).getEntity() instanceof Gem);
    assertNull(((EntityCell) col2.get(2)).getEntity());
    assertTrue(col2.get(3) instanceof Wall);

    assertNull(board.getEntityCell2(0, 0));
    assertNull(board.getEntityCell2(3, 0));
    final EntityCell gemCell = board.getEntityCell2(1, 2);
    assertNotNull(gemCell);
    assertEquals(1, gemCell.getPosition().getRow());
    assertEquals(2, gemCell.getPosition().getCol());

    assertNull(board.getEntityCell1(position(0, 0)));
    assertSame(board.getCell1(1, 2), board.getCell2(position(1, 2)));
    assertEquals(1, board.getNumGems());

    final GameController controller = Pa21Factory.eINSTANCE.createGameController();
    controller.setGameState(gameState);

    final MoveResult result = controller.processMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    final Alive alive = (Alive) result;
    assertEquals(1, alive.getCollectedGems().size());
    assertEquals(2, alive.getCollectedGems().get(0).getRow());
    assertEquals(2, alive.getCollectedGems().get(0).getCol());
    assertNull(((EntityCell) board.getCell1(1, 2)).getEntity());
    assertEquals(0, board.getNumGems());
    assertEquals(5, board.getRow(1).size());

    assertTrue(controller.processUndo());
    assertTrue(((EntityCell) board.getCell1(1, 2)).getEntity() instanceof Gem);
    assertTrue(((EntityCell) board.getCell1(1, 1)).getEntity() instanceof Player);
    assertEquals(1, board.getNumGems());
  }
}
