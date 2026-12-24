package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class WinPathScenarioTest
{
  private Pa19Helper helper;

  @BeforeEach
  void setUp()
  {
    helper = Pa19Factory.eINSTANCE.createPa19Helper();
  }

  private EList<Pipe> pipeList(final String... reps)
  {
    EList<Pipe> pipes = new BasicEList<Pipe>();
    for (String rep : reps)
    {
      pipes.add(helper.pipeFromString(rep));
    }
    return pipes;
  }

  private Game newGame(final int delay, final String... reps)
  {
    return helper.gameFromString(3, 5, delay, "#####\n#>..<\n#####", pipeList(reps));
  }

  @Test
  public void pathCheckDetectsConnectedRouteRegardlessOfFillState()
  {
    Map map = helper.mapFromString(3, 5, "#####\n#>..<\n#####");
    assertFalse(map.checkPath());

    Pipe hz1 = helper.pipeFromString("HZ");
    Pipe hz2 = helper.pipeFromString("HZ");
    assertTrue(map.tryPlacePipe(1, 2, hz1));
    assertFalse(map.checkPath());
    assertTrue(map.tryPlacePipe(1, 3, hz2));
    assertTrue(map.checkPath());

    assertFalse(map.getSourceCell().isFilled());
    assertFalse(map.getSinkCell().isFilled());
    assertFalse(hz1.isFilled());
    assertFalse(hz2.isFilled());
  }

  @Test
  public void incompatiblePipeBreaksPath()
  {
    Map map = helper.mapFromString(3, 5, "#####\n#>..<\n#####");
    assertTrue(map.tryPlacePipe(1, 2, helper.pipeFromString("HZ")));
    assertTrue(map.tryPlacePipe(1, 3, helper.pipeFromString("VT")));

    assertFalse(map.checkPath());
  }

  @Test
  public void gameHasWonAfterBuildingCompletePathAndNotBefore()
  {
    Game game = newGame(1, "HZ", "HZ", "VT", "VT", "TL");
    assertFalse(game.hasWon());

    assertTrue(game.placePipe(1, 'B'));
    assertFalse(game.hasWon());

    assertTrue(game.placePipe(1, 'C'));
    assertTrue(game.hasWon());

    assertFalse(game.getMap().getSourceCell().isFilled());
    assertFalse(game.getMap().getSinkCell().isFilled());
    assertEquals(2, game.getNumOfSteps());

    assertTrue(game.undoStep());
    assertFalse(game.hasWon());
    assertFalse(game.getMap().getSinkCell().isFilled());
    assertEquals(3, game.getNumOfSteps());
  }
}
