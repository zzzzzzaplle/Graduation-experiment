package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class EntityCellSetEntityTest {

  @Test
  void test05_entity_cell_set_entity_01() {
    final EntityCell cell = Pa21Factory.eINSTANCE.createEntityCell();
    final Gem gem = Pa21Factory.eINSTANCE.createGem();

    final Entity previous = cell.setentity(gem);
    assertNull(previous);
    assertSame(gem, cell.getEntity());
    assertSame(cell, gem.getOwner());
  }

  @Test
  void test05_entity_cell_set_entity_02() {
    final EntityCell cell = Pa21Factory.eINSTANCE.createEntityCell();
    final Gem gem = Pa21Factory.eINSTANCE.createGem();

    assertNull(cell.setentity(gem));
    assertSame(gem, cell.getEntity());

    final Entity previous = cell.setentity(null);
    assertSame(gem, previous);
    assertNull(cell.getEntity());
    assertNull(gem.getOwner());
  }

  @Test
  void test05_entity_cell_set_entity_03() {
    final EntityCell cell = Pa21Factory.eINSTANCE.createEntityCell();
    final Gem gem = Pa21Factory.eINSTANCE.createGem();
    final ExtraLife extraLife = Pa21Factory.eINSTANCE.createExtraLife();

    assertNull(cell.setentity(gem));
    assertSame(gem, cell.getEntity());

    final Entity previous = cell.setentity(extraLife);
    assertSame(gem, previous);
    assertSame(extraLife, cell.getEntity());
    assertSame(cell, extraLife.getOwner());
    assertNull(gem.getOwner());
  }
}
