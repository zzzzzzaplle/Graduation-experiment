package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GameBoardTest
{
  private Pa21Factory factory;

  @BeforeEach
  public void setUp()
  {
    factory = Pa21Factory.eINSTANCE;
  }

  private Position pos(int row, int col)
  {
    Position p = factory.createPosition();
    p.setRow(row);
    p.setCol(col);
    return p;
  }

  private GameBoard board(Cell[][] cells)
  {
    GameBoard board = factory.createGameBoard();
    board.setNumRows(cells.length);
    board.setNumCols(cells[0].length);
    board.setBoard(cells);
    return board;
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

  private Wall wall(int row, int col)
  {
    Wall wall = factory.createWall();
    wall.setPosition(pos(row, col));
    return wall;
  }

  @Test
  public void getRowReturnsCellsInColumnOrder()
  {
    Cell[][] cells = new Cell[2][3];
    for (int r = 0; r < 2; r++)
    {
      for (int c = 0; c < 3; c++)
      {
        cells[r][c] = entityCell(r, c, null);
      }
    }
    GameBoard board = board(cells);

    EList<Cell> row = board.getRow(1);

    assertEquals(3, row.size());
    for (int c = 0; c < 3; c++)
    {
      assertSame(cells[1][c], row.get(c));
    }
    assertSame(cells[1][0], board.getCell1(1, 0));
  }

  @Test
  public void getColReturnsCellsInRowOrder()
  {
    Cell[][] cells = new Cell[3][2];
    for (int r = 0; r < 3; r++)
    {
      for (int c = 0; c < 2; c++)
      {
        cells[r][c] = entityCell(r, c, null);
      }
    }
    GameBoard board = board(cells);

    EList<Cell> col = board.getCol(1);

    assertEquals(3, col.size());
    for (int r = 0; r < 3; r++)
    {
      assertSame(cells[r][1], col.get(r));
    }
    assertSame(cells[0][1], board.getCell1(0, 1));
  }

  @Test
  public void getCell1ReturnsCellAtRowAndColumn()
  {
    Cell[][] cells = new Cell[2][2];
    cells[0][0] = wall(0, 0);
    cells[0][1] = entityCell(0, 1, null);
    cells[1][0] = entityCell(1, 0, null);
    cells[1][1] = wall(1, 1);
    GameBoard board = board(cells);

    assertSame(cells[0][0], board.getCell1(0, 0));
    assertSame(cells[1][0], board.getCell1(1, 0));
    assertSame(cells[0][1], board.getCell1(0, 1));
    assertSame(cells[1][1], board.getCell1(1, 1));
  }

  @Test
  public void getCell2ReturnsCellAtPosition()
  {
    Cell[][] cells = new Cell[2][2];
    for (int r = 0; r < 2; r++)
    {
      for (int c = 0; c < 2; c++)
      {
        cells[r][c] = entityCell(r, c, null);
      }
    }
    GameBoard board = board(cells);

    assertSame(cells[1][1], board.getCell2(pos(1, 1)));
    assertSame(cells[0][1], board.getCell2(pos(0, 1)));
  }

  @Test
  public void getEntityCell2ReturnsEntityCellAndNullForNonEntityCell()
  {
    Cell[][] cells = new Cell[2][2];
    cells[0][0] = entityCell(0, 0, factory.createGem());
    cells[0][1] = wall(0, 1);
    cells[1][0] = entityCell(1, 0, null);
    cells[1][1] = wall(1, 1);
    GameBoard board = board(cells);

    assertSame(cells[0][0], board.getEntityCell2(0, 0));
    assertSame(cells[1][0], board.getEntityCell2(1, 0));
    assertNull(board.getEntityCell2(0, 1));
    assertNull(board.getEntityCell2(1, 1));
  }

  @Test
  public void getEntityCell1ReturnsEntityCellAndNullForNonEntityCell()
  {
    Cell[][] cells = new Cell[2][2];
    cells[0][0] = entityCell(0, 0, null);
    cells[0][1] = wall(0, 1);
    cells[1][0] = wall(1, 0);
    cells[1][1] = entityCell(1, 1, factory.createGem());
    GameBoard board = board(cells);

    assertSame(cells[0][0], board.getEntityCell1(pos(0, 0)));
    assertSame(cells[1][1], board.getEntityCell1(pos(1, 1)));
    assertNull(board.getEntityCell1(pos(0, 1)));
    assertNull(board.getEntityCell1(pos(1, 0)));
  }

  @Test
  public void getNumGemsCountsOnlyGemsInEntityCells()
  {
    Cell[][] cells = new Cell[2][3];
    cells[0][0] = entityCell(0, 0, factory.createGem());
    cells[0][1] = entityCell(0, 1, factory.createMine());
    cells[0][2] = entityCell(0, 2, factory.createPlayer());
    cells[1][0] = entityCell(1, 0, factory.createGem());
    cells[1][1] = entityCell(1, 1, null);
    cells[1][2] = wall(1, 2);
    GameBoard board = board(cells);

    assertEquals(2, board.getNumGems());
  }

  @Test
  public void getNumGemsReturnsZeroWhenNoGemsPresent()
  {
    Cell[][] cells = new Cell[1][2];
    cells[0][0] = entityCell(0, 0, factory.createMine());
    cells[0][1] = wall(0, 1);
    GameBoard board = board(cells);

    assertEquals(0, board.getNumGems());
  }
}
