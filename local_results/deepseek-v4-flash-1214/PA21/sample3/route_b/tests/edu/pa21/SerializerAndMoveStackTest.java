package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

class SerializerAndMoveStackTest extends AbstractScenarioTest {

    @Test
    void moveStackPushPeekPopTracksOrderAndPopCount() {
        final Pa21Factory factory = Pa21Factory.eINSTANCE;
        final MoveStack stack = factory.createMoveStack();

        assertTrue(stack.isEmpty());
        assertEquals(0, stack.getPopCount());

        final Alive first = factory.createAlive();
        first.setOrigPosition(position(0, 0));
        first.setNewPosition(position(0, 1));
        final Alive second = factory.createAlive();
        second.setOrigPosition(position(0, 1));
        second.setNewPosition(position(0, 2));

        stack.push(first);
        assertFalse(stack.isEmpty());
        assertSame(first, stack.peek());
        assertEquals(0, stack.getPopCount());
        assertEquals(1, stack.getMoves().size());

        stack.push(second);
        assertSame(second, stack.peek());
        assertEquals(0, stack.getPopCount());
        assertEquals(2, stack.getMoves().size());

        final MoveResult popped = stack.pop();
        assertSame(second, popped);
        assertEquals(1, stack.getPopCount());
        assertSame(first, stack.peek());
        assertEquals(1, stack.getMoves().size());

        assertSame(first, stack.pop());
        assertEquals(2, stack.getPopCount());
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.getMoves().size());
    }

    @Test
    void serializerLoadsBoardThenProcessMoveUndoAndSavesRestoredState() throws Exception {
        final String initialText = "3\n5\n2\nWWWWW\nWPG.W\nWWWWW\n";
        final GameState state = GameStateSerializer.loadFrom(new BufferedReader(new StringReader(initialText)));
        assertNotNull(state);
        final GameBoard board = state.getGameBoard();
        assertEquals(3, board.getNumRows());
        assertEquals(5, board.getNumCols());
        assertEquals(2, state.getNumLives());
        assertFalse(state.hasUnlimitedLives());

        Player loadedPlayer = null;
        int loadedGems = 0;
        for (int r = 0; r < board.getNumRows(); r++) {
            for (int c = 0; c < board.getNumCols(); c++) {
                final Cell cell = board.getBoard()[r][c];
                if (cell instanceof EntityCell) {
                    final Entity entity = ((EntityCell) cell).getEntity();
                    if (entity instanceof Player) {
                        loadedPlayer = (Player) entity;
                    } else if (entity instanceof Gem) {
                        loadedGems++;
                    }
                }
            }
        }
        assertNotNull(loadedPlayer);
        assertEquals(1, loadedGems);
        board.setPlayer(loadedPlayer);
        state.setMoveStack(Pa21Factory.eINSTANCE.createMoveStack());
        state.setInitialNumOfGems(loadedGems);

        final GameController controller = controllerFor(state);
        final MoveResult result = controller.processMove(Direction.RIGHT);

        assertTrue(result instanceof Alive);
        final Alive alive = (Alive) result;
        assertPosition(1, 1, alive.getOrigPosition());
        assertPosition(1, 3, alive.getNewPosition());
        assertPositions(new int[][] { { 1, 2 } }, alive.getCollectedGems());
        assertSame(board.getPlayer(), entityAt(board, 1, 3));
        assertTrue(entityAt(board, 1, 1) == null);
        assertEquals(0, state.getNumGems());
        assertTrue(state.hasWon());
        assertEquals(1, state.getNumMoves());
        assertEquals(2, state.getNumLives());
        assertEquals(0, state.getMoveStack().getPopCount());
        assertFalse(state.getMoveStack().isEmpty());
        assertEquals(15 + 10 - 1, state.getScore());

        assertEquals(Arrays.asList("3", "5", "2", "WWWWW", "WS.PW", "WWWWW"), saveLines(state));

        assertTrue(controller.processUndo());
        assertSame(board.getPlayer(), entityAt(board, 1, 1));
        assertTrue(entityAt(board, 1, 2) instanceof Gem);
        assertTrue(entityAt(board, 1, 3) == null);
        assertEquals(1, state.getNumGems());
        assertFalse(state.hasWon());
        assertEquals(1, state.getNumMoves());
        assertEquals(2, state.getNumLives());
        assertEquals(1, state.getMoveStack().getPopCount());
        assertTrue(state.getMoveStack().isEmpty());
        assertEquals(15 - 1 - 2, state.getScore());

        assertEquals(Arrays.asList("3", "5", "2", "WWWWW", "WPG.W", "WWWWW"), saveLines(state));

        assertFalse(controller.processUndo());
        assertEquals(1, state.getMoveStack().getPopCount());
        assertEquals(Arrays.asList("3", "5", "2", "WWWWW", "WPG.W", "WWWWW"), saveLines(state));
    }

    private static List<String> saveLines(final GameState state) throws Exception {
        final StringWriter writer = new StringWriter();
        GameStateSerializer.writeTo(state, new BufferedWriter(writer));
        return Arrays.asList(writer.toString().split("\\R"));
    }
}
