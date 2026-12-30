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
import java.util.Arrays;
import java.util.Map;

import org.junit.jupiter.api.Test;

class TerminalRunWinTest {

    private GameState winningState() {
        Map<Position, Entity> entities = entityMap();
        entities.put(pos(0, 0), player(0));
        entities.put(pos(1, 0), box(0));
        entities.put(pos(2, 0), empty());
        entities.put(pos(3, 0), wall());
        return newState(4, 1, 2, entities, pos(2, 0));
    }

    // 17_terminal_run_win-01
    @Test
    void runStopsImmediatelyAfterWinningPush() {
        GameState state = winningState();
        TerminalInputEngine input = Pa22TestSupport.inputEngine("d extra");
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TerminalSokobanGame game = Pa22TestSupport.game(state, input, Pa22TestSupport.renderingEngine(output));

        game.run();

        String text = output.toString(StandardCharsets.UTF_8);
        String nl = System.lineSeparator();
        assertTrue(text.contains("Aa@#" + nl));
        assertTrue(text.contains(".Aa#" + nl));
        assertTrue(text.contains(StringResources.WIN_MESSAGE));
        assertTrue(state.isWin());
        assertTrue(input.getTerminalScanner().hasNext());
        assertEquals("extra", input.getTerminalScanner().next());
    }

    // 17_terminal_run_win-02
    @Test
    void runProcessesBlockedMoveThenWinningPushAndStops() {
        GameState state = winningState();
        TerminalInputEngine input = Pa22TestSupport.inputEngine("s d extra");
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TerminalSokobanGame game = Pa22TestSupport.game(state, input, Pa22TestSupport.renderingEngine(output));

        game.run();

        String text = output.toString(StandardCharsets.UTF_8);
        String nl = System.lineSeparator();
        assertTrue(text.contains("Aa@#" + nl));
        assertTrue(text.contains(".Aa#" + nl));
        assertTrue(text.contains(StringResources.WIN_MESSAGE));
        String[] lines = text.split("\\R");
        assertTrue(Arrays.stream(lines).anyMatch(line -> !line.isEmpty()
                && !line.equals("Aa@#")
                && !line.equals(".Aa#")
                && !line.equals(StringResources.WIN_MESSAGE)));
        assertTrue(state.isWin());
        assertTrue(input.getTerminalScanner().hasNext());
        assertEquals("extra", input.getTerminalScanner().next());
    }
}
