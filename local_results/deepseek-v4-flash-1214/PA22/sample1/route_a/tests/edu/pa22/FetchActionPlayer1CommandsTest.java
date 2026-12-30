package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.Test;

class FetchActionPlayer1CommandsTest {

  @Test
  void test21_fetch_action_player1_commands_01_uppercaseK() {
    TerminalInputEngine engine = TestFixtures.inputEngine("K\n");
    Action action = engine.fetchAction();
    assertInstanceOf(Up.class, action);
    assertEquals(1, action.getInitiator());
  }

  @Test
  void test21_fetch_action_player1_commands_02_lowercaseL() {
    TerminalInputEngine engine = TestFixtures.inputEngine("l\n");
    Action action = engine.fetchAction();
    assertInstanceOf(Right.class, action);
    assertEquals(1, action.getInitiator());
  }

  @Test
  void test21_fetch_action_player1_commands_03_uppercaseJ() {
    TerminalInputEngine engine = TestFixtures.inputEngine("J\n");
    Action action = engine.fetchAction();
    assertInstanceOf(Down.class, action);
    assertEquals(1, action.getInitiator());
  }

  @Test
  void test21_fetch_action_player1_commands_04_lowercaseH() {
    TerminalInputEngine engine = TestFixtures.inputEngine("h\n");
    Action action = engine.fetchAction();
    assertInstanceOf(Left.class, action);
    assertEquals(1, action.getInitiator());
  }

  @Test
  void test21_fetch_action_player1_commands_05_lowercaseU() {
    TerminalInputEngine engine = TestFixtures.inputEngine("u\n");
    Action action = engine.fetchAction();
    assertInstanceOf(Undo.class, action);
    assertEquals(1, action.getInitiator());
  }
}
