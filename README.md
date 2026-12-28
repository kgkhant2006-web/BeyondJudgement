# Beyond Judgement – The Whisper Path (JavaFX + SQLite, fully offline)

Pure JavaFX / Java Maven project. No login, no server, no database to install.
On the very first start the game asks for your detective name, confirms you are 13 or older after a dark-content warning, and lets you choose a portrait once (saved in the `profile` table). Names are restricted to safe letters/numbers and common name punctuation; all SQL uses prepared statements.

## Run (IntelliJ)
1. Open the folder as a Maven project (JDK per pom, JavaFX 25.0.2). Let Maven download the libraries once (needs internet the first time: JavaFX, Gson, sqlite-jdbc).
2. Run `mvn javafx:run` or the main class `game.Launcher`.
3. The save file is created by itself on the first start:
   - Windows: `%APPDATA%\BeyondJudgement\beyond_judgement.db`
   - Mac / Linux: `~/.beyond_judgement/beyond_judgement.db`
   - (change with the JVM option `-Dbj.data=SomeFolder`)
   The game updates never touch this file, so progress survives a new version.

## Save file and backups
- Tables are defined in `src/main/resources/db/schema.sql` (schema version 8, 9 tables; you can open the .db file with any SQLite viewer; `db/beyond_judgement.dbml` draws the ER diagram on dbdiagram.io, `db/Beyond_Judgement_Database_Tables.pdf` lists every column).
- **Every table has its own integer primary key.** The old text names (`case1`, item and note ids) are stored in the `code` column of `cases` and `clues`, so the story files and the Java code still use them unchanged.
- The six base tables are `profile`, `cases`, `clues`, `player_progress` (saved runs and completed cases), `player_clues` (found items and notes) and `player_notes` (notebook memos).
- The three career tables are `career_case_records` (one best record per completed case), `career_stats` (boards, no-hint clears, S streaks, playthrough completions) and `career_achievements` (unlocked badges and dates).
- A save file from the older text-key version (schema 1) cannot be read by the new tables: at the first start it is moved to `backup/old_schema_v1.db` (nothing is deleted) and the game starts with a clean save.
- Schema 2, 3 and 4 saves are migrated in place to schema 5: solved cases stay solved and are copied once into `career_case_records` as legacy (unscored) completions so they count for rank without inventing a score or grade; obsolete old tables in those files (including the removed early career/achievement tables) are left untouched and ignored.
- After every career save the same snapshot is mirrored to `career_fallback.json` in the save folder. If the database cannot be read or written, the dashboard falls back to this mirror; missing/newer fallback rows are merged back when the database is readable again. A brand new save or an imported backup clears the stale mirror.
- **Settings > General > Backup your save > Export / Import** copies the whole save (progress, notes, settings) to one file. Import checks the file first (schema 2 through 5 are accepted) and keeps your current save as `backup/before_import.db`.
- At every start the game keeps the last two copies in `backup/auto_last.db` and `backup/auto_prev.db`.

## Case progress and unlocks
- Cases unlock by rank tier: Cases 1-3 are open together at Rookie rank; each later trio opens when its rank is reached (Detective at 3 closed cases, Senior Detective at 6, Sergeant at 9). Unfinished stories show COMING SOON once their tier is reached.
- Completed cases are saved in `player_progress` and show as CLOSED.

## Case files screen
- Cases come from `story/cases.json` (id, number, story file, title, description, availability and optional killer/ending metadata). Add a case = add a manifest entry and its story file; the case screen builds the folder automatically.
- **Rank-tier unlock:** Cases 1-3 start open together at Rookie rank; later cases open in trios with promotion. Locked folders show LOCKED with the reason; cases whose story is not finished yet show COMING SOON. Finished cases show CLOSED.
- Optional `"cardTheme": "pixel_bw"` in a case entry swaps the standard cream folder for a black-and-white pixel indie card (used by Case 3, Room Zero): square monochrome border, block typography, dithering and a procedural pixel-art scene. Omitted entries keep the classic card.
- An open case detail shows Continue / New game / Play again and the case description.

## Achievement & Detective Career Dashboard
- The office menu has exactly one **ACHIEVEMENT** button. It opens one dashboard screen with three sections on the same screen: **RANK**, **CASE RECORDS** and **BADGES & ACHIEVEMENTS** (tabs). Back or Escape returns to the office; data is read again every time the screen opens.
- **Ranks (exactly four, based only on distinct completed cases):**

