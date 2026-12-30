package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class PositionOffsetOrNullByOffsetTest {

  @Test
  void test03_position_offset_or_null_by_offset_01() {
    final Position original = Fixtures.pos(5, 5);
    final PositionOffset offset = Fixtures.offset(1, 1);
    final Position result = original.offsetByOrNull2(offset, 5, 10);
    assertNull(result);
    assertEquals(5, original.getRow());
    assertEquals(5, original.getCol());
    assertEquals(1, offset.getDRow());
    assertEquals(1, offset.getDCol());
  }

  @Test
  void test03_position_offset_or_null_by_offset_02() {
    final Position original = Fixtures.pos(5, 5);
    final PositionOffset offset = Fixtures.offset(1, 1);
    final Position result = original.offsetByOrNull2(offset, 10, 10);
    assertNotNull(result);
    assertEquals(6, result.getRow());
    assertEquals(6, result.getCol());
    assertEquals(5, original.getRow());
    assertEquals(5, original.getCol());
    assertEquals(1, offset.getDRow());
    assertEquals(1, offset.getDCol());
  }
}
