package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TerminalRenderingEngineTest {
  private ByteArrayOutputStream output;
  private TerminalRenderingEngine engine;

  @BeforeEach
  void setUp() {
    output = new ByteArrayOutputStream();
    engine = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
    engine.setOutputStream(new PrintStream(output, true, StandardCharsets.UTF_8));
  }

  private List<String> renderedLines() {
    engine.getOutputStream().flush();
    String text = output.toString(StandardCharsets.UTF_8).replace("\r\n", "\n").replace("\r", "\n");
    if (text.endsWith("\n")) {
      text = text.substring(0, text.length() - 1);
    }
    if (text.isEmpty()) {
      return List.of();
    }
    return Arrays.asList(text.split("\n", -1));
  }

  @Test
  void renderWritesBoardUsingAllMapSymbols() {
    GameState state = TestFixtures.newState(5, 3, 0);
    state.getEntities().put(TestFixtures.pos(0, 0), Pa22Factory.eINSTANCE.createWall());
    state.getEntities().put(TestFixtures.pos(1, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getEntities().put(TestFixtures.pos(2, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getDestinations().add(TestFixtures.pos(2, 0));
    state.getEntities().put(TestFixtures.pos(3, 0), TestFixtures.player(0));
    state.getEntities().put(TestFixtures.pos(4, 0), TestFixtures.box(0));

    state.getEntities().put(TestFixtures.pos(0, 1), TestFixtures.box(25));
    state.getEntities().put(TestFixtures.pos(1, 1), TestFixtures.player(25));
    state.getEntities().put(TestFixtures.pos(2, 1), TestFixtures.box(2));
    state.getDestinations().add(TestFixtures.pos(2, 1));
    state.getEntities().put(TestFixtures.pos(4, 1), Pa22Factory.eINSTANCE.createWall());

    for (int x = 0; x < 5; x++) {
      state.getEntities().put(TestFixtures.pos(x, 2), Pa22Factory.eINSTANCE.createEmpty());
    }

    Map<Position, Entity> before = new HashMap<>(state.getEntities());
    int destinationsBefore = state.getDestinations().size();

    engine.render(state);

    List<String> lines = renderedLines();
    assertEquals(3, lines.size());
    assertEquals("#.@Aa", lines.get(0));
    assertEquals("zZc #", lines.get(1));
    assertEquals(".....", lines.get(2));
    assertEquals(5, lines.get(0).length());
    assertEquals(5, lines.get(1).length());
    assertEquals(5, lines.get(2).length());
    assertEquals(before, state.getEntities());
    assertEquals(destinationsBefore, state.getDestinations().size());
    assertEquals(3, state.getBoardHeight());
    assertEquals(5, state.getBoardWidth());
  }

  @Test
  void renderWritesSpacesForAbsentPositions() {
    GameState state = TestFixtures.newState(3, 2, 0);
    state.getEntities().put(TestFixtures.pos(0, 1), TestFixtures.player(0));

    engine.render(state);

    List<String> lines = renderedLines();
    assertEquals(2, lines.size());
    assertEquals("   ", lines.get(0));
    assertEquals("A  ", lines.get(1));
  }

  @Test
  void renderRendersDestinationAsSymbolWhenOccupiedByNonEmptyEntity() {
    GameState state = TestFixtures.newState(3, 1, 0);
    state.getDestinations().add(TestFixtures.pos(1, 0));
    state.getEntities().put(TestFixtures.pos(0, 0), Pa22Factory.eINSTANCE.createEmpty());
    state.getEntities().put(TestFixtures.pos(1, 0), TestFixtures.player(1));
    state.getEntities().put(TestFixtures.pos(2, 0), TestFixtures.box(1));

    engine.render(state);

    List<String> lines = renderedLines();
    assertEquals(1, lines.size());
    assertEquals(".Bb", lines.get(0));
    assertTrue(lines.get(0).indexOf('@') < 0);
  }

  @Test
  void renderWritesExactlyBoardHeightLinesWithoutHeaderOrFooter() {
    GameState state = TestFixtures.newState(2, 2, 0);
    state.getEntities().put(TestFixtures.pos(0, 0), Pa22Factory.eINSTANCE.createWall());
    state.getEntities().put(TestFixtures.pos(1, 0), Pa22Factory.eINSTANCE.createWall());
    state.getEntities().put(TestFixtures.pos(0, 1), Pa22Factory.eINSTANCE.createWall());
    state.getEntities().put(TestFixtures.pos(1, 1), TestFixtures.player(0));
    state.getDestinations().add(TestFixtures.pos(0, 0));

    engine.render(state);

    List<String> lines = renderedLines();
    assertEquals(2, lines.size());
    assertEquals("##", lines.get(0));
    assertEquals("#A", lines.get(1));
    assertSame(state.getEntities().get(TestFixtures.pos(1, 1)), state.getEntity(TestFixtures.pos(1, 1)));
  }
}
