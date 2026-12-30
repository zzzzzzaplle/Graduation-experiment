package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MapPlacementPathScenarioTest
{
  private static final String GRID =
      "WWWWW\n" +
      "W...W\n" +
      "W>..<\n" +
      "W...W\n" +
      "WWWWW";

  private Pa19Helper helper;
  private Map map;

  @BeforeEach
  void setUp()
  {
    helper = Pa19Factory.eINSTANCE.createPa19Helper();
    map = helper.mapFromString(5, 5, GRID);
  }

  @Test
  void tryPlacePipeValidatesBoundsCellTypeAndOccupancy()
  {
    Pipe hz = helper.pipeFromString("HZ");

    assertFalse(map.tryPlacePipe(0, 1, hz));   // wall row
    assertFalse(map.tryPlacePipe(1, 0, hz));   // wall column
    assertFalse(map.tryPlacePipe(4, 1, hz));   // wall row
    assertFalse(map.tryPlacePipe(2, 1, hz));   // source cell
    assertFalse(map.tryPlacePipe(-1, 1, hz));  // out of bounds
    assertFalse(map.tryPlacePipe(1, 9, hz));   // out of bounds

    assertNull(((FillableCell) map.getCell()[1][1]).getPipe());

    assertTrue(map.tryPlacePipe(1, 1, hz));
    assertSame(hz, ((FillableCell) map.getCell()[1][1]).getPipe());

    assertFalse(map.tryPlacePipe(1, 1, helper.pipeFromString("VT")));
    assertSame(hz, ((FillableCell) map.getCell()[1][1]).getPipe());
  }

  @Test
  void undoClearsOnlyTheSelectedCell()
  {
    Pipe p1 = helper.pipeFromString("HZ");
    Pipe p2 = helper.pipeFromString("VT");
    assertTrue(map.tryPlacePipe(1, 1, p1));
    assertTrue(map.tryPlacePipe(1, 2, p2));

    Coordinate coord = Pa19Factory.eINSTANCE.createCoordinate();
    coord.setRow(1);
    coord.setCol(1);
    map.undo(coord);

    assertNull(((FillableCell) map.getCell()[1][1]).getPipe());
    assertSame(p2, ((FillableCell) map.getCell()[1][2]).getPipe());
  }

  @Test
  void checkPathDetectsCompleteSourceToSinkConnection()
  {
    assertFalse(map.checkPath());

    assertTrue(map.tryPlacePipe(2, 2, helper.pipeFromString("HZ")));
    assertFalse(map.checkPath());

    assertTrue(map.tryPlacePipe(2, 3, helper.pipeFromString("HZ")));
    assertTrue(map.checkPath());

    Coordinate lastPipe = Pa19Factory.eINSTANCE.createCoordinate();
    lastPipe.setRow(2);
    lastPipe.setCol(3);
    map.undo(lastPipe);
    assertFalse(map.checkPath());

    assertTrue(map.tryPlacePipe(2, 3, helper.pipeFromString("VT")));
    assertFalse(map.checkPath());
  }

  @Test
  void checkPathIsIndependentOfFilledState()
  {
    assertTrue(map.tryPlacePipe(2, 2, helper.pipeFromString("HZ")));
    assertTrue(map.tryPlacePipe(2, 3, helper.pipeFromString("HZ")));

    Pipe first = ((FillableCell) map.getCell()[2][2]).getPipe();
    Pipe second = ((FillableCell) map.getCell()[2][3]).getPipe();
    assertFalse(first.isFilled());
    assertFalse(second.isFilled());
    assertTrue(map.checkPath());
  }
}
