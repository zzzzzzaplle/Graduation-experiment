package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class KnightMovementScenarioTest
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

    private static JesonMor game(Configuration c, Player current)
    {
        JesonMor g = Pa20Factory.eINSTANCE.createJesonMor();
        g.setConfiguration(c);
        g.setCurrentPlayer(current);
        return g;
    }

    private static Piece[][] emptyBoard(int size)
    {
        return new Piece[size][size];
    }

    private static void assertContains(EList<Move> moves, int sx, int sy, int dx, int dy)
    {
        Move expected = mkMove(sx, sy, dx, dy);
        boolean found = false;
        for (Move m : moves)
        {
            if (m.equal(expected))
            {
                found = true;
                break;
            }
        }
        assertTrue(found, "Expected move (" + sx + "," + sy + ")->(" + dx + "," + dy + ")");
    }

    private static void assertNotContains(EList<Move> moves, int sx, int sy, int dx, int dy)
    {
        Move expected = mkMove(sx, sy, dx, dy);
        for (Move m : moves)
        {
            assertFalse(m.equal(expected),
                    "Unexpected move (" + sx + "," + sy + ")->(" + dx + "," + dy + ")");
        }
    }

    @Test
    public void knightMovesRespectBlockingFriendlyDestinationAndBounds()
    {
        RandomPlayer p1 = player("P1", Color.RED);
        RandomPlayer p2 = player("P2", Color.BLUE);
        Configuration c = config(5, 0, p1, p2);
        JesonMor g = game(c, p1);

        Knight knight = Pa20Factory.eINSTANCE.createKnight();
        knight.setPlayer(p1);
        assertEquals('K', knight.getLabel());

        Archer friendly = Pa20Factory.eINSTANCE.createArcher();
        friendly.setPlayer(p1);
        Archer blockerA = Pa20Factory.eINSTANCE.createArcher();
        blockerA.setPlayer(p2);
        Archer blockerB = Pa20Factory.eINSTANCE.createArcher();
        blockerB.setPlayer(p2);

        Piece[][] board = emptyBoard(5);
        board[2][2] = knight;
        board[2][3] = blockerA;
        board[1][2] = blockerB;
        board[1][0] = friendly;
        g.setBoard(board);
        g.setNumMoves(0);

        EList<Move> moves = knight.getAvailableMoves(g, place(2, 2));
        assertNotNull(moves);
        assertEquals(3, moves.size());
        assertContains(moves, 2, 2, 3, 0);
        assertContains(moves, 2, 2, 4, 1);
        assertContains(moves, 2, 2, 4, 3);
        assertNotContains(moves, 2, 2, 0, 1);
        assertNotContains(moves, 2, 2, 0, 3);
        assertNotContains(moves, 2, 2, 1, 0);
        assertNotContains(moves, 2, 2, 1, 4);
        assertNotContains(moves, 2, 2, 3, 4);

        for (Move m : moves)
        {
            assertTrue(m.getDestination() != null);
            assertTrue(m.getDestination().getX() >= 0 && m.getDestination().getX() < 5);
            assertTrue(m.getDestination().getY() >= 0 && m.getDestination().getY() < 5);
        }
    }

    @Test
    public void knightCaptureIsGatedByProtectionPhase()
    {
        RandomPlayer p1 = player("P1", Color.RED);
        RandomPlayer p2 = player("P2", Color.BLUE);
        Configuration c = config(5, 1, p1, p2);
        JesonMor g = game(c, p1);

        Knight knight = Pa20Factory.eINSTANCE.createKnight();
        knight.setPlayer(p1);
        Archer target = Pa20Factory.eINSTANCE.createArcher();
        target.setPlayer(p2);

        Piece[][] board = emptyBoard(5);
        board[2][2] = knight;
        board[3][0] = target;
        g.setBoard(board);
        g.setNumMoves(0);

        EList<Move> duringProtection = knight.getAvailableMoves(g, place(2, 2));
        assertNotNull(duringProtection);
        assertEquals(7, duringProtection.size());
        assertNotContains(duringProtection, 2, 2, 3, 0);

        g.setNumMoves(1);
        EList<Move> afterProtection = knight.getAvailableMoves(g, place(2, 2));
        assertNotNull(afterProtection);
        assertEquals(8, afterProtection.size());
        assertContains(afterProtection, 2, 2, 3, 0);
    }
}
