package edu.pa21;

final class Fixtures {
  private static final Pa21Factory F = Pa21Factory.eINSTANCE;

  private Fixtures() {
  }

  static Position pos(final int row, final int col) {
    final Position p = F.createPosition();
    p.setRow(row);
    p.setCol(col);
    return p;
  }

  static PositionOffset offset(final int dRow, final int dCol) {
    final PositionOffset o = F.createPositionOffset();
    o.setDRow(dRow);
    o.setDCol(dCol);
    return o;
  }

  static GameBoard emptyBoard(final int rows, final int cols) {
    final GameBoard board = F.createGameBoard();
    board.setNumRows(rows);
    board.setNumCols(cols);
    final Cell[][] grid = new Cell[rows][cols];
    for (int r = 0; r < rows; r++) {
      for (int c = 0; c < cols; c++) {
        final EntityCell cell = F.createEntityCell();
        cell.setPosition(pos(r, c));
        grid[r][c] = cell;
      }
    }
    board.setBoard(grid);
    return board;
  }

  static EntityCell cell(final GameBoard board, final int row, final int col) {
    return (EntityCell) board.getBoard()[row][col];
  }

  static Player placePlayer(final GameBoard board, final int row, final int col) {
    final Player player = F.createPlayer();
    final StopCell stopCell = F.createStopCell();
    stopCell.setPosition(pos(row, col));
    stopCell.setEntity(player);
    board.getBoard()[row][col] = stopCell;
    board.setPlayer(player);
    return player;
  }

  static void placeGem(final GameBoard board, final int row, final int col) {
    final Gem gem = F.createGem();
    cell(board, row, col).setEntity(gem);
  }

  static void placeExtraLife(final GameBoard board, final int row, final int col) {
    final ExtraLife extraLife = F.createExtraLife();
    cell(board, row, col).setEntity(extraLife);
  }

  static void placeMine(final GameBoard board, final int row, final int col) {
    final Mine mine = F.createMine();
    cell(board, row, col).setEntity(mine);
  }

  static void placeWall(final GameBoard board, final int row, final int col) {
    final Wall wall = F.createWall();
    wall.setPosition(pos(row, col));
    board.getBoard()[row][col] = wall;
  }

  static GameState stateWith(final GameBoard board) {
    final GameState state = F.createGameState();
    state.setGameBoard(board);
    state.setMoveStack(F.createMoveStack());
    return state;
  }

  static GameController controllerWith(final GameState state) {
    final GameController controller = F.createGameController();
    controller.setGameState(state);
    return controller;
  }

  static GameBoardController boardControllerWith(final GameBoard board) {
    final GameBoardController controller = F.createGameBoardController();
    controller.setGameBoard(board);
    return controller;
  }

  static Alive aliveMove() {
    final Alive alive = F.createAlive();
    alive.setOrigPosition(pos(0, 0));
    alive.setNewPosition(pos(0, 1));
    return alive;
  }
}
