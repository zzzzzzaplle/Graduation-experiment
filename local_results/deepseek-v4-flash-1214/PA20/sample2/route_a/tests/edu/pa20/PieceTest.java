package edu.pa20;

import static edu.pa20.TestSupportTest.hasMove;
import static edu.pa20.TestSupportTest.knight;
import static edu.pa20.TestSupportTest.move;
import static edu.pa20.TestSupportTest.newGame;
import static edu.pa20.TestSupportTest.place;
import static edu.pa20.TestSupportTest.randomPlayer;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

public class PieceTest
{
  @Test
  void knightLabelIsK()
  {
    Piece piece = Pa20Factory.eINSTANCE.createKnight();
    assertEquals('K', piece.getLabel());
  }

  @Test
  void archerLabelIsA()
  {
    Piece piece = Pa20Factory.eINSTANCE.createArcher();
    assertEquals('A', piece.getLabel());
  }

  @Test
  void pieceReferenceDispatchesKnightAvailableMoves()
  {
    Player p1 = randomPlayer("P1", Color.RED);
    Player p2 = randomPlayer("P2", Color.BLUE);
    JesonMor game = newGame(5, 0, p1, p2);
    Knight k = knight(p1);
    game.getBoard()[0][0] = k;
    Piece piece = k;
    EList<Move> result = piece.getAvailableMoves(game, place(0, 0));
    List<Move> list = result;
    assertEquals(2, list.size());
    assertTrue(hasMove(list, 0, 0, 2, 1));
    assertTrue(hasMove(list, 0, 0, 1, 2));
  }
}
