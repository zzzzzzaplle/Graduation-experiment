package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;

public class TestModelSupportTest {

  public static Place place(int x, int y) {
    Place place = Pa20Factory.eINSTANCE.createPlace();
    place.setX(x);
    place.setY(y);
    return place;
  }

  public static Move move(int sx, int sy, int dx, int dy) {
    Move move = Pa20Factory.eINSTANCE.createMove();
    move.setSource(place(sx, sy));
    move.setDestination(place(dx, dy));
    return move;
  }

  public static EList<Move> moves(Move... items) {
    BasicEList<Move> list = new BasicEList<Move>();
    for (Move item : items) {
      list.add(item);
    }
    return list;
  }

  public static EList<Player> players(Player... items) {
    BasicEList<Player> list = new BasicEList<Player>();
    for (Player item : items) {
      list.add(item);
    }
    return list;
  }

  public static Configuration configuration(int size, int protection, Player p1, Player p2) {
    Configuration configuration = Pa20Factory.eINSTANCE.createConfiguration();
    EList<Player> playerList = new BasicEList<Player>();
    playerList.add(p1);
    playerList.add(p2);
    configuration.InitConfiguration(size, playerList, protection);
    return configuration;
  }

  public static Piece[][] copyBoard(Piece[][] source, int size) {
    Piece[][] copied = new Piece[size][size];
    for (int x = 0; x < size; x++) {
      for (int y = 0; y < size; y++) {
        copied[x][y] = source[x][y];
      }
    }
    return copied;
  }

  public static JesonMor game(int size, int protection, int numMoves, Player current,
      Player p1, Player p2) {
    Configuration configuration = configuration(size, protection, p1, p2);
    JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
    game.setConfiguration(configuration);
    game.setBoard(copyBoard(configuration.getInitialBoard(), size));
    game.setCurrentPlayer(current);
    game.setNumMoves(numMoves);
    return game;
  }

  public static void put(JesonMor game, Piece piece, int x, int y) {
    game.getBoard()[x][y] = piece;
  }

  public static void putInitial(JesonMor game, Piece piece, int x, int y) {
    game.getConfiguration().getInitialBoard()[x][y] = piece;
    game.getBoard()[x][y] = piece;
  }

  public static Knight knight(Player owner) {
    Knight knight = Pa20Factory.eINSTANCE.createKnight();
    knight.setPlayer(owner);
    return knight;
  }

  public static Archer archer(Player owner) {
    Archer archer = Pa20Factory.eINSTANCE.createArcher();
    archer.setPlayer(owner);
    return archer;
  }

  public static ConsolePlayer consolePlayer(String name, Color color) {
    ConsolePlayer player = Pa20Factory.eINSTANCE.createConsolePlayer();
    player.setName(name);
    player.setColor(color);
    return player;
  }

  public static RandomPlayer randomPlayer(String name, Color color) {
    RandomPlayer player = Pa20Factory.eINSTANCE.createRandomPlayer();
    player.setName(name);
    player.setColor(color);
    return player;
  }

  public static boolean containsMove(EList<Move> list, Move target) {
    for (Move move : list) {
      if (move.equal(target)) {
        return true;
      }
    }
    return false;
  }

  public static int manhattan(Move move) {
    return Math.abs(move.getSource().getX() - move.getDestination().getX())
        + Math.abs(move.getSource().getY() - move.getDestination().getY());
  }

  public static void assertBoardUnchanged(Piece[][] before, Piece[][] after) {
    assertEquals(before.length, after.length);
    for (int x = 0; x < before.length; x++) {
      assertEquals(before[x].length, after[x].length);
      for (int y = 0; y < before[x].length; y++) {
        assertSame(before[x][y], after[x][y]);
      }
    }
  }

}
