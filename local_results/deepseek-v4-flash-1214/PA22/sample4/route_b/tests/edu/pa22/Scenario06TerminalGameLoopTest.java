package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

class Scenario06TerminalGameLoopTest {

    private List<String> runGame(String mapText, String script, GameState[] stateHolder) {
        GameState state = TestGameSupport.stateFromMapText(mapText);
        stateHolder[0] = state;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TerminalSokobanGame game = TestGameSupport.game(state, script, TestGameSupport.printStream(out));
        game.run();
        out.toString(StandardCharsets.UTF_8);
        return Arrays.asList(out.toString(StandardCharsets.UTF_8).replace("\r\n", "\n").split("\n"));
    }

    @Test
    void movesReportUndoQuotaAndPushToDestinationPrintsWinAndStops() {
        GameState[] holder = new GameState[1];
        List<String> lines = runGame("2\n######\n#.Aa@#\n######\n", "a\nd\nd\n", holder);

        List<String> expected = List.of(
                "######", "#.Aa@#", "######",
                "Undo Quota: 2",
                "######", "#A.a@#", "######",
                "Undo Quota: 2",
                "######", "#.Aa@#", "######",
                StringResources.WIN_MESSAGE,
                "######", "#..Aa#", "######");
        assertEquals(expected, lines);
        assertTrue(holder[0].isWin());
    }

    @Test
    void exitActionPrintsExitMessageRendersAndStops() {
        GameState[] holder = new GameState[1];
        List<String> lines = runGame("2\n######\n#.Aa@#\n######\n", "exit\n", holder);

        assertEquals(List.of(
                "######", "#.Aa@#", "######",
                StringResources.GAME_EXIT_MESSAGE,
                "######", "#.Aa@#", "######"), lines);
        assertFalse(holder[0].isWin());
    }

    @Test
    void invalidInputPrintsFailureReasonThenContinuesUntilExit() {
        GameState[] holder = new GameState[1];
        List<String> lines = runGame("2\n######\n#.Aa@#\n######\n", "zzz\nexit\n", holder);

        assertEquals(11, lines.size());
        assertEquals(StringResources.INVALID_INPUT_MESSAGE, lines.get(3));
        assertEquals("######", lines.get(4));
        assertEquals("#.Aa@#", lines.get(5));
        assertEquals("######", lines.get(6));
        assertEquals(StringResources.GAME_EXIT_MESSAGE, lines.get(7));
        assertEquals("######", lines.get(10));
    }

    @Test
    void alreadyWonInitialStateOnlyRendersInitialBoardAndFetchesNoAction() {
        GameState state = TestGameSupport.stateFromMapText("2\n######\n#.A@a#\n######\n");
        state.getDestinations().clear();
        state.getDestinations().add(TestGameSupport.pos(4, 1));
        assertTrue(state.isWin());

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TerminalSokobanGame game = TestGameSupport.game(state, "exit\n", TestGameSupport.printStream(out));
        assertTrue(game.shouldStop());
        game.run();

        List<String> lines = Arrays.asList(out.toString(StandardCharsets.UTF_8).replace("\r\n", "\n").split("\n"));
        assertEquals(List.of("######", "#.A@a#", "######"), lines);
    }
}
