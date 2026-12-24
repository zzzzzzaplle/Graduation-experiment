package edu.pa21;

final class TestFixtures
{
  private TestFixtures()
  {
  }

  static Position position(final int row, final int col)
  {
    final Position p = Pa21Factory.eINSTANCE.createPosition();
    p.setRow(row);
    p.setCol(col);
    return p;
  }

  static PositionOffset offset(final int dRow, final int dCol)
  {
    final PositionOffset o = Pa21Factory.eINSTANCE.createPositionOffset();
    o.setDRow(dRow);
    o.setDCol(dCol);
    return o;
  }

  static GameBoard boardFromRows(final String... rows)
  {
    final int numRows = rows.length;
    final int numCols = rows[0].length();
    final GameBoard gb = Pa21Factory.eINSTANCE.createGameBoard();
    gb.setNumRows(numRows);
    gb.setNumCols(numCols);

    final Cell[][] board = new Cell[numRows][numCols];
    Player player = null;
    for (int r = 0; r < numRows; r++)
    {
      for (int c = 0; c < numCols; c++)
      {
        final Position pos = position(r, c);
        final char ch = rows[r].charAt(c);
        Cell cell;
        switch (ch)
        {
          case 'W':
            final Wall wall = Pa21Factory.eINSTANCE.createWall();
            wall.setPosition(pos);
            cell = wall;
            break;
          case 'G':
            final EntityCell gemCell = Pa21Factory.eINSTANCE.createEntityCell();
            gemCell.setPosition(pos);
            gemCell.setEntity(Pa21Factory.eINSTANCE.createGem());
            cell = gemCell;
            break;
          case 'M':
            final EntityCell mineCell = Pa21Factory.eINSTANCE.createEntityCell();
            mineCell.setPosition(pos);
            mineCell.setEntity(Pa21Factory.eINSTANCE.createMine());
            cell = mineCell;
            break;
          case 'L':
            final EntityCell lifeCell = Pa21Factory.eINSTANCE.createEntityCell();
            lifeCell.setPosition(pos);
            lifeCell.setEntity(Pa21Factory.eINSTANCE.createExtraLife());
            cell = lifeCell;
            break;
          case 'S':
            final StopCell emptyStop = Pa21Factory.eINSTANCE.createStopCell();
            emptyStop.setPosition(pos);
            cell = emptyStop;
            break;
          case 'P':
            final StopCell playerStop = Pa21Factory.eINSTANCE.createStopCell();
            playerStop.setPosition(pos);
            final Player p = Pa21Factory.eINSTANCE.createPlayer();
            playerStop.setEntity(p);
            player = p;
            cell = playerStop;
            break;
          default:
            final EntityCell empty = Pa21Factory.eINSTANCE.createEntityCell();
            empty.setPosition(pos);
            cell = empty;
            break;
        }
        board[r][c] = cell;
      }
    }
    gb.setBoard(board);
    gb.setPlayer(player);
    return gb;
  }

  static int countGems(final GameBoard gb)
  {
    int count = 0;
    final Cell[][] board = gb.getBoard();
    for (int r = 0; r < gb.getNumRows(); r++)
    {
      for (int c = 0; c < gb.getNumCols(); c++)
      {
        final Cell cell = board[r][c];
        if (cell instanceof EntityCell && ((EntityCell) cell).getEntity() instanceof Gem)
        {
          count++;
        }
      }
    }
    return count;
  }

  static Entity entityAt(final GameBoard gb, final int row, final int col)
  {
    final Cell cell = gb.getBoard()[row][col];
    if (cell instanceof EntityCell)
    {
      return ((EntityCell) cell).getEntity();
    }
    return null;
  }

  static void assertPosition(final int row, final int col, final Position p)
  {
    org.junit.jupiter.api.Assertions.assertNotNull(p);
    org.junit.jupiter.api.Assertions.assertEquals(row, p.getRow(), "row mismatch");
    org.junit.jupiter.api.Assertions.assertEquals(col, p.getCol(), "col mismatch");
  }

  static GameState state(final GameBoard gb, final int numLives)
  {
    final GameState gs = Pa21Factory.eINSTANCE.createGameState();
    gs.setGameBoard(gb);
    gs.setMoveStack(Pa21Factory.eINSTANCE.createMoveStack());
    gs.setNumLives(numLives);
    gs.setInitialNumOfGems(countGems(gb));
    return gs;
  }

  static GameController controller(final GameState gs)
  {
    final GameController gc = Pa21Factory.eINSTANCE.createGameController();
    gc.setGameState(gs);
    return gc;
  }

  static GameBoardController boardController(final GameBoard gb)
  {
    final GameBoardController c = Pa21Factory.eINSTANCE.createGameBoardController();
    c.setGameBoard(gb);
    return c;
  }
}
