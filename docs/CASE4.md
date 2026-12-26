# Case 04 - The First Death

## Test it in IntelliJ IDEA
1. Open the project folder (the one with `pom.xml`) and let Maven import it.
2. Open `src/main/java/game/Case4TestLauncher.java`, click the green arrow next to `main`.
   It opens Case 4 directly and saves into `case4-test-save/`, never into your real save.
3. Start over: Run > Edit Configurations > Program arguments: `new`.
4. If IntelliJ says JavaFX runtime components are missing, run it the same way you run `game.Launcher`
   (same VM options), or add `--add-modules javafx.controls,javafx.media` with your JavaFX module path.
5. Headless logic check: run `src/test/java/game/engine/Case4Test.java`.

In the normal game, Case 4 opens once Case 1 and Case 2 are closed.
To switch it off, set `"available": false` for case4 in `src/main/resources/story/cases.json`.

## Walkthrough (contains spoilers)
1. Entrance > stairs > Flat 4B. Click: desk, floor (watch), top drawer, table (photo), window, door.
2. Daw Than Than (corridor): what, when, see. U Ba Soe: drag the key to him; ask about CCTV.
   Ko Min Htet: ask about the money; drag the photo to him. Click the CCTV monitor.
   Ask U Ba Soe why he hid the visitor, then why the recording jumps.
3. Flat 4B: waste bin, lower drawer. Leave the building; station = bottom-left pavement outside.
   Medical file, then the evidence board (timeline puzzle).
   Puzzle order: receipt, CCTV, torn note, neighbour, watch, medical report.
4. Ko Zaw Lin: drag CCTV, torn note, watch and medical report to him; ask why he visited, why they argued,
   about the ledger, what happened after; then "Lay out the whole night".
5. Evidence board > Detective Board (six questions), then the verdict.
   True ending: "Ko Zaw Lin ... separate wrong".
   Incomplete ending: "equally", or "Close the case now with what I have".

## The night (consistent timeline)
8:50 tea with Min Htet - 9:12 Zaw Lin enters (CCTV) - 9:15 meeting - about 9:20 quarrel heard -
9:25 fall, watch breaks - about 9:31 Zaw Lin leaves with the ledger - 9:40 latest time of death -
about 9:50 the neighbour alerts the manager - about 10:10 detectives arrive.

## New files
- `game/Case4TestLauncher.java`, `game/ui/Case4Questions.java`, `game/ui/TimelinePuzzle.java`
- `resources/story/case4.json`, `resources/hints/case4.json`
- `resources/img/BG_01..BG_05`, `resources/items/EV_01..EV_08`
- `resources/chars/c4_*.png` (4 sprites + 4 dialogue portraits)
- `resources/sticky_notes/c4_*.png` (25, the pictures the Detective Board shows)
- `resources/audio/c4_rain.wav`
- `test/game/engine/Case4Test.java`, `docs/CASE4.md`

## Changed files
- `story/cases.json` - case4 entry only
- `GameScreen.java` - timeline puzzle, ending variants, board question count, long question lists stay on screen
- `DetectiveBoardScreen.java` - case4 question list
- `Story.java`, `CaseDefinition.java`, `EndingScreen.java` - optional second ending and ending labels
- `CaseUnlockSystem.java` - a released case no longer waits for unreleased case files
- `App.java` - hook used only by the test launcher
- `SelfTest.java`, `ProgressionSystemTest.java`, `CareerUiTest.java` - expectations updated because case4 is released

`case1.json` and `case2.json` are unchanged.

## Known limitations
- Tested on Linux with JDK 25 and JavaFX, compiled with javac. Not tested with Maven, on Windows or inside IntelliJ.
- Sound was not heard (no audio device in the test environment).
- Myanmar text is written but was not checked on screen and needs a native speaker's proofreading.
  Japanese falls back to English.
- New character sprites are simpler than the Case 1 art.
- The board shows notebook notes as cards (as in Cases 1 and 2); there are no character portrait cards.
- Evidence bar is top-centre and notebook top-right, as in the existing game.
- `CareerSystemTest` has 5 failing checks that fail the same way on the untouched project.
