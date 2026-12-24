package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class ArcherMovementScenarioTest {

    private JesonMor newGame(Configuration config, Piece[][] board, int numMoves) {
        JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(board);
        game.setNumMoves(numMoves);
        return game;
    }

    @Test
    void archerSlidesOrthogonallyAlongClearPaths() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Configuration config = ScenarioFixtures.configuration(5, 0, p1, p2);
        Piece[][] board = ScenarioFixtures.emptyBoard(5);
        Archer archer = ScenarioFixtures.archer(p1);
        ScenarioFixtures.put(board, archer, p1, 0, 0);
        JesonMor game = newGame(config, board, 0);
        Place source = ScenarioFixtures.place(0, 0);

        EList<Move> moves = archer.getAvailableMoves(game, source);

        assertNotNull(moves);
        assertEquals('A', archer.getLabel());
        assertTrue(ScenarioFixtures.hasMove(moves, 0, 0, 4, 0));
        assertTrue(ScenarioFixtures.hasMove(moves, 0, 0, 0, 4));
        assertTrue(ScenarioFixtures.hasMove(moves, 0, 0, 1, 0));
        assertFalse(ScenarioFixtures.hasMove(moves, 0, 0, 0, 0));
        assertFalse(ScenarioFixtures.hasMove(moves, 0, 0, 5, 0));
        assertFalse(ScenarioFixtures.hasMove(moves, 0, 0, 1, 1));
    }

    @Test
    void captureNeedsExactlyOneScreenBetweenSourceAndDestination() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Configuration config = ScenarioFixtures.configuration(5, 0, p1, p2);
        Piece[][] board = ScenarioFixtures.emptyBoard(5);
        Archer archer = ScenarioFixtures.archer(p1);
        Knight screen = ScenarioFixtures.knight(p1);
        Archer target = ScenarioFixtures.archer(p2);
        ScenarioFixtures.put(board, archer, p1, 0, 0);
        ScenarioFixtures.put(board, screen, p1, 1, 0);
        ScenarioFixtures.put(board, target, p2, 3, 0);
        JesonMor game = newGame(config, board, 0);
        Place source = ScenarioFixtures.place(0, 0);

        EList<Move> moves = archer.getAvailableMoves(game, source);

        assertTrue(ScenarioFixtures.hasMove(moves, 0, 0, 3, 0));
        assertFalse(ScenarioFixtures.hasMove(moves, 0, 0, 1, 0));
        assertFalse(ScenarioFixtures.hasMove(moves, 0, 0, 2, 0));
        assertFalse(ScenarioFixtures.hasMove(moves, 0, 0, 4, 0));
        assertTrue(ScenarioFixtures.hasMove(moves, 0, 0, 0, 4));
    }

    @Test
    void captureWithoutScreenIsIllegal() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Configuration config = ScenarioFixtures.configuration(5, 0, p1, p2);
        Piece[][] board = ScenarioFixtures.emptyBoard(5);
        Archer archer = ScenarioFixtures.archer(p1);
        Archer target = ScenarioFixtures.archer(p2);
        ScenarioFixtures.put(board, archer, p1, 0, 0);
        ScenarioFixtures.put(board, target, p2, 3, 0);
        JesonMor game = newGame(config, board, 0);
        Place source = ScenarioFixtures.place(0, 0);

        EList<Move> moves = archer.getAvailableMoves(game, source);

        assertFalse(ScenarioFixtures.hasMove(moves, 0, 0, 3, 0));
        assertFalse(ScenarioFixtures.hasMove(moves, 0, 0, 4, 0));
        assertTrue(ScenarioFixtures.hasMove(moves, 0, 0, 2, 0));
    }

    @Test
    void protectionPhaseDisablesScreenCaptureUntilMovesElapsed() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Configuration config = ScenarioFixtures.configuration(5, 2, p1, p2);
        Piece[][] board = ScenarioFixtures.emptyBoard(5);
        Archer archer = ScenarioFixtures.archer(p1);
        Knight screen = ScenarioFixtures.knight(p1);
        Archer target = ScenarioFixtures.archer(p2);
        ScenarioFixtures.put(board, archer, p1, 0, 0);
        ScenarioFixtures.put(board, screen, p1, 1, 0);
        ScenarioFixtures.put(board, target, p2, 3, 0);
        JesonMor game = newGame(config, board, 0);
        Place source = ScenarioFixtures.place(0, 0);

        EList<Move> duringProtection = archer.getAvailableMoves(game, source);
        assertFalse(ScenarioFixtures.hasMove(duringProtection, 0, 0, 3, 0));
        assertTrue(ScenarioFixtures.hasMove(duringProtection, 0, 0, 0, 4));

        game.setNumMoves(2);
        EList<Move> afterProtection = archer.getAvailableMoves(game, source);
        assertTrue(ScenarioFixtures.hasMove(afterProtection, 0, 0, 3, 0));
    }
}
