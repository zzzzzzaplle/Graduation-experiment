package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GameBoardGetEntityCellByCoordinatesTest {

  @Test
  void test08_game_board_get_entity_cell_by_coordinates_01() {
    final GameBoard board = Fixtures.emptyBoard(1, 3);
    Fixtures.placeGem(board, 0, 1);
    Fixtures.placeWall(board, 0, 2);

    final EntityCell result = board.getEntityCell2(0, 2);
    assertNull(result);
  }

  @Test
  void test08_game_board_get_entity_cell_by_coordinates_02() {
    final GameBoard board = Fixtures.emptyBoard(1, 3);
    Fixtures.placeGem(board, 0, 1);
    Fixtures.placeWall(board, 0, 2);

    final EntityCell result = board.getEntityCell2(0, 1);
    assertSame(board.getBoard()[0][1], result);
    assertTrue(result.getEntity() instanceof Gem);
  }
}
