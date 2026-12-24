package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EntityCellTest {

  private Pa21Factory factory;

  @BeforeEach
  void setUp() {
    factory = Pa21Factory.eINSTANCE;
  }

  @Test
  void setentity_setsEntityAndOwner() {
    EntityCell cell = factory.createEntityCell();
    Gem gem = factory.createGem();

    Entity previous = cell.setentity(gem);

    assertNull(previous);
    assertSame(gem, cell.getEntity());
    assertSame(cell, gem.getOwner());
  }

  @Test
  void setentity_replacesEntityAndClearsPreviousOwner() {
    EntityCell cell = factory.createEntityCell();
    Gem oldGem = factory.createGem();
    Mine newMine = factory.createMine();
    cell.setentity(oldGem);

    Entity previous = cell.setentity(newMine);

    assertSame(oldGem, previous);
    assertSame(newMine, cell.getEntity());
    assertSame(cell, newMine.getOwner());
    assertNull(oldGem.getOwner());
  }

  @Test
  void setentity_nullClearsCellAndOwner() {
    EntityCell cell = factory.createEntityCell();
    Gem gem = factory.createGem();
    cell.setentity(gem);

    Entity previous = cell.setentity(null);

    assertSame(gem, previous);
    assertNull(cell.getEntity());
    assertNull(gem.getOwner());
  }

  @Test
  void setentity_sameEntityKeepsConsistentAssociation() {
    EntityCell cell = factory.createEntityCell();
    Gem gem = factory.createGem();
    cell.setentity(gem);

    Entity previous = cell.setentity(gem);

    assertSame(gem, previous);
    assertSame(gem, cell.getEntity());
    assertSame(cell, gem.getOwner());
  }
}
