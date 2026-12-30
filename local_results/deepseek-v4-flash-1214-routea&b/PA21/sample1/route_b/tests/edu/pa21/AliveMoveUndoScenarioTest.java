package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import java.io.BufferedReader;
import java.io.StringReader;

import org.junit.jupiter.api.Test;

class AliveMoveUndoScenarioTest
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
  void aliveMoveCollectsItemsAndUndoRestoresEverything() throws Exception
  {
    final GameState gameState = loadGame("3\n5\n2\nWWWWW\nWPLGW\nWWWWW\n");
    final GameController controller = Pa21Factory.eINSTANCE.createGameController();
    controller.setGameState(gameState);
    final GameBoard board = gameState.getGameBoard();

    final MoveResult result = controller.processMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    final Alive alive = (Alive) result;

    assertPos(alive.getOrigPosition(), 1, 1);
    assertPos(alive.getNewPosition(), 1, 3);
    assertEquals(1, alive.getCollectedExtraLives().size());
    assertPos(alive.getCollectedExtraLives().get(0), 1, 2);
    assertEquals(1, alive.getCollectedGems().size());
    assertPos(alive.getCollectedGems().get(0), 1, 3);

    assertTrue(((EntityCell) board.getCell1(1, 3)).getEntity() instanceof Player);
    assertNull(((EntityCell) board.getCell1(1, 2)).getEntity());
    assertEquals(3, gameState.getNumLives());
    assertEquals(1, gameState.getNumMoves());
    assertEquals(0, gameState.getNumGems());
    assertTrue(gameState.hasWon());
    assertEquals(1, gameState.getMoveStack().getMoves().size());
    assertSame(alive, gameState.getMoveStack().peek());
    assertEquals(24, gameState.getScore());

    assertTrue(controller.processUndo());
    assertEquals(1, gameState.getMoveStack().getPopCount());
    assertTrue(gameState.getMoveStack().isEmpty());
    assertEquals(2, gameState.getNumLives());
    assertEquals(1, gameState.getNumMoves());

    assertPos(((EntityCell) board.getCell1(1, 1)).getEntity().getOwner().getPosition(), 1, 1);
    assertTrue(((EntityCell) board.getCell1(1, 1)).getEntity() instanceof Player);
    assertTrue(((EntityCell) board.getCell1(1, 2)).getEntity() instanceof ExtraLife);
    assertTrue(((EntityCell) board.getCell1(1, 3)).getEntity() instanceof Gem);
    assertEquals(1, gameState.getNumGems());
    assertFalse(gameState.hasWon());
    assertEquals(12, gameState.getScore());

    assertFalse(controller.processUndo());
    assertEquals(1, gameState.getMoveStack().getPopCount());
    assertEquals(2, gameState.getNumLives());
    assertTrue(((EntityCell) board.getCell1(1, 2)).getEntity() instanceof ExtraLife);
    assertTrue(((EntityCell) board.getCell1(1, 3)).getEntity() instanceof Gem);
  }
}
