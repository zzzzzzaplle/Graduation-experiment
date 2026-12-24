package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class ConsolePlayerTest {

    private Move runWithInput(ConsolePlayer player, Game game, EList<Move> available, String input) {
        InputStream original = System.in;
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            return player.nextMove(game, available);
        } finally {
            System.setIn(original);
        }
    }

    @Test
    void validInputReturnsMatchingMove() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        ConsolePlayer player = TestFixtures.F.createConsolePlayer();
        EList<Move> available = new BasicEList<Move>();
        Move m1 = TestFixtures.move(0, 0, 1, 2);
        available.add(m1);

        Move result = runWithInput(player, game, available, "a1->b3\n");

        assertNotNull(result);
        assertTrue(TestFixtures.hasMoveEqualTo(m1, result));
    }

    @Test
    void invalidInputsAreRejectedUntilValidMove() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        ConsolePlayer player = TestFixtures.F.createConsolePlayer();
        EList<Move> available = new BasicEList<Move>();
        Move m1 = TestFixtures.move(0, 0, 1, 2);
        available.add(m1);

        Move result = runWithInput(player, game, available,
                "not-a-move\na1->z9\na1->c3\na1->b3\n");

        assertNotNull(result);
        assertTrue(TestFixtures.hasMoveEqualTo(m1, result));
    }

    @Test
    void selectsSecondMoveWhenItIsEntered() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        ConsolePlayer player = TestFixtures.F.createConsolePlayer();
        EList<Move> available = new BasicEList<Move>();
        Move m1 = TestFixtures.move(0, 0, 1, 2);
        Move m2 = TestFixtures.move(2, 2, 1, 4);
        available.add(m1);
        available.add(m2);

        Move result = runWithInput(player, game, available, "c3->b5\n");

        assertNotNull(result);
        assertTrue(TestFixtures.hasMoveEqualTo(m2, result));
    }
}
