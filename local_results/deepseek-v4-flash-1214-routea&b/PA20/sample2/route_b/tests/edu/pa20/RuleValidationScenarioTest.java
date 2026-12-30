package edu.pa20;

import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.BasicEList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RuleValidationScenarioTest {

    private JesonMor game;
    private Configuration config;
    private ConsolePlayer p1;
    private RandomPlayer p2;
    private Knight knight;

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

        knight = Pa20Factory.eINSTANCE.createKnight();
        knight.setPlayer(p1);
        game.getBoard()[1][1] = knight;
    }

    @Test
    public void nilMoveRuleRejectsSameSquareAndAcceptsDistinctSquares() {
        NilMoveRule rule = Pa20Factory.eINSTANCE.createNilMoveRule();
        assertFalse(rule.validate(game, move(1, 1, 1, 1)));
        assertTrue(rule.validate(game, move(1, 1, 2, 1)));
    }

    @Test
    public void outOfBoundaryRuleChecksAllFourCoordinates() {
        OutOfBoundaryRule rule = Pa20Factory.eINSTANCE.createOutOfBoundaryRule();
        assertTrue(rule.validate(game, move(1, 1, 4, 4)));
        assertFalse(rule.validate(game, move(1, 1, 5, 4)));
        assertFalse(rule.validate(game, move(-1, 1, 2, 2)));
        assertFalse(rule.validate(game, move(1, 1, 2, -1)));
    }

    @Test
    public void occupiedAndVacantRulesCheckSourceAndDestinationOwnership() {
        OccupiedRule occupied = Pa20Factory.eINSTANCE.createOccupiedRule();
        VacantRule vacant = Pa20Factory.eINSTANCE.createVacantRule();

        assertTrue(occupied.validate(game, move(1, 1, 2, 3)));
        assertFalse(occupied.validate(game, move(0, 0, 2, 3)));

        Knight friendly = Pa20Factory.eINSTANCE.createKnight();
        friendly.setPlayer(p1);
        game.getBoard()[2][3] = friendly;
        assertFalse(vacant.validate(game, move(1, 1, 2, 3)));

        Archer enemy = Pa20Factory.eINSTANCE.createArcher();
        enemy.setPlayer(p2);
        game.getBoard()[2][3] = enemy;
        assertTrue(vacant.validate(game, move(1, 1, 2, 3)));
    }

    @Test
    public void knightGeometryAndBlockingRules() {
        KnightMoveRule moveRule = Pa20Factory.eINSTANCE.createKnightMoveRule();
        KnightBlockRule blockRule = Pa20Factory.eINSTANCE.createKnightBlockRule();

        assertTrue(moveRule.validate(game, move(1, 1, 3, 2)));
        assertTrue(moveRule.validate(game, move(1, 1, 2, 3)));
        assertFalse(moveRule.validate(game, move(1, 1, 2, 1)));

        Move lMove = move(1, 1, 3, 2);
        assertTrue(blockRule.validate(game, lMove));

        Archer blocker = Pa20Factory.eINSTANCE.createArcher();
        blocker.setPlayer(p2);
        game.getBoard()[2][1] = blocker;
        assertFalse(blockRule.validate(game, lMove));
        assertTrue(blockRule.validate(game, move(1, 1, 2, 3)));
    }

    @Test
    public void protectionRuleForbidsCapturesOnlyWhileActive() {
        FirstNMovesProtectionRule rule = Pa20Factory.eINSTANCE.createFirstNMovesProtectionRule();
        rule.setNumProtectedMoves(2);

        Archer enemy = Pa20Factory.eINSTANCE.createArcher();
        enemy.setPlayer(p2);
        game.getBoard()[3][1] = enemy;

        game.setNumMoves(0);
        assertFalse(rule.validate(game, move(1, 1, 3, 1)));
        assertTrue(rule.validate(game, move(1, 1, 2, 1)));

        game.setNumMoves(2);
        assertTrue(rule.validate(game, move(1, 1, 3, 1)));
    }

    @Test
    public void archerMoveRuleRequiresClearPathOrSingleScreen() {
        ArcherMoveRule rule = Pa20Factory.eINSTANCE.createArcherMoveRule();
        game.getBoard()[1][1] = null;
        Archer archer = Pa20Factory.eINSTANCE.createArcher();
        archer.setPlayer(p1);
        game.getBoard()[0][0] = archer;

        assertTrue(rule.validate(game, move(0, 0, 4, 0)));
        assertFalse(rule.validate(game, move(0, 0, 2, 1)));

        Archer screen = Pa20Factory.eINSTANCE.createArcher();
        screen.setPlayer(p1);
        game.getBoard()[2][0] = screen;
        assertFalse(rule.validate(game, move(0, 0, 4, 0)));

        Knight target = Pa20Factory.eINSTANCE.createKnight();
        target.setPlayer(p2);
        game.getBoard()[4][0] = target;
        assertTrue(rule.validate(game, move(0, 0, 4, 0)));
    }
}
