package edu.pa19;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;

final class TestFixtures {
  static final Pa19Helper HELPER = Pa19Factory.eINSTANCE.createPa19Helper();
  static final String MAP_4_STD = "W>WW\nW..W\nW.>W\nWWWW";
  static final String MAP_4_WATER = "WWWW\nW>.>\nWWWW\nWWWW";
  static final String MAP_5_WATER = "WWWWW\nW>..>\nWWWWW\nWWWWW\nWWWWW";

  private TestFixtures() {
  }

  static Pipe pipe(String rep) {
    return HELPER.pipeFromString(rep);
  }

  static EList<Pipe> pipes(String... reps) {
    EList<Pipe> list = new BasicEList<Pipe>();
    for (String rep : reps) {
      list.add(pipe(rep));
    }
    return list;
  }

  static EList<Pipe> defaultPipes() {
    return pipes("HZ", "VT", "TL", "TR", "BL");
  }

  static Coordinate coord(int row, int col) {
    Coordinate c = Pa19Factory.eINSTANCE.createCoordinate();
    c.setRow(row);
    c.setCol(col);
    return c;
  }

  static FillableCell fillable(Map map, int row, int col) {
    return (FillableCell) map.getCell()[row][col];
  }

  static boolean validShape(Pipe pipe) {
    return pipe != null && pipe.getShape() != null && PipeShape.VALUES.contains(pipe.getShape());
  }

  static Game game(int rows, int cols, int delay, String cells, EList<Pipe> pipes) {
    return HELPER.gameFromString(rows, cols, delay, cells, pipes);
  }

  static Map map(int rows, int cols, String cells) {
    return HELPER.mapFromString(rows, cols, cells);
  }
}
