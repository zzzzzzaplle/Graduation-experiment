package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class MapTest
{
  @Test
  void tryPlacePipe_placesPipeInEmptyFillableCell()
  {
    Map map = Pa19TestSupport.straightMap();
    Pipe pipe = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);

    assertTrue(map.tryPlacePipe(1, 2, pipe));

    assertSame(pipe, Pa19TestSupport.fillable(map, 1, 2).getPipe());
    assertNull(Pa19TestSupport.fillable(map, 1, 3).getPipe());
  }

  @Test
  void tryPlacePipe_rejectsOutOfPlayableBoundsAndNegativeCoordinates()
  {
    Map map = Pa19TestSupport.straightMap();
    Pipe pipe = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);

    assertFalse(map.tryPlacePipe(0, 2, pipe));
    assertFalse(map.tryPlacePipe(2, 2, pipe));
    assertFalse(map.tryPlacePipe(-1, 2, pipe));
    assertFalse(map.tryPlacePipe(1, 0, pipe));
    assertFalse(map.tryPlacePipe(1, 6, pipe));
    assertFalse(map.tryPlacePipe(1, -1, pipe));
    assertFalse(map.tryPlacePipe(1, 99, pipe));

    assertNull(Pa19TestSupport.fillable(map, 1, 2).getPipe());
  }

  @Test
  void tryPlacePipe_rejectsNonFillableCell()
  {
    Map map = Pa19TestSupport.straightMap();
    Pipe pipe = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);

    assertFalse(map.tryPlacePipe(1, 1, pipe));
    assertFalse(map.tryPlacePipe(1, 6, pipe));
    assertFalse(map.tryPlacePipe(0, 2, pipe));
  }

  @Test
  void tryPlacePipe_rejectsNullPipeAndLeavesCellEmpty()
  {
    Map map = Pa19TestSupport.straightMap();

    assertFalse(map.tryPlacePipe(1, 2, null));

    assertNull(Pa19TestSupport.fillable(map, 1, 2).getPipe());
  }

  @Test
  void tryPlacePipe_rejectsOccupiedCellAndKeepsExistingPipe()
  {
    Map map = Pa19TestSupport.straightMap();
    Pipe first = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    Pipe second = Pa19TestSupport.pipe(PipeShape.VERTICAL);
    assertTrue(map.tryPlacePipe(1, 2, first));

    assertFalse(map.tryPlacePipe(1, 2, second));

    assertSame(first, Pa19TestSupport.fillable(map, 1, 2).getPipe());
    assertNull(Pa19TestSupport.fillable(map, 1, 3).getPipe());
  }

  @Test
  void undo_clearsPipeFromFillableCell()
  {
    Map map = Pa19TestSupport.straightMap();
    Pipe pipe = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    assertTrue(map.tryPlacePipe(1, 2, pipe));

    map.undo(Pa19TestSupport.coord(1, 2));

    assertNull(Pa19TestSupport.fillable(map, 1, 2).getPipe());
    assertEquals('.', Pa19TestSupport.fillable(map, 1, 2).toSingleChar());
  }

  @Test
  void undo_handlesNullOutOfGridAndNonFillableCoordinatesAsNoOp()
  {
    Map map = Pa19TestSupport.straightMap();
    Pipe pipe = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    assertTrue(map.tryPlacePipe(1, 2, pipe));

    map.undo(null);
    map.undo(Pa19TestSupport.coord(-1, 2));
    map.undo(Pa19TestSupport.coord(1, 99));
    map.undo(Pa19TestSupport.coord(0, 2));
    map.undo(Pa19TestSupport.coord(1, 1));

    assertSame(pipe, Pa19TestSupport.fillable(map, 1, 2).getPipe());
    assertTrue(map.getSourceCell().getCoord() != null);
  }

  @Test
  void undo_doesNotRewindOtherPipesOrWaterBookkeeping()
  {
    Map map = Pa19TestSupport.straightMap();
    Pipe first = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    Pipe second = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    assertTrue(map.tryPlacePipe(1, 2, first));
    assertTrue(map.tryPlacePipe(1, 3, second));
    second.setFilled(true);
    Coordinate filledCoord = Pa19TestSupport.coord(1, 3);
    map.getFilledTiles().add(filledCoord);

    map.undo(Pa19TestSupport.coord(1, 2));

    assertNull(Pa19TestSupport.fillable(map, 1, 2).getPipe());
    assertSame(second, Pa19TestSupport.fillable(map, 1, 3).getPipe());
    assertTrue(second.isFilled());
    assertTrue(map.getFilledTiles().contains(Pa19TestSupport.coord(1, 3)));
  }

  @Test
  void fillTiles_marksSourceAndFillsReachablePipesUpToDistance()
  {
    Map map = Pa19TestSupport.straightMap();
    Pipe p2 = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    Pipe p3 = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    Pipe p4 = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    Pipe p5 = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    assertTrue(map.tryPlacePipe(1, 2, p2));
    assertTrue(map.tryPlacePipe(1, 3, p3));
    assertTrue(map.tryPlacePipe(1, 4, p4));
    assertTrue(map.tryPlacePipe(1, 5, p5));

    map.fillTiles(0);
    assertTrue(map.getSourceCell().isFilled());
    assertFalse(p2.isFilled());
    assertFalse(p3.isFilled());

    map.fillTiles(1);
    assertTrue(map.getSourceCell().isFilled());
    assertTrue(p2.isFilled());
    assertFalse(p3.isFilled());
    assertFalse(p4.isFilled());

    map.fillTiles(2);
    assertTrue(p2.isFilled());
    assertTrue(p3.isFilled());
    assertFalse(p4.isFilled());
    assertFalse(p5.isFilled());

    assertSame(p2, Pa19TestSupport.fillable(map, 1, 2).getPipe());
    assertSame(p3, Pa19TestSupport.fillable(map, 1, 3).getPipe());
    assertEquals(PipeShape.HORIZONTAL, p2.getShape());
    assertEquals(PipeShape.HORIZONTAL, p3.getShape());
  }

  @Test
  void fillTiles_doesNotFillPipesWithWrongConnectionOrBeyondGap()
  {
    Map map = Pa19TestSupport.straightMap();
    Pipe wrongShape = Pa19TestSupport.pipe(PipeShape.VERTICAL);
    Pipe beyond = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    assertTrue(map.tryPlacePipe(1, 2, wrongShape));
    assertTrue(map.tryPlacePipe(1, 3, beyond));

    map.fillTiles(5);

    assertTrue(map.getSourceCell().isFilled());
    assertFalse(wrongShape.isFilled());
    assertFalse(beyond.isFilled());

    Map gapMap = Pa19TestSupport.straightMap();
    Pipe beforeGap = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    Pipe afterGap = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    assertTrue(gapMap.tryPlacePipe(1, 2, beforeGap));
    assertTrue(gapMap.tryPlacePipe(1, 4, afterGap));

    gapMap.fillTiles(5);

    assertTrue(beforeGap.isFilled());
    assertFalse(afterGap.isFilled());
  }

  @Test
  void fillTiles_recordsFilledCoordinatesWithoutDuplicates()
  {
    Map map = Pa19TestSupport.straightMap();
    Pipe p2 = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    Pipe p3 = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    assertTrue(map.tryPlacePipe(1, 2, p2));
    assertTrue(map.tryPlacePipe(1, 3, p3));

    map.fillTiles(1);
    map.fillTiles(2);
    map.fillTiles(3);

    EList<Coordinate> filled = map.getFilledTiles();
    Set<Coordinate> unique = new HashSet<Coordinate>(filled);
    assertEquals(filled.size(), unique.size());
    assertTrue(filled.contains(Pa19TestSupport.coord(1, 2)));
    assertTrue(filled.contains(Pa19TestSupport.coord(1, 3)));
    assertNotNull(map.getPrevFilledDistance());
  }

  @Test
  void checkPath_returnsTrueWhenConnectedPathExistsRegardlessOfFilledState()
  {
    Map map = Pa19TestSupport.straightMap();
    Pipe p2 = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    Pipe p3 = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    Pipe p4 = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    Pipe p5 = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    assertTrue(map.tryPlacePipe(1, 2, p2));
    assertTrue(map.tryPlacePipe(1, 3, p3));
    assertTrue(map.tryPlacePipe(1, 4, p4));
    assertTrue(map.tryPlacePipe(1, 5, p5));

    assertTrue(map.checkPath());
    p3.setFilled(true);
    p4.setFilled(true);
    assertTrue(map.checkPath());

    assertFalse(map.getSourceCell().isFilled());
    assertFalse(p2.isFilled());
    assertTrue(p3.isFilled());
    assertTrue(p4.isFilled());
    assertFalse(p5.isFilled());
    assertTrue(map.getFilledTiles().isEmpty());
  }

  @Test
  void checkPath_returnsFalseWhenPathIsMissingOrBroken()
  {
    Map emptyMap = Pa19TestSupport.straightMap();
    assertFalse(emptyMap.checkPath());

    Map brokenMap = Pa19TestSupport.straightMap();
    assertTrue(brokenMap.tryPlacePipe(1, 2, Pa19TestSupport.pipe(PipeShape.HORIZONTAL)));
    assertTrue(brokenMap.tryPlacePipe(1, 3, Pa19TestSupport.pipe(PipeShape.VERTICAL)));
    assertTrue(brokenMap.tryPlacePipe(1, 4, Pa19TestSupport.pipe(PipeShape.HORIZONTAL)));
    assertTrue(brokenMap.tryPlacePipe(1, 5, Pa19TestSupport.pipe(PipeShape.HORIZONTAL)));
    assertFalse(brokenMap.checkPath());
  }

  @Test
  void checkPath_handlesBentPathThroughCornerPipe()
  {
    Map map = Pa19Factory.eINSTANCE.createPa19Helper().mapFromString(
        5, 7,
        "#######\n"
        + "#>....#\n"
        + "#.....#\n"
        + "#.....#\n"
        + "###^###");
    assertTrue(map.tryPlacePipe(1, 2, Pa19TestSupport.pipe(PipeShape.HORIZONTAL)));
    assertTrue(map.tryPlacePipe(1, 3, Pa19TestSupport.pipe(PipeShape.BOTTOM_LEFT)));
    assertTrue(map.tryPlacePipe(2, 3, Pa19TestSupport.pipe(PipeShape.VERTICAL)));
    assertTrue(map.tryPlacePipe(3, 3, Pa19TestSupport.pipe(PipeShape.VERTICAL)));

    assertTrue(map.checkPath());

    map.undo(Pa19TestSupport.coord(3, 3));
    assertFalse(map.checkPath());
  }

  @Test
  void hasLost_isFalseBeforeWaterStartsAndWhenFlowAdvances()
  {
    Map map = Pa19TestSupport.straightMap();
    Pipe p2 = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    Pipe p3 = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    assertTrue(map.tryPlacePipe(1, 2, p2));
    assertTrue(map.tryPlacePipe(1, 3, p3));

    assertFalse(map.hasLost());

    map.fillTiles(1);
    assertTrue(p2.isFilled());
    assertFalse(map.hasLost());

    map.fillTiles(2);
    assertTrue(p3.isFilled());
    assertFalse(map.hasLost());
  }

  @Test
  void hasLost_becomesTrueWhenAdvancingFlowFillsNoNewTiles()
  {
    Map map = Pa19TestSupport.straightMap();
    Pipe beforeGap = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    Pipe afterGap = Pa19TestSupport.pipe(PipeShape.HORIZONTAL);
    assertTrue(map.tryPlacePipe(1, 2, beforeGap));
    assertTrue(map.tryPlacePipe(1, 4, afterGap));

    map.fillTiles(1);
    assertTrue(beforeGap.isFilled());
    assertFalse(map.hasLost());

    map.fillTiles(2);
    assertTrue(map.hasLost());
    assertFalse(afterGap.isFilled());

    assertTrue(map.hasLost());
    assertFalse(afterGap.isFilled());
  }
}
