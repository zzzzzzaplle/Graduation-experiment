package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class PostMoveWinnerScenarioTest
{
    private static Place place(int x, int y)
    {
        Place p = Pa20Factory.eINSTANCE.createPlace();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static Move mkMove(int sx, int sy, int dx, int dy)
    {
        Move m = Pa20Factory.eINSTANCE.createMove();
        m.setSource(place(sx, sy));
        m.setDestination(place(dx, dy));
        return m;
    }

    private static RandomPlayer player(String name, Color color)
    {
        RandomPlayer p = Pa20Factory.eINSTANCE.createRandomPlayer();
        p.setName(name);
        p.setColor(color);
        return p;
    }

    private static Configuration config(int size, int protection, Player p1, Player p2)
    {
        Configuration c = Pa20Factory.eINSTANCE.createConfiguration();
        EList<Player> players = new BasicEList<Player>();
        players.add(p1);
        players.add(p2);
        c.InitConfiguration(size, players, protection);
        return c;
    }

    private static Piece[][] emptyBoard(int size)
    {
        return new Piece[size][size];
    }

    @Test
    public void winnerRequiresProtectionInactiveAndKnightLeavingCenterOrEmptyOpponent()
    {
        RandomPlayer p1 = player("P1", Color.RED);
        RandomPlayer p2 = player("P2", Color.BLUE);
        Configuration c = config(5, 3, p1, p2);
        JesonMor g = Pa20Factory.eINSTANCE.createJesonMor();
        g.setConfiguration(c);
        g.setCurrentPlayer(p1);

        Knight knight = Pa20Factory.eINSTANCE.createKnight();
        knight.setPlayer(p1);
        Archer enemy = Pa20Factory.eINSTANCE.createArcher();
        enemy.setPlayer(p2);
        Archer archer = Pa20Factory.eINSTANCE.createArcher();
        archer.setPlayer(p1);

        Piece[][] board = emptyBoard(5);
        board[1][4] = knight;
        board[4][4] = enemy;
        g.setBoard(board);

        Move centerLeave = mkMove(2, 2, 1, 4);
        g.setNumMoves(3);
        Player winner = g.getWinner(p1, knight, centerLeave);
        assertNotNull(winner);
        assertTrue(winner.equal(p1));

        g.setNumMoves(2);
        assertNull(g.getWinner(p1, knight, centerLeave));

        g.setNumMoves(3);
        c.setNumMovesProtection(4);
        assertNull(g.getWinner(p1, knight, centerLeave));
        c.setNumMovesProtection(3);

        Move nonCenterMove = mkMove(0, 0, 1, 2);
        assertNull(g.getWinner(p1, knight, nonCenterMove));

        assertNull(g.getWinner(p1, archer, centerLeave));

        Piece[][] noOpponentBoard = emptyBoard(5);
        noOpponentBoard[1][4] = knight;
        g.setBoard(noOpponentBoard);
        Player winByElimination = g.getWinner(p1, knight, nonCenterMove);
        assertNotNull(winByElimination);
        assertTrue(winByElimination.equal(p1));
    }
}
