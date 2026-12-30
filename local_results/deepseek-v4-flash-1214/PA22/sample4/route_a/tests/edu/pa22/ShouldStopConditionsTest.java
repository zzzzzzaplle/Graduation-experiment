package edu.pa22;

import static edu.pa22.Pa22TestSupport.box;
import static edu.pa22.Pa22TestSupport.empty;
import static edu.pa22.Pa22TestSupport.entityMap;
import static edu.pa22.Pa22TestSupport.newState;
import static edu.pa22.Pa22TestSupport.pos;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

class ShouldStopConditionsTest {

    // 01_should_stop_conditions-01
    @Test
    void exitSpecifiedMakesGameStop() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), empty());
        entities.put(pos(1, 0), empty());
        GameState state = newState(2, 1, 2, entities, pos(1, 0));
        TerminalSokobanGame game = Pa22TestSupport.game(state, null, null);
        game.setIsExitSpecified(true);

        assertTrue(game.shouldStop());
        assertTrue(game.isIsExitSpecified());
    }

    // 01_should_stop_conditions-02
    @Test
    void winConditionMakesGameStop() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), empty());
        entities.put(pos(1, 0), box(0));
        GameState state = newState(2, 1, 2, entities, pos(1, 0));
        TerminalSokobanGame game = Pa22TestSupport.game(state, null, null);
        game.setIsExitSpecified(false);

        assertTrue(game.shouldStop());
        assertFalse(game.isIsExitSpecified());
    }

    // 01_should_stop_conditions-03
    @Test
    void neitherExitNorWinKeepsGameRunning() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), empty());
        entities.put(pos(1, 0), empty());
        GameState state = newState(2, 1, 2, entities, pos(1, 0));
        TerminalSokobanGame game = Pa22TestSupport.game(state, null, null);
        game.setIsExitSpecified(false);

        assertFalse(game.shouldStop());
        assertFalse(state.isWin());
    }
}
