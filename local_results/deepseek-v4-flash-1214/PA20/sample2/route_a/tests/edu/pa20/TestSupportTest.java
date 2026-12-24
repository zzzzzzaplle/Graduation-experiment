package edu.pa20;

import java.util.List;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;

public final class TestSupportTest
{
  private TestSupportTest()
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

  public static RandomPlayer randomPlayer(String name, Color color)
  {
    RandomPlayer p = Pa20Factory.eINSTANCE.createRandomPlayer();
    p.setName(name);
    p.setColor(color);
    return p;
  }

  public static ConsolePlayer consolePlayer(String name, Color color)
  {
    ConsolePlayer p = Pa20Factory.eINSTANCE.createConsolePlayer();
    p.setName(name);
    p.setColor(color);
    return p;
  }

  public static Knight knight(Player player)
  {
    Knight k = Pa20Factory.eINSTANCE.createKnight();
    k.setPlayer(player);
    return k;
  }

  public static Archer archer(Player player)
  {
    Archer a = Pa20Factory.eINSTANCE.createArcher();
    a.setPlayer(player);
    return a;
  }

  public static JesonMor newGame(int size, int protection, Player p1, Player p2)
  {
    Configuration config = Pa20Factory.eINSTANCE.createConfiguration();
    EList<Player> players = new BasicEList<Player>();
    players.add(p1);
    players.add(p2);
    config.InitConfiguration(size, players, protection);
    JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
    game.setConfiguration(config);
    game.setBoard(config.getInitialBoard());
    return game;
  }

  public static EList<Move> moves(Move... moves)
  {
    BasicEList<Move> list = new BasicEList<Move>();
    for (Move m : moves)
    {
      list.add(m);
    }
    return list;
  }

  public static boolean hasMove(List<Move> moves, int sx, int sy, int dx, int dy)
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

  public static boolean sameMove(Move m, int sx, int sy, int dx, int dy)
  {
    if (m == null || m.getSource() == null || m.getDestination() == null)
    {
      return false;
    }
    return m.getSource().getX() == sx
        && m.getSource().getY() == sy
        && m.getDestination().getX() == dx
        && m.getDestination().getY() == dy;
  }
}
