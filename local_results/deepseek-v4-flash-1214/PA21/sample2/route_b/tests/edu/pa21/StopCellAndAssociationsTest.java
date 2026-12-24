package edu.pa21;

import static edu.pa21.TestSupport.assertCellEmpty;
import static edu.pa21.TestSupport.assertPos;
import static edu.pa21.TestSupport.newController;
import static edu.pa21.TestSupport.newState;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StopCellAndAssociationsTest
{
  @Test
  void slideStopsOnStopCellAndUndoRestoresPlayerPosition()
  {
    GameState state = newState(3,
        "WWWWW",
        "WP.S.",
        "WWWWW");
    GameBoard board = state.getGameBoard();
    GameController controller = newController(state);
    Player player = board.getPlayer();

    MoveResult result = controller.processMove(Direction.RIGHT);
    assertInstanceOf(Alive.class, result);
    Alive alive = (Alive) result;
    assertPos(alive.getOrigPosition(), 1, 1);
    assertPos(alive.getNewPosition(), 1, 3);
    assertTrue(alive.getCollectedGems().isEmpty());
    assertTrue(alive.getCollectedExtraLives().isEmpty());

    Cell stopped = board.getCell1(1, 3);
    assertInstanceOf(StopCell.class, stopped);
    assertSame(player, ((StopCell) stopped).getEntity());
    assertCellEmpty(board, 1, 1);
    assertCellEmpty(board, 1, 4);
    assertEquals(1, state.getNumMoves());
    assertEquals(1, state.getMoveStack().getMoves().size());

    assertTrue(controller.processUndo());
    assertInstanceOf(StopCell.class, board.getCell1(1, 3));
    assertCellEmpty(board, 1, 3);
    assertSame(player, TestSupport.entityCellAt(board, 1, 1).getEntity());
    assertEquals(1, state.getMoveStack().getPopCount());
    assertTrue(state.getMoveStack().isEmpty());
  }

  @Test
  void entitySetownerMaintainsBidirectionalAssociation()
  {
    EntityCell cellA = Pa21Factory.eINSTANCE.createEntityCell();
    EntityCell cellB = Pa21Factory.eINSTANCE.createEntityCell();
    Gem gem = Pa21Factory.eINSTANCE.createGem();

    assertNull(gem.setowner(cellA));
    assertSame(gem, cellA.getEntity());
    assertSame(cellA, gem.getOwner());

    assertSame(cellA, gem.setowner(cellB));
    assertNull(cellA.getEntity());
    assertSame(gem, cellB.getEntity());
    assertSame(cellB, gem.getOwner());

    assertSame(cellB, gem.setowner(null));
    assertNull(cellB.getEntity());
    assertNull(gem.getOwner());
  }

  @Test
  void entityCellSetentityReplacesEntityAndReturnsPrevious()
  {
    EntityCell cell = Pa21Factory.eINSTANCE.createEntityCell();
    Gem gem = Pa21Factory.eINSTANCE.createGem();
    Mine mine = Pa21Factory.eINSTANCE.createMine();

    assertNull(cell.setentity(gem));
    assertSame(gem, cell.getEntity());
    assertSame(cell, gem.getOwner());

    assertSame(gem, cell.setentity(mine));
    assertNull(gem.getOwner());
    assertSame(mine, cell.getEntity());
    assertSame(cell, mine.getOwner());

    assertSame(mine, cell.setentity(null));
    assertNull(mine.getOwner());
    assertNull(cell.getEntity());
  }

  @Test
  void stopCellSetentityOnlyTracksPlayerOwnership()
  {
    StopCell stop = Pa21Factory.eINSTANCE.createStopCell();
    Player p1 = Pa21Factory.eINSTANCE.createPlayer();
    Player p2 = Pa21Factory.eINSTANCE.createPlayer();

    assertNull(stop.setentity(p1));
    assertSame(p1, stop.getEntity());
    assertSame(stop, p1.getOwner());

    assertSame(p1, stop.setentity(p2));
    assertNull(p1.getOwner());
    assertSame(p2, stop.getEntity());
    assertSame(stop, p2.getOwner());

    assertSame(p2, stop.setentity(null));
    assertNull(p2.getOwner());
    assertNull(stop.getEntity());
  }
}
