package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class RandomPlayerSelectionScenarioTest {

    @Test
    void randomPlayerAlwaysReturnsOneOfAvailableMoves() {
        Player p1 = ScenarioFixtures.randomPlayer("Randy", Color.GREEN);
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
        available.add(ScenarioFixtures.move(0, 0, 0, 2));
        available.add(ScenarioFixtures.move(0, 0, 1, 0));

        for (int i = 0; i < 50; i++) {
            Move chosen = p1.nextMove(game, available);
            assertNotNull(chosen);
            assertTrue(ScenarioFixtures.containsMove(available, chosen));
        }
    }

    @Test
    void randomPlayerReturnsTheOnlyAvailableMove() {
        Player p1 = ScenarioFixtures.randomPlayer("Randy", Color.GREEN);
        Player p2 = ScenarioFixtures.randomPlayer("Sam", Color.YELLOW);
        Configuration config = ScenarioFixtures.configuration(3, 0, p1, p2);
        Piece[][] board = ScenarioFixtures.emptyBoard(3);
        ScenarioFixtures.put(board, ScenarioFixtures.knight(p1), p1, 0, 0);
        ScenarioFixtures.put(board, ScenarioFixtures.knight(p2), p2, 2, 2);
        JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(board);

        Move only = ScenarioFixtures.move(0, 0, 1, 2);
        EList<Move> available = new BasicEList<Move>();
        available.add(only);

        Move chosen = p1.nextMove(game, available);
        assertNotNull(chosen);
        assertTrue(only.equal(chosen));
    }
}
