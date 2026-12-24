package edu.pa22;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.Test;

class Scenario01MapConstructionAndDirectionsTest {

    @Test
    void mapConstructionStoresEntitiesAndReportsDistinctPlayerIds() {
        PA22Helper helper = Pa22Factory.eINSTANCE.createPA22Helper();
        GameMap map = helper.createGameMap1(4, 2, null, 3);

        assertEquals(4, map.getMaxWidth());
        assertEquals(2, map.getMaxHeight());
        assertEquals(3, map.getUndoLimit());

        Wall wall = Pa22Factory.eINSTANCE.createWall();
        Player a = Pa22Factory.eINSTANCE.createPlayer();
        a.setId(0);
        Player b = Pa22Factory.eINSTANCE.createPlayer();
        b.setId(1);
        Box box = Pa22Factory.eINSTANCE.createBox();
        box.setPlayerId(0);

        map.putEntity(TestGameSupport.pos(0, 0), wall);
        map.putEntity(TestGameSupport.pos(1, 0), a);
        map.putEntity(TestGameSupport.pos(2, 0), b);

        EList<Integer> ids = map.getPlayerIds();
        assertNotNull(ids);
        assertEquals(2, ids.size());
        Set<Integer> idSet = new HashSet<>(ids);
        assertTrue(idSet.contains(0));
        assertTrue(idSet.contains(1));

        map.putEntity(TestGameSupport.pos(3, 0), box);
        EList<Integer> idsAfterBox = map.getPlayerIds();
        assertEquals(2, idsAfterBox.size());
        assertTrue(new HashSet<>(idsAfterBox).containsAll(Set.of(0, 1)));

        map.putEntity(TestGameSupport.pos(3, 0), null);
        assertTrue(map.getMap().containsKey(TestGameSupport.pos(3, 0)));
        assertEquals(null, map.getMap().get(TestGameSupport.pos(3, 0)));
    }

    @Test
    void directionActionsComputeAdjacentPositionsWithoutMutatingSource() {
        Position source = TestGameSupport.pos(2, 2);

        Up up = Pa22Factory.eINSTANCE.createUp();
        Down down = Pa22Factory.eINSTANCE.createDown();
        Left left = Pa22Factory.eINSTANCE.createLeft();
        Right right = Pa22Factory.eINSTANCE.createRight();

        Position upPos = up.nextPosition(source);
        Position downPos = down.nextPosition(source);
        Position leftPos = left.nextPosition(source);
        Position rightPos = right.nextPosition(source);

        assertEquals(2, upPos.getX());
        assertEquals(1, upPos.getY());
        assertEquals(2, downPos.getX());
        assertEquals(3, downPos.getY());
        assertEquals(1, leftPos.getX());
        assertEquals(2, leftPos.getY());
        assertEquals(3, rightPos.getX());
        assertEquals(2, rightPos.getY());

        assertNotSame(source, upPos);
        assertNotSame(source, downPos);
        assertNotSame(source, leftPos);
        assertNotSame(source, rightPos);
        assertEquals(2, source.getX());
        assertEquals(2, source.getY());

        Position corner = TestGameSupport.pos(0, 0);
        assertEquals(-1, up.nextPosition(corner).getY());
        assertEquals(-1, left.nextPosition(corner).getX());
    }
}
