package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class ConsolePlayerInputScenarioTest {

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

    private static Piece[][] copyBoard(Piece[][] src) {
        int n = src.length;
        Piece[][] b = new Piece[n][n];
        for (int i = 0; i < n; i++) {
            System.arraycopy(src[i], 0, b[i], 0, n);
        }
        return b;
    }

    private static JesonMor buildSimpleGame(ConsolePlayer p1, RandomPlayer p2) {
        Pa20Factory f = Pa20Factory.eINSTANCE;
        Archer archer = f.createArcher();
        archer.setPlayer(p1);
        BasicEList<Player> players = new BasicEList<>();
        players.add(p1);
        players.add(p2);
        Configuration config = f.createConfiguration();
        config.InitConfiguration(5, players, 0);
        config.addInitialPiece(archer, 0, 0);
        JesonMor game = f.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(copyBoard(config.getInitialBoard()));
        game.setCurrentPlayer(p1);
        return game;
    }

    @Test
    public void testConsolePlayerRepromptsUntilValidMove() {
        Pa20Factory f = Pa20Factory.eINSTANCE;
        ConsolePlayer p1 = f.createConsolePlayer();
        p1.setName("Alice");
        p1.setColor(Color.WHITE);
        RandomPlayer p2 = f.createRandomPlayer();
        p2.setName("Bob");
        p2.setColor(Color.BLACK);

        JesonMor game = buildSimpleGame(p1, p2);
        EList<Move> available = new BasicEList<>();
        available.add(move(0, 0, 1, 0));

        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        try {
            String scripted = "not-a-move\nzz->a1\na1->b1\n";
            System.setIn(new ByteArrayInputStream(scripted.getBytes()));
            ByteArrayOutputStream sink = new ByteArrayOutputStream();
            PrintStream captured = new PrintStream(sink);
            System.setOut(captured);
            System.setErr(captured);

            Move chosen = p1.nextMove(game, available);
            assertNotNull(chosen);
            assertEquals(0, chosen.getSource().getX());
            assertEquals(0, chosen.getSource().getY());
            assertEquals(1, chosen.getDestination().getX());
            assertEquals(0, chosen.getDestination().getY());
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
            System.setErr(originalErr);
        }
    }
}
