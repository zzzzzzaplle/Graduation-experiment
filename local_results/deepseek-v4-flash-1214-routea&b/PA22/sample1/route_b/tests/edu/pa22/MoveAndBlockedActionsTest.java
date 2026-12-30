package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class MoveAndBlockedActionsTest {

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static GameState stateFrom(String mapText) {
        PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
        GameMap map = helper.parseGameMap(mapText);
        GameState state = Pa22Factory.eINSTANCE.createGameState();
        state.setUndoQuota(map.getUndoLimit());
        state.setBoardWidth(map.getMaxWidth());
        state.setBoardHeight(map.getMaxHeight());
        state.getDestinations().addAll(map.getDestinations());
        state.setEntities(map.getMap());
        state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
        state.setHistory(new java.util.Stack<>());
        return state;
    }

    private static TerminalSokobanGame gameWith(GameState state) {
        TerminalSokobanGame game = Pa22Factory.eINSTANCE.createTerminalSokobanGame();
        game.setState(state);
        return game;
    }

    @Test
    public void plainStepMovesPlayerAndRecordsOneMoveWithoutCheckpoint() {
        GameState state = stateFrom("2\n######\n#A...#\n#.a@.#\n######");
        TerminalSokobanGame game = gameWith(state);

        Right action = Pa22Factory.eINSTANCE.createRight();
        action.setInitiator(0);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Success);
        assertSame(action, result.getAction());
        assertTrue(state.getEntity(pos(2, 1)) instanceof Player);
        assertTrue(state.getEntity(pos(1, 1)) instanceof Empty);
        assertTrue(state.getEntity(pos(2, 2)) instanceof Box);
        assertEquals(pos(2, 1), state.getPlayerPositionById(0));
        assertTrue(state.getHistory().isEmpty());
        assertNotNull(state.getCurrentTransition().getMoves());
        assertEquals(1, state.getCurrentTransition().getMoves().size());
        assertEquals(pos(2, 1), state.getCurrentTransition().getMoves().get(pos(1, 1)));
        assertFalse(game.shouldStop());
    }

    @Test
    public void blockedMoveByWallOrOtherPlayersBoxFailsWithoutStateChanges() {
        GameState state = stateFrom("1\n#########\n#A.b...B#\n#.a.@.@.#\n#########");
        TerminalSokobanGame game = gameWith(state);

        Left intoWall = Pa22Factory.eINSTANCE.createLeft();
        intoWall.setInitiator(0);

        ActionResult wallResult = game.processAction(intoWall);

        assertTrue(wallResult instanceof Failed);
        assertFalse(((Failed) wallResult).getReason() == null || ((Failed) wallResult).getReason().isEmpty());
        assertSame(intoWall, wallResult.getAction());
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertTrue(state.getHistory().isEmpty());
        assertTrue(state.getCurrentTransition().getMoves() == null
                || state.getCurrentTransition().getMoves().isEmpty());

        Right toMiddle = Pa22Factory.eINSTANCE.createRight();
        toMiddle.setInitiator(0);
        assertTrue(game.processAction(toMiddle) instanceof Success);
        assertEquals(pos(2, 1), state.getPlayerPositionById(0));

        Right intoOtherBox = Pa22Factory.eINSTANCE.createRight();
        intoOtherBox.setInitiator(0);

        ActionResult otherBoxResult = game.processAction(intoOtherBox);

        assertTrue(otherBoxResult instanceof Failed);
        assertEquals(pos(2, 1), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(3, 1)) instanceof Box);
        assertEquals(1, ((Box) state.getEntity(pos(3, 1))).getPlayerId());
        assertTrue(state.getHistory().isEmpty());
        assertEquals(1, state.getCurrentTransition().getMoves().size());
    }

    @Test
    public void boxWithBlockedSpaceBehindCannotBePushed() {
        GameState state = stateFrom("0\n######\n#Aa#@#\n######");
        TerminalSokobanGame game = gameWith(state);

        Right pushIntoWall = Pa22Factory.eINSTANCE.createRight();
        pushIntoWall.setInitiator(0);

        ActionResult result = game.processAction(pushIntoWall);

        assertTrue(result instanceof Failed);
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertTrue(state.getEntity(pos(2, 1)) instanceof Box);
        assertTrue(state.getEntity(pos(3, 1)) instanceof Wall);
        assertTrue(state.getHistory().isEmpty());
        assertTrue(state.getCurrentTransition().getMoves() == null
                || state.getCurrentTransition().getMoves().isEmpty());
    }

    @Test
    public void moveByAbsentPlayerFails() {
        GameState state = stateFrom("1\n######\n#A...#\n#.a@.#\n######");
        TerminalSokobanGame game = gameWith(state);

        Right action = Pa22Factory.eINSTANCE.createRight();
        action.setInitiator(1);

        ActionResult result = game.processAction(action);

        assertTrue(result instanceof Failed);
        assertFalse(((Failed) result).getReason() == null || ((Failed) result).getReason().isEmpty());
        assertEquals(pos(1, 1), state.getPlayerPositionById(0));
        assertNull(state.getPlayerPositionById(1));
        assertTrue(state.getHistory().isEmpty());
        assertTrue(state.getCurrentTransition().getMoves() == null
                || state.getCurrentTransition().getMoves().isEmpty());
    }
}
