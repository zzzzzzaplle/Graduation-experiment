package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class MoveScoreAndAggregationScenarioTest {

    @Test
    void movePieceUpdatesBoardAndUpdateScoreAddsManhattanDistance() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Configuration config = ScenarioFixtures.configuration(5, 0, p1, p2);
        Piece[][] board = ScenarioFixtures.emptyBoard(5);
        Archer archer = ScenarioFixtures.archer(p1);
        Archer other = ScenarioFixtures.archer(p2);
        ScenarioFixtures.put(board, archer, p1, 0, 0);
        ScenarioFixtures.put(board, other, p2, 4, 4);
        JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(board);
        Move move = ScenarioFixtures.move(0, 0, 0, 3);

        game.movePiece(move);

        assertNull(game.getPiece(0, 0));
        assertSame(archer, game.getPiece(0, 3));
        assertSame(other, game.getPiece(4, 4));

        game.updateScore(p1, archer, move);
        assertEquals(3, p1.getScore());
        game.updateScore(p1, archer, move);
        assertEquals(6, p1.getScore());
    }

    @Test
    void movePieceReplacesCapturedDestinationPiece() {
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
        JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(board);
        Move move = ScenarioFixtures.move(0, 0, 3, 0);

        game.movePiece(move);

        assertNull(game.getPiece(0, 0));
        assertSame(archer, game.getPiece(3, 0));
        assertSame(screen, game.getPiece(1, 0));
    }

    @Test
    void getAvailableMovesAggregatesAllOwnPiecesOnly() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Configuration config = ScenarioFixtures.configuration(5, 2, p1, p2);
        Piece[][] board = ScenarioFixtures.emptyBoard(5);
        Archer ownArcher = ScenarioFixtures.archer(p1);
        Knight ownKnight = ScenarioFixtures.knight(p1);
        Archer enemyArcher = ScenarioFixtures.archer(p2);
        ScenarioFixtures.put(board, ownArcher, p1, 0, 0);
        ScenarioFixtures.put(board, ownKnight, p1, 4, 4);
        ScenarioFixtures.put(board, enemyArcher, p2, 0, 4);
        JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(board);
        game.setNumMoves(0);

        EList<Move> archerMoves = ownArcher.getAvailableMoves(game, ScenarioFixtures.place(0, 0));
        EList<Move> knightMoves = ownKnight.getAvailableMoves(game, ScenarioFixtures.place(4, 4));
        EList<Move> allMoves = game.getAvailableMoves(p1);

        assertNotNull(archerMoves);
        assertNotNull(knightMoves);
        assertNotNull(allMoves);
        assertFalse(archerMoves.isEmpty());
        assertFalse(knightMoves.isEmpty());
        assertEquals(archerMoves.size() + knightMoves.size(), allMoves.size());
        for (Move m : archerMoves) {
            assertTrue(ScenarioFixtures.containsMove(allMoves, m));
            assertEquals(0, m.getSource().getX());
            assertEquals(0, m.getSource().getY());
        }
        for (Move m : knightMoves) {
            assertTrue(ScenarioFixtures.containsMove(allMoves, m));
            assertEquals(4, m.getSource().getX());
            assertEquals(4, m.getSource().getY());
        }
    }
}
