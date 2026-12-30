package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class MapHasLostTest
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

    @Test
    public void test_11_map_has_lost_01()
    {
        Map map = newMap();

        map.fillTiles(1);

        int filledBefore = map.getFilledTiles().size();
        assertEquals(1, map.getPrevFilledDistance());

        assertTrue(map.hasLost());
        assertEquals(filledBefore, map.getFilledTiles().size());
    }

    @Test
    public void test_11_map_has_lost_02()
    {
        Map map = newMap();
        FillableCell cell22 = (FillableCell) map.getCell()[2][2];
        Pipe pipe22 = Pa19Factory.eINSTANCE.createPipe();
        pipe22.setShape(PipeShape.HORIZONTAL);
        cell22.setPipe(pipe22);

        map.fillTiles(1);

        assertTrue(pipe22.isFilled());
        assertFalse(map.hasLost());
        assertTrue(pipe22.isFilled());
    }
}
