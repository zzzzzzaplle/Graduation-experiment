package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MapTest
{
  private Pa19Helper helper;

  @BeforeEach
  void setUp()
  {
    helper = Pa19Factory.eINSTANCE.createPa19Helper();
  }

  private static final String MAP_5x5 =
      "WWvWW\n" +
      "W>..W\n" +
      "W...W\n" +
      "W...W\n" +
      "WWWWW";

  private static final String MAP_5x7 =
      "WWWWvWW\n" +
      "W>....W\n" +
      "W.....W\n" +
      "W.....W\n" +
      "WWWWWWW";

  private Map map55()
  {
    return helper.mapFromString(5, 5, MAP_5x5);
  }

  private Map map57()
  {
    return helper.mapFromString(5, 7, MAP_5x7);
  }

  private Pipe pipe(PipeShape shape)
  {
    Pipe p = Pa19Factory.eINSTANCE.createPipe();
    p.setShape(shape);
    return p;
  }

  private Coordinate coord(int row, int col)
  {
    Coordinate c = Pa19Factory.eINSTANCE.createCoordinate();
    c.setRow(row);
    c.setCol(col);
    return c;
  }

  private boolean containsCoordinate(EList<Coordinate> list, int row, int col)
  {
    return countCoordinate(list, row, col) > 0;
  }

  private int countCoordinate(EList<Coordinate> list, int row, int col)
  {
    Coordinate target = coord(row, col);
    int count = 0;
    for (Coordinate c : list)
    {
      if (target.equals(c))
      {
        count++;
      }
    }
    return count;
  }

  @Test
  void tryPlacePipe_validEmptyFillableCell_placesPipe()
  {
    Map map = map55();
    Pipe p = pipe(PipeShape.HORIZONTAL);

    boolean placed = map.tryPlacePipe(1, 2, p);

    assertTrue(placed);
    Cell cell = map.getCell()[1][2];
    assertTrue(cell instanceof FillableCell);
    assertSame(p, ((FillableCell) cell).getPipe());
    assertNull(((FillableCell) map.getCell()[1][3]).getPipe());
  }

  @Test
  void tryPlacePipe_outsidePlayableArea_returnsFalseAndLeavesGridUnchanged()
  {
    Map map = map55();
    Pipe p = pipe(PipeShape.VERTICAL);

    assertFalse(map.tryPlacePipe(0, 2, p));
    assertFalse(map.tryPlacePipe(4, 2, p));
    assertFalse(map.tryPlacePipe(2, 0, p));
    assertFalse(map.tryPlacePipe(2, 4, p));
    assertFalse(map.tryPlacePipe(-1, 2, p));
    assertFalse(map.tryPlacePipe(2, -1, p));
    assertFalse(map.tryPlacePipe(5, 2, p));
    assertFalse(map.tryPlacePipe(2, 5, p));

    assertNull(((FillableCell) map.getCell()[1][2]).getPipe());
    assertNull(((FillableCell) map.getCell()[2][2]).getPipe());
  }

  @Test
  void tryPlacePipe_nonFillableCell_returnsFalse()
  {
    Map map = map55();
    Pipe p = pipe(PipeShape.CROSS);

    assertFalse(map.tryPlacePipe(1, 1, p));
    assertFalse(map.tryPlacePipe(0, 2, p));
    assertFalse(map.tryPlacePipe(0, 0, p));

    assertFalse(((TerminationCell) map.getCell()[1][1]).isFilled());
    assertFalse(((TerminationCell) map.getCell()[0][2]).isFilled());
  }

  @Test
  void tryPlacePipe_occupiedCell_returnsFalseAndPreservesExistingPipe()
  {
    Map map = map55();
    Pipe first = pipe(PipeShape.HORIZONTAL);
    Pipe second = pipe(PipeShape.VERTICAL);

    assertTrue(map.tryPlacePipe(1, 2, first));
    assertFalse(map.tryPlacePipe(1, 2, second));

    assertSame(first, ((FillableCell) map.getCell()[1][2]).getPipe());
  }

  @Test
  void undo_clearsTargetCellOnly()
  {
    Map map = map55();
    Pipe p1 = pipe(PipeShape.HORIZONTAL);
    Pipe p2 = pipe(PipeShape.VERTICAL);
    assertTrue(map.tryPlacePipe(1, 2, p1));
    assertTrue(map.tryPlacePipe(1, 3, p2));

    map.undo(coord(1, 2));

    assertNull(((FillableCell) map.getCell()[1][2]).getPipe());
    assertSame(p2, ((FillableCell) map.getCell()[1][3]).getPipe());
  }

  @Test
  void fillTiles_distanceZero_fillsSourceOnly()
  {
    Map map = map55();
    Pipe p = pipe(PipeShape.TOP_LEFT);
    assertTrue(map.tryPlacePipe(1, 2, p));

    map.fillTiles(0);

    assertTrue(map.getSourceCell().isFilled());
    assertFalse(p.isFilled());
    assertFalse(map.getSinkCell().isFilled());
    assertFalse(containsCoordinate(map.getFilledTiles(), 1, 2));
    assertEquals(Integer.valueOf(0), map.getPrevFilledDistance());
    assertEquals(0, map.getPrevFilledTiles());
  }

  @Test
  void fillTiles_expandsThroughConnectedPipesUpToDistance()
  {
    Map map = map55();
    Pipe p = pipe(PipeShape.TOP_LEFT);
    assertTrue(map.tryPlacePipe(1, 2, p));

    map.fillTiles(1);

    assertTrue(map.getSourceCell().isFilled());
    assertTrue(p.isFilled());
    assertFalse(map.getSinkCell().isFilled());
    assertTrue(containsCoordinate(map.getFilledTiles(), 1, 2));
    assertEquals(1, countCoordinate(map.getFilledTiles(), 1, 2));
    assertEquals(Integer.valueOf(1), map.getPrevFilledDistance());
    assertEquals(0, map.getPrevFilledTiles());
  }

  @Test
  void fillTiles_reachesSinkWhenPathIsComplete()
  {
    Map map = map55();
    Pipe p = pipe(PipeShape.TOP_LEFT);
    assertTrue(map.tryPlacePipe(1, 2, p));

    map.fillTiles(2);

    assertTrue(p.isFilled());
    assertTrue(map.getSinkCell().isFilled());
    assertTrue(containsCoordinate(map.getFilledTiles(), 1, 2));
    assertTrue(containsCoordinate(map.getFilledTiles(), 0, 2));
    assertEquals(1, countCoordinate(map.getFilledTiles(), 0, 2));
    assertEquals(1, countCoordinate(map.getFilledTiles(), 1, 2));
    assertEquals(Integer.valueOf(2), map.getPrevFilledDistance());
  }

  @Test
  void fillTiles_blocksFlowWhenPipeDoesNotOpenTowardSource()
  {
    Map map = map55();
    Pipe vertical = pipe(PipeShape.VERTICAL);
    assertTrue(map.tryPlacePipe(1, 2, vertical));

    map.fillTiles(5);

    assertTrue(map.getSourceCell().isFilled());
    assertFalse(vertical.isFilled());
    assertFalse(containsCoordinate(map.getFilledTiles(), 1, 2));
    assertFalse(map.getSinkCell().isFilled());
  }

  @Test
  void fillTiles_pipeReachableFromSourceButNotConnectedToSinkDoesNotFillSink()
  {
    Map map = map55();
    Pipe horizontal = pipe(PipeShape.HORIZONTAL);
    assertTrue(map.tryPlacePipe(1, 2, horizontal));

    map.fillTiles(5);

    assertTrue(horizontal.isFilled());
    assertFalse(map.getSinkCell().isFilled());
    assertTrue(containsCoordinate(map.getFilledTiles(), 1, 2));
  }

  @Test
  void fillTiles_tracksPreviousFilledCountBeforeExpansion()
  {
    Map map = map55();
    assertTrue(map.tryPlacePipe(1, 2, pipe(PipeShape.TOP_LEFT)));

    map.fillTiles(0);
    int beforeSecondExpansion = map.getFilledTiles().size();

    map.fillTiles(2);

    assertTrue(map.getFilledTiles().size() > beforeSecondExpansion);
    assertEquals(beforeSecondExpansion, map.getPrevFilledTiles());
    assertEquals(Integer.valueOf(2), map.getPrevFilledDistance());
  }

  @Test
  void checkPath_noConnection_returnsFalse()
  {
    Map map = map55();

    assertFalse(map.checkPath());
  }

  @Test
  void checkPath_completePath_returnsTrueRegardlessOfFilledState()
  {
    Map map = map55();
    Pipe p = pipe(PipeShape.TOP_LEFT);
    assertTrue(map.tryPlacePipe(1, 2, p));

    p.setFilled(false);
    assertTrue(map.checkPath());
    assertFalse(p.isFilled());
    assertFalse(map.getSourceCell().isFilled());
    assertFalse(map.getSinkCell().isFilled());

    p.setFilled(true);
    assertTrue(map.checkPath());
    assertTrue(p.isFilled());
  }

  @Test
  void checkPath_incompatiblePipe_returnsFalse()
  {
    Map map = map55();
    assertTrue(map.tryPlacePipe(1, 2, pipe(PipeShape.HORIZONTAL)));

    assertFalse(map.checkPath());

    Map map2 = map55();
    assertTrue(map2.tryPlacePipe(1, 2, pipe(PipeShape.VERTICAL)));
    assertFalse(map2.checkPath());
  }

  @Test
  void checkPath_longerPath_returnsTrueAndFalseAfterBreakingIt()
  {
    Map map = map57();
    assertTrue(map.tryPlacePipe(1, 2, pipe(PipeShape.HORIZONTAL)));
    assertTrue(map.tryPlacePipe(1, 3, pipe(PipeShape.HORIZONTAL)));
    assertTrue(map.tryPlacePipe(1, 4, pipe(PipeShape.TOP_LEFT)));

    assertTrue(map.checkPath());

    map.undo(coord(1, 3));
    assertFalse(map.checkPath());
  }

  @Test
  void hasLost_falseInitiallyAndAfterDelayOnlyUpdate()
  {
    Map map = map55();

    assertFalse(map.hasLost());

    map.fillTiles(0);
    assertFalse(map.hasLost());
  }

  @Test
  void hasLost_trueWhenPositiveDistanceUpdateAddsNoNewTile()
  {
    Map map = map55();
    assertTrue(map.tryPlacePipe(1, 2, pipe(PipeShape.TOP_LEFT)));

    map.fillTiles(1);
    assertFalse(map.hasLost());

    map.fillTiles(1);
    assertTrue(map.hasLost());
  }
}
