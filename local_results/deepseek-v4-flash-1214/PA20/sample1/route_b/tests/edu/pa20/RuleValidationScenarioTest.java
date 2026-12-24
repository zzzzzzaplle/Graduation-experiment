package edu.pa20;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class RuleValidationScenarioTest {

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

    private static Piece[][] copyBoard(Piece[][] src) {
        int n = src.length;
        Piece[][] b = new Piece[n][n];
        for (int i = 0; i < n; i++) {
            System.arraycopy(src[i], 0, b[i], 0, n);
        }
        return b;
    }

    private static JesonMor newGame(int size, Player p1, Player p2) {
        Pa20Factory f = Pa20Factory.eINSTANCE;
        BasicEList<Player> players = new BasicEList<>();
        players.add(p1);
        players.add(p2);
        Configuration config = f.createConfiguration();
        config.InitConfiguration(size, players, 0);
        JesonMor game = f.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(copyBoard(config.getInitialBoard()));
        game.setCurrentPlayer(p1);
        return game;
    }

    @Test
    public void testGlobalAndKnightRules() {
        Pa20Factory f = Pa20Factory.eINSTANCE;
        ConsolePlayer p1 = f.createConsolePlayer();
        p1.setName("Alice");
        p1.setColor(Color.WHITE);
        ConsolePlayer p2 = f.createConsolePlayer();
        p2.setName("Bob");
        p2.setColor(Color.BLACK);

        JesonMor game = newGame(5, p1, p2);
        Knight knight = f.createKnight();
        knight.setPlayer(p1);
        Archer blocker = f.createArcher();
        blocker.setPlayer(p2);
        game.getBoard()[0][0] = knight;
        game.getBoard()[0][1] = blocker;

        NilMoveRule nil = f.createNilMoveRule();
        assertFalse(nil.validate(game, move(0, 0, 0, 0)));
        assertTrue(nil.validate(game, move(0, 0, 1, 0)));

        OutOfBoundaryRule bound = f.createOutOfBoundaryRule();
        assertFalse(bound.validate(game, move(0, 0, -1, 0)));
        assertFalse(bound.validate(game, move(0, 0, 5, 0)));
        assertTrue(bound.validate(game, move(0, 0, 4, 4)));

        OccupiedRule occupied = f.createOccupiedRule();
        assertTrue(occupied.validate(game, move(0, 0, 1, 0)));
        assertFalse(occupied.validate(game, move(2, 2, 3, 2)));

        VacantRule vacant = f.createVacantRule();
        assertTrue(vacant.validate(game, move(0, 0, 1, 0)));
        assertFalse(vacant.validate(game, move(0, 0, 0, 1)));

        KnightMoveRule knightMove = f.createKnightMoveRule();
        assertTrue(knightMove.validate(game, move(0, 0, 1, 2)));
        assertFalse(knightMove.validate(game, move(0, 0, 2, 2)));

        KnightBlockRule knightBlock = f.createKnightBlockRule();
        assertFalse(knightBlock.validate(game, move(0, 0, 1, 2)),
                "leg square (0,1) is occupied");
        assertTrue(knightBlock.validate(game, move(0, 0, 2, 1)),
                "leg square (1,0) is empty");
        assertTrue(knightBlock.validate(game, move(0, 0, 1, 1)),
                "non L-shaped move not subject to block rule");
    }

    @Test
    public void testArcherMoveRule() {
        Pa20Factory f = Pa20Factory.eINSTANCE;
        ConsolePlayer p1 = f.createConsolePlayer();
        p1.setName("Alice");
        p1.setColor(Color.WHITE);
        ConsolePlayer p2 = f.createConsolePlayer();
        p2.setName("Bob");
        p2.setColor(Color.BLACK);

        JesonMor game = newGame(5, p1, p2);
        Archer archer = f.createArcher();
        archer.setPlayer(p1);
        Knight screen = f.createKnight();
        screen.setPlayer(p2);
        Archer target = f.createArcher();
        target.setPlayer(p2);
        game.getBoard()[0][0] = archer;
        game.getBoard()[1][0] = screen;
        game.getBoard()[3][0] = target;

        ArcherMoveRule rule = f.createArcherMoveRule();
        assertTrue(rule.validate(game, move(0, 0, 0, 2)), "clear vertical path");
        assertTrue(rule.validate(game, move(0, 0, 0, 1)), "adjacent empty orthogonal");
        assertFalse(rule.validate(game, move(0, 0, 2, 0)), "blocked non-capture path");
        assertTrue(rule.validate(game, move(0, 0, 3, 0)), "capture over exactly one screen");
        assertFalse(rule.validate(game, move(0, 0, 1, 1)), "diagonal is not orthogonal");
        assertFalse(rule.validate(game, move(0, 0, 4, 0)), "two pieces between disqualify capture");

        JesonMor gameTwoScreens = newGame(5, p1, p2);
        gameTwoScreens.getBoard()[0][0] = archer;
        gameTwoScreens.getBoard()[1][0] = screen;
        gameTwoScreens.getBoard()[2][0] = screen;
        gameTwoScreens.getBoard()[3][0] = target;
        assertFalse(rule.validate(gameTwoScreens, move(0, 0, 3, 0)),
                "capture requires exactly one screen");
    }
}
