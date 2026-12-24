package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GameStateTest
{
  @Test
  void hasWonIsTrueWhenNoGemsRemain()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "...",
        ".M.",
        "...");
    final GameState state = TestFixtures.state(board, 3);

    assertTrue(state.hasWon());
  }

  @Test
  void hasWonIsFalseWhenGemsRemain()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "...",
        ".G.",
        "...");
    final GameState state = TestFixtures.state(board, 3);

    assertFalse(state.hasWon());
  }

  @Test
  void hasLostIsTrueOnlyForZeroFiniteLives()
  {
    final GameState finiteZero = TestFixtures.state(TestFixtures.boardFromRows("..."), 0);
    final GameState finiteOne = TestFixtures.state(TestFixtures.boardFromRows("..."), 1);
    final GameState unlimited = TestFixtures.state(TestFixtures.boardFromRows("..."), -1);
    final GameState unlimitedOther = TestFixtures.state(TestFixtures.boardFromRows("..."), -7);

    assertTrue(finiteZero.hasLost());
    assertFalse(finiteOne.hasLost());
    assertFalse(unlimited.hasLost());
    assertFalse(unlimitedOther.hasLost());
  }

  @Test
  void getScoreFollowsFormula()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "...",
        ".G.",
        "...");
    final GameState state = TestFixtures.state(board, 3);
    state.setInitialNumOfGems(3);
    state.setNumMoves(2);
    state.setNumDeaths(1);
    state.getMoveStack().setPopCount(1);

    assertEquals(9 + (2 * 10) - 2 - 2 - 4, state.getScore());
  }

  @Test
  void getScoreForFreshBoard()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "..",
        "..");
    final GameState state = TestFixtures.state(board, 3);

    assertEquals(4, state.getScore());
  }

  @Test
  void getScoreCanBeNegative()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "..",
        "..");
    final GameState state = TestFixtures.state(board, 3);
    state.setNumMoves(10);
    state.setNumDeaths(3);
    state.getMoveStack().setPopCount(2);

    assertEquals(4 - 10 - 4 - 12, state.getScore());
  }

  @Test
  void increaseNumLivesIncreasesFiniteLives()
  {
    final GameState state = TestFixtures.state(TestFixtures.boardFromRows("."), 2);

    final int result = state.increaseNumLives(3);

    assertEquals(5, result);
    assertEquals(5, state.getNumLives());
  }

  @Test
  void increaseNumLivesLeavesUnlimitedModeUnchanged()
  {
    final GameState state = TestFixtures.state(TestFixtures.boardFromRows("."), -1);

    final int result = state.increaseNumLives(5);

    assertEquals(-1, result);
    assertEquals(-1, state.getNumLives());
    assertTrue(state.hasUnlimitedLives());
  }

  @Test
  void increaseNumLivesByZeroDoesNotChangeValue()
  {
    final GameState state = TestFixtures.state(TestFixtures.boardFromRows("."), 4);

    assertEquals(4, state.increaseNumLives(0));
    assertEquals(4, state.getNumLives());
  }

  @Test
  void decreaseNumLivesDecreasesFiniteLives()
  {
    final GameState state = TestFixtures.state(TestFixtures.boardFromRows("."), 5);

    final int result = state.decreaseNumLives(2);

    assertEquals(3, result);
    assertEquals(3, state.getNumLives());
  }

  @Test
  void decreaseNumLivesClampsAtZero()
  {
    final GameState state = TestFixtures.state(TestFixtures.boardFromRows("."), 1);

    final int result = state.decreaseNumLives(5);

    assertEquals(0, result);
    assertEquals(0, state.getNumLives());
    assertTrue(state.hasLost());
  }

  @Test
  void decreaseNumLivesPreservesUnlimitedMode()
  {
    final GameState state = TestFixtures.state(TestFixtures.boardFromRows("."), -1);

    final int result = state.decreaseNumLives(3);

    assertEquals(-1, result);
    assertEquals(-1, state.getNumLives());
    assertTrue(state.hasUnlimitedLives());
  }

  @Test
  void decrementNumLivesReducesFiniteLivesByOne()
  {
    final GameState state = TestFixtures.state(TestFixtures.boardFromRows("."), 3);

    assertEquals(2, state.decrementNumLives());
    assertEquals(2, state.getNumLives());
  }

  @Test
  void decrementNumLivesClampsAtZero()
  {
    final GameState state = TestFixtures.state(TestFixtures.boardFromRows("."), 0);

    assertEquals(0, state.decrementNumLives());
    assertEquals(0, state.getNumLives());
  }

  @Test
  void decrementNumLivesPreservesUnlimitedMode()
  {
    final GameState state = TestFixtures.state(TestFixtures.boardFromRows("."), -3);

    assertEquals(-3, state.decrementNumLives());
    assertEquals(-3, state.getNumLives());
  }

  @Test
  void incrementNumMovesIncrementsAndReturnsNewValue()
  {
    final GameState state = TestFixtures.state(TestFixtures.boardFromRows("."), 3);
    state.setNumMoves(4);

    final int result = state.incrementNumMoves();

    assertEquals(5, result);
    assertEquals(5, state.getNumMoves());
  }

  @Test
  void incrementNumDeathsIncrementsAndReturnsNewValue()
  {
    final GameState state = TestFixtures.state(TestFixtures.boardFromRows("."), 3);

    final int result = state.incrementNumDeaths();

    assertEquals(1, result);
    assertEquals(1, state.getNumDeaths());
  }

  @Test
  void hasUnlimitedLivesReflectsNegativeNumLives()
  {
    final GameState state = TestFixtures.state(TestFixtures.boardFromRows("."), -1);
    assertTrue(state.hasUnlimitedLives());

    state.setNumLives(-100);
    assertTrue(state.hasUnlimitedLives());

    state.setNumLives(0);
    assertFalse(state.hasUnlimitedLives());

    state.setNumLives(3);
    assertFalse(state.hasUnlimitedLives());
  }

  @Test
  void getnumLivesReturnsMaxValueForUnlimitedMode()
  {
    final GameState state = TestFixtures.state(TestFixtures.boardFromRows("."), -1);

    assertEquals(Integer.MAX_VALUE, state.getnumLives());
    assertEquals(-1, state.getNumLives());

    state.setNumLives(-8);
    assertEquals(Integer.MAX_VALUE, state.getnumLives());
    assertEquals(-8, state.getNumLives());
  }

  @Test
  void getnumLivesReturnsRawValueForFiniteMode()
  {
    final GameState state = TestFixtures.state(TestFixtures.boardFromRows("."), 3);

    assertEquals(3, state.getnumLives());
    assertEquals(3, state.getNumLives());

    state.setNumLives(0);
    assertEquals(0, state.getnumLives());
  }

  @Test
  void getNumGemsDelegatesToBoard()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "G.G",
        ".M.",
        "L..");
    final GameState state = TestFixtures.state(board, 3);

    assertEquals(2, state.getNumGems());

    ((EntityCell) board.getBoard()[0][0]).setEntity(null);
    assertEquals(1, state.getNumGems());
  }

  @Test
  void getGameBoardViewReturnsViewForSameBoard()
  {
    final GameBoard board = TestFixtures.boardFromRows(
        "..",
        "..");
    final GameState state = TestFixtures.state(board, 3);

    final GameBoardView view = state.getGameBoardView();

    assertNotNull(view);
    assertSame(board, view.getGameBoard());
    assertSame(board, state.getGameBoard());
  }
}
