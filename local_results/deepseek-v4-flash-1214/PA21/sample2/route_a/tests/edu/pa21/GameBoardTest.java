package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameBoardTest {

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

  private Cell wall(int row, int col) {
    Wall w = factory.createWall();
    w.setPosition(pos(row, col));
    return w;
  }

  private Cell[][] makeBoard() {
    Cell[][] cells = new Cell[2][3];
    cells[0][0] = entityCell(0, 0, factory.createPlayer());
    cells[0][1] = entityCell(0, 1, factory.createGem());
    cells[0][2] = wall(0, 2);
    cells[1][0] = wall(1, 0);
    cells[1][1] = entityCell(1, 1, factory.createMine());
    cells[1][2] = entityCell(1, 2, factory.createGem());
    return cells;
  }

  private GameBoard makeGameBoard() {
    GameBoard board = factory.createGameBoard();
    board.setNumRows(2);
    board.setNumCols(3);
    board.setBoard(makeBoard());
    return board;
  }

  @Test
  void getRow_returnsCellsInIncreasingColumnOrder() {
    GameBoard board = makeGameBoard();

    EList<Cell> row = board.getRow(0);

    assertEquals(3, row.size());
    assertSame(board.getBoard()[0][0], row.get(0));
    assertSame(board.getBoard()[0][1], row.get(1));
    assertSame(board.getBoard()[0][2], row.get(2));
  }

  @Test
  void getCol_returnsCellsInIncreasingRowOrder() {
    GameBoard board = makeGameBoard();

    EList<Cell> col = board.getCol(1);

    assertEquals(2, col.size());
    assertSame(board.getBoard()[0][1], col.get(0));
    assertSame(board.getBoard()[1][1], col.get(1));
  }

  @Test
  void getCell1_returnsCellAtRowAndColumn() {
    GameBoard board = makeGameBoard();

    assertSame(board.getBoard()[0][1], board.getCell1(0, 1));
    assertSame(board.getBoard()[1][2], board.getCell1(1, 2));
  }

  @Test
  void getCell2_returnsCellAtPosition() {
    GameBoard board = makeGameBoard();

    assertSame(board.getBoard()[0][0], board.getCell2(pos(0, 0)));
    assertSame(board.getBoard()[1][1], board.getCell2(pos(1, 1)));
  }

  @Test
  void getEntityCell2_returnsEntityCellOrNullForWall() {
    GameBoard board = makeGameBoard();

    EntityCell entityCell = board.getEntityCell2(0, 1);
    assertNotNull(entityCell);
    assertSame(board.getBoard()[0][1], entityCell);
    assertNull(board.getEntityCell2(0, 2));
  }

  @Test
  void getEntityCell1_returnsEntityCellOrNullForWall() {
    GameBoard board = makeGameBoard();

    EntityCell entityCell = board.getEntityCell1(pos(1, 2));
    assertNotNull(entityCell);
    assertSame(board.getBoard()[1][2], entityCell);
    assertNull(board.getEntityCell1(pos(1, 0)));
  }

  @Test
  void getNumGems_countsGemEntitiesOnly() {
    GameBoard board = makeGameBoard();

    assertEquals(2, board.getNumGems());
  }

  @Test
  void getNumGems_returnsZeroWhenNoGemsRemain() {
    GameBoard board = factory.createGameBoard();
    board.setNumRows(1);
    board.setNumCols(2);
    Cell[][] cells = new Cell[1][2];
    cells[0][0] = entityCell(0, 0, factory.createPlayer());
    cells[0][1] = wall(0, 1);
    board.setBoard(cells);

    assertEquals(0, board.getNumGems());
  }
}
