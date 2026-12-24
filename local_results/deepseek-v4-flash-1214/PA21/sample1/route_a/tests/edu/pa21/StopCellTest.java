package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class StopCellTest
{
  private Pa21Factory factory;
  private StopCell stopCell;

  @BeforeEach
  public void setUp()
  {
    factory = Pa21Factory.eINSTANCE;
    stopCell = factory.createStopCell();
  }

  @Test
  public void setentityWithPlayerStoresPlayerAndSetsOwner()
  {
    Player player = factory.createPlayer();

    Entity previous = stopCell.setentity(player);

    assertNull(previous);
    assertSame(player, stopCell.getEntity());
    assertSame(stopCell, player.getOwner());
  }

  @Test
  public void setentityReplacesPlayerAndReturnsPreviousPlayer()
  {
    Player first = factory.createPlayer();
    Player second = factory.createPlayer();
    stopCell.setEntity(first);

    Entity previous = stopCell.setentity(second);

    assertSame(first, previous);
    assertSame(second, stopCell.getEntity());
    assertSame(stopCell, second.getOwner());
    assertNull(first.getOwner());
  }

  @Test
  public void setentityNullClearsStopCell()
  {
    Player player = factory.createPlayer();
    stopCell.setEntity(player);

    Entity previous = stopCell.setentity(null);

    assertSame(player, previous);
    assertNull(stopCell.getEntity());
    assertNull(player.getOwner());
  }

  @Test
  public void setentityWithSamePlayerReturnsItAndRetainsAssociation()
  {
    Player player = factory.createPlayer();
    stopCell.setEntity(player);

    Entity previous = stopCell.setentity(player);

    assertSame(player, previous);
    assertSame(player, stopCell.getEntity());
    assertSame(stopCell, player.getOwner());
  }
}
