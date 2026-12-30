package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

public class Scenario03PositionOffsetBoundedByObjectTest {

  @Test
  void test03_position_offset_bounded_by_object_01() {
    // 03_position_offset_bounded_by_object-01
    Position position = TestSupport.pos(2, 3);
    PositionOffset outOfBoundsOffset = TestSupport.F.createPositionOffset();
    outOfBoundsOffset.setDRow(1);
    outOfBoundsOffset.setDCol(-2);

    Position result = position.offsetByOrNull2(outOfBoundsOffset, 3, 4);
    assertNull(result);
    assertEquals(1, outOfBoundsOffset.getDRow());
    assertEquals(-2, outOfBoundsOffset.getDCol());
    assertEquals(2, position.getRow());
    assertEquals(3, position.getCol());
  }

  @Test
  void test03_position_offset_bounded_by_object_02() {
    // 03_position_offset_bounded_by_object-02
    Position position = TestSupport.pos(2, 3);
    PositionOffset inBoundsOffset = TestSupport.F.createPositionOffset();
    inBoundsOffset.setDRow(-1);
    inBoundsOffset.setDCol(-2);

    Position result = position.offsetByOrNull2(inBoundsOffset, 3, 4);
    assertNotNull(result);
    assertEquals(1, result.getRow());
    assertEquals(1, result.getCol());
    assertEquals(-1, inBoundsOffset.getDRow());
    assertEquals(-2, inBoundsOffset.getDCol());
    assertEquals(2, position.getRow());
    assertEquals(3, position.getCol());
  }
}
