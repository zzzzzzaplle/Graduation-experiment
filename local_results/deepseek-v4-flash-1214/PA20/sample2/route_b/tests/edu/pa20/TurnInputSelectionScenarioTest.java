package edu.pa20;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TurnInputSelectionScenarioTest {

    private JesonMor game;
    private Configuration config;
    private ConsolePlayer p1;
    private RandomPlayer p2;

    private static Place place(int x, int y) {
        Place p = Pa20Factory.eINSTANCE.createPlace();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static Move move(int sx, int sy, int dx, int dy) {
        Move m = Pa20Factory.eINSTANCE.createMove();
        m.setSource(place(sx, sy));
        m.setDestination(place(dx, dy));
        return m;
    }

    private static boolean listContains(EList<Move> moves, Move expected) {
        for (Move m : moves) {
            if (m.equal(expected)) return true;
        }
        return false;
    }

    @BeforeEach
    public void setUp() {
        p1 = Pa20Factory.eINSTANCE.createConsolePlayer();
        p1.setName("Alice");
        p1.setColor(Color.RED);
        p2 = Pa20Factory.eINSTANCE.createRandomPlayer();
        p2.setName("Bob");
        p2.setColor(Color.BLACK);

        EList<Player> players = new BasicEList<Player>();
        players.add(p1);
        players.add(p2);

        config = Pa20Factory.eINSTANCE.createConfiguration();
        config.InitConfiguration(5, players, 2);

        game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(config.getInitialBoard());
        game.setCurrentPlayer(p1);
        game.setNumMoves(0);
    }

    @Test
    public void consolePlayerRetriesUntilLegalMoveIsProvided() {
        EList<Move> available = new BasicEList<Move>();
        Move legal = move(0, 0, 1, 2);
        available.add(legal);
        available.add(move(0, 0, 2, 1));

        String script = "garbage\na1->b2\na1->z9\na1->b3\n";
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        try {
            System.setIn(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(new ByteArrayOutputStream()));
            Move chosen = p1.nextMove(game, available);
            assertNotNull(chosen);
            assertTrue(chosen.equal(legal));
            assertEquals(2, available.size());
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    public void randomPlayerAlwaysReturnsMemberOfAvailableMoves() {
        EList<Move> available = new BasicEList<Move>();
        Move m1 = move(1, 1, 3, 2);
        Move m2 = move(1, 1, 3, 0);
        Move m3 = move(1, 1, 2, 3);
        available.add(m1);
        available.add(m2);
        available.add(m3);

        for (int i = 0; i < 50; i++) {
            Move chosen = p2.nextMove(game, available);
            assertNotNull(chosen);
            assertTrue(listContains(available, chosen));
        }
        assertEquals(3, available.size());
    }
}