| Rank | Completed cases | Notes |
| --- | --- | --- |
| ROOKIE | 0-2 | Starting rank |
| DETECTIVE | 3-5 | Promoted on the 3rd distinct case |
| SENIOR DETECTIVE | 6-8 | Promoted on the 6th distinct case |
| SERGEANT | 9-12 | Highest rank; at 12/12 the dashboard shows the completed career state |

- Hints, grades and badges never affect rank. Replaying a completed case never counts as a second case toward rank. The rank section shows the current rank name, avatar and emblem, short description, 12-segment career progress bar, completed cases, cases remaining to the next rank and the four-rank ladder. At Sergeant the section shows `CAREER STATUS: COMPLETE - HIGHEST RANK ACHIEVED` and `ALL 12 CASE FILES CLOSED` once all 12 files are closed.
- **Case records (12 slots):** only real saved progress is shown. Completed slots display case number/title, status `COMPLETED`, best final score, best grade, hints used, solved questions/wrong rounds and completion date. Clicking a completed card opens a detailed `CASE CLOSED` report consistent with the ending screen (killer, grade box, score, hint/deduction breakdown, solved/wrong-round detail, completion date, completions). Unfinished slots are darkened and show `LOCKED` or `NOT COMPLETED` with no invented score or grade; cases whose story is not released yet say `CASE FILE NOT YET RELEASED`. Cases completed before scoring existed show `LEGACY COMPLETION` and count for rank only.
- **Scoring (per playthrough, total 100 = Hints 50 + Deduction 50):** `FinalScore = round(HintScore + DeductionScore)`.
  - `HintScore = 50 * (1 - hintsUsed / totalHints)`; if the case has no hints configured, HintScore is a full 50. Only actual hint activations count: opening the hint menu or a locked hint costs nothing; `HintPanel` records a hint after `HintSelector.revealNext` succeeds. The count covers all hint tiers in the case (`hints/caseN.json`).
  - `DeductionScore = 10 base + sum of question marks + 10 perfect bonus`; if the case has no required placements (no deduction board), DeductionScore is a full 50. For each board question with `n_q` required notes out of `N` total required notes, `allowedWrongRounds = max(3, n_q)`. A question solved with `wrongRounds <= allowedWrongRounds` earns `30 * n_q / N`; solved after more wrong rounds earns half that share (`15 * n_q / N`); never solved earns `0`. A wrong round is a complete submission after all required notes are placed that is judged incorrect; the successful submission does not count as wrong. The 10-mark perfect bonus is all-or-nothing and is only earned when every question is solved with zero wrong rounds.
  - Grades: `S = 100 only`, `A = 90-99`, `B = 70-89`, `C = 50-69`, `D = 0-49`. `S` additionally requires zero hints and every question solved with zero wrong rounds.
- **Replays:** the best grade/record per case is kept. A worse replay never overwrites the best score/grade/hint/first-attempt details or the original completion date; it only increases completion counters and resets the current consecutive-S streak. Achievements already unlocked stay unlocked.
- **Seven achievements (fixed names, descriptions and conditions):**

| Code / Badge | Title | Description | Condition | Locked progress |
| --- | --- | --- | --- | --- |
| `first_case_closed` | FIRST CASE CLOSED | Complete your first case | First distinct completed case | `x/1 cases completed` |
| `flawless_logic` | FLAWLESS LOGIC | Prove your deduction skills | Complete one deduction board with zero wrong rounds | `x/1 flawless board` |
| `no_hint_needed` | NO HINT NEEDED | Trust your own investigation | Complete one case with zero hints | `x/1 no-hint clear` |
| `master_of_deduction` | MASTER OF DEDUCTION | Become an expert at connecting evidence | Five deduction boards with zero wrong rounds | `x/5 boards` |
| `perfect_investigation` | PERFECT INVESTIGATION | Leave no room for doubt | S Grade in one case | `x/1 S Grade` |
| `unbreakable_mind` | UNBREAKABLE MIND | Maintain perfect investigative performance | S Grade in three consecutive completed cases | `x/3 consecutive S Grades` |
| `legendary_detective` | LEGENDARY DETECTIVE | Reach the highest level of investigative excellence | S Grade in all 12 cases | `x/12 S Grades` |

