package edu.pa19;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class WaterFlowDelayScenarioTest
{
  private static final String GRID =
      "WWWWW\n" +
      "W...W\n" +
      "W>..<\n" +
      "W...W\n" +
      "WWWWW";

  private Pa19Helper helper;

  @BeforeEach
  void setUp()
  {
    helper = Pa19Factory.eINSTANCE.createPa19Helper();
  }

  @Test
  void delayBarCountdownAndDistanceWhilePositive()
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
    assertTrue(bar.distance() >= 0);

    bar.countdown();
    assertEquals(0, bar.getCurrentValue());
    bar.countdown();
    assertEquals(0, bar.getCurrentValue());
    assertEquals(2, bar.getInitialValue());
  }

  @Test
  void updateStateCountsDownDelayWithoutFlowingWhilePositive()
  {
    EList<Pipe> pipes = new BasicEList<Pipe>();
    pipes.add(helper.pipeFromString("HZ"));
    pipes.add(helper.pipeFromString("HZ"));
    pipes.add(helper.pipeFromString("VT"));
    pipes.add(helper.pipeFromString("TL"));
    pipes.add(helper.pipeFromString("TR"));
    Game game = helper.gameFromString(5, 5, 2, GRID, pipes);

    assertFalse(game.getMap().getSourceCell().isFilled());

    game.updateState();
    assertEquals(1, game.getDelayBar().getCurrentValue());
    assertFalse(game.getMap().getSourceCell().isFilled());

    game.updateState();
    assertEquals(0, game.getDelayBar().getCurrentValue());
  }

  @Test
  void fillTilesSpreadsWaterThroughMutuallyConnectedPipes()
  {
    Map map = helper.mapFromString(5, 5, GRID);
    Pipe first = helper.pipeFromString("HZ");
    Pipe second = helper.pipeFromString("HZ");
    Pipe disconnected = helper.pipeFromString("HZ");
    assertTrue(map.tryPlacePipe(2, 2, first));
    assertTrue(map.tryPlacePipe(2, 3, second));
    assertTrue(map.tryPlacePipe(1, 1, disconnected));

    map.fillTiles(5);

    assertTrue(map.getSourceCell().isFilled());
    assertTrue(first.isFilled());
    assertTrue(second.isFilled());
    assertFalse(disconnected.isFilled());
    assertFalse(map.getFilledTiles().isEmpty());
  }

  @Test
  void fillTilesRequiresMutualConnection()
  {
    Map map = helper.mapFromString(5, 5, GRID);
    Pipe wrongOrientation = helper.pipeFromString("VT");
    Pipe beyond = helper.pipeFromString("HZ");
    assertTrue(map.tryPlacePipe(2, 2, wrongOrientation));
    assertTrue(map.tryPlacePipe(2, 3, beyond));

    map.fillTiles(5);

    assertTrue(map.getSourceCell().isFilled());
    assertFalse(wrongOrientation.isFilled());
    assertFalse(beyond.isFilled());
  }

  @Test
  void gameDelegatesWinAndLossChecksToMap()
  {
    EList<Pipe> pipes = new BasicEList<Pipe>();
    pipes.add(helper.pipeFromString("HZ"));
    pipes.add(helper.pipeFromString("HZ"));
    pipes.add(helper.pipeFromString("VT"));
    pipes.add(helper.pipeFromString("TL"));
    pipes.add(helper.pipeFromString("TR"));
    Game game = helper.gameFromString(5, 5, 1, GRID, pipes);

    assertFalse(game.hasWon());
    assertFalse(game.hasLost());

    assertTrue(game.placePipe(2, 'B'));
    assertFalse(game.hasWon());
    assertTrue(game.placePipe(2, 'C'));
    assertTrue(game.hasWon());
  }
}
