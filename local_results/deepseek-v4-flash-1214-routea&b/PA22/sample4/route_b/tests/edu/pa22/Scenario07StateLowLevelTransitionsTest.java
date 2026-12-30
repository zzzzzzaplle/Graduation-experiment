package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.List;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class Scenario07StateLowLevelTransitionsTest {

    @Test
    void lowLevelMovesCheckpointUndoAndQueriesWorkConsistently() {
        GameState state = TestGameSupport.stateFromMapText("-1\n#########\n#A.a.B.b#\n#..@...@#\n#########\n");

        EList<Position> allPlayers = state.getAllPlayerPositions();
        assertEquals(2, allPlayers.size());
        assertEquals(TestGameSupport.pos(1, 1), allPlayers.get(0));
        assertEquals(TestGameSupport.pos(5, 1), allPlayers.get(1));
        assertEquals(TestGameSupport.pos(5, 1), state.getPlayerPositionById(1));
        assertNull(state.getPlayerPositionById(4));
        assertInstanceOf(Wall.class, state.getEntity(TestGameSupport.pos(0, 0)));
        assertNull(state.getEntity(TestGameSupport.pos(99, 99)));
        assertFalse(state.isWin());

        state.move(TestGameSupport.pos(1, 1), TestGameSupport.pos(2, 1));
        assertInstanceOf(Player.class, state.getEntity(TestGameSupport.pos(2, 1)));
        assertInstanceOf(Empty.class, state.getEntity(TestGameSupport.pos(1, 1)));
        assertInstanceOf(Empty.class, state.getEntity(TestGameSupport.pos(2, 2)));

        state.move(TestGameSupport.pos(2, 1), TestGameSupport.pos(2, 2));
        HashMap<Position, Position> moves = new HashMap<>(state.getCurrentTransition().getMoves());
        assertEquals(1, moves.size());
        assertEquals(TestGameSupport.pos(2, 2), moves.get(TestGameSupport.pos(1, 1)));

        state.checkpoint();
        assertEquals(1, state.getHistory().size());
        assertTrue(TestGameSupport.transitionEmpty(state));
        assertInstanceOf(Player.class, state.getEntity(TestGameSupport.pos(2, 2)));

        state.move(TestGameSupport.pos(3, 1), TestGameSupport.pos(3, 2));
        assertInstanceOf(Box.class, state.getEntity(TestGameSupport.pos(3, 2)));
        assertFalse(state.isWin());
        state.checkpoint();
        assertEquals(2, state.getHistory().size());
        assertTrue(TestGameSupport.transitionEmpty(state));

        state.checkpoint();
        assertEquals(2, state.getHistory().size());
        assertTrue(TestGameSupport.transitionEmpty(state));

        state.undo();
        assertInstanceOf(Box.class, state.getEntity(TestGameSupport.pos(3, 1)));
        assertInstanceOf(Empty.class, state.getEntity(TestGameSupport.pos(3, 2)));
        assertEquals(1, state.getHistory().size());
        assertTrue(TestGameSupport.transitionEmpty(state));
        assertEquals(-1, state.getUndoQuota());

        state.undo();
        assertEquals(TestGameSupport.pos(1, 1), state.getPlayerPositionById(0));
        assertInstanceOf(Empty.class, state.getEntity(TestGameSupport.pos(2, 2)));
        assertTrue(state.getHistory().isEmpty());
        assertTrue(TestGameSupport.transitionEmpty(state));
        assertEquals(-1, state.getUndoQuota());

        List<Position> restored = state.getAllPlayerPositions();
        assertEquals(TestGameSupport.pos(1, 1), restored.get(0));
        assertEquals(TestGameSupport.pos(5, 1), restored.get(1));
    }
}
