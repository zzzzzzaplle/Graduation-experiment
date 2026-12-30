package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.Test;

class TerminalInputMoveCommandsTest {

  private Action fetch(String script) {
    return TestFixtures.inputEngine(script).fetchAction();
  }

  // 10_terminal_input_move_commands-01
  @Test
  void testPlayer1UpCommand() {
    Action action = fetch("K\n");
    assertInstanceOf(Up.class, action);
    assertEquals(1, action.getInitiator());
  }

  // 10_terminal_input_move_commands-02
  @Test
  void testPlayer0LeftCommand() {
    Action action = fetch("a\n");
    assertInstanceOf(Left.class, action);
    assertEquals(0, action.getInitiator());
  }

  // 10_terminal_input_move_commands-03
  @Test
  void testPlayer1DownCommand() {
    Action action = fetch("j\n");
    assertInstanceOf(Down.class, action);
    assertEquals(1, action.getInitiator());
  }

  // 10_terminal_input_move_commands-04
  @Test
  void testPlayer0RightCommand() {
    Action action = fetch("D\n");
    assertInstanceOf(Right.class, action);
    assertEquals(0, action.getInitiator());
  }

  // 10_terminal_input_move_commands-05
  @Test
  void testPlayer0UpCommandConsumesOneLine() {
    TerminalInputEngine engine = TestFixtures.inputEngine("w\nnext\n");
    Action action = engine.fetchAction();
    assertInstanceOf(Up.class, action);
    assertEquals(0, action.getInitiator());
    assertEquals("next", engine.getTerminalScanner().nextLine());
  }

  // 10_terminal_input_move_commands-06
  @Test
  void testPlayer0DownCommand() {
    Action action = fetch("s\n");
    assertInstanceOf(Down.class, action);
    assertEquals(0, action.getInitiator());
  }

  // 10_terminal_input_move_commands-07
  @Test
  void testPlayer1LeftCommand() {
    Action action = fetch("h\n");
    assertInstanceOf(Left.class, action);
    assertEquals(1, action.getInitiator());
  }

  // 10_terminal_input_move_commands-08
  @Test
  void testPlayer1RightCommand() {
    Action action = fetch("L\n");
    assertInstanceOf(Right.class, action);
    assertEquals(1, action.getInitiator());
  }
}
