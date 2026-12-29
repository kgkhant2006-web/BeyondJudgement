# Case Ending History

## Endings recorded (as they exist in the game)
| Case | Ending title | Type | id | Closes the case |
|---|---|---|---|---|
| 04 The First Death | THE TRUTH REVEALED | true | true | yes |
| 04 | THE MISSING TRUTH | incomplete | incomplete | yes |
| 05 The Second Precept | THE TRUTH REVEALED | true | true | yes |
| 05 | HALF THE TRUTH | incomplete | incomplete | yes |
| 06 The Borrowed Promise | THE TRUTH RESTORED | true | true | yes |
| 06 | THE HIDDEN PART | incomplete | hidden_part | yes |
| 06 | A FALSE CONCLUSION | wrong | false_conclusion | no |

Cases 04 and 05 have no wrong-deduction ending. Cases 01, 02 and any later case are recorded the same way
(a case with no ending headline is listed as "Case Closed").

## Files created
- `engine/history/CaseEndingRecord.java` - one record
- `engine/history/EndingHistory.java` - saving rules and the query API
- `db/EndingStore.java` - SQLite reads and writes
- `ui/EndingHistoryScreen.java` - the journal page
- `test/java/game/engine/EndingHistoryTest.java`

## Files modified
- `ui/GameScreen.java` - records the ending when a case ends
- `ui/CaseScreen.java` - status and ending on each card and file; "Ending History" button
- `engine/GameState.java` - `runId`, one per playthrough
- `resources/db/schema.sql` - the new table
- `test/java/game/engine/ProgressionSystemTest.java` - expects the new table

## Database
New table `case_ending_history` (profile, case, run key, ending id, title, type, completed, date), unique per
profile + case + run. It is created with `CREATE TABLE IF NOT EXISTS`, so old saves and old backups gain it on
start. The schema version is unchanged and no existing table is touched.

## Saving rules
- Written once when the ending is reached. The same run cannot add a second row.
- The current ending is the newest one that closed the case. Earlier ones stay listed.
- A wrong deduction is listed as an attempt and never replaces a closing ending.
- "New game" clears the run's save, not the history. Wiping the whole save removes both.
- Cases closed before this update show **COMPLETED / Ending: Unknown**. Nothing is guessed.

## Where the player sees it
Case Files: on each card, inside an opened file, and on the **Ending History** page (button at the top).

## Reading it from Case 08
    EndingHistory.current(pid, "case4")   // Optional<CaseEndingRecord>: the current ending, empty if unknown
    EndingHistory.history(pid, "case4")   // every ending reached, newest first
    EndingHistory.flags(pid)              // "closed:case4", "ending:case4:true", "ending_id:case6:hidden_part"
Adding the flags to `GameState.flags` lets story JSON use them in `when` / `if`. Case 08 does not exist yet, so
nothing adds them today. A missing flag means "unknown", not a particular ending.

## Test results
- EndingHistoryTest: 22 checks passed (new save, old save without the table, all endings of 04-06, replay,
  duplicate run, restart, query flags, other save data untouched)
- On screen: endings reached through the game's ending routine, then Case Files and Ending History checked,
  closed the game, started it again, records still there. The cases were not replayed by hand for this check.
- Case2/4/5/6 tests, SelfTest, HintSystemTest, ProgressionSystemTest, CareerUiTest: passed
- Not tested: Maven build, IntelliJ, Windows, JDK 27

## Note
Cases 05 and 06 are still switched off in the main game. Their separate test launchers use their own save
folders, so endings reached there do not appear in your main save.
