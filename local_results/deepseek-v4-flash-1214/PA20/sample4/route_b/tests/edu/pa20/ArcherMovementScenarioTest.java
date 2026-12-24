package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class ArcherMovementScenarioTest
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
    public void archerMovesAlongClearRaysAndCapturesWithOneScreen()
    {
        RandomPlayer p1 = player("P1", Color.RED);
        RandomPlayer p2 = player("P2", Color.BLUE);
        Configuration c = config(5, 0, p1, p2);
        JesonMor g = game(c, p1);

        Archer archer = Pa20Factory.eINSTANCE.createArcher();
        archer.setPlayer(p1);
        assertEquals('A', archer.getLabel());
        Knight screen = Pa20Factory.eINSTANCE.createKnight();
        screen.setPlayer(p1);
        Archer target = Pa20Factory.eINSTANCE.createArcher();
        target.setPlayer(p2);

        Piece[][] board = emptyBoard(5);
        board[0][0] = archer;
        board[1][0] = screen;
        board[2][0] = target;
        g.setBoard(board);
        g.setNumMoves(0);

        EList<Move> moves = archer.getAvailableMoves(g, place(0, 0));
        assertNotNull(moves);
        assertEquals(5, moves.size());
        assertContains(moves, 0, 0, 0, 1);
        assertContains(moves, 0, 0, 0, 2);
        assertContains(moves, 0, 0, 0, 3);
        assertContains(moves, 0, 0, 0, 4);
        assertContains(moves, 0, 0, 2, 0);
        assertNotContains(moves, 0, 0, 1, 0);
        assertNotContains(moves, 0, 0, 3, 0);
        assertNotContains(moves, 0, 0, 4, 0);
    }

    @Test
    public void archerCannotCaptureWithZeroScreensAndCannotJumpOverPiece()
    {
        RandomPlayer p1 = player("P1", Color.RED);
        RandomPlayer p2 = player("P2", Color.BLUE);
        Configuration c = config(5, 0, p1, p2);
        JesonMor g = game(c, p1);

        Archer archer = Pa20Factory.eINSTANCE.createArcher();
        archer.setPlayer(p1);
        Archer target = Pa20Factory.eINSTANCE.createArcher();
        target.setPlayer(p2);

        Piece[][] board = emptyBoard(5);
        board[0][0] = archer;
        board[2][0] = target;
        g.setBoard(board);
        g.setNumMoves(0);

        EList<Move> moves = archer.getAvailableMoves(g, place(0, 0));
        assertNotNull(moves);
        assertEquals(5, moves.size());
        assertContains(moves, 0, 0, 0, 1);
        assertContains(moves, 0, 0, 0, 2);
        assertContains(moves, 0, 0, 0, 3);
        assertContains(moves, 0, 0, 0, 4);
        assertContains(moves, 0, 0, 1, 0);
        assertNotContains(moves, 0, 0, 2, 0);
        assertNotContains(moves, 0, 0, 3, 0);
        assertNotContains(moves, 0, 0, 4, 0);
    }

    @Test
    public void archerCannotCaptureWithTwoScreens()
    {
        RandomPlayer p1 = player("P1", Color.RED);
        RandomPlayer p2 = player("P2", Color.BLUE);
        Configuration c = config(5, 0, p1, p2);
        JesonMor g = game(c, p1);

        Archer archer = Pa20Factory.eINSTANCE.createArcher();
        archer.setPlayer(p1);
        Archer firstScreen = Pa20Factory.eINSTANCE.createArcher();
        firstScreen.setPlayer(p2);
        Archer secondScreen = Pa20Factory.eINSTANCE.createArcher();
        secondScreen.setPlayer(p2);
        Archer target = Pa20Factory.eINSTANCE.createArcher();
        target.setPlayer(p2);

        Piece[][] board = emptyBoard(5);
        board[0][0] = archer;
        board[1][0] = firstScreen;
        board[2][0] = secondScreen;
        board[3][0] = target;
        g.setBoard(board);
        g.setNumMoves(0);

        EList<Move> moves = archer.getAvailableMoves(g, place(0, 0));
        assertNotNull(moves);
        assertContains(moves, 0, 0, 2, 0);
        assertNotContains(moves, 0, 0, 3, 0);
        assertNotContains(moves, 0, 0, 4, 0);
        assertNotContains(moves, 0, 0, 1, 0);
        for (int y = 1; y < 5; y++)
        {
            assertContains(moves, 0, 0, 0, y);
        }
        assertEquals(5, moves.size());
    }

    @Test
    public void archerCannotCaptureOwnPieceEvenWithOneScreen()
    {
        RandomPlayer p1 = player("P1", Color.RED);
        RandomPlayer p2 = player("P2", Color.BLUE);
        Configuration c = config(5, 0, p1, p2);
        JesonMor g = game(c, p1);

        Archer archer = Pa20Factory.eINSTANCE.createArcher();
        archer.setPlayer(p1);
        Archer enemyScreen = Pa20Factory.eINSTANCE.createArcher();
        enemyScreen.setPlayer(p2);
        Knight ownTarget = Pa20Factory.eINSTANCE.createKnight();
        ownTarget.setPlayer(p1);

        Piece[][] board = emptyBoard(5);
        board[0][0] = archer;
        board[1][0] = enemyScreen;
        board[2][0] = ownTarget;
        g.setBoard(board);
        g.setNumMoves(0);

        EList<Move> moves = archer.getAvailableMoves(g, place(0, 0));
        assertNotNull(moves);
        assertEquals(4, moves.size());
        assertNotContains(moves, 0, 0, 2, 0);
        for (int y = 1; y < 5; y++)
        {
            assertContains(moves, 0, 0, 0, y);
        }
    }
}
