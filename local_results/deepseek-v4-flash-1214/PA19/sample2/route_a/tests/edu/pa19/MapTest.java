package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MapTest
{
  private Pa19Factory factory;
  private Pa19Helper helper;

  @BeforeEach
  public void setUp()
  {
    factory = Pa19Factory.eINSTANCE;
    helper = factory.createPa19Helper();
  }

  private Map createMap(int rows, int cols, String rep)
  {
    return helper.mapFromString(rows, cols, rep);
  }

  private Pipe createPipe(PipeShape shape)
  {
    Pipe pipe = factory.createPipe();
    pipe.setShape(shape);
    return pipe;
  }

  private Coordinate coordinate(int row, int col)
  {
    Coordinate coord = factory.createCoordinate();
    coord.setRow(row);
    coord.setCol(col);
    return coord;
  }

  private FillableCell cellAt(Map map, int row, int col)
  {
    Cell cell = map.getCell()[row][col];
    assertTrue(cell instanceof FillableCell, "Expected fillable cell at [" + row + "][" + col + "]");
    return (FillableCell) cell;
  }

  @Test
  public void tryPlacePipeSucceedsOnEmptyFillableCell()
  {
    Map map = createMap(3, 4, "WWWW\nW>.<\nWWWW");
    Pipe pipe = createPipe(PipeShape.HORIZONTAL);

    boolean placed = map.tryPlacePipe(1, 2, pipe);

    assertTrue(placed);
    assertSame(pipe, cellAt(map, 1, 2).getPipe());
  }

  @Test
  public void tryPlacePipeFailsOnOccupiedCellAndLeavesOriginalPipe()
  {
    Map map = createMap(3, 4, "WWWW\nW>.<\nWWWW");
    Pipe original = createPipe(PipeShape.HORIZONTAL);
    Pipe replacement = createPipe(PipeShape.VERTICAL);
    assertTrue(map.tryPlacePipe(1, 2, original));

    boolean placed = map.tryPlacePipe(1, 2, replacement);

    assertFalse(placed);
    assertSame(original, cellAt(map, 1, 2).getPipe());
  }

  @Test
  public void tryPlacePipeFailsOnWallAndTerminationCells()
  {
    Map map = createMap(3, 4, "WWWW\nW>.<\nWWWW");
    Pipe pipe = createPipe(PipeShape.HORIZONTAL);

    assertFalse(map.tryPlacePipe(0, 1, pipe));
    assertFalse(map.tryPlacePipe(1, 1, pipe));
    assertFalse(map.tryPlacePipe(1, 3, pipe));
    assertFalse(map.tryPlacePipe(2, 2, pipe));
  }

  @Test
  public void tryPlacePipeFailsOnOutOfBoundsCoordinates()
  {
    Map map = createMap(3, 4, "WWWW\nW>.<\nWWWW");
    Pipe pipe = createPipe(PipeShape.HORIZONTAL);

    assertFalse(map.tryPlacePipe(-1, 1, pipe));
    assertFalse(map.tryPlacePipe(1, -1, pipe));
    assertFalse(map.tryPlacePipe(1, 4, pipe));
    assertFalse(map.tryPlacePipe(3, 2, pipe));
    assertNull(cellAt(map, 1, 2).getPipe());
  }

  @Test
  public void undoClearsPipeAtCoordinateOnly()
  {
    Map map = createMap(3, 5, "WWWWW\nW>..<\nWWWWW");
    Pipe first = createPipe(PipeShape.HORIZONTAL);
    Pipe second = createPipe(PipeShape.HORIZONTAL);
    assertTrue(map.tryPlacePipe(1, 2, first));
    assertTrue(map.tryPlacePipe(1, 3, second));

    map.undo(coordinate(1, 2));

    assertNull(cellAt(map, 1, 2).getPipe());
    assertSame(second, cellAt(map, 1, 3).getPipe());
  }

  @Test
  public void fillTilesWithZeroDistanceFillsNoPipe()
  {
    Map map = createMap(3, 5, "WWWWW\nW>..<\nWWWWW");
    Pipe pipe = createPipe(PipeShape.HORIZONTAL);
    cellAt(map, 1, 2).setPipe(pipe);

    map.fillBeginTile();
    map.fillTiles(0);

    assertFalse(pipe.isFilled());
  }

  @Test
  public void fillTilesFillsMutuallyConnectedPipesWithinDistance()
  {
    Map map = createMap(3, 5, "WWWWW\nW>..<\nWWWWW");
    Pipe first = createPipe(PipeShape.HORIZONTAL);
    Pipe second = createPipe(PipeShape.HORIZONTAL);
    cellAt(map, 1, 2).setPipe(first);
    cellAt(map, 1, 3).setPipe(second);

    map.fillBeginTile();
    map.fillTiles(1);

    assertTrue(first.isFilled());
    assertFalse(second.isFilled());

    map.fillTiles(2);

    assertTrue(second.isFilled());
    assertFalse(map.getFilledTiles().isEmpty());
  }

  @Test
  public void fillTilesDoesNotFillMismatchedPipe()
  {
    Map map = createMap(3, 5, "WWWWW\nW>..<\nWWWWW");
    Pipe vertical = createPipe(PipeShape.VERTICAL);
    cellAt(map, 1, 2).setPipe(vertical);

    map.fillBeginTile();
    map.fillTiles(3);

    assertFalse(vertical.isFilled());
  }

  @Test
  public void fillTilesDoesNotJumpOverEmptyCell()
  {
    Map map = createMap(3, 5, "WWWWW\nW>..<\nWWWWW");
    Pipe farPipe = createPipe(PipeShape.HORIZONTAL);
    cellAt(map, 1, 3).setPipe(farPipe);

    map.fillBeginTile();
    map.fillTiles(3);

    assertFalse(farPipe.isFilled());
  }

  @Test
  public void checkPathReturnsTrueForConnectedRouteRegardlessOfFilledState()
  {
    Map map = createMap(3, 4, "WWWW\nW>.<\nWWWW");
    Pipe pipe = createPipe(PipeShape.HORIZONTAL);
    pipe.setFilled(false);
    cellAt(map, 1, 2).setPipe(pipe);

    assertTrue(map.checkPath());
    assertFalse(pipe.isFilled());
  }

  @Test
  public void checkPathReturnsFalseWhenNoPipeConnectsSourceToSink()
  {
    Map map = createMap(3, 4, "WWWW\nW>.<\nWWWW");

    assertFalse(map.checkPath());
  }

  @Test
  public void checkPathReturnsFalseForWrongOrientation()
  {
    Map map = createMap(3, 4, "WWWW\nW>.<\nWWWW");
    Pipe vertical = createPipe(PipeShape.VERTICAL);
    cellAt(map, 1, 2).setPipe(vertical);

    assertFalse(map.checkPath());
  }

  @Test
  public void checkPathReturnsFalseForCornerNotOpeningToSource()
  {
    Map map = createMap(3, 4, "WWWW\nW>.<\nWWWW");
    Pipe corner = createPipe(PipeShape.BOTTOM_RIGHT);
    cellAt(map, 1, 2).setPipe(corner);

    assertFalse(map.checkPath());
  }

  @Test
  public void hasLostIsFalseInitially()
  {
    Map map = createMap(3, 5, "WWWWW\nW>..<\nWWWWW");

    assertFalse(map.hasLost());
  }

  @Test
  public void hasLostBecomesTrueWhenUpdateFillsNoNewPipesAfterFlowStarted()
  {
    Map map = createMap(3, 5, "WWWWW\nW>..<\nWWWWW");
    Pipe pipe = createPipe(PipeShape.HORIZONTAL);
    cellAt(map, 1, 2).setPipe(pipe);

    map.fillBeginTile();
    map.fillTiles(1);
    assertTrue(pipe.isFilled());
    assertFalse(map.hasLost());

    int filledCount = map.getFilledTiles().size();
    map.fillTiles(2);

    assertTrue(map.hasLost());
    assertEquals(filledCount, map.getFilledTiles().size());
  }

  @Test
  public void hasLostDoesNotModifyMapState()
  {
    Map map = createMap(3, 5, "WWWWW\nW>..<\nWWWWW");
    Pipe pipe = createPipe(PipeShape.HORIZONTAL);
    cellAt(map, 1, 2).setPipe(pipe);
    map.fillBeginTile();
    map.fillTiles(1);
    map.fillTiles(2);
    int sizeBefore = map.getFilledTiles().size();

    map.hasLost();
    map.hasLost();

    assertEquals(sizeBefore, map.getFilledTiles().size());
    assertTrue(pipe.isFilled());
  }
}
