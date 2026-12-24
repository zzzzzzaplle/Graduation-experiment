package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class StopCellTest
{
  @Test
  void setentityStoresPlayerAndMaintainsOwner()
  {
    final StopCell stopCell = Pa21Factory.eINSTANCE.createStopCell();
    final Player player = Pa21Factory.eINSTANCE.createPlayer();

    final Entity old = stopCell.setentity(player);

    assertNull(old);
    assertSame(player, stopCell.getEntity());
    assertSame(stopCell, player.getOwner());
  }

  @Test
  void setentityReplacesPlayerAndReturnsOldOne()
  {
    final StopCell stopCell = Pa21Factory.eINSTANCE.createStopCell();
    final Player player1 = Pa21Factory.eINSTANCE.createPlayer();
    final Player player2 = Pa21Factory.eINSTANCE.createPlayer();
    stopCell.setEntity(player1);

    final Entity old = stopCell.setentity(player2);

    assertSame(player1, old);
    assertSame(player2, stopCell.getEntity());
    assertSame(stopCell, player2.getOwner());
    assertNull(player1.getOwner());
  }

  @Test
  void setentityWithNullClearsCell()
  {
    final StopCell stopCell = Pa21Factory.eINSTANCE.createStopCell();
    final Player player = Pa21Factory.eINSTANCE.createPlayer();
    stopCell.setEntity(player);

    final Entity old = stopCell.setentity(null);

    assertSame(player, old);
    assertNull(stopCell.getEntity());
    assertNull(player.getOwner());
  }

  @Test
  void setentityRejectsNonPlayerEntities()
  {
    final StopCell stopCell = Pa21Factory.eINSTANCE.createStopCell();
    final Gem gem = Pa21Factory.eINSTANCE.createGem();
    final Mine mine = Pa21Factory.eINSTANCE.createMine();
    final ExtraLife extraLife = Pa21Factory.eINSTANCE.createExtraLife();

    assertThrows(IllegalArgumentException.class, () -> stopCell.setentity(gem));
    assertThrows(IllegalArgumentException.class, () -> stopCell.setentity(mine));
    assertThrows(IllegalArgumentException.class, () -> stopCell.setentity(extraLife));

    assertNull(stopCell.getEntity());
    assertNull(gem.getOwner());
    assertNull(mine.getOwner());
    assertNull(extraLife.getOwner());
  }
}
