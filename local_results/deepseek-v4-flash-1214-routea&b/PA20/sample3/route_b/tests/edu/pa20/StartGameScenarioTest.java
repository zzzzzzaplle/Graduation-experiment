package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class StartGameScenarioTest {

    @Test
    void startRunsUntilKnightLeavesCentralSquare() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Configuration config = ScenarioFixtures.configuration(5, 0, p1, p2);
        Knight p1Knight = ScenarioFixtures.knight(p1);
        Knight p2Knight = ScenarioFixtures.knight(p2);
        config.addInitialPiece(p1Knight, 0, 3);
        config.addInitialPiece(p2Knight, 4, 0);

        JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(ScenarioFixtures.copyInitialBoard(config));
        game.setCurrentPlayer(p1);
        game.setNumMoves(0);

        String script = "a4->c3\ne1->d3\nc3->a2\n";
        java.io.InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));

            Player winner = game.start();

            assertSame(p1, winner);
            assertEquals(3, game.getNumMoves());
            assertEquals(6, p1.getScore());
            assertEquals(3, p2.getScore());
            assertNull(game.getPiece(0, 3));
            Piece movedKnight = game.getPiece(0, 1);
            assertNotNull(movedKnight);
            assertSame(p1, movedKnight.getPlayer());
            assertTrue(movedKnight instanceof Knight);
            Piece p2Moved = game.getPiece(3, 2);
            assertNotNull(p2Moved);
            assertSame(p2, p2Moved.getPlayer());
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
    }

    @Test
    void deadlockDuringProtectionTieAwardsCurrentPlayer() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Configuration config = ScenarioFixtures.configuration(3, 5, p1, p2);
        Knight p2Knight = ScenarioFixtures.knight(p2);
        config.addInitialPiece(p2Knight, 0, 0);

        JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(ScenarioFixtures.copyInitialBoard(config));
        game.setCurrentPlayer(p1);
        game.setNumMoves(0);

        java.io.InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        try {
            System.setIn(new ByteArrayInputStream(new byte[0]));
            System.setOut(new PrintStream(new ByteArrayOutputStream()));
            Player winner = game.start();
            assertSame(p1, winner);
            assertEquals(0, game.getNumMoves());
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
    }

    @Test
    void deadlockAwardsPlayerWithHigherScore() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        p1.setScore(2);
        p2.setScore(7);
        Configuration config = ScenarioFixtures.configuration(3, 5, p1, p2);
        Knight p2Knight = ScenarioFixtures.knight(p2);
        config.addInitialPiece(p2Knight, 0, 0);

        JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(ScenarioFixtures.copyInitialBoard(config));
        game.setCurrentPlayer(p1);
        game.setNumMoves(0);

        java.io.InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        try {
            System.setIn(new ByteArrayInputStream(new byte[0]));
            System.setOut(new PrintStream(new ByteArrayOutputStream()));
            Player winner = game.start();
            assertSame(p2, winner);
            assertEquals(0, game.getNumMoves());
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
    }
}
