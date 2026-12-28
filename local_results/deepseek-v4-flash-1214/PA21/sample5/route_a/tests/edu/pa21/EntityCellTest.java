package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class EntityCellTest
{
  @Test
  void setentityPlacesEntityAndReturnsPreviousNull()
  {
    EntityCell cell = Pa21Factory.eINSTANCE.createEntityCell();
    Gem gem = Pa21Factory.eINSTANCE.createGem();

    Entity previous = cell.setentity(gem);

    assertNull(previous);
    assertSame(gem, cell.getEntity());
    assertSame(cell, gem.getOwner());
  }

  @Test
  void setentityReplacesEntityAndDetachesOldEntity()
  {
    EntityCell cell = Pa21Factory.eINSTANCE.createEntityCell();
    Gem gem = Pa21Factory.eINSTANCE.createGem();
    ExtraLife life = Pa21Factory.eINSTANCE.createExtraLife();
    cell.setentity(gem);

    Entity previous = cell.setentity(life);

    assertSame(gem, previous);
    assertSame(life, cell.getEntity());
    assertSame(cell, life.getOwner());
    assertNull(gem.getOwner());
  }

  @Test
  void setentityWithNullClearsCellAndDetachesEntity()
  {
    EntityCell cell = Pa21Factory.eINSTANCE.createEntityCell();
    Mine mine = Pa21Factory.eINSTANCE.createMine();
    cell.setentity(mine);

    Entity previous = cell.setentity(null);

    assertSame(mine, previous);
    assertNull(cell.getEntity());
    assertNull(mine.getOwner());
  }

  @Test
  void setentityWithSameEntityReturnsItAndKeepsOwnership()
  {
    EntityCell cell = Pa21Factory.eINSTANCE.createEntityCell();
    Player player = Pa21Factory.eINSTANCE.createPlayer();
    cell.setentity(player);

    Entity previous = cell.setentity(player);

    assertSame(player, previous);
    assertSame(player, cell.getEntity());
    assertSame(cell, player.getOwner());
  }
}
