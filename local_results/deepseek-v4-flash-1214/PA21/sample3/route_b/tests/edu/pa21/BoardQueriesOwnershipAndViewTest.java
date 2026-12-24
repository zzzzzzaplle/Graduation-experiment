package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class BoardQueriesOwnershipAndViewTest extends AbstractScenarioTest {

    @Test
    void boardCellRowColumnAndGemQueries() {
        final Fixture f = buildState(new String[] {
                "WWWW",
                "WPG.",
                "WWWW"
        }, 3);
        final GameBoard board = f.board;

        assertEquals(1, board.getNumGems());
        assertEquals(1, f.state.getNumGems());

        final Cell gemCell = board.getCell1(1, 2);
        assertTrue(gemCell instanceof EntityCell);
        assertTrue(((EntityCell) gemCell).getEntity() instanceof Gem);
        assertSame(gemCell, board.getCell2(position(1, 2)));

        assertNull(board.getEntityCell2(1, 0));
        assertNull(board.getEntityCell1(position(1, 0)));
        assertSame(gemCell, board.getEntityCell2(1, 2));
        assertSame(gemCell, board.getEntityCell1(position(1, 2)));

        final EList<Cell> row = board.getRow(1);
        assertEquals(4, row.size());
        for (int c = 0; c < 4; c++) {
            assertSame(board.getCell1(1, c), row.get(c));
            assertEquals(1, row.get(c).getPosition().getRow());
            assertEquals(c, row.get(c).getPosition().getCol());
        }

        final EList<Cell> col = board.getCol(2);
        assertEquals(3, col.size());
        for (int r = 0; r < 3; r++) {
            assertSame(board.getCell1(r, 2), col.get(r));
            assertEquals(r, col.get(r).getPosition().getRow());
            assertEquals(2, col.get(r).getPosition().getCol());
        }
        assertSame(gemCell, col.get(1));
    }

    @Test
    void entityCellAndEntityOwnerStayBidirectional() {
        final Pa21Factory factory = Pa21Factory.eINSTANCE;
        final EntityCell cellA = factory.createEntityCell();
        final EntityCell cellB = factory.createEntityCell();
        final Gem gem = factory.createGem();

        assertNull(cellA.setentity(gem));
        assertSame(gem, cellA.getEntity());
        assertSame(cellA, gem.getOwner());

        assertSame(gem, cellA.setentity(gem));
        assertSame(gem, cellA.getEntity());
        assertSame(cellA, gem.getOwner());

        assertSame(gem, cellA.setentity(null));
        assertNull(cellA.getEntity());
        assertNull(gem.getOwner());

        assertNull(cellA.setentity(gem));
        assertSame(gem, cellA.getEntity());
        assertSame(cellA, gem.getOwner());

        final EntityCell oldOwner = gem.setowner(cellB);
        assertSame(cellA, oldOwner);
        assertNull(cellA.getEntity());
        assertSame(gem, cellB.getEntity());
        assertSame(cellB, gem.getOwner());

        final EntityCell oldOwner2 = gem.setowner(null);
        assertSame(cellB, oldOwner2);
        assertNull(gem.getOwner());
        assertNull(cellB.getEntity());
    }

    @Test
    void stopCellAcceptsOnlyPlayerOrNull() {
        final Pa21Factory factory = Pa21Factory.eINSTANCE;
        final StopCell stop = factory.createStopCell();
        final Player player = factory.createPlayer();
        final Gem gem = factory.createGem();

        assertNull(stop.setentity(player));
        assertSame(player, stop.getEntity());
        assertSame(stop, player.getOwner());

        assertSame(player, stop.setentity(null));
        assertNull(stop.getEntity());
        assertNull(player.getOwner());

        assertNull(stop.setentity(player));
        assertSame(player, stop.getEntity());
        assertSame(stop, player.getOwner());

        assertThrows(IllegalArgumentException.class, () -> stop.setentity(gem));
        assertSame(player, stop.getEntity());
        assertSame(stop, player.getOwner());
        assertNull(gem.getOwner());

        final StopCell emptyStop = factory.createStopCell();
        assertThrows(IllegalArgumentException.class, () -> emptyStop.setentity(gem));
        assertNull(emptyStop.getEntity());
        assertNull(gem.getOwner());

        final StopCell otherStop = factory.createStopCell();
        final Player player2 = factory.createPlayer();
        assertNull(player2.setowner(otherStop));
        assertSame(otherStop, player2.getOwner());
        assertSame(player2, otherStop.getEntity());
        assertSame(otherStop, player2.setowner(null));
        assertNull(otherStop.getEntity());
        assertNull(player2.getOwner());
    }

    @Test
    void positionOffsetsAndBoundedOffsetsWork() {
        final Pa21Factory factory = Pa21Factory.eINSTANCE;
        final Position origin = position(2, 3);

        final Position byDeltas = origin.offsetBy1(-1, 4);
        assertPosition(1, 7, byDeltas);
        assertPosition(2, 3, origin);

        final PositionOffset offset = factory.createPositionOffset();
        offset.setDRow(1);
        offset.setDCol(-2);
        final Position byOffset = origin.offsetBy2(offset);
        assertPosition(3, 1, byOffset);
        assertPosition(2, 3, origin);

        assertPosition(2, 3, origin.offsetByOrNull1(0, 0, 5, 4));
        assertNull(origin.offsetByOrNull1(-3, 0, 5, 4));
        assertNull(origin.offsetByOrNull1(0, 1, 5, 4));
        assertPosition(4, 3, origin.offsetByOrNull1(2, 0, 5, 4));
        assertPosition(0, 3, origin.offsetByOrNull1(-2, 0, 5, 4));
        assertPosition(2, 0, origin.offsetByOrNull1(0, -3, 5, 4));
        assertNull(origin.offsetByOrNull1(3, 0, 5, 4));
        assertNull(origin.offsetByOrNull1(0, 2, 5, 4));

        assertPosition(3, 2, origin.offsetByOrNull2(offset(1, -1), 5, 4));
        assertNull(origin.offsetByOrNull2(offset(3, 0), 5, 4));
        assertNull(origin.offsetByOrNull2(offset(0, 2), 5, 4));
        assertPosition(2, 3, origin);
    }

    private static PositionOffset offset(final int dRow, final int dCol) {
        final PositionOffset offset = Pa21Factory.eINSTANCE.createPositionOffset();
        offset.setDRow(dRow);
        offset.setDCol(dCol);
        return offset;
    }

    @Test
    void gameBoardViewIsBoundToBoardAndRendersAsciiCells() {
        final Fixture f = buildState(new String[] {
                "WWW",
                "WPW",
                "WWW"
        }, 3);
        final GameBoardView view = f.state.getGameBoardView();
        assertNotNull(view);
        assertSame(f.board, view.getGameBoard());
        assertSame(f.state.getGameBoard(), view.getGameBoard());

        final PrintStream originalOut = System.out;
        final ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        try {
            view.output(false);
        } finally {
            System.setOut(originalOut);
        }

        final String rendered = output.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
        assertEquals("WWW\nW@W\nWWW\n", rendered);
        assertFalse(f.state.hasWon());
    }
}
