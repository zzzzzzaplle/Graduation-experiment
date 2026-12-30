package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class RandomPlayerSelectionScenarioTest {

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

    private static boolean sameCoordinates(Move a, Move b) {
        if (a == null || b == null) return false;
        return a.getSource().getX() == b.getSource().getX()
                && a.getSource().getY() == b.getSource().getY()
                && a.getDestination().getX() == b.getDestination().getX()
                && a.getDestination().getY() == b.getDestination().getY();
    }

    @Test
    public void testRandomPlayerAlwaysReturnsAnAvailableMove() {
        Pa20Factory f = Pa20Factory.eINSTANCE;
        RandomPlayer random = f.createRandomPlayer();
        random.setName("Randa");
        random.setColor(Color.BLUE);

        ConsolePlayer opponent = f.createConsolePlayer();
        opponent.setName("Other");
        opponent.setColor(Color.RED);

        BasicEList<Player> players = new BasicEList<>();
        players.add(random);
        players.add(opponent);
        Configuration config = f.createConfiguration();
        config.InitConfiguration(5, players, 0);

        JesonMor game = f.createJesonMor();
        game.setConfiguration(config);
        Piece[][] board = new Piece[5][5];
        game.setBoard(board);
        game.setCurrentPlayer(random);

        EList<Move> available = new BasicEList<>();
        Move m1 = move(0, 0, 1, 0);
        Move m2 = move(0, 0, 0, 1);
        Move m3 = move(0, 0, 2, 0);
        available.add(m1);
        available.add(m2);
        available.add(m3);

        for (int i = 0; i < 50; i++) {
            Move picked = random.nextMove(game, available);
            assertNotNull(picked);
            boolean found = false;
            for (Move candidate : available) {
                if (sameCoordinates(picked, candidate)) {
                    found = true;
                    break;
                }
            }
            assertTrue(found, "RandomPlayer must return an element of availableMoves");
        }
    }
}
