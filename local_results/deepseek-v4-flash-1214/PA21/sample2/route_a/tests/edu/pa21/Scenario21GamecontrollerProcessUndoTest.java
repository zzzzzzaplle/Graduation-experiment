package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class Scenario21GamecontrollerProcessUndoTest {

  private Cell[][] emptyCells(int rows, int cols) {
    Cell[][] cells = new Cell[rows][cols];
    for (int r = 0; r < rows; r++) {
      for (int c = 0; c < cols; c++) {
        cells[r][c] = TestSupport.entityCell(r, c, null);
      }
    }
    return cells;
  }

  @Test
  void test21_gamecontroller_process_undo_01() {
    // 21_gamecontroller_process_undo-01
    Cell[][] cells = emptyCells(3, 4);
    Player player = TestSupport.F.createPlayer();
    Gem gem = TestSupport.F.createGem();
    cells[0][0] = TestSupport.entityCell(0, 0, player);
    EntityCell gemCell = TestSupport.entityCell(0, 1, gem);
    cells[0][1] = gemCell;
    GameBoard board = TestSupport.board(3, 4, cells);
    board.setPlayer(player);
    GameState gameState = TestSupport.state(board, 3, 0);
    GameController controller = TestSupport.controller(gameState);

    MoveResult result = controller.processMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    assertEquals(null, gemCell.getEntity());
    assertFalse(gameState.getMoveStack().isEmpty());
    int movesAfterMove = gameState.getNumMoves();

    assertTrue(controller.processUndo());
    assertSame(player, ((EntityCell) cells[0][0]).getEntity());
    assertSame(cells[0][0], player.getOwner());
    assertTrue(gemCell.getEntity() instanceof Gem);
    assertEquals(1, gameState.getMoveStack().getPopCount());
    assertEquals(movesAfterMove, gameState.getNumMoves());
  }

  @Test
  void test21_gamecontroller_process_undo_02() {
    // 21_gamecontroller_process_undo-02
    Cell[][] cells = emptyCells(3, 4);
    Player player = TestSupport.F.createPlayer();
    ExtraLife extraLife = TestSupport.F.createExtraLife();
    cells[0][0] = TestSupport.entityCell(0, 0, player);
    EntityCell extraLifeCell = TestSupport.entityCell(0, 1, extraLife);
    cells[0][1] = extraLifeCell;
    GameBoard board = TestSupport.board(3, 4, cells);
    board.setPlayer(player);
    GameState gameState = TestSupport.state(board, 3, 0);
    GameController controller = TestSupport.controller(gameState);

    MoveResult result = controller.processMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    Alive alive = (Alive) result;
    int livesAfterMove = gameState.getNumLives();
    assertEquals(3 + alive.getCollectedExtraLives().size(), livesAfterMove);
    assertEquals(null, extraLifeCell.getEntity());
    int livesAfterUndo = livesAfterMove - alive.getCollectedExtraLives().size();

    assertTrue(controller.processUndo());
    assertSame(player, ((EntityCell) cells[0][0]).getEntity());
    assertSame(cells[0][0], player.getOwner());
    assertTrue(extraLifeCell.getEntity() instanceof ExtraLife);
    assertEquals(livesAfterUndo, gameState.getNumLives());
    assertEquals(3, gameState.getNumLives());
    assertEquals(1, gameState.getMoveStack().getPopCount());
  }

  @Test
  void test21_gamecontroller_process_undo_03() {
    // 21_gamecontroller_process_undo-03
    Cell[][] cells = emptyCells(2, 2);
    Player player = TestSupport.F.createPlayer();
    cells[0][0] = TestSupport.entityCell(0, 0, player);
    GameBoard board = TestSupport.board(2, 2, cells);
    board.setPlayer(player);
    GameState gameState = TestSupport.state(board, 3, 0);
    gameState.setNumMoves(2);
    gameState.setNumDeaths(1);
    GameController controller = TestSupport.controller(gameState);

    assertFalse(controller.processUndo());
    assertSame(player, ((EntityCell) cells[0][0]).getEntity());
    assertEquals(2, gameState.getNumMoves());
    assertEquals(1, gameState.getNumDeaths());
    assertEquals(3, gameState.getNumLives());
    assertEquals(0, gameState.getMoveStack().getPopCount());
    assertTrue(gameState.getMoveStack().isEmpty());
  }
}
