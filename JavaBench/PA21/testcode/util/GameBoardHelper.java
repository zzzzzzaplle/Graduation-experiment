package edu.pa21.util;

import edu.pa21.*;
import java.util.*;

/**
 * 辅助类，用于创建GameBoard并提供原构造函数的验证逻辑
 */
public class GameBoardHelper {

    /**
     * 创建GameBoard并进行验证
     * @param numRows 行数
     * @param numCols 列数
     * @param cells 单元格数组
     * @return 创建的GameBoard
     * @throws IllegalArgumentException 如果验证失败
     */
    public static GameBoard createGameBoard(int numRows, int numCols, Cell[][] cells) {
        // 验证行数匹配
        if (cells.length != numRows) {
            throw new IllegalArgumentException("Row count mismatch");
        }
        // 验证列数匹配
        if (cells.length > 0 && cells[0].length != numCols) {
            throw new IllegalArgumentException("Column count mismatch");
        }

        // 获取唯一的玩家
        Player player = getSinglePlayer(cells);

        // 验证宝石存在
        int numGems = getNumGems(cells);
        if (numGems == 0) {
            throw new IllegalArgumentException("No gems found");
        }

        // 验证宝石可达性
        if (!isAllGemsReachable(cells, numRows, numCols)) {
            throw new IllegalArgumentException("Not all gems are reachable");
        }

        // 创建EMF GameBoard对象
        GameBoard gameBoard = Pa21Factory.eINSTANCE.createGameBoard();
        gameBoard.setNumRows(numRows);
        gameBoard.setNumCols(numCols);
        gameBoard.setBoard(cells);
        gameBoard.setPlayer(player);

        return gameBoard;
    }

    /**
     * 获取唯一的玩家
     */
    private static Player getSinglePlayer(Cell[][] cells) {
        Player player = null;
        int playerCount = 0;

        for (Cell[] row : cells) {
            for (Cell cell : row) {
                if (cell instanceof EntityCell) {
                    Entity entity = ((EntityCell) cell).getEntity();
                    if (entity instanceof Player) {
                        player = (Player) entity;
                        playerCount++;
                    }
                }
            }
        }

        if (playerCount == 0) {
            throw new IllegalArgumentException("No player found");
        }
        if (playerCount > 1) {
            throw new IllegalArgumentException("Multiple players found");
        }

        return player;
    }

    /**
     * 获取宝石数量
     */
    public static int getNumGems(Cell[][] cells) {
        int count = 0;
        for (Cell[] row : cells) {
            for (Cell cell : row) {
                if (cell instanceof EntityCell) {
                    Entity entity = ((EntityCell) cell).getEntity();
                    if (entity instanceof Gem) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    /**
     * 获取宝石数量（从GameBoard）
     */
    public static int getNumGems(GameBoard gameBoard) {
        return getNumGems(gameBoard.getBoard());
    }

    /**
     * 检查所有宝石是否可达（使用BFS）
     */
    private static boolean isAllGemsReachable(Cell[][] cells, int numRows, int numCols) {
        // 找到玩家位置
        Position playerPos = null;
        List<Position> gemPositions = new ArrayList<>();

        for (int r = 0; r < numRows; r++) {
            for (int c = 0; c < numCols; c++) {
                Cell cell = cells[r][c];
                if (cell instanceof EntityCell) {
                    Entity entity = ((EntityCell) cell).getEntity();
                    if (entity instanceof Player) {
                        playerPos = createPosition(r, c);
                    } else if (entity instanceof Gem) {
                        gemPositions.add(createPosition(r, c));
                    }
                }
            }
        }

        if (playerPos == null || gemPositions.isEmpty()) {
            return true;
        }

        // BFS检查可达性
        // 注意：Position 是 EMF 对象，默认不按 (row,col) 做 equals/hashCode。
        // 用 HashSet<Position> 会导致 contains 永远为 false，从而 BFS 死循环。
        boolean[][] visited = new boolean[numRows][numCols];
        Queue<int[]> queue = new LinkedList<>();

        queue.add(new int[] {playerPos.getRow(), playerPos.getCol()});
        visited[playerPos.getRow()][playerPos.getCol()] = true;

        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            int r = cur[0];
            int c = cur[1];

            for (int[] dir : directions) {
                int newRow = r + dir[0];
                int newCol = c + dir[1];

                if (newRow >= 0 && newRow < numRows && newCol >= 0 && newCol < numCols) {
                    if (!visited[newRow][newCol]) {
                        Cell cell = cells[newRow][newCol];
                        // Wall不可通过
                        if (!(cell instanceof Wall)) {
                            visited[newRow][newCol] = true;
                            queue.add(new int[] {newRow, newCol});
                        }
                    }
                }
            }
        }

        // 检查所有宝石是否可达
        for (Position gemPos : gemPositions) {
            if (!visited[gemPos.getRow()][gemPos.getCol()]) {
                return false;
            }
        }

        return true;
    }

    private static Position createPosition(int row, int col) {
        Position pos = Pa21Factory.eINSTANCE.createPosition();
        pos.setRow(row);
        pos.setCol(col);
        return pos;
    }
}
