package edu.pa20;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;

final class TestSupport
{
  private TestSupport()
  {
  }

  static Place place(int x, int y)
  {
    Place p = Pa20Factory.eINSTANCE.createPlace();
    p.setX(x);
    p.setY(y);
    return p;
  }

  static Move move(int sx, int sy, int dx, int dy)
  {
    Move m = Pa20Factory.eINSTANCE.createMove();
    m.setSource(place(sx, sy));
    m.setDestination(place(dx, dy));
    return m;
  }

  static boolean sameMove(Move m, int sx, int sy, int dx, int dy)
  {
    if (m == null || m.getSource() == null || m.getDestination() == null)
    {
      return false;
    }
    return m.getSource().getX() == sx && m.getSource().getY() == sy
        && m.getDestination().getX() == dx && m.getDestination().getY() == dy;
  }

  static boolean hasMove(Iterable<Move> moves, int sx, int sy, int dx, int dy)
  {
    for (Move m : moves)
    {
      if (sameMove(m, sx, sy, dx, dy))
      {
        return true;
      }
    }
    return false;
  }

  static boolean hasDestination(Iterable<Move> moves, int dx, int dy)
  {
    for (Move m : moves)
    {
      if (m != null && m.getDestination() != null
          && m.getDestination().getX() == dx && m.getDestination().getY() == dy)
      {
        return true;
      }
    }
    return false;
  }

  static Piece[][] emptyBoard(int size)
  {
    Piece[][] board = new Piece[size][];
    for (int x = 0; x < size; x++)
    {
      board[x] = new Piece[size];
    }
    return board;
  }

  static Configuration config(int size, int protection)
  {
    Player p1 = Pa20Factory.eINSTANCE.createConsolePlayer();
    p1.setName("p1");
    p1.setColor(Color.RED);
    Player p2 = Pa20Factory.eINSTANCE.createConsolePlayer();
    p2.setName("p2");
    p2.setColor(Color.BLACK);
    return config(size, protection, p1, p2);
  }

  static Configuration config(int size, int protection, Player p1, Player p2)
  {
    Configuration cfg = Pa20Factory.eINSTANCE.createConfiguration();
    EList<Player> players = new BasicEList<>();
    players.add(p1);
    players.add(p2);
    cfg.InitConfiguration(size, players, protection);
    return cfg;
  }

  static JesonMor game(Configuration cfg, Piece[][] board, Player currentPlayer)
  {
    JesonMor g = Pa20Factory.eINSTANCE.createJesonMor();
    g.setConfiguration(cfg);
    g.setBoard(board);
    g.setCurrentPlayer(currentPlayer);
    return g;
  }

  static Piece piece(int x, int y, Piece[][] board)
  {
    return board[x][y];
  }
}
