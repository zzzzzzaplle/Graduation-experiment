package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class EntityTest
{
  @Test
  void setownerSetsOwnerAndReturnsPreviousOwner()
  {
    Gem gem = Pa21Factory.eINSTANCE.createGem();
    EntityCell first = Pa21Factory.eINSTANCE.createEntityCell();
    EntityCell second = Pa21Factory.eINSTANCE.createEntityCell();

    EntityCell previous1 = gem.setowner(first);
    assertNull(previous1);
    assertSame(first, gem.getOwner());

    EntityCell previous2 = gem.setowner(second);
    assertSame(first, previous2);
    assertSame(second, gem.getOwner());
  }

  @Test
  void setownerWithNullClearsOwnerAndReturnsPrevious()
  {
    Gem gem = Pa21Factory.eINSTANCE.createGem();
    EntityCell cell = Pa21Factory.eINSTANCE.createEntityCell();
    gem.setowner(cell);

    EntityCell previous = gem.setowner(null);

    assertSame(cell, previous);
    assertNull(gem.getOwner());
  }

  @Test
  void setownerAllowsPlayerOwnedByStopCell()
  {
    Player player = Pa21Factory.eINSTANCE.createPlayer();
    StopCell stopCell = Pa21Factory.eINSTANCE.createStopCell();

    EntityCell previous = player.setowner(stopCell);

    assertNull(previous);
    assertSame(stopCell, player.getOwner());
  }
}
