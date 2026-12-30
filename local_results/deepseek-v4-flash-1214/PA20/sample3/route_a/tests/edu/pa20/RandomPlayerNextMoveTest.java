package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class RandomPlayerNextMoveTest {

    @Test
    void test16_random_player_next_move_01_several_moves() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        RandomPlayer random = Pa20Factory.eINSTANCE.createRandomPlayer();
        EList<Move> available = TestSupport.moveList(
                TestSupport.move(0, 0, 1, 0),
                TestSupport.move(0, 0, 2, 0),
                TestSupport.move(1, 1, 2, 2));

        Move chosen = random.nextMove(game, available);

        assertNotNull(chosen, "returned move is non-null");
        assertTrue(TestSupport.containsMove(available, chosen),
                "returned move equals one of the elements of availableMoves");
    }

    @Test
    void test16_random_player_next_move_02_single_move() {
        Player p1 = TestSupport.newPlayer("p1", Color.BLACK, 0);
        Player p2 = TestSupport.newPlayer("p2", Color.WHITE, 0);
        JesonMor game = TestSupport.newGame(5, 0, p1, p2);
        RandomPlayer random = Pa20Factory.eINSTANCE.createRandomPlayer();
        Move only = TestSupport.move(1, 1, 2, 1);
        EList<Move> available = TestSupport.moveList(only);

        Move chosen = random.nextMove(game, available);

        assertTrue(chosen != null && chosen.equal(only),
                "returned move equals the only element of availableMoves");
    }
}
