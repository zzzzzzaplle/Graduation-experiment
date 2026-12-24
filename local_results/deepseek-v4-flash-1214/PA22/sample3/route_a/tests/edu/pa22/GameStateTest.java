package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class GameStateTest {

    @Test
    void moveMovesEntityAndUpdatesTransitionWithoutHistory() {
        Map<Position, Entity> entities = TestFixtures.entities();
        Player player = TestFixtures.player(0);
        TestFixtures.put(entities, 0, 0, player);
        TestFixtures.put(entities, 1, 0, TestFixtures.empty());
        GameState state = TestFixtures.state(2, 1, -1, entities);
        Position from = TestFixtures.pos(0, 0);
        Position to = TestFixtures.pos(1, 0);

        state.move(from, to);

        assertSame(player, state.getEntity(to));
        assertTrue(state.getEntity(from) instanceof Empty);
        assertNotNull(state.getCurrentTransition());
        assertEquals(to, state.getCurrentTransition().getMoves().get(from));
        assertTrue(state.getHistory().isEmpty());
    }

    @Test
    void checkpointPushesNonEmptyTransitionToHistory() {
        Map<Position, Entity> entities = TestFixtures.entities();
        Player player = TestFixtures.player(0);
        TestFixtures.put(entities, 0, 0, player);
        TestFixtures.put(entities, 1, 0, TestFixtures.empty());
        GameState state = TestFixtures.state(2, 1, 2, entities);
        Position from = TestFixtures.pos(0, 0);
        Position to = TestFixtures.pos(1, 0);
        state.move(from, to);

        state.checkpoint();

        assertEquals(1, state.getHistory().size());
        GameStateTransition recorded = state.getHistory().peek();
        assertEquals(to, recorded.getMoves().get(from));
        assertTrue(TestFixtures.isEmptyTransition(state.getCurrentTransition()));
        assertSame(player, state.getEntity(to));
    }

    @Test
    void checkpointWithEmptyTransitionChangesNothing() {
        Map<Position, Entity> entities = TestFixtures.entities();
        Player player = TestFixtures.player(0);
        TestFixtures.put(entities, 0, 0, player);
        GameState state = TestFixtures.state(1, 1, -1, entities);

        state.checkpoint();

        assertTrue(state.getHistory().isEmpty());
        assertTrue(TestFixtures.isEmptyTransition(state.getCurrentTransition()));
        assertSame(player, state.getEntity(TestFixtures.pos(0, 0)));
    }

    @Test
    void undoRevertsPendingMoveWithoutChangingUnlimitedQuota() {
        Map<Position, Entity> entities = TestFixtures.entities();
        Player player = TestFixtures.player(0);
        TestFixtures.put(entities, 0, 0, player);
        TestFixtures.put(entities, 1, 0, TestFixtures.empty());
        GameState state = TestFixtures.state(2, 1, -1, entities);
        Position from = TestFixtures.pos(0, 0);
        Position to = TestFixtures.pos(1, 0);
        state.move(from, to);
        assertSame(player, state.getEntity(to));

        state.undo();

        assertSame(player, state.getEntity(from));
        assertTrue(state.getEntity(to) instanceof Empty);
        assertTrue(TestFixtures.isEmptyTransition(state.getCurrentTransition()));
        assertTrue(state.getHistory().isEmpty());
        assertEquals(-1, state.getUndoQuota());
    }

    @Test
    void undoRevertsCheckpointedPushAndDecrementsFiniteQuota() {
        Map<Position, Entity> entities = TestFixtures.entities();
        Player player = TestFixtures.player(0);
        Box box = TestFixtures.box(0);
        TestFixtures.put(entities, 0, 0, player);
        TestFixtures.put(entities, 1, 0, box);
        TestFixtures.put(entities, 2, 0, TestFixtures.empty());
        TestFixtures.put(entities, 3, 0, TestFixtures.empty());
        GameState state = TestFixtures.state(4, 1, 3, entities);

        state.move(TestFixtures.pos(1, 0), TestFixtures.pos(2, 0));
        state.move(TestFixtures.pos(0, 0), TestFixtures.pos(1, 0));
        state.checkpoint();
        assertEquals(1, state.getHistory().size());

        state.undo();

        assertSame(player, state.getEntity(TestFixtures.pos(0, 0)));
        assertSame(box, state.getEntity(TestFixtures.pos(1, 0)));
        assertTrue(state.getEntity(TestFixtures.pos(2, 0)) instanceof Empty);
        assertTrue(TestFixtures.isEmptyTransition(state.getCurrentTransition()));
        assertTrue(state.getHistory().isEmpty());
        assertEquals(2, state.getUndoQuota());
    }

    @Test
    void undoWithCheckpointKeepsUnlimitedQuotaUnchanged() {
        Map<Position, Entity> entities = TestFixtures.entities();
        Player player = TestFixtures.player(0);
        Box box = TestFixtures.box(0);
        TestFixtures.put(entities, 0, 0, player);
        TestFixtures.put(entities, 1, 0, box);
        TestFixtures.put(entities, 2, 0, TestFixtures.empty());
        GameState state = TestFixtures.state(3, 1, -1, entities);
        state.move(TestFixtures.pos(1, 0), TestFixtures.pos(2, 0));
        state.move(TestFixtures.pos(0, 0), TestFixtures.pos(1, 0));
        state.checkpoint();

        state.undo();

        assertSame(player, state.getEntity(TestFixtures.pos(0, 0)));
        assertSame(box, state.getEntity(TestFixtures.pos(1, 0)));
        assertEquals(-1, state.getUndoQuota());
    }

    @Test
    void undoWithoutCheckpointDoesNotDecrementFiniteQuota() {
        Map<Position, Entity> entities = TestFixtures.entities();
        Player player = TestFixtures.player(0);
        TestFixtures.put(entities, 0, 0, player);
        TestFixtures.put(entities, 1, 0, TestFixtures.empty());
        GameState state = TestFixtures.state(2, 1, 2, entities);
        state.move(TestFixtures.pos(0, 0), TestFixtures.pos(1, 0));

        state.undo();

        assertSame(player, state.getEntity(TestFixtures.pos(0, 0)));
        assertTrue(state.getHistory().isEmpty());
        assertEquals(2, state.getUndoQuota());
    }

    @Test
    void undoRevertsPendingMovesAndLatestCheckpointAtomically() {
        Map<Position, Entity> entities = TestFixtures.entities();
        Player player = TestFixtures.player(0);
        Box box = TestFixtures.box(0);
        TestFixtures.put(entities, 0, 0, TestFixtures.empty());
        TestFixtures.put(entities, 1, 0, player);
        TestFixtures.put(entities, 2, 0, box);
        TestFixtures.put(entities, 3, 0, TestFixtures.empty());
        TestFixtures.put(entities, 4, 0, TestFixtures.empty());
        GameState state = TestFixtures.state(5, 1, 5, entities);

        state.move(TestFixtures.pos(2, 0), TestFixtures.pos(3, 0));
        state.move(TestFixtures.pos(1, 0), TestFixtures.pos(2, 0));
        state.checkpoint();
        state.move(TestFixtures.pos(2, 0), TestFixtures.pos(1, 0));

        state.undo();

        assertSame(player, state.getEntity(TestFixtures.pos(1, 0)));
        assertSame(box, state.getEntity(TestFixtures.pos(2, 0)));
        assertTrue(state.getEntity(TestFixtures.pos(3, 0)) instanceof Empty);
        assertTrue(TestFixtures.isEmptyTransition(state.getCurrentTransition()));
        assertTrue(state.getHistory().isEmpty());
        assertEquals(4, state.getUndoQuota());
    }

    @Test
    void isWinTrueWhenEveryDestinationHasBox() {
        Map<Position, Entity> entities = TestFixtures.entities();
        TestFixtures.put(entities, 1, 0, TestFixtures.box(0));
        TestFixtures.put(entities, 2, 0, TestFixtures.box(1));
        GameState state = TestFixtures.state(3, 1, -1, entities,
                TestFixtures.pos(1, 0), TestFixtures.pos(2, 0));

        assertTrue(state.isWin());
    }

    @Test
    void isWinFalseWhenDestinationEmptyOrHasPlayer() {
        Map<Position, Entity> entities = TestFixtures.entities();
        TestFixtures.put(entities, 1, 0, TestFixtures.box(0));
        TestFixtures.put(entities, 2, 0, TestFixtures.empty());
        GameState state = TestFixtures.state(3, 1, -1, entities,
                TestFixtures.pos(1, 0), TestFixtures.pos(2, 0));
        assertFalse(state.isWin());

        TestFixtures.put(entities, 2, 0, TestFixtures.player(1));
        assertFalse(state.isWin());
    }

    @Test
    void getPlayerPositionByIdReturnsMatchingPositionOrNull() {
        Map<Position, Entity> entities = TestFixtures.entities();
        TestFixtures.put(entities, 0, 0, TestFixtures.empty());
        TestFixtures.put(entities, 1, 0, TestFixtures.player(2));
        TestFixtures.put(entities, 2, 0, TestFixtures.player(5));
        GameState state = TestFixtures.state(3, 1, -1, entities);

        assertEquals(TestFixtures.pos(1, 0), state.getPlayerPositionById(2));
        assertEquals(TestFixtures.pos(2, 0), state.getPlayerPositionById(5));
        assertNull(state.getPlayerPositionById(0));
        assertNull(state.getPlayerPositionById(-1));
        assertNull(state.getPlayerPositionById(26));
    }

    @Test
    void getAllPlayerPositionsReturnsRowMajorOrder() {
        Map<Position, Entity> entities = TestFixtures.entities();
        TestFixtures.put(entities, 2, 0, TestFixtures.player(1));
        TestFixtures.put(entities, 0, 1, TestFixtures.player(0));
        TestFixtures.put(entities, 1, 1, TestFixtures.player(2));
        TestFixtures.put(entities, 2, 1, TestFixtures.wall());
        GameState state = TestFixtures.state(3, 2, -1, entities);

        EList<Position> positions = state.getAllPlayerPositions();

        List<Position> expected = Arrays.asList(
                TestFixtures.pos(2, 0),
                TestFixtures.pos(0, 1),
                TestFixtures.pos(1, 1));
        assertEquals(expected, positions);
    }

    @Test
    void getEntityReturnsStoredEntityInBoundsAndNullOtherwise() {
        Map<Position, Entity> entities = TestFixtures.entities();
        Player player = TestFixtures.player(0);
        Empty empty = Pa22Factory.eINSTANCE.createEmpty();
        TestFixtures.put(entities, 0, 0, player);
        TestFixtures.put(entities, 1, 0, empty);
        GameState state = TestFixtures.state(2, 2, -1, entities);

        assertSame(player, state.getEntity(TestFixtures.pos(0, 0)));
        assertSame(empty, state.getEntity(TestFixtures.pos(1, 0)));
        assertNotNull(state.getEntity(TestFixtures.pos(1, 0)));
        assertNull(state.getEntity(TestFixtures.pos(0, 1)));
        assertNull(state.getEntity(TestFixtures.pos(-1, 0)));
        assertNull(state.getEntity(TestFixtures.pos(2, 0)));
        assertNull(state.getEntity(TestFixtures.pos(0, 2)));
    }
}