- Deduction-board completion is tracked separately from case completion: Master of Deduction counts flawless boards, not completed cases, and a board unlock alone never counts a case toward rank.
- Badge cards: unlocked badges are full color with a subtle gold highlight strip, `UNLOCKED` and their unlock date; locked badges are darkened/grayscale with `LOCKED`, their description and real measurable progress. All 7 cards are rendered in a 4 + 3 grid.
- **Notifications:** a queued, non-blocking toast appears for each unlocked achievement (with badge art) and each promotion (with the new rank avatar and emblem). Board-completion unlocks notify immediately in the upper-right; case-completion toasts (promotion first, then achievements) are hosted by the ending screen, where the paper slips alternate between the left and right edges (first from the left, then the right) with a short slide-in and slide-out. The slips sit at the top edge, clear of the dossier's title.
- **Original assets (all PNG, original retro 16-bit pixel art, transparent backgrounds on badges):**
  - Folder: `src/main/resources/assets/achievement/`
  - `ranks/rookie_avatar.png`, `ranks/detective_avatar.png`, `ranks/senior_detective_avatar.png`, `ranks/sergeant_avatar.png` - **96x96**
  - `ranks/rookie_icon.png`, `ranks/detective_icon.png`, `ranks/senior_detective_icon.png`, `ranks/sergeant_icon.png` - **64x64**
  - `badges/first_case_closed.png`, `badges/flawless_logic.png`, `badges/no_hint_needed.png`, `badges/master_of_deduction.png`, `badges/perfect_investigation.png`, `badges/unbreakable_mind.png`, `badges/legendary_detective.png` - **64x64**, transparent background, unique art in antique gold/bronze/ivory.
  - Theme props in `assets/achievement/theme/` (all original procedural pixel art, generated in-house, no downloads): aged paper dossier sheets (`paper_personnel.png` 352x480, `paper_ledger.png` 456x484, `paper_case.png` 275x144, `paper_badge.png` 275x224, `paper_ladderrow.png` 268x92, `paper_profile.png` 380x80, `paper_report.png` 920x584), dark archive cards (`card_locked.png` 275x144, `card_locked_badge.png` 275x224), dark wood blotter (`desk_wood.png` 1184x520), leather header strip (`header_leather.png` 1280x104) and transparent props (`pin.png` 14x16, `paperclip.png` 20x44, `lock.png` 18x22, `magnifier.png` 48x48).
  - Detective case-file desk look: the office stays visible under a dark vignette; the archive is layered as a leather header, manila folder tabs, a dark wood blotter, aged paper dossiers with typewriter ink, burgundy rubber stamps (`COMPLETED`, `UNLOCKED`, `ACTIVE DUTY`), red pushpins, paperclips, coffee-ring stains, a grayscale archive card for locked badges/cases and a paper `CASE CLOSED` report with a stamped grade box. Notifications are paper bureau slips with framed badge/rank art.

## How To Play
- `ui/HowToPlayPanel.java`: four panels and one button. Shown automatically the first time a new case is started (saved as `howToPlaySeen` in the settings), and always available from **Settings > General > How to play**.

## Detective Board
- A note that is already placed on the board is covered with black and a white X in the note list, so it is easy to see what is used. Undo (or a new question) uncovers it again.

## Windows jar
1. Use a Windows computer with the same JDK you build with (the JavaFX files inside the jar match the computer that builds it).
2. Keep `src/main/resources/video/Case 1 final intro [3DA95E2].mp4` in place, or the Case 1 intro falls back to the animated text.
3. In IntelliJ: Maven panel > `clean`, then `package`. Or in a terminal in this folder: `mvn clean package`.
4. The jar is `target/BeyondJudgement.jar`. Run it with `java -jar BeyondJudgement.jar` (the other computer needs the same Java version installed).
   The save file is created at `%APPDATA%\BeyondJudgement\beyond_judgement.db`.

## Case 2 - Night Express (short demo)
- A businessman is murdered on a night train stopped by a landslide. Story: `story/case2.json`, hints: `hints/case2.json`, entry in `story/cases.json`. Sound: `audio/train_rain.wav`.
- Flow: Compartment 7 (body, bedside table, writing desk) > corridor (muddy footprints close-up) > dining car (six passengers) > close the case.
  The spot under the bed stays closed ("not enough information") until Daw Khin Hla mentions the red kimono in the dining car.
  Click the Detective in the dining car, after everyone has been heard, to close the case (the player can first go back for the kimono).
