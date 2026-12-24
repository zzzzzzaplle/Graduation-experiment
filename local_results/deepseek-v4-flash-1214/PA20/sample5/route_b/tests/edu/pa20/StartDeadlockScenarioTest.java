package edu.pa20;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class StartDeadlockScenarioTest {

    private JesonMor game;
    private Configuration config;
    private ConsolePlayer p1;
    private RandomPlayer p2;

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
        config.InitConfiguration(3, players, 2);

        game = Pa20Factory.eINSTANCE.createJesonMor();
        game.setConfiguration(config);
        game.setBoard(config.getInitialBoard());
        game.setCurrentPlayer(p1);
        game.setNumMoves(0);
    }

    @Test
    public void deadlockWithHigherOpponentScoreReturnsOpponent() {
        p1.setScore(2);
        p2.setScore(5);

        Player winner = game.start();

        assertSame(p2, winner);
    }

    @Test
    public void deadlockWithTiedScoresReturnsCurrentPlayer() {
        p1.setScore(4);
        p2.setScore(4);

        Player winner = game.start();

        assertSame(p1, winner);
    }

    @Test
    public void deadlockWithHigherCurrentPlayerScoreReturnsCurrentPlayer() {
        p1.setScore(7);
        p2.setScore(3);

        Player winner = game.start();

        assertSame(p1, winner);
    }
}
