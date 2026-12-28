package edu.pa21;

import static edu.pa21.Pa21TestSupport.assertPosition;
import static edu.pa21.Pa21TestSupport.board;
import static edu.pa21.Pa21TestSupport.boardController;
import static edu.pa21.Pa21TestSupport.cellHolds;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GameBoardControllerTest
{
  @Test
  void makeMoveInvalidWhenBlockedByBoundary()
  {
    GameBoard board = board("P..");
    GameBoardController controller = boardController(board);
    Player player = board.getPlayer();

    MoveResult result = controller.makeMove(Direction.UP);

    assertTrue(result instanceof Invalid);
    assertPosition(0, 0, result.getNewPosition());
    assertSame(player, board.getPlayer());
    assertPosition(0, 0, player.getOwner().getPosition());
    assertTrue(cellHolds(board, 0, 0, Player.class));
  }

  @Test
  void makeMoveInvalidWhenBlockedByWallAndBoardUnchanged()
  {
    GameBoard board = board("PW.");
    GameBoardController controller = boardController(board);
    Player player = board.getPlayer();

    MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Invalid);
    assertPosition(0, 0, result.getNewPosition());
    assertTrue(cellHolds(board, 0, 0, Player.class));
    assertTrue(board.getBoard()[0][1] instanceof Wall);
    assertPosition(0, 0, player.getOwner().getPosition());
  }

  @Test
  void makeMoveAliveStopsImmediatelyBeforeWall()
  {
    GameBoard board = board("P..W");
    GameBoardController controller = boardController(board);
    Player player = board.getPlayer();

    MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    Alive alive = (Alive) result;
    assertPosition(0, 2, result.getNewPosition());
    assertPosition(0, 0, alive.getOrigPosition());
    assertTrue(alive.getCollectedGems().isEmpty());
    assertTrue(alive.getCollectedExtraLives().isEmpty());
    assertTrue(cellHolds(board, 0, 2, Player.class));
    assertNull(((EntityCell) board.getBoard()[0][0]).getEntity());
    assertPosition(0, 2, player.getOwner().getPosition());
  }

  @Test
  void makeMoveAliveStopsAtBoardBoundary()
  {
    GameBoard board = board(
      "P.",
      "..",
      "..");
    GameBoardController controller = boardController(board);

    MoveResult result = controller.makeMove(Direction.DOWN);

    assertTrue(result instanceof Alive);
    assertPosition(2, 0, result.getNewPosition());
    assertTrue(cellHolds(board, 2, 0, Player.class));
    assertNull(((EntityCell) board.getBoard()[0][0]).getEntity());
  }

  @Test
  void makeMoveAliveLeftStopsBeforeWall()
  {
    GameBoard board = board(".W.P");
    GameBoardController controller = boardController(board);

    MoveResult result = controller.makeMove(Direction.LEFT);

    assertTrue(result instanceof Alive);
    assertPosition(0, 2, result.getNewPosition());
    assertTrue(cellHolds(board, 0, 2, Player.class));
  }

  @Test
  void makeMoveAliveCollectsGemRemovesItAndRecordsPosition()
  {
    GameBoard board = board("PG.W");
    GameBoardController controller = boardController(board);

    MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    Alive alive = (Alive) result;
    assertPosition(0, 2, result.getNewPosition());
    assertPosition(0, 0, alive.getOrigPosition());
    assertEquals(1, alive.getCollectedGems().size());
    assertPosition(0, 1, alive.getCollectedGems().get(0));
    assertTrue(alive.getCollectedExtraLives().isEmpty());
    assertFalse(cellHolds(board, 0, 1, Gem.class));
    assertNull(((EntityCell) board.getBoard()[0][1]).getEntity());
    assertTrue(cellHolds(board, 0, 2, Player.class));
  }

  @Test
  void makeMoveAliveCollectsExtraLifeRemovesItAndRecordsPosition()
  {
    GameBoard board = board("PL.W");
    GameBoardController controller = boardController(board);

    MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    Alive alive = (Alive) result;
    assertPosition(0, 2, result.getNewPosition());
    assertTrue(alive.getCollectedGems().isEmpty());
    assertEquals(1, alive.getCollectedExtraLives().size());
    assertPosition(0, 1, alive.getCollectedExtraLives().get(0));
    assertFalse(cellHolds(board, 0, 1, ExtraLife.class));
    assertNull(((EntityCell) board.getBoard()[0][1]).getEntity());
  }

  @Test
  void makeMoveAliveStopsOnStopCell()
  {
    GameBoard board = board("P.S.");
    GameBoardController controller = boardController(board);

    MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Alive);
    assertPosition(0, 2, result.getNewPosition());
    assertTrue(board.getBoard()[0][2] instanceof StopCell);
    assertTrue(cellHolds(board, 0, 2, Player.class));
    assertNull(((EntityCell) board.getBoard()[0][3]).getEntity());
  }

  @Test
  void makeMoveDeadAtMineKeepsBoardUnchangedAndDoesNotCollectEarlierGem()
  {
    GameBoard board = board("PGM.W");
    GameBoardController controller = boardController(board);
    Player player = board.getPlayer();

    MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Dead);
    Dead dead = (Dead) result;
    assertPosition(0, 0, result.getNewPosition());
    assertPosition(0, 0, dead.getOrigPosition());
    assertPosition(0, 2, dead.getMinePosition());
    assertTrue(cellHolds(board, 0, 0, Player.class));
    assertTrue(cellHolds(board, 0, 1, Gem.class));
    assertTrue(cellHolds(board, 0, 2, Mine.class));
    assertPosition(0, 0, player.getOwner().getPosition());
  }

  @Test
  void makeMoveDeadAtAdjacentMineRecordsMineAndOriginalPosition()
  {
    GameBoard board = board("PM.");
    GameBoardController controller = boardController(board);

    MoveResult result = controller.makeMove(Direction.RIGHT);

    assertTrue(result instanceof Dead);
    Dead dead = (Dead) result;
    assertPosition(0, 0, result.getNewPosition());
    assertPosition(0, 1, dead.getMinePosition());
    assertTrue(cellHolds(board, 0, 0, Player.class));
    assertTrue(cellHolds(board, 0, 1, Mine.class));
  }

  @Test
  void undoMoveRestoresPlayerAndCollectedGem()
  {
    GameBoard board = board("PG.W");
    GameBoardController controller = boardController(board);
    Player player = board.getPlayer();
    MoveResult move = controller.makeMove(Direction.RIGHT);
    assertTrue(move instanceof Alive);

    controller.undoMove(move);

    assertSame(player, board.getPlayer());
    assertPosition(0, 0, player.getOwner().getPosition());
    assertTrue(cellHolds(board, 0, 0, Player.class));
    assertNull(((EntityCell) board.getBoard()[0][2]).getEntity());
    assertTrue(cellHolds(board, 0, 1, Gem.class));
  }

  @Test
  void undoMoveRestoresPlayerAndCollectedExtraLife()
  {
    GameBoard board = board("PL..W");
    GameBoardController controller = boardController(board);
    MoveResult move = controller.makeMove(Direction.RIGHT);
    assertTrue(move instanceof Alive);
    assertPosition(0, 3, move.getNewPosition());

    controller.undoMove(move);

    Player player = board.getPlayer();
    assertNotNull(player);
    assertPosition(0, 0, player.getOwner().getPosition());
    assertTrue(cellHolds(board, 0, 0, Player.class));
    assertNull(((EntityCell) board.getBoard()[0][3]).getEntity());
    assertTrue(cellHolds(board, 0, 1, ExtraLife.class));
  }

  @Test
  void undoMoveEmptiesPostMoveCellForSimpleAliveMove()
  {
    GameBoard board = board("P.W");
    GameBoardController controller = boardController(board);
    MoveResult move = controller.makeMove(Direction.RIGHT);
    assertTrue(move instanceof Alive);
    assertPosition(0, 1, move.getNewPosition());
    assertTrue(cellHolds(board, 0, 1, Player.class));

    controller.undoMove(move);

    assertTrue(cellHolds(board, 0, 0, Player.class));
    assertNull(((EntityCell) board.getBoard()[0][1]).getEntity());
  }

  @Test
  void undoMoveEmptiesStopCellUsedAsPostMoveCell()
  {
    GameBoard board = board("P..S");
    GameBoardController controller = boardController(board);
    MoveResult move = controller.makeMove(Direction.RIGHT);
    assertTrue(move instanceof Alive);
    assertPosition(0, 3, move.getNewPosition());

    controller.undoMove(move);

    assertTrue(cellHolds(board, 0, 0, Player.class));
    assertNull(((StopCell) board.getBoard()[0][3]).getEntity());
  }
}
