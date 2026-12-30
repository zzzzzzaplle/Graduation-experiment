package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class StopCellSetEntityTest {

  @Test
  void test06_stop_cell_set_entity_01() {
    final StopCell stopCell = Pa21Factory.eINSTANCE.createStopCell();
    final Player player = Pa21Factory.eINSTANCE.createPlayer();

    final Entity previous = stopCell.setentity(player);
    assertNull(previous);
    assertSame(player, stopCell.getEntity());
    assertSame(stopCell, player.getOwner());
  }

  @Test
  void test06_stop_cell_set_entity_02() {
    final StopCell stopCell = Pa21Factory.eINSTANCE.createStopCell();
    final Player player = Pa21Factory.eINSTANCE.createPlayer();
    final Player secondPlayer = Pa21Factory.eINSTANCE.createPlayer();

    assertNull(stopCell.setentity(player));
    assertSame(player, stopCell.getEntity());

    final Entity previous = stopCell.setentity(secondPlayer);
    assertSame(player, previous);
    assertSame(secondPlayer, stopCell.getEntity());
    assertSame(stopCell, secondPlayer.getOwner());
    assertNull(player.getOwner());
  }

  @Test
  void test06_stop_cell_set_entity_03() {
    final StopCell stopCell = Pa21Factory.eINSTANCE.createStopCell();
    final Player player = Pa21Factory.eINSTANCE.createPlayer();

    assertNull(stopCell.setentity(player));
    assertSame(player, stopCell.getEntity());

    final Entity previous = stopCell.setentity(null);
    assertSame(player, previous);
    assertNull(stopCell.getEntity());
    assertNull(player.getOwner());
  }
}
