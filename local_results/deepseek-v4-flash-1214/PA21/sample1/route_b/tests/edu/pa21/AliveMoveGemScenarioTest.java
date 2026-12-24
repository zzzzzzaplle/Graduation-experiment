package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import java.io.BufferedReader;
import java.io.StringReader;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class AliveMoveGemScenarioTest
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
  void aliveMoveCollectsGemAndWins() throws Exception
  {
    final GameState gameState = loadGame("3\n5\n3\nWWWWW\nWPG.W\nWWWWW\n");
    assertEquals(1, gameState.getNumGems());
    assertFalse(gameState.hasWon());
    assertFalse(gameState.hasLost());

    final GameController controller = Pa21Factory.eINSTANCE.createGameController();
    controller.setGameState(gameState);

    final MoveResult result = controller.processMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    final Alive alive = (Alive) result;

    assertPos(alive.getOrigPosition(), 1, 1);
    assertPos(alive.getNewPosition(), 1, 3);
    assertEquals(1, alive.getCollectedGems().size());
    assertPos(alive.getCollectedGems().get(0), 1, 2);
    assertTrue(alive.getCollectedExtraLives().isEmpty());

    final GameBoard board = gameState.getGameBoard();
    final Cell destination = board.getCell1(1, 3);
    assertTrue(destination instanceof EntityCell);
    assertTrue(((EntityCell) destination).getEntity() instanceof Player);
    assertPos(((EntityCell) destination).getEntity().getOwner().getPosition(), 1, 3);
    assertNull(((EntityCell) board.getCell1(1, 2)).getEntity());

    assertEquals(1, gameState.getNumMoves());
    assertEquals(0, gameState.getNumDeaths());
    assertEquals(3, gameState.getNumLives());
    assertEquals(0, gameState.getNumGems());
    assertTrue(gameState.hasWon());
    assertFalse(gameState.hasLost());

    final MoveStack stack = gameState.getMoveStack();
    assertFalse(stack.isEmpty());
    assertSame(alive, stack.peek());
    assertEquals(1, stack.getMoves().size());
    assertEquals(0, stack.getPopCount());

    assertEquals(24, gameState.getScore());
  }
}
