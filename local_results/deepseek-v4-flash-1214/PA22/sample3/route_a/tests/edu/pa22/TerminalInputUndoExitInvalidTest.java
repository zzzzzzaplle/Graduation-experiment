package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.Test;

class TerminalInputUndoExitInvalidTest {

  // 11_terminal_input_undo_exit_invalid-01
  @Test
  void testPlayer0UndoCommandConsumesOneLine() {
    TerminalInputEngine engine = TestFixtures.inputEngine("r\nextra\n");
    Action action = engine.fetchAction();
    assertInstanceOf(Undo.class, action);
    assertEquals(0, action.getInitiator());
    assertEquals("extra", engine.getTerminalScanner().nextLine());
  }

  // 11_terminal_input_undo_exit_invalid-02
  @Test
  void testPlayer1UndoCommand() {
    TerminalInputEngine engine = TestFixtures.inputEngine("u\n");
    Action action = engine.fetchAction();
    assertInstanceOf(Undo.class, action);
    assertEquals(1, action.getInitiator());
  }

  // 11_terminal_input_undo_exit_invalid-03
  @Test
  void testUnknownCommandProducesInvalidInput() {
    TerminalInputEngine engine = TestFixtures.inputEngine("xyz\n");
    Action action = engine.fetchAction();
    assertInstanceOf(InvalidInput.class, action);
    assertEquals(-1, action.getInitiator());
    assertEquals(StringResources.INVALID_INPUT_MESSAGE, ((InvalidInput) action).getMessage());
  }

  // 11_terminal_input_undo_exit_invalid-04
  @Test
  void testExitCommandCaseInsensitiveConsumesOneLine() {
    TerminalInputEngine engine = TestFixtures.inputEngine("ExIt\nleftover\n");
    Action action = engine.fetchAction();
    assertInstanceOf(Exit.class, action);
    assertEquals("leftover", engine.getTerminalScanner().nextLine());
  }
}
