package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LossConditionCheckTest {

  private Pa19Helper helper;

  private static final String GRID =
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

  private Game buildGame(int delay, boolean withReachablePipe) {
    Cell[][] cells = Deserializer.parseString(5, 5, GRID);
    if (withReachablePipe) {
      Coordinate coord = Pa19Factory.eINSTANCE.createCoordinate();
      coord.setRow(2);
      coord.setCol(2);
      cells[2][2] = helper.createFillableCell(coord, helper.pipeFromString("HZ"));
    }
    Game game = helper.createGame(5, 5, delay, cells, pipes("HZ", "VT", "TL", "TR", "BL"));
    attachTerminations(game.getMap());
    return game;
  }

  @Test
  void test_05_loss_condition_check_01() {
    Game game = buildGame(0, true);
    game.getDelayBar().setCurrentValue(-5);
    game.updateState();

    Map map = game.getMap();
    FillableCell pipeCell = (FillableCell) map.getCell()[2][2];
    assertNotNull(pipeCell.getPipe());
    assertTrue(pipeCell.getPipe().isFilled());
    assertTrue(map.getFilledTiles().contains(pipeCell.getCoord()));
    assertFalse(map.hasLost());
    assertFalse(game.hasLost());
  }

  @Test
  void test_05_loss_condition_check_02() {
    Game game = buildGame(5, true);
    int currentBefore = game.getDelayBar().getCurrentValue();
    assertEquals(5, currentBefore);

    game.updateState();

    assertEquals(currentBefore - 1, game.getDelayBar().getCurrentValue());
    assertFalse(game.getMap().getSourceCell().isFilled());
    assertFalse(game.hasLost());
    FillableCell pipeCell = (FillableCell) game.getMap().getCell()[2][2];
    assertNotNull(pipeCell.getPipe());
    assertFalse(pipeCell.getPipe().isFilled());
  }

  @Test
  void test_05_loss_condition_check_03() {
    Game game = buildGame(0, false);
    game.getDelayBar().setCurrentValue(-5);
    game.updateState();

    Map map = game.getMap();
    assertTrue(game.getDelayBar().getCurrentValue() <= 0);
    assertTrue(map.getSourceCell().isFilled());
    assertNotNull(map.getPrevFilledDistance());
    assertTrue(map.getPrevFilledDistance() > 0);
    assertTrue(map.hasLost());
    int filledTilesBefore = map.getFilledTiles().size();
    assertTrue(game.hasLost());
    assertEquals(filledTilesBefore, map.getFilledTiles().size());
  }
}
