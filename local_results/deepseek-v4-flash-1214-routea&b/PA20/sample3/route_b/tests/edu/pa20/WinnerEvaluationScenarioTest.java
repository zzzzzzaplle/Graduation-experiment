package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class WinnerEvaluationScenarioTest {

    @Test
    void protectionPhaseSuppressesKnightOffCenterWin() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Configuration config = ScenarioFixtures.configuration(5, 2, p1, p2);
        JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(config);
        Piece[][] board = ScenarioFixtures.emptyBoard(5);
        Knight knight = ScenarioFixtures.knight(p1);
        Archer opponent = ScenarioFixtures.archer(p2);
        ScenarioFixtures.put(board, knight, p1, 0, 1);
        ScenarioFixtures.put(board, opponent, p2, 4, 4);
        game.setBoard(board);
        Move move = ScenarioFixtures.move(2, 2, 0, 1);

        game.setNumMoves(1);
        assertNull(game.getWinner(p1, knight, move));

        game.setNumMoves(2);
        assertSame(p1, game.getWinner(p1, knight, move));
    }

    @Test
    void opponentEliminatedDuringProtectionDoesNotWin() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Configuration config = ScenarioFixtures.configuration(5, 2, p1, p2);
        JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(config);
        Piece[][] board = ScenarioFixtures.emptyBoard(5);
        Archer archer = ScenarioFixtures.archer(p1);
        ScenarioFixtures.put(board, archer, p1, 2, 0);
        game.setBoard(board);
        Move move = ScenarioFixtures.move(0, 0, 2, 0);

        game.setNumMoves(1);
        assertNull(game.getWinner(p1, archer, move));

        game.setNumMoves(2);
        assertSame(p1, game.getWinner(p1, archer, move));
    }

    @Test
    void knightMovingOntoCenterIsNotAWin() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Configuration config = ScenarioFixtures.configuration(5, 0, p1, p2);
        JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(config);
        Piece[][] board = ScenarioFixtures.emptyBoard(5);
        Knight knight = ScenarioFixtures.knight(p1);
        Archer opponent = ScenarioFixtures.archer(p2);
        ScenarioFixtures.put(board, knight, p1, 2, 2);
        ScenarioFixtures.put(board, opponent, p2, 4, 4);
        game.setBoard(board);
        game.setNumMoves(1);
        Move move = ScenarioFixtures.move(0, 3, 2, 2);
        assertNull(game.getWinner(p1, knight, move));
    }

    @Test
    void archerLeavingCenterIsNotAWin() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Configuration config = ScenarioFixtures.configuration(5, 0, p1, p2);
        JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(config);
        Piece[][] board = ScenarioFixtures.emptyBoard(5);
        Archer archer = ScenarioFixtures.archer(p1);
        Archer opponent = ScenarioFixtures.archer(p2);
        ScenarioFixtures.put(board, archer, p1, 2, 0);
        ScenarioFixtures.put(board, opponent, p2, 4, 4);
        game.setBoard(board);
        game.setNumMoves(1);
        Move move = ScenarioFixtures.move(2, 2, 2, 0);
        assertNull(game.getWinner(p1, archer, move));
    }

    @Test
    void ordinaryMoveWithBothPlayersRemainingHasNoWinner() {
        Player p1 = ScenarioFixtures.consolePlayer("Alice", Color.RED);
        Player p2 = ScenarioFixtures.consolePlayer("Bob", Color.BLUE);
        Configuration config = ScenarioFixtures.configuration(5, 0, p1, p2);
        JesonMor game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(config);
        Piece[][] board = ScenarioFixtures.emptyBoard(5);
        Archer archer = ScenarioFixtures.archer(p1);
        Archer opponent = ScenarioFixtures.archer(p2);
        ScenarioFixtures.put(board, archer, p1, 2, 0);
        ScenarioFixtures.put(board, opponent, p2, 4, 4);
        game.setBoard(board);
        game.setNumMoves(3);
        Move move = ScenarioFixtures.move(0, 0, 2, 0);
        assertNull(game.getWinner(p1, archer, move));
    }
}
