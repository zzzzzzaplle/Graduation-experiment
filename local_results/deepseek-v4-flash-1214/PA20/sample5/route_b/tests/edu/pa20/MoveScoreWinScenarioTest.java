package edu.pa20;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MoveScoreWinScenarioTest {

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

    private ConsolePlayer p1;
    private RandomPlayer p2;
    private Configuration config;
    private JesonMor game;

    private void init(int protection) {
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
        config.InitConfiguration(5, players, protection);

        game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(config.getInitialBoard());
        game.setCurrentPlayer(p1);
        game.setNumMoves(0);
    }

    @Test
    public void movePieceMovesClearsAndIncrementsMoveCount() {
        init(2);
        Knight knight = Pa20Factory.eINSTANCE.createKnight();
        knight.setPlayer(p1);
        game.getBoard()[1][1] = knight;
        Archer target = Pa20Factory.eINSTANCE.createArcher();
        target.setPlayer(p2);
        game.getBoard()[3][2] = target;

        game.movePiece(move(1, 1, 3, 2));

        assertSame(knight, game.getPiece(3, 2));
        assertNull(game.getPiece(1, 1));
        assertEquals(1, game.getNumMoves());
        assertEquals(0, p1.getScore());
        assertEquals(0, p2.getScore());
    }

    @Test
    public void updateScoreAddsManhattanDistanceOnly() {
        init(2);
        Knight knight = Pa20Factory.eINSTANCE.createKnight();
        knight.setPlayer(p1);
        game.getBoard()[1][1] = knight;
        game.setNumMoves(1);

        game.updateScore(p1, knight, move(1, 1, 3, 2));

        assertEquals(3, p1.getScore());
        assertEquals(0, p2.getScore());
        assertEquals(1, game.getNumMoves());
        assertSame(knight, game.getPiece(1, 1));

        game.updateScore(p1, knight, move(1, 1, 0, 1));
        assertEquals(4, p1.getScore());
    }

    @Test
    public void knightLeavingCentralSquareWinsOnlyAfterProtection() {
        init(0);
        Knight knight = Pa20Factory.eINSTANCE.createKnight();
        knight.setPlayer(p1);
        game.getBoard()[2][2] = knight;
        Archer enemy = Pa20Factory.eINSTANCE.createArcher();
        enemy.setPlayer(p2);
        game.getBoard()[0][0] = enemy;

        Move offCenter = move(2, 2, 4, 3);
        game.movePiece(offCenter);
        assertEquals(1, game.getNumMoves());
        assertSame(p1, game.getWinner(p1, knight, offCenter));

        init(2);
        Knight protectedKnight = Pa20Factory.eINSTANCE.createKnight();
        protectedKnight.setPlayer(p1);
        game.getBoard()[2][2] = protectedKnight;
        Archer enemy2 = Pa20Factory.eINSTANCE.createArcher();
        enemy2.setPlayer(p2);
        game.getBoard()[0][0] = enemy2;
        Move protectedOff = move(2, 2, 4, 3);
        game.movePiece(protectedOff);
        assertEquals(1, game.getNumMoves());
        assertNull(game.getWinner(p1, protectedKnight, protectedOff));
    }

    @Test
    public void archerLeavingCentralSquareDoesNotWinIfOpponentRemains() {
        init(0);
        Archer archer = Pa20Factory.eINSTANCE.createArcher();
        archer.setPlayer(p1);
        game.getBoard()[2][2] = archer;
        Knight enemy = Pa20Factory.eINSTANCE.createKnight();
        enemy.setPlayer(p2);
        game.getBoard()[0][0] = enemy;

        Move archerMove = move(2, 2, 2, 4);
        game.movePiece(archerMove);
        assertNull(game.getWinner(p1, archer, archerMove));
    }

    @Test
    public void eliminatingLastOpponentPieceWinsWhenProtectionInactive() {
        init(0);
        Archer archer = Pa20Factory.eINSTANCE.createArcher();
        archer.setPlayer(p1);
        game.getBoard()[0][0] = archer;
        Archer screen = Pa20Factory.eINSTANCE.createArcher();
        screen.setPlayer(p1);
        game.getBoard()[1][0] = screen;
        Knight target = Pa20Factory.eINSTANCE.createKnight();
        target.setPlayer(p2);
        game.getBoard()[2][0] = target;

        Move capture = move(0, 0, 2, 0);
        game.movePiece(capture);
        assertSame(archer, game.getPiece(2, 0));
        assertSame(p1, game.getWinner(p1, archer, capture));
    }

    @Test
    public void eliminationDuringProtectionDoesNotWinAndUnrelatedKnightMoveDoesNotWin() {
        init(2);
        Archer archer = Pa20Factory.eINSTANCE.createArcher();
        archer.setPlayer(p1);
        game.getBoard()[0][0] = archer;
        Archer screen = Pa20Factory.eINSTANCE.createArcher();
        screen.setPlayer(p1);
        game.getBoard()[1][0] = screen;
        Knight target = Pa20Factory.eINSTANCE.createKnight();
        target.setPlayer(p2);
        game.getBoard()[2][0] = target;

        Move capture = move(0, 0, 2, 0);
        game.movePiece(capture);
        assertEquals(1, game.getNumMoves());
        assertNull(game.getWinner(p1, archer, capture));

        init(0);
        Archer enemy = Pa20Factory.eINSTANCE.createArcher();
        enemy.setPlayer(p2);
        game.getBoard()[0][0] = enemy;
        Knight knight = Pa20Factory.eINSTANCE.createKnight();
        knight.setPlayer(p1);
        game.getBoard()[1][1] = knight;
        Move normalJump = move(1, 1, 3, 2);
        game.movePiece(normalJump);
        assertNull(game.getWinner(p1, knight, normalJump));
    }
}
