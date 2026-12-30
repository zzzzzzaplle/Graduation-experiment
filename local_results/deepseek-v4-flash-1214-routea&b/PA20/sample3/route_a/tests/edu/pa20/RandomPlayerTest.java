package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class RandomPlayerTest {

    @Test
    void nextMoveReturnsElementOfAvailableMoves() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        RandomPlayer player = TestFixtures.F.createRandomPlayer();
        EList<Move> available = new BasicEList<Move>();
        Move m1 = TestFixtures.move(0, 0, 1, 2);
        Move m2 = TestFixtures.move(2, 2, 1, 4);
        available.add(m1);
        available.add(m2);

        for (int i = 0; i < 20; i++) {
            Move result = player.nextMove(game, available);
            assertNotNull(result);
            assertTrue(TestFixtures.hasMoveEqualTo(m1, result)
                    || TestFixtures.hasMoveEqualTo(m2, result));
        }
    }

    @Test
    void nextMoveReturnsOnlyAvailableMove() {
        Player p1 = TestFixtures.player("P1", Color.RED);
        Player p2 = TestFixtures.player("P2", Color.BLUE);
        JesonMor game = TestFixtures.game(5, 0, p1, p2);
        RandomPlayer player = TestFixtures.F.createRandomPlayer();
        EList<Move> available = new BasicEList<Move>();
        Move only = TestFixtures.move(1, 1, 2, 3);
        available.add(only);

        Move result = player.nextMove(game, available);

        assertNotNull(result);
        assertTrue(TestFixtures.hasMoveEqualTo(only, result));
    }
}
