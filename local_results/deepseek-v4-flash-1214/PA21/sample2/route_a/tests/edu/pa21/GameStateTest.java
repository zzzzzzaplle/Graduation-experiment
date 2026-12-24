package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameStateTest {

  private Pa21Factory factory;

  @BeforeEach
  void setUp() {
    factory = Pa21Factory.eINSTANCE;
  }

  private Position pos(int row, int col) {
    Position p = factory.createPosition();
    p.setRow(row);
    p.setCol(col);
    return p;
  }

  private Cell entityCell(int row, int col, Entity entity) {
    EntityCell cell = factory.createEntityCell();
    cell.setPosition(pos(row, col));
    cell.setEntity(entity);
    return cell;
  }

  private GameBoard boardWithGems(int rows, int cols, int gemCount) {
    GameBoard board = factory.createGameBoard();
    board.setNumRows(rows);
    board.setNumCols(cols);
    Cell[][] cells = new Cell[rows][cols];
    int remaining = gemCount;
    for (int r = 0; r < rows; r++) {
      for (int c = 0; c < cols; c++) {
        if (remaining > 0) {
          cells[r][c] = entityCell(r, c, factory.createGem());
          remaining--;
        } else {
          cells[r][c] = entityCell(r, c, null);
        }
      }
    }
    board.setBoard(cells);
    return board;
  }

  private GameState stateWithBoard(GameBoard board) {
    GameState state = factory.createGameState();
    state.setGameBoard(board);
    state.setMoveStack(factory.createMoveStack());
    return state;
  }

  @Test
  void hasWon_trueWhenNoGemsRemain() {
    GameState state = stateWithBoard(boardWithGems(2, 2, 0));

    assertTrue(state.hasWon());
  }

  @Test
  void hasWon_falseWhenGemsRemain() {
    GameState state = stateWithBoard(boardWithGems(2, 2, 1));

    assertFalse(state.hasWon());
  }

  @Test
  void hasLost_trueForFiniteZeroLives() {
    GameState state = stateWithBoard(boardWithGems(1, 1, 0));
    state.setNumLives(0);

    assertTrue(state.hasLost());
  }

  @Test
  void hasLost_falseForFinitePositiveLives() {
    GameState state = stateWithBoard(boardWithGems(1, 1, 0));
    state.setNumLives(3);

    assertFalse(state.hasLost());
  }

  @Test
  void hasLost_falseInUnlimitedLivesMode() {
    GameState state = stateWithBoard(boardWithGems(1, 1, 0));
    state.setNumLives(-1);

    assertFalse(state.hasLost());
  }

  @Test
  void getScore_appliesScoringFormula() {
    GameBoard board = boardWithGems(3, 4, 2);
    GameState state = stateWithBoard(board);
    state.setInitialNumOfGems(4);
    state.setNumMoves(5);
    state.setNumDeaths(1);
    state.getMoveStack().setPopCount(2);

    int score = state.getScore();

    assertEquals(3 * 4 + (2 * 10) - 5 - (2 * 2) - (1 * 4), score);
  }

  @Test
  void getScore_zeroPenaltiesAndNoCollectedGemsReturnsBoardSize() {
    GameState state = stateWithBoard(boardWithGems(2, 3, 0));
    state.setInitialNumOfGems(0);

    assertEquals(6, state.getScore());
  }

  @Test
  void increaseNumLives_addsDeltaInFiniteMode() {
    GameState state = stateWithBoard(boardWithGems(1, 1, 0));
    state.setNumLives(2);

    int updated = state.increaseNumLives(3);

    assertEquals(5, updated);
    assertEquals(5, state.getNumLives());
  }

  @Test
  void increaseNumLives_preservesUnlimitedMode() {
    GameState state = stateWithBoard(boardWithGems(1, 1, 0));
    state.setNumLives(-1);

    int updated = state.increaseNumLives(5);

    assertEquals(-1, updated);
    assertEquals(-1, state.getNumLives());
  }

  @Test
  void decreaseNumLives_subtractsDeltaInFiniteMode() {
    GameState state = stateWithBoard(boardWithGems(1, 1, 0));
    state.setNumLives(5);

    int updated = state.decreaseNumLives(2);

    assertEquals(3, updated);
    assertEquals(3, state.getNumLives());
  }

  @Test
  void decreaseNumLives_neverGoesBelowZero() {
    GameState state = stateWithBoard(boardWithGems(1, 1, 0));
    state.setNumLives(1);

    int updated = state.decreaseNumLives(4);

    assertEquals(0, updated);
    assertEquals(0, state.getNumLives());
  }

  @Test
  void decreaseNumLives_preservesUnlimitedMode() {
    GameState state = stateWithBoard(boardWithGems(1, 1, 0));
    state.setNumLives(-1);

    int updated = state.decreaseNumLives(3);

    assertEquals(-1, updated);
    assertEquals(-1, state.getNumLives());
  }

  @Test
  void decrementNumLives_decreasesFiniteLivesByOne() {
    GameState state = stateWithBoard(boardWithGems(1, 1, 0));
    state.setNumLives(3);

    int updated = state.decrementNumLives();

    assertEquals(2, updated);
    assertEquals(2, state.getNumLives());
  }

  @Test
  void decrementNumLives_clampsAtZeroAndLeavesUnlimitedUnchanged() {
    GameState finite = stateWithBoard(boardWithGems(1, 1, 0));
    finite.setNumLives(0);
    assertEquals(0, finite.decrementNumLives());

    GameState unlimited = stateWithBoard(boardWithGems(1, 1, 0));
    unlimited.setNumLives(-1);
    assertEquals(-1, unlimited.decrementNumLives());
  }

  @Test
  void incrementNumMoves_addsOne() {
    GameState state = stateWithBoard(boardWithGems(1, 1, 0));
    state.setNumMoves(4);

    int updated = state.incrementNumMoves();

    assertEquals(5, updated);
    assertEquals(5, state.getNumMoves());
  }

  @Test
  void incrementNumDeaths_addsOne() {
    GameState state = stateWithBoard(boardWithGems(1, 1, 0));
    state.setNumDeaths(2);

    int updated = state.incrementNumDeaths();

    assertEquals(3, updated);
    assertEquals(3, state.getNumDeaths());
  }

  @Test
  void hasUnlimitedLives_trueOnlyForNegativeLives() {
    GameState state = stateWithBoard(boardWithGems(1, 1, 0));
    state.setNumLives(-1);
    assertTrue(state.hasUnlimitedLives());

    state.setNumLives(0);
    assertFalse(state.hasUnlimitedLives());

    state.setNumLives(2);
    assertFalse(state.hasUnlimitedLives());
  }

  @Test
  void getnumLives_mapsUnlimitedToMaxValueOtherwiseFinite() {
    GameState state = stateWithBoard(boardWithGems(1, 1, 0));
    state.setNumLives(-5);
    assertEquals(Integer.MAX_VALUE, state.getnumLives());

    state.setNumLives(4);
    assertEquals(4, state.getnumLives());
  }

  @Test
  void getNumGems_delegatesToGameBoard() {
    GameState state = stateWithBoard(boardWithGems(2, 3, 4));

    assertEquals(4, state.getNumGems());
  }

  @Test
  void getGameBoardView_returnsViewReferencingCurrentBoard() {
    GameBoard board = boardWithGems(2, 2, 1);
    GameState state = stateWithBoard(board);

    GameBoardView view = state.getGameBoardView();

    assertNotNull(view);
    assertSame(board, view.getGameBoard());
    assertSame(board, state.getGameBoard());
  }
}
