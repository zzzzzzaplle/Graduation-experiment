package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StopCellTest
{
  @Test
  void setentityAcceptsPlayerAndReturnsPreviousNull()
  {
    StopCell stopCell = Pa21Factory.eINSTANCE.createStopCell();
    Player player = Pa21Factory.eINSTANCE.createPlayer();

    Entity previous = stopCell.setentity(player);

    assertNull(previous);
    assertSame(player, stopCell.getEntity());
    assertSame(stopCell, player.getOwner());
  }

  @Test
  void setentityReplacesPlayerAndDetachesPrevious()
  {
    StopCell stopCell = Pa21Factory.eINSTANCE.createStopCell();
    Player first = Pa21Factory.eINSTANCE.createPlayer();
    Player second = Pa21Factory.eINSTANCE.createPlayer();
    stopCell.setentity(first);

    Entity previous = stopCell.setentity(second);

    assertSame(first, previous);
    assertSame(second, stopCell.getEntity());
    assertSame(stopCell, second.getOwner());
    assertNull(first.getOwner());
  }

  @Test
  void setentityAcceptsNullAndDetachesPreviousPlayer()
  {
    StopCell stopCell = Pa21Factory.eINSTANCE.createStopCell();
    Player player = Pa21Factory.eINSTANCE.createPlayer();
    stopCell.setentity(player);

    Entity previous = stopCell.setentity(null);

    assertSame(player, previous);
    assertNull(stopCell.getEntity());
    assertNull(player.getOwner());
  }

  @Test
  void setentityRejectsNonPlayerAndKeepsCellUnchanged()
  {
    StopCell stopCell = Pa21Factory.eINSTANCE.createStopCell();
    Player player = Pa21Factory.eINSTANCE.createPlayer();
    stopCell.setentity(player);
    Gem gem = Pa21Factory.eINSTANCE.createGem();

    assertThrows(IllegalArgumentException.class, () -> stopCell.setentity(gem));
    assertSame(player, stopCell.getEntity());
    assertSame(stopCell, player.getOwner());
    assertNull(gem.getOwner());
  }

  @Test
  void setentityRejectsNonPlayerOnEmptyStopCell()
  {
    StopCell stopCell = Pa21Factory.eINSTANCE.createStopCell();
    Mine mine = Pa21Factory.eINSTANCE.createMine();

    assertThrows(IllegalArgumentException.class, () -> stopCell.setentity(mine));
    assertNull(stopCell.getEntity());
    assertTrue(stopCell.getEntity() == null);
  }
}
