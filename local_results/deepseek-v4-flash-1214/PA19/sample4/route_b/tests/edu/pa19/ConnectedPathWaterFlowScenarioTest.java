package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ConnectedPathWaterFlowScenarioTest {

    private Pa19Helper helper;

    @BeforeEach
    void setUp() {
        helper = Pa19Factory.eINSTANCE.createPa19Helper();
    }

    private Game createGame(int delay, String... shapes) {
        BasicEList<Pipe> pipes = new BasicEList<Pipe>();
        for (String shape : shapes) {
            pipes.add(helper.pipeFromString(shape));
        }
        Game game = helper.gameFromString(5, 5, delay,
                "#####\n#>..#\n#...#\n#..<#\n#####", pipes);
        game.setMap(helper.createMap(5, 5, game.getMap().getCell()));
        return game;
    }

    @Test
    void cornersAndStraightPipesFormPathAndCarryWaterToSink() {
        Game game = createGame(0, "BL", "VT", "TR", "HZ");

        assertTrue(game.placePipe(1, 'B'));
        assertFalse(game.hasWon());
        assertTrue(game.placePipe(2, 'B'));
        assertFalse(game.hasWon());
        assertTrue(game.placePipe(3, 'B'));
        assertFalse(game.hasWon());
        assertTrue(game.placePipe(3, 'C'));
        assertTrue(game.hasWon());

        FillableCell p1 = (FillableCell) game.getMap().getCell()[1][2];
        FillableCell p2 = (FillableCell) game.getMap().getCell()[2][2];
        FillableCell p3 = (FillableCell) game.getMap().getCell()[3][2];
        FillableCell p4 = (FillableCell) game.getMap().getCell()[3][3];
        TerminationCell source = game.getMap().getSourceCell();
        TerminationCell sink = game.getMap().getSinkCell();

        assertEquals(0, game.getDelayBar().distance());
        for (int i = 0; i < 6; i++) {
            game.updateState();
        }
        assertTrue(source.isFilled());
        assertTrue(p1.getPipe().isFilled());
        assertTrue(p2.getPipe().isFilled());
        assertTrue(p3.getPipe().isFilled());
        assertTrue(p4.getPipe().isFilled());
        assertTrue(sink.isFilled());
    }

    @Test
    void incompatiblePipeOpeningsBlockWaterAndPath() {
        Game game = createGame(0, "HZ", "VT", "HZ", "HZ");

        assertTrue(game.placePipe(1, 'B'));
        assertTrue(game.placePipe(2, 'B'));
        assertTrue(game.placePipe(3, 'B'));
        assertTrue(game.placePipe(3, 'C'));
        assertFalse(game.hasWon());

        FillableCell p1 = (FillableCell) game.getMap().getCell()[1][2];
        FillableCell p2 = (FillableCell) game.getMap().getCell()[2][2];
        FillableCell p3 = (FillableCell) game.getMap().getCell()[3][2];
        TerminationCell sink = game.getMap().getSinkCell();

        game.updateState();
        assertTrue(game.getMap().getSourceCell().isFilled());
        assertTrue(p1.getPipe().isFilled());
        assertFalse(p2.getPipe().isFilled());

        game.updateState();
        game.updateState();
        assertFalse(p2.getPipe().isFilled());
        assertFalse(p3.getPipe().isFilled());
        assertFalse(sink.isFilled());
    }
}
