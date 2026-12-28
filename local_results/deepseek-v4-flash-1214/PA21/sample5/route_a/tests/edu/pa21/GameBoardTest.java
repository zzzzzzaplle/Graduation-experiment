package edu.pa21;

import static edu.pa21.Pa21TestSupport.board;
import static edu.pa21.Pa21TestSupport.position;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameBoardTest
{
  private GameBoard gameBoard;

  @BeforeEach
  void setUp()
  {
    gameBoard = board(
      "WG.M",
      ".PSL");
  }

  @Test
  void getRowReturnsCellsInColumnOrder()
  {
    EList<Cell> row0 = gameBoard.getRow(0);
    EList<Cell> row1 = gameBoard.getRow(1);

    assertEquals(4, row0.size());
    assertEquals(4, row1.size());
    for (int c = 0; c < 4; c++)
    {
      assertSame(gameBoard.getBoard()[0][c], row0.get(c));
      assertSame(gameBoard.getBoard()[1][c], row1.get(c));
    }
  }

  @Test
  void getColReturnsCellsInRowOrder()
  {
    EList<Cell> col1 = gameBoard.getCol(1);
    EList<Cell> col3 = gameBoard.getCol(3);

    assertEquals(2, col1.size());
    assertEquals(2, col3.size());
    assertSame(gameBoard.getBoard()[0][1], col1.get(0));
    assertSame(gameBoard.getBoard()[1][1], col1.get(1));
    assertSame(gameBoard.getBoard()[0][3], col3.get(0));
    assertSame(gameBoard.getBoard()[1][3], col3.get(1));
  }

  @Test
  void getCell1ReturnsCellAtCoordinates()
  {
    for (int r = 0; r < 2; r++)
    {
      for (int c = 0; c < 4; c++)
      {
        assertSame(gameBoard.getBoard()[r][c], gameBoard.getCell1(r, c));
      }
    }
  }

  @Test
  void getCell2ReturnsCellAtPosition()
  {
    Cell expected = gameBoard.getBoard()[0][1];
    Cell actual = gameBoard.getCell2(position(0, 1));

    assertSame(expected, actual);
  }

  @Test
  void getEntityCell2ReturnsEntityCellOrNullForWallAndOutOfBounds()
  {
    assertNotNull(gameBoard.getEntityCell2(0, 1));
    assertSame(gameBoard.getBoard()[0][1], gameBoard.getEntityCell2(0, 1));
    assertSame(gameBoard.getBoard()[1][1], gameBoard.getEntityCell2(1, 1));
    assertSame(gameBoard.getBoard()[1][2], gameBoard.getEntityCell2(1, 2));

    assertNull(gameBoard.getEntityCell2(0, 0));
    assertNull(gameBoard.getEntityCell2(-1, 0));
    assertNull(gameBoard.getEntityCell2(2, 0));
    assertNull(gameBoard.getEntityCell2(0, 4));
    assertNull(gameBoard.getEntityCell2(0, -1));
  }

  @Test
  void getEntityCell1ReturnsEntityCellOrNullForWallAndOutOfBounds()
  {
    assertSame(gameBoard.getBoard()[0][1], gameBoard.getEntityCell1(position(0, 1)));
    assertSame(gameBoard.getBoard()[1][1], gameBoard.getEntityCell1(position(1, 1)));
    assertSame(gameBoard.getBoard()[1][2], gameBoard.getEntityCell1(position(1, 2)));

    assertNull(gameBoard.getEntityCell1(position(0, 0)));
    assertNull(gameBoard.getEntityCell1(position(-1, 0)));
    assertNull(gameBoard.getEntityCell1(position(2, 0)));
    assertNull(gameBoard.getEntityCell1(position(0, 4)));
  }

  @Test
  void getNumGemsCountsRemainingGems()
  {
    assertEquals(1, gameBoard.getNumGems());
  }

  @Test
  void getNumGemsReturnsZeroWhenNoGemOnBoard()
  {
    GameBoard noGems = board("P.W");

    assertEquals(0, noGems.getNumGems());
  }

  @Test
  void getNumGemsCountsMultipleGemsAndIgnoresOtherEntities()
  {
    GameBoard manyGems = board(
      "PG..",
      "GPML");

    assertEquals(2, manyGems.getNumGems());
  }
}
