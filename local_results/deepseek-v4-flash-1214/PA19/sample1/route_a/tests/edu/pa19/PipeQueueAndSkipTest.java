package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PipeQueueAndSkipTest {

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

  @Test
  void test_02_pipe_queue_and_skip_01() {
    PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
    int sizeBefore = queue.getPipeQueue().size();

    Pipe generated = queue.generateNewPipe();
    assertNotNull(generated);
    assertFalse(generated.isFilled());
    assertTrue(PipeShape.VALUES.contains(generated.getShape()));
    assertEquals(sizeBefore, queue.getPipeQueue().size());
    assertTrue(queue.getPipeQueue().isEmpty());

    Pipe peeked = queue.peek();
    assertNull(peeked);
    assertTrue(queue.getPipeQueue().isEmpty());
  }

  @Test
  void test_02_pipe_queue_and_skip_02() {
    PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
    queue.getPipeQueue().add(helper.pipeFromString("HZ"));
    queue.getPipeQueue().add(helper.pipeFromString("VT"));
    queue.getPipeQueue().add(helper.pipeFromString("TL"));
    queue.getPipeQueue().add(helper.pipeFromString("TR"));
    queue.getPipeQueue().add(helper.pipeFromString("BL"));
    List<Pipe> snapshot = new ArrayList<Pipe>(queue.getPipeQueue());
    Pipe restoredPipe = snapshot.get(0);

    Pipe generated = queue.generateNewPipe();
    assertNotNull(generated);
    assertFalse(generated.isFilled());
    assertTrue(PipeShape.VALUES.contains(generated.getShape()));
    assertEquals(snapshot.size(), queue.getPipeQueue().size());
    for (int i = 0; i < snapshot.size(); i++) {
      assertSame(snapshot.get(i), queue.getPipeQueue().get(i));
    }

    Pipe peeked = queue.peek();
    assertSame(snapshot.get(0), peeked);
    assertEquals(snapshot.size(), queue.getPipeQueue().size());
    for (int i = 0; i < snapshot.size(); i++) {
      assertSame(snapshot.get(i), queue.getPipeQueue().get(i));
    }

    queue.consume();
    assertEquals(queue.getMaxGenLength(), queue.getPipeQueue().size());
    assertFalse(queue.getPipeQueue().contains(snapshot.get(0)));
    List<Pipe> remaining = new ArrayList<Pipe>(queue.getPipeQueue());
    for (int i = 1; i < snapshot.size(); i++) {
      assertSame(snapshot.get(i), queue.getPipeQueue().get(i - 1));
    }

    int sizeBeforeUndo = queue.getPipeQueue().size();
    queue.undo(restoredPipe);
    assertSame(restoredPipe, queue.peek());
    assertEquals(sizeBeforeUndo + 1, queue.getPipeQueue().size());
    for (int i = 0; i < remaining.size(); i++) {
      assertSame(remaining.get(i), queue.getPipeQueue().get(i + 1));
    }

    EList<Pipe> gamePipes = pipes("HZ", "VT", "TL", "TR", "BL");
    Game game = helper.gameFromString(5, 5, 2, GRID, gamePipes);
    int stepsBefore = game.getNumOfSteps();
    int delayBefore = game.getDelayBar().getCurrentValue();
    int stackBefore = game.getCellStack().getStack().size();
    Cell[][] cellsBefore = game.getMap().getCell();
    Cell cell11Before = cellsBefore[1][1];

    game.skipPipe();

    assertEquals(stepsBefore + 1, game.getNumOfSteps());
    assertEquals(game.getPipeQueue().getMaxGenLength(), game.getPipeQueue().getPipeQueue().size());
    assertSame(cellsBefore, game.getMap().getCell());
    assertSame(cell11Before, game.getMap().getCell()[1][1]);
    assertEquals(delayBefore, game.getDelayBar().getCurrentValue());
    assertEquals(stackBefore, game.getCellStack().getStack().size());
  }
}
