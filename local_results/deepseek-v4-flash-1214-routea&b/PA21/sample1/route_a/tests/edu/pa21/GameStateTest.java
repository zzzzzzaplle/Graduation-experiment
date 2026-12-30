package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GameStateTest
{
  private Pa21Factory factory;
  private GameState state;

  @BeforeEach
  public void setUp()
  {
    factory = Pa21Factory.eINSTANCE;
    state = factory.createGameState();
    state.setMoveStack(factory.createMoveStack());
  }

  private Position pos(int row, int col)
  {
    Position p = factory.createPosition();
    p.setRow(row);
    p.setCol(col);
    return p;
  }

  private EntityCell entityCell(int row, int col, Entity entity)
  {
    EntityCell cell = factory.createEntityCell();
    cell.setPosition(pos(row, col));
    if (entity != null)
    {
      cell.setEntity(entity);
    }
    return cell;
  }

  private GameBoard boardWithGems(int numRows, int numCols, int[][] gemCoordinates)
  {
    Cell[][] cells = new Cell[numRows][numCols];
    for (int r = 0; r < numRows; r++)
    {
      for (int c = 0; c < numCols; c++)
      {
        cells[r][c] = entityCell(r, c, null);
      }
    }
    for (int[] coordinate : gemCoordinates)
    {
      ((EntityCell) cells[coordinate[0]][coordinate[1]]).setEntity(factory.createGem());
    }
    GameBoard board = factory.createGameBoard();
    board.setNumRows(numRows);
    board.setNumCols(numCols);
    board.setBoard(cells);
    return board;
  }

  @Test
  public void hasWonIsTrueWhenNoGemsRemain()
  {
    state.setGameBoard(boardWithGems(2, 2, new int[0][0]));

    assertTrue(state.hasWon());
  }

  @Test
  public void hasWonIsFalseWhenGemRemains()
  {
    state.setGameBoard(boardWithGems(2, 2, new int[][] {{0, 1}}));

    assertFalse(state.hasWon());
  }

  @Test
  public void hasLostIsFalseInUnlimitedLivesMode()
  {
    state.setNumLives(-1);

    assertTrue(state.hasUnlimitedLives());
    assertFalse(state.hasLost());
  }

  @Test
  public void hasLostIsTrueWhenFiniteLivesReachZero()
  {
    state.setNumLives(0);

    assertFalse(state.hasUnlimitedLives());
    assertTrue(state.hasLost());
  }

  @Test
  public void hasLostIsFalseWhenFiniteLivesPositive()
  {
    state.setNumLives(1);

    assertFalse(state.hasLost());
  }

  @Test
  public void getScoreFollowsFormula()
  {
    state.setGameBoard(boardWithGems(3, 3, new int[][] {{2, 2}}));
    state.setInitialNumOfGems(2);
    state.setNumMoves(3);
    state.setNumDeaths(2);
    state.getMoveStack().setPopCount(1);

    assertEquals(9 + (1 * 10) - 3 - (1 * 2) - (2 * 4), state.getScore());
    assertEquals(6, state.getScore());
    assertEquals(3, state.getNumMoves());
    assertEquals(2, state.getNumDeaths());
    assertEquals(1, state.getMoveStack().getPopCount());
  }

  @Test
  public void getScoreCanBeNegative()
  {
    state.setGameBoard(boardWithGems(1, 1, new int[0][0]));
    state.setInitialNumOfGems(0);
    state.setNumMoves(10);
    state.setNumDeaths(2);
    state.getMoveStack().setPopCount(5);

    assertEquals(1 - 10 - 10 - 8, state.getScore());
    assertTrue(state.getScore() < 0);
  }

  @Test
  public void increaseNumLivesAddsDeltaInFiniteMode()
  {
    state.setNumLives(3);

    assertEquals(5, state.increaseNumLives(2));
    assertEquals(5, state.getNumLives());
  }

  @Test
  public void increaseNumLivesPreservesUnlimitedMode()
  {
    state.setNumLives(-1);

    assertEquals(-1, state.increaseNumLives(4));
    assertEquals(-1, state.getNumLives());
    assertTrue(state.hasUnlimitedLives());
  }

  @Test
  public void decreaseNumLivesReducesButDoesNotGoBelowZero()
  {
    state.setNumLives(5);

    assertEquals(3, state.decreaseNumLives(2));
    assertEquals(3, state.getNumLives());
    assertEquals(0, state.decreaseNumLives(7));
    assertEquals(0, state.getNumLives());
  }

  @Test
  public void decreaseNumLivesPreservesUnlimitedMode()
  {
    state.setNumLives(-1);

    assertEquals(-1, state.decreaseNumLives(3));
    assertEquals(-1, state.getNumLives());
    assertTrue(state.hasUnlimitedLives());
  }

  @Test
  public void decrementNumLivesReducesByOneAndClampsAtZero()
  {
    state.setNumLives(2);

    assertEquals(1, state.decrementNumLives());
    assertEquals(1, state.getNumLives());
    assertEquals(0, state.decrementNumLives());
    assertEquals(0, state.decrementNumLives());
    assertEquals(0, state.getNumLives());
  }

  @Test
  public void decrementNumLivesPreservesUnlimitedMode()
  {
    state.setNumLives(-1);

    assertEquals(-1, state.decrementNumLives());
    assertEquals(-1, state.getNumLives());
  }

  @Test
  public void incrementNumMovesIncrementsCounterByOne()
  {
    state.setNumMoves(4);

    assertEquals(5, state.incrementNumMoves());
    assertEquals(5, state.getNumMoves());
  }

  @Test
  public void incrementNumDeathsIncrementsCounterByOne()
  {
    state.setNumDeaths(2);

    assertEquals(3, state.incrementNumDeaths());
    assertEquals(3, state.getNumDeaths());
  }

  @Test
  public void hasUnlimitedLivesReflectsSignOfNumLives()
  {
    state.setNumLives(-2);
    assertTrue(state.hasUnlimitedLives());

    state.setNumLives(0);
    assertFalse(state.hasUnlimitedLives());

    state.setNumLives(3);
    assertFalse(state.hasUnlimitedLives());
  }

  @Test
  public void getnumLivesReturnsMaxValueForUnlimitedMode()
  {
    state.setNumLives(-1);

    assertEquals(Integer.MAX_VALUE, state.getnumLives());
    assertEquals(-1, state.getNumLives());
  }

  @Test
  public void getnumLivesReturnsRawFiniteValue()
  {
    state.setNumLives(4);
    assertEquals(4, state.getnumLives());

    state.setNumLives(0);
    assertEquals(0, state.getnumLives());
  }

  @Test
  public void getNumGemsDelegatesToGameBoard()
  {
    state.setGameBoard(boardWithGems(2, 2, new int[][] {{0, 0}, {1, 1}}));

    assertEquals(2, state.getNumGems());
  }

  @Test
  public void getGameBoardViewReturnsViewOfSameGameBoard()
  {
    GameBoard board = boardWithGems(1, 1, new int[0][0]);
    state.setGameBoard(board);

    GameBoardView view = state.getGameBoardView();

    assertNotNull(view);
    assertSame(board, view.getGameBoard());
    assertSame(board, state.getGameBoard());
  }
}
