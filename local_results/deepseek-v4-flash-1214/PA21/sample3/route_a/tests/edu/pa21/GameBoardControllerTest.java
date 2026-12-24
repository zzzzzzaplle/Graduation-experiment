package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class GameBoardControllerTest {

    private Position position(int row, int col) {
        Position p = Pa21Factory.eINSTANCE.createPosition();
        p.setRow(row);
        p.setCol(col);
        return p;
    }

    private EntityCell emptyCell(int row, int col) {
        EntityCell c = Pa21Factory.eINSTANCE.createEntityCell();
        c.setPosition(position(row, col));
        return c;
    }

    private EntityCell cellWith(int row, int col, Entity entity) {
        EntityCell c = emptyCell(row, col);
        c.setEntity(entity);
        return c;
    }

    private StopCell stopCell(int row, int col, Player player) {
        StopCell c = Pa21Factory.eINSTANCE.createStopCell();
        c.setPosition(position(row, col));
        if (player != null) {
            c.setEntity(player);
        }
        return c;
    }

    private Wall wall(int row, int col) {
        Wall w = Pa21Factory.eINSTANCE.createWall();
        w.setPosition(position(row, col));
        return w;
    }

    private GameBoard board(int rows, int cols, Cell[][] cells, Player player) {
        GameBoard b = Pa21Factory.eINSTANCE.createGameBoard();
        b.setNumRows(rows);
        b.setNumCols(cols);
        b.setBoard(cells);
        b.setPlayer(player);
        return b;
    }

    private GameBoardController controller(GameBoard board) {
        GameBoardController c = Pa21Factory.eINSTANCE.createGameBoardController();
        c.setGameBoard(board);
        return c;
    }

    private Entity entityAt(Cell[][] cells, int row, int col) {
        Cell cell = cells[row][col];
        if (cell instanceof EntityCell) {
            return ((EntityCell) cell).getEntity();
        }
        return null;
    }

    @Test
    void makeMoveInvalidWhenBlockedByWall() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        Cell[][] cells = new Cell[1][3];
        cells[0][0] = stopCell(0, 0, player);
        cells[0][1] = cellWith(0, 1, Pa21Factory.eINSTANCE.createGem());
        cells[0][2] = wall(0, 2);
        GameBoard b = board(1, 3, cells, player);
        GameBoardController c = controller(b);

        MoveResult result = c.makeMove(Direction.RIGHT);

        assertInstanceOf(Invalid.class, result);
        assertEquals(0, result.getNewPosition().getRow());
        assertEquals(0, result.getNewPosition().getCol());
        assertSame(player, entityAt(cells, 0, 0));
        assertInstanceOf(Gem.class, entityAt(cells, 0, 1));
        assertEquals(1, b.getNumGems());
    }

    @Test
    void makeMoveInvalidAtBoardBoundary() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        Cell[][] cells = new Cell[1][1];
        cells[0][0] = stopCell(0, 0, player);
        GameBoard b = board(1, 1, cells, player);
        GameBoardController c = controller(b);

        MoveResult result = c.makeMove(Direction.UP);

        assertInstanceOf(Invalid.class, result);
        assertEquals(0, result.getNewPosition().getRow());
        assertEquals(0, result.getNewPosition().getCol());
        assertSame(player, entityAt(cells, 0, 0));
    }

    @Test
    void makeMoveAliveSlidesToBoardBoundary() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        Cell[][] cells = new Cell[1][4];
        cells[0][0] = stopCell(0, 0, player);
        cells[0][1] = emptyCell(0, 1);
        cells[0][2] = emptyCell(0, 2);
        cells[0][3] = emptyCell(0, 3);
        GameBoard b = board(1, 4, cells, player);
        GameBoardController c = controller(b);

        MoveResult result = c.makeMove(Direction.RIGHT);

        assertInstanceOf(Alive.class, result);
        assertEquals(0, result.getNewPosition().getRow());
        assertEquals(3, result.getNewPosition().getCol());
        Valid valid = assertInstanceOf(Valid.class, result);
        assertEquals(0, valid.getOrigPosition().getRow());
        assertEquals(0, valid.getOrigPosition().getCol());
        assertSame(player, entityAt(cells, 0, 3));
        assertNull(entityAt(cells, 0, 0));
        assertSame(cells[0][3], player.getOwner());
    }

    @Test
    void makeMoveAliveStopsImmediatelyBeforeWall() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        Cell[][] cells = new Cell[1][4];
        cells[0][0] = stopCell(0, 0, player);
        cells[0][1] = emptyCell(0, 1);
        cells[0][2] = emptyCell(0, 2);
        cells[0][3] = wall(0, 3);
        GameBoard b = board(1, 4, cells, player);
        GameBoardController c = controller(b);

        MoveResult result = c.makeMove(Direction.RIGHT);

        assertInstanceOf(Alive.class, result);
        assertEquals(2, result.getNewPosition().getCol());
        assertSame(player, entityAt(cells, 0, 2));
        assertNull(entityAt(cells, 0, 0));
    }

    @Test
    void makeMoveAliveStopsOnStopCell() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        Cell[][] cells = new Cell[1][4];
        cells[0][0] = stopCell(0, 0, player);
        cells[0][1] = emptyCell(0, 1);
        cells[0][2] = stopCell(0, 2, null);
        cells[0][3] = emptyCell(0, 3);
        GameBoard b = board(1, 4, cells, player);
        GameBoardController c = controller(b);

        MoveResult result = c.makeMove(Direction.RIGHT);

        assertInstanceOf(Alive.class, result);
        assertEquals(0, result.getNewPosition().getRow());
        assertEquals(2, result.getNewPosition().getCol());
        assertSame(player, entityAt(cells, 0, 2));
        assertNull(entityAt(cells, 0, 3));
    }

    @Test
    void makeMoveAliveCollectsGemsAndExtraLivesInOrder() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        Cell[][] cells = new Cell[1][5];
        cells[0][0] = stopCell(0, 0, player);
        cells[0][1] = cellWith(0, 1, Pa21Factory.eINSTANCE.createGem());
        cells[0][2] = cellWith(0, 2, Pa21Factory.eINSTANCE.createExtraLife());
        cells[0][3] = cellWith(0, 3, Pa21Factory.eINSTANCE.createGem());
        cells[0][4] = emptyCell(0, 4);
        GameBoard b = board(1, 5, cells, player);
        GameBoardController c = controller(b);

        Alive result = assertInstanceOf(Alive.class, c.makeMove(Direction.RIGHT));

        assertEquals(4, result.getNewPosition().getCol());
        List<Position> collectedGems = result.getCollectedGems();
        List<Position> collectedLives = result.getCollectedExtraLives();
        assertEquals(2, collectedGems.size());
        assertEquals(1, collectedGems.get(0).getCol());
        assertEquals(3, collectedGems.get(1).getCol());
        assertEquals(1, collectedLives.size());
        assertEquals(2, collectedLives.get(0).getCol());
        assertNull(entityAt(cells, 0, 1));
        assertNull(entityAt(cells, 0, 2));
        assertNull(entityAt(cells, 0, 3));
        assertSame(player, entityAt(cells, 0, 4));
        assertEquals(0, b.getNumGems());
    }

    @Test
    void makeMoveAliveCollectsItemOnFinalPosition() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        Cell[][] cells = new Cell[1][3];
        cells[0][0] = stopCell(0, 0, player);
        cells[0][1] = emptyCell(0, 1);
        cells[0][2] = cellWith(0, 2, Pa21Factory.eINSTANCE.createGem());
        GameBoard b = board(1, 3, cells, player);
        GameBoardController c = controller(b);

        Alive result = assertInstanceOf(Alive.class, c.makeMove(Direction.RIGHT));

        assertEquals(2, result.getNewPosition().getCol());
        assertEquals(1, result.getCollectedGems().size());
        assertEquals(2, result.getCollectedGems().get(0).getCol());
        assertSame(player, entityAt(cells, 0, 2));
        assertInstanceOf(Player.class, entityAt(cells, 0, 2));
        assertEquals(0, b.getNumGems());
    }

    @Test
    void makeMoveDeadWhenMineEncounteredLeavesBoardUnchanged() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        Cell[][] cells = new Cell[1][4];
        cells[0][0] = stopCell(0, 0, player);
        cells[0][1] = cellWith(0, 1, Pa21Factory.eINSTANCE.createGem());
        cells[0][2] = cellWith(0, 2, Pa21Factory.eINSTANCE.createMine());
        cells[0][3] = emptyCell(0, 3);
        GameBoard b = board(1, 4, cells, player);
        GameBoardController c = controller(b);

        Dead dead = assertInstanceOf(Dead.class, c.makeMove(Direction.RIGHT));

        assertEquals(0, dead.getNewPosition().getRow());
        assertEquals(0, dead.getNewPosition().getCol());
        assertEquals(0, dead.getMinePosition().getRow());
        assertEquals(2, dead.getMinePosition().getCol());
        assertEquals(0, dead.getOrigPosition().getRow());
        assertEquals(0, dead.getOrigPosition().getCol());
        assertSame(player, entityAt(cells, 0, 0));
        assertInstanceOf(Gem.class, entityAt(cells, 0, 1));
        assertInstanceOf(Mine.class, entityAt(cells, 0, 2));
        assertEquals(1, b.getNumGems());
    }

    @Test
    void makeMoveDeadWhenMineIsImmediatelyAdjacent() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        Cell[][] cells = new Cell[1][2];
        cells[0][0] = stopCell(0, 0, player);
        cells[0][1] = cellWith(0, 1, Pa21Factory.eINSTANCE.createMine());
        GameBoard b = board(1, 2, cells, player);
        GameBoardController c = controller(b);

        Dead dead = assertInstanceOf(Dead.class, c.makeMove(Direction.RIGHT));

        assertEquals(0, dead.getNewPosition().getCol());
        assertEquals(1, dead.getMinePosition().getCol());
        assertSame(player, entityAt(cells, 0, 0));
    }

    @Test
    void makeMoveSlidesUpAndDown() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        Cell[][] cells = new Cell[3][1];
        cells[0][0] = emptyCell(0, 0);
        cells[1][0] = stopCell(1, 0, player);
        cells[2][0] = emptyCell(2, 0);
        GameBoard b = board(3, 1, cells, player);
        GameBoardController c = controller(b);

        MoveResult down = assertInstanceOf(Alive.class, c.makeMove(Direction.DOWN));
        assertEquals(2, down.getNewPosition().getRow());
        assertSame(player, entityAt(cells, 2, 0));

        MoveResult up = assertInstanceOf(Alive.class, c.makeMove(Direction.UP));
        assertEquals(0, up.getNewPosition().getRow());
        assertSame(player, entityAt(cells, 0, 0));
    }

    @Test
    void undoMoveRestoresPlayerAndCollectedItems() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        Cell[][] cells = new Cell[1][5];
        cells[0][0] = stopCell(0, 0, player);
        cells[0][1] = cellWith(0, 1, Pa21Factory.eINSTANCE.createGem());
        cells[0][2] = cellWith(0, 2, Pa21Factory.eINSTANCE.createExtraLife());
        cells[0][3] = cellWith(0, 3, Pa21Factory.eINSTANCE.createGem());
        cells[0][4] = emptyCell(0, 4);
        GameBoard b = board(1, 5, cells, player);
        GameBoardController c = controller(b);

        MoveResult move = c.makeMove(Direction.RIGHT);
        assertInstanceOf(Alive.class, move);
        assertEquals(0, b.getNumGems());

        c.undoMove(move);

        assertSame(player, entityAt(cells, 0, 0));
        assertSame(cells[0][0], player.getOwner());
        assertInstanceOf(Gem.class, entityAt(cells, 0, 1));
        assertInstanceOf(ExtraLife.class, entityAt(cells, 0, 2));
        assertInstanceOf(Gem.class, entityAt(cells, 0, 3));
        assertNull(entityAt(cells, 0, 4));
        assertEquals(2, b.getNumGems());
    }

    @Test
    void undoMoveRestoresItemAtPreviousNewPosition() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        Cell[][] cells = new Cell[1][3];
        cells[0][0] = stopCell(0, 0, player);
        cells[0][1] = emptyCell(0, 1);
        cells[0][2] = cellWith(0, 2, Pa21Factory.eINSTANCE.createGem());
        GameBoard b = board(1, 3, cells, player);
        GameBoardController c = controller(b);

        MoveResult move = c.makeMove(Direction.RIGHT);
        assertInstanceOf(Alive.class, move);
        assertSame(player, entityAt(cells, 0, 2));
        assertEquals(0, b.getNumGems());

        c.undoMove(move);

        assertSame(player, entityAt(cells, 0, 0));
        assertNull(entityAt(cells, 0, 1));
        assertNotNull(entityAt(cells, 0, 2));
        assertInstanceOf(Gem.class, entityAt(cells, 0, 2));
        assertEquals(1, b.getNumGems());
    }
}
