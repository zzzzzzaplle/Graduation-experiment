package edu.pa21;

import static edu.pa21.Pa21TestSupport.board;
import static edu.pa21.Pa21TestSupport.state;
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
    GameState state = state(board("P.."), 3, 0);

    assertTrue(state.hasWon());
  }

  @Test
  void hasWonIsFalseWhenGemsRemain()
  {
    GameState state = state(board("PG."), 3, 1);

    assertFalse(state.hasWon());
  }

  @Test
  void hasLostWhenFiniteLivesReachZero()
  {
    GameState zeroLives = state(board("P.."), 0, 0);
    GameState threeLives = state(board("P.."), 3, 0);

    assertTrue(zeroLives.hasLost());
    assertFalse(threeLives.hasLost());
  }

  @Test
  void hasLostIsFalseWhenLivesAreNegativeUnlimited()
  {
    GameState unlimited = state(board("P.."), -1, 0);

    assertFalse(unlimited.hasLost());
  }

  @Test
  void getScoreUsesBoardSizeCollectedGemsMovesUndoesAndDeaths()
  {
    GameState state = state(board(
      "P..",
      "G.."), 3, 4);
    state.setNumMoves(2);
    state.setNumDeaths(1);
    state.getMoveStack().setPopCount(1);

    assertEquals(28, state.getScore());
  }

  @Test
  void getScoreEqualsBoardSizeWithNoActivity()
  {
    GameState state = state(board(
      "P...",
      "....",
      "...."), 3, 0);

    assertEquals(12, state.getScore());
  }

  @Test
  void getScoreMayBeNegativeAndDoesNotModifyState()
  {
    GameState state = state(board("P.."), 3, 0);
    state.setNumMoves(20);
    state.setNumDeaths(2);
    state.getMoveStack().setPopCount(3);

    int score = state.getScore();

    assertEquals(3 - 20 - 6 - 8, score);
    assertEquals(20, state.getNumMoves());
    assertEquals(2, state.getNumDeaths());
    assertEquals(3, state.getMoveStack().getPopCount());
  }

  @Test
  void increaseNumLivesInFiniteMode()
  {
    GameState state = state(board("P.."), 3, 0);

    int result = state.increaseNumLives(2);

    assertEquals(5, result);
    assertEquals(5, state.getNumLives());
    assertFalse(state.hasUnlimitedLives());
  }

  @Test
  void increaseNumLivesWithZeroDeltaKeepsValue()
  {
    GameState state = state(board("P.."), 3, 0);

    assertEquals(3, state.increaseNumLives(0));
    assertEquals(3, state.getNumLives());
  }

  @Test
  void increaseNumLivesDoesNotChangeUnlimitedMode()
  {
    GameState state = state(board("P.."), -1, 0);

    int result = state.increaseNumLives(5);

    assertEquals(-1, result);
    assertEquals(-1, state.getNumLives());
    assertTrue(state.hasUnlimitedLives());
  }

  @Test
  void decreaseNumLivesInFiniteMode()
  {
    GameState state = state(board("P.."), 5, 0);

    int result = state.decreaseNumLives(2);

    assertEquals(3, result);
    assertEquals(3, state.getNumLives());
  }

  @Test
  void decreaseNumLivesNeverGoesBelowZero()
  {
    GameState state = state(board("P.."), 2, 0);

    int result = state.decreaseNumLives(5);

    assertEquals(0, result);
    assertEquals(0, state.getNumLives());
    assertTrue(state.hasLost());
  }

  @Test
  void decreaseNumLivesDoesNotChangeUnlimitedMode()
  {
    GameState state = state(board("P.."), -1, 0);

    int result = state.decreaseNumLives(3);

    assertEquals(-1, result);
    assertEquals(-1, state.getNumLives());
    assertFalse(state.hasLost());
  }

  @Test
  void decrementNumLivesReducesFiniteLivesByOne()
  {
    GameState state = state(board("P.."), 2, 0);

    int result = state.decrementNumLives();

    assertEquals(1, result);
    assertEquals(1, state.getNumLives());
  }

  @Test
  void decrementNumLivesFloorsAtZero()
  {
    GameState state = state(board("P.."), 0, 0);

    int result = state.decrementNumLives();

    assertEquals(0, result);
    assertEquals(0, state.getNumLives());
  }

  @Test
  void decrementNumLivesDoesNotChangeUnlimitedMode()
  {
    GameState state = state(board("P.."), -1, 0);

    int result = state.decrementNumLives();

    assertEquals(-1, result);
    assertEquals(-1, state.getNumLives());
  }

  @Test
  void incrementNumMovesIncrementsAndReturnsNewValue()
  {
    GameState state = state(board("P.."), 3, 0);
    state.setNumMoves(4);

    int result = state.incrementNumMoves();

    assertEquals(5, result);
    assertEquals(5, state.getNumMoves());
    assertEquals(0, state.getNumDeaths());
  }

  @Test
  void incrementNumDeathsIncrementsAndReturnsNewValue()
  {
    GameState state = state(board("P.."), 3, 0);
    state.setNumDeaths(1);

    int result = state.incrementNumDeaths();

    assertEquals(2, result);
    assertEquals(2, state.getNumDeaths());
    assertEquals(0, state.getNumMoves());
  }

  @Test
  void hasUnlimitedLivesIsTrueForAnyNegativeValue()
  {
    GameState minusOne = state(board("P.."), -1, 0);
    GameState minusFive = state(board("P.."), -5, 0);
    GameState zero = state(board("P.."), 0, 0);
    GameState positive = state(board("P.."), 2, 0);

    assertTrue(minusOne.hasUnlimitedLives());
    assertTrue(minusFive.hasUnlimitedLives());
    assertFalse(zero.hasUnlimitedLives());
    assertFalse(positive.hasUnlimitedLives());
  }

  @Test
  void getnumLivesReturnsMaxValueInUnlimitedMode()
  {
    GameState unlimited = state(board("P.."), -1, 0);
    GameState otherUnlimited = state(board("P.."), -7, 0);

    assertEquals(Integer.MAX_VALUE, unlimited.getnumLives());
    assertEquals(Integer.MAX_VALUE, otherUnlimited.getnumLives());
    assertFalse(otherUnlimited.getNumLives() >= 0);
  }

  @Test
  void getnumLivesReturnsRawValueInFiniteMode()
  {
    GameState state = state(board("P.."), 3, 0);

    assertEquals(3, state.getnumLives());
  }

  @Test
  void getNumGemsDelegatesToGameBoard()
  {
    GameState state = state(board(
      "PG.",
      "G.M"), 3, 2);

    assertEquals(2, state.getNumGems());
  }

  @Test
  void getNumGemsReturnsZeroForBoardWithoutGems()
  {
    GameState state = state(board("PM."), 3, 0);

    assertEquals(0, state.getNumGems());
  }

  @Test
  void getGameBoardViewReturnsViewForCurrentGameBoard()
  {
    GameState state = state(board("P.."), 3, 0);

    GameBoardView view = state.getGameBoardView();

    assertNotNull(view);
    assertSame(state.getGameBoard(), view.getGameBoard());
  }
}
