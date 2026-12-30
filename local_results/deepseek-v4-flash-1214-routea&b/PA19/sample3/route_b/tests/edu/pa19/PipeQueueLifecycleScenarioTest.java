package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PipeQueueLifecycleScenarioTest {

    @Test
    void peekOnEmptyQueueReturnsNull() {
        PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
        assertNull(queue.peek());
    }

    @Test
    void generateNewPipeReturnsUnfilledPipeWithValidShape() {
        PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
        Pipe pipe = queue.generateNewPipe();

        assertNotNull(pipe);
        assertFalse(pipe.isFilled());
        assertNotNull(pipe.getShape());
        assertTrue(PipeShape.VALUES.contains(pipe.getShape()));
    }

    @Test
    void consumeRemovesFrontRefillsAndUndoRestoresPipeAtFront() {
        Pa19Helper helper = ScenarioFixtures.helper();
        PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
        Pipe p1 = helper.pipeFromString("HZ");
        Pipe p2 = helper.pipeFromString("VT");
        Pipe p3 = helper.pipeFromString("TL");
        Pipe p4 = helper.pipeFromString("TR");
        Pipe p5 = helper.pipeFromString("BL");
        queue.getPipeQueue().add(p1);
        queue.getPipeQueue().add(p2);
        queue.getPipeQueue().add(p3);
        queue.getPipeQueue().add(p4);
        queue.getPipeQueue().add(p5);

        assertSame(p1, queue.peek());
        queue.consume();

        assertEquals(5, queue.getPipeQueue().size());
        assertSame(p2, queue.peek());

        queue.undo(p1);

        assertEquals(6, queue.getPipeQueue().size());
        assertSame(p1, queue.peek());
    }

    @Test
    void consumeOnEmptyQueueRefillsUpToMaxLength() {
        PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
        queue.consume();

        assertEquals(5, queue.getPipeQueue().size());
        assertNotNull(queue.peek());
    }
}
