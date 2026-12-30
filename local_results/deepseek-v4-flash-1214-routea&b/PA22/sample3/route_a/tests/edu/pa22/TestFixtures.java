package edu.pa22;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

final class TestFixtures {

    private TestFixtures() {
    }

    static Position pos(int x, int y) {
        Position p = Pa22Factory.eINSTANCE.createPosition();
        p.setX(x);
        p.setY(y);
        return p;
    }

    static GameMap gameMap(int width, int height, int undoLimit) {
        GameMap map = Pa22Factory.eINSTANCE.createGameMap();
        map.setMaxWidth(width);
        map.setMaxHeight(height);
        map.setUndoLimit(undoLimit);
        map.setMap(new HashMap<>());
        return map;
    }

    static GameState state(int width, int height, int undoQuota,
                           Map<Position, Entity> entities, Position... destinations) {
        GameState state = Pa22Factory.eINSTANCE.createGameState();
        init(state, width, height, undoQuota, entities, destinations);
        return state;
    }

    static void init(GameState state, int width, int height, int undoQuota,
                     Map<Position, Entity> entities, Position... destinations) {
        state.setBoardWidth(width);
        state.setBoardHeight(height);
        state.setUndoQuota(undoQuota);
        state.setEntities(entities);
        state.getDestinations().clear();
        state.getDestinations().addAll(Arrays.asList(destinations));
        state.setHistory(new Stack<>());
        state.setCurrentTransition(Pa22Factory.eINSTANCE.createGameStateTransition());
    }

    static Map<Position, Entity> entities() {
        return new HashMap<>();
    }

    static Entity empty() {
        return Pa22Factory.eINSTANCE.createEmpty();
    }

    static Entity wall() {
        return Pa22Factory.eINSTANCE.createWall();
    }

    static Player player(int id) {
        Player p = Pa22Factory.eINSTANCE.createPlayer();
        p.setId(id);
        return p;
    }

    static Box box(int ownerId) {
        Box b = Pa22Factory.eINSTANCE.createBox();
        b.setPlayerId(ownerId);
        return b;
    }

    static void put(Map<Position, Entity> map, int x, int y, Entity entity) {
        map.put(pos(x, y), entity);
    }

    static boolean isEmptyTransition(GameStateTransition transition) {
        return transition == null
                || transition.getMoves() == null
                || transition.getMoves().isEmpty();
    }
}
