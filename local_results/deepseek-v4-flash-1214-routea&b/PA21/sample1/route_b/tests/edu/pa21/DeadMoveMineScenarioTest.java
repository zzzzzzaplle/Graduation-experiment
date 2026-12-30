package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import java.io.BufferedReader;
import java.io.StringReader;

import org.junit.jupiter.api.Test;

class DeadMoveMineScenarioTest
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
  void deadMoveDoesNotCollectPendingItemsAndPenalizesState() throws Exception
  {
    final GameState gameState = loadGame("3\n6\n3\nWWWWWW\nWPGLMW\nWWWWWW\n");
    assertEquals(1, gameState.getNumGems());
    final GameController controller = Pa21Factory.eINSTANCE.createGameController();
    controller.setGameState(gameState);
    final GameBoard board = gameState.getGameBoard();

    final MoveResult result = controller.processMove(Direction.RIGHT);
    assertTrue(result instanceof Dead);
    final Dead dead = (Dead) result;
    assertPos(dead.getOrigPosition(), 1, 1);
    assertPos(dead.getNewPosition(), 1, 1);
    assertPos(dead.getMinePosition(), 1, 4);

    assertTrue(((EntityCell) board.getCell1(1, 1)).getEntity() instanceof Player);
    assertTrue(((EntityCell) board.getCell1(1, 2)).getEntity() instanceof Gem);
    assertTrue(((EntityCell) board.getCell1(1, 3)).getEntity() instanceof ExtraLife);
    assertEquals(1, gameState.getNumGems());

    assertEquals(1, gameState.getNumMoves());
    assertEquals(1, gameState.getNumDeaths());
    assertEquals(2, gameState.getNumLives());
    assertFalse(gameState.hasWon());
    assertFalse(gameState.hasLost());

    final MoveStack stack = gameState.getMoveStack();
    assertTrue(stack.isEmpty());
    assertEquals(0, stack.getPopCount());
    assertEquals(13, gameState.getScore());

    assertFalse(controller.processUndo());
    assertEquals(1, gameState.getNumMoves());
    assertEquals(1, gameState.getNumDeaths());
    assertEquals(2, gameState.getNumLives());
    assertTrue(((EntityCell) board.getCell1(1, 2)).getEntity() instanceof Gem);
  }
}
