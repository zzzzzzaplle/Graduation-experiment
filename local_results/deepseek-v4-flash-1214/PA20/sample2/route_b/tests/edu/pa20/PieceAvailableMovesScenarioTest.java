package edu.pa20;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PieceAvailableMovesScenarioTest {

    private JesonMor game;
    private Configuration config;
    private ConsolePlayer p1;
    private RandomPlayer p2;

    private static Place place(int x, int y) {
        Place p = Pa20Factory.eINSTANCE.createPlace();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static Move move(int sx, int sy, int dx, int dy) {
        Move m = Pa20Factory.eINSTANCE.createMove();
        m.setSource(place(sx, sy));
        m.setDestination(place(dx, dy));
        return m;
    }

    private static boolean containsMove(EList<Move> moves, int sx, int sy, int dx, int dy) {
        Move expected = move(sx, sy, dx, dy);
        for (Move m : moves) {
            if (m.equal(expected)) return true;
        }
        return false;
    }

    @BeforeEach
    public void setUp() {
        p1 = Pa20Factory.eINSTANCE.createConsolePlayer();
        p1.setName("Alice");
        p1.setColor(Color.RED);
        p2 = Pa20Factory.eINSTANCE.createRandomPlayer();
        p2.setName("Bob");
        p2.setColor(Color.BLACK);

        EList<Player> players = new BasicEList<Player>();
        players.add(p1);
        players.add(p2);

        config = Pa20Factory.eINSTANCE.createConfiguration();
        config.InitConfiguration(5, players, 2);

        game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(config.getInitialBoard());
        game.setCurrentPlayer(p1);
        game.setNumMoves(0);
    }

    @Test
    public void knightReturnsOnlyInBoundLShapedMoves() {
        Knight knight = Pa20Factory.eINSTANCE.createKnight();
        knight.setPlayer(p1);
        game.getBoard()[1][1] = knight;

        EList<Move> moves = knight.getAvailableMoves(game, place(1, 1));

        assertEquals(4, moves.size());
        assertTrue(containsMove(moves, 1, 1, 3, 2));
        assertTrue(containsMove(moves, 1, 1, 3, 0));
        assertTrue(containsMove(moves, 1, 1, 2, 3));
        assertTrue(containsMove(moves, 1, 1, 0, 3));
        assertFalse(containsMove(moves, 1, 1, 2, 1));
    }

    @Test
    public void knightBlockedOnTwoSquareAxisAndRespectsProtection() {
        Knight knight = Pa20Factory.eINSTANCE.createKnight();
        knight.setPlayer(p1);
        game.getBoard()[2][2] = knight;

        Archer blocker = Pa20Factory.eINSTANCE.createArcher();
        blocker.setPlayer(p2);
        game.getBoard()[3][2] = blocker;

        EList<Move> moves = knight.getAvailableMoves(game, place(2, 2));
        assertEquals(6, moves.size());
        assertFalse(containsMove(moves, 2, 2, 4, 3));
        assertFalse(containsMove(moves, 2, 2, 4, 1));
        assertTrue(containsMove(moves, 2, 2, 0, 3));

        Archer captureTarget = Pa20Factory.eINSTANCE.createArcher();
        captureTarget.setPlayer(p2);
        game.getBoard()[0][3] = captureTarget;
        assertTrue(containsMove(moves, 2, 2, 0, 3));

        game.setNumMoves(0);
        EList<Move> protectedMoves = knight.getAvailableMoves(game, place(2, 2));
        assertEquals(5, protectedMoves.size());
        assertFalse(containsMove(protectedMoves, 2, 2, 0, 3));
        assertTrue(containsMove(protectedMoves, 2, 2, 0, 1));
    }

    @Test
    public void archerSlidesOnClearPathAndCapturesWithSingleScreen() {
        Archer archer = Pa20Factory.eINSTANCE.createArcher();
        archer.setPlayer(p1);
        game.getBoard()[0][0] = archer;

        EList<Move> openMoves = archer.getAvailableMoves(game, place(0, 0));
        assertEquals(8, openMoves.size());
        assertTrue(containsMove(openMoves, 0, 0, 4, 0));
        assertTrue(containsMove(openMoves, 0, 0, 0, 4));

        Archer screen = Pa20Factory.eINSTANCE.createArcher();
        screen.setPlayer(p1);
        game.getBoard()[2][0] = screen;
        Knight target = Pa20Factory.eINSTANCE.createKnight();
        target.setPlayer(p2);
        game.getBoard()[4][0] = target;

        game.setNumMoves(2);
        EList<Move> moves = archer.getAvailableMoves(game, place(0, 0));
        assertEquals(6, moves.size());
        assertTrue(containsMove(moves, 0, 0, 1, 0));
        assertFalse(containsMove(moves, 0, 0, 3, 0));
        assertTrue(containsMove(moves, 0, 0, 4, 0));

        game.setNumMoves(0);
        EList<Move> protectedMoves = archer.getAvailableMoves(game, place(0, 0));
        assertEquals(5, protectedMoves.size());
        assertFalse(containsMove(protectedMoves, 0, 0, 4, 0));
    }

    @Test
    public void playerMovesAggregateAllOwnedPiecesOnly() {
        Knight ownKnight = Pa20Factory.eINSTANCE.createKnight();
        ownKnight.setPlayer(p1);
        game.getBoard()[1][1] = ownKnight;

        Archer ownArcher = Pa20Factory.eINSTANCE.createArcher();
        ownArcher.setPlayer(p1);
        game.getBoard()[4][4] = ownArcher;

        Knight enemyKnight = Pa20Factory.eINSTANCE.createKnight();
        enemyKnight.setPlayer(p2);
        game.getBoard()[0][0] = enemyKnight;

        EList<Move> knightMoves = ownKnight.getAvailableMoves(game, place(1, 1));
        EList<Move> archerMoves = ownArcher.getAvailableMoves(game, place(4, 4));

        EList<Move> aggregated = game.getAvailableMoves(p1);
        assertEquals(knightMoves.size() + archerMoves.size(), aggregated.size());
        for (Move m : knightMoves) {
            assertTrue(containsMove(aggregated, m.getSource().getX(), m.getSource().getY(),
                    m.getDestination().getX(), m.getDestination().getY()));
        }
        for (Move m : archerMoves) {
            assertTrue(containsMove(aggregated, m.getSource().getX(), m.getSource().getY(),
                    m.getDestination().getX(), m.getDestination().getY()));
        }
        assertFalse(containsMove(aggregated, 0, 0, 2, 1));
    }
}
