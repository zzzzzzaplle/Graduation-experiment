package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import java.io.BufferedReader;
import java.io.StringReader;

import org.junit.jupiter.api.Test;

class StopCellMultiMoveUndoScenarioTest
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

  private static void assertPos(final Position position, final int row, final int col)
  {
    assertNotNull(position);
    assertEquals(row, position.getRow());
    assertEquals(col, position.getCol());
  }

  @Test
  void movesStopOnStopCellsAndUndoChainRestoresPlayer() throws Exception
  {
    final GameState gameState = loadGame("3\n5\n3\nWWWWW\nWP.SW\nWWWWW\n");
    assertEquals(0, gameState.getNumGems());
    assertTrue(gameState.hasWon());
    final GameController controller = Pa21Factory.eINSTANCE.createGameController();
    controller.setGameState(gameState);
    final GameBoard board = gameState.getGameBoard();

    final MoveResult first = controller.processMove(Direction.RIGHT);
    assertTrue(first instanceof Alive);
    assertPos(((Alive) first).getOrigPosition(), 1, 1);
    assertPos(first.getNewPosition(), 1, 3);
    assertTrue(board.getCell1(1, 3) instanceof StopCell);
    assertTrue(((EntityCell) board.getCell1(1, 3)).getEntity() instanceof Player);
    assertTrue(board.getCell1(1, 1) instanceof StopCell);
    assertNull(((EntityCell) board.getCell1(1, 1)).getEntity());
    assertEquals(1, gameState.getNumMoves());
    assertEquals(1, gameState.getMoveStack().getMoves().size());

    final MoveResult second = controller.processMove(Direction.LEFT);
    assertTrue(second instanceof Alive);
    assertPos(((Alive) second).getOrigPosition(), 1, 3);
    assertPos(second.getNewPosition(), 1, 1);
    assertTrue(((EntityCell) board.getCell1(1, 1)).getEntity() instanceof Player);
    assertNull(((EntityCell) board.getCell1(1, 3)).getEntity());
    assertEquals(2, gameState.getNumMoves());
    assertEquals(2, gameState.getMoveStack().getMoves().size());

    assertTrue(controller.processUndo());
    assertEquals(1, gameState.getMoveStack().getMoves().size());
    assertEquals(1, gameState.getMoveStack().getPopCount());
    assertTrue(((EntityCell) board.getCell1(1, 3)).getEntity() instanceof Player);
    assertNull(((EntityCell) board.getCell1(1, 1)).getEntity());
    assertEquals(2, gameState.getNumMoves());

    assertTrue(controller.processUndo());
    assertTrue(gameState.getMoveStack().isEmpty());
    assertEquals(2, gameState.getMoveStack().getPopCount());
    assertTrue(((EntityCell) board.getCell1(1, 1)).getEntity() instanceof Player);
    assertNull(((EntityCell) board.getCell1(1, 3)).getEntity());
    assertEquals(2, gameState.getNumMoves());

    assertFalse(controller.processUndo());
    assertEquals(2, gameState.getMoveStack().getPopCount());
    assertEquals(2, gameState.getNumMoves());
    assertEquals(9, gameState.getScore());
  }
}
