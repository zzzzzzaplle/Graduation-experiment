package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class ConsolePlayerNextMoveTest {

    @Test
    void test17_console_player_next_move_01_valid_first_input() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        ConsolePlayer console = Pa20Factory.eINSTANCE.createConsolePlayer();
        Move expected = TestSupport.move(0, 0, 1, 0);
        EList<Move> available = TestSupport.moveList(expected, TestSupport.move(0, 0, 2, 0));

        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        try {
            System.setIn(new ByteArrayInputStream("a1->b1\n".getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(new ByteArrayOutputStream()));
            System.setErr(new PrintStream(new ByteArrayOutputStream()));

            Move chosen = console.nextMove(game, available);

            assertTrue(chosen != null && chosen.equal(expected), "returned move equals the supplied legal move");
            assertTrue(TestSupport.containsMove(available, chosen), "returned move is present in availableMoves");
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
            System.setErr(originalErr);
        }
    }

    @Test
    void test17_console_player_next_move_02_reprompts_after_invalid_input() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        ConsolePlayer console = Pa20Factory.eINSTANCE.createConsolePlayer();
        Move expected = TestSupport.move(0, 0, 1, 0);
        EList<Move> available = TestSupport.moveList(expected, TestSupport.move(0, 0, 2, 0));

        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        ByteArrayOutputStream capturedErr = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream("not-a-move\na1->b1\n".getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(capturedOut));
            System.setErr(new PrintStream(capturedErr));

            Move chosen = console.nextMove(game, available);

            assertTrue(capturedOut.size() > 0 || capturedErr.size() > 0,
                    "an error message was printed for the rejected input");
            assertTrue(chosen != null && chosen.equal(expected), "returned move equals the eventual legal move");
            assertTrue(TestSupport.containsMove(available, chosen), "returned move is present in availableMoves");
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
            System.setErr(originalErr);
        }
    }
}
