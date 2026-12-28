package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

class TerminalRenderingEngineTest {

    private static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    private static Player player(int id) {
        Player p = Pa22Factory.eINSTANCE.createPlayer();
        p.setId(id);
        return p;
    }

    private static Box box(int ownerId) {
        Box b = Pa22Factory.eINSTANCE.createBox();
        b.setPlayerId(ownerId);
        return b;
    }

    @Test
    void renderWritesExactGridWithSymbolsAndSpaces() {
        GameState state = Pa22Factory.eINSTANCE.createGameState();
        state.setBoardWidth(4);
        state.setBoardHeight(3);
        state.setUndoQuota(-1);
        Map<Position, Entity> entities = new HashMap<>();
        entities.put(pos(0, 0), Pa22Factory.eINSTANCE.createWall());
        entities.put(pos(1, 0), Pa22Factory.eINSTANCE.createEmpty());
        entities.put(pos(2, 0), player(0));
        entities.put(pos(3, 0), Pa22Factory.eINSTANCE.createEmpty());
        entities.put(pos(0, 1), Pa22Factory.eINSTANCE.createWall());
        entities.put(pos(1, 1), box(0));
        entities.put(pos(2, 1), Pa22Factory.eINSTANCE.createEmpty());
        entities.put(pos(3, 1), Pa22Factory.eINSTANCE.createWall());
        entities.put(pos(0, 2), Pa22Factory.eINSTANCE.createWall());
        entities.put(pos(1, 2), Pa22Factory.eINSTANCE.createWall());
        entities.put(pos(3, 2), Pa22Factory.eINSTANCE.createWall());
        state.setEntities(entities);
        state.getDestinations().add(pos(1, 1));
        state.getDestinations().add(pos(2, 1));

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TerminalRenderingEngine engine = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
        engine.setOutputStream(new PrintStream(baos, true, StandardCharsets.UTF_8));

        engine.render(state);

        String output = new String(baos.toByteArray(), StandardCharsets.UTF_8).replace("\r\n", "\n");
        assertEquals("#.A.\n#a@#\n## #\n", output);
    }

    @Test
    void renderDoesNotModifyState() {
        GameState state = Pa22Factory.eINSTANCE.createGameState();
        state.setBoardWidth(2);
        state.setBoardHeight(1);
        Map<Position, Entity> entities = new HashMap<>();
        Player p = player(1);
        entities.put(pos(0, 0), p);
        entities.put(pos(1, 0), Pa22Factory.eINSTANCE.createWall());
        state.setEntities(entities);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TerminalRenderingEngine engine = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
        engine.setOutputStream(new PrintStream(baos, true, StandardCharsets.UTF_8));

        engine.render(state);

        String output = new String(baos.toByteArray(), StandardCharsets.UTF_8).replace("\r\n", "\n");
        assertEquals("B#\n", output);
        assertSame(p, state.getEntity(pos(0, 0)));
        assertSame(entities, state.getEntities());
    }

    @Test
    void messagePrintsContentFollowedByNewline() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TerminalRenderingEngine engine = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
        engine.setOutputStream(new PrintStream(baos, true, StandardCharsets.UTF_8));

        engine.message("hello");

        String output = new String(baos.toByteArray(), StandardCharsets.UTF_8).replace("\r\n", "\n");
        assertEquals("hello\n", output);
    }
}
