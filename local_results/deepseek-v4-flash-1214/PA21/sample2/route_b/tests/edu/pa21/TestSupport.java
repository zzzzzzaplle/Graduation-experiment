package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.eclipse.emf.common.util.EList;

final class TestSupport
{
  private TestSupport()
  {
  }

  static Position position(final int row, final int col)
  {
    Position p = Pa21Factory.eINSTANCE.createPosition();
    p.setRow(row);
    p.setCol(col);
    return p;
  }

  static GameState newState(final int numLives, final String... rows)
  {
    int numRows = rows.length;
    int numCols = rows[0].length();
    GameBoard board = Pa21Factory.eINSTANCE.createGameBoard();
    board.setNumRows(numRows);
    board.setNumCols(numCols);

    Cell[][] grid = new Cell[numRows][numCols];
    Player player = null;
    int gems = 0;

    for (int r = 0; r < numRows; r++)
    {
      String row = rows[r];
      assertEquals(numCols, row.length(), "row " + r + " must have uniform width");
      for (int c = 0; c < numCols; c++)
      {
        char ch = row.charAt(c);
        Position pos = position(r, c);
        Cell cell;
        switch (ch)
        {
          case 'W':
            Wall wall = Pa21Factory.eINSTANCE.createWall();
            wall.setPosition(pos);
            cell = wall;
            break;
          case 'P':
            EntityCell pc = Pa21Factory.eINSTANCE.createEntityCell();
            pc.setPosition(pos);
            player = Pa21Factory.eINSTANCE.createPlayer();
            pc.setEntity(player);
            cell = pc;
            break;
          case 'G':
            EntityCell gc = Pa21Factory.eINSTANCE.createEntityCell();
            gc.setPosition(pos);
            gc.setEntity(Pa21Factory.eINSTANCE.createGem());
            gems++;
            cell = gc;
            break;
          case 'M':
            EntityCell mc = Pa21Factory.eINSTANCE.createEntityCell();
            mc.setPosition(pos);
            mc.setEntity(Pa21Factory.eINSTANCE.createMine());
            cell = mc;
            break;
          case 'L':
            EntityCell lc = Pa21Factory.eINSTANCE.createEntityCell();
            lc.setPosition(pos);
            lc.setEntity(Pa21Factory.eINSTANCE.createExtraLife());
            cell = lc;
            break;
          case 'S':
            StopCell sc = Pa21Factory.eINSTANCE.createStopCell();
            sc.setPosition(pos);
            cell = sc;
            break;
          default:
            EntityCell empty = Pa21Factory.eINSTANCE.createEntityCell();
            empty.setPosition(pos);
            cell = empty;
            break;
        }
        grid[r][c] = cell;
      }
    }

    board.setBoard(grid);
    board.setPlayer(player);

    GameState state = Pa21Factory.eINSTANCE.createGameState();
    state.setGameBoard(board);
    state.setMoveStack(Pa21Factory.eINSTANCE.createMoveStack());
    state.setNumLives(numLives);
    state.setInitialNumOfGems(gems);
    return state;
  }

  static GameController newController(final GameState state)
  {
    GameController controller = Pa21Factory.eINSTANCE.createGameController();
    controller.setGameState(state);
    return controller;
  }

  static void assertPos(final Position actual, final int row, final int col)
  {
    assertNotNull(actual, "position should not be null");
    assertEquals(row, actual.getRow(), "row");
    assertEquals(col, actual.getCol(), "col");
  }

  static EntityCell entityCellAt(final GameBoard board, final int row, final int col)
  {
    Cell cell = board.getCell1(row, col);
    assertNotNull(cell);
    return (EntityCell) cell;
  }

  static void assertCellHasEntity(final GameBoard board, final int row, final int col,
      final Class<? extends Entity> type)
  {
    EntityCell cell = entityCellAt(board, row, col);
    assertNotNull(cell.getEntity(), "entity expected at (" + row + "," + col + ")");
    assertEquals(type, cell.getEntity().getClass(), "entity type at (" + row + "," + col + ")");
  }

  static void assertCellEmpty(final GameBoard board, final int row, final int col)
  {
    EntityCell cell = entityCellAt(board, row, col);
    assertEquals(null, cell.getEntity(), "expected empty cell at (" + row + "," + col + ")");
  }

  static void assertRowCells(final GameBoard board, final EList<Cell> cells, final int row)
  {
    assertEquals(board.getNumCols(), cells.size());
    for (int c = 0; c < cells.size(); c++)
    {
      assertEquals(board.getCell1(row, c), cells.get(c));
      assertPos(cells.get(c).getPosition(), row, c);
    }
  }
}
