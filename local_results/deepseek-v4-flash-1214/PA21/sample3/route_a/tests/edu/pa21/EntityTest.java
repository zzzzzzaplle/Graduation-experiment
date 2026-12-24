package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class EntityTest {

    @Test
    void setownerAttachesUnownedEntityAndReturnsNull() {
        Gem gem = Pa21Factory.eINSTANCE.createGem();
        EntityCell cell = Pa21Factory.eINSTANCE.createEntityCell();

        EntityCell previous = gem.setowner(cell);

        assertNull(previous);
        assertSame(cell, gem.getOwner());
        assertSame(gem, cell.getEntity());
    }

    @Test
    void setownerMovesEntityToNewCellAndReturnsOldOwner() {
        Gem gem = Pa21Factory.eINSTANCE.createGem();
        EntityCell oldCell = Pa21Factory.eINSTANCE.createEntityCell();
        EntityCell newCell = Pa21Factory.eINSTANCE.createEntityCell();

        gem.setowner(oldCell);
        EntityCell previous = gem.setowner(newCell);

        assertSame(oldCell, previous);
        assertSame(newCell, gem.getOwner());
        assertSame(gem, newCell.getEntity());
        assertNull(oldCell.getEntity());
    }

    @Test
    void setownerNullDetachesEntity() {
        Mine mine = Pa21Factory.eINSTANCE.createMine();
        EntityCell cell = Pa21Factory.eINSTANCE.createEntityCell();
        mine.setowner(cell);

        EntityCell previous = mine.setowner(null);

        assertSame(cell, previous);
        assertNull(mine.getOwner());
        assertNull(cell.getEntity());
    }

    @Test
    void setownerAllowsPlayerOnStopCell() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();
        StopCell stopCell = Pa21Factory.eINSTANCE.createStopCell();

        EntityCell previous = player.setowner(stopCell);

        assertNull(previous);
        assertSame(stopCell, player.getOwner());
        assertSame(player, stopCell.getEntity());
    }

    @Test
    void setownerRejectsNonPlayerOnStopCell() {
        Gem gem = Pa21Factory.eINSTANCE.createGem();
        StopCell stopCell = Pa21Factory.eINSTANCE.createStopCell();

        assertThrows(IllegalArgumentException.class, () -> gem.setowner(stopCell));
        assertNull(gem.getOwner());
        assertNull(stopCell.getEntity());
    }
}
