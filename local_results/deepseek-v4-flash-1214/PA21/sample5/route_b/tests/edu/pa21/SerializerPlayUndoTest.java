package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.StringReader;
import java.io.StringWriter;

import org.junit.jupiter.api.Test;

public class SerializerPlayUndoTest {

    @Test
    void loadConfigurePlayUndoAndSaveRoundTrip() throws Exception {
        final String input = "3\n5\n2\nWWWWW\nWPGGW\nWWWWW\n";
        final GameState state = GameStateSerializer.loadFrom(new BufferedReader(new StringReader(input)));

        assertNotNull(state);
        final GameBoard board = state.getGameBoard();
        assertNotNull(board);
        assertEquals(3, board.getNumRows());
        assertEquals(5, board.getNumCols());
        assertEquals(2, state.getNumLives());
        assertFalse(state.hasUnlimitedLives());

        final Cell startCell = board.getCell1(1, 1);
        assertTrue(startCell instanceof StopCell);
        final EntityCell startEntityCell = (EntityCell) startCell;
        assertTrue(startEntityCell.getEntity() instanceof Player);
        final Player player = (Player) startEntityCell.getEntity();

        board.setPlayer(player);
        state.setMoveStack(Pa21Factory.eINSTANCE.createMoveStack());
        state.setInitialNumOfGems(board.getNumGems());
        assertEquals(2, state.getInitialNumOfGems());
        assertFalse(state.hasWon());
        assertEquals(15, state.getScore());

        final GameController controller = InertiaFixtures.controllerFor(state);
        final MoveResult moveResult = controller.processMove(Direction.RIGHT);

        assertTrue(moveResult instanceof Alive);
        final Alive alive = (Alive) moveResult;
        InertiaFixtures.assertPos(alive.getNewPosition(), 1, 3);
        InertiaFixtures.assertPos(alive.getOrigPosition(), 1, 1);
        assertEquals(2, alive.getCollectedGems().size());
        assertEquals(0, state.getNumGems());
        assertTrue(state.hasWon());
        assertEquals(1, state.getNumMoves());
        assertEquals(2, state.getNumLives());
        assertEquals(34, state.getScore());
        assertEquals(1, state.getMoveStack().getMoves().size());

        assertTrue(controller.processUndo());

        assertFalse(state.hasWon());
        assertEquals(2, state.getNumGems());
        assertTrue(InertiaFixtures.entityCellAt(state, 1, 2).getEntity() instanceof Gem);
        assertTrue(InertiaFixtures.entityCellAt(state, 1, 3).getEntity() instanceof Gem);
        assertSame(player, InertiaFixtures.entityCellAt(state, 1, 1).getEntity());
        assertSame(startEntityCell, player.getOwner());
        assertNull(InertiaFixtures.entityCellAt(state, 1, 3).getEntity());
        assertEquals(1, state.getNumMoves());
        assertEquals(1, state.getMoveStack().getPopCount());
        assertEquals(12, state.getScore());

        final StringWriter stringWriter = new StringWriter();
        final BufferedWriter writer = new BufferedWriter(stringWriter);
        GameStateSerializer.writeTo(state, writer);
        writer.flush();

        final String[] lines = stringWriter.toString().split("\\R");
        assertArrayEquals(new String[] {
                "3", "5", "2", "WWWWW", "WPGGW", "WWWWW"
        }, lines);
    }

    @Test
    void loadBlankLivesLineEnablesUnlimitedLivesAndSavePreservesBlankLine() throws Exception {
        final String input = "3\n5\n\nWWWWW\nWPGGW\nWWWWW\n";
        final GameState state = GameStateSerializer.loadFrom(new BufferedReader(new StringReader(input)));

        assertEquals(-1, state.getNumLives());
        assertTrue(state.hasUnlimitedLives());
        assertEquals(Integer.MAX_VALUE, state.getnumLives());

        final StringWriter stringWriter = new StringWriter();
        final BufferedWriter writer = new BufferedWriter(stringWriter);
        GameStateSerializer.writeTo(state, writer);
        writer.flush();

        final String[] lines = stringWriter.toString().split("\\R", -1);
        assertEquals("3", lines[0]);
        assertEquals("5", lines[1]);
        assertEquals("", lines[2]);
        assertEquals("WWWWW", lines[3]);
        assertEquals("WPGGW", lines[4]);
        assertEquals("WWWWW", lines[5]);
    }
}
