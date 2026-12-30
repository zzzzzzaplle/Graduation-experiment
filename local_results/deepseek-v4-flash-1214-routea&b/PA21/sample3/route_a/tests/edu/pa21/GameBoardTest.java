package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameBoardTest {

    private GameBoard board;
    private Cell[][] cells;

    private Position deducePosition(int row, int col) {
        Position p = Pa21Factory.eINSTANCE.createPosition();
        p.setRow(row);
        p.setCol(col);
        return p;
    }

    private EntityCell entityCell(int row, int col, Entity entity) {
        EntityCell c = Pa21Factory.eINSTANCE.createEntityCell();
        c.setPosition(deducePosition(row, col));
        if (entity != null) {
            c.setEntity(entity);
        }
        return c;
    }

    private Wall wall(int row, int col) {
        Wall w = Pa21Factory.eINSTANCE.createWall();
        w.setPosition(deducePosition(row, col));
        return w;
    }

    @BeforeEach
    void setUp() {
        board = Pa21Factory.eINSTANCE.createGameBoard();
        board.setNumRows(2);
        board.setNumCols(3);
        cells = new Cell[2][3];
        cells[0][0] = entityCell(0, 0, null);
        cells[0][1] = entityCell(0, 1, Pa21Factory.eINSTANCE.createGem());
        cells[0][2] = wall(0, 2);
        cells[1][0] = entityCell(1, 0, Pa21Factory.eINSTANCE.createMine());
        cells[1][1] = entityCell(1, 1, Pa21Factory.eINSTANCE.createExtraLife());
        cells[1][2] = entityCell(1, 2, Pa21Factory.eINSTANCE.createGem());
        board.setBoard(cells);
    }

    @Test
    void getRowReturnsCellsInColumnOrder() {
        EList<Cell> row = board.getRow(0);
        assertEquals(3, row.size());
        assertSame(cells[0][0], row.get(0));
        assertSame(cells[0][1], row.get(1));
        assertSame(cells[0][2], row.get(2));
    }

    @Test
    void getRowSecondRowReturnsCellsInColumnOrder() {
        EList<Cell> row = board.getRow(1);
        assertEquals(3, row.size());
        assertSame(cells[1][0], row.get(0));
        assertSame(cells[1][1], row.get(1));
        assertSame(cells[1][2], row.get(2));
    }

    @Test
    void getColReturnsCellsInRowOrder() {
        EList<Cell> col = board.getCol(1);
        assertEquals(2, col.size());
        assertSame(cells[0][1], col.get(0));
        assertSame(cells[1][1], col.get(1));
    }

    @Test
    void getColFirstColumnReturnsCellsInRowOrder() {
        EList<Cell> col = board.getCol(0);
        assertEquals(2, col.size());
        assertSame(cells[0][0], col.get(0));
        assertSame(cells[1][0], col.get(1));
    }

    @Test
    void getCell1ReturnsCellAtCoordinates() {
        assertSame(cells[0][1], board.getCell1(0, 1));
        assertSame(cells[1][2], board.getCell1(1, 2));
    }

    @Test
    void getCell2ReturnsCellAtPosition() {
        Position p = deducePosition(1, 1);
        assertSame(cells[1][1], board.getCell2(p));
    }

    @Test
    void getEntityCell2ReturnsNullForWall() {
        assertNull(board.getEntityCell2(0, 2));
    }

    @Test
    void getEntityCell2ReturnsEntityCell() {
        assertSame(cells[0][1], board.getEntityCell2(0, 1));
        assertSame(cells[1][2], board.getEntityCell2(1, 2));
    }

    @Test
    void getEntityCell1ReturnsNullForWall() {
        Position p = deducePosition(0, 2);
        assertNull(board.getEntityCell1(p));
    }

    @Test
    void getEntityCell1ReturnsEntityCellAtPosition() {
        Position p = deducePosition(1, 0);
        assertSame(cells[1][0], board.getEntityCell1(p));
    }

    @Test
    void getNumGemsCountsGemEntitiesOnly() {
        assertEquals(2, board.getNumGems());
    }

    @Test
    void getNumGemsReturnsZeroWhenNoGems() {
        GameBoard empty = Pa21Factory.eINSTANCE.createGameBoard();
        empty.setNumRows(1);
        empty.setNumCols(2);
        Cell[][] c = new Cell[1][2];
        c[0][0] = entityCell(0, 0, Pa21Factory.eINSTANCE.createMine());
        c[0][1] = entityCell(0, 1, null);
        empty.setBoard(c);
        assertEquals(0, empty.getNumGems());
    }
}
