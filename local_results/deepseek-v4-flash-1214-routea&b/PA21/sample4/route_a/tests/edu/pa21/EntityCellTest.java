package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class EntityCellTest
{
  @Test
  void setentityStoresEntityAndSetsOwner()
  {
    final EntityCell cell = Pa21Factory.eINSTANCE.createEntityCell();
    final Gem gem = Pa21Factory.eINSTANCE.createGem();

    final Entity old = cell.setentity(gem);

    assertNull(old);
    assertSame(gem, cell.getEntity());
    assertSame(cell, gem.getOwner());
  }

  @Test
  void setentityReplacesEntityAndClearsOldOwner()
  {
    final EntityCell cell = Pa21Factory.eINSTANCE.createEntityCell();
    final Gem gem = Pa21Factory.eINSTANCE.createGem();
    final Mine mine = Pa21Factory.eINSTANCE.createMine();
    cell.setEntity(gem);

    final Entity old = cell.setentity(mine);

    assertSame(gem, old);
    assertSame(mine, cell.getEntity());
    assertSame(cell, mine.getOwner());
    assertNull(gem.getOwner());
  }

  @Test
  void setentityWithNullClearsEntityAndOwner()
  {
    final EntityCell cell = Pa21Factory.eINSTANCE.createEntityCell();
    final ExtraLife extraLife = Pa21Factory.eINSTANCE.createExtraLife();
    cell.setEntity(extraLife);

    final Entity old = cell.setentity(null);

    assertSame(extraLife, old);
    assertNull(cell.getEntity());
    assertNull(extraLife.getOwner());
  }

  @Test
  void setentityNullOnEmptyCellReturnsNull()
  {
    final EntityCell cell = Pa21Factory.eINSTANCE.createEntityCell();

    final Entity old = cell.setentity(null);

    assertNull(old);
    assertNull(cell.getEntity());
  }
}
