package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class RuleValidationPipelineTest {

    private JesonMor gameWith(int size, int protection, int numMoves, Piece[][] board, Player... players) {
        Configuration config = ScenarioFixtures.configuration(size, protection, players);
        JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(board);
        game.setNumMoves(numMoves);
        return game;
    }

    @Test
    void nilAndBoundaryRulesRejectNilAndOffBoardMoves() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        JesonMor game = gameWith(5, 0, 0, ScenarioFixtures.emptyBoard(5), p1, p2);

        NilMoveRule nilRule = Pa20Factory.eINSTANCE.createNilMoveRule();
        OutOfBoundaryRule boundaryRule = Pa20Factory.eINSTANCE.createOutOfBoundaryRule();

        assertFalse(nilRule.validate(game, ScenarioFixtures.move(1, 1, 1, 1)));
        assertTrue(nilRule.validate(game, ScenarioFixtures.move(1, 1, 2, 1)));

        assertTrue(boundaryRule.validate(game, ScenarioFixtures.move(0, 0, 4, 4)));
        assertFalse(boundaryRule.validate(game, ScenarioFixtures.move(0, 0, 5, 0)));
        assertFalse(boundaryRule.validate(game, ScenarioFixtures.move(-1, 0, 2, 0)));
        assertFalse(boundaryRule.validate(game, ScenarioFixtures.move(0, 0, 0, -1)));
    }

    @Test
    void occupiedAndVacantRulesCheckSourceAndDestinationOccupancy() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Piece[][] board = ScenarioFixtures.emptyBoard(5);
        ScenarioFixtures.put(board, ScenarioFixtures.archer(p1), p1, 0, 0);
        ScenarioFixtures.put(board, ScenarioFixtures.archer(p1), p1, 1, 1);
        ScenarioFixtures.put(board, ScenarioFixtures.archer(p2), p2, 2, 0);
        JesonMor game = gameWith(5, 0, 0, board, p1, p2);

        OccupiedRule occupiedRule = Pa20Factory.eINSTANCE.createOccupiedRule();
        VacantRule vacantRule = Pa20Factory.eINSTANCE.createVacantRule();

        assertTrue(occupiedRule.validate(game, ScenarioFixtures.move(0, 0, 1, 0)));
        assertTrue(occupiedRule.validate(game, ScenarioFixtures.move(0, 0, 2, 0)));
        assertFalse(occupiedRule.validate(game, ScenarioFixtures.move(0, 0, 1, 1)));

        assertTrue(vacantRule.validate(game, ScenarioFixtures.move(0, 0, 1, 0)));
    }

    @Test
    void knightMoveAndBlockRulesValidateLShapeAndBlockingSquare() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Piece[][] board = ScenarioFixtures.emptyBoard(5);
        ScenarioFixtures.put(board, ScenarioFixtures.knight(p1), p1, 0, 0);
        JesonMor game = gameWith(5, 0, 0, board, p1, p2);

        KnightMoveRule moveRule = Pa20Factory.eINSTANCE.createKnightMoveRule();
        KnightBlockRule blockRule = Pa20Factory.eINSTANCE.createKnightBlockRule();

        assertTrue(moveRule.validate(game, ScenarioFixtures.move(0, 0, 2, 1)));
        assertTrue(moveRule.validate(game, ScenarioFixtures.move(0, 0, 1, 2)));
        assertFalse(moveRule.validate(game, ScenarioFixtures.move(0, 0, 0, 1)));
        assertFalse(moveRule.validate(game, ScenarioFixtures.move(0, 0, 1, 1)));

        assertTrue(blockRule.validate(game, ScenarioFixtures.move(0, 0, 2, 1)));
        ScenarioFixtures.put(board, ScenarioFixtures.archer(p2), p2, 1, 0);
        assertFalse(blockRule.validate(game, ScenarioFixtures.move(0, 0, 2, 1)));
        assertTrue(blockRule.validate(game, ScenarioFixtures.move(0, 0, 1, 2)));
        ScenarioFixtures.put(board, ScenarioFixtures.archer(p2), p2, 0, 1);
        assertFalse(blockRule.validate(game, ScenarioFixtures.move(0, 0, 1, 2)));
    }

    @Test
    void protectionRuleRejectsCapturesOnlyDuringProtectedMoves() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Piece[][] board = ScenarioFixtures.emptyBoard(5);
        ScenarioFixtures.put(board, ScenarioFixtures.archer(p1), p1, 0, 0);
        ScenarioFixtures.put(board, ScenarioFixtures.archer(p2), p2, 3, 0);
        JesonMor game = gameWith(5, 2, 0, board, p1, p2);

        FirstNMovesProtectionRule rule = Pa20Factory.eINSTANCE.createFirstNMovesProtectionRule();
        rule.setNumProtectedMoves(2);

        assertFalse(rule.validate(game, ScenarioFixtures.move(0, 0, 3, 0)));
        assertTrue(rule.validate(game, ScenarioFixtures.move(0, 0, 2, 0)));

        game.setNumMoves(1);
        assertFalse(rule.validate(game, ScenarioFixtures.move(0, 0, 3, 0)));

        game.setNumMoves(2);
        assertTrue(rule.validate(game, ScenarioFixtures.move(0, 0, 3, 0)));
    }

    @Test
    void archerMoveRuleRequiresOrthogonalPathAndScreenForCapture() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Piece[][] board = ScenarioFixtures.emptyBoard(5);
        ScenarioFixtures.put(board, ScenarioFixtures.archer(p1), p1, 0, 0);
        ScenarioFixtures.put(board, ScenarioFixtures.knight(p1), p1, 1, 0);
        ScenarioFixtures.put(board, ScenarioFixtures.archer(p2), p2, 3, 0);
        JesonMor game = gameWith(5, 0, 0, board, p1, p2);

        ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

        assertTrue(rule.validate(game, ScenarioFixtures.move(0, 0, 3, 0)));
        assertFalse(rule.validate(game, ScenarioFixtures.move(0, 0, 2, 0)));
        assertFalse(rule.validate(game, ScenarioFixtures.move(0, 0, 4, 0)));
        assertTrue(rule.validate(game, ScenarioFixtures.move(0, 0, 0, 4)));
        assertFalse(rule.validate(game, ScenarioFixtures.move(0, 0, 1, 1)));

        board[1][0] = null;
        assertFalse(rule.validate(game, ScenarioFixtures.move(0, 0, 3, 0)));
        assertTrue(rule.validate(game, ScenarioFixtures.move(0, 0, 2, 0)));
    }
}
