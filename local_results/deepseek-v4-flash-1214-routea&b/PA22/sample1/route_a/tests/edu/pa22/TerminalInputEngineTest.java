package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

public class TerminalInputEngineTest
{
  private final Pa22Factory factory = Pa22Factory.eINSTANCE;

  private Action fetch(String input)
  {
    TerminalInputEngine engine = factory.createTerminalInputEngine();
    engine.setTerminalScanner(new Scanner(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8))));
    return engine.fetchAction();
  }

  @Test
  public void fetchAction_mapsPlayerZeroCommandsCaseInsensitively()
  {
    assertAction(fetch("w\n"), Up.class, 0);
    assertAction(fetch("A\n"), Left.class, 0);
    assertAction(fetch("s\n"), Down.class, 0);
    assertAction(fetch("D\n"), Right.class, 0);
    assertAction(fetch("r\n"), Undo.class, 0);
  }

  @Test
  public void fetchAction_mapsPlayerOneCommandsCaseInsensitively()
  {
    assertAction(fetch("K\n"), Up.class, 1);
    assertAction(fetch("h\n"), Left.class, 1);
    assertAction(fetch("J\n"), Down.class, 1);
    assertAction(fetch("l\n"), Right.class, 1);
    assertAction(fetch("u\n"), Undo.class, 1);
  }

  @Test
  public void fetchAction_mapsExitCommandCaseInsensitively()
  {
    assertAction(fetch("exit\n"), Exit.class, -1);
    assertAction(fetch("EXIT\n"), Exit.class, -1);
    assertAction(fetch("ExIt\n"), Exit.class, -1);
  }

  @Test
  public void fetchAction_returnsInvalidInputForUnrecognizedCommand()
  {
    assertAction(fetch("x\n"), InvalidInput.class, -1);
    assertAction(fetch("hello\n"), InvalidInput.class, -1);
  }

  @Test
  public void fetchAction_returnsInvalidInputWhenInputIsUnavailable()
  {
    TerminalInputEngine engine = factory.createTerminalInputEngine();
    engine.setTerminalScanner(new Scanner(new ByteArrayInputStream(new byte[0])));

    Action action = engine.fetchAction();

    assertNotNull(action);
    assertAction(action, InvalidInput.class, -1);
  }

  @Test
  public void fetchAction_consumesOneLinePerCall()
  {
    TerminalInputEngine engine = factory.createTerminalInputEngine();
    engine.setTerminalScanner(
        new Scanner(new ByteArrayInputStream("w\ns\nexit\n".getBytes(StandardCharsets.UTF_8))));

    assertAction(engine.fetchAction(), Up.class, 0);
    assertAction(engine.fetchAction(), Down.class, 0);
    assertAction(engine.fetchAction(), Exit.class, -1);
  }

  private void assertAction(Action action, Class<? extends Action> expectedType, int expectedInitiator)
  {
    assertNotNull(action);
    assertInstanceOf(expectedType, action);
    assertEquals(expectedInitiator, action.getInitiator());
  }
}
