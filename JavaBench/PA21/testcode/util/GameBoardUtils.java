package edu.pa21.util;

import edu.pa21.*;

import java.util.function.Function;

public class GameBoardUtils {

    public static final int UNLIMITED_LIVES = -1;

    public static Cell[][] createEmptyCellArray(int rows, int cols) {
        return new Cell[rows][cols];
    }

    public static Cell[][] createEmptyCellArray(int rows, int cols, Function<Position, Cell> creator) {
        final Cell[][] cells = new Cell[rows][cols];
        for (int r = 0; r < rows; ++r) {
            for (int c = 0; c < cols; ++c) {
                cells[r][c] = creator.apply(createPosition(r, c));
            }
        }

        return cells;
    }

    public static GameBoard createGameBoard(int rows, int cols, Function<Position, Cell> creator) {
        GameBoard gameBoard = Pa21Factory.eINSTANCE.createGameBoard();
        gameBoard.setNumRows(rows);
        gameBoard.setNumCols(cols);
        Cell[][] board = createEmptyCellArray(rows, cols, creator);
        gameBoard.setBoard(board);

        // Find and set the player reference
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell cell = board[r][c];
                if (cell instanceof EntityCell) {
                    Entity entity = ((EntityCell) cell).getEntity();
                    if (entity instanceof Player) {
                        gameBoard.setPlayer((Player) entity);
                        break;
                    }
                } else if (cell instanceof StopCell) {
                    Entity entity = ((StopCell) cell).getEntity();
                    if (entity instanceof Player) {
                        gameBoard.setPlayer((Player) entity);
                        break;
                    }
                }
            }
            if (gameBoard.getPlayer() != null) {
                break;
            }
        }

        return gameBoard;
    }

    public static Position createPosition(int row, int col) {
        Position position = Pa21Factory.eINSTANCE.createPosition();
        position.setRow(row);
        position.setCol(col);
        return position;
    }
}
