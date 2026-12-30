package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class MapTryPlaceAndUndoTest
{
    private static final String MAP =
        "WWWWW\n" +
        "W...W\n" +
        "W>..<\n" +
        "W...W\n" +
        "WWWWW";

    private Map newMap()
    {
        Pa19Helper helper = Pa19Factory.eINSTANCE.createPa19Helper();
        return helper.mapFromString(5, 5, MAP);
    }

    private Pipe newPipe(PipeShape shape)
    {
        Pipe pipe = Pa19Factory.eINSTANCE.createPipe();
        pipe.setShape(shape);
        return pipe;
    }

    @Test
    public void test_09_map_try_place_and_undo_01()
    {
        Map map = newMap();
        Pipe pipe = newPipe(PipeShape.HORIZONTAL);
        FillableCell target = (FillableCell) map.getCell()[1][1];
        Pipe neighborBefore = ((FillableCell) map.getCell()[1][2]).getPipe();

        assertTrue(map.tryPlacePipe(1, 1, pipe));
        assertSame(pipe, target.getPipe());

        Coordinate coord = Pa19Factory.eINSTANCE.createCoordinate();
        coord.setRow(1);
        coord.setCol(1);
        map.undo(coord);

        assertNull(target.getPipe());
        assertSame(neighborBefore, ((FillableCell) map.getCell()[1][2]).getPipe());
    }

    @Test
    public void test_09_map_try_place_and_undo_02()
    {
        Map map = newMap();
        FillableCell target = (FillableCell) map.getCell()[1][1];
        Pipe occupying = newPipe(PipeShape.VERTICAL);
        target.setPipe(occupying);
        Pipe candidate = newPipe(PipeShape.HORIZONTAL);

        assertFalse(map.tryPlacePipe(1, 1, candidate));

        assertSame(occupying, target.getPipe());
    }
}
