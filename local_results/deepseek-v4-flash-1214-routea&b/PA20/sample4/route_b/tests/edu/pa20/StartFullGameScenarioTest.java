package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class StartFullGameScenarioTest
{
    private static RandomPlayer player(String name, Color color)
    {
        RandomPlayer p = Pa20Factory.eINSTANCE.createRandomPlayer();
        p.setName(name);
        p.setColor(color);
        return p;
    }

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

    private static InputStream lineStream(String script)
    {
        final byte[] data = script.getBytes(StandardCharsets.UTF_8);
        return new InputStream()
        {
            private int pos = 0;

            @Override
            public int read()
            {
                if (pos >= data.length)
                {
                    return -1;
                }
                return data[pos++] & 0xFF;
            }

            @Override
            public int read(byte[] b, int off, int len)
            {
                if (pos >= data.length)
                {
                    return -1;
                }
                if (len == 0)
                {
                    return 0;
                }
                int count = 0;
                while (count < len && pos < data.length)
                {
                    byte c = data[pos++];
                    b[off + count++] = c;
                    if (c == '\n')
                    {
                        break;
                    }
                }
                return count;
            }
        };
    }

    @Test
    public void startPlaysScriptedMovesThroughProtectionUntilEliminationWin()
    {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        Player winner;
        ConsolePlayer p1;
        ConsolePlayer p2;
        JesonMor g;
        try
        {
            String script = "a1->b3\ne5->a5\nb3->a5\n";
            System.setIn(lineStream(script));
            System.setOut(new PrintStream(new ByteArrayOutputStream()));

            p1 = consolePlayer("P1", Color.RED);
            p2 = consolePlayer("P2", Color.BLUE);

            Configuration c = Pa20Factory.eINSTANCE.createConfiguration();
            EList<Player> players = new BasicEList<Player>();
            players.add(p1);
            players.add(p2);
            c.InitConfiguration(5, players, 2);

            Knight knight = Pa20Factory.eINSTANCE.createKnight();
            knight.setPlayer(p1);
            Archer archer = Pa20Factory.eINSTANCE.createArcher();
            archer.setPlayer(p2);
            c.addInitialPiece(knight, 0, 0);
            c.addInitialPiece(archer, 4, 4);

            g = Pa20Factory.eINSTANCE.createJesonMor();
            g.setConfiguration(c);
            g.setBoard(copyBoard(c.getInitialBoard()));
            g.setCurrentPlayer(p1);
            g.setNumMoves(0);

            winner = g.start();
        }
        finally
        {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        assertNotNull(winner);
        assertTrue(winner.equal(p1));
        assertEquals(3, g.getNumMoves());
        assertEquals(6, p1.getScore());
        assertEquals(4, p2.getScore());

        assertNull(g.getPiece(0, 0));
        assertNull(g.getPiece(1, 2));
        assertNull(g.getPiece(4, 4));

        Piece finalPiece = g.getPiece(0, 4);
        assertNotNull(finalPiece);
        assertTrue(finalPiece instanceof Knight);
        assertTrue(finalPiece.getPlayer().equal(p1));

        boolean opponentHasPieces = false;
        for (int x = 0; x < 5; x++)
        {
            for (int y = 0; y < 5; y++)
            {
                Piece p = g.getPiece(x, y);
                if (p != null && p.getPlayer().equal(p2))
                {
                    opponentHasPieces = true;
                }
            }
        }
        assertFalse(opponentHasPieces);
    }
}
