# Repair Diagnosis

- edu.pa21.PositionTest#offsetByOrNull1AcceptsBoundaryCoordinates: WRONG_TEST — requirement/model define valid board coordinates as [0, numRows-1] x [0, numCols-1]; (3,4)+(1,1) = (4,5) is outside a 4x5 board, so returning null is correct.
- edu.pa21.EntityTest#setownerRejectsNonPlayerOnStopCell: CODE_BUG — requirement states a StopCell can only hold a Player; setowner must reject a non-Player without leaving the entity attached to the StopCell (it previously mutated the owner before StopCell rejected it).
- edu.pa21.GameBoardControllerTest#makeMoveInvalidWhenBlockedByWall: WRONG_TEST — the player can move one cell onto the Gem at column 1 before stopping before the wall at column 2, so per requirement the result is Alive, not Invalid.
- edu.pa21.GameBoardControllerTest#makeMoveSlidesUpAndDown: WRONG_TEST — moving UP from row 2 encounters the StopCell at row 1, so per requirement the player stops on the StopCell at row 1, not row 0.