- Characters (Burmese names): Daw Khin Hla, Ma Thiri Win, Daw Nilar Aye, Ko Min Thant, Dr. Soe Naing, U Aung Myo. The victim is U Kyaw Zin.
- `Case2Test` plays the whole case headless through closing the case. Run it like the other tests (`game.engine.Case2Test`).
- There is no intro video: the case opens with the animated text intro. Add `video/case2_intro.mp4` later and it plays automatically.

## Case 3 - Room Zero
- A seven-year-old girl vanished into a storm. Story: `story/case3.json`, hints: `hints/case3.json`, entry `case3` in `story/cases.json`, assets `img/c3_*`, `chars/c3_*`, `items/c3_*`. Named "Room Zero" on the Case Files screen with the black-and-white pixel card theme.
- Case 3 uses the black-and-white pixel UI theme (`ui/PixelTheme.java` + bundled `fonts/VT323-Regular.ttf`): square double-bordered dither panels, hard shadows and VT323 pixel letters for the dialogue box, question menus, choice buttons, hover tags, toasts, location label and popup card. English uses VT323; Myanmar and Japanese keep their legacy fonts so the text stays readable. Cases 1 and 2 keep the cream paper theme.
- Flow: Old Wing Corridor > Room 1 (Ma Thet) > School Yard (police officer, Ko Kaung) > Fuse Box > Room 3 > Room 2 (headmaster, Ma Aye) > Room 0. Ask Ma Thet how Hnin draws, then pick the corridor chalk mark with the bird and take the wooden bird by the boarded door. In the yard question both men, examine all five windows and identify the fifth, then restore power at the fuse box by matching Ko Kaung's riddle to the room numbers (switches 3, 4, 1, 2 from the left; the `c3_fuse1..4` backgrounds light up as each switch is set). Take the ribbon and oil can from Room 3 (`c3_store_none/bow/oil` show the wall state); in Room 2 give the ribbon to the headmaster, read the calendar and plan clue (drawer code 8991), then rebuild the torn page. Drag the oil can onto the rusty key, hear Ma Aye's story, then confront her three lies with the bird at the boarded door, the key and plan in her drawer, and Ko Kaung's 6:50 sighting. Oil the key and drag it onto the boarded door to reach Room 0 and rescue Hnin, then open the notebook and press REVIEW to name Ma Aye and choose the true reason (destroying the proof of stolen money).
- Two dedicated puzzles are wired in `GameScreen`: `Case3LockPuzzle` (`c3_lock`, the four-digit drawer lock) and `Case3LedgerPuzzle` (`c3_ledger`, reorder the six torn ledger strips).
- Evidence that belongs to a character uses `usedOn` and the `shown` story action (wooden bird on Ma Thet, torn ribbon on the headmaster): once it has been shown to everyone it matters to, it leaves the item bar while staying in the notebook.
- Ending metadata: killer Ma Aye, `chars/c3_face_aye_2.png`, alias THE RECORDS CLERK. `Case3Test` plays the whole case headlessly through the ending, including the wrong-proof retry and the final REVIEW questions; there is no Case 3 intro video, so the animated text intro is used.

## Intro video
- Case 1 uses `src/main/resources/video/Case 1 final intro [3DA95E2].mp4` (52.8 s, with its own audio). It plays after Start > disclaimer at 0.5x speed with a Skip button, and has no subtitle overlay (the on-screen text is part of the video itself).
  It plays only when a case 1 run starts fresh (Start / New game / Play again); **Continue** goes straight into the game.
