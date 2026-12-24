package edu.pa19;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;

public final class Pa19TestSupport
{
  public static final int ROWS = 3;
  public static final int COLS = 7;
  public static final String STRAIGHT_MAP = "#######\n#>....<\n#######";

  private Pa19TestSupport()
  {
  }

  public static Pa19Helper helper()
  {
    return Pa19Factory.eINSTANCE.createPa19Helper();
  }

  public static Pipe pipe(final String rep)
  {
    return helper().pipeFromString(rep);
  }

  public static Pipe pipe(final PipeShape shape)
  {
    Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
    pipe.setShape(shape);
    return pipe;
  }

  public static EList<Pipe> pipes(final Pipe... pipes)
  {
    BasicEList<Pipe> list = new BasicEList<Pipe>();
    for (Pipe pipe : pipes)
    {
      list.add(pipe);
    }
    return list;
  }

  public static Map straightMap()
  {
    return helper().mapFromString(ROWS, COLS, STRAIGHT_MAP);
  }

  public static Game straightGame(final int delay, final Pipe... pipes)
  {
    return helper().gameFromString(ROWS, COLS, delay, STRAIGHT_MAP, pipes(pipes));
  }

  public static Game straightGame(final int delay)
  {
    return straightGame(delay, pipe("HZ"), pipe("VT"), pipe("TL"), pipe("TR"), pipe("CR"));
  }

  public static Coordinate coord(final int row, final int col)
  {
    Coordinate coord = Pa19Factory.eINSTANCE.createCoordinate();
    coord.setRow(row);
    coord.setCol(col);
    return coord;
  }

  public static FillableCell fillable(final Map map, final int row, final int col)
  {
    return (FillableCell) map.getCell()[row][col];
  }
}
