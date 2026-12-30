package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class PieceLabelsTest {

  @Test
  void test_12_piece_labels_01() {
    RandomPlayer p1 = TestModelSupportTest.randomPlayer("P1", Color.BLACK);
    RandomPlayer p2 = TestModelSupportTest.randomPlayer("P2", Color.WHITE);
    Piece knight = TestModelSupportTest.knight(p1);
    Piece archer = TestModelSupportTest.archer(p2);
    assertEquals('K', knight.getLabel());
    assertEquals('A', archer.getLabel());
  }

}
