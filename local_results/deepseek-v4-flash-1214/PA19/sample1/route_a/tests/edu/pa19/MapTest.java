package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class MapTest
{
  private static final String[] ROWS = {
    "WWWWW",
    "W>..<",
    "W...W",
    "W...W",
    "WWWWW"
  };

  private Pa19Helper helper()
  {
    return Pa19Factory.eINSTANCE.createPa19Helper();
  }

  private Map map()
  {
    return helper().mapFromString(5, 5, String.join("\n", ROWS));
  }

  private Pipe pipe(PipeShape shape)
  {
    Pipe p = Pa19Factory.eINSTANCE.createPipe();
    p.setShape(shape);
    return p;
  }

  private FillableCell cell(Map map, int row, int col)
  {
    return (FillableCell) map.getCell()[row][col];
  }

  private Coordinate coord(int row, int col)
  {
    Coordinate c = Pa19Factory.eINSTANCE.createCoordinate();
    c.setRow(row);
    c.setCol(col);
    return c;
  }

  @Test
  public void tryPlacePipeSucceedsOnEmptyFillableCell()
  {
    Map map = map();
    Pipe p = pipe(PipeShape.HORIZONTAL);
    assertTrue(map.tryPlacePipe(1, 2, p));
    assertSame(p, cell(map, 1, 2).getPipe());
  }

  @Test
  public void tryPlacePipeFailsOnWall()
  {
    Map map = map();
    Pipe p = pipe(PipeShape.HORIZONTAL);
    assertFalse(map.tryPlacePipe(0, 1, p));
    assertNull(cell(map, 0, 1).getPipe());
  }

  @Test
  public void tryPlacePipeFailsOnTerminationCell()
  {
    Map map = map();
    Pipe p = pipe(PipeShape.HORIZONTAL);
    assertFalse(map.tryPlacePipe(1, 1, p));
    assertFalse(map.tryPlacePipe(1, 4, p));
  }

  @Test
  public void tryPlacePipeFailsOutOfBounds()
  {
    Map map = map();
    Pipe p = pipe(PipeShape.HORIZONTAL);
    assertFalse(map.tryPlacePipe(-1, 2, p));
    assertFalse(map.tryPlacePipe(5, 2, p));
    assertFalse(map.tryPlacePipe(2, -1, p));
    assertFalse(map.tryPlacePipe(2, 5, p));
  }

  @Test
  public void tryPlacePipeFailsOnOccupiedCellAndKeepsExistingPipe()
  {
    Map map = map();
    Pipe first = pipe(PipeShape.HORIZONTAL);
    Pipe second = pipe(PipeShape.VERTICAL);
    assertTrue(map.tryPlacePipe(1, 2, first));
    assertFalse(map.tryPlacePipe(1, 2, second));
    assertSame(first, cell(map, 1, 2).getPipe());
  }

  @Test
  public void undoClearsPipe()
  {
    Map map = map();
    FillableCell fc = cell(map, 1, 2);
    fc.setPipe(pipe(PipeShape.HORIZONTAL));
    assertNotNull(fc.getPipe());
    map.undo(coord(1, 2));
    assertNull(fc.getPipe());
  }

  @Test
  public void fillTilesFillsReachablePipes()
  {
    Map map = map();
    Pipe p2 = pipe(PipeShape.HORIZONTAL);
    Pipe p3 = pipe(PipeShape.HORIZONTAL);
    Pipe disconnected = pipe(PipeShape.HORIZONTAL);
    cell(map, 1, 2).setPipe(p2);
    cell(map, 1, 3).setPipe(p3);
    cell(map, 2, 2).setPipe(disconnected);

    map.fillBeginTile();
    map.fillTiles(10);

    assertTrue(map.getSourceCell().isFilled());
    assertTrue(p2.isFilled());
    assertTrue(p3.isFilled());
    assertFalse(disconnected.isFilled());
    assertTrue(map.getPrevFilledTiles() > 0);
    assertFalse(map.getFilledTiles().isEmpty());
  }

  @Test
  public void fillTilesDoesNotFillIncompatiblePipe()
  {
    Map map = map();
    Pipe p2 = pipe(PipeShape.VERTICAL);
    Pipe p3 = pipe(PipeShape.HORIZONTAL);
    cell(map, 1, 2).setPipe(p2);
    cell(map, 1, 3).setPipe(p3);

    map.fillBeginTile();
    map.fillTiles(10);

    assertFalse(p2.isFilled());
    assertFalse(p3.isFilled());
  }

  @Test
  public void checkPathTrueWhenConnectedSourceToSink()
  {
    Map map = map();
    cell(map, 1, 2).setPipe(pipe(PipeShape.HORIZONTAL));
    cell(map, 1, 3).setPipe(pipe(PipeShape.HORIZONTAL));
    assertTrue(map.checkPath());
  }

  @Test
  public void checkPathFalseWhenBroken()
  {
    Map map = map();
    cell(map, 1, 2).setPipe(pipe(PipeShape.HORIZONTAL));
    assertFalse(map.checkPath());
  }

  @Test
  public void checkPathFalseWhenOrientationMismatch()
  {
    Map map = map();
    cell(map, 1, 2).setPipe(pipe(PipeShape.VERTICAL));
    cell(map, 1, 3).setPipe(pipe(PipeShape.HORIZONTAL));
    assertFalse(map.checkPath());
  }

  @Test
  public void checkPathIgnoresFilledStateAndDoesNotModifyIt()
  {
    Map map = map();
    Pipe p2 = pipe(PipeShape.HORIZONTAL);
    Pipe p3 = pipe(PipeShape.HORIZONTAL);
    p2.setFilled(false);
    p3.setFilled(true);
    cell(map, 1, 2).setPipe(p2);
    cell(map, 1, 3).setPipe(p3);
    assertTrue(map.checkPath());
    assertFalse(p2.isFilled());
    assertTrue(p3.isFilled());
  }

  @Test
  public void hasLostFalseInitially()
  {
    Map map = map();
    assertFalse(map.hasLost());
  }

  @Test
  public void hasLostTrueWhenWaterFlowFillsNothingNew()
  {
    Map map = map();
    map.fillBeginTile();
    map.fillTiles(1);
    assertTrue(map.hasLost());
  }

  @Test
  public void hasLostFalseWhenWaterFlowFillsNewPipes()
  {
    Map map = map();
    cell(map, 1, 2).setPipe(pipe(PipeShape.HORIZONTAL));
    cell(map, 1, 3).setPipe(pipe(PipeShape.HORIZONTAL));
    map.fillBeginTile();
    map.fillTiles(10);
    assertFalse(map.hasLost());
  }

  @Test
  public void hasLostDoesNotChangeState()
  {
    Map map = map();
    cell(map, 1, 2).setPipe(pipe(PipeShape.HORIZONTAL));
    cell(map, 1, 3).setPipe(pipe(PipeShape.HORIZONTAL));
    map.fillBeginTile();
    map.fillTiles(10);
    int prevTiles = map.getPrevFilledTiles();
    map.hasLost();
    assertEquals(prevTiles, map.getPrevFilledTiles());
  }
}
