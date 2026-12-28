package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

import org.junit.jupiter.api.Test;

class TerminalSokobanGameTest {

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static Player player(int id) {
        Player p = Pa22Factory.eINSTANCE.createPlayer();
        p.setId(id);
        return p;
    }

    private static Box box(int ownerId) {
        Box b = Pa22Factory.eINSTANCE.createBox();
        b.setPlayerId(ownerId);
        return b;
    }

    private static Empty empty() {
        return Pa22Factory.eINSTANCE.createEmpty();
    }

    private static GameState filledState(int width, int height, int quota) {
        GameState state = Pa22Factory.eINSTANCE.createGameState();
        state.setBoardWidth(width);
        state.setBoardHeight(height);
        state.setUndoQuota(quota);
        Map<Position, Entity> entities = new HashMap<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (x == 0 || y == 0 || x == width - 1 || y == height - 1) {
                    entities.put(pos(x, y), Pa22Factory.eINSTANCE.createWall());
                } else {
                    entities.put(pos(x, y), empty());
                }
            }
        }
        state.setEntities(entities);
        state.setHistory(new Stack<>());
        state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
        return state;
    }

    private static Action moveAction(Action action, int initiator) {
        action.setInitiator(initiator);
        return action;
    }

    private static class ScriptedInputEngine extends InputEngine {
        final Deque<Action> actions = new ArrayDeque<>();
        int fetchCount = 0;

        @Override
        public Action fetchAction() {
            fetchCount++;
            if (actions.isEmpty()) {
                throw new AssertionError("Unexpected fetchAction call");
            }
            return actions.poll();
        }
    }

    private static class RecordingRenderingEngine extends RenderingEngine {
        int renderCount = 0;
        final List<GameState> renderedStates = new ArrayList<>();
        final List<String> messages = new ArrayList<>();

        @Override
        public void render(GameState state) {
            renderCount++;
            renderedStates.add(state);
        }

        @Override
        public void message(String content) {
            messages.add(content);
        }
    }

    private static TerminalSokobanGame gameWith(GameState state, ScriptedInputEngine input,
            RecordingRenderingEngine rendering) {
        TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
        game.setState(state);
        game.setInputEngine(input);
        game.setRenderingEngine(rendering);
        return game;
    }

    @Test
    void runRendersInitialAndFinalBoardsAndStopsOnExit() {
        GameState state = filledState(5, 5, 2);
        state.getDestinations().add(pos(3, 3));
        ScriptedInputEngine input = new ScriptedInputEngine();
        input.actions.add(moveAction(Pa22Factory.eINSTANCE.createExit(), -1));
        RecordingRenderingEngine rendering = new RecordingRenderingEngine();
        TerminalSokobanGame game = gameWith(state, input, rendering);

        game.run();

        assertEquals(1, input.fetchCount);
        assertTrue(rendering.renderCount >= 2);
        assertSame(state, rendering.renderedStates.get(0));
        assertSame(state, rendering.renderedStates.get(rendering.renderedStates.size() - 1));
        assertTrue(rendering.messages.contains(StringResources.GAME_EXIT_MESSAGE));
        assertTrue(game.isIsExitSpecified());
    }

    @Test
    void runReportsInvalidInputAndContinuesUntilExit() {
        GameState state = filledState(5, 5, 2);
        Player p = player(0);
        state.getEntities().put(pos(1, 1), p);
        InvalidInput invalid = Pa22Factory.eINSTANCE.createInvalidInput();
        invalid.setInitiator(-1);
        invalid.setMessage(StringResources.INVALID_INPUT_MESSAGE);

        ScriptedInputEngine input = new ScriptedInputEngine();
        input.actions.add(invalid);
        input.actions.add(moveAction(Pa22Factory.eINSTANCE.createExit(), -1));
        RecordingRenderingEngine rendering = new RecordingRenderingEngine();
        TerminalSokobanGame game = gameWith(state, input, rendering);

        game.run();

        assertEquals(2, input.fetchCount);
        assertTrue(rendering.messages.contains(StringResources.INVALID_INPUT_MESSAGE));
        assertTrue(rendering.messages.contains(StringResources.GAME_EXIT_MESSAGE));
        assertSame(p, state.getEntity(pos(1, 1)));
        assertSame(state, rendering.renderedStates.get(rendering.renderedStates.size() - 1));
    }

    @Test
    void runReportsFailedMoveWithoutChangingState() {
        GameState state = filledState(5, 5, 2);
        Player p = player(0);
        state.getEntities().put(pos(1, 1), p);

        ScriptedInputEngine input = new ScriptedInputEngine();
        input.actions.add(moveAction(Pa22Factory.eINSTANCE.createUp(), 0));
        input.actions.add(moveAction(Pa22Factory.eINSTANCE.createExit(), -1));
        RecordingRenderingEngine rendering = new RecordingRenderingEngine();
        TerminalSokobanGame game = gameWith(state, input, rendering);

        game.run();

        assertEquals(2, input.fetchCount);
        assertSame(p, state.getEntity(pos(1, 1)));
        long errorMessages = rendering.messages.stream()
                .filter(m -> !StringResources.GAME_EXIT_MESSAGE.equals(m) && !m.isEmpty())
                .count();
        assertTrue(errorMessages >= 1);
    }

    @Test
    void runStopsWhenMoveWinsTheGame() {
        GameState state = filledState(5, 3, 2);
        Player p = player(0);
        Box b = box(0);
        state.getEntities().put(pos(1, 1), p);
        state.getEntities().put(pos(2, 1), b);
        state.getEntities().put(pos(3, 1), empty());
        state.getDestinations().add(pos(3, 1));

        ScriptedInputEngine input = new ScriptedInputEngine();
        input.actions.add(moveAction(Pa22Factory.eINSTANCE.createRight(), 0));
        RecordingRenderingEngine rendering = new RecordingRenderingEngine();
        TerminalSokobanGame game = gameWith(state, input, rendering);

        game.run();

        assertEquals(1, input.fetchCount);
        assertTrue(rendering.messages.contains(StringResources.WIN_MESSAGE));
        assertFalse(game.isIsExitSpecified());
        assertTrue(state.isWin());
        assertSame(b, state.getEntity(pos(3, 1)));
        assertSame(p, state.getEntity(pos(2, 1)));
        assertSame(state, rendering.renderedStates.get(rendering.renderedStates.size() - 1));
    }

    @Test
    void runDisplaysRemainingUndoQuotaAfterSuccessfulUndo() {
        GameState state = Pa22Factory.eINSTANCE.createGameState();
        state.setBoardWidth(4);
        state.setBoardHeight(1);
        state.setUndoQuota(3);
        Map<Position, Entity> entities = new HashMap<>();
        entities.put(pos(0, 0), empty());
        entities.put(pos(1, 0), empty());
        entities.put(pos(2, 0), player(0));
        entities.put(pos(3, 0), box(0));
        state.setEntities(entities);
        GameStateTransition push = Pa22Factory.eINSTANCE.createGameStateTransition();
        push.add(pos(2, 0), pos(3, 0));
        push.add(pos(1, 0), pos(2, 0));
        Stack<GameStateTransition> history = new Stack<>();
        history.push(push);
        state.setHistory(history);
        state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());

        ScriptedInputEngine input = new ScriptedInputEngine();
        input.actions.add(moveAction(Pa22Factory.eINSTANCE.createUndo(), 0));
        input.actions.add(moveAction(Pa22Factory.eINSTANCE.createExit(), -1));
        RecordingRenderingEngine rendering = new RecordingRenderingEngine();
        TerminalSokobanGame game = gameWith(state, input, rendering);

        game.run();

        assertEquals(2, input.fetchCount);
        assertEquals(2, state.getUndoQuota());
        assertTrue(rendering.messages.stream().anyMatch(m -> m.contains("Undo Quota") && m.contains("2")));
        assertTrue(rendering.messages.contains(StringResources.GAME_EXIT_MESSAGE));
    }
}
