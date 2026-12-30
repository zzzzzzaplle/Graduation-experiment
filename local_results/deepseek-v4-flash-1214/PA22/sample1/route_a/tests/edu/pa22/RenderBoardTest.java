package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.Test;

class RenderBoardTest {

  private String render(GameState state) {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    PrintStream printStream = new PrintStream(out, true, StandardCharsets.UTF_8);
    TerminalRenderingEngine engine = TestFixtures.renderingEngine(printStream);
    engine.render(state);
    printStream.flush();
    return out.toString(StandardCharsets.UTF_8);
  }

  @Test
  void test23_render_board_01_complexBoard() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 0, 0, TestFixtures.wall());
    TestFixtures.put(entities, 1, 0, TestFixtures.player(0));
    TestFixtures.put(entities, 0, 1, TestFixtures.box(0));
    TestFixtures.put(entities, 1, 1, TestFixtures.empty());
    TestFixtures.put(entities, 2, 1, TestFixtures.empty());
    TestFixtures.put(entities, 0, 2, TestFixtures.empty());
    TestFixtures.put(entities, 1, 2, TestFixtures.wall());
    GameState state = TestFixtures.state(3, 3, 1, entities,
        TestFixtures.pos(2, 1), TestFixtures.pos(0, 2));

    String output = render(state);
    String[] lines = output.split("\\R");

    assertEquals(3, lines.length);
    for (String line : lines) {
      assertEquals(3, line.length());
    }
    assertEquals("#A ", lines[0]);
    assertEquals("a.@", lines[1]);
    assertEquals("@# ", lines[2]);
  }

  @Test
  void test23_render_board_02_boxOnDestination() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 0, 0, TestFixtures.box(0));
    GameState state = TestFixtures.state(1, 1, 1, entities, TestFixtures.pos(0, 0));

    String output = render(state);
    String[] lines = output.split("\\R");

    assertEquals(1, lines.length);
    assertEquals(1, lines[0].length());
    assertEquals("a", lines[0]);
  }

  @Test
  void test23_render_board_03_unoccupiedDestination() {
    Map<Position, Entity> entities = TestFixtures.newMap();
    TestFixtures.put(entities, 0, 0, TestFixtures.empty());
    GameState state = TestFixtures.state(1, 1, 1, entities, TestFixtures.pos(0, 0));

    String output = render(state);
    String[] lines = output.split("\\R");

    assertEquals(1, lines.length);
    assertEquals(1, lines[0].length());
    assertEquals("@", lines[0]);
  }
}
