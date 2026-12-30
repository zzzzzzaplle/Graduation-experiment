package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class GameStateTest {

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

    private static GameState newState(int width, int height, int quota) {
        GameState state = Pa22Factory.eINSTANCE.createGameState();
        state.setBoardWidth(width);
        state.setBoardHeight(height);
        state.setUndoQuota(quota);
        state.setEntities(new HashMap<>());
        state.setHistory(new Stack<>());
        state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
        return state;
    }

    private static GameState filledState(int width, int height, int quota) {
        GameState state = newState(width, height, quota);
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
        return state;
    }

    private static void put(GameState state, Position p, Entity e) {
        state.getEntities().put(p, e);
    }

    private static boolean isEmptyTransition(GameStateTransition t) {
        return t.getMoves() == null || t.getMoves().isEmpty();
    }

    @Test
    void moveRelocatesEntityRecordsTransitionAndClearsSource() {
        GameState state = filledState(5, 5, 2);
        Player p = player(0);
        Empty other = empty();
        put(state, pos(1, 1), p);
        put(state, pos(2, 1), empty());
        put(state, pos(3, 1), other);

        state.move(pos(1, 1), pos(2, 1));

        assertSame(p, state.getEntity(pos(2, 1)));
        assertTrue(state.getEntity(pos(1, 1)) instanceof Empty);
        assertNotNull(state.getEntity(pos(1, 1)));
        assertSame(other, state.getEntity(pos(3, 1)));

        Map<Position, Position> moves = state.getCurrentTransition().getMoves();
        assertNotNull(moves);
        assertEquals(pos(2, 1), moves.get(pos(1, 1)));
        assertTrue(state.getHistory().isEmpty());
        assertEquals(2, state.getUndoQuota());
        assertTrue(state.getDestinations().isEmpty());
    }

    @Test
    void checkpointPushesCurrentTransitionAndStartsNewOne() {
        GameState state = filledState(5, 5, 2);
        state.getDestinations().add(pos(3, 3));
        GameStateTransition original = state.getCurrentTransition();
        original.add(pos(1, 1), pos(2, 1));
        Entity before = state.getEntity(pos(1, 1));

        state.checkpoint();

        assertEquals(1, state.getHistory().size());
        assertSame(original, state.getHistory().peek());
        assertNotSame(original, state.getCurrentTransition());
        assertNotNull(state.getCurrentTransition());
        assertTrue(isEmptyTransition(state.getCurrentTransition()));
        assertSame(before, state.getEntity(pos(1, 1)));
        assertEquals(2, state.getUndoQuota());
        assertEquals(1, state.getDestinations().size());
    }

    private static GameState stateWithPushCheckpoint(int quota) {
        GameState state = newState(4, 1, quota);
        put(state, pos(0, 0), empty());
        put(state, pos(1, 0), empty());
        put(state, pos(2, 0), player(0));
        put(state, pos(3, 0), box(0));

        GameStateTransition push = Pa22Factory.eINSTANCE.createGameStateTransition();
        push.add(pos(2, 0), pos(3, 0));
        push.add(pos(1, 0), pos(2, 0));
        state.getHistory().push(push);
        return state;
    }

    @Test
    void undoRestoresBoardDecrementsQuotaAndClearsHistory() {
        GameState state = stateWithPushCheckpoint(3);

        state.undo();

        assertEquals(2, state.getUndoQuota());
        assertTrue(state.getHistory().isEmpty());
        assertTrue(isEmptyTransition(state.getCurrentTransition()));

        Entity atPlayer = state.getEntity(pos(1, 0));
        assertTrue(atPlayer instanceof Player);
        assertEquals(0, ((Player) atPlayer).getId());

        Entity atBox = state.getEntity(pos(2, 0));
        assertTrue(atBox instanceof Box);
        assertEquals(0, ((Box) atBox).getPlayerId());

        assertTrue(state.getEntity(pos(3, 0)) instanceof Empty);
    }

    @Test
    void undoKeepsUnlimitedQuota() {
        GameState state = stateWithPushCheckpoint(-1);

        state.undo();

        assertEquals(-1, state.getUndoQuota());
        assertTrue(state.getHistory().isEmpty());
        assertTrue(state.getEntity(pos(1, 0)) instanceof Player);
        assertTrue(state.getEntity(pos(2, 0)) instanceof Box);
    }

    @Test
    void undoDoesNothingWhenQuotaIsZero() {
        GameState state = stateWithPushCheckpoint(0);

        state.undo();

        assertEquals(0, state.getUndoQuota());
        assertEquals(1, state.getHistory().size());
        assertTrue(state.getEntity(pos(2, 0)) instanceof Player);
        assertTrue(state.getEntity(pos(3, 0)) instanceof Box);
        assertTrue(state.getEntity(pos(1, 0)) instanceof Empty);
    }

    @Test
    void undoDoesNothingWhenNoCheckpointExists() {
        GameState state = filledState(5, 5, 3);
        Player p = player(0);
        put(state, pos(1, 1), p);

        state.undo();

        assertEquals(3, state.getUndoQuota());
        assertTrue(state.getHistory().isEmpty());
        assertSame(p, state.getEntity(pos(1, 1)));
    }

    @Test
    void undoRevertsUncheckpointedMovesAfterCheckpoint() {
        GameState state = stateWithPushCheckpoint(3);
        put(state, pos(2, 0), empty());
        Player player = player(0);
        put(state, pos(1, 0), player);
        state.getCurrentTransition().add(pos(2, 0), pos(1, 0));

        state.undo();

        assertEquals(2, state.getUndoQuota());
        assertTrue(state.getHistory().isEmpty());
        assertTrue(isEmptyTransition(state.getCurrentTransition()));
        assertSame(player, state.getEntity(pos(1, 0)));
        assertTrue(state.getEntity(pos(2, 0)) instanceof Box);
        assertTrue(state.getEntity(pos(3, 0)) instanceof Empty);
    }

    @Test
    void isWinTrueWhenEveryDestinationHasBox() {
        GameState state = filledState(5, 3, 2);
        state.getDestinations().add(pos(1, 1));
        state.getDestinations().add(pos(3, 1));
        put(state, pos(1, 1), box(0));
        put(state, pos(3, 1), box(1));

        assertTrue(state.isWin());
    }

    @Test
    void isWinFalseWhenOneDestinationIsNotBox() {
        GameState state = filledState(5, 3, 2);
        state.getDestinations().add(pos(1, 1));
        state.getDestinations().add(pos(3, 1));
        put(state, pos(1, 1), box(0));
        put(state, pos(3, 1), empty());

        assertFalse(state.isWin());
    }

    @Test
    void isWinFalseWhenDestinationHasPlayer() {
        GameState state = filledState(5, 3, 2);
        state.getDestinations().add(pos(2, 1));
        put(state, pos(2, 1), player(0));

        assertFalse(state.isWin());
    }

    @Test
    void getPlayerPositionByIdReturnsPositionsAndNullWhenAbsent() {
        GameState state = filledState(5, 3, 2);
        put(state, pos(3, 2), player(0));
        put(state, pos(1, 1), player(2));

        assertEquals(pos(3, 2), state.getPlayerPositionById(0));
        assertEquals(pos(1, 1), state.getPlayerPositionById(2));
        assertNull(state.getPlayerPositionById(1));
        assertNull(state.getPlayerPositionById(-1));
        assertNull(state.getPlayerPositionById(26));
    }

    @Test
    void getAllPlayerPositionsReturnsOnlyPlayerPositionsInRowMajorOrder() {
        GameState state = filledState(5, 3, 2);
        put(state, pos(3, 0), player(2));
        put(state, pos(2, 0), player(1));
        put(state, pos(1, 1), player(0));
        put(state, pos(4, 1), box(0));

        EList<Position> positions = state.getAllPlayerPositions();

        List<Position> expected = List.of(pos(2, 0), pos(3, 0), pos(1, 1));
        assertEquals(expected, new ArrayList<>(positions));
    }

    @Test
    void getAllPlayerPositionsCanBeEmpty() {
        GameState state = filledState(3, 3, 2);
        EList<Position> positions = state.getAllPlayerPositions();
        assertNotNull(positions);
        assertTrue(positions.isEmpty());
    }

    @Test
    void getEntityReturnsEntityAtPositionAndNullOtherwise() {
        GameState state = newState(3, 3, 2);
        Wall wall = Pa22Factory.eINSTANCE.createWall();
        Empty e = empty();
        put(state, pos(1, 1), wall);
        put(state, pos(0, 0), e);

        assertSame(wall, state.getEntity(pos(1, 1)));
        assertSame(e, state.getEntity(pos(0, 0)));
        assertNull(state.getEntity(pos(2, 2)));
        assertNull(state.getEntity(pos(-1, 0)));
        assertNull(state.getEntity(pos(3, 0)));
        assertNull(state.getEntity(pos(0, 3)));
    }
}
