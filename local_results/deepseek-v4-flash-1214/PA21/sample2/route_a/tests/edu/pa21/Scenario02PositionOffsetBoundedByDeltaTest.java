package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

public class Scenario02PositionOffsetBoundedByDeltaTest {

  @Test
  void test02_position_offset_bounded_by_delta_01() {
    // 02_position_offset_bounded_by_delta-01
    Position position = TestSupport.pos(2, 3);

    Position result = position.offsetByOrNull1(-2, -2, 3, 4);
    assertNotNull(result);
    assertEquals(0, result.getRow());
    assertEquals(1, result.getCol());
    assertEquals(2, position.getRow());
    assertEquals(3, position.getCol());
  }

  @Test
  void test02_position_offset_bounded_by_delta_02() {
    // 02_position_offset_bounded_by_delta-02
    Position position = TestSupport.pos(2, 3);

    Position result = position.offsetByOrNull1(0, 1, 3, 4);
    assertNull(result);
    assertEquals(2, position.getRow());
    assertEquals(3, position.getCol());
  }

  @Test
  void test02_position_offset_bounded_by_delta_03() {
    // 02_position_offset_bounded_by_delta-03
    Position position = TestSupport.pos(2, 3);

    Position result = position.offsetByOrNull1(-5, 0, 3, 4);
    assertNull(result);
    assertEquals(2, position.getRow());
    assertEquals(3, position.getCol());
  }
}
