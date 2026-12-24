package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class ConsolePlayerRetryScenarioTest {

    @Test
    void consolePlayerRepromptsOnMalformedOutOfBoundsAndUnavailableInputs() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Configuration config = ScenarioFixtures.configuration(5, 0, p1, p2);
        Piece[][] board = ScenarioFixtures.emptyBoard(5);
        Archer archer = ScenarioFixtures.archer(p1);
        ScenarioFixtures.put(board, archer, p1, 0, 0);
        ScenarioFixtures.put(board, ScenarioFixtures.archer(p2), p2, 4, 4);
        JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(board);

        EList<Move> available = new BasicEList<Move>();
        Move legal = ScenarioFixtures.move(0, 0, 0, 1);
        available.add(legal);

        String script = "not-a-move\nz9->z8\na1->a3\na1->a2\n";
        java.io.InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
            Move chosen = p1.nextMove(game, available);
            assertNotNull(chosen);
            assertTrue(legal.equal(chosen));
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
    }

    @Test
    void consolePlayerAcceptsAnyAvailableMoveInSourceArrowDestinationFormat() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Configuration config = ScenarioFixtures.configuration(5, 0, p1, p2);
        Piece[][] board = ScenarioFixtures.emptyBoard(5);
        ScenarioFixtures.put(board, ScenarioFixtures.archer(p1), p1, 0, 0);
        ScenarioFixtures.put(board, ScenarioFixtures.archer(p2), p2, 4, 4);
        JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(board);

        EList<Move> available = new BasicEList<Move>();
        available.add(ScenarioFixtures.move(0, 0, 0, 1));
        Move second = ScenarioFixtures.move(0, 0, 2, 0);
        available.add(second);

        java.io.InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        try {
            System.setIn(new ByteArrayInputStream("a1->c1\n".getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(new ByteArrayOutputStream()));
            Move chosen = p1.nextMove(game, available);
            assertNotNull(chosen);
            assertTrue(second.equal(chosen));
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
    }
}
