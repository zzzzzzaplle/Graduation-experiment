package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

class TerminalRenderingEngineTest
{
  private static TerminalRenderingEngine engineWith(final ByteArrayOutputStream out)
  {
    final TerminalRenderingEngine engine = Pa22Factory.eINSTANCE.createTerminalRenderingEngine();
    engine.setOutputStream(new PrintStream(out, true, StandardCharsets.UTF_8));
    return engine;
  }

  private static List<String> nonEmptyAwareLines(final String text)
  {
    return text.lines().collect(Collectors.toList());
  }

  @Test
  void renderWritesFixedSizeBoardWithEntitySymbols()
  {
    final Map<Position, Entity> map = new HashMap<>();
    final Player player0 = TestFixtures.player(0);
    final Player player25 = TestFixtures.player(25);
    final Box box0 = TestFixtures.box(0);
    final Box box1 = TestFixtures.box(1);
    final Box box25 = TestFixtures.box(25);
    final Wall wall0 = TestFixtures.wall();
    final Wall wall1 = TestFixtures.wall();
    final Position dest0 = TestFixtures.pos(0, 1);
    final Position dest1 = TestFixtures.pos(2, 1);
    map.put(TestFixtures.pos(0, 0), wall0);
    map.put(TestFixtures.pos(1, 0), TestFixtures.empty());
    map.put(TestFixtures.pos(2, 0), player0);
    map.put(TestFixtures.pos(3, 0), box0);
    map.put(dest0, TestFixtures.empty());
    map.put(TestFixtures.pos(1, 1), wall1);
    map.put(dest1, box1);
    map.put(TestFixtures.pos(3, 1), TestFixtures.empty());
    map.put(TestFixtures.pos(2, 2), player25);
    map.put(TestFixtures.pos(3, 2), box25);

    final GameState state = TestFixtures.state(4, 3, -1, map, dest0, dest1);
    final ByteArrayOutputStream out = new ByteArrayOutputStream();

    engineWith(out).render(state);

    final List<String> lines = nonEmptyAwareLines(out.toString(StandardCharsets.UTF_8));
    assertEquals(3, lines.size());
    assertEquals("#.Aa", lines.get(0));
    assertEquals("@#b.", lines.get(1));
    assertEquals("  Zz", lines.get(2));
    for (final String line : lines)
    {
      assertEquals(4, line.length());
    }
    assertSame(player0, state.getEntity(TestFixtures.pos(2, 0)));
    assertSame(player25, state.getEntity(TestFixtures.pos(2, 2)));
    assertEquals(2, state.getDestinations().size());
  }

  @Test
  void renderWritesSpacesForAbsentCells()
  {
    final GameState state = TestFixtures.state(2, 2, -1, new HashMap<>());
    final ByteArrayOutputStream out = new ByteArrayOutputStream();

    engineWith(out).render(state);

    final List<String> lines = nonEmptyAwareLines(out.toString(StandardCharsets.UTF_8));
    assertEquals(2, lines.size());
    assertEquals("  ", lines.get(0));
    assertEquals("  ", lines.get(1));
  }

  @Test
  void renderDisplaysDestinationsAsAtSign()
  {
    final Position dest = TestFixtures.pos(1, 0);
    final Map<Position, Entity> map = new HashMap<>();
    map.put(TestFixtures.pos(0, 0), TestFixtures.empty());
    map.put(dest, TestFixtures.empty());
    final GameState state = TestFixtures.state(2, 1, -1, map, dest);
    final ByteArrayOutputStream out = new ByteArrayOutputStream();

    engineWith(out).render(state);

    final List<String> lines = nonEmptyAwareLines(out.toString(StandardCharsets.UTF_8));
    assertEquals(1, lines.size());
    assertEquals(".@", lines.get(0));
    assertTrue(lines.get(0).length() == 2);
  }
}
