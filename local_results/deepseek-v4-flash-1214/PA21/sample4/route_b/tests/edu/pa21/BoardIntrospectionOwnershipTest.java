package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.emf.common.util.EList;

import org.junit.jupiter.api.Test;

public class BoardIntrospectionOwnershipTest
{
  @Test
  public void boardQueriesAndEntityOwnershipBehaveAsSpecified()
  {
    final GameState state = ScenarioTestSupport.loadState(3,
        "WWWW",
        "WPGS",
        "WWWW");
    final GameBoard board = state.getGameBoard();
    final Pa21Factory factory = Pa21Factory.eINSTANCE;

    final EList<Cell> row = board.getRow(1);
    assertEquals(4, row.size());
    assertTrue(row.get(0) instanceof Wall);
    assertSame(board.getCell1(1, 1), row.get(1));
    assertSame(board.getCell1(1, 2), row.get(2));
    assertTrue(row.get(3) instanceof StopCell);

    final EList<Cell> col = board.getCol(2);
    assertEquals(3, col.size());
    assertTrue(col.get(0) instanceof Wall);
    assertSame(board.getCell1(1, 2), col.get(1));
    assertTrue(col.get(2) instanceof Wall);

    final Cell cell = board.getCell1(1, 2);
    assertTrue(cell instanceof EntityCell);
    assertTrue(((EntityCell) cell).getEntity() instanceof Gem);

    final Position inside = factory.createPosition();
    inside.setRow(1);
    inside.setCol(2);
    assertSame(cell, board.getCell2(inside));
    assertSame(cell, board.getEntityCell2(1, 2));
    assertSame(cell, board.getEntityCell1(inside));

    final Position wallPosition = factory.createPosition();
    wallPosition.setRow(0);
    wallPosition.setCol(0);
    assertNull(board.getEntityCell1(wallPosition));
    assertNull(board.getEntityCell2(-1, 0));
    assertNull(board.getEntityCell2(99, 99));
    assertTrue(board.getEntityCell2(1, 1) instanceof StopCell);
    assertEquals(1, board.getNumGems());

    final EntityCell localCell = factory.createEntityCell();
    final Gem gem = factory.createGem();
    assertNull(localCell.setentity(gem));
    assertSame(gem, localCell.getEntity());
    assertSame(localCell, gem.getOwner());
    assertSame(gem, localCell.setentity(null));
    assertNull(localCell.getEntity());
    assertNull(gem.getOwner());

    final StopCell stop = factory.createStopCell();
    final Player player = factory.createPlayer();
    assertNull(stop.setentity(player));
    assertSame(player, stop.getEntity());
    assertSame(stop, player.getOwner());
    assertSame(player, stop.setentity(null));
    assertNull(stop.getEntity());
    assertNull(player.getOwner());

    final EntityCell otherCell = factory.createEntityCell();
    final Gem otherGem = factory.createGem();
    otherCell.setEntity(otherGem);
    assertSame(otherCell, otherGem.getOwner());
    assertSame(otherCell, otherGem.setowner(null));
    assertNull(otherGem.getOwner());
    assertNull(otherGem.setowner(otherCell));
    assertSame(otherCell, otherGem.getOwner());
  }
}
