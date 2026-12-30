package edu.pa19;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DelayAndWaterFlowScenarioTest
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
  public void delayBarCountdownAndDistanceProgression()
  {
    DelayBar bar = Pa19Factory.eINSTANCE.createDelayBar();
    bar.eSet(Pa19Package.Literals.DELAY_BAR__INITIAL_VALUE, 2);
    bar.setCurrentValue(2);

    assertEquals(2, bar.getInitialValue());
    assertEquals(2, bar.getCurrentValue());
    assertEquals(0, bar.distance());

    bar.countdown();
    assertEquals(1, bar.getCurrentValue());
    assertEquals(0, bar.distance());

    bar.countdown();
    assertEquals(0, bar.getCurrentValue());

    bar.countdown();
    assertEquals(-1, bar.getCurrentValue());
    int firstAdvancedDistance = bar.distance();
    assertTrue(firstAdvancedDistance > 0);

    bar.countdown();
    assertEquals(-2, bar.getCurrentValue());
    int secondAdvancedDistance = bar.distance();
    assertEquals(firstAdvancedDistance + 1, secondAdvancedDistance);
  }

  @Test
  public void updateStateDoesNotFlowWhileDelayPositive()
  {
    Game game = newGame(2, "HZ", "HZ", "VT", "VT", "TL");
    assertTrue(game.placePipe(1, 'B'));
    assertTrue(game.placePipe(1, 'C'));

    TerminationCell source = game.getMap().getSourceCell();
    TerminationCell sink = game.getMap().getSinkCell();
    FillableCell cellB = (FillableCell) game.getMap().getCell()[1][2];
    FillableCell cellC = (FillableCell) game.getMap().getCell()[1][3];
    assertFalse(source.isFilled());
    assertFalse(sink.isFilled());

    game.updateState();

    assertEquals(1, game.getDelayBar().getCurrentValue());
    assertFalse(source.isFilled());
    assertFalse(sink.isFilled());
    assertFalse(cellB.getPipe().isFilled());
    assertFalse(cellC.getPipe().isFilled());
    assertEquals(2, game.getNumOfSteps());
    assertEquals(2, game.getCellStack().getStack().size());
    assertEquals(5, game.getPipeQueue().getPipeQueue().size());
    assertFalse(game.hasLost());
  }

  @Test
  public void waterAdvancesAlongConnectedPipesAfterDelay()
  {
    Game game = newGame(0, "HZ", "HZ", "VT", "VT", "TL");
    assertTrue(game.placePipe(1, 'B'));
    assertTrue(game.placePipe(1, 'C'));

    TerminationCell source = game.getMap().getSourceCell();
    TerminationCell sink = game.getMap().getSinkCell();
    FillableCell cellB = (FillableCell) game.getMap().getCell()[1][2];
    FillableCell cellC = (FillableCell) game.getMap().getCell()[1][3];

    boolean reached = false;
    for (int round = 0; round < 20 && !reached; round++)
    {
      game.updateState();
      reached = sink.isFilled();
    }

    assertTrue(reached);
    assertTrue(source.isFilled());
    assertTrue(cellB.getPipe().isFilled());
    assertTrue(cellC.getPipe().isFilled());
    assertTrue(game.hasWon());

    assertNotNull(game.getMap().getPrevFilledDistance());
    assertTrue(game.getMap().getPrevFilledDistance() > 0);

    List<Coordinate> filledTiles = game.getMap().getFilledTiles();
    assertEquals(filledTiles.size(), new HashSet<Coordinate>(filledTiles).size());
    assertEquals(1, filledTiles.stream().filter(c -> c.equals(cellB.getCoord())).count());
    assertEquals(1, filledTiles.stream().filter(c -> c.equals(cellC.getCoord())).count());
  }

  @Test
  public void fillTilesAtDistanceZeroFillsSource()
  {
    Map map = helper.mapFromString(3, 5, "#####\n#>..<\n#####");
    TerminationCell source = map.getSourceCell();
    assertFalse(source.isFilled());

    map.fillTiles(0);

    assertTrue(source.isFilled());
    assertEquals(Integer.valueOf(0), map.getPrevFilledDistance());
  }
}
