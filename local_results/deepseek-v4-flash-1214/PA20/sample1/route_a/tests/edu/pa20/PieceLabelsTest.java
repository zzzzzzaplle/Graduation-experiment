package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class PieceLabelsTest
{
  @Test
  public void test_01_piece_labels_01()
  {
    Knight knight = Pa20Factory.eINSTANCE.createKnight();
    Archer archer = Pa20Factory.eINSTANCE.createArcher();
    assertEquals('K', knight.getLabel());
    assertEquals('A', archer.getLabel());
  }
}
