package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.eclipse.emf.common.util.EList;

abstract class AbstractScenarioTest {

    static final class Fixture {
        final GameBoard board;
        final GameState state;
        final int initialGems;
        final Position startPosition;

        Fixture(final GameBoard board, final GameState state, final int initialGems, final Position startPosition) {
            this.board = board;
            this.state = state;
            this.initialGems = initialGems;
            this.startPosition = startPosition;
        }
    }

    static Fixture buildState(final String[] rows, final int lives) {
        final Pa21Factory factory = Pa21Factory.eINSTANCE;
        final int numRows = rows.length;
        final int numCols = rows[0].length();
        final GameBoard board = factory.createGameBoard();
        board.setNumRows(numRows);
        board.setNumCols(numCols);
        final Cell[][] grid = new Cell[numRows][numCols];
        Player player = null;
        Position start = null;
        int gemCount = 0;

        for (int r = 0; r < numRows; r++) {
            for (int c = 0; c < numCols; c++) {
                final char ch = rows[r].charAt(c);
                final Position pos = factory.createPosition();
                pos.setRow(r);
                pos.setCol(c);
                final Cell cell;
                switch (ch) {
                    case 'W': {
                        final Wall wall = factory.createWall();
                        wall.setPosition(pos);
                        cell = wall;
                        break;
                    }
                    case 'S': {
                        final StopCell stop = factory.createStopCell();
                        stop.setPosition(pos);
                        cell = stop;
                        break;
                    }
                    case 'P': {
                        final StopCell stop = factory.createStopCell();
                        stop.setPosition(pos);
                        final Player p = factory.createPlayer();
                        stop.setEntity(p);
                        player = p;
                        start = pos;
                        cell = stop;
                        break;
                    }
                    case 'G': {
                        final EntityCell ec = factory.createEntityCell();
                        ec.setPosition(pos);
                        ec.setEntity(factory.createGem());
                        gemCount++;
                        cell = ec;
                        break;
                    }
                    case 'L': {
                        final EntityCell ec = factory.createEntityCell();
                        ec.setPosition(pos);
                        ec.setEntity(factory.createExtraLife());
                        cell = ec;
                        break;
                    }
                    case 'M': {
                        final EntityCell ec = factory.createEntityCell();
                        ec.setPosition(pos);
                        ec.setEntity(factory.createMine());
                        cell = ec;
                        break;
                    }
                    case '.': {
                        final EntityCell ec = factory.createEntityCell();
                        ec.setPosition(pos);
                        cell = ec;
                        break;
                    }
                    default:
                        throw new IllegalArgumentException("Unsupported board character: " + ch);
                }
                grid[r][c] = cell;
            }
        }

        board.setBoard(grid);
        board.setPlayer(player);

        final GameState state = factory.createGameState();
        state.setGameBoard(board);
        state.setMoveStack(factory.createMoveStack());
        state.setInitialNumOfGems(gemCount);
        state.setNumLives(lives);
        return new Fixture(board, state, gemCount, start);
    }

    static GameController controllerFor(final GameState state) {
        final GameController controller = Pa21Factory.eINSTANCE.createGameController();
        controller.setGameState(state);
        return controller;
    }

    static Entity entityAt(final GameBoard board, final int row, final int col) {
        final Cell cell = board.getBoard()[row][col];
        if (cell instanceof EntityCell) {
            return ((EntityCell) cell).getEntity();
        }
        return null;
    }

    static Position position(final int row, final int col) {
        final Position pos = Pa21Factory.eINSTANCE.createPosition();
        pos.setRow(row);
        pos.setCol(col);
        return pos;
    }

    static void assertPosition(final int expectedRow, final int expectedCol, final Position actual) {
        assertNotNull(actual, "Position must not be null");
        assertEquals(expectedRow, actual.getRow(), "row");
        assertEquals(expectedCol, actual.getCol(), "col");
    }

    static void assertPositions(final int[][] expected, final EList<Position> actual) {
        assertNotNull(actual);
        assertEquals(expected.length, actual.size(), "collected position count");
        for (int i = 0; i < expected.length; i++) {
            assertPosition(expected[i][0], expected[i][1], actual.get(i));
        }
    }
}
