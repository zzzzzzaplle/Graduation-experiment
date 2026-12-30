package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class Scenario06StopcellSetentityTest {

  @Test
  void test06_stopcell_setentity_01() {
    // 06_stopcell_setentity-01
    Player player = TestSupport.F.createPlayer();
    StopCell stopCell = TestSupport.stopCell(2, 2, player);

    Entity returned = stopCell.setentity(null);
    assertSame(player, returned);
    assertNull(stopCell.getEntity());
    assertNotSame(stopCell, player.getOwner());
  }

  @Test
  void test06_stopcell_setentity_02() {
    // 06_stopcell_setentity-02
    Player player = TestSupport.F.createPlayer();
    StopCell stopCell = TestSupport.stopCell(2, 2, null);

    Entity returned = stopCell.setentity(player);
    assertNull(returned);
    assertSame(player, stopCell.getEntity());
    assertSame(stopCell, player.getOwner());
  }

  @Test
  void test06_stopcell_setentity_03() {
    // 06_stopcell_setentity-03
    Gem gem = TestSupport.F.createGem();
    StopCell stopCell = TestSupport.stopCell(2, 2, null);

    assertThrows(IllegalArgumentException.class, () -> stopCell.setentity(gem));
    assertNull(stopCell.getEntity());
  }
}
