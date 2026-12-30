package edu.pa22;

import static edu.pa22.Pa22TestSupport.empty;
import static edu.pa22.Pa22TestSupport.entityMap;
import static edu.pa22.Pa22TestSupport.newState;
import static edu.pa22.Pa22TestSupport.player;
import static edu.pa22.Pa22TestSupport.pos;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.junit.jupiter.api.Test;

class TerminalRunExitTest {

    private int occurrences(String text, String needle) {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(needle, index)) >= 0) {
            count++;
            index += needle.length();
        }
        return count;
    }

    // 16_terminal_run_exit-01
    @Test
    void runRendersBoardsProcessesMoveAndStopsOnExit() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), empty());
        entities.put(pos(2, 0), empty());
        GameState state = newState(3, 1, 2, entities, pos(2, 0));
        TerminalInputEngine input = Pa22TestSupport.inputEngine("d exit extra");
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TerminalSokobanGame game = Pa22TestSupport.game(state, input, Pa22TestSupport.renderingEngine(output));

        game.run();

        String text = output.toString(StandardCharsets.UTF_8);
        String nl = System.lineSeparator();
        int initialIndex = text.indexOf("A.@" + nl);
        int updatedIndex = text.indexOf(".A@" + nl);
        assertTrue(initialIndex >= 0);
        assertTrue(updatedIndex > initialIndex);
        assertTrue(text.contains(StringResources.GAME_EXIT_MESSAGE));
        assertTrue(game.isIsExitSpecified());
        assertTrue(input.getTerminalScanner().hasNext());
        assertEquals("extra", input.getTerminalScanner().next());
    }

    // 16_terminal_run_exit-02
    @Test
    void runPrintsErrorForUnknownCommandThenStopsOnExit() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), empty());
        entities.put(pos(2, 0), empty());
        GameState state = newState(3, 1, 2, entities, pos(2, 0));
        TerminalInputEngine input = Pa22TestSupport.inputEngine("zz exit extra");
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TerminalSokobanGame game = Pa22TestSupport.game(state, input, Pa22TestSupport.renderingEngine(output));

        game.run();

        String text = output.toString(StandardCharsets.UTF_8);
        String nl = System.lineSeparator();
        assertTrue(text.contains("A.@" + nl));
        assertTrue(text.contains(StringResources.INVALID_INPUT_MESSAGE) || text.contains("zz"));
        assertTrue(text.contains(StringResources.GAME_EXIT_MESSAGE));
        assertTrue(occurrences(text, "A.@" + nl) >= 2);
        assertTrue(game.isIsExitSpecified());
        assertTrue(input.getTerminalScanner().hasNext());
        assertEquals("extra", input.getTerminalScanner().next());
    }
}
