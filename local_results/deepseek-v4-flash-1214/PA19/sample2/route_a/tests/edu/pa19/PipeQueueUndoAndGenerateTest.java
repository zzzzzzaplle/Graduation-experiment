package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

public class PipeQueueUndoAndGenerateTest
{
    @Test
    public void test_05_pipe_queue_undo_and_generate_01()
    {
        PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
        Pipe existing = Pa19Factory.eINSTANCE.createPipe();
        existing.setShape(PipeShape.VERTICAL);
        queue.getPipeQueue().add(existing);
        int sizeBefore = queue.getPipeQueue().size();

        Pipe generated = queue.generateNewPipe();

        assertNotNull(generated);
        assertFalse(generated.isFilled());
        assertTrue(PipeShape.VALUES.contains(generated.getShape()));
        assertEquals(sizeBefore, queue.getPipeQueue().size());
        assertSame(existing, queue.getPipeQueue().get(0));

        queue.undo(generated);

        assertEquals(sizeBefore + 1, queue.getPipeQueue().size());
        assertSame(generated, queue.getPipeQueue().get(0));
        assertSame(existing, queue.getPipeQueue().get(1));

        Pipe peeked = queue.peek();
        assertSame(generated, peeked);
        assertSame(generated, queue.getPipeQueue().get(0));
    }
}
