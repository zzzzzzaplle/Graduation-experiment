package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class MapTest
{
  private final Pa19Factory factory = Pa19Factory.eINSTANCE;
  private final Pa19Helper helper = factory.createPa19Helper();

  private Coordinate coord(int row, int col)
  {
    Coordinate c = factory.createCoordinate();
    c.setRow(row);
    c.setCol(col);
    return c;
  }

  private Pipe pipe(PipeShape shape)
  {
    Pipe p = factory.createPipe();
    p.setShape(shape);
    p.setFilled(false);
    return p;
  }

  private Map newMap(int rows, int cols, Cell[][] cells)
  {
    Map map = factory.createMap();
    map.setRows(rows);
    map.setCols(cols);
    map.setCell(cells);
    for (int r = 0; r < rows; r++)
    {
      for (int c = 0; c < cols; c++)
      {
        if (cells[r][c] instanceof TerminationCell)
        {
          TerminationCell tc = (TerminationCell) cells[r][c];
          if (tc.getType() == TerminationType.SOURCE)
          {
            map.setSourceCell(tc);
          }
          else if (tc.getType() == TerminationType.SINK)
          {
            map.setSinkCell(tc);
          }
        }
      }
    }
    return map;
  }

  private Cell[][] gridWithWallsAndFillable(int rows, int cols)
  {
    Cell[][] cells = new Cell[rows][cols];
    for (int r = 0; r < rows; r++)
    {
      for (int c = 0; c < cols; c++)
      {
        if (r == 0 || r == rows - 1 || c == 0 || c == cols - 1)
        {
          cells[r][c] = helper.createWall(coord(r, c));
        }
        else
        {
          cells[r][c] = helper.createFillableCell(coord(r, c), null);
        }
      }
    }
    return cells;
  }

  private Cell[][] waterGrid(int rows, int cols)
  {
    Cell[][] cells = gridWithWallsAndFillable(rows, cols);
    return cells;
  }

  @Test
  void tryPlacePipeSucceedsOnEmptyFillableCell()
  {
    Cell[][] cells = gridWithWallsAndFillable(3, 3);
    Map map = newMap(3, 3, cells);
    Pipe p = pipe(PipeShape.HORIZONTAL);

    assertTrue(map.tryPlacePipe(1, 1, p));
    assertSame(p, ((FillableCell) map.getCell()[1][1]).getPipe());
  }

  @Test
  void tryPlacePipeFailsOutsidePlayableArea()
  {
    Cell[][] cells = gridWithWallsAndFillable(3, 3);
    Map map = newMap(3, 3, cells);
    Pipe p = pipe(PipeShape.VERTICAL);

    int[][] invalid = { { 0, 1 }, { 2, 1 }, { 1, 0 }, { 1, 2 }, { -1, 1 }, { 1, -1 }, { 3, 1 }, { 1, 3 } };
    for (int[] target : invalid)
    {
      assertFalse(map.tryPlacePipe(target[0], target[1], p), "Expected failure at (" + target[0] + "," + target[1] + ")");
    }
    assertNull(((FillableCell) map.getCell()[1][1]).getPipe());
  }

  @Test
  void tryPlacePipeFailsOnWallCell()
  {
    Cell[][] cells = gridWithWallsAndFillable(3, 3);
    cells[1][1] = helper.createWall(coord(1, 1));
    Map map = newMap(3, 3, cells);
    Pipe p = pipe(PipeShape.CROSS);

    assertFalse(map.tryPlacePipe(1, 1, p));
    assertTrue(map.getCell()[1][1] instanceof Wall);
  }

  @Test
  void tryPlacePipeFailsOnTerminationCell()
  {
    Cell[][] cells = gridWithWallsAndFillable(4, 4);
    cells[1][1] = helper.createTerminationCell(coord(1, 1), TerminationType.SOURCE, Direction.RIGHT);
    Map map = newMap(4, 4, cells);
    Pipe p = pipe(PipeShape.HORIZONTAL);

    assertFalse(map.tryPlacePipe(1, 1, p));
  }

  @Test
  void tryPlacePipeFailsOnAlreadyOccupiedCell()
  {
    Cell[][] cells = gridWithWallsAndFillable(3, 3);
    Map map = newMap(3, 3, cells);
    Pipe first = pipe(PipeShape.HORIZONTAL);
    Pipe second = pipe(PipeShape.VERTICAL);

    assertTrue(map.tryPlacePipe(1, 1, first));
    assertFalse(map.tryPlacePipe(1, 1, second));
    assertSame(first, ((FillableCell) map.getCell()[1][1]).getPipe());
  }

  @Test
  void undoClearsOnlyTargetCell()
  {
    Cell[][] cells = gridWithWallsAndFillable(3, 4);
    Map map = newMap(3, 4, cells);
    Pipe p1 = pipe(PipeShape.HORIZONTAL);
    Pipe p2 = pipe(PipeShape.VERTICAL);
    assertTrue(map.tryPlacePipe(1, 1, p1));
    assertTrue(map.tryPlacePipe(1, 2, p2));

    map.undo(coord(1, 1));

    assertNull(((FillableCell) map.getCell()[1][1]).getPipe());
    assertSame(p2, ((FillableCell) map.getCell()[1][2]).getPipe());
  }

  @Test
  void undoOnEmptyCellLeavesItEmpty()
  {
    Cell[][] cells = gridWithWallsAndFillable(3, 3);
    Map map = newMap(3, 3, cells);

    map.undo(coord(1, 1));

    assertNull(((FillableCell) map.getCell()[1][1]).getPipe());
  }

  private Map buildStraightWaterMap(PipeShape firstShape, PipeShape secondShape)
  {
    Cell[][] cells = waterGrid(3, 5);
    TerminationCell source = helper.createTerminationCell(coord(1, 1), TerminationType.SOURCE, Direction.RIGHT);
    cells[1][1] = source;
    TerminationCell sink = helper.createTerminationCell(coord(1, 4), TerminationType.SINK, Direction.LEFT);
    cells[1][4] = sink;
    cells[1][2] = helper.createFillableCell(coord(1, 2), pipe(firstShape));
    cells[1][3] = helper.createFillableCell(coord(1, 3), pipe(secondShape));
    return newMap(3, 5, cells);
  }

  @Test
  void fillTilesWithNonPositiveDistanceDoesNotFill()
  {
    Map map = buildStraightWaterMap(PipeShape.HORIZONTAL, PipeShape.HORIZONTAL);
    FillableCell first = (FillableCell) map.getCell()[1][2];

    map.fillTiles(0);
    assertFalse(first.getPipe().isFilled());
    assertTrue(map.getFilledTiles().isEmpty());

    map.fillTiles(-2);
    assertFalse(first.getPipe().isFilled());
    assertTrue(map.getFilledTiles().isEmpty());
  }

  @Test
  void fillTilesMarksReachablePipesFilled()
  {
    Map map = buildStraightWaterMap(PipeShape.HORIZONTAL, PipeShape.HORIZONTAL);
    FillableCell first = (FillableCell) map.getCell()[1][2];
    FillableCell second = (FillableCell) map.getCell()[1][3];

    map.fillTiles(3);

    assertTrue(map.getSourceCell().isFilled());
    assertTrue(first.getPipe().isFilled());
    assertTrue(second.getPipe().isFilled());
    assertFalse(map.getFilledTiles().isEmpty());
    assertNotNull(map.getPrevFilledDistance());
  }

  @Test
  void fillTilesDoesNotFillPipeWithoutMutualConnection()
  {
    Map map = buildStraightWaterMap(PipeShape.VERTICAL, PipeShape.HORIZONTAL);
    FillableCell first = (FillableCell) map.getCell()[1][2];

    map.fillTiles(3);

    assertFalse(first.getPipe().isFilled());
  }

  @Test
  void fillTilesDoesNotFillWhenSourceDoesNotPointAtPipe()
  {
    Cell[][] cells = waterGrid(3, 5);
    TerminationCell source = helper.createTerminationCell(coord(1, 1), TerminationType.SOURCE, Direction.UP);
    cells[1][1] = source;
    cells[1][4] = helper.createTerminationCell(coord(1, 4), TerminationType.SINK, Direction.LEFT);
    FillableCell first = helper.createFillableCell(coord(1, 2), pipe(PipeShape.HORIZONTAL));
    cells[1][2] = first;
    Map map = newMap(3, 5, cells);

    map.fillTiles(3);

    assertFalse(first.getPipe().isFilled());
  }

  @Test
  void checkPathTrueForConnectedPathRegardlessOfFilledState()
  {
    Map map = buildStraightWaterMap(PipeShape.HORIZONTAL, PipeShape.HORIZONTAL);
    FillableCell first = (FillableCell) map.getCell()[1][2];
    FillableCell second = (FillableCell) map.getCell()[1][3];
    assertFalse(first.getPipe().isFilled());
    assertFalse(second.getPipe().isFilled());

    assertTrue(map.checkPath());
  }

  @Test
  void checkPathFalseWhenPathIsBroken()
  {
    Cell[][] cells = waterGrid(3, 5);
    cells[1][1] = helper.createTerminationCell(coord(1, 1), TerminationType.SOURCE, Direction.RIGHT);
    cells[1][4] = helper.createTerminationCell(coord(1, 4), TerminationType.SINK, Direction.LEFT);
    cells[1][2] = helper.createFillableCell(coord(1, 2), pipe(PipeShape.HORIZONTAL));
    Map map = newMap(3, 5, cells);

    assertFalse(map.checkPath());
  }

  @Test
  void checkPathFalseWhenPipeOrientationIsWrong()
  {
    Map map = buildStraightWaterMap(PipeShape.VERTICAL, PipeShape.HORIZONTAL);
    assertFalse(map.checkPath());
  }

  @Test
  void checkPathTrueAcrossCorners()
  {
    Cell[][] cells = waterGrid(4, 5);
    cells[1][1] = helper.createTerminationCell(coord(1, 1), TerminationType.SOURCE, Direction.RIGHT);
    cells[2][4] = helper.createTerminationCell(coord(2, 4), TerminationType.SINK, Direction.LEFT);
    cells[1][2] = helper.createFillableCell(coord(1, 2), pipe(PipeShape.BOTTOM_LEFT));
    cells[2][2] = helper.createFillableCell(coord(2, 2), pipe(PipeShape.TOP_RIGHT));
    cells[2][3] = helper.createFillableCell(coord(2, 3), pipe(PipeShape.HORIZONTAL));
    Map map = newMap(4, 5, cells);

    assertTrue(map.checkPath());

    ((FillableCell) map.getCell()[2][2]).getPipe().setShape(PipeShape.BOTTOM_RIGHT);
    assertFalse(map.checkPath());
  }

  @Test
  void hasLostFalseInitially()
  {
    Cell[][] cells = gridWithWallsAndFillable(3, 3);
    cells[1][1] = helper.createTerminationCell(coord(1, 1), TerminationType.SOURCE, Direction.UP);
    Map map = newMap(3, 3, cells);

    assertFalse(map.hasLost());
  }

  @Test
  void hasLostTrueWhenWaterFillMakesNoProgress()
  {
    Cell[][] cells = gridWithWallsAndFillable(3, 3);
    cells[1][1] = helper.createTerminationCell(coord(1, 1), TerminationType.SOURCE, Direction.UP);
    Map map = newMap(3, 3, cells);

    map.fillTiles(1);
    map.fillTiles(2);

    assertTrue(map.hasLost());
  }
}
