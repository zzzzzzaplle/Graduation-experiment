package edu.pa21;

public final class TestSupport {
  public static final Pa21Factory F = Pa21Factory.eINSTANCE;

  private TestSupport() {
  }

  public static Position pos(int row, int col) {
    Position p = F.createPosition();
    p.setRow(row);
    p.setCol(col);
    return p;
  }

  public static Wall wall(int row, int col) {
    Wall w = F.createWall();
    w.setPosition(pos(row, col));
    return w;
  }

  public static EntityCell entityCell(int row, int col, Entity entity) {
    EntityCell cell = F.createEntityCell();
    cell.setPosition(pos(row, col));
    if (entity != null) {
      cell.setEntity(entity);
    }
    return cell;
  }

  public static StopCell stopCell(int row, int col, Entity entity) {
    StopCell cell = F.createStopCell();
    cell.setPosition(pos(row, col));
    if (entity != null) {
      cell.setEntity(entity);
    }
    return cell;
  }

  public static GameBoard board(int rows, int cols, Cell[][] cells) {
    GameBoard b = F.createGameBoard();
    b.setNumRows(rows);
    b.setNumCols(cols);
    b.setBoard(cells);
    return b;
  }

  public static GameBoard emptyBoard(int rows, int cols) {
    Cell[][] cells = new Cell[rows][cols];
    for (int r = 0; r < rows; r++) {
      for (int c = 0; c < cols; c++) {
        cells[r][c] = entityCell(r, c, null);
      }
    }
    return board(rows, cols, cells);
  }

  public static GameBoard grid(Cell[][] cells) {
    return board(cells.length, cells[0].length, cells);
  }

  public static Player playerAt(EntityCell cell) {
    Player p = F.createPlayer();
    cell.setEntity(p);
    return p;
  }

  public static GameState state(GameBoard board, int numLives) {
    GameState s = F.createGameState();
    s.setGameBoard(board);
    s.setMoveStack(F.createMoveStack());
    s.setNumLives(numLives);
    return s;
  }

  public static GameState state(GameBoard board, int numLives, int initialGems) {
    GameState s = state(board, numLives);
    s.setInitialNumOfGems(initialGems);
    return s;
  }

  public static GameController controller(GameState state) {
    GameController c = F.createGameController();
    c.setGameState(state);
    return c;
  }

  public static GameBoardController boardController(GameBoard board) {
    GameBoardController c = F.createGameBoardController();
    c.setGameBoard(board);
    return c;
  }

  public static Alive alive(Position orig, Position newPos) {
    Alive a = F.createAlive();
    a.setOrigPosition(orig);
    a.setNewPosition(newPos);
    return a;
  }
}
