package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.List;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class FillableCellRenderAndPipeConnectionsTest
{
    @Test
    public void test_08_fillable_cell_render_and_pipe_connections_01()
    {
        FillableCell cell = Pa19Factory.eINSTANCE.createFillableCell();
        Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
        pipe.setShape(PipeShape.HORIZONTAL);
        pipe.setFilled(true);
        cell.setPipe(pipe);

        char rendered = cell.toSingleChar();

        assertEquals(PipePatterns.Filled.HORIZONTAL, rendered);
        assertSame(pipe, cell.getPipe());
        assertTrue(pipe.isFilled());
        assertEquals(PipeShape.HORIZONTAL, pipe.getShape());
    }

    @Test
    public void test_08_fillable_cell_render_and_pipe_connections_02()
    {
        FillableCell cell = Pa19Factory.eINSTANCE.createFillableCell();
        assertNull(cell.getPipe());

        char rendered = cell.toSingleChar();

        assertEquals('.', rendered);
        assertNull(cell.getPipe());

        Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
        pipe.setShape(PipeShape.CROSS);
        EList<Direction> connections = pipe.getConnections();

        assertNotNull(connections);
        assertEquals(connections.size(), new HashSet<Direction>(connections).size());
        assertTrue(connections.contains(Direction.UP));
        assertTrue(connections.contains(Direction.DOWN));
        assertTrue(connections.contains(Direction.LEFT));
        assertTrue(connections.contains(Direction.RIGHT));
        assertFalse(pipe.isFilled());
        assertEquals(PipeShape.CROSS, pipe.getShape());
    }

    @Test
    public void test_08_fillable_cell_render_and_pipe_connections_03()
    {
        FillableCell cell = Pa19Factory.eINSTANCE.createFillableCell();
        Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
        pipe.setShape(PipeShape.TOP_RIGHT);
        pipe.setFilled(false);
        cell.setPipe(pipe);

        char rendered = cell.toSingleChar();

        assertEquals(PipePatterns.Unfilled.TOP_RIGHT, rendered);
        assertSame(pipe, cell.getPipe());
        assertFalse(pipe.isFilled());
        assertEquals(PipeShape.TOP_RIGHT, pipe.getShape());
    }
}
