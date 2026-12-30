package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

final class Pa21TestSupport
{
  private static final Pa21Factory F = Pa21Factory.eINSTANCE;

  private Pa21TestSupport()
  {
  }

  static Position position(final int row, final int col)
  {
    Position p = F.createPosition();
    p.setRow(row);
    p.setCol(col);
    return p;
  }

  static void assertPosition(final int row, final int col, final Position p)
  {
    assertNotNull(p, "position must not be null");
    assertEquals(row, p.getRow(), "row");
    assertEquals(col, p.getCol(), "col");
  }

  static GameBoard board(final String... rows)
  {
    int numRows = rows.length;
    int numCols = rows[0].length();
    GameBoard gameBoard = F.createGameBoard();
    gameBoard.setNumRows(numRows);
    gameBoard.setNumCols(numCols);
    Cell[][] cells = new Cell[numRows][numCols];
    Player player = null;
    for (int r = 0; r < numRows; r++)
    {
      String line = rows[r];
      for (int c = 0; c < numCols; c++)
      {
        char ch = line.charAt(c);
        Position pos = position(r, c);
        Cell cell;
        switch (ch)
        {
          case 'W':
            Wall wall = F.createWall();
            wall.setPosition(pos);
            cell = wall;
            break;
          case 'S':
            StopCell emptyStop = F.createStopCell();
            emptyStop.setPosition(pos);
            cell = emptyStop;
            break;
          case 'P':
            StopCell playerStop = F.createStopCell();
            playerStop.setPosition(pos);
            Player pl = F.createPlayer();
            playerStop.setEntity(pl);
            player = pl;
            cell = playerStop;
            break;
          case 'G':
            EntityCell gemCell = F.createEntityCell();
            gemCell.setPosition(pos);
            gemCell.setEntity(F.createGem());
            cell = gemCell;
            break;
          case 'M':
            EntityCell mineCell = F.createEntityCell();
            mineCell.setPosition(pos);
            mineCell.setEntity(F.createMine());
            cell = mineCell;
            break;
          case 'L':
            EntityCell lifeCell = F.createEntityCell();
            lifeCell.setPosition(pos);
            lifeCell.setEntity(F.createExtraLife());
            cell = lifeCell;
            break;
          default:
            EntityCell emptyCell = F.createEntityCell();
            emptyCell.setPosition(pos);
            cell = emptyCell;
            break;
        }
        cells[r][c] = cell;
      }
    }
    gameBoard.setBoard(cells);
    if (player != null)
    {
      gameBoard.setPlayer(player);
    }
    return gameBoard;
  }

  static GameState state(final GameBoard gameBoard, final int numLives, final int initialNumOfGems)
  {
    GameState state = F.createGameState();
    state.setGameBoard(gameBoard);
    state.setMoveStack(F.createMoveStack());
    state.setNumLives(numLives);
    state.setInitialNumOfGems(initialNumOfGems);
    return state;
  }

  static GameBoardController boardController(final GameBoard gameBoard)
  {
    GameBoardController controller = F.createGameBoardController();
    controller.setGameBoard(gameBoard);
    return controller;
  }

  static GameController controller(final GameState state)
  {
    GameController controller = F.createGameController();
    controller.setGameState(state);
    return controller;
  }

  static boolean cellHolds(final GameBoard gameBoard, final int row, final int col, final Class<?> entityType)
  {
    Cell cell = gameBoard.getBoard()[row][col];
    if (!(cell instanceof EntityCell))
    {
      return false;
    }
    Entity entity = ((EntityCell) cell).getEntity();
    return entityType.isInstance(entity);
  }
}
