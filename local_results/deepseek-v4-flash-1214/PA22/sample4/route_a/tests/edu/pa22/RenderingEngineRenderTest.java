package edu.pa22;

import static edu.pa22.Pa22TestSupport.box;
import static edu.pa22.Pa22TestSupport.empty;
import static edu.pa22.Pa22TestSupport.entityMap;
import static edu.pa22.Pa22TestSupport.newState;
import static edu.pa22.Pa22TestSupport.player;
import static edu.pa22.Pa22TestSupport.pos;
import static edu.pa22.Pa22TestSupport.wall;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.junit.jupiter.api.Test;

class RenderingEngineRenderTest {

    // 15_rendering_engine_render-01
    @Test
    void rendersAllSymbolsWithEmptyDestinationsAndNullCells() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), wall());
        entities.put(pos(1, 0), empty());
        entities.put(pos(2, 0), empty());
        entities.put(pos(0, 1), player(0));
        entities.put(pos(1, 1), box(0));
        entities.put(pos(2, 1), empty());
        entities.put(pos(3, 1), wall());
        entities.put(pos(1, 2), empty());
        entities.put(pos(2, 2), wall());
        entities.put(pos(3, 2), empty());
        GameState state = newState(4, 3, 2, entities, pos(2, 0), pos(3, 2));
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TerminalRenderingEngine engine = Pa22TestSupport.renderingEngine(output);

        engine.render(state);

        String nl = System.lineSeparator();
        String expected = "#.@ " + nl + "Aa.#" + nl + " .#@" + nl;
        assertEquals(expected, output.toString(StandardCharsets.UTF_8));
        assertEquals(10, state.getEntities().size());
        assertEquals(2, state.getDestinations().size());
        assertTrue(state.getEntity(pos(0, 0)) instanceof Wall);
        assertTrue(state.getEntity(pos(2, 0)) instanceof Empty);
    }

    // 15_rendering_engine_render-02
    @Test
    void occupiedDestinationsRenderEntitySymbolsInsteadOfDestinationMarker() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), box(1));
        entities.put(pos(1, 0), player(2));
        entities.put(pos(2, 0), wall());
        entities.put(pos(3, 0), empty());
        entities.put(pos(0, 1), empty());
        entities.put(pos(1, 1), empty());
        entities.put(pos(2, 1), empty());
        entities.put(pos(3, 1), empty());
        GameState state = newState(4, 2, 2, entities, pos(0, 0), pos(1, 0), pos(3, 0));
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TerminalRenderingEngine engine = Pa22TestSupport.renderingEngine(output);

        engine.render(state);

        String nl = System.lineSeparator();
        String expected = "bC#@" + nl + "...." + nl;
        assertEquals(expected, output.toString(StandardCharsets.UTF_8));
        assertEquals(8, state.getEntities().size());
        assertEquals(3, state.getDestinations().size());
        assertTrue(state.getEntity(pos(0, 0)) instanceof Box);
        assertTrue(state.getEntity(pos(1, 0)) instanceof Player);
    }
}
