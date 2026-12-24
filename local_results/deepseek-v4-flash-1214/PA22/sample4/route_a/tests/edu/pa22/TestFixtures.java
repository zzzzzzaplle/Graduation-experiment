package edu.pa22;

import java.util.Map;
import java.util.Stack;

final class TestFixtures
{
  private TestFixtures()
  {
  }

  static Position pos(final int x, final int y)
  {
    final Position p = Pa22Factory.eINSTANCE.createPosition();
    p.setX(x);
    p.setY(y);
    return p;
  }

  static Player player(final int id)
  {
    final Player p = Pa22Factory.eINSTANCE.createPlayer();
    p.setId(id);
    return p;
  }

  static Box box(final int ownerId)
  {
    final Box b = Pa22Factory.eINSTANCE.createBox();
    b.setPlayerId(ownerId);
    return b;
  }

  static Empty empty()
  {
    return Pa22Factory.eINSTANCE.createEmpty();
  }

  static Wall wall()
  {
    return Pa22Factory.eINSTANCE.createWall();
  }

  static GameState state(
      final int width,
      final int height,
      final int undoQuota,
      final Map<Position, Entity> entities,
      final Position... destinations)
  {
    final GameState state = Pa22Factory.eINSTANCE.createGameState();
    state.setBoardWidth(width);
    state.setBoardHeight(height);
    state.setUndoQuota(undoQuota);
    for (final Position destination : destinations)
    {
      state.getDestinations().add(destination);
    }
    state.setEntities(entities);
    state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
    state.setHistory(new Stack<>());
    return state;
  }
}
