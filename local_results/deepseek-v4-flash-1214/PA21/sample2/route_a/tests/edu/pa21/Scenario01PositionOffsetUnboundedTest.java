package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

public class Scenario01PositionOffsetUnboundedTest {

  @Test
  void test01_position_offset_unbounded_01() {
    // 01_position_offset_unbounded-01
    Position position = TestSupport.pos(2, 3);
    PositionOffset offset = TestSupport.F.createPositionOffset();
    offset.setDRow(1);
    offset.setDCol(-1);

    Position shifted = position.offsetBy1(1, 2);
    assertNotNull(shifted);
    assertEquals(3, shifted.getRow());
    assertEquals(5, shifted.getCol());
    assertEquals(2, position.getRow());
    assertEquals(3, position.getCol());

    Position shiftedByOffset = position.offsetBy2(offset);
    assertNotNull(shiftedByOffset);
    assertEquals(3, shiftedByOffset.getRow());
    assertEquals(2, shiftedByOffset.getCol());
    assertEquals(1, offset.getDRow());
    assertEquals(-1, offset.getDCol());
    assertEquals(2, position.getRow());
    assertEquals(3, position.getCol());
  }

  @Test
  void test01_position_offset_unbounded_02() {
    // 01_position_offset_unbounded-02
    Position position = TestSupport.pos(2, 3);
    PositionOffset offset = TestSupport.F.createPositionOffset();
    offset.setDRow(1);
    offset.setDCol(-1);

    Position shifted = position.offsetBy1(-5, -7);
    assertNotNull(shifted);
    assertEquals(-3, shifted.getRow());
    assertEquals(-4, shifted.getCol());
    assertEquals(2, position.getRow());
    assertEquals(3, position.getCol());

    Position shiftedByOffset = position.offsetBy2(offset);
    assertNotNull(shiftedByOffset);
    assertEquals(3, shiftedByOffset.getRow());
    assertEquals(2, shiftedByOffset.getCol());
    assertEquals(1, offset.getDRow());
    assertEquals(-1, offset.getDCol());
    assertEquals(2, position.getRow());
    assertEquals(3, position.getCol());
  }
}
