package edu.pa21; // 建议放在一个单独的 engine 或 runner 包下

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.util.Objects;
import java.util.Locale;
/**
 * 适配 EMF 版本的 Inertia 游戏引擎
 * 该类不属于 Ecore 模型，仅作为手写代码驱动模型运行
 */
public class InertiaTextGame {

    private static final BufferedReader STDIN_READER = new BufferedReader(new InputStreamReader(System.in));

    private final GameController controller;
    private final GameBoardView view; // 注意：根据你的 Ecore 模型，这里使用 GameBoardView
    private final boolean useUnicodeChars;

    /**
     * 适配 EMF 的构造函数
     * @param gameState 初始游戏状态（由 Serializer 解析生成）
     * @param useUnicodeChars 是否使用 Unicode 字符
     */
    public InertiaTextGame(final GameState gameState, final boolean useUnicodeChars) {
        Objects.requireNonNull(gameState);

        // 核心适配：使用 Factory 创建实例
        this.controller = Pa21Factory.eINSTANCE.createGameController();
        this.controller.setGameState(gameState);

        // 使用你模型中定义的 GameBoardView
        this.view = Pa21Factory.eINSTANCE.createGameBoardView();
        this.view.setGameBoard(gameState.getGameBoard());

        this.useUnicodeChars = useUnicodeChars;
    }

    /**
     * 运行游戏主循环
     */
    public void run() {
        GameState state = controller.getGameState();

        while (!state.hasWon() && !state.hasLost()) {
            view.output(useUnicodeChars);

            final String userInput = waitUserInput("Enter Your Move (U/D/L/R/UNDO/QUIT): ", false);
            if (userInput == null || userInput.equalsIgnoreCase("QUIT") || userInput.equalsIgnoreCase("Q")) {
                break;
            }

            if (userInput.equalsIgnoreCase("UNDO")) {
                final boolean result = controller.processUndo();
                if (!result) {
                    System.out.println("No more steps to undo!");
                }
                continue;
            }

            final Direction direction = parseDirection(userInput);
            if (direction == null) {
                System.out.println("Invalid choice!");
                waitUserInput("Press [ENTER] to continue...", true);
                continue;
            }

            final MoveResult moveResult = controller.processMove(direction);
            
            if (moveResult instanceof Invalid) {
                System.out.println("Invalid move!");
                waitUserInput("Press [ENTER] to continue...", true);
            } else if (moveResult instanceof Dead) {
                System.out.println("You died!");

                if (state.hasLost()) {
                    break;
                }
                waitUserInput("Press [ENTER] to continue...", true);
            }
        }

        if (state.hasWon()) {
            System.out.println("You win!");
        } else if (state.hasLost()) {
            System.out.println("You lost!");
        }
    }

    private static Direction parseDirection(final String input) {
        Objects.requireNonNull(input);
        if (input.isBlank()) return null;

        final String inputUpperCase = input.toUpperCase(Locale.ENGLISH);
        for (final Direction dir : Direction.VALUES) {
            if (dir.toString().equals(inputUpperCase) || dir.toString().startsWith(inputUpperCase)) {
                return dir;
            }
        }
        return null;
    }

    private static String waitUserInput(final String prompt, boolean newLine) {
        if (newLine) {
            System.out.println(prompt);
        } else {
            System.out.print(prompt);
        }
        try {
            return STDIN_READER.readLine();
        } catch (final IOException e) {
            throw new RuntimeException(e);
        }
    }
}