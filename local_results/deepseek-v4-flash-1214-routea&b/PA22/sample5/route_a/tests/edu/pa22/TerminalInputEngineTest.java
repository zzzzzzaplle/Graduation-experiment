package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Scanner;

import org.junit.jupiter.api.Test;

class TerminalInputEngineTest {
  private TerminalInputEngine engineWithInput(String input) {
    TerminalInputEngine engine = Pa22Factory.eINSTANCE.createTerminalInputEngine();
    engine.setTerminalScanner(new Scanner(input));
    return engine;
  }

  @Test
  void mapsLowercasePlayerZeroCommands() {
    TerminalInputEngine engine = engineWithInput("w\na\ns\nd\nr\n");

    Action up = engine.fetchAction();
    Action left = engine.fetchAction();
    Action down = engine.fetchAction();
    Action right = engine.fetchAction();
    Action undo = engine.fetchAction();

    assertTrue(up instanceof Up);
    assertEquals(0, up.getInitiator());
    assertTrue(left instanceof Left);
    assertEquals(0, left.getInitiator());
    assertTrue(down instanceof Down);
    assertEquals(0, down.getInitiator());
    assertTrue(right instanceof Right);
    assertEquals(0, right.getInitiator());
    assertTrue(undo instanceof Undo);
    assertEquals(0, undo.getInitiator());
  }

  @Test
  void mapsUppercasePlayerZeroCommandsCaseInsensitively() {
    TerminalInputEngine engine = engineWithInput("W\nA\nS\nD\nR\n");

    assertTrue(engine.fetchAction() instanceof Up);
    assertTrue(engine.fetchAction() instanceof Left);
    assertTrue(engine.fetchAction() instanceof Down);
    assertTrue(engine.fetchAction() instanceof Right);
    assertTrue(engine.fetchAction() instanceof Undo);
  }

  @Test
  void mapsLowercaseAndUppercasePlayerOneCommands() {
    TerminalInputEngine engine = engineWithInput("k\nH\nj\nL\nu\n");

    Action up = engine.fetchAction();
    Action left = engine.fetchAction();
    Action down = engine.fetchAction();
    Action right = engine.fetchAction();
    Action undo = engine.fetchAction();

    assertTrue(up instanceof Up);
    assertEquals(1, up.getInitiator());
    assertTrue(left instanceof Left);
    assertEquals(1, left.getInitiator());
    assertTrue(down instanceof Down);
    assertEquals(1, down.getInitiator());
    assertTrue(right instanceof Right);
    assertEquals(1, right.getInitiator());
    assertTrue(undo instanceof Undo);
    assertEquals(1, undo.getInitiator());
  }

  @Test
  void mapsExitCommandAndInitiatorIsMinusOne() {
    TerminalInputEngine lower = engineWithInput("exit\n");
    Action exit = lower.fetchAction();
    assertTrue(exit instanceof Exit);
    assertEquals(-1, exit.getInitiator());

    TerminalInputEngine upper = engineWithInput("EXIT\n");
    Action exitUpper = upper.fetchAction();
    assertTrue(exitUpper instanceof Exit);
    assertEquals(-1, exitUpper.getInitiator());
  }

  @Test
  void mapsUnknownCommandToInvalidInputWithMinusOneInitiator() {
    TerminalInputEngine engine = engineWithInput("bogus\n");

    Action action = engine.fetchAction();

    assertTrue(action instanceof InvalidInput);
    assertEquals(-1, action.getInitiator());
    String message = ((InvalidInput) action).getMessage();
    assertNotNull(message);
    assertFalse(message.isEmpty());
  }

  @Test
  void consumesOneTokenPerFetchAction() {
    TerminalInputEngine engine = engineWithInput("bogus\nw\nexit\n");

    Action first = engine.fetchAction();
    Action second = engine.fetchAction();

    assertTrue(first instanceof InvalidInput);
    assertTrue(second instanceof Up);
    assertEquals(0, second.getInitiator());
    assertTrue(engine.getTerminalScanner().hasNext());
    assertEquals("exit", engine.getTerminalScanner().next());
  }
}
