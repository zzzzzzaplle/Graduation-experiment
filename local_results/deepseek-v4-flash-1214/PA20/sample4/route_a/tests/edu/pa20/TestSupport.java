package edu.pa20;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;

final class TestSupport
{
  static final Pa20Factory F = Pa20Factory.eINSTANCE;

  private TestSupport()
  {
  }

  static Place place(int x, int y)
  {
    Place p = F.createPlace();
    p.setX(x);
    p.setY(y);
    return p;
  }

  static Move move(int sx, int sy, int dx, int dy)
  {
    Move m = F.createMove();
    m.setSource(place(sx, sy));
    m.setDestination(place(dx, dy));
    return m;
  }

  static ConsolePlayer player(String name, Color color)
  {
    ConsolePlayer p = F.createConsolePlayer();
    p.setName(name);
    p.setColor(color);
    p.setScore(0);
    return p;
  }

  static Configuration configuration(int size, int protection, Player p1, Player p2)
  {
    Configuration c = F.createConfiguration();
    EList<Player> players = new BasicEList<Player>();
    players.add(p1);
    players.add(p2);
    c.InitConfiguration(size, players, protection);
    return c;
  }

  static Piece[][] copyBoard(Piece[][] src, int size)
  {
    Piece[][] copy = new Piece[size][size];
    if (src != null)
    {
      for (int x = 0; x < size; x++)
      {
        if (src[x] != null)
        {
          for (int y = 0; y < size; y++)
          {
            copy[x][y] = src[x][y];
          }
        }
      }
    }
    return copy;
  }

  static JesonMor game(int size, int protection, Player p1, Player p2)
  {
    Configuration c = configuration(size, protection, p1, p2);
    JesonMor g = F.createJesonMor();
    g.setConfiguration(c);
    g.setBoard(copyBoard(c.getInitialBoard(), size));
    g.setNumMoves(0);
    g.setCurrentPlayer(p1);
    return g;
  }

  static JesonMor gameOf(Configuration c, int size)
  {
    JesonMor g = F.createJesonMor();
    g.setConfiguration(c);
    g.setBoard(copyBoard(c.getInitialBoard(), size));
    g.setNumMoves(0);
    g.setCurrentPlayer(c.getPlayers().get(0));
    return g;
  }

  static Knight knight(Player owner)
  {
    Knight k = F.createKnight();
    k.setPlayer(owner);
    return k;
  }

  static Archer archer(Player owner)
  {
    Archer a = F.createArcher();
    a.setPlayer(owner);
    return a;
  }

  static void put(Game game, Piece piece, int x, int y)
  {
    game.getBoard()[x][y] = piece;
  }

  static BasicEList<Move> moveList(Move... moves)
  {
    BasicEList<Move> list = new BasicEList<Move>();
    for (Move m : moves)
    {
      list.add(m);
    }
    return list;
  }

  static boolean hasMove(EList<Move> moves, int sx, int sy, int dx, int dy)
  {
    return findMove(moves, sx, sy, dx, dy) != null;
  }

  static Move findMove(EList<Move> moves, int sx, int sy, int dx, int dy)
  {
    for (Move m : moves)
    {
      if (m.getSource() != null && m.getDestination() != null
          && m.getSource().getX() == sx && m.getSource().getY() == sy
          && m.getDestination().getX() == dx && m.getDestination().getY() == dy)
      {
        return m;
      }
    }
    return null;
  }

}
