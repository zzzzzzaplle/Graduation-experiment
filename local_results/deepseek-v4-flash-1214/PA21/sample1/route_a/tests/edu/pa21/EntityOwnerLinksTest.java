package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class EntityOwnerLinksTest {

  @Test
  void test04_entity_owner_links_01() {
    final Gem gem = Pa21Factory.eINSTANCE.createGem();
    final EntityCell entityCell = Pa21Factory.eINSTANCE.createEntityCell();
    final EntityCell otherCell = Pa21Factory.eINSTANCE.createEntityCell();

    final EntityCell firstPrevious = gem.setowner(entityCell);
    assertNull(firstPrevious);
    assertSame(entityCell, gem.getOwner());
    assertSame(gem, entityCell.getEntity());

    final EntityCell secondPrevious = gem.setowner(otherCell);
    assertSame(entityCell, secondPrevious);
    assertSame(otherCell, gem.getOwner());
    assertSame(gem, otherCell.getEntity());
    assertNull(entityCell.getEntity());

    final EntityCell thirdPrevious = gem.setowner(null);
    assertSame(otherCell, thirdPrevious);
    assertNull(gem.getOwner());
    assertNull(otherCell.getEntity());

    final EntityCell finalPrevious = gem.setowner(entityCell);
    assertNull(finalPrevious);
    assertSame(entityCell, gem.getOwner());
    assertSame(gem, entityCell.getEntity());
  }

  @Test
  void test04_entity_owner_links_02() {
    final Gem gem = Pa21Factory.eINSTANCE.createGem();
    final EntityCell entityCell = Pa21Factory.eINSTANCE.createEntityCell();
    final EntityCell otherCell = Pa21Factory.eINSTANCE.createEntityCell();

    assertNull(gem.setowner(entityCell));
    assertSame(entityCell, gem.getOwner());
    assertSame(gem, entityCell.getEntity());

    assertSame(entityCell, gem.setowner(otherCell));
    assertSame(otherCell, gem.getOwner());
    assertSame(gem, otherCell.getEntity());
    assertNull(entityCell.getEntity());

    assertSame(otherCell, gem.setowner(null));
    assertNull(gem.getOwner());
    assertNull(otherCell.getEntity());

    final Player player = Pa21Factory.eINSTANCE.createPlayer();
    final StopCell stopCell = Pa21Factory.eINSTANCE.createStopCell();
    final EntityCell previous = player.setowner(stopCell);
    assertNull(previous);
    assertSame(stopCell, player.getOwner());
    assertSame(player, stopCell.getEntity());
  }
}
