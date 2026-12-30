package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class EntityTest
{
  @Test
  void setownerOnUnownedEntityWithNullReturnsNull()
  {
    final Entity entity = Pa21Factory.eINSTANCE.createGem();

    final EntityCell oldOwner = entity.setowner(null);

    assertNull(oldOwner);
    assertNull(entity.getOwner());
  }

  @Test
  void setownerWithNullReturnsPreviousOwnerAndClearsOwner()
  {
    final Entity entity = Pa21Factory.eINSTANCE.createGem();
    final EntityCell cell = Pa21Factory.eINSTANCE.createEntityCell();
    cell.setEntity(entity);
    assertSame(cell, entity.getOwner());

    final EntityCell oldOwner = entity.setowner(null);

    assertSame(cell, oldOwner);
    assertNull(entity.getOwner());
  }

  @Test
  void setownerWithCurrentOwnerReturnsCurrentOwnerAndKeepsOwner()
  {
    final Entity entity = Pa21Factory.eINSTANCE.createExtraLife();
    final EntityCell cell = Pa21Factory.eINSTANCE.createEntityCell();
    cell.setEntity(entity);

    final EntityCell oldOwner = entity.setowner(cell);

    assertSame(cell, oldOwner);
    assertSame(cell, entity.getOwner());
  }
}
