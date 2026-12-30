package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class RandomPlayerTest extends BaseTest {

    private JesonMor validGame() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        return newGame(newConfiguration(5, 0, p1, p2));
    }

    @Test
    void returnsTheOnlyAvailableMove() {
        RandomPlayer player = (RandomPlayer) newRandomPlayer("P1", Color.RED);
        JesonMor game = validGame();
        Move only = move(1, 1, 2, 1);
        EList<Move> available = moveList(only);

        Move result = player.nextMove(game, available);

        assertNotNull(result);
        assertTrue(only.equal(result));
    }

    @Test
    void alwaysReturnsAnElementOfAvailableMoves() {
        RandomPlayer player = (RandomPlayer) newRandomPlayer("P1", Color.RED);
        JesonMor game = validGame();
        EList<Move> available = moveList(
                move(0, 0, 1, 2),
                move(2, 2, 3, 4),
                move(4, 4, 2, 3));

        Set<String> seen = new HashSet<String>();
        for (int i = 0; i < 120; i++) {
            Move result = player.nextMove(game, available);
            assertNotNull(result);
            boolean found = false;
            for (Move candidate : available) {
                if (candidate.equal(result)) {
                    found = true;
                    break;
                }
            }
            assertTrue(found, "Returned move is not part of availableMoves");
            seen.add(result.getSource().getX() + "," + result.getSource().getY() + "->"
                    + result.getDestination().getX() + "," + result.getDestination().getY());
        }
        assertTrue(seen.size() > 1, "Random selection should not always return the same move");
    }

    @Test
    void doesNotModifyGameState() {
        Player p1 = newRandomPlayer("P1", Color.RED);
        Player p2 = newRandomPlayer("P2", Color.BLUE);
        Configuration c = newConfiguration(5, 0, p1, p2);
        Knight k = newKnight(p1);
        c.addInitialPiece(k, 0, 0);
        JesonMor game = newGame(c);
        RandomPlayer player = (RandomPlayer) newRandomPlayer("R", Color.GREEN);
        EList<Move> available = moveList(move(0, 0, 2, 1), move(0, 0, 1, 2));
        game.setNumMoves(3);

        player.nextMove(game, available);

        assertEquals(3, game.getNumMoves());
        assertSame(k, game.getPiece(0, 0));
        assertEquals(0, p1.getScore());
        assertEquals(0, p2.getScore());
    }
}
