package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WinPathCheckTest {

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

  private Game buildGame(String... pipeReps) {
    Cell[][] cells = Deserializer.parseString(5, 5, GRID);
    int[][] positions = {{2, 2}, {2, 3}};
    for (int i = 0; i < positions.length; i++) {
      Coordinate coord = Pa19Factory.eINSTANCE.createCoordinate();
      coord.setRow(positions[i][0]);
      coord.setCol(positions[i][1]);
      cells[positions[i][0]][positions[i][1]] =
          helper.createFillableCell(coord, helper.pipeFromString(pipeReps[i]));
    }
    Game game = helper.createGame(5, 5, 2, cells, pipes("HZ", "VT", "TL", "TR", "BL"));
    attachTerminations(game.getMap());
    return game;
  }

  @Test
  void test_04_win_path_check_01() {
    Game game = buildGame("HZ", "HZ");
    Map map = game.getMap();
    int filledTilesBefore = map.getFilledTiles().size();
    boolean sourceFilledBefore = map.getSourceCell().isFilled();
    boolean sinkFilledBefore = map.getSinkCell().isFilled();
    boolean pipe1FilledBefore = ((FillableCell) map.getCell()[2][2]).getPipe().isFilled();
    boolean pipe2FilledBefore = ((FillableCell) map.getCell()[2][3]).getPipe().isFilled();

    assertTrue(game.hasWon());
    assertFalse(pipe1FilledBefore);
    assertFalse(pipe2FilledBefore);
    assertEquals(filledTilesBefore, map.getFilledTiles().size());
    assertEquals(sourceFilledBefore, map.getSourceCell().isFilled());
    assertEquals(sinkFilledBefore, map.getSinkCell().isFilled());
    assertFalse(((FillableCell) map.getCell()[2][2]).getPipe().isFilled());
    assertFalse(((FillableCell) map.getCell()[2][3]).getPipe().isFilled());

    assertTrue(map.checkPath());
    assertEquals(filledTilesBefore, map.getFilledTiles().size());
    assertEquals(sourceFilledBefore, map.getSourceCell().isFilled());
    assertEquals(sinkFilledBefore, map.getSinkCell().isFilled());
  }

  @Test
  void test_04_win_path_check_02() {
    Game game = buildGame("HZ", "VT");
    Map map = game.getMap();
    assertNotNull(map.getSourceCell());
    assertNotNull(map.getSinkCell());
    int filledTilesBefore = map.getFilledTiles().size();
    boolean sourceFilledBefore = map.getSourceCell().isFilled();
    boolean sinkFilledBefore = map.getSinkCell().isFilled();

    assertFalse(game.hasWon());
    assertEquals(filledTilesBefore, map.getFilledTiles().size());
    assertEquals(sourceFilledBefore, map.getSourceCell().isFilled());
    assertEquals(sinkFilledBefore, map.getSinkCell().isFilled());
    assertFalse(((FillableCell) map.getCell()[2][2]).getPipe().isFilled());
    assertFalse(((FillableCell) map.getCell()[2][3]).getPipe().isFilled());

    assertFalse(map.checkPath());
    assertEquals(filledTilesBefore, map.getFilledTiles().size());
    assertEquals(sourceFilledBefore, map.getSourceCell().isFilled());
    assertEquals(sinkFilledBefore, map.getSinkCell().isFilled());
  }
}
