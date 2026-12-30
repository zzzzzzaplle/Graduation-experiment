package edu.pa20;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PieceLabelsTest {

    @Test
    void test01_piece_labels_01() {
        Knight knight = Pa20Factory.eINSTANCE.createKnight();
        Archer archer = Pa20Factory.eINSTANCE.createArcher();

        assertEquals('K', knight.getLabel(), "returned label is 'K'");
        assertEquals('A', archer.getLabel(), "returned label is 'A'");
    }
}
