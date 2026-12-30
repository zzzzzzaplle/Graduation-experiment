package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PipeQueueScenarioTest {

    private Pa19Helper helper;

    @BeforeEach
    void setUp() {
        helper = Pa19Factory.eINSTANCE.createPa19Helper();
    }

    private Pipe makePipe(String code) {
        return helper.pipeFromString(code);
    }

    @Test
    void peekReturnsFrontWithoutConsumingAndNullWhenEmpty() {
        PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
        assertNull(queue.peek());

        Pipe p1 = makePipe("HZ");
        Pipe p2 = makePipe("VT");
        queue.getPipeQueue().add(p1);
        queue.getPipeQueue().add(p2);

        assertSame(p1, queue.peek());
        assertEquals(2, queue.getPipeQueue().size());
        assertSame(p1, queue.getPipeQueue().get(0));
        assertSame(p2, queue.getPipeQueue().get(1));
    }

    @Test
    void consumeRemovesFrontAndReplenishesToMaxGenLength() {
        PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
        Pipe p1 = makePipe("HZ");
        Pipe p2 = makePipe("VT");
        Pipe p3 = makePipe("TL");
        queue.getPipeQueue().add(p1);
        queue.getPipeQueue().add(p2);
        queue.getPipeQueue().add(p3);

        queue.consume();

        assertEquals(queue.getMaxGenLength(), queue.getPipeQueue().size());
        assertEquals(5, queue.getPipeQueue().size());
        assertFalse(queue.getPipeQueue().contains(p1));
        assertSame(p2, queue.getPipeQueue().get(0));
        assertSame(p3, queue.getPipeQueue().get(1));
        for (int i = 2; i < queue.getPipeQueue().size(); i++) {
            Pipe generated = queue.getPipeQueue().get(i);
            assertNotNull(generated);
            assertFalse(generated.isFilled());
            assertTrue(PipeShape.VALUES.contains(generated.getShape()));
        }
    }

    @Test
    void consumeDoesNotAppendOrTrimWhenQueueAlreadyHasMaxOrMore() {
        PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
        List<Pipe> originals = new ArrayList<Pipe>();
        for (int i = 0; i < 7; i++) {
            Pipe p = makePipe("HZ");
            originals.add(p);
            queue.getPipeQueue().add(p);
        }

        queue.consume();

        assertEquals(6, queue.getPipeQueue().size());
        assertFalse(queue.getPipeQueue().contains(originals.get(0)));
        for (int i = 0; i < 6; i++) {
            assertSame(originals.get(i + 1), queue.getPipeQueue().get(i));
        }
    }

    @Test
    void consumeAppendsOnlyEnoughWhenRemainingIsBelowMax() {
        PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
        queue.getPipeQueue().add(makePipe("HZ"));
        queue.getPipeQueue().add(makePipe("VT"));
        queue.getPipeQueue().add(makePipe("TL"));
        queue.getPipeQueue().add(makePipe("TR"));

        queue.consume();

        assertEquals(5, queue.getPipeQueue().size());
    }

    @Test
    void undoInsertsRestoredPipeAtFrontWithoutTrimming() {
        PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
        queue.getPipeQueue().add(makePipe("HZ"));
        queue.getPipeQueue().add(makePipe("VT"));
        queue.getPipeQueue().add(makePipe("TL"));
        queue.consume();
        List<Pipe> before = new ArrayList<Pipe>(queue.getPipeQueue());

        Pipe restored = makePipe("BR");
        queue.undo(restored);

        assertEquals(before.size() + 1, queue.getPipeQueue().size());
        assertEquals(6, queue.getPipeQueue().size());
        assertSame(restored, queue.getPipeQueue().get(0));
        for (int i = 0; i < before.size(); i++) {
            assertSame(before.get(i), queue.getPipeQueue().get(i + 1));
        }
    }

    @Test
    void generateNewPipeReturnsUnfilledPipeWithSupportedShape() {
        PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();

        for (int i = 0; i < 20; i++) {
            Pipe generated = queue.generateNewPipe();
            assertNotNull(generated);
            assertFalse(generated.isFilled());
            assertNotNull(generated.getShape());
            assertTrue(PipeShape.VALUES.contains(generated.getShape()));
        }
        assertTrue(queue.getPipeQueue().isEmpty());
    }
}
