package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GameControllerTest {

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

    private GameState state(GameBoard board, int lives, int initialGems) {
        GameState s = Pa21Factory.eINSTANCE.createGameState();
        s.setGameBoard(board);
        s.setMoveStack(Pa21Factory.eINSTANCE.createMoveStack());
        s.setNumLives(lives);
        s.setInitialNumOfGems(initialGems);
        return s;
    }

    private GameController controller(GameState state) {
        GameController c = Pa21Factory.eINSTANCE.createGameController();
        c.setGameState(state);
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
    void processMoveInvalidDoesNotChangeCountersOrStack() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        Cell[][] cells = new Cell[1][2];
        cells[0][0] = stopCell(0, 0, player);
        cells[0][1] = wall(0, 1);
        GameState s = state(board(1, 2, cells, player), 3, 0);
        GameController c = controller(s);

        MoveResult result = c.processMove(Direction.RIGHT);

        assertInstanceOf(Invalid.class, result);
        assertEquals(0, s.getNumMoves());
        assertEquals(0, s.getNumDeaths());
        assertEquals(3, s.getNumLives());
        assertTrue(s.getMoveStack().isEmpty());
        assertEquals(0, s.getMoveStack().getPopCount());
    }

    @Test
    void processMoveAliveIncrementsMovesCollectsItemsAndPushesMove() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        Cell[][] cells = new Cell[1][4];
        cells[0][0] = stopCell(0, 0, player);
        cells[0][1] = cellWith(0, 1, Pa21Factory.eINSTANCE.createGem());
        cells[0][2] = cellWith(0, 2, Pa21Factory.eINSTANCE.createExtraLife());
        cells[0][3] = emptyCell(0, 3);
        GameState s = state(board(1, 4, cells, player), 3, 1);
        GameController c = controller(s);

        Alive result = assertInstanceOf(Alive.class, c.processMove(Direction.RIGHT));

        assertEquals(1, s.getNumMoves());
        assertEquals(0, s.getNumDeaths());
        assertEquals(4, s.getNumLives());
        assertEquals(3, result.getNewPosition().getCol());
        assertEquals(1, result.getCollectedGems().size());
        assertEquals(1, result.getCollectedExtraLives().size());
        assertNull(entityAt(cells, 0, 1));
        assertNull(entityAt(cells, 0, 2));
        assertSame(player, entityAt(cells, 0, 3));
        assertFalse(s.getMoveStack().isEmpty());
        assertSame(result, s.getMoveStack().peek());
        assertEquals(0, s.getMoveStack().getPopCount());
    }

    @Test
    void processMoveAliveInUnlimitedModeKeepsLivesNegative() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        Cell[][] cells = new Cell[1][3];
        cells[0][0] = stopCell(0, 0, player);
        cells[0][1] = cellWith(0, 1, Pa21Factory.eINSTANCE.createExtraLife());
        cells[0][2] = emptyCell(0, 2);
        GameState s = state(board(1, 3, cells, player), -1, 0);
        GameController c = controller(s);

        Alive result = assertInstanceOf(Alive.class, c.processMove(Direction.RIGHT));

        assertEquals(-1, s.getNumLives());
        assertTrue(s.hasUnlimitedLives());
        assertEquals(1, s.getNumMoves());
        assertEquals(1, result.getCollectedExtraLives().size());
        assertFalse(s.getMoveStack().isEmpty());
    }

    @Test
    void processMoveDeadIncrementsMovesAndDeathsAndDecrementsLivesWithoutPushing() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        Cell[][] cells = new Cell[1][4];
        cells[0][0] = stopCell(0, 0, player);
        cells[0][1] = cellWith(0, 1, Pa21Factory.eINSTANCE.createGem());
        cells[0][2] = cellWith(0, 2, Pa21Factory.eINSTANCE.createMine());
        cells[0][3] = emptyCell(0, 3);
        GameState s = state(board(1, 4, cells, player), 3, 1);
        GameController c = controller(s);

        MoveResult result = assertInstanceOf(Dead.class, c.processMove(Direction.RIGHT));

        assertEquals(1, s.getNumMoves());
        assertEquals(1, s.getNumDeaths());
        assertEquals(2, s.getNumLives());
        assertTrue(s.getMoveStack().isEmpty());
        assertEquals(0, s.getMoveStack().getPopCount());
        assertEquals(0, result.getNewPosition().getCol());
        assertSame(player, entityAt(cells, 0, 0));
        assertInstanceOf(Gem.class, entityAt(cells, 0, 1));
        assertInstanceOf(Mine.class, entityAt(cells, 0, 2));
        assertEquals(1, s.getNumGems());
    }

    @Test
    void processMoveDeadInUnlimitedModeKeepsLivesUnchanged() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        Cell[][] cells = new Cell[1][2];
        cells[0][0] = stopCell(0, 0, player);
        cells[0][1] = cellWith(0, 1, Pa21Factory.eINSTANCE.createMine());
        GameState s = state(board(1, 2, cells, player), -1, 0);
        GameController c = controller(s);

        assertInstanceOf(Dead.class, c.processMove(Direction.RIGHT));

        assertEquals(-1, s.getNumLives());
        assertTrue(s.hasUnlimitedLives());
        assertEquals(1, s.getNumMoves());
        assertEquals(1, s.getNumDeaths());
        assertTrue(s.getMoveStack().isEmpty());
    }

    @Test
    void processUndoReturnsFalseWhenStackEmptyAndChangesNothing() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        Cell[][] cells = new Cell[1][2];
        cells[0][0] = stopCell(0, 0, player);
        cells[0][1] = emptyCell(0, 1);
        GameState s = state(board(1, 2, cells, player), 3, 0);
        s.setNumMoves(2);
        GameController c = controller(s);

        boolean undone = c.processUndo();

        assertFalse(undone);
        assertEquals(3, s.getNumLives());
        assertEquals(2, s.getNumMoves());
        assertEquals(0, s.getNumDeaths());
        assertEquals(0, s.getMoveStack().getPopCount());
        assertSame(player, entityAt(cells, 0, 0));
    }

    @Test
    void processUndoRestoresBoardItemsReversesLivesAndKeepsMoves() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        Cell[][] cells = new Cell[1][4];
        cells[0][0] = stopCell(0, 0, player);
        cells[0][1] = cellWith(0, 1, Pa21Factory.eINSTANCE.createGem());
        cells[0][2] = cellWith(0, 2, Pa21Factory.eINSTANCE.createExtraLife());
        cells[0][3] = emptyCell(0, 3);
        GameState s = state(board(1, 4, cells, player), 3, 1);
        GameController c = controller(s);

        assertInstanceOf(Alive.class, c.processMove(Direction.RIGHT));
        assertEquals(4, s.getNumLives());
        assertEquals(1, s.getNumMoves());
        assertEquals(0, s.getNumGems());

        boolean undone = c.processUndo();

        assertTrue(undone);
        assertEquals(3, s.getNumLives());
        assertEquals(1, s.getNumMoves());
        assertEquals(0, s.getNumDeaths());
        assertEquals(1, s.getMoveStack().getPopCount());
        assertTrue(s.getMoveStack().isEmpty());
        assertSame(player, entityAt(cells, 0, 0));
        assertInstanceOf(Gem.class, entityAt(cells, 0, 1));
        assertInstanceOf(ExtraLife.class, entityAt(cells, 0, 2));
        assertNull(entityAt(cells, 0, 3));
        assertEquals(1, s.getNumGems());
        assertFalse(c.processUndo());
    }

    @Test
    void processUndoRestoresGemAtPreviousFinalPosition() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        Cell[][] cells = new Cell[1][3];
        cells[0][0] = stopCell(0, 0, player);
        cells[0][1] = emptyCell(0, 1);
        cells[0][2] = cellWith(0, 2, Pa21Factory.eINSTANCE.createGem());
        GameState s = state(board(1, 3, cells, player), 3, 1);
        GameController c = controller(s);

        assertInstanceOf(Alive.class, c.processMove(Direction.RIGHT));
        assertEquals(0, s.getNumGems());
        assertSame(player, entityAt(cells, 0, 2));

        assertTrue(c.processUndo());

        assertSame(player, entityAt(cells, 0, 0));
        assertNull(entityAt(cells, 0, 1));
        assertInstanceOf(Gem.class, entityAt(cells, 0, 2));
        assertEquals(1, s.getNumGems());
        assertEquals(1, s.getMoveStack().getPopCount());
    }

    @Test
    void processUndoWithUnlimitedLivesRestoresItemsWithoutChangingLives() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        Cell[][] cells = new Cell[1][3];
        cells[0][0] = stopCell(0, 0, player);
        cells[0][1] = cellWith(0, 1, Pa21Factory.eINSTANCE.createExtraLife());
        cells[0][2] = emptyCell(0, 2);
        GameState s = state(board(1, 3, cells, player), -1, 0);
        GameController c = controller(s);

        assertInstanceOf(Alive.class, c.processMove(Direction.RIGHT));
        assertEquals(-1, s.getNumLives());

        assertTrue(c.processUndo());

        assertEquals(-1, s.getNumLives());
        assertSame(player, entityAt(cells, 0, 0));
        assertInstanceOf(ExtraLife.class, entityAt(cells, 0, 1));
        assertNull(entityAt(cells, 0, 2));
    }

    @Test
    void processUndoAfterDeadMoveReturnsFalse() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        Cell[][] cells = new Cell[1][2];
        cells[0][0] = stopCell(0, 0, player);
        cells[0][1] = cellWith(0, 1, Pa21Factory.eINSTANCE.createMine());
        GameState s = state(board(1, 2, cells, player), 3, 0);
        GameController c = controller(s);

        assertInstanceOf(Dead.class, c.processMove(Direction.RIGHT));
        boolean undone = c.processUndo();

        assertFalse(undone);
        assertEquals(2, s.getNumLives());
        assertEquals(1, s.getNumMoves());
        assertEquals(1, s.getNumDeaths());
        assertEquals(0, s.getMoveStack().getPopCount());
        assertSame(player, entityAt(cells, 0, 0));
    }
}
