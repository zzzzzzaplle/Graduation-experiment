package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class LossConditionScenarioTest {

    private Pa19Helper helper;

    @BeforeEach
    void setUp() {
        helper = Pa19Factory.eINSTANCE.createPa19Helper();
    }

    @Test
    void gameIsNotLostDuringDelayAndIsLostWhenFlowCannotAdvance() {
        Game game = helper.gameFromString(3, 5, 2, "#####\n#>..<\n#####", new BasicEList<Pipe>());
        game.setMap(helper.createMap(3, 5, game.getMap().getCell()));

        TerminationCell source = game.getMap().getSourceCell();
        assertFalse(game.hasLost());
        assertEquals(2, game.getDelayBar().getCurrentValue());
        assertEquals(0, game.getDelayBar().distance());

        game.updateState();
        game.updateState();
        assertFalse(game.hasLost());
        assertFalse(source.isFilled());
        assertEquals(0, game.getDelayBar().distance());

        game.updateState();
        assertTrue(source.isFilled());
        assertEquals(1, game.getDelayBar().distance());

        game.updateState();
        game.updateState();
        assertTrue(game.hasLost());
        assertFalse(game.hasWon());
    }

    @Test
    void mapLossFlagReflectsAdvancingUpdateWithoutNewFilledTiles() {
        Map map = helper.mapFromString(3, 5, "#####\n#>..<\n#####");
        assertFalse(map.hasLost());

        map.fillTiles(1);
        assertTrue(map.getSourceCell().isFilled());
        map.fillTiles(2);
        map.fillTiles(3);
        assertTrue(map.hasLost());
    }
}
