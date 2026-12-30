package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import org.junit.jupiter.api.Test;

class PositionOffsetUncheckedTest {

  @Test
  void test01_position_offset_unchecked_01() {
    final Position original = Fixtures.pos(5, 5);

    final Position byDelta = original.offsetBy1(2, 3);
    assertNotNull(byDelta);
    assertEquals(7, byDelta.getRow());
    assertEquals(8, byDelta.getCol());
    assertEquals(5, original.getRow());
    assertEquals(5, original.getCol());

    final PositionOffset offset = Fixtures.offset(1, 4);
    final Position byOffset = original.offsetBy2(offset);
    assertNotNull(byOffset);
    assertEquals(6, byOffset.getRow());
    assertEquals(9, byOffset.getCol());
    assertNotSame(original, byOffset);
    assertEquals(5, original.getRow());
    assertEquals(5, original.getCol());
    assertEquals(1, offset.getDRow());
    assertEquals(4, offset.getDCol());
  }
}
