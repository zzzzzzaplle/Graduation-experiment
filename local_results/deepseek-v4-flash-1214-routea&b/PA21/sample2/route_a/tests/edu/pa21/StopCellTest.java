package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StopCellTest {

  private Pa21Factory factory;

  @BeforeEach
  void setUp() {
    factory = Pa21Factory.eINSTANCE;
  }

  @Test
  void setentity_acceptsPlayerAndReturnsPreviousNull() {
    StopCell stopCell = factory.createStopCell();
    Player player = factory.createPlayer();

    Entity previous = stopCell.setentity(player);

    assertNull(previous);
    assertSame(player, stopCell.getEntity());
    assertSame(stopCell, player.getOwner());
  }

  @Test
  void setentity_replacesPlayerAndClearsOldOwner() {
    StopCell stopCell = factory.createStopCell();
    Player first = factory.createPlayer();
    Player second = factory.createPlayer();
    stopCell.setentity(first);

    Entity previous = stopCell.setentity(second);

    assertSame(first, previous);
    assertSame(second, stopCell.getEntity());
    assertSame(stopCell, second.getOwner());
    assertNull(first.getOwner());
  }

  @Test
  void setentity_nullClearsStopCellAndOwner() {
    StopCell stopCell = factory.createStopCell();
    Player player = factory.createPlayer();
    stopCell.setentity(player);

    Entity previous = stopCell.setentity(null);

    assertSame(player, previous);
    assertNull(stopCell.getEntity());
    assertNull(player.getOwner());
  }

  @Test
  void setentity_rejectsNonPlayerEntity() {
    StopCell stopCell = factory.createStopCell();
    Gem gem = factory.createGem();

    assertThrows(IllegalArgumentException.class, () -> stopCell.setentity(gem));
    assertNull(stopCell.getEntity());
  }
}
