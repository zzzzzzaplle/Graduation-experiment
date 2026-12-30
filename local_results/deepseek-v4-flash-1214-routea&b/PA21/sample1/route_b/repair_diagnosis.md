# Repair Diagnosis

- edu.pa21.BoardQueryAndMoveScenarioTest#boardQueriesReturnCellsOrNullAndReflectMoveUndo: WRONG_TEST — The board row "WPG.W" places the Gem at row 1, col 2 (also verified by the test's own assertions at lines 70 and 78-79 and by diagram 07). Requirement.txt §2 states that an Alive result records collected items; an item collected at (1,2) must be recorded at (1,2). `GameBoardController.makeMove` correctly records the Gem at (1,2), so the assertion `getRow() == 2` at line 92 contradicts the requirement/model.
