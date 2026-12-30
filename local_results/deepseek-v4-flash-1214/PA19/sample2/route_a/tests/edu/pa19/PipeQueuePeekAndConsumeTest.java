package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

public class PipeQueuePeekAndConsumeTest
{
    private Pipe newPipe(PipeShape shape)
    {
        Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
        pipe.setShape(shape);
        return pipe;
    }

    private PipeQueue newQueueWithSevenPipes()
    {
        PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
        queue.getPipeQueue().add(newPipe(PipeShape.HORIZONTAL));
        queue.getPipeQueue().add(newPipe(PipeShape.VERTICAL));
        queue.getPipeQueue().add(newPipe(PipeShape.TOP_LEFT));
        queue.getPipeQueue().add(newPipe(PipeShape.TOP_RIGHT));
        queue.getPipeQueue().add(newPipe(PipeShape.BOTTOM_LEFT));
        queue.getPipeQueue().add(newPipe(PipeShape.BOTTOM_RIGHT));
        queue.getPipeQueue().add(newPipe(PipeShape.CROSS));
        return queue;
    }

    @Test
    public void test_04_pipe_queue_peek_and_consume_01()
    {
        PipeQueue queue = newQueueWithSevenPipes();
        List<Pipe> snapshot = new ArrayList<Pipe>(queue.getPipeQueue());
        int sizeBefore = queue.getPipeQueue().size();

        Pipe peeked = queue.peek();
        assertSame(snapshot.get(0), peeked);
        assertEquals(sizeBefore, queue.getPipeQueue().size());
        for (int i = 0; i < snapshot.size(); i++)
        {
            assertSame(snapshot.get(i), queue.getPipeQueue().get(i));
        }

        queue.consume();

        assertFalse(queue.getPipeQueue().contains(snapshot.get(0)));
        assertEquals(sizeBefore - 1, queue.getPipeQueue().size());
        assertTrue(queue.getPipeQueue().size() >= queue.getMaxGenLength());
        for (int i = 1; i < snapshot.size(); i++)
        {
            assertSame(snapshot.get(i), queue.getPipeQueue().get(i - 1));
        }
    }

    @Test
    public void test_04_pipe_queue_peek_and_consume_02()
    {
        PipeQueue queue = Pa19Factory.eINSTANCE.createPipeQueue();
        assertTrue(queue.getPipeQueue().isEmpty());

        assertNull(queue.peek());
        assertTrue(queue.getPipeQueue().isEmpty());
    }
}
