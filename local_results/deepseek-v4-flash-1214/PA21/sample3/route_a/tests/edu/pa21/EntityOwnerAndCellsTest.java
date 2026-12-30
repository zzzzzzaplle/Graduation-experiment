package edu.pa21;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EntityOwnerAndCellsTest {

    @Test
    @DisplayName("02_entity_owner_and_cells-01")
    void tc02_entity_owner_and_cells_01() {
        final EntityCell entityCellA = Pa21Factory.eINSTANCE.createEntityCell();
        final EntityCell entityCellB = Pa21Factory.eINSTANCE.createEntityCell();
        final Gem gemEntity = Pa21Factory.eINSTANCE.createGem();
        final Player playerEntity = Pa21Factory.eINSTANCE.createPlayer();
        final StopCell stopCell = Pa21Factory.eINSTANCE.createStopCell();

        assertNull(gemEntity.setowner(entityCellA));
        assertSame(entityCellA, gemEntity.getOwner());
        assertSame(entityCellA, gemEntity.setowner(entityCellB));
        assertSame(entityCellB, gemEntity.getOwner());

        assertNull(entityCellB.setentity(gemEntity));
        assertSame(gemEntity, entityCellB.getEntity());
        assertSame(entityCellB, gemEntity.getOwner());

        assertSame(gemEntity, entityCellB.setentity(playerEntity));
        assertSame(playerEntity, entityCellB.getEntity());
        assertSame(entityCellB, playerEntity.getOwner());
        assertNull(gemEntity.getOwner());

        assertNull(stopCell.setentity(playerEntity));
        assertSame(playerEntity, stopCell.getEntity());
        assertSame(stopCell, playerEntity.getOwner());
    }

    @Test
    @DisplayName("02_entity_owner_and_cells-02")
    void tc02_entity_owner_and_cells_02() {
        final EntityCell entityCellA = Pa21Factory.eINSTANCE.createEntityCell();
        final EntityCell entityCellB = Pa21Factory.eINSTANCE.createEntityCell();
        final Gem gemEntity = Pa21Factory.eINSTANCE.createGem();
        final Player playerEntity = Pa21Factory.eINSTANCE.createPlayer();
        final StopCell stopCell = Pa21Factory.eINSTANCE.createStopCell();
        final Mine mineEntity = Pa21Factory.eINSTANCE.createMine();

        assertNull(gemEntity.setowner(entityCellA));
        assertSame(entityCellA, gemEntity.getOwner());
        assertSame(entityCellA, gemEntity.setowner(entityCellB));
        assertSame(entityCellB, gemEntity.getOwner());

        assertNull(entityCellB.setentity(gemEntity));
        assertSame(gemEntity, entityCellB.getEntity());
        assertSame(entityCellB, gemEntity.getOwner());

        assertSame(gemEntity, entityCellB.setentity(playerEntity));
        assertSame(playerEntity, entityCellB.getEntity());
        assertSame(entityCellB, playerEntity.getOwner());
        assertNull(gemEntity.getOwner());

        assertThrows(IllegalArgumentException.class, () -> stopCell.setentity(mineEntity));
        assertNull(stopCell.getEntity());
        assertNull(mineEntity.getOwner());
    }
}
