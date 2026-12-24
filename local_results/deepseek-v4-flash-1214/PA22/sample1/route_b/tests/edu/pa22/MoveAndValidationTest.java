package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Stack;

import org.junit.jupiter.api.Test;

public class MoveAndValidationTest {

    private final Pa22Factory factory = Pa22Factory.eINSTANCE;

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private GameState stateFromText(String mapText) {
        GameMap map = factory.createPA22Helper().parseGameMap(mapText);
        GameState state = factory.createGameState();
        state.setUndoQuota(map.getUndoLimit());
        state.setBoardWidth(map.getMaxWidth());
        state.setBoardHeight(map.getMaxHeight());
        state.getDestinations().addAll(map.getDestinations());
        state.setEntities(new HashMap<>(map.getMap()));
        state.setCurrentTransition(factory.createGameStateTransition());
        state.setHistory(new Stack<>());
        return state;
    }

    private TerminalSokobanGame gameWithState(GameState state) {
        TerminalSokobanGame game = factory.createTerminalSokobanGame();
        game.setState(state);
        return game;
    }

    private static boolean transitionEmpty(GameStateTransition transition) {
        return transition == null || transition.getMoves() == null || transition.getMoves().isEmpty();
    }

    @Test
    public void directionActionsComputeAdjacentPositions() {
        Position origin = pos(2, 3);

        Up up = factory.createUp();
        Down down = factory.createDown();
        Left left = factory.createLeft();
        Right right = factory.createRight();

        assertEquals(pos(2, 2), up.nextPosition(origin));
        assertEquals(pos(2, 4), down.nextPosition(origin));
        assertEquals(pos(1, 3), left.nextPosition(origin));
        assertEquals(pos(3, 3), right.nextPosition(origin));

        assertEquals(2, origin.getX());
        assertEquals(3, origin.getY());
    }

    @Test
    public void plainStepUsesOneMoveWithoutCheckpoint() {
        GameState state = stateFromText(String.join("\n",
                "1",
                "######",
                "#A.a@#",
                "######"));
        TerminalSokobanGame game = gameWithState(state);

        Right action = factory.createRight();
        action.setInitiator(0);
        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Success);
        assertTrue(result.getAction() == action);

        assertTrue(state.getPlayerPositionById(0) != null);
        assertEquals(pos(2, 1), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(2, 1)) instanceof Player);
        assertEquals(0, ((Player) state.getEntity(pos(2, 1))).getId());
        assertTrue(state.getEntity(pos(1, 1)) instanceof Empty);

        Entity box = state.getEntity(pos(3, 1));
        assertTrue(box instanceof Box);
        assertEquals(0, ((Box) box).getPlayerId());

        assertTrue(state.getHistory().isEmpty());
        assertEquals(1, state.getUndoQuota());
        assertFalse(state.isWin());
        assertFalse(game.shouldStop());

        GameStateTransition current = state.getCurrentTransition();
        assertFalse(transitionEmpty(current));
        assertEquals(pos(2, 1), current.getMoves().get(pos(1, 1)));
    }

    @Test
    public void blockedMovesLeaveStateUnchanged() {
        GameState wallState = stateFromText(String.join("\n",
                "1",
                "######",
                "#A#a@#",
                "######"));
        TerminalSokobanGame wallGame = gameWithState(wallState);

        Right intoWall = factory.createRight();
        intoWall.setInitiator(0);
        ActionResult wallResult = wallGame.processAction(intoWall);

        assertTrue(wallResult instanceof Failed);
        String wallReason = ((Failed) wallResult).getReason();
        assertNotNull(wallReason);
        assertFalse(wallReason.isEmpty());
        assertEquals(pos(1, 1), wallState.getPlayerPositionById(0));
        assertTrue(wallState.getEntity(pos(2, 1)) instanceof Wall);
        assertTrue(wallState.getHistory().isEmpty());
        assertTrue(transitionEmpty(wallState.getCurrentTransition()));
        assertEquals(1, wallState.getUndoQuota());

        GameState pushBlockedState = stateFromText(String.join("\n",
                "1",
                "######",
                "#Aa###",
                "#..@.#",
                "######"));
        TerminalSokobanGame pushBlockedGame = gameWithState(pushBlockedState);

        Right pushIntoWall = factory.createRight();
        pushIntoWall.setInitiator(0);
        ActionResult pushResult = pushBlockedGame.processAction(pushIntoWall);

        assertTrue(pushResult instanceof Failed);
        assertNotNull(((Failed) pushResult).getReason());
        assertFalse(((Failed) pushResult).getReason().isEmpty());
        assertEquals(pos(1, 1), pushBlockedState.getPlayerPositionById(0));
        assertTrue(pushBlockedState.getEntity(pos(2, 1)) instanceof Box);
        assertTrue(pushBlockedState.getEntity(pos(3, 1)) instanceof Wall);
        assertTrue(pushBlockedState.getHistory().isEmpty());
        assertTrue(transitionEmpty(pushBlockedState.getCurrentTransition()));
        assertEquals(1, pushBlockedState.getUndoQuota());
    }

    @Test
    public void invalidInputAndUnknownPlayerProduceFailedResults() {
        GameState state = stateFromText(String.join("\n",
                "1",
                "######",
                "#A#a@#",
                "######"));
        TerminalSokobanGame game = gameWithState(state);

        InvalidInput invalid = factory.createInvalidInput();
        invalid.setInitiator(-1);
        invalid.setMessage("bad command");
        ActionResult invalidResult = game.processAction(invalid);

        assertTrue(invalidResult instanceof Failed);
        assertNotNull(((Failed) invalidResult).getReason());
        assertFalse(((Failed) invalidResult).getReason().isEmpty());
        assertTrue(invalidResult.getAction() == invalid);
        assertFalse(game.isIsExitSpecified());
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));

        Up ghostMove = factory.createUp();
        ghostMove.setInitiator(5);
        ActionResult ghostResult = game.processAction(ghostMove);

        assertTrue(ghostResult instanceof Failed);
        assertNotNull(((Failed) ghostResult).getReason());
        assertFalse(((Failed) ghostResult).getReason().isEmpty());
        assertNull(state.getPlayerPositionById(5));
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertTrue(state.getHistory().isEmpty());
    }

    @Test
    public void exitActionMarksGameToStop() {
        GameState state = stateFromText(String.join("\n",
                "1",
                "######",
                "#A#a@#",
                "######"));
        TerminalSokobanGame game = gameWithState(state);

        assertFalse(game.shouldStop());

        Exit exit = factory.createExit();
        exit.setInitiator(-1);
        ActionResult result = game.processAction(exit);

        assertTrue(result instanceof Success);
        assertTrue(result.getAction() == exit);
        assertTrue(game.isIsExitSpecified());
        assertTrue(game.shouldStop());
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertTrue(state.getHistory().isEmpty());
    }
}
