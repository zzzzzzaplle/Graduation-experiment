package edu.pa21;

import static edu.pa21.TestSupport.assertPos;
import static edu.pa21.TestSupport.assertRowCells;
import static edu.pa21.TestSupport.newState;
import static edu.pa21.TestSupport.position;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;

import org.junit.jupiter.api.Test;

class BoardQueriesAndPositionOffsetsTest
{
  private static final String[] ROWS = {
      "WWWW",
      "WPG.",
      "W..M",
      "WWWW"
  };

  @Test
  void boardQueryOperationsReturnExpectedCells()
  {
    GameState state = newState(3, ROWS);
    GameBoard board = state.getGameBoard();

    assertEquals(4, board.getNumRows());
    assertEquals(4, board.getNumCols());

    EList<Cell> row1 = board.getRow(1);
    assertRowCells(board, row1, 1);
    EList<Cell> col2 = board.getCol(2);
    assertEquals(4, col2.size());
    for (int r = 0; r < 4; r++)
    {
      assertSame(board.getCell1(r, 2), col2.get(r));
      assertPos(col2.get(r).getPosition(), r, 2);
    }

    Cell cell = board.getCell1(1, 2);
    assertSame(cell, board.getCell2(position(1, 2)));
    assertInstanceOf(Gem.class, ((EntityCell) cell).getEntity());

    EntityCell gemCell = board.getEntityCell2(1, 2);
    assertNotNull(gemCell);
    assertInstanceOf(Gem.class, gemCell.getEntity());
    assertSame(gemCell, board.getEntityCell1(position(1, 2)));

    assertNull(board.getEntityCell2(0, 0));
    assertNull(board.getEntityCell2(3, 3));
    assertNull(board.getEntityCell1(position(0, 0)));
    assertNull(board.getEntityCell1(position(3, 3)));

    EntityCell playerCell = board.getEntityCell2(1, 1);
    assertNotNull(playerCell);
    assertInstanceOf(Player.class, playerCell.getEntity());
    EntityCell mineCell = board.getEntityCell2(2, 3);
    assertNotNull(mineCell);
    assertInstanceOf(Mine.class, mineCell.getEntity());
    EntityCell emptyCell = board.getEntityCell2(1, 3);
    assertNotNull(emptyCell);
    assertNull(emptyCell.getEntity());

    assertEquals(1, board.getNumGems());
  }

  @Test
  void positionOffsetsAndBoundsChecks()
  {
    Position base = position(2, 2);

    Position off1 = base.offsetBy1(-1, 2);
    assertPos(off1, 1, 4);
    assertPos(base, 2, 2);

    PositionOffset offset = Pa21Factory.eINSTANCE.createPositionOffset();
    offset.setDRow(1);
    offset.setDCol(-1);

    Position off2 = base.offsetBy2(offset);
    assertPos(off2, 3, 1);
    assertPos(base, 2, 2);
    assertEquals(1, offset.getDRow());
    assertEquals(-1, offset.getDCol());

    Position inBounds = base.offsetByOrNull1(-2, 0, 4, 4);
    assertNotNull(inBounds);
    assertPos(inBounds, 0, 2);
    assertNull(base.offsetByOrNull1(0, 2, 4, 4));

    Position corner = position(0, 0);
    assertNull(corner.offsetByOrNull1(-1, 0, 4, 4));
    assertNull(corner.offsetByOrNull1(0, -1, 4, 4));
    Position zero = corner.offsetByOrNull1(0, 0, 4, 4);
    assertNotNull(zero);
    assertPos(zero, 0, 0);

    PositionOffset diagonal = Pa21Factory.eINSTANCE.createPositionOffset();
    diagonal.setDRow(1);
    diagonal.setDCol(1);
    Position diagResult = base.offsetByOrNull2(diagonal, 4, 4);
    assertNotNull(diagResult);
    assertPos(diagResult, 3, 3);

    PositionOffset far = Pa21Factory.eINSTANCE.createPositionOffset();
    far.setDRow(5);
    far.setDCol(0);
    assertNull(base.offsetByOrNull2(far, 4, 4));
    assertPos(base, 2, 2);
    assertTrue(base.offsetByOrNull2(far, 4, 4) == null);
  }
}
