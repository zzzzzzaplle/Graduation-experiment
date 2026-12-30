package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class GameTurnMoveScoreScenarioTest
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

    private static Piece[][] copyBoard(Piece[][] source)
    {
        int size = source.length;
        Piece[][] copy = new Piece[size][size];
        for (int x = 0; x < size; x++)
        {
            System.arraycopy(source[x], 0, copy[x], 0, size);
        }
        return copy;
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
    public void availableMovesAggregateAndMovePieceUpdatesBoardScoreAndCount()
    {
        RandomPlayer p1 = player("P1", Color.RED);
        RandomPlayer p2 = player("P2", Color.BLUE);
        Configuration c = config(5, 0, p1, p2);

        Knight knight = Pa20Factory.eINSTANCE.createKnight();
        knight.setPlayer(p1);
        Archer ownArcher = Pa20Factory.eINSTANCE.createArcher();
        ownArcher.setPlayer(p1);
        Archer enemyArcher = Pa20Factory.eINSTANCE.createArcher();
        enemyArcher.setPlayer(p2);
        c.addInitialPiece(knight, 0, 0);
        c.addInitialPiece(ownArcher, 0, 4);
        c.addInitialPiece(enemyArcher, 4, 0);

        JesonMor g = Pa20Factory.eINSTANCE.createJesonMor();
        g.setConfiguration(c);
        g.setBoard(copyBoard(c.getInitialBoard()));
        g.setCurrentPlayer(p1);
        g.setNumMoves(0);

        EList<Move> moves = g.getAvailableMoves(p1);
        assertNotNull(moves);
        assertEquals(9, moves.size());
        assertContains(moves, 0, 0, 1, 2);
        assertContains(moves, 0, 0, 2, 1);
        assertContains(moves, 0, 4, 1, 4);
        assertContains(moves, 0, 4, 2, 4);
        assertContains(moves, 0, 4, 3, 4);
        assertContains(moves, 0, 4, 4, 4);
        assertContains(moves, 0, 4, 0, 3);
        assertContains(moves, 0, 4, 0, 2);
        assertContains(moves, 0, 4, 0, 1);
        assertNotContains(moves, 0, 4, 0, 0);

        Move knightMove = mkMove(0, 0, 1, 2);
        g.movePiece(knightMove);

        assertNull(g.getPiece(0, 0));
        Piece moved = g.getPiece(1, 2);
        assertNotNull(moved);
        assertTrue(moved instanceof Knight);
        assertTrue(moved.getPlayer().equal(p1));
        assertEquals('K', moved.getLabel());
        assertNotNull(g.getPiece(0, 4));
        assertNotNull(g.getPiece(4, 0));
        assertEquals(1, g.getNumMoves());
        assertEquals(3, p1.getScore());
        assertEquals(0, p2.getScore());

        g.updateScore(p1, moved, mkMove(1, 2, 3, 3));
        assertEquals(6, p1.getScore());
        g.updateScore(p2, enemyArcher, mkMove(4, 0, 4, 3));
        assertEquals(3, p2.getScore());
    }

    @Test
    public void protectionGatesCaptureAndMovePieceExecutesCapture()
    {
        RandomPlayer p1 = player("P1", Color.RED);
        RandomPlayer p2 = player("P2", Color.BLUE);
        Configuration c = config(5, 1, p1, p2);

        Archer attacker = Pa20Factory.eINSTANCE.createArcher();
        attacker.setPlayer(p1);
        Archer screen = Pa20Factory.eINSTANCE.createArcher();
        screen.setPlayer(p1);
        Archer target = Pa20Factory.eINSTANCE.createArcher();
        target.setPlayer(p2);
        c.addInitialPiece(attacker, 0, 0);
        c.addInitialPiece(screen, 1, 0);
        c.addInitialPiece(target, 3, 0);

        JesonMor g = Pa20Factory.eINSTANCE.createJesonMor();
        g.setConfiguration(c);
        g.setBoard(copyBoard(c.getInitialBoard()));
        g.setCurrentPlayer(p1);
        g.setNumMoves(0);

        EList<Move> duringProtection = g.getAvailableMoves(p1);
        assertNotNull(duringProtection);
        assertNotContains(duringProtection, 0, 0, 3, 0);

        g.setNumMoves(1);
        EList<Move> afterProtection = g.getAvailableMoves(p1);
        assertNotNull(afterProtection);
        assertContains(afterProtection, 0, 0, 3, 0);

        g.movePiece(mkMove(0, 0, 3, 0));

        assertNull(g.getPiece(0, 0));
        assertNotNull(g.getPiece(1, 0));
        Piece atDestination = g.getPiece(3, 0);
        assertNotNull(atDestination);
        assertTrue(atDestination instanceof Archer);
        assertTrue(atDestination.getPlayer().equal(p1));
        assertEquals('A', atDestination.getLabel());
        assertEquals(2, g.getNumMoves());
        assertEquals(3, p1.getScore());
        assertEquals(0, p2.getScore());
    }
}
