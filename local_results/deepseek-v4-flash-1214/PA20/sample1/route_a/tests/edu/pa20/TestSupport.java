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

  public static ConsolePlayer consolePlayer(String name, Color color, int score)
  {
    ConsolePlayer p = Pa20Factory.eINSTANCE.createConsolePlayer();
    p.setName(name);
    p.setColor(color);
    p.setScore(score);
    return p;
  }

  public static RandomPlayer randomPlayer(String name, Color color, int score)
  {
    RandomPlayer p = Pa20Factory.eINSTANCE.createRandomPlayer();
    p.setName(name);
    p.setColor(color);
    p.setScore(score);
    return p;
  }

  public static EList<Player> players(Player p1, Player p2)
  {
    BasicEList<Player> list = new BasicEList<Player>();
    list.add(p1);
    list.add(p2);
    return list;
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

  public static JesonMor newGame(int size, Player p1, Player p2, int protection)
  {
    Configuration c = Pa20Factory.eINSTANCE.createConfiguration();
    c.InitConfiguration(size, players(p1, p2), protection);
    return gameFrom(c, p1);
  }

  public static JesonMor gameFrom(Configuration c, Player current)
  {
    JesonMor g = Pa20Factory.eINSTANCE.createJesonMor();
    g.setConfiguration(c);
    int size = c.getSize();
    Piece[][] board = new Piece[size][size];
    Piece[][] init = c.getInitialBoard();
    if (init != null)
    {
      for (int x = 0; x < size; x++)
      {
        for (int y = 0; y < size; y++)
        {
          board[x][y] = init[x][y];
        }
      }
    }
    g.setBoard(board);
    g.setCurrentPlayer(current);
    g.setNumMoves(0);
    return g;
  }

  public static void put(JesonMor g, int x, int y, Piece p)
  {
    g.getBoard()[x][y] = p;
  }

  public static boolean containsMove(EList<Move> list, Move m)
  {
    for (Move candidate : list)
    {
      if (candidate.equal(m))
      {
        return true;
      }
    }
    return false;
  }

  public static BasicEList<Move> moveList(Move... moves)
  {
    BasicEList<Move> list = new BasicEList<Move>();
    for (Move m : moves)
    {
      list.add(m);
    }
    return list;
  }
}
