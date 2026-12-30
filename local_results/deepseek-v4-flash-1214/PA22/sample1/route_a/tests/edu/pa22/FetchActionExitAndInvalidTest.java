package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FetchActionExitAndInvalidTest {

  private void assertExitConsumesSingleLine(String script) {
    TerminalInputEngine engine = TestFixtures.inputEngine(script + "\nNEXT\n");
    Action action = engine.fetchAction();
    assertInstanceOf(Exit.class, action);
    assertTrue(engine.getTerminalScanner().hasNextLine());
    assertEquals("NEXT", engine.getTerminalScanner().nextLine());
  }

  @Test
  void test22_fetch_action_exit_and_invalid_01_lowercaseExit() {
    assertExitConsumesSingleLine("exit");
  }

  @Test
  void test22_fetch_action_exit_and_invalid_02_uppercaseExit() {
    assertExitConsumesSingleLine("EXIT");
  }

  @Test
  void test22_fetch_action_exit_and_invalid_03_unknownCommand() {
    TerminalInputEngine engine = TestFixtures.inputEngine("x\n");
    Action action = engine.fetchAction();
    assertInstanceOf(InvalidInput.class, action);
    assertEquals(-1, action.getInitiator());
    String message = ((InvalidInput) action).getMessage();
    assertFalse(message == null || message.isEmpty());
  }
}
