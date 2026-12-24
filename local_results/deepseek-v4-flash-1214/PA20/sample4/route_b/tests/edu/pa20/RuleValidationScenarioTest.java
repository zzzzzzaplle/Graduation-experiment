package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class RuleValidationScenarioTest
{
    private static Place place(int x, int y)
    {
        Place p = Pa20Factory.eINSTANCE.createPlace();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static Move mkMove(int sx, int sy, int dx, int dy)
    {
        Move m = Pa20Factory.eINSTANCE.createMove();
        m.setSource(place(sx, sy));
        m.setDestination(place(dx, dy));
        return m;
    }

    private static RandomPlayer player(String name, Color color)
    {
        RandomPlayer p = Pa20Factory.eINSTANCE.createRandomPlayer();
        p.setName(name);
        p.setColor(color);
        return p;
    }

    private static Piece[][] emptyBoard(int size)
    {
        return new Piece[size][size];
    }

    private static JesonMor newGame(int size, int protection, Player p1, Player p2)
    {
        Configuration c = Pa20Factory.eINSTANCE.createConfiguration();
        EList<Player> players = new BasicEList<Player>();
        players.add(p1);
        players.add(p2);
        c.InitConfiguration(size, players, protection);

        JesonMor g = Pa20Factory.eINSTANCE.createJesonMor();
        g.setConfiguration(c);
        g.setCurrentPlayer(p1);
        g.setNumMoves(0);
        return g;
    }

    @Test
    public void globalAndPieceSpecificRulesValidateBoardState()
    {
        RandomPlayer p1 = player("P1", Color.RED);
        RandomPlayer p2 = player("P2", Color.BLUE);
        JesonMor g = newGame(5, 2, p1, p2);

        Knight knight = Pa20Factory.eINSTANCE.createKnight();
        knight.setPlayer(p1);
        Archer ownArcher = Pa20Factory.eINSTANCE.createArcher();
        ownArcher.setPlayer(p1);
        Archer enemyArcher = Pa20Factory.eINSTANCE.createArcher();
        enemyArcher.setPlayer(p2);

        Piece[][] board = emptyBoard(5);
        board[0][0] = knight;
        board[1][0] = ownArcher;
        board[3][0] = enemyArcher;
        g.setBoard(board);

        VacantRule vacant = Pa20Factory.eINSTANCE.createVacantRule();
        OutOfBoundaryRule outOfBoundary = Pa20Factory.eINSTANCE.createOutOfBoundaryRule();
        OccupiedRule occupied = Pa20Factory.eINSTANCE.createOccupiedRule();
        NilMoveRule nilMove = Pa20Factory.eINSTANCE.createNilMoveRule();
        KnightMoveRule knightMove = Pa20Factory.eINSTANCE.createKnightMoveRule();
        KnightBlockRule knightBlock = Pa20Factory.eINSTANCE.createKnightBlockRule();
        FirstNMovesProtectionRule protectionRule = Pa20Factory.eINSTANCE.createFirstNMovesProtectionRule();

        assertFalse(vacant.validate(g, mkMove(0, 0, 1, 0)));
        assertTrue(vacant.validate(g, mkMove(0, 0, 1, 2)));

        assertFalse(outOfBoundary.validate(g, mkMove(0, 0, 5, 0)));
        assertFalse(outOfBoundary.validate(g, mkMove(-1, 0, 0, 0)));
        assertTrue(outOfBoundary.validate(g, mkMove(0, 0, 4, 4)));

        assertTrue(occupied.validate(g, mkMove(0, 0, 1, 2)));
        assertFalse(occupied.validate(g, mkMove(4, 4, 1, 2)));

        assertFalse(nilMove.validate(g, mkMove(0, 0, 0, 0)));
        assertTrue(nilMove.validate(g, mkMove(0, 0, 1, 2)));

        assertTrue(knightMove.validate(g, mkMove(0, 0, 1, 2)));
        assertFalse(knightMove.validate(g, mkMove(0, 0, 1, 1)));
        assertFalse(knightMove.validate(g, mkMove(0, 0, 2, 0)));

        assertFalse(knightBlock.validate(g, mkMove(0, 0, 2, 1)));
        assertTrue(knightBlock.validate(g, mkMove(0, 0, 1, 2)));

        protectionRule.setNumProtectedMoves(2);
        g.setNumMoves(0);
        assertFalse(protectionRule.validate(g, mkMove(0, 0, 3, 0)));
        assertTrue(protectionRule.validate(g, mkMove(0, 0, 4, 4)));

        g.setNumMoves(1);
        assertFalse(protectionRule.validate(g, mkMove(0, 0, 3, 0)));

        g.setNumMoves(2);
        assertTrue(protectionRule.validate(g, mkMove(0, 0, 3, 0)));
    }

    @Test
    public void archerMoveRuleEnforcesClearPathsAndSingleScreenCapture()
    {
        RandomPlayer p1 = player("P1", Color.RED);
        RandomPlayer p2 = player("P2", Color.BLUE);
        JesonMor g = newGame(5, 0, p1, p2);

        Archer archer = Pa20Factory.eINSTANCE.createArcher();
        archer.setPlayer(p1);
        Archer screen = Pa20Factory.eINSTANCE.createArcher();
        screen.setPlayer(p2);
        Archer target = Pa20Factory.eINSTANCE.createArcher();
        target.setPlayer(p2);

        Piece[][] board = emptyBoard(5);
        board[0][0] = archer;
        board[1][0] = screen;
        board[3][0] = target;
        g.setBoard(board);

        ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();

        assertTrue(rule.validate(g, mkMove(0, 0, 0, 4)));
        assertFalse(rule.validate(g, mkMove(0, 0, 2, 0)));
        assertTrue(rule.validate(g, mkMove(0, 0, 3, 0)));
        assertFalse(rule.validate(g, mkMove(0, 0, 1, 0)));
        assertFalse(rule.validate(g, mkMove(0, 0, 1, 1)));

        Archer secondScreen = Pa20Factory.eINSTANCE.createArcher();
        secondScreen.setPlayer(p2);
        board[2][0] = secondScreen;
        assertFalse(rule.validate(g, mkMove(0, 0, 3, 0)));
    }
}
