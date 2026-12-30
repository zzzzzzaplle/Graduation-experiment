package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.Test;

class FetchActionPlayer0CommandsTest {

  @Test
  void test20_fetch_action_player0_commands_01_lowercaseW() {
    TerminalInputEngine engine = TestFixtures.inputEngine("w\n");
    Action action = engine.fetchAction();
    assertInstanceOf(Up.class, action);
    assertEquals(0, action.getInitiator());
  }

  @Test
  void test20_fetch_action_player0_commands_02_uppercaseD() {
    TerminalInputEngine engine = TestFixtures.inputEngine("D\n");
    Action action = engine.fetchAction();
    assertInstanceOf(Right.class, action);
    assertEquals(0, action.getInitiator());
  }

  @Test
  void test20_fetch_action_player0_commands_03_lowercaseS() {
    TerminalInputEngine engine = TestFixtures.inputEngine("s\n");
    Action action = engine.fetchAction();
    assertInstanceOf(Down.class, action);
    assertEquals(0, action.getInitiator());
  }

  @Test
  void test20_fetch_action_player0_commands_04_uppercaseA() {
    TerminalInputEngine engine = TestFixtures.inputEngine("A\n");
    Action action = engine.fetchAction();
    assertInstanceOf(Left.class, action);
    assertEquals(0, action.getInitiator());
  }

  @Test
  void test20_fetch_action_player0_commands_05_lowercaseR() {
    TerminalInputEngine engine = TestFixtures.inputEngine("r\n");
    Action action = engine.fetchAction();
    assertInstanceOf(Undo.class, action);
    assertEquals(0, action.getInitiator());
  }
}
