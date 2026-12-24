package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class EntityOwnershipScenarioTest
{
  @Test
  void entityCellSetentityMaintainsBidirectionalOwnership() throws Exception
  {
    final Pa21Factory factory = Pa21Factory.eINSTANCE;
    final EntityCell cell = factory.createEntityCell();
    final Gem gem1 = factory.createGem();
    final Gem gem2 = factory.createGem();
    final ExtraLife extraLife = factory.createExtraLife();

    assertNull(cell.setentity(gem1));
    assertSame(gem1, cell.getEntity());
    assertSame(cell, gem1.getOwner());

    assertSame(gem1, cell.setentity(gem1));
    assertSame(gem1, cell.getEntity());
    assertSame(cell, gem1.getOwner());

    assertSame(gem1, cell.setentity(gem2));
    assertSame(gem2, cell.getEntity());
    assertNull(gem1.getOwner());
    assertSame(cell, gem2.getOwner());

    assertSame(gem2, cell.setentity(extraLife));
    assertSame(extraLife, cell.getEntity());
    assertNull(gem2.getOwner());
    assertSame(cell, extraLife.getOwner());
  }

  @Test
  void stopCellOnlyHoldsPlayerOrNothing() throws Exception
  {
    final Pa21Factory factory = Pa21Factory.eINSTANCE;
    final StopCell stopCell = factory.createStopCell();
    final Player player = factory.createPlayer();

    assertNull(stopCell.setentity(player));
    assertSame(player, stopCell.getEntity());
    assertSame(stopCell, player.getOwner());

    assertSame(player, stopCell.setentity(null));
    assertNull(stopCell.getEntity());
    assertNull(player.getOwner());
  }

  @Test
  void entitySetownerUpdatesOwnerAndReturnsPrevious() throws Exception
  {
    final Pa21Factory factory = Pa21Factory.eINSTANCE;
    final EntityCell cell = factory.createEntityCell();
    final Gem gem = factory.createGem();

    cell.setentity(gem);
    assertSame(cell, gem.getOwner());

    assertSame(cell, gem.setowner(cell));
    assertSame(cell, gem.getOwner());

    assertSame(cell, gem.setowner(null));
    assertNull(gem.getOwner());
  }
}
