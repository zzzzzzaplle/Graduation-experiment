package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class PositionOffsetOrNullByDeltaTest {

  @Test
  void test02_position_offset_or_null_by_delta_01() {
    final Position original = Fixtures.pos(5, 5);
    final Position result = original.offsetByOrNull1(5, 0, 10, 10);
    assertNull(result);
    assertEquals(5, original.getRow());
    assertEquals(5, original.getCol());
  }

  @Test
  void test02_position_offset_or_null_by_delta_02() {
    final Position original = Fixtures.pos(5, 5);
    final Position result = original.offsetByOrNull1(1, 1, 10, 10);
    assertNotNull(result);
    assertEquals(6, result.getRow());
    assertEquals(6, result.getCol());
    assertEquals(5, original.getRow());
    assertEquals(5, original.getCol());
  }
}
