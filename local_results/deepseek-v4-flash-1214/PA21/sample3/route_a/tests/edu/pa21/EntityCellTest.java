package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EntityCellTest {

    private EntityCell cell;

    @BeforeEach
    void setUp() {
        cell = Pa21Factory.eINSTANCE.createEntityCell();
    }

    @Test
    void setentityGemIntoEmptyCellReturnsNull() {
        Gem gem = Pa21Factory.eINSTANCE.createGem();

        Entity previous = cell.setentity(gem);

        assertNull(previous);
        assertSame(gem, cell.getEntity());
        assertSame(cell, gem.getOwner());
    }

    @Test
    void setentityNullOnEmptyCellReturnsNull() {
        assertNull(cell.setentity(null));
        assertNull(cell.getEntity());
    }

    @Test
    void setentityReplacesEntityAndReturnsOldEntity() {
        Gem gem = Pa21Factory.eINSTANCE.createGem();
        Mine mine = Pa21Factory.eINSTANCE.createMine();
        cell.setentity(gem);

        Entity previous = cell.setentity(mine);

        assertSame(gem, previous);
        assertSame(mine, cell.getEntity());
        assertSame(cell, mine.getOwner());
        assertNull(gem.getOwner());
    }

    @Test
    void setentityNullClearsCellAndDetachesOldEntity() {
        ExtraLife extraLife = Pa21Factory.eINSTANCE.createExtraLife();
        cell.setentity(extraLife);

        Entity previous = cell.setentity(null);

        assertSame(extraLife, previous);
        assertNull(cell.getEntity());
        assertNull(extraLife.getOwner());
    }

    @Test
    void setentitySameEntityReturnsItAndKeepsAssociation() {
        Gem gem = Pa21Factory.eINSTANCE.createGem();
        cell.setentity(gem);

        Entity previous = cell.setentity(gem);

        assertSame(gem, previous);
        assertSame(gem, cell.getEntity());
        assertSame(cell, gem.getOwner());
    }

    @Test
    void setentityPlayerWorksOnPlainEntityCell() {
        Player player = Pa21Factory.eINSTANCE.createPlayer();

        Entity previous = cell.setentity(player);

        assertNull(previous);
        assertSame(player, cell.getEntity());
        assertSame(cell, player.getOwner());
    }
}