- Without the file the animated intro is used. The BJ opening skips with a click; the Case 1 video has a Skip button.
- Case 1 gameplay uses the seamless 40-second dark ambient loop in `src/main/resources/audio/case1_ambient.wav` (low drone with softened high-frequency hiss), started as soon as the intro video ends so there is no silent gap. The original `ambient.wav` remains for the opening intro and other non-Case-1 screens.
- Three moments have their own original looping tracks (44.1 kHz / 16-bit stereo WAV, seamless loop point, `Audio.trackGain` trims the loudness):
  - **Detective Board** - `audio/deduction_board.wav` (32 s, D minor, 90 BPM): ticking clock, soft bass pulse, celesta arpeggio and a curious piano motif. It starts when the board opens in any case and hands back to the room's track (`case1_ambient` / `train_rain`) when the board is solved or closed with Back.
  - **Kaung Khant Kyaw's confession** - `audio/kaung_confession.wav` (36 s, D minor, 80 BPM): low drone, heartbeat, dark strings and a somber piano line that rises with the confession. It plays during the `k_board` dialogue wherever it is triggered, then returns to the room ambience; when the confession leads straight into the ending, the ending theme takes over instead.
  - **Case Closed** - `audio/case_closed.wav` (36 s, C major, 80 BPM): warm, resolved strings and piano with chimes and soft swells. It plays on the ending dossier and is replaced by the office `menu_theme` on Return to Office.
- The Case Closed ending is a case-file dossier resting on a dark detective-office desk: a leather folder and manila sheet behind an aged paper report, a taped killer photograph, the case title, score and grade box, the detective's final words in a scrollable column, a burgundy `CASE CLOSED` stamp and a dark leather-and-gold Return to Office button. The killer photo, name, alias, final words and case title come from the case manifest (`story/cases.json`), falling back to the story `ending` text when absent. Set `"killerFullFrame": true` on a case whose `killerAsset` is a whole portrait (Case 1's prison mugshot) to show it uncropped in a tall frame filling the left column instead of the small square face card.
- After adding or replacing a file: Maven > Reload project, then Run (IntelliJ must rebuild `target/classes`).

