package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class SkipAndQueueRefillScenarioTest {

    private static final String MAP =
            "#####\n" +
            "#...#\n" +
            "#>..#\n" +
            "#...#\n" +
            "#####";

    private Pa19Helper helper;
    private Pipe p1;
    private Pipe p2;
    private Pipe p3;
    private Game game;

    @BeforeEach
    void setUp() {
        helper = Pa19Factory.eINSTANCE.createPa19Helper();
        p1 = helper.pipeFromString("HZ");
        p2 = helper.pipeFromString("VT");
        p3 = helper.pipeFromString("TL");
        EList<Pipe> pipes = new BasicEList<Pipe>();
        pipes.add(p1);
        pipes.add(p2);
        pipes.add(p3);
        game = helper.gameFromString(5, 5, 3, MAP, pipes);
        Map map = game.getMap();
        map.setSourceCell((TerminationCell) map.getCell()[2][1]);
        map.setSinkCell((TerminationCell) map.getCell()[2][4]);
    }

    @Test
    void skipConsumesFrontPipeAndRefillsQueue() {
        int max = game.getPipeQueue().getMaxGenLength();
        assertEquals(max, game.getPipeQueue().getPipeQueue().size());
        assertSame(p1, game.getPipeQueue().peek());

        game.skipPipe();

        assertEquals(1, game.getNumOfSteps());
        assertSame(p2, game.getPipeQueue().peek());
        assertEquals(max, game.getPipeQueue().getPipeQueue().size());
        assertFalse(game.getPipeQueue().getPipeQueue().contains(p1));
    }

    @Test
    void repeatedSkipsAlwaysKeepQueueFull() {
        int max = game.getPipeQueue().getMaxGenLength();
        for (int i = 0; i < 8; i++) {
            game.skipPipe();
        }
        assertEquals(8, game.getNumOfSteps());
        assertEquals(max, game.getPipeQueue().getPipeQueue().size());
        assertNotNull(game.getPipeQueue().peek());
    }

    @Test
    void generateNewPipeProducesUnfilledPipeWithoutModifyingQueue() {
        PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
        Pipe generated = queue.generateNewPipe();

        assertNotNull(generated);
        assertNotNull(generated.getShape());
        assertFalse(generated.isFilled());
        assertTrue(queue.getPipeQueue().isEmpty());
    }
}
