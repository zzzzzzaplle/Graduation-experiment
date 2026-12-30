package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class StartDeadlockScenarioTest
{
    private static ConsolePlayer consolePlayer(String name, Color color)
    {
        ConsolePlayer p = Pa20Factory.eINSTANCE.createConsolePlayer();
        p.setName(name);
        p.setColor(color);
        return p;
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

    private static JesonMor setupGame(Configuration c, Player p1)
    {
        JesonMor g = Pa20Factory.eINSTANCE.createJesonMor();
        g.setConfiguration(c);
        g.setBoard(copyBoard(c.getInitialBoard()));
        g.setCurrentPlayer(p1);
        g.setNumMoves(0);
        return g;
    }

    private static Player runStart(JesonMor g)
    {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        try
        {
            System.setIn(new ByteArrayInputStream(new byte[0]));
            System.setOut(new PrintStream(new ByteArrayOutputStream()));
            return g.start();
        }
        finally
        {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
    }

    @Test
    public void deadlockDuringProtectionEndsGameAndTieAwardsCurrentPlayer()
    {
        ConsolePlayer p1 = consolePlayer("P1", Color.RED);
        ConsolePlayer p2 = consolePlayer("P2", Color.BLUE);

        Configuration c = Pa20Factory.eINSTANCE.createConfiguration();
        EList<Player> players = new BasicEList<Player>();
        players.add(p1);
        players.add(p2);
        c.InitConfiguration(3, players, 1);

        Knight knight = Pa20Factory.eINSTANCE.createKnight();
        knight.setPlayer(p1);
        Archer blockA = Pa20Factory.eINSTANCE.createArcher();
        blockA.setPlayer(p2);
        Archer blockB = Pa20Factory.eINSTANCE.createArcher();
        blockB.setPlayer(p2);
        c.addInitialPiece(knight, 0, 0);
        c.addInitialPiece(blockA, 0, 1);
        c.addInitialPiece(blockB, 1, 0);

        JesonMor g = setupGame(c, p1);
        Player winner = runStart(g);

        assertNotNull(winner);
        assertTrue(winner.equal(p1));
        assertEquals(0, g.getNumMoves());
        assertEquals(0, p1.getScore());
        assertEquals(0, p2.getScore());
        assertNotNull(g.getPiece(0, 0));
        assertTrue(g.getPiece(0, 0) instanceof Knight);
    }

    @Test
    public void deadlockAwardsOpponentWhenOpponentHasHigherScore()
    {
        ConsolePlayer p1 = consolePlayer("P1", Color.RED);
        ConsolePlayer p2 = consolePlayer("P2", Color.BLUE);

        Configuration c = Pa20Factory.eINSTANCE.createConfiguration();
        EList<Player> players = new BasicEList<Player>();
        players.add(p1);
        players.add(p2);
        c.InitConfiguration(3, players, 1);

        Knight knight = Pa20Factory.eINSTANCE.createKnight();
        knight.setPlayer(p1);
        Archer blockA = Pa20Factory.eINSTANCE.createArcher();
        blockA.setPlayer(p2);
        Archer blockB = Pa20Factory.eINSTANCE.createArcher();
        blockB.setPlayer(p2);
        c.addInitialPiece(knight, 0, 0);
        c.addInitialPiece(blockA, 0, 1);
        c.addInitialPiece(blockB, 1, 0);

        p1.setScore(0);
        p2.setScore(5);

        JesonMor g = setupGame(c, p1);
        Player winner = runStart(g);

        assertNotNull(winner);
        assertTrue(winner.equal(p2));
        assertEquals(0, g.getNumMoves());
    }
}
