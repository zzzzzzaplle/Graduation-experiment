package edu.pa20;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;

public final class TestSupport
{
  private TestSupport()
  {
  }

  public static Place place(int x, int y)
  {
    Place p = Pa20Factory.eINSTANCE.createPlace();
    p.setX(x);
    p.setY(y);
    return p;
  }

  public static Move move(int sx, int sy, int dx, int dy)
  {
    Move m = Pa20Factory.eINSTANCE.createMove();
    m.setSource(place(sx, sy));
    m.setDestination(place(dx, dy));
    return m;
  }

  public static Player player(String name)
  {
    ConsolePlayer p = Pa20Factory.eINSTANCE.createConsolePlayer();
    p.setName(name);
    return p;
  }

  public static Knight knight(Player owner)
  {
    Knight k = Pa20Factory.eINSTANCE.createKnight();
    k.setPlayer(owner);
    return k;
  }

  public static Archer archer(Player owner)
  {
    Archer a = Pa20Factory.eINSTANCE.createArcher();
    a.setPlayer(owner);
    return a;
  }

  public static Configuration configuration(int size, int protection, Player p1, Player p2)
  {
    Configuration c = Pa20Factory.eINSTANCE.createConfiguration();
    EList<Player> players = new BasicEList<Player>();
    players.add(p1);
    players.add(p2);
    c.InitConfiguration(size, players, protection);
    return c;
  }

  public static JesonMor game(int size, int protection, Player p1, Player p2)
  {
    JesonMor g = Pa20Factory.eINSTANCE.createJesonMor();
    g.setConfiguration(configuration(size, protection, p1, p2));
    g.setBoard(new Piece[size][size]);
    g.setCurrentPlayer(p1);
    g.setNumMoves(0);
    return g;
  }

  public static void put(Game g, Piece p, int x, int y)
  {
    g.getBoard()[x][y] = p;
  }

  public static EList<Move> moveList(Move... moves)
  {
    BasicEList<Move> list = new BasicEList<Move>();
    for (Move m : moves)
    {
      list.add(m);
    }
    return list;
  }

  public static boolean hasDestination(EList<Move> moves, int x, int y)
  {
    for (Move m : moves)
    {
      Place d = m.getDestination();
      if (d != null && d.getX() == x && d.getY() == y)
      {
        return true;
      }
    }
    return false;
  }

  public static boolean containsMove(EList<Move> moves, Move expected)
  {
    for (Move m : moves)
    {
      if (m.equal(expected))
      {
        return true;
      }
    }
    return false;
  }
}
