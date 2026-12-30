package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import java.io.BufferedReader;
import java.io.StringReader;

import org.junit.jupiter.api.Test;

class UnlimitedLivesScenarioTest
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
  void unlimitedLivesModeIgnoresDeathAndLifeChanges() throws Exception
  {
    final GameState gameState = loadGame("3\n4\n\nWWWW\nWPMW\nWWWW\n");
    assertTrue(gameState.hasUnlimitedLives());
    assertEquals(-1, gameState.getNumLives());
    assertEquals(Integer.MAX_VALUE, gameState.getnumLives());
    assertFalse(gameState.hasLost());

    final GameController controller = Pa21Factory.eINSTANCE.createGameController();
    controller.setGameState(gameState);
    final GameBoard board = gameState.getGameBoard();

    final MoveResult result = controller.processMove(Direction.RIGHT);
    assertTrue(result instanceof Dead);
    final Dead dead = (Dead) result;
    assertPos(dead.getOrigPosition(), 1, 1);
    assertPos(dead.getNewPosition(), 1, 1);
    assertPos(dead.getMinePosition(), 1, 2);

    assertEquals(1, gameState.getNumMoves());
    assertEquals(1, gameState.getNumDeaths());
    assertEquals(-1, gameState.getNumLives());
    assertEquals(Integer.MAX_VALUE, gameState.getnumLives());
    assertTrue(gameState.hasUnlimitedLives());
    assertFalse(gameState.hasLost());
    assertTrue(gameState.getMoveStack().isEmpty());
    assertTrue(((EntityCell) board.getCell1(1, 1)).getEntity() instanceof Player);
    assertEquals(7, gameState.getScore());

    assertEquals(-1, gameState.increaseNumLives(3));
    assertEquals(-1, gameState.getNumLives());
    assertEquals(Integer.MAX_VALUE, gameState.getnumLives());
    assertEquals(-1, gameState.decreaseNumLives(2));
    assertEquals(-1, gameState.getNumLives());
    assertEquals(Integer.MAX_VALUE, gameState.getnumLives());
    assertEquals(-1, gameState.decrementNumLives());
    assertEquals(-1, gameState.getNumLives());
    assertTrue(gameState.hasUnlimitedLives());
    assertFalse(gameState.hasLost());
  }
}
