package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class LegalMoveAndExecutionScenarioTest {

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

    private static boolean contains(List<Move> moves, int sx, int sy, int dx, int dy) {
        for (Move m : moves) {
            Place s = m.getSource();
            Place d = m.getDestination();
            if (s.getX() == sx && s.getY() == sy && d.getX() == dx && d.getY() == dy) {
                return true;
            }
        }
        return false;
    }

    private static Piece[][] copyBoard(Piece[][] src) {
        int n = src.length;
        Piece[][] b = new Piece[n][n];
        for (int i = 0; i < n; i++) {
            System.arraycopy(src[i], 0, b[i], 0, n);
        }
        return b;
    }

    @Test
    public void testLegalMoveGenerationExecutionAndScoring() {
        Pa20Factory f = Pa20Factory.eINSTANCE;
        ConsolePlayer p1 = f.createConsolePlayer();
        p1.setName("Alice");
        p1.setColor(Color.WHITE);
        ConsolePlayer p2 = f.createConsolePlayer();
        p2.setName("Bob");
        p2.setColor(Color.BLACK);

        BasicEList<Player> players = new BasicEList<>();
        players.add(p1);
        players.add(p2);

        Configuration config = f.createConfiguration();
        config.InitConfiguration(5, players, 0);

        Knight knight = f.createKnight();
        knight.setPlayer(p1);
        Archer enemy = f.createArcher();
        enemy.setPlayer(p2);

        config.addInitialPiece(knight, 0, 0);
        config.addInitialPiece(enemy, 4, 4);

        JesonMor game = f.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(copyBoard(config.getInitialBoard()));
        game.setCurrentPlayer(p1);

        EList<Move> moves = game.getAvailableMoves(p1);
        assertTrue(contains(moves, 0, 0, 1, 2));
        assertTrue(contains(moves, 0, 0, 2, 1));

        Move chosen = move(0, 0, 1, 2);
        game.movePiece(chosen);

        assertNull(game.getPiece(0, 0));
        assertSame(knight, game.getPiece(1, 2));
        assertEquals(1, game.getNumMoves());
        assertEquals(3, p1.getScore());
        assertEquals(0, p2.getScore());

        assertNull(game.getWinner(p1, knight, chosen));
    }

    @Test
    public void testPieceLabels() {
        Pa20Factory f = Pa20Factory.eINSTANCE;
        assertEquals('K', f.createKnight().getLabel());
        assertEquals('A', f.createArcher().getLabel());
    }
}
