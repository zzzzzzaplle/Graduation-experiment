package edu.pa21;

public final class InertiaFixtures {

    private static final Pa21Factory F = Pa21Factory.eINSTANCE;

    private InertiaFixtures() {
    }

    public static Position pos(final int row, final int col) {
        final Position p = F.createPosition();
        p.setRow(row);
        p.setCol(col);
        return p;
    }

    public static void assertPos(final Position p, final int row, final int col) {
        org.junit.jupiter.api.Assertions.assertNotNull(p);
        org.junit.jupiter.api.Assertions.assertEquals(row, p.getRow());
        org.junit.jupiter.api.Assertions.assertEquals(col, p.getCol());
    }

    private static EntityCell emptyEntityCell(final Position p) {
        final EntityCell ec = F.createEntityCell();
        ec.setPosition(p);
        return ec;
    }

    public static GameState stateFrom(final int lives, final String... rows) {
        final int numRows = rows.length;
        final int numCols = rows[0].length();
        final GameBoard board = F.createGameBoard();
        board.setNumRows(numRows);
        board.setNumCols(numCols);

        final Cell[][] grid = new Cell[numRows][numCols];
        Player player = null;
        int gemCount = 0;

        for (int r = 0; r < numRows; r++) {
            for (int c = 0; c < numCols; c++) {
                final Position p = pos(r, c);
                final char ch = rows[r].charAt(c);
                switch (ch) {
                case 'W': {
                    final Wall w = F.createWall();
                    w.setPosition(p);
                    grid[r][c] = w;
                    break;
                }
                case 'G': {
                    final EntityCell ec = emptyEntityCell(p);
                    ec.setEntity(F.createGem());
                    grid[r][c] = ec;
                    gemCount++;
                    break;
                }
                case 'M': {
                    final EntityCell ec = emptyEntityCell(p);
                    ec.setEntity(F.createMine());
                    grid[r][c] = ec;
                    break;
                }
                case 'L': {
                    final EntityCell ec = emptyEntityCell(p);
                    ec.setEntity(F.createExtraLife());
                    grid[r][c] = ec;
                    break;
                }
                case 'P': {
                    final EntityCell ec = emptyEntityCell(p);
                    player = F.createPlayer();
                    ec.setEntity(player);
                    grid[r][c] = ec;
                    break;
                }
                case 'S': {
                    final StopCell sc = F.createStopCell();
                    sc.setPosition(p);
                    grid[r][c] = sc;
                    break;
                }
                case 'p': {
                    final StopCell sc = F.createStopCell();
                    sc.setPosition(p);
                    player = F.createPlayer();
                    sc.setEntity(player);
                    grid[r][c] = sc;
                    break;
                }
                default: {
                    grid[r][c] = emptyEntityCell(p);
                    break;
                }
                }
            }
        }

        board.setBoard(grid);
        board.setPlayer(player);

        final GameState state = F.createGameState();
        state.setGameBoard(board);
        state.setMoveStack(F.createMoveStack());
        state.setNumLives(lives);
        state.setInitialNumOfGems(gemCount);
        return state;
    }

    public static GameController controllerFor(final GameState state) {
        final GameController controller = F.createGameController();
        controller.setGameState(state);
        return controller;
    }

    public static EntityCell entityCellAt(final GameState state, final int r, final int c) {
        return (EntityCell) state.getGameBoard().getCell1(r, c);
    }
}
