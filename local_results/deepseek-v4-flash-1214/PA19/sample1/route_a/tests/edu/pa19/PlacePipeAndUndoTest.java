package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PlacePipeAndUndoTest {

  private Pa19Helper helper;

  private static final String GRID_EMPTY_TARGET =
      "#####\n"
      + "W...#\n"
      + "W>..<\n"
      + "W...#\n"
      + "#####";

  private static final String GRID_WALL_TARGET =
      "#####\n"
      + "WW..#\n"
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

  private Game newGame(String grid, String... pipeReps) {
    return helper.gameFromString(5, 5, 2, grid, pipes(pipeReps));
  }

  private List<Pipe> snapshotQueue(Game game) {
    return new ArrayList<Pipe>(game.getPipeQueue().getPipeQueue());
  }

  @Test
  void test_01_place_pipe_and_undo_01() {
    Game game = newGame(GRID_EMPTY_TARGET, "HZ");
    Pipe placedPipe = game.getPipeQueue().getPipeQueue().get(0);

    boolean placed = game.placePipe(1, 'A');
    assertTrue(placed);
    assertEquals(1, game.getNumOfSteps());
    Cell cell = game.getMap().getCell()[1][1];
    assertTrue(cell instanceof FillableCell);
    assertSame(placedPipe, ((FillableCell) cell).getPipe());
    assertEquals(1, game.getCellStack().getStack().size());
    assertEquals(game.getPipeQueue().getMaxGenLength(), game.getPipeQueue().getPipeQueue().size());
    assertNotSame(placedPipe, game.getPipeQueue().getPipeQueue().get(0));

    boolean undone = game.undoStep();
    assertTrue(undone);
    assertEquals(2, game.getNumOfSteps());
    assertNull(((FillableCell) cell).getPipe());
    assertSame(placedPipe, game.getPipeQueue().peek());
    assertTrue(game.getCellStack().getStack().isEmpty());
    assertEquals(1, game.getCellStack().getUndoCount());
  }

  @Test
  void test_01_place_pipe_and_undo_02() {
    Game game = newGame(GRID_WALL_TARGET, "HZ");
    List<Pipe> queueBefore = snapshotQueue(game);
    Cell targetBefore = game.getMap().getCell()[1][1];
    assertTrue(targetBefore instanceof Wall);

    boolean placed = game.placePipe(1, 'A');
    assertFalse(placed);
    assertEquals(0, game.getNumOfSteps());
    assertSame(targetBefore, game.getMap().getCell()[1][1]);
    assertEquals(queueBefore.size(), game.getPipeQueue().getPipeQueue().size());
    for (int i = 0; i < queueBefore.size(); i++) {
      assertSame(queueBefore.get(i), game.getPipeQueue().getPipeQueue().get(i));
    }
    assertTrue(game.getCellStack().getStack().isEmpty());
    assertEquals(0, game.getCellStack().getUndoCount());

    boolean undone = game.undoStep();
    assertFalse(undone);
    assertEquals(0, game.getNumOfSteps());
    assertTrue(game.getCellStack().getStack().isEmpty());
    assertEquals(0, game.getCellStack().getUndoCount());
    assertEquals(queueBefore.size(), game.getPipeQueue().getPipeQueue().size());
    for (int i = 0; i < queueBefore.size(); i++) {
      assertSame(queueBefore.get(i), game.getPipeQueue().getPipeQueue().get(i));
    }
  }
}
