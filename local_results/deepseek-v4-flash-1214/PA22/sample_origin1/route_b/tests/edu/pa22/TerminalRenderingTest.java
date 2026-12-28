package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

import org.junit.jupiter.api.Test;

public class TerminalRenderingTest {

    private final Pa22Factory factory = Pa22Factory.eINSTANCE;

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private Player player(int id) {
        Player player = factory.createPlayer();
        player.setId(id);
        return player;
    }

    private Box box(int ownerId) {
        Box box = factory.createBox();
        box.setPlayerId(ownerId);
        return box;
    }

    @Test
    public void rendersAllSymbolsNullCellsAndDestinationPrecedence() {
        GameState state = factory.createGameState();
        state.setBoardWidth(5);
        state.setBoardHeight(3);
        state.setUndoQuota(0);
        state.setCurrentTransition(factory.createGameStateTransition());
        state.setHistory(new Stack<>());

        Player p0 = player(0);
        Player p25 = player(25);
        Player p2 = player(2);
        Box b0 = box(0);
        Box b25 = box(25);
        Box b1 = box(1);

        Map<Position, Entity> entities = new HashMap<>();
        entities.put(pos(0, 0), factory.createWall());
        entities.put(pos(1, 0), factory.createEmpty());
        entities.put(pos(2, 0), factory.createEmpty());
        entities.put(pos(4, 0), factory.createWall());

        entities.put(pos(0, 1), p0);
        entities.put(pos(1, 1), p25);
        entities.put(pos(2, 1), b0);
        entities.put(pos(3, 1), b25);
        entities.put(pos(4, 1), b1);

        entities.put(pos(0, 2), p2);
        entities.put(pos(1, 2), factory.createEmpty());
        entities.put(pos(3, 2), factory.createEmpty());
        state.setEntities(entities);

        state.getDestinations().add(pos(2, 0));
        state.getDestinations().add(pos(4, 1));
        state.getDestinations().add(pos(0, 2));
        state.getDestinations().add(pos(1, 2));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TerminalRenderingEngine rendering = factory.createTerminalRenderingEngine();
        rendering.setOutputStream(new PrintStream(out, true, StandardCharsets.UTF_8));

        rendering.render(state);

        String[] lines = out.toString(StandardCharsets.UTF_8).split("\\R");
        assertEquals(3, lines.length);
        assertEquals("#.@ #", lines[0]);
        assertEquals("AZazb", lines[1]);
        assertEquals("C@ . ", lines[2]);
        assertEquals(5, lines[0].length());
        assertEquals(5, lines[1].length());
        assertEquals(5, lines[2].length());

        assertSame(p0, state.getEntity(pos(0, 1)));
        assertSame(b25, state.getEntity(pos(3, 1)));
        assertEquals(4, state.getDestinations().size());
    }

    @Test
    public void messageWritesContentFollowedByNewline() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TerminalRenderingEngine rendering = factory.createTerminalRenderingEngine();
        rendering.setOutputStream(new PrintStream(out, true, StandardCharsets.UTF_8));

        rendering.message("hello");

        assertEquals("hello" + System.lineSeparator(), out.toString(StandardCharsets.UTF_8));
    }
}
