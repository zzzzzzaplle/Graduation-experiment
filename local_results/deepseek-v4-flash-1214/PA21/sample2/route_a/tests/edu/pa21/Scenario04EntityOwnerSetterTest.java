package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

public class Scenario04EntityOwnerSetterTest {

  @Test
  void test04_entity_owner_setter_01() {
    // 04_entity_owner_setter-01
    Entity entity = TestSupport.F.createGem();
    EntityCell cellA = TestSupport.entityCell(0, 0, null);

    EntityCell previousOwner = entity.setowner(cellA);
    assertNull(previousOwner);
    assertSame(cellA, entity.getOwner());
  }

  @Test
  void test04_entity_owner_setter_02() {
    // 04_entity_owner_setter-02
    Entity entity = TestSupport.F.createGem();
    EntityCell cellA = TestSupport.entityCell(0, 0, entity);
    EntityCell cellB = TestSupport.entityCell(0, 1, null);

    EntityCell previousOwner = entity.setowner(cellB);
    assertSame(cellA, previousOwner);
    assertSame(cellB, entity.getOwner());
  }

  @Test
  void test04_entity_owner_setter_03() {
    // 04_entity_owner_setter-03
    Entity entity = TestSupport.F.createGem();
    EntityCell cellA = TestSupport.entityCell(0, 0, entity);

    EntityCell previousOwner = entity.setowner(null);
    assertSame(cellA, previousOwner);
    assertNull(entity.getOwner());
  }
}
