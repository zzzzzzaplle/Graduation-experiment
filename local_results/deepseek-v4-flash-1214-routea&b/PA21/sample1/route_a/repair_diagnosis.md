# Repair Diagnosis

- edu.pa21.PositionTest#offsetByOrNull1ReturnsPositionWhenDisplacementIsInBounds: WRONG_TEST — it expects `offsetByOrNull1(1,0,3,4)` on `row=2` to return `row=3` when `numRows=3`, but the requirement/model specify boundary checks returning null when `newRow >= numRows` (row 3 is out of bounds); the same test class itself asserts null for the identical call at line 83.
- edu.pa21.EntityTest#setownerNullReturnsPreviousOwnerAndClearsOwnerAssociation: WRONG_TEST — it asserts `cell.getEntity()` becomes null after `gem.setowner(null)`, but the model contract for the low-level `Entity.setowner` explicitly states it does not modify `EntityCell.entity` and changes no other state; requirement.txt imposes no such inverse-clearing behavior on `setowner`.
