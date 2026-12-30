package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BoardCellAccessTest {

    private GameBoard newBoard() {
        final GameBoard board = TestFixtures.board(".GW", "G..");
        assertEquals(2, board.getNumRows());
        assertEquals(3, board.getNumCols());
        assertEquals(2, board.getBoard().length);
        assertEquals(3, board.getBoard()[0].length);
        assertEquals(3, board.getBoard()[1].length);
        return board;
    }

    @Test
    @DisplayName("03_board_cell_access-01")
    void tc03_board_cell_access_01() {
        final GameBoard board = newBoard();

        final Cell cell00 = board.getCell1(0, 0);
        final Cell cell01 = board.getCell1(0, 1);
        final Cell cell02 = board.getCell1(0, 2);
        assertSame(cell01, board.getCell1(0, 1));
        assertEquals(0, cell01.getPosition().getRow());
        assertEquals(1, cell01.getPosition().getCol());
        assertSame(cell01, board.getCell1(0, 1));

        assertSame(cell01, board.getCell2(TestFixtures.position(0, 1)));
        assertSame(cell01, board.getCell1(0, 1));

        assertNull(board.getEntityCell2(0, 2));
        final EntityCell entityCell = board.getEntityCell1(TestFixtures.position(0, 1));
        assertTrue(entityCell.getEntity() instanceof Gem);

        final EList<Cell> row = board.getRow(0);
        assertEquals(3, row.size());
        assertSame(cell00, row.get(0));
        assertSame(cell01, row.get(1));
        assertSame(cell02, row.get(2));
        row.set(0, board.getCell1(1, 0));
        assertSame(cell00, board.getCell1(0, 0));

        final Cell cell11 = board.getCell1(1, 1);
        final EList<Cell> col = board.getCol(1);
        assertEquals(2, col.size());
        assertSame(cell01, col.get(0));
        assertSame(cell11, col.get(1));
        col.set(0, board.getCell1(0, 0));
        assertSame(cell01, board.getCell1(0, 1));

        assertEquals(2, board.getNumGems());
        assertEquals(2, board.getNumGems());
    }

    @Test
    @DisplayName("03_board_cell_access-02")
    void tc03_board_cell_access_02() {
        final GameBoard board = newBoard();

        final Cell cell00 = board.getCell1(0, 0);
        final Cell cell01 = board.getCell1(0, 1);
        final Cell cell02 = board.getCell1(0, 2);
        assertSame(cell01, board.getCell1(0, 1));
        assertEquals(0, cell01.getPosition().getRow());
        assertEquals(1, cell01.getPosition().getCol());
        assertSame(cell01, board.getCell1(0, 1));

        assertSame(cell01, board.getCell2(TestFixtures.position(0, 1)));
        assertSame(cell01, board.getCell1(0, 1));

        final EntityCell entityCell = board.getEntityCell2(0, 1);
        assertTrue(entityCell.getEntity() instanceof Gem);

        assertNull(board.getEntityCell1(TestFixtures.position(0, 2)));

        final EList<Cell> row = board.getRow(0);
        assertEquals(3, row.size());
        assertSame(cell00, row.get(0));
        assertSame(cell01, row.get(1));
        assertSame(cell02, row.get(2));
        row.set(0, board.getCell1(1, 0));
        assertSame(cell00, board.getCell1(0, 0));

        final Cell cell11 = board.getCell1(1, 1);
        final EList<Cell> col = board.getCol(1);
        assertEquals(2, col.size());
        assertSame(cell01, col.get(0));
        assertSame(cell11, col.get(1));
        col.set(0, board.getCell1(0, 0));
        assertSame(cell01, board.getCell1(0, 1));

        assertEquals(2, board.getNumGems());
        assertEquals(2, board.getNumGems());
    }
}
