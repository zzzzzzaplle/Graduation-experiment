package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import java.io.BufferedReader;
import java.io.StringReader;

import org.junit.jupiter.api.Test;

class InvalidMoveScenarioTest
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
  void invalidMoveLeavesStateThenValidMovesSlide() throws Exception
  {
    final GameState gameState = loadGame("3\n3\n3\nP..\n...\n..G\n");
    final GameController controller = Pa21Factory.eINSTANCE.createGameController();
    controller.setGameState(gameState);
    final GameBoard board = gameState.getGameBoard();

    final MoveResult invalid = controller.processMove(Direction.UP);
    assertTrue(invalid instanceof Invalid);
    assertPos(invalid.getNewPosition(), 0, 0);
    assertEquals(0, gameState.getNumMoves());
    assertEquals(0, gameState.getNumDeaths());
    assertEquals(3, gameState.getNumLives());
    assertTrue(gameState.getMoveStack().isEmpty());
    assertTrue(((EntityCell) board.getCell1(2, 2)).getEntity() instanceof Gem);
    assertEquals(1, gameState.getNumGems());
    assertEquals(9, gameState.getScore());

    final MoveResult down = controller.processMove(Direction.DOWN);
    assertTrue(down instanceof Alive);
    final Alive aliveDown = (Alive) down;
    assertPos(aliveDown.getOrigPosition(), 0, 0);
    assertPos(aliveDown.getNewPosition(), 2, 0);
    assertTrue(aliveDown.getCollectedGems().isEmpty());
    assertTrue(aliveDown.getCollectedExtraLives().isEmpty());
    assertEquals(1, gameState.getNumMoves());
    assertEquals(1, gameState.getMoveStack().getMoves().size());
    assertEquals(8, gameState.getScore());

    final MoveResult right = controller.processMove(Direction.RIGHT);
    assertTrue(right instanceof Alive);
    final Alive aliveRight = (Alive) right;
    assertPos(aliveRight.getOrigPosition(), 2, 0);
    assertPos(aliveRight.getNewPosition(), 2, 2);
    assertEquals(1, aliveRight.getCollectedGems().size());
    assertPos(aliveRight.getCollectedGems().get(0), 2, 2);
    assertEquals(2, gameState.getNumMoves());
    assertEquals(0, gameState.getNumGems());
    assertTrue(gameState.hasWon());
    assertEquals(2, gameState.getMoveStack().getMoves().size());
    assertEquals(17, gameState.getScore());
  }
}
