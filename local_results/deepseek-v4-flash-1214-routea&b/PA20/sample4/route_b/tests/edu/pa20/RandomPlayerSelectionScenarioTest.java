package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class RandomPlayerSelectionScenarioTest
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

    private static JesonMor game()
    {
        RandomPlayer p1 = player("P1", Color.RED);
        RandomPlayer p2 = player("P2", Color.BLUE);
        Configuration c = Pa20Factory.eINSTANCE.createConfiguration();
        EList<Player> players = new BasicEList<Player>();
        players.add(p1);
        players.add(p2);
        c.InitConfiguration(5, players, 0);

        JesonMor g = Pa20Factory.eINSTANCE.createJesonMor();
        g.setConfiguration(c);
        g.setCurrentPlayer(p1);
        g.setBoard(new Piece[5][5]);
        return g;
    }

    private static boolean belongsTo(EList<Move> moves, Move candidate)
    {
        for (Move m : moves)
        {
            if (m.equal(candidate))
            {
                return true;
            }
        }
        return false;
    }

    @Test
    public void nextMoveReturnsElementOfAvailableMovesWithoutMutatingGame()
    {
        JesonMor g = game();
        RandomPlayer rp = player("R", Color.GREEN);

        EList<Move> available = new BasicEList<Move>();
        available.add(mkMove(0, 0, 1, 2));
        available.add(mkMove(0, 0, 2, 1));
        available.add(mkMove(0, 0, 1, 4));

        for (int i = 0; i < 50; i++)
        {
            Move selected = rp.nextMove(g, available);
            assertNotNull(selected);
            assertTrue(belongsTo(available, selected));
        }

        assertEquals(0, g.getNumMoves());
        for (int x = 0; x < 5; x++)
        {
            for (int y = 0; y < 5; y++)
            {
                assertNull(g.getPiece(x, y));
            }
        }
    }

    @Test
    public void nextMoveReturnsTheOnlyAvailableMove()
    {
        JesonMor g = game();
        RandomPlayer rp = player("R", Color.GREEN);
        EList<Move> available = new BasicEList<Move>();
        Move only = mkMove(0, 0, 1, 2);
        available.add(only);

        Move selected = rp.nextMove(g, available);
        assertNotNull(selected);
        assertTrue(selected.equal(only));
    }
}
