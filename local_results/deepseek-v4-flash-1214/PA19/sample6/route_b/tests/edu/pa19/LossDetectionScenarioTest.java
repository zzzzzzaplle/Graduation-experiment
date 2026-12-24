package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class LossDetectionScenarioTest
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
  public void notLostWhileInitialDelayRemainsPositive()
  {
    Game game = newGame(5, "HZ", "VT", "TL", "TR", "BL");
    TerminationCell source = game.getMap().getSourceCell();

    assertFalse(game.hasLost());
    game.updateState();

    assertEquals(4, game.getDelayBar().getCurrentValue());
    assertFalse(source.isFilled());
    assertFalse(game.hasLost());
    assertFalse(game.getMap().hasLost());
  }

  @Test
  public void lossDetectedWhenWaterFlowStallsWithNoNewTiles()
  {
    Game game = newGame(0, "HZ", "VT", "TL", "TR", "BL");
    assertFalse(game.hasLost());

    for (int round = 0; round < 4; round++)
    {
      game.updateState();
    }

    assertTrue(game.hasLost());
    assertTrue(game.getMap().hasLost());
    assertEquals(0, game.getNumOfSteps());
    assertEquals(0, game.getCellStack().getStack().size());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());
  }

  @Test
  public void stalledPositiveDistanceExpansionUpdatesFillTracking()
  {
    Map map = helper.mapFromString(3, 5, "#####\n#>..<\n#####");
    assertFalse(map.hasLost());

    map.fillTiles(1);
    assertEquals(Integer.valueOf(1), map.getPrevFilledDistance());

    map.fillTiles(2);

    assertEquals(Integer.valueOf(2), map.getPrevFilledDistance());
    assertEquals(map.getFilledTiles().size(), map.getPrevFilledTiles());
    assertTrue(map.hasLost());
  }
}