## Room transitions
- Walking through a door or the left-edge exit in either case plays a short door creak, fades the room to black, swaps the room behind the veil, shows the destination name (localized `my`/`en`/`ja` from each scene's `titles` in `story/case1.json` / `story/case2.json`, falling back to the plain `title`), then fades into the new room and runs its entry dialogue/scares with input restored.
- Input, HUD buttons and keyboard shortcuts are blocked while a transition is playing; extra requests are queued, never overlapped. Same-room refreshes (`goto` back to the same scene, e.g. Phyo's locker photo) and the elevator's own door/ride animation do not use the black fade.
- A save resumed from Continue fades into the saved room with its location name and no door sound. Background music keeps playing across rooms when the track is unchanged.

## Window icon
- The window/taskbar icon is `src/main/resources/img/icon.png` (512x512 master).
- `icon-16/24/32/48/64/128/256.png` are the sizes `App` loads into `Stage.getIcons()`.
  To change the icon, replace the master and regenerate those sizes (keep the names).

## Cases
- `src/main/resources/story/cases.json` lists the cases (id, number, story file, title, description, availability, optional killer/ending metadata). The database catalog is filled from it (`id` becomes `cases.code`), and the case screen and ending screen are manifest-driven.
- Story, dialogue (`[speaker, my, en, ja, mood]`), clues, items: edit `story/case1.json` directly.
  `tools/build_story_OLD_do_not_run.py` is the old generator. Do NOT run it, it would overwrite your edited JSON.
- Adding a future case: add its manifest entry with `available: true`, its `/story/<id>.json` and its `/hints/<id>.json`; no UI code needs editing for the case to appear.
- Expression variants: an optional fifth dialogue field `mood` swaps the speaker's stage sprite to `chars/<id>_<mood>.png` and dialogue portrait to `chars/face_<id>_<mood>.png` when those files exist; otherwise the base sprite/portrait is shown. Case 1 ships transparent mood sprites/faces for Nang, Hein, Kaung, Headmaster, Jue, Aye and Thet.

## Check the story without JavaFX
`src/test/java/game/engine/SelfTest.java` validates every reference in the story and plays the whole case headless.
`HintSystemTest.java` checks every hint/selector rule, `Case2Test.java` plays Case 2 headless, `Case3Test.java` plays Case 3 headless, and
`SelfTest`/`Case2Test`/`Case3Test` also check that every room change uses the transition hook once (and in-room refreshes do not) and that every scene has a usable `my`/`en`/`ja` location title (localized `titles`, or the plain `title` fallback).
`ProgressionSystemTest.java` checks the fresh v5 save schema, saved completions, rank-tier case unlocks,
legacy v3 migration (including legacy career backfill) and backup checks.
`CareerSystemTest.java` checks the career/achievement rules headless: new player Rookie, First Case Closed,
3 cases -> Detective, hints affect grade not rank, Flawless Logic, 5 flawless boards -> Master of Deduction,
No Hint Needed, S -> Perfect Investigation, 3 consecutive S -> Unbreakable Mind, 12 S -> Legendary Detective,
replay/no-duplicate progress, worse replay keeps best, restart persistence, JSON fallback, rank thresholds,
12 dashboard slots, scoring edge cases and all 15 PNG assets (exists, dimensions, transparency, uniqueness).
`src/test/java/game/ui/CareerUiTest.java` starts JavaFX on a temporary save and checks the office ACHIEVEMENT
entry, dashboard open/Back/Escape, tabs, locked/unlocked badge visuals (grayscale vs full color + highlight),
case record cards, the detailed Case Closed report modal, promotion/achievement toasts and the Sergeant
completed-career state.
Run them manually (Maven's `test` phase has no JUnit tests). Use a temporary save folder so the real save is
never touched:
`java -Dbj.data=C:\Temp\bj-test -cp "target/classes;target/test-classes;<gson.jar>;<sqlite-jdbc.jar>" game.engine.CareerSystemTest`
`CareerUiTest` also needs the four JavaFX jars on the classpath (base, graphics, controls, media, e.g.
`%USERPROFILE%\.m2\repository\org\openjfx\javafx-*-25.0.2-win.jar`) and a desktop session.
Compile the tests first with the Maven binary (or IntelliJ): `mvn -DskipTests test-compile`.

## Notes
- Cases 1-3 (`case1`, `case2`, `case3`) have finished stories. Cases 4-12 are planned slots in `cases.json` ("Classified File", `available: false`); the dashboard truthfully shows them as locked/unfinished until their stories exist, and no score/grade is invented for them.
- JavaFX cannot decode `.webp`: convert new art to `.jpg` (backgrounds) or `.png` (sprites with transparency) before adding it.
- The JavaFX screens could not be run where this project was prepared. If IntelliJ shows an error, send it.
`Fx.loadFonts()` is switched off in `App.start` (as in your files).
- Hotspot editor: F2 in game, H shows outlines.
- Case 1 jumpscares: `flash`, `flicker`, `whisper`, `thunder_soft`, `face` (the jumpscare portrait in `chars/ghost_face.png`, drawn by `GameScreen.faceScare`), and `ghost:chars/<sprite>.png` (animated ghost lunge from `chars/ghost.gif`, played frame by frame by `GameScreen.ghostScare` with the `audio/ghost_scare.mp3` sound; falls back to the dark sprite silhouette if the GIF is missing).

## Case 2 - Night Express (Murder on the Orient Express style)
- Story `story/case2.json`, hints `hints/case2.json`, board questions `ui/Case2Questions.java`, entry in `story/cases.json`.
- Same gameplay as case 1: search Compartment 7 (body, bedside table, desk, the victim's leather satchel, under the bed once Daw Khin Hla mentions the kimono), the muddy footprints in the corridor (painted in the background) and the rear door, then question six passengers in the dining car. Questions can be asked again; new ones appear as your notebook grows; drag items from the item bar onto people.
- **Newspaper puzzle** (`ui/NewspaperPuzzle.java`): underlined words can be collected (word bank holds exactly as many words as the sentence has blanks, 9). Drag words (or tap them) into the blanks; Check keeps correct words and returns wrong ones. The solved sentence becomes a note. Edit `ARTICLE`, `SENTENCE`, `ANSWERS` in that class.
- When the notebook is complete, press REVIEW in the notebook to open the Detective Board (4 questions). A full board is checked only after every slot is filled; a wrong board keeps its notes and shows how many notes are correct, and clicking a placed note takes it back so another note can be swapped in.
- Thunder/lightning scares (`thunder`, `thunder_soft`), `audio/thunder.wav`, `audio/rumble.wav`; the rain loop plays at 0.4x volume (`Audio.trackGain`).
- Placeholder notes: `sticky_notes/placeholder/<noteId>.png` is shown until you add `sticky_notes/<noteId>.PNG` with the same id (then delete the placeholder folder). The satchel, icons and ending portrait are placeholders too.
