package edu.pa19;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;

final class ScenarioFixtures {

    static final String SIMPLE_MAP = String.join("\n",
            "WWWWW",
            "W...W",
            "W>..>",
            "W...W",
            "WWWWW");

    static final String FAILURE_MAP = String.join("\n",
            "WWWWW",
            "W.W.W",
            "W>..>",
            "W.W.W",
            "WWWWW");

    private ScenarioFixtures() {
    }

    static Pa19Helper helper() {
        return Pa19Factory.eINSTANCE.createPa19Helper();
    }

    static Coordinate coord(int row, int col) {
        Coordinate c = Pa19Factory.eINSTANCE.createCoordinate();
        c.setRow(row);
        c.setCol(col);
        return c;
    }

    static EList<Pipe> pipes(Pa19Helper helper, String... reps) {
        EList<Pipe> list = new BasicEList<Pipe>();
        for (String rep : reps) {
            list.add(helper.pipeFromString(rep));
        }
        return list;
    }

    static Game game(String mapRep, int delay, String... pipeReps) {
        Pa19Helper h = helper();
        EList<Pipe> pipeList = pipes(h, pipeReps);
        Game game = h.gameFromString(5, 5, delay, mapRep, pipeList);
        wireTerminations(game.getMap());
        return game;
    }

    static void wireTerminations(Map map) {
        Cell[][] cells = map.getCell();
        for (int r = 0; r < map.getRows(); r++) {
            for (int c = 0; c < map.getCols(); c++) {
                Cell cell = cells[r][c];
                if (cell instanceof TerminationCell) {
                    TerminationCell tc = (TerminationCell) cell;
                    if (tc.getType() == TerminationType.SOURCE) {
                        map.setSourceCell(tc);
                    } else if (tc.getType() == TerminationType.SINK) {
                        map.setSinkCell(tc);
                    }
                }
            }
        }
    }

    static FillableCell fillable(Game game, int row, int col) {
        return (FillableCell) game.getMap().getCell()[row][col];
    }
}
