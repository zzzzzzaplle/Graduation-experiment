package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class KnightMovementScenarioTest {

    private JesonMor newGame(Configuration config, Piece[][] board, int numMoves) {
        JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(board);
        game.setNumMoves(numMoves);
        return game;
    }

    @Test
    void knightMovesInLShapeWithinBoard() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Configuration config = ScenarioFixtures.configuration(5, 0, p1, p2);
        Piece[][] board = ScenarioFixtures.emptyBoard(5);
        Knight knight = ScenarioFixtures.knight(p1);
        ScenarioFixtures.put(board, knight, p1, 0, 0);
        JesonMor game = newGame(config, board, 0);
        Place source = ScenarioFixtures.place(0, 0);

        EList<Move> moves = knight.getAvailableMoves(game, source);

        assertNotNull(moves);
        assertEquals('K', knight.getLabel());
        assertEquals(2, moves.size());
        assertTrue(ScenarioFixtures.hasMove(moves, 0, 0, 1, 2));
        assertTrue(ScenarioFixtures.hasMove(moves, 0, 0, 2, 1));
        assertFalse(ScenarioFixtures.hasMove(moves, 0, 0, 1, 1));
        assertFalse(ScenarioFixtures.hasMove(moves, 0, 0, 2, 2));
    }

    @Test
    void knightIsBlockedByOrthogonalAdjacentPiece() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Configuration config = ScenarioFixtures.configuration(5, 0, p1, p2);
        Piece[][] board = ScenarioFixtures.emptyBoard(5);
        Knight knight = ScenarioFixtures.knight(p1);
        Archer blocker = ScenarioFixtures.archer(p1);
        ScenarioFixtures.put(board, knight, p1, 0, 0);
        ScenarioFixtures.put(board, blocker, p1, 1, 0);
        JesonMor game = newGame(config, board, 0);
        Place source = ScenarioFixtures.place(0, 0);

        EList<Move> moves = knight.getAvailableMoves(game, source);

        assertFalse(ScenarioFixtures.hasMove(moves, 0, 0, 2, 1));
        assertTrue(ScenarioFixtures.hasMove(moves, 0, 0, 1, 2));

        ScenarioFixtures.put(board, ScenarioFixtures.archer(p2), p2, 0, 1);
        EList<Move> blocked = knight.getAvailableMoves(game, source);
        assertTrue(blocked.isEmpty());
    }

    @Test
    void knightCannotLandOnFriendlyButCanCaptureOpponent() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Configuration config = ScenarioFixtures.configuration(5, 0, p1, p2);
        Piece[][] board = ScenarioFixtures.emptyBoard(5);
        Knight knight = ScenarioFixtures.knight(p1);
        ScenarioFixtures.put(board, knight, p1, 0, 0);
        ScenarioFixtures.put(board, ScenarioFixtures.archer(p1), p1, 1, 2);
        JesonMor game = newGame(config, board, 0);
        Place source = ScenarioFixtures.place(0, 0);

        EList<Move> friendlyMoves = knight.getAvailableMoves(game, source);
        assertFalse(ScenarioFixtures.hasMove(friendlyMoves, 0, 0, 1, 2));
        assertTrue(ScenarioFixtures.hasMove(friendlyMoves, 0, 0, 2, 1));

        ScenarioFixtures.put(board, ScenarioFixtures.archer(p2), p2, 1, 2);
        EList<Move> captureMoves = knight.getAvailableMoves(game, source);
        assertTrue(ScenarioFixtures.hasMove(captureMoves, 0, 0, 1, 2));
    }

    @Test
    void knightCaptureBlockedDuringProtectionPhase() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Configuration config = ScenarioFixtures.configuration(5, 3, p1, p2);
        Piece[][] board = ScenarioFixtures.emptyBoard(5);
        Knight knight = ScenarioFixtures.knight(p1);
        ScenarioFixtures.put(board, knight, p1, 0, 0);
        ScenarioFixtures.put(board, ScenarioFixtures.archer(p2), p2, 1, 2);
        JesonMor game = newGame(config, board, 0);
        Place source = ScenarioFixtures.place(0, 0);

        EList<Move> during = knight.getAvailableMoves(game, source);
        assertFalse(ScenarioFixtures.hasMove(during, 0, 0, 1, 2));
        assertTrue(ScenarioFixtures.hasMove(during, 0, 0, 2, 1));

        game.setNumMoves(3);
        EList<Move> after = knight.getAvailableMoves(game, source);
        assertTrue(ScenarioFixtures.hasMove(after, 0, 0, 1, 2));
    }
}
