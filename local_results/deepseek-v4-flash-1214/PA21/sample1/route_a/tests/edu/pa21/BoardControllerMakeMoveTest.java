package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class BoardControllerMakeMoveTest {

  @Test
  void test18_board_controller_make_move_01() {
    final GameBoard board = Fixtures.emptyBoard(2, 3);
    final Player player = Fixtures.placePlayer(board, 0, 0);
    Fixtures.placeGem(board, 0, 1);
    final GameBoardController controller = Fixtures.boardControllerWith(board);

    final MoveResult result = controller.makeMove(Direction.RIGHT);
    assertTrue(result instanceof Alive);
    final Alive alive = (Alive) result;
    assertEquals(0, alive.getNewPosition().getRow());
    assertEquals(2, alive.getNewPosition().getCol());

    final List<Position> collected = alive.getCollectedGems();
    assertEquals(1, collected.size());
    assertEquals(0, collected.get(0).getRow());
    assertEquals(1, collected.get(0).getCol());

    assertTrue(Fixtures.cell(board, 0, 1).getEntity() == null);
    assertSame(player, Fixtures.cell(board, 0, 2).getEntity());
  }

  @Test
  void test18_board_controller_make_move_02() {
    final GameBoard board = Fixtures.emptyBoard(2, 3);
    Fixtures.placeWall(board, 0, 0);
    final Player player = Fixtures.placePlayer(board, 0, 1);
    final GameBoardController controller = Fixtures.boardControllerWith(board);

    final MoveResult result = controller.makeMove(Direction.LEFT);
    assertTrue(result instanceof Invalid);
    assertEquals(0, result.getNewPosition().getRow());
    assertEquals(1, result.getNewPosition().getCol());
    assertTrue(board.getBoard()[0][0] instanceof Wall);
    assertSame(player, Fixtures.cell(board, 0, 1).getEntity());
  }

  @Test
  void test18_board_controller_make_move_03() {
    final GameBoard board = Fixtures.emptyBoard(3, 2);
    final Player player = Fixtures.placePlayer(board, 2, 0);
    final StopCell targetStopCell = Pa21Factory.eINSTANCE.createStopCell();
    targetStopCell.setPosition(Fixtures.pos(0, 0));
    board.getBoard()[0][0] = targetStopCell;
    final GameBoardController controller = Fixtures.boardControllerWith(board);

    final MoveResult result = controller.makeMove(Direction.UP);
    assertTrue(result instanceof Alive);
    final Alive alive = (Alive) result;
    assertEquals(0, alive.getNewPosition().getRow());
    assertEquals(0, alive.getNewPosition().getCol());
    assertSame(player, targetStopCell.getEntity());
    assertTrue(alive.getCollectedGems().isEmpty());
  }

  @Test
  void test18_board_controller_make_move_04() {
    final GameBoard board = Fixtures.emptyBoard(3, 2);
    final Player player = Fixtures.placePlayer(board, 0, 0);
    Fixtures.placeGem(board, 1, 0);
    Fixtures.placeMine(board, 2, 0);
    final GameBoardController controller = Fixtures.boardControllerWith(board);

    final MoveResult result = controller.makeMove(Direction.DOWN);
    assertTrue(result instanceof Dead);
    final Dead dead = (Dead) result;
    assertEquals(0, dead.getNewPosition().getRow());
    assertEquals(0, dead.getNewPosition().getCol());
    assertEquals(2, dead.getMinePosition().getRow());
    assertEquals(0, dead.getMinePosition().getCol());
    assertSame(player, Fixtures.cell(board, 0, 0).getEntity());
    assertTrue(Fixtures.cell(board, 1, 0).getEntity() instanceof Gem);
  }
}
