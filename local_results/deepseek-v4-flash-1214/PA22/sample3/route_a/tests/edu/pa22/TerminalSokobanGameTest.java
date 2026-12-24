package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class TerminalSokobanGameTest {

    static class ScriptedInputEngine extends InputEngine {
        private final Deque<Action> actions;
        final List<Action> fetched = new ArrayList<>();

        ScriptedInputEngine(Action... actions) {
            this.actions = new ArrayDeque<>(Arrays.asList(actions));
        }

        @Override
        public Action fetchAction() {
            Action action = actions.removeFirst();
            fetched.add(action);
            return action;
        }
    }

    static class RecordingRenderingEngine extends RenderingEngine {
        final List<GameState> renders = new ArrayList<>();
        final List<String> messages = new ArrayList<>();

        @Override
        public void render(GameState state) {
            renders.add(state);
        }

        @Override
        public void message(String content) {
            messages.add(content);
        }
    }

    private static TerminalSokobanGame gameWith(GameState state,
                                                ScriptedInputEngine input,
                                                RecordingRenderingEngine rendering) {
        TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
        game.setState(state);
        game.setInputEngine(input);
        game.setRenderingEngine(rendering);
        return game;
    }

    private static Right right(int initiator) {
        Right action = Pa22Factory.eINSTANCE.createRight();
        action.setInitiator(initiator);
        return action;
    }

    private static Undo undo(int initiator) {
        Undo action = Pa22Factory.eINSTANCE.createUndo();
        action.setInitiator(initiator);
        return action;
    }

    @Test
    void runProcessesExitRendersBoardsAndPrintsExitMessage() {
        Map<Position, Entity> entities = TestFixtures.entities();
        TestFixtures.put(entities, 0, 0, TestFixtures.player(0));
        TestFixtures.put(entities, 1, 0, TestFixtures.empty());
        GameState state = TestFixtures.state(2, 1, -1, entities, TestFixtures.pos(1, 0));
        ScriptedInputEngine input = new ScriptedInputEngine(Pa22Factory.eINSTANCE.createExit());
        RecordingRenderingEngine rendering = new RecordingRenderingEngine();
        TerminalSokobanGame game = gameWith(state, input, rendering);

        game.run();

        assertEquals(1, input.fetched.size());
        assertTrue(game.isIsExitSpecified());
        assertEquals(2, rendering.renders.size());
        assertTrue(rendering.messages.contains(StringResources.GAME_EXIT_MESSAGE));
    }

    @Test
    void runStopsWhenGameIsWonAndPrintsWinMessage() {
        Map<Position, Entity> entities = TestFixtures.entities();
        TestFixtures.put(entities, 0, 0, TestFixtures.empty());
        TestFixtures.put(entities, 1, 0, TestFixtures.player(0));
        TestFixtures.put(entities, 2, 0, TestFixtures.box(0));
        TestFixtures.put(entities, 3, 0, TestFixtures.empty());
        GameState state = TestFixtures.state(4, 1, -1, entities, TestFixtures.pos(3, 0));
        ScriptedInputEngine input = new ScriptedInputEngine(right(0));
        RecordingRenderingEngine rendering = new RecordingRenderingEngine();
        TerminalSokobanGame game = gameWith(state, input, rendering);

        game.run();

        assertEquals(1, input.fetched.size());
        assertFalse(game.isIsExitSpecified());
        assertTrue(state.isWin());
        assertEquals(2, rendering.renders.size());
        assertTrue(rendering.messages.contains(StringResources.WIN_MESSAGE));
    }

    @Test
    void runPrintsFailureReasonAndContinuesUntilExit() {
        Map<Position, Entity> entities = TestFixtures.entities();
        TestFixtures.put(entities, 0, 0, TestFixtures.player(0));
        TestFixtures.put(entities, 1, 0, TestFixtures.empty());
        GameState state = TestFixtures.state(2, 1, -1, entities, TestFixtures.pos(1, 0));
        InvalidInput invalid = Pa22Factory.eINSTANCE.createInvalidInput();
        invalid.setInitiator(-1);
        invalid.setMessage(StringResources.INVALID_INPUT_MESSAGE);
        ScriptedInputEngine input = new ScriptedInputEngine(
                invalid, Pa22Factory.eINSTANCE.createExit());
        RecordingRenderingEngine rendering = new RecordingRenderingEngine();
        TerminalSokobanGame game = gameWith(state, input, rendering);

        game.run();

        assertEquals(2, input.fetched.size());
        assertEquals(3, rendering.renders.size());
        assertTrue(rendering.messages.contains(StringResources.INVALID_INPUT_MESSAGE));
        assertTrue(rendering.messages.contains(StringResources.GAME_EXIT_MESSAGE));
    }

    @Test
    void runPrintsUndoQuotaStatusAfterSuccessfulUndo() {
        Map<Position, Entity> entities = TestFixtures.entities();
        TestFixtures.put(entities, 0, 0, TestFixtures.empty());
        TestFixtures.put(entities, 1, 0, TestFixtures.player(0));
        TestFixtures.put(entities, 2, 0, TestFixtures.box(0));
        TestFixtures.put(entities, 3, 0, TestFixtures.empty());
        TestFixtures.put(entities, 4, 0, TestFixtures.empty());
        GameState state = TestFixtures.state(5, 1, 2, entities);
        ScriptedInputEngine input = new ScriptedInputEngine(
                right(0), undo(0), Pa22Factory.eINSTANCE.createExit());
        RecordingRenderingEngine rendering = new RecordingRenderingEngine();
        TerminalSokobanGame game = gameWith(state, input, rendering);

        game.run();

        assertEquals(3, input.fetched.size());
        assertEquals(4, rendering.renders.size());
        assertEquals(1, state.getUndoQuota());
        assertTrue(rendering.messages.stream()
                .anyMatch(message -> message.startsWith("Undo Quota: ")));
        assertTrue(rendering.messages.contains(StringResources.GAME_EXIT_MESSAGE));
    }

    @Test
    void runRendersInitialBoardBeforeFetchingFirstAction() {
        Map<Position, Entity> entities = TestFixtures.entities();
        TestFixtures.put(entities, 0, 0, TestFixtures.player(0));
        TestFixtures.put(entities, 1, 0, TestFixtures.empty());
        GameState state = TestFixtures.state(2, 1, -1, entities, TestFixtures.pos(1, 0));
        ScriptedInputEngine input = new ScriptedInputEngine(Pa22Factory.eINSTANCE.createExit());
        RecordingRenderingEngine rendering = new RecordingRenderingEngine();
        TerminalSokobanGame game = gameWith(state, input, rendering);

        game.run();

        assertEquals(2, rendering.renders.size());
        assertEquals(state, rendering.renders.get(0));
        assertEquals(state, rendering.renders.get(1));
    }
}
