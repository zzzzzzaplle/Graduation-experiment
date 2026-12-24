package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Scanner;
import java.util.Stack;

import org.junit.jupiter.api.Test;

/**
 * Scenario 06: direction deltas, terminal input command mapping and board rendering.
 */
public class InputRenderingDirectionsScenarioTest {

    private static final String TWO_PLAYER_MAP = String.join("\n",
            "-1",
            "#######",
            "#..B..#",
            "#A.a.b#",
            "#.@.@.#",
            "#######");

    private static final String PUSH_MAP = String.join("\n",
            "-1",
            "#####",
            "#Aa@#",
            "#####");

    private final Pa22Factory factory = Pa22Factory.eINSTANCE;

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static GameState stateFromMap(GameMap map) {
        GameState state = Pa22Factory.eINSTANCE.createGameState();
        state.setUndoQuota(map.getUndoLimit());
        state.setBoardWidth(map.getMaxWidth());
        state.setBoardHeight(map.getMaxHeight());
        state.getDestinations().addAll(map.getDestinations());
        state.setEntities(new HashMap<>(map.getMap()));
        state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
        state.setHistory(new Stack<>());
        return state;
    }

    private static String renderToString(GameState state) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TerminalRenderingEngine engine = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
        engine.setOutputStream(new PrintStream(out, true, StandardCharsets.UTF_8));
        engine.render(state);
        return out.toString(StandardCharsets.UTF_8);
    }

    private static String[] lines(String output) {
        return output.split("\\R");
    }

    @Test
    public void directionNextPositionDeltasDoNotMutateInput() {
        Position origin = pos(2, 3);

        Position up = factory.createUp().nextPosition(origin);
        Position down = factory.createDown().nextPosition(origin);
        Position left = factory.createLeft().nextPosition(origin);
        Position right = factory.createRight().nextPosition(origin);

        assertEquals(pos(2, 2), up);
        assertEquals(pos(2, 4), down);
        assertEquals(pos(1, 3), left);
        assertEquals(pos(3, 3), right);
        assertEquals(pos(2, 3), origin);
    }

    @Test
    public void fetchActionMapsCommandsCaseInsensitively() {
        String input = "w\nA\ns\nd\nr\nk\nH\nj\nl\nu\nEXIT\n?\n";
        TerminalInputEngine engine = factory.createTerminalInputEngine();
        engine.setTerminalScanner(new Scanner(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8))));

        assertAction(engine.fetchAction(), Up.class, 0);
        assertAction(engine.fetchAction(), Left.class, 0);
        assertAction(engine.fetchAction(), Down.class, 0);
        assertAction(engine.fetchAction(), Right.class, 0);
        assertAction(engine.fetchAction(), Undo.class, 0);
        assertAction(engine.fetchAction(), Up.class, 1);
        assertAction(engine.fetchAction(), Left.class, 1);
        assertAction(engine.fetchAction(), Down.class, 1);
        assertAction(engine.fetchAction(), Right.class, 1);
        assertAction(engine.fetchAction(), Undo.class, 1);
        assertInstanceOf(Exit.class, engine.fetchAction());

        Action invalid = engine.fetchAction();
        assertInstanceOf(InvalidInput.class, invalid);
        assertEquals(-1, invalid.getInitiator());
    }

    private static void assertAction(Action action, Class<? extends Action> expectedType, int initiator) {
        assertInstanceOf(expectedType, action);
        assertEquals(initiator, action.getInitiator());
    }

    @Test
    public void renderUsesMapSymbolsForAllEntityKinds() {
        PA22Helper helper = factory.createPA22Helper();
        GameState state = stateFromMap(helper.parseGameMap(TWO_PLAYER_MAP));

        String output = renderToString(state);
        String[] renderedLines = lines(output);

        assertEquals(5, renderedLines.length);
        assertEquals("#######", renderedLines[0]);
        assertEquals("#..B..#", renderedLines[1]);
        assertEquals("#A.a.b#", renderedLines[2]);
        assertEquals("#.@.@.#", renderedLines[3]);
        assertEquals("#######", renderedLines[4]);
        for (String line : renderedLines) {
            assertEquals(7, line.length());
        }
    }

    @Test
    public void renderedDestinationShowsOccupyingBoxInsteadOfAtSymbol() {
        PA22Helper helper = factory.createPA22Helper();
        GameState state = stateFromMap(helper.parseGameMap(PUSH_MAP));
        TerminalSokobanGame game = factory.createTerminalSokobanGame();
        game.setState(state);

        Move right = factory.createRight();
        right.setInitiator(0);
        assertInstanceOf(Success.class, game.processAction(right));

        String output = renderToString(state);
        String[] renderedLines = lines(output);
        assertEquals(3, renderedLines.length);
        assertEquals("#####", renderedLines[0]);
        assertEquals("#.Aa#", renderedLines[1]);
        assertEquals("#####", renderedLines[2]);
        assertFalse(output.contains("@"));
    }

    @Test
    public void renderWritesSpacesForNullCellsAndExactDimensions() {
        GameState state = factory.createGameState();
        state.setBoardWidth(3);
        state.setBoardHeight(2);
        HashMap<Position, Entity> entities = new HashMap<>();
        entities.put(pos(0, 0), factory.createWall());
        state.setEntities(entities);

        String output = renderToString(state);
        String[] renderedLines = lines(output);

        assertEquals(2, renderedLines.length);
        assertEquals("#  ", renderedLines[0]);
        assertEquals("   ", renderedLines[1]);
        assertEquals(3, renderedLines[0].length());
        assertEquals(3, renderedLines[1].length());
    }
}
