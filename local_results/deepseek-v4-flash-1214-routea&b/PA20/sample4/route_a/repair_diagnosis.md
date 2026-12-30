# Repair Diagnosis

- edu.pa20.ArcherTest#twoScreensCannotCapture: WRONG_TEST — requirement.txt states an Archer capturing move requires exactly one piece between source and destination as a screen. Capturing the piece at (0,2) from (0,0) has exactly one intervening piece at (0,1), so it is legal and together with the 6 clear horizontal moves yields 7 moves; the implementation correctly returns 7 while the test wrongly expects 6.
