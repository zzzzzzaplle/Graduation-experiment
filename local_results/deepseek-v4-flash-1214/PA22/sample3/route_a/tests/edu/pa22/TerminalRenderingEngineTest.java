package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;

class TerminalRenderingEngineTest {

  private List<String> render(GameState state) {
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    PrintStream out = new PrintStream(baos, true, StandardCharsets.UTF_8);
    TerminalRenderingEngine engine = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
    engine.setOutputStream(out);
    engine.render(state);
    out.flush();
    return baos.toString(StandardCharsets.UTF_8).lines().toList();
  }

  // 12_terminal_rendering_engine-01
  @Test
  void testRenderAllSymbolsAndExactGrid() {
    GameState state = TestFixtures.state(5, 3, -1);
    Position dest1 = TestFixtures.pos(2, 1);
    Position dest2 = TestFixtures.pos(3, 2);
    state.getDestinations().add(dest1);
    state.getDestinations().add(dest2);

    TestFixtures.put(state, TestFixtures.pos(0, 0), TestFixtures.wall());
    TestFixtures.put(state, TestFixtures.pos(1, 0), TestFixtures.wall());
    TestFixtures.put(state, TestFixtures.pos(2, 0), TestFixtures.wall());
    TestFixtures.put(state, TestFixtures.pos(3, 0), TestFixtures.wall());
    TestFixtures.put(state, TestFixtures.pos(4, 0), TestFixtures.wall());

    TestFixtures.put(state, TestFixtures.pos(0, 1), TestFixtures.wall());
    TestFixtures.put(state, TestFixtures.pos(1, 1), TestFixtures.player(0));
    TestFixtures.put(state, TestFixtures.pos(2, 1), TestFixtures.empty());
    TestFixtures.put(state, TestFixtures.pos(3, 1), TestFixtures.empty());
    TestFixtures.put(state, TestFixtures.pos(4, 1), TestFixtures.wall());

    TestFixtures.put(state, TestFixtures.pos(0, 2), TestFixtures.wall());
    TestFixtures.put(state, TestFixtures.pos(1, 2), TestFixtures.box(1));
    TestFixtures.put(state, TestFixtures.pos(2, 2), TestFixtures.empty());
    TestFixtures.put(state, TestFixtures.pos(3, 2), TestFixtures.empty());
    TestFixtures.put(state, TestFixtures.pos(4, 2), TestFixtures.wall());

    List<String> lines = render(state);

    assertEquals(3, lines.size());
    assertEquals(List.of("#####", "#A@.#", "#b.@#"), lines);
    for (String line : lines) {
      assertEquals(5, line.length());
    }
    assertTrue(lines.get(0).contains("#"));
    assertTrue(lines.get(1).contains("."));
    assertTrue(lines.get(1).contains("@"));
    assertTrue(lines.get(1).contains("A"));
    assertTrue(lines.get(2).contains("b"));
  }

  // 12_terminal_rendering_engine-02
  @Test
  void testOccupiedDestinationsUseEntitySymbols() {
    GameState state = TestFixtures.state(5, 2, -1);
    Position playerDest = TestFixtures.pos(1, 1);
    Position boxDest = TestFixtures.pos(2, 1);
    Position emptyDest = TestFixtures.pos(3, 1);
    state.getDestinations().add(playerDest);
    state.getDestinations().add(boxDest);
    state.getDestinations().add(emptyDest);

    for (int x = 0; x < 5; x++) {
      TestFixtures.put(state, TestFixtures.pos(x, 0), TestFixtures.wall());
    }
    TestFixtures.put(state, TestFixtures.pos(0, 1), TestFixtures.wall());
    TestFixtures.put(state, playerDest, TestFixtures.player(0));
    TestFixtures.put(state, boxDest, TestFixtures.box(1));
    TestFixtures.put(state, emptyDest, TestFixtures.empty());
    TestFixtures.put(state, TestFixtures.pos(4, 1), TestFixtures.wall());

    List<String> lines = render(state);

    assertEquals(2, lines.size());
    assertEquals("#Ab@#", lines.get(1));
  }

  // 12_terminal_rendering_engine-03
  @Test
  void testNullPositionRendersSpace() {
    GameState state = TestFixtures.state(4, 2, -1);
    for (int x = 0; x < 4; x++) {
      TestFixtures.put(state, TestFixtures.pos(x, 0), TestFixtures.wall());
    }
    TestFixtures.put(state, TestFixtures.pos(0, 1), TestFixtures.wall());
    TestFixtures.put(state, TestFixtures.pos(1, 1), TestFixtures.empty());
    TestFixtures.put(state, TestFixtures.pos(3, 1), TestFixtures.wall());
    state.getEntities().remove(TestFixtures.pos(2, 1));

    List<String> lines = render(state);

    assertEquals(2, lines.size());
    assertEquals(4, lines.get(0).length());
    assertEquals(4, lines.get(1).length());
    assertEquals("#. #", lines.get(1));
  }
}
