package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

class TerminalInputEngineTest
{
  private static TerminalInputEngine engineWith(final String input)
  {
    final TerminalInputEngine engine = Pa22Factory.eINSTANCE.createTerminalInputEngine();
    final ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
    engine.setTerminalScanner(new Scanner(in, StandardCharsets.UTF_8.name()));
    return engine;
  }

  private static void assertMove(
      final Action action,
      final Class<?> expectedType,
      final int expectedInitiator)
  {
    assertTrue(expectedType.isInstance(action));
    assertEquals(expectedInitiator, action.getInitiator());
  }

  @Test
  void fetchActionMapsUppercaseCommands()
  {
    final TerminalInputEngine engine = engineWith("W\nA\nS\nD\nR\nK\nH\nJ\nL\nU\nexit\n");

    assertMove(engine.fetchAction(), Up.class, 0);
    assertMove(engine.fetchAction(), Left.class, 0);
    assertMove(engine.fetchAction(), Down.class, 0);
    assertMove(engine.fetchAction(), Right.class, 0);
    assertMove(engine.fetchAction(), Undo.class, 0);
    assertMove(engine.fetchAction(), Up.class, 1);
    assertMove(engine.fetchAction(), Left.class, 1);
    assertMove(engine.fetchAction(), Down.class, 1);
    assertMove(engine.fetchAction(), Right.class, 1);
    assertMove(engine.fetchAction(), Undo.class, 1);
    assertTrue(engine.fetchAction() instanceof Exit);
  }

  @Test
  void fetchActionIsCaseInsensitive()
  {
    final TerminalInputEngine engine = engineWith("w\na\ns\nd\nr\nk\nh\nj\nl\nu\nExIt\n");

    assertMove(engine.fetchAction(), Up.class, 0);
    assertMove(engine.fetchAction(), Left.class, 0);
    assertMove(engine.fetchAction(), Down.class, 0);
    assertMove(engine.fetchAction(), Right.class, 0);
    assertMove(engine.fetchAction(), Undo.class, 0);
    assertMove(engine.fetchAction(), Up.class, 1);
    assertMove(engine.fetchAction(), Left.class, 1);
    assertMove(engine.fetchAction(), Down.class, 1);
    assertMove(engine.fetchAction(), Right.class, 1);
    assertMove(engine.fetchAction(), Undo.class, 1);
    assertTrue(engine.fetchAction() instanceof Exit);
  }

  @Test
  void fetchActionReturnsInvalidInputWithInitiatorMinusOne()
  {
    final TerminalInputEngine engine = engineWith("x\n?\n@\n");

    for (int i = 0; i < 3; i++)
    {
      final Action action = engine.fetchAction();
      assertTrue(action instanceof InvalidInput);
      assertEquals(-1, action.getInitiator());
    }
  }

  @Test
  void fetchActionConsumesExactlyOneLinePerCall()
  {
    final TerminalInputEngine engine = engineWith("D\nW\n");

    assertMove(engine.fetchAction(), Right.class, 0);
    assertMove(engine.fetchAction(), Up.class, 0);
  }
}
