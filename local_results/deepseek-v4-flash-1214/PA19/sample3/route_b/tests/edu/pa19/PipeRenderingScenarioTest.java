package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class PipeRenderingScenarioTest {

    private static void assertConnections(Pipe pipe, Direction... expected) {
        EList<Direction> actual = pipe.getConnections();
        assertEquals(expected.length, actual.size());
        for (Direction dir : expected) {
            assertTrue(actual.contains(dir));
        }
    }

    @Test
    void getConnectionsMatchesPipeShape() {
        Pa19Helper helper = ScenarioFixtures.helper();
        assertConnections(helper.pipeFromString("HZ"), Direction.LEFT, Direction.RIGHT);
        assertConnections(helper.pipeFromString("VT"), Direction.UP, Direction.DOWN);
        assertConnections(helper.pipeFromString("TL"), Direction.UP, Direction.LEFT);
        assertConnections(helper.pipeFromString("TR"), Direction.UP, Direction.RIGHT);
        assertConnections(helper.pipeFromString("BL"), Direction.DOWN, Direction.LEFT);
        assertConnections(helper.pipeFromString("BR"), Direction.DOWN, Direction.RIGHT);
        assertConnections(helper.pipeFromString("CR"), Direction.UP, Direction.DOWN,
                Direction.LEFT, Direction.RIGHT);
    }

    @Test
    void fillableCellRendersEmptyOrPipeCharacterByFilledState() {
        Pa19Helper helper = ScenarioFixtures.helper();
        FillableCell empty = helper.createFillableCell(ScenarioFixtures.coord(1, 1), null);
        assertEquals('.', empty.toSingleChar());

        Pipe pipe = helper.pipeFromString("TL");
        FillableCell cell = helper.createFillableCell(ScenarioFixtures.coord(1, 2), pipe);
        assertEquals(PipePatterns.Unfilled.TOP_LEFT, cell.toSingleChar());

        pipe.setFilled(true);
        assertEquals(PipePatterns.Filled.TOP_LEFT, cell.toSingleChar());
    }
}
