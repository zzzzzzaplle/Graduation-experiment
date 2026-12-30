package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

public final class ScenarioTestSupport
{
  private ScenarioTestSupport()
  {
  }

  public static GameState loadState(final int lives, final String... rows)
  {
    final StringBuilder text = new StringBuilder();
    text.append(rows.length).append('\n');
    text.append(rows[0].length()).append('\n');
    if (lives < 0)
    {
      text.append('\n');
    }
    else
    {
      text.append(lives).append('\n');
    }
    for (final String row : rows)
    {
      text.append(row).append('\n');
    }

    final GameState state;
    try
    {
      state = GameStateSerializer.loadFrom(new BufferedReader(new StringReader(text.toString())));
    }
    catch (final IOException e)
    {
      throw new RuntimeException(e);
    }

    state.setMoveStack(Pa21Factory.eINSTANCE.createMoveStack());

    final Cell[][] board = state.getGameBoard().getBoard();
    int gems = 0;
    Player player = null;
    for (int r = 0; r < state.getGameBoard().getNumRows(); r++)
    {
      for (int c = 0; c < state.getGameBoard().getNumCols(); c++)
      {
        final Cell cell = board[r][c];
        if (cell instanceof EntityCell)
        {
          final Entity entity = ((EntityCell) cell).getEntity();
          if (entity instanceof Player)
          {
            player = (Player) entity;
          }
          else if (entity instanceof Gem)
          {
            gems++;
          }
        }
      }
    }
    state.setInitialNumOfGems(gems);
    if (player != null)
    {
      state.getGameBoard().setPlayer(player);
    }
    return state;
  }

  public static GameController controllerFor(final GameState state)
  {
    final GameController controller = Pa21Factory.eINSTANCE.createGameController();
    controller.setGameState(state);
    return controller;
  }

  public static Entity entityAt(final GameState state, final int row, final int col)
  {
    final Cell cell = state.getGameBoard().getBoard()[row][col];
    if (cell instanceof EntityCell)
    {
      return ((EntityCell) cell).getEntity();
    }
    return null;
  }

  public static void assertPosition(final int row, final int col, final Position position)
  {
    assertNotNull(position);
    assertEquals(row, position.getRow());
    assertEquals(col, position.getCol());
  }
}
