package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

public class Scenario05EntitycellSetentityTest {

  @Test
  void test05_entitycell_setentity_01() {
    // 05_entitycell_setentity-01
    Entity oldEntity = TestSupport.F.createGem();
    Entity newEntity = TestSupport.F.createGem();
    EntityCell cell = TestSupport.entityCell(1, 1, oldEntity);

    Entity returned = cell.setentity(newEntity);
    assertSame(oldEntity, returned);
    assertSame(newEntity, cell.getEntity());
    assertSame(cell, newEntity.getOwner());
    assertNotSame(cell, oldEntity.getOwner());
  }

  @Test
  void test05_entitycell_setentity_02() {
    // 05_entitycell_setentity-02
    Entity oldEntity = TestSupport.F.createGem();
    EntityCell cell = TestSupport.entityCell(1, 1, oldEntity);

    Entity returned = cell.setentity(null);
    assertSame(oldEntity, returned);
    assertNull(cell.getEntity());
    assertNotSame(cell, oldEntity.getOwner());
  }

  @Test
  void test05_entitycell_setentity_03() {
    // 05_entitycell_setentity-03
    Entity oldEntity = TestSupport.F.createGem();
    EntityCell cell = TestSupport.entityCell(1, 1, oldEntity);

    Entity returned = cell.setentity(oldEntity);
    assertSame(oldEntity, returned);
    assertSame(oldEntity, cell.getEntity());
    assertSame(cell, oldEntity.getOwner());
  }
}
