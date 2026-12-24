package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EntityTest {

  private Pa21Factory factory;

  @BeforeEach
  void setUp() {
    factory = Pa21Factory.eINSTANCE;
  }

  @Test
  void setowner_assignsOwnerAndUpdatesBothSides() {
    Gem gem = factory.createGem();
    EntityCell cell = factory.createEntityCell();

    EntityCell previous = gem.setowner(cell);

    assertNull(previous);
    assertSame(cell, gem.getOwner());
    assertSame(gem, cell.getEntity());
  }

  @Test
  void setowner_movesEntityToNewCellAndClearsOldCell() {
    Gem gem = factory.createGem();
    EntityCell first = factory.createEntityCell();
    EntityCell second = factory.createEntityCell();
    gem.setowner(first);

    EntityCell previous = gem.setowner(second);

    assertSame(first, previous);
    assertSame(second, gem.getOwner());
    assertSame(gem, second.getEntity());
    assertNull(first.getEntity());
  }

  @Test
  void setowner_nullDetachesEntityAndReturnsPreviousOwner() {
    Gem gem = factory.createGem();
    EntityCell cell = factory.createEntityCell();
    gem.setowner(cell);

    EntityCell previous = gem.setowner(null);

    assertSame(cell, previous);
    assertNull(gem.getOwner());
    assertNull(cell.getEntity());
  }

  @Test
  void setowner_displacesExistingEntityAndClearsItsOwner() {
    Gem firstGem = factory.createGem();
    Gem secondGem = factory.createGem();
    EntityCell cell = factory.createEntityCell();
    firstGem.setowner(cell);

    secondGem.setowner(cell);

    assertSame(cell, secondGem.getOwner());
    assertSame(secondGem, cell.getEntity());
    assertNull(firstGem.getOwner());
  }

  @Test
  void setowner_allowsPlayerOnStopCell() {
    Player player = factory.createPlayer();
    StopCell stopCell = factory.createStopCell();

    EntityCell previous = player.setowner(stopCell);

    assertNull(previous);
    assertSame(stopCell, player.getOwner());
    assertSame(player, stopCell.getEntity());
  }

  @Test
  void setowner_rejectsNonPlayerOnStopCell() {
    Gem gem = factory.createGem();
    StopCell stopCell = factory.createStopCell();

    assertThrows(IllegalArgumentException.class, () -> gem.setowner(stopCell));
  }
}
