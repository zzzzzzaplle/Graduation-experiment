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

public class ConsolePlayerInputScenarioTest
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

    private static JesonMor game(int size)
    {
        RandomPlayer p1 = player("P1", Color.RED);
        RandomPlayer p2 = player("P2", Color.BLUE);
        Configuration c = Pa20Factory.eINSTANCE.createConfiguration();
        EList<Player> players = new BasicEList<Player>();
        players.add(p1);
        players.add(p2);
        c.InitConfiguration(size, players, 0);

        JesonMor g = Pa20Factory.eINSTANCE.createJesonMor();
        g.setConfiguration(c);
        g.setCurrentPlayer(p1);
        g.setBoard(new Piece[size][size]);
        return g;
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

    private static ConsolePlayer newConsolePlayer(String script)
    {
        System.setIn(lineStream(script));
        ConsolePlayer cp = Pa20Factory.eINSTANCE.createConsolePlayer();
        cp.setName("CP");
        cp.setColor(Color.RED);
        return cp;
    }

    @Test
    public void nextMoveSkipsMalformedAndIllegalInputUntilAvailableMove()
    {
        JesonMor g = game(5);

        EList<Move> available = new BasicEList<Move>();
        available.add(mkMove(0, 0, 1, 2));
        available.add(mkMove(0, 0, 2, 1));
        available.add(mkMove(0, 0, 1, 4));

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        try
        {
            System.setOut(new PrintStream(new ByteArrayOutputStream()));

            ConsolePlayer cp1 = newConsolePlayer("bogus\na1->a1\nz9->z9\na1->b3\n");
            Move first = cp1.nextMove(g, available);
            assertNotNull(first);
            assertTrue(first.equal(mkMove(0, 0, 1, 2)));

            ConsolePlayer cp2 = newConsolePlayer("a1->c2\n");
            Move second = cp2.nextMove(g, available);
            assertNotNull(second);
            assertTrue(second.equal(mkMove(0, 0, 2, 1)));
        }
        finally
        {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
    }
}
