package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DelayAndWaterFlowTest {

  private Pa19Helper helper;

  private static final String GRID_POSITIVE_DISTANCE =
      "#######\n"
      + "W.....#\n"
      + "W>....<\n"
      + "W.....#\n"
      + "#######";

  private static final String GRID_ZERO_DISTANCE =
      "#####\n"
      + "W...#\n"
      + "W>..<\n"
      + "W...#\n"
      + "#####";

  @BeforeEach
  void setUp() {
    helper = Pa19Factory.eINSTANCE.createPa19Helper();
  }

  private EList<Pipe> pipes(String... reps) {
    BasicEList<Pipe> list = new BasicEList<Pipe>();
    for (String rep : reps) {
      list.add(helper.pipeFromString(rep));
    }
    return list;
  }

  private void attachTerminations(Map map) {
    for (int r = 0; r < map.getRows(); r++) {
      for (int c = 0; c < map.getCols(); c++) {
        Cell cell = map.getCell()[r][c];
        if (cell instanceof TerminationCell) {
          TerminationCell tc = (TerminationCell) cell;
          if (tc.getType() == TerminationType.SOURCE) {
            map.setSourceCell(tc);
          } else if (tc.getType() == TerminationType.SINK) {
            map.setSinkCell(tc);
          }
        }
      }
    }
  }

  private Cell[][] cellsWithPipes(String grid, int rows, int cols, int[][] positions, String[] reps) {
    Cell[][] cells = Deserializer.parseString(rows, cols, grid);
    for (int i = 0; i < positions.length; i++) {
      Coordinate coord = Pa19Factory.eINSTANCE.createCoordinate();
      coord.setRow(positions[i][0]);
      coord.setCol(positions[i][1]);
      cells[positions[i][0]][positions[i][1]] =
          helper.createFillableCell(coord, helper.pipeFromString(reps[i]));
    }
    return cells;
  }

  private Game buildGame(int rows, int cols, int delay, String grid,
      int[][] positions, String[] pipeReps) {
    Cell[][] cells = cellsWithPipes(grid, rows, cols, positions, pipeReps);
    Game game = helper.createGame(rows, cols, delay, cells, pipes("HZ", "VT", "TL", "TR", "BL"));
    attachTerminations(game.getMap());
    return game;
  }

  private int countCoordinates(EList<Coordinate> coords, Coordinate target) {
    int count = 0;
    for (Coordinate c : coords) {
      if (target.equals(c)) {
        count++;
      }
    }
    return count;
  }

  @Test
  void test_03_delay_and_water_flow_01() {
    int[][] positions = {{2, 2}, {2, 3}, {2, 4}, {2, 5}};
    String[] reps = {"HZ", "HZ", "HZ", "HZ"};
    Game game = buildGame(5, 7, 0, GRID_POSITIVE_DISTANCE, positions, reps);
    DelayBar delayBar = game.getDelayBar();
    int initialValue = delayBar.getInitialValue();

    delayBar.countdown();
    assertEquals(initialValue - 1, delayBar.getCurrentValue());
    assertEquals(initialValue, delayBar.getInitialValue());

    int distance = delayBar.distance();
    assertTrue(distance >= 0);
    assertEquals(initialValue - 1, delayBar.getCurrentValue());

    int currentBeforeUpdate = delayBar.getCurrentValue();
    int stepsBefore = game.getNumOfSteps();
    int stackBefore = game.getCellStack().getStack().size();
    int queueBefore = game.getPipeQueue().getPipeQueue().size();

    game.updateState();
    assertEquals(currentBeforeUpdate - 1, delayBar.getCurrentValue());
    assertTrue(game.getMap().getSourceCell().isFilled());
    assertEquals(stepsBefore, game.getNumOfSteps());
    assertEquals(stackBefore, game.getCellStack().getStack().size());
    assertEquals(queueBefore, game.getPipeQueue().getPipeQueue().size());

    Map map = game.getMap();
    map.fillTiles(1);

    FillableCell firstPipeCell = (FillableCell) map.getCell()[2][2];
    FillableCell farPipeCell = (FillableCell) map.getCell()[2][5];
    assertNotNull(firstPipeCell.getPipe());
    assertTrue(firstPipeCell.getPipe().isFilled());
    assertNotNull(farPipeCell.getPipe());
    assertFalse(farPipeCell.getPipe().isFilled());
    assertTrue(map.getFilledTiles().contains(firstPipeCell.getCoord()));
    assertEquals(1, countCoordinates(map.getFilledTiles(), firstPipeCell.getCoord()));
    assertNotNull(map.getPrevFilledDistance());
    assertTrue(map.getPrevFilledDistance() >= 0);
    assertTrue(map.getPrevFilledTiles() >= 0);
  }

  @Test
  void test_03_delay_and_water_flow_02() {
    int[][] positions = {{1, 1}};
    String[] reps = {"HZ"};
    Game game = buildGame(5, 5, 0, GRID_ZERO_DISTANCE, positions, reps);
    DelayBar delayBar = game.getDelayBar();
    int initialValue = delayBar.getInitialValue();

    delayBar.countdown();
    assertEquals(initialValue - 1, delayBar.getCurrentValue());
    assertEquals(initialValue, delayBar.getInitialValue());

    int distance = delayBar.distance();
    assertTrue(distance >= 0);
    assertEquals(initialValue - 1, delayBar.getCurrentValue());

    int currentBeforeUpdate = delayBar.getCurrentValue();
    int stepsBefore = game.getNumOfSteps();
    int stackBefore = game.getCellStack().getStack().size();
    int queueBefore = game.getPipeQueue().getPipeQueue().size();

    game.updateState();
    assertEquals(currentBeforeUpdate - 1, delayBar.getCurrentValue());
    assertTrue(game.getMap().getSourceCell().isFilled());
    assertEquals(stepsBefore, game.getNumOfSteps());
    assertEquals(stackBefore, game.getCellStack().getStack().size());
    assertEquals(queueBefore, game.getPipeQueue().getPipeQueue().size());

    Map map = game.getMap();
    map.fillTiles(0);

    assertTrue(map.getSourceCell().isFilled());
    FillableCell pipeCell = (FillableCell) map.getCell()[1][1];
    assertNotNull(pipeCell.getPipe());
    assertFalse(pipeCell.getPipe().isFilled());
    assertNotNull(map.getPrevFilledDistance());
    assertTrue(map.getPrevFilledDistance() >= 0);
  }

  @Test
  void test_03_delay_and_water_flow_03() {
    int[][] positions = {{1, 1}};
    String[] reps = {"HZ"};
    Game game = buildGame(5, 5, 3, GRID_ZERO_DISTANCE, positions, reps);
    DelayBar delayBar = game.getDelayBar();
    int initialValue = delayBar.getInitialValue();

    delayBar.countdown();
    assertEquals(initialValue - 1, delayBar.getCurrentValue());
    assertEquals(initialValue, delayBar.getInitialValue());

    int distance = delayBar.distance();
    assertTrue(distance >= 0);
    assertEquals(initialValue - 1, delayBar.getCurrentValue());

    game.updateState();
    assertFalse(game.getMap().getSourceCell().isFilled());
    FillableCell pipeCell = (FillableCell) game.getMap().getCell()[1][1];
    assertNotNull(pipeCell.getPipe());
    assertFalse(pipeCell.getPipe().isFilled());

    int currentBeforeUpdate = delayBar.getCurrentValue();
    int stepsBefore = game.getNumOfSteps();
    int stackBefore = game.getCellStack().getStack().size();
    int queueBefore = game.getPipeQueue().getPipeQueue().size();

    game.updateState();
    assertEquals(currentBeforeUpdate - 1, delayBar.getCurrentValue());
    assertTrue(game.getMap().getSourceCell().isFilled());
    assertEquals(stepsBefore, game.getNumOfSteps());
    assertEquals(stackBefore, game.getCellStack().getStack().size());
    assertEquals(queueBefore, game.getPipeQueue().getPipeQueue().size());

    Map map = game.getMap();
    map.fillTiles(0);

    assertTrue(map.getSourceCell().isFilled());
    assertFalse(pipeCell.getPipe().isFilled());
    assertNotNull(map.getPrevFilledDistance());
    assertTrue(map.getPrevFilledDistance() >= 0);
  }
}
