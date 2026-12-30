package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class MapFillTilesAndCheckPathTest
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

    private Coordinate coord(int row, int col)
    {
        Coordinate c = Pa19Factory.eINSTANCE.createCoordinate();
        c.setRow(row);
        c.setCol(col);
        return c;
    }

    @Test
    public void test_10_map_fill_tiles_and_check_path_01()
    {
        Map map = newMap();
        FillableCell cell22 = (FillableCell) map.getCell()[2][2];
        FillableCell cell23 = (FillableCell) map.getCell()[2][3];
        Pipe pipe22 = newPipe(PipeShape.HORIZONTAL);
        Pipe pipe23 = newPipe(PipeShape.HORIZONTAL);
        cell22.setPipe(pipe22);
        cell23.setPipe(pipe23);

        map.fillTiles(1);

        assertTrue(map.getSourceCell().isFilled());
        assertTrue(pipe22.isFilled());
        assertFalse(pipe23.isFilled());
        assertTrue(map.getFilledTiles().contains(coord(2, 2)));
        assertEquals(1, map.getPrevFilledDistance());
        assertEquals(0, map.getPrevFilledTiles());

        map.fillTiles(2);

        assertTrue(pipe23.isFilled());
        assertTrue(map.getSinkCell().isFilled());
        assertTrue(map.getFilledTiles().contains(coord(2, 3)));
        assertEquals(2, map.getPrevFilledDistance());
        assertEquals(1, map.getPrevFilledTiles());

        boolean filled22Before = pipe22.isFilled();
        boolean filled23Before = pipe23.isFilled();
        int filledTilesBefore = map.getFilledTiles().size();

        assertTrue(map.checkPath());

        assertEquals(filled22Before, pipe22.isFilled());
        assertEquals(filled23Before, pipe23.isFilled());
        assertEquals(filledTilesBefore, map.getFilledTiles().size());
    }

    @Test
    public void test_10_map_fill_tiles_and_check_path_02()
    {
        Map map = newMap();
        FillableCell cell22 = (FillableCell) map.getCell()[2][2];
        Pipe pipe22 = newPipe(PipeShape.HORIZONTAL);
        cell22.setPipe(pipe22);

        map.fillTiles(1);

        assertTrue(map.getSourceCell().isFilled());
        assertTrue(pipe22.isFilled());
        assertTrue(map.getFilledTiles().contains(coord(2, 2)));
        assertEquals(1, map.getPrevFilledDistance());
        assertEquals(0, map.getPrevFilledTiles());

        boolean filledBefore = pipe22.isFilled();
        int filledTilesBefore = map.getFilledTiles().size();

        assertFalse(map.checkPath());

        assertEquals(filledBefore, pipe22.isFilled());
        assertEquals(filledTilesBefore, map.getFilledTiles().size());
    }
}
