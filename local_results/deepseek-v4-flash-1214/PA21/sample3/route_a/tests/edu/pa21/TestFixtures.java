package edu.pa21;

import org.eclipse.emf.common.util.EList;

final class TestFixtures {
    private TestFixtures() {
    }

    static Position position(final int row, final int col) {
        final Position position = Pa21Factory.eINSTANCE.createPosition();
        position.setRow(row);
        position.setCol(col);
        return position;
    }

    static PositionOffset offset(final int dRow, final int dCol) {
        final PositionOffset offset = Pa21Factory.eINSTANCE.createPositionOffset();
        offset.setDRow(dRow);
        offset.setDCol(dCol);
        return offset;
    }

    static GameBoard board(final String... rows) {
        final int numRows = rows.length;
        final int numCols = rows[0].length();
        final GameBoard board = Pa21Factory.eINSTANCE.createGameBoard();
        board.setNumRows(numRows);
        board.setNumCols(numCols);
        final Cell[][] cells = new Cell[numRows][numCols];
        Player player = null;
        for (int r = 0; r < numRows; r++) {
            for (int c = 0; c < numCols; c++) {
                final Position position = position(r, c);
                final char ch = rows[r].charAt(c);
                switch (ch) {
                    case 'W': {
                        final Wall wall = Pa21Factory.eINSTANCE.createWall();
                        wall.setPosition(position);
                        cells[r][c] = wall;
                        break;
                    }
                    case 'S': {
                        final StopCell stopCell = Pa21Factory.eINSTANCE.createStopCell();
                        stopCell.setPosition(position);
                        cells[r][c] = stopCell;
                        break;
                    }
                    case 'P': {
                        final EntityCell cell = Pa21Factory.eINSTANCE.createEntityCell();
                        cell.setPosition(position);
                        player = Pa21Factory.eINSTANCE.createPlayer();
                        cell.setentity(player);
                        cells[r][c] = cell;
                        break;
                    }
                    case 'G': {
                        final EntityCell cell = Pa21Factory.eINSTANCE.createEntityCell();
                        cell.setPosition(position);
                        cell.setentity(Pa21Factory.eINSTANCE.createGem());
                        cells[r][c] = cell;
                        break;
                    }
                    case 'L': {
                        final EntityCell cell = Pa21Factory.eINSTANCE.createEntityCell();
                        cell.setPosition(position);
                        cell.setentity(Pa21Factory.eINSTANCE.createExtraLife());
                        cells[r][c] = cell;
                        break;
                    }
                    case 'M': {
                        final EntityCell cell = Pa21Factory.eINSTANCE.createEntityCell();
                        cell.setPosition(position);
                        cell.setentity(Pa21Factory.eINSTANCE.createMine());
                        cells[r][c] = cell;
                        break;
                    }
                    default: {
                        final EntityCell cell = Pa21Factory.eINSTANCE.createEntityCell();
                        cell.setPosition(position);
                        cells[r][c] = cell;
                        break;
                    }
                }
            }
        }
        board.setBoard(cells);
        if (player != null) {
            board.setPlayer(player);
        }
        return board;
    }

    static Entity entityAt(final GameBoard board, final int row, final int col) {
        final EntityCell cell = board.getEntityCell2(row, col);
        return cell == null ? null : cell.getEntity();
    }

    static boolean sameCoords(final Position position, final int row, final int col) {
        return position != null && position.getRow() == row && position.getCol() == col;
    }

    static boolean containsCoords(final EList<Position> positions, final int row, final int col) {
        for (final Position position : positions) {
            if (sameCoords(position, row, col)) {
                return true;
            }
        }
        return false;
    }
}
