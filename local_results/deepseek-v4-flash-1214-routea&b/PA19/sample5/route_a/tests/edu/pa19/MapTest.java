package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MapTest
{
  private static final String HORIZONTAL_MAP = "WWWWWW\nW>...<\nWWWWWW";
  private static final String WALL_MAP = "WWWWWW\nW>.W.<\nWWWWWW";

  private Pa19Helper helper;

  @BeforeEach
  public void setUp()
  {
    helper = Pa19Factory.eINSTANCE.createPa19Helper();
  }

  private Map mapFrom(String rep)
  {
    return helper.mapFromString(3, 6, rep);
  }

  private Pipe pipe(PipeShape shape, boolean filled)
  {
    Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
    pipe.setShape(shape);
    pipe.setFilled(filled);
    return pipe;
  }

  private Pipe pipe(PipeShape shape)
  {
    return pipe(shape, false);
  }

  private FillableCell fillable(Map map, int row, int col)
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
  public void tryPlacePipeStoresPipeInEmptyFillableCell()
  {
    Map map = mapFrom(HORIZONTAL_MAP);
    Pipe pipe = pipe(PipeShape.HORIZONTAL);
    FillableCell target = fillable(map, 1, 2);

    assertTrue(map.tryPlacePipe(1, 2, pipe));
    assertSame(pipe, target.getPipe());
  }

  @Test
  public void tryPlacePipeRejectsOutOfBoundsCoordinates()
  {
    Map map = mapFrom(HORIZONTAL_MAP);
    List<int[]> invalid = Arrays.asList(
        new int[] { -1, 2 },
        new int[] { 0, 2 },
        new int[] { 2, 2 },
        new int[] { 3, 2 },
        new int[] { 1, -1 },
        new int[] { 1, 0 },
        new int[] { 1, 5 },
        new int[] { 1, 6 });

    for (int[] position : invalid)
    {
      Pipe pipe = pipe(PipeShape.HORIZONTAL);
      assertFalse(map.tryPlacePipe(position[0], position[1], pipe),
          "Expected failure at (" + position[0] + "," + position[1] + ")");
    }
    assertNull(fillable(map, 1, 2).getPipe());
    assertNull(fillable(map, 1, 3).getPipe());
    assertNull(fillable(map, 1, 4).getPipe());
  }

  @Test
  public void tryPlacePipeRejectsWallAndTerminationCells()
  {
    Map map = mapFrom(WALL_MAP);
    Pipe pipe1 = pipe(PipeShape.HORIZONTAL);
    Pipe pipe2 = pipe(PipeShape.VERTICAL);
    Pipe pipe3 = pipe(PipeShape.CROSS);

    assertFalse(map.tryPlacePipe(1, 3, pipe1));
    assertFalse(map.tryPlacePipe(1, 1, pipe2));
    assertFalse(map.tryPlacePipe(1, 5, pipe3));

    assertNull(fillable(map, 1, 2).getPipe());
    assertNull(fillable(map, 1, 4).getPipe());
    assertFalse(map.getSourceCell().isFilled());
    assertFalse(map.getSinkCell().isFilled());
  }

  @Test
  public void tryPlacePipeRejectsOccupiedCell()
  {
    Map map = mapFrom(HORIZONTAL_MAP);
    Pipe placed = pipe(PipeShape.HORIZONTAL);
    Pipe rejected = pipe(PipeShape.VERTICAL);
    FillableCell target = fillable(map, 1, 2);

    assertTrue(map.tryPlacePipe(1, 2, placed));
    assertFalse(map.tryPlacePipe(1, 2, rejected));
    assertSame(placed, target.getPipe());
    assertNotSame(rejected, target.getPipe());
  }

  @Test
  public void tryPlacePipeRejectsNullPipe()
  {
    Map map = mapFrom(HORIZONTAL_MAP);
    FillableCell target = fillable(map, 1, 2);

    assertFalse(map.tryPlacePipe(1, 2, null));
    assertNull(target.getPipe());
  }

  @Test
  public void tryPlacePipeFailureLeavesTargetCellUnchanged()
  {
    Map map = mapFrom(WALL_MAP);
    FillableCell target = fillable(map, 1, 2);
    Pipe pipe = pipe(PipeShape.HORIZONTAL);

    assertFalse(map.tryPlacePipe(1, 3, pipe));
    assertNull(target.getPipe());
    assertNull(fillable(map, 1, 4).getPipe());
  }

  @Test
  public void undoClearsOnlyTheSpecifiedCellPipe()
  {
    Map map = mapFrom(HORIZONTAL_MAP);
    Pipe p1 = pipe(PipeShape.HORIZONTAL);
    Pipe p2 = pipe(PipeShape.VERTICAL);
    FillableCell first = fillable(map, 1, 2);
    FillableCell second = fillable(map, 1, 3);
    assertTrue(map.tryPlacePipe(1, 2, p1));
    assertTrue(map.tryPlacePipe(1, 3, p2));

    map.undo(first.getCoord());

    assertNull(first.getPipe());
    assertSame(p2, second.getPipe());
    assertEquals(PipeShape.HORIZONTAL, p1.getShape());
    assertEquals(PipeShape.VERTICAL, p2.getShape());
  }

  @Test
  public void fillTilesWithNegativeDistanceLeavesMapUnchanged()
  {
    Map map = mapFrom(HORIZONTAL_MAP);
    Pipe p1 = pipe(PipeShape.HORIZONTAL);
    fillable(map, 1, 2).setPipe(p1);

    map.fillTiles(-1);

    assertFalse(map.getSourceCell().isFilled());
    assertFalse(p1.isFilled());
    assertTrue(map.getFilledTiles().isEmpty());
    assertNull(map.getPrevFilledDistance());
    assertEquals(0, map.getPrevFilledTiles());
    assertFalse(map.hasLost());
  }

  @Test
  public void fillTilesWithZeroDistanceFillsSourceOnly()
  {
    Map map = mapFrom(HORIZONTAL_MAP);
    Pipe p1 = pipe(PipeShape.HORIZONTAL);
    fillable(map, 1, 2).setPipe(p1);

    map.fillTiles(0);

    assertTrue(map.getSourceCell().isFilled());
    assertFalse(p1.isFilled());
    assertTrue(map.getFilledTiles().isEmpty());
    assertFalse(map.hasLost());
  }

  @Test
  public void fillTilesWithPositiveDistanceFillsReachablePipesAndRecordsProgress()
  {
    Map map = mapFrom(HORIZONTAL_MAP);
    Pipe p1 = pipe(PipeShape.HORIZONTAL);
    Pipe p2 = pipe(PipeShape.HORIZONTAL);
    Pipe p3 = pipe(PipeShape.HORIZONTAL);
    fillable(map, 1, 2).setPipe(p1);
    fillable(map, 1, 3).setPipe(p2);
    fillable(map, 1, 4).setPipe(p3);

    map.fillTiles(1);

    assertTrue(map.getSourceCell().isFilled());
    assertTrue(p1.isFilled());
    assertFalse(p2.isFilled());
    assertFalse(p3.isFilled());
    assertFalse(map.getSinkCell().isFilled());
    assertEquals(1, map.getFilledTiles().size());
    assertTrue(map.getFilledTiles().contains(coord(1, 2)));
    assertEquals(Integer.valueOf(1), map.getPrevFilledDistance());
    assertEquals(0, map.getPrevFilledTiles());
    assertFalse(map.hasLost());

    map.fillTiles(2);

    assertTrue(p1.isFilled());
    assertTrue(p2.isFilled());
    assertFalse(p3.isFilled());
    assertFalse(map.getSinkCell().isFilled());
    assertEquals(2, map.getFilledTiles().size());
    assertTrue(map.getFilledTiles().contains(coord(1, 2)));
    assertTrue(map.getFilledTiles().contains(coord(1, 3)));
    assertEquals(Integer.valueOf(2), map.getPrevFilledDistance());
    assertEquals(1, map.getPrevFilledTiles());
    assertFalse(map.hasLost());

    map.fillTiles(10);

    assertTrue(p1.isFilled());
    assertTrue(p2.isFilled());
    assertTrue(p3.isFilled());
    assertTrue(map.getSinkCell().isFilled());
    assertEquals(3, map.getFilledTiles().size());
    assertTrue(map.getFilledTiles().contains(coord(1, 4)));
    assertEquals(Integer.valueOf(10), map.getPrevFilledDistance());
    assertEquals(2, map.getPrevFilledTiles());
    assertFalse(map.hasLost());
  }

  @Test
  public void fillTilesDoesNotFlowThroughIncompatiblePipe()
  {
    Map map = mapFrom(HORIZONTAL_MAP);
    Pipe p1 = pipe(PipeShape.VERTICAL);
    Pipe p2 = pipe(PipeShape.HORIZONTAL);
    fillable(map, 1, 2).setPipe(p1);
    fillable(map, 1, 3).setPipe(p2);

    map.fillTiles(3);

    assertTrue(map.getSourceCell().isFilled());
    assertFalse(p1.isFilled());
    assertFalse(p2.isFilled());
    assertTrue(map.getFilledTiles().isEmpty());
    assertEquals(Integer.valueOf(3), map.getPrevFilledDistance());
    assertEquals(0, map.getPrevFilledTiles());
    assertTrue(map.hasLost());
  }

  @Test
  public void fillTilesRecordsEachPipeAtMostOnce()
  {
    Map map = mapFrom(HORIZONTAL_MAP);
    fillable(map, 1, 2).setPipe(pipe(PipeShape.HORIZONTAL));
    fillable(map, 1, 3).setPipe(pipe(PipeShape.HORIZONTAL));
    fillable(map, 1, 4).setPipe(pipe(PipeShape.HORIZONTAL));

    map.fillTiles(10);
    assertEquals(3, map.getFilledTiles().size());
    assertFalse(map.hasLost());

    map.fillTiles(10);
    assertEquals(3, map.getFilledTiles().size());
    assertEquals(3, map.getPrevFilledTiles());
    assertEquals(Integer.valueOf(10), map.getPrevFilledDistance());
    assertTrue(map.hasLost());
  }

  @Test
  public void checkPathReturnsTrueForConnectedPathRegardlessOfFilledState()
  {
    Map map = mapFrom(HORIZONTAL_MAP);
    Pipe p1 = pipe(PipeShape.HORIZONTAL, false);
    Pipe p2 = pipe(PipeShape.HORIZONTAL, false);
    Pipe p3 = pipe(PipeShape.HORIZONTAL, false);
    fillable(map, 1, 2).setPipe(p1);
    fillable(map, 1, 3).setPipe(p2);
    fillable(map, 1, 4).setPipe(p3);

    assertTrue(map.checkPath());
    assertFalse(map.getSourceCell().isFilled());

    p1.setFilled(true);
    p2.setFilled(true);
    p3.setFilled(true);
    assertTrue(map.checkPath());
    assertFalse(map.getSourceCell().isFilled());
  }

  @Test
  public void checkPathReturnsFalseWhenPipeIsMissing()
  {
    Map map = mapFrom(HORIZONTAL_MAP);
    fillable(map, 1, 2).setPipe(pipe(PipeShape.HORIZONTAL));
    fillable(map, 1, 3).setPipe(pipe(PipeShape.HORIZONTAL));

    assertFalse(map.checkPath());
  }

  @Test
  public void checkPathReturnsFalseWhenPipesDoNotMutuallyConnect()
  {
    Map map = mapFrom(HORIZONTAL_MAP);
    fillable(map, 1, 2).setPipe(pipe(PipeShape.HORIZONTAL));
    fillable(map, 1, 3).setPipe(pipe(PipeShape.VERTICAL));
    fillable(map, 1, 4).setPipe(pipe(PipeShape.HORIZONTAL));

    assertFalse(map.checkPath());
  }

  @Test
  public void checkPathReturnsFalseWhenSourcePointsAwayFromPipes()
  {
    Map map = mapFrom("WWWWWW\nW^...<\nWWWWWW");
    fillable(map, 1, 2).setPipe(pipe(PipeShape.HORIZONTAL));
    fillable(map, 1, 3).setPipe(pipe(PipeShape.HORIZONTAL));
    fillable(map, 1, 4).setPipe(pipe(PipeShape.HORIZONTAL));

    assertFalse(map.checkPath());
  }

  @Test
  public void hasLostIsFalseInitiallyAndDuringInactiveUpdates()
  {
    Map map = mapFrom(HORIZONTAL_MAP);
    assertFalse(map.hasLost());

    map.fillTiles(-1);
    assertFalse(map.hasLost());

    map.fillTiles(0);
    assertFalse(map.hasLost());
  }

  @Test
  public void hasLostIsTrueWhenActiveUpdateFillsNoNewPipe()
  {
    Map map = mapFrom(HORIZONTAL_MAP);
    fillable(map, 1, 2).setPipe(pipe(PipeShape.VERTICAL));

    map.fillTiles(1);

    assertTrue(map.hasLost());
    assertTrue(map.getFilledTiles().isEmpty());
    assertTrue(map.hasLost());
    assertTrue(map.getFilledTiles().isEmpty());
  }

  @Test
  public void hasLostTransitionsFromFalseToTrueWhenWaterStalls()
  {
    Map map = mapFrom(HORIZONTAL_MAP);
    fillable(map, 1, 2).setPipe(pipe(PipeShape.HORIZONTAL));

    map.fillTiles(1);
    assertFalse(map.hasLost());

    map.fillTiles(1);
    assertTrue(map.hasLost());
  }
}
