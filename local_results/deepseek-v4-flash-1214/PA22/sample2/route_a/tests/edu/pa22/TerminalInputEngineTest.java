package edu.pa22;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

class TerminalInputEngineTest
{
  private static TerminalInputEngine engine(String input)
  {
    TerminalInputEngine engine = Pa22Factory.eINSTANCE.createTerminalInputEngine();
    engine.setTerminalScanner(new Scanner(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8))));
    return engine;
  }

  private static Action fetch(String input)
  {
    return engine(input).fetchAction();
  }

  private static void assertMove(String input, Class<? extends Move> type, int initiator)
  {
    Action action = fetch(input);
    assertInstanceOf(type, action);
    assertEquals(initiator, action.getInitiator());
  }

  @Test
  void playerZeroCommandsAreMappedCaseInsensitively()
  {
    assertMove("w", Up.class, 0);
    assertMove("W", Up.class, 0);
    assertMove("a", Left.class, 0);
    assertMove("A", Left.class, 0);
    assertMove("s", Down.class, 0);
    assertMove("S", Down.class, 0);
    assertMove("d", Right.class, 0);
    assertMove("D", Right.class, 0);
  }

  @Test
  void playerZeroUndoCommandIsMapped()
  {
    Action lower = fetch("r");
    Action upper = fetch("R");

    assertInstanceOf(Undo.class, lower);
    assertEquals(0, lower.getInitiator());
    assertInstanceOf(Undo.class, upper);
    assertEquals(0, upper.getInitiator());
  }

  @Test
  void playerOneCommandsAreMappedCaseInsensitively()
  {
    assertMove("k", Up.class, 1);
    assertMove("K", Up.class, 1);
    assertMove("h", Left.class, 1);
    assertMove("H", Left.class, 1);
    assertMove("j", Down.class, 1);
    assertMove("J", Down.class, 1);
    assertMove("l", Right.class, 1);
    assertMove("L", Right.class, 1);
  }

  @Test
  void playerOneUndoCommandIsMapped()
  {
    Action lower = fetch("u");
    Action upper = fetch("U");

    assertInstanceOf(Undo.class, lower);
    assertEquals(1, lower.getInitiator());
    assertInstanceOf(Undo.class, upper);
    assertEquals(1, upper.getInitiator());
  }

  @Test
  void exitCommandProducesExitAction()
  {
    assertInstanceOf(Exit.class, fetch("exit"));
    assertInstanceOf(Exit.class, fetch("EXIT"));
  }

  @Test
  void unknownCommandProducesInvalidInputWithInitiatorMinusOne()
  {
    Action action = fetch("q");

    assertInstanceOf(InvalidInput.class, action);
    assertEquals(-1, action.getInitiator());
    InvalidInput invalid = (InvalidInput) action;
    assertNotNull(invalid.getMessage());
    assertFalse(invalid.getMessage().isEmpty());
  }

  @Test
  void fetchActionConsumesCommandsSequentially()
  {
    TerminalInputEngine engine = engine("w\ns\nexit\n");

    assertInstanceOf(Up.class, engine.fetchAction());
    assertInstanceOf(Down.class, engine.fetchAction());
    assertInstanceOf(Exit.class, engine.fetchAction());
  }
}
