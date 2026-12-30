package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ConsolePlayerTest extends BaseTest {

    private InputStream originalIn;
    private PrintStream originalOut;
    private ByteArrayOutputStream capturedOut;

    @BeforeEach
    void setUpStreams() {
        originalIn = System.in;
        originalOut = System.out;
        capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));
    }

    @AfterEach
    void restoreStreams() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    private void provideInput(String text) {
        System.setIn(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
    }

    private JesonMor validGame() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        return newGame(newConfiguration(5, 0, p1, p2));
    }

    @Test
    void returnsMatchingMoveFromSingleLineInput() {
        ConsolePlayer player = (ConsolePlayer) newConsolePlayer("P1", Color.RED);
        JesonMor game = validGame();
        EList<Move> available = moveList(move(0, 0, 1, 1), move(0, 0, 2, 1));
        provideInput("a1->b2\n");

        Move result = player.nextMove(game, available);

        assertNotNull(result);
        assertEquals(0, result.getSource().getX());
        assertEquals(0, result.getSource().getY());
        assertEquals(1, result.getDestination().getX());
        assertEquals(1, result.getDestination().getY());
    }

    @Test
    void reportsErrorAndRetriesOnMalformedInput() {
        ConsolePlayer player = (ConsolePlayer) newConsolePlayer("P1", Color.RED);
        JesonMor game = validGame();
        EList<Move> available = moveList(move(0, 0, 1, 1));
        provideInput("not-a-move\na1->b2\n");

        Move result = player.nextMove(game, available);

        assertNotNull(result);
        assertEquals(1, result.getDestination().getX());
        assertEquals(1, result.getDestination().getY());
        System.out.flush();
        assertFalse(capturedOut.toString().trim().isEmpty());
    }

    @Test
    void retriesWhenSyntacticallyValidMoveIsNotAvailable() {
        ConsolePlayer player = (ConsolePlayer) newConsolePlayer("P1", Color.RED);
        JesonMor game = validGame();
        EList<Move> available = moveList(move(0, 0, 1, 1));
        provideInput("a1->c3\na1->b2\n");

        Move result = player.nextMove(game, available);

        assertNotNull(result);
        assertEquals(0, result.getSource().getX());
        assertEquals(0, result.getSource().getY());
        assertEquals(1, result.getDestination().getX());
        assertEquals(1, result.getDestination().getY());
        System.out.flush();
        assertFalse(capturedOut.toString().trim().isEmpty());
    }

    @Test
    void retriesWhenInputIsOutOfBoardBounds() {
        ConsolePlayer player = (ConsolePlayer) newConsolePlayer("P1", Color.RED);
        JesonMor game = validGame();
        EList<Move> available = moveList(move(0, 0, 1, 1));
        provideInput("a1->z9\na1->b2\n");

        Move result = player.nextMove(game, available);

        assertNotNull(result);
        assertEquals(1, result.getDestination().getX());
        assertEquals(1, result.getDestination().getY());
        System.out.flush();
        assertFalse(capturedOut.toString().trim().isEmpty());
        assertTrue(available.stream().anyMatch(m -> m.equal(result)));
    }
}
