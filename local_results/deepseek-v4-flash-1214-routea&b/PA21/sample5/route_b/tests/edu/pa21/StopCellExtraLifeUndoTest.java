package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class StopCellExtraLifeUndoTest {

    private GameState state;
    private GameController controller;
    private Player player;

    @BeforeEach
    void setUp() {
        state = InertiaFixtures.stateFrom(2,
                "WWWWW",
                "WPLSW",
                "WGWWW",
                "WWWWW");
        player = state.getGameBoard().getPlayer();
        controller = InertiaFixtures.controllerFor(state);
    }

    @Test
    void slideStopsOnStopCellCollectsExtraLifeAndUndoReversesIt() {
        final MoveResult result = controller.processMove(Direction.RIGHT);

        assertTrue(result instanceof Alive);
        final Alive alive = (Alive) result;
        InertiaFixtures.assertPos(alive.getNewPosition(), 1, 3);
        InertiaFixtures.assertPos(alive.getOrigPosition(), 1, 1);
        assertEquals(1, alive.getCollectedExtraLives().size());
        InertiaFixtures.assertPos(alive.getCollectedExtraLives().get(0), 1, 2);
        assertTrue(alive.getCollectedGems().isEmpty());

        final Cell stop = state.getGameBoard().getCell1(1, 3);
        assertTrue(stop instanceof StopCell);
        final StopCell stopCell = (StopCell) stop;
        assertSame(player, stopCell.getEntity());
        assertSame(stopCell, player.getOwner());
        assertNull(InertiaFixtures.entityCellAt(state, 1, 1).getEntity());
        assertNull(InertiaFixtures.entityCellAt(state, 1, 2).getEntity());

        assertEquals(1, state.getNumMoves());
        assertEquals(0, state.getNumDeaths());
        assertEquals(3, state.getNumLives());
        assertEquals(3, state.getnumLives());
        assertEquals(1, state.getNumGems());
        assertEquals(19, state.getScore());
        assertEquals(1, state.getMoveStack().getMoves().size());
        assertSame(alive, state.getMoveStack().peek());

        assertTrue(controller.processUndo());

        assertSame(player, InertiaFixtures.entityCellAt(state, 1, 1).getEntity());
        assertSame(InertiaFixtures.entityCellAt(state, 1, 1), player.getOwner());
        assertNull(stopCell.getEntity());
        assertTrue(InertiaFixtures.entityCellAt(state, 1, 2).getEntity() instanceof ExtraLife);
        assertTrue(InertiaFixtures.entityCellAt(state, 2, 1).getEntity() instanceof Gem);

        assertEquals(2, state.getNumLives());
        assertEquals(2, state.getnumLives());
        assertEquals(1, state.getNumMoves());
        assertEquals(1, state.getMoveStack().getPopCount());
        assertTrue(state.getMoveStack().isEmpty());
        assertEquals(17, state.getScore());
    }

    @Test
    void stopCellAcceptsOnlyPlayerOrNull() {
        final Pa21Factory f = Pa21Factory.eINSTANCE;
        final StopCell stop = f.createStopCell();
        final Player p = f.createPlayer();

        assertNull(stop.setentity(p));
        assertSame(p, stop.getEntity());
        assertSame(stop, p.getOwner());

        assertThrows(IllegalArgumentException.class, () -> stop.setentity(f.createGem()));
        assertSame(p, stop.getEntity());

        assertSame(p, stop.setentity(null));
        assertNull(stop.getEntity());
    }

    @Test
    void entityCellAndEntityMaintainOwnershipAndReturnPreviousValues() {
        final Pa21Factory f = Pa21Factory.eINSTANCE;
        final EntityCell cell = f.createEntityCell();
        final Gem gem = f.createGem();
        final Mine mine = f.createMine();

        assertNull(cell.setentity(gem));
        assertSame(gem, cell.getEntity());
        assertSame(cell, gem.getOwner());

        assertSame(gem, cell.setentity(mine));
        assertSame(mine, cell.getEntity());
        assertSame(cell, mine.getOwner());
        assertNull(gem.getOwner());

        assertSame(mine, cell.setentity(null));
        assertNull(cell.getEntity());
        assertNull(mine.getOwner());

        final EntityCell other = f.createEntityCell();
        final Player p = f.createPlayer();
        assertNull(other.setentity(p));
        assertSame(other, p.getOwner());

        final EntityCell target = f.createEntityCell();
        final EntityCell previousOwner = p.setowner(target);
        assertSame(other, previousOwner);
        assertSame(target, p.getOwner());
    }
}
