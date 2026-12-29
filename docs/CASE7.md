# Case 07 - The Price of a Lie

Fourth Precept (Musavada). Golden Quill Publishing, Yangon, June 2016. Not a murder case.
Contains the solution. Every line of dialogue (English and Myanmar) is in `CASE7_SCRIPT.md`.

## How to play it now
Run `game.Case7TestLauncher` (add the argument `new` to start over). It saves to `case7-test-save/`, not your real save.
In the normal game the case is switched off; set `"available": true` for `case7` in `story/cases.json` to release it.

## The truth
U Kyaw Zin agreed, privately and without the board, to sell the rights to the manuscript *The Lantern Years* to
U Min Thant, with the advance paid to himself. Ko Nyan Lin saw the draft and refused to help. The director dismissed
him, had Ma Thiri retype the records, and accused him of leaking Copy 3, which the director had himself handed to
Min Thant. The mistake: the letter names "Copy 3" on Wednesday at 4 PM, but the copy number was hidden under a price
slip until Thursday at 8:30 AM.

| Day | What happens |
|---|---|
| Mon 6 June | Draft agreement; the director invites Min Thant; Nyan Lin sees the draft |
| Tue 7 | 10:00 meeting and refusal; 2:00 PM Copy 3 handed over; 4:20 PM records retyped; 4:50 Nyan Lin leaves; 5:00 room locked |
| Wed 8 | 2:15 bookseller sees pages, number unknown; 4:00 accusation letter; 6:30 staff told |
| Thu 9 | 8:30 stamp read; the investigation begins |

## The five people
| | Role | Public story | What they hide |
|---|---|---|---|
| U Kyaw Zin | Director | Protecting the company | His private sale; he built the accusation |
| Ko Nyan Lin | Accused editor | Did not leak anything | Was quietly gathering proof |
| Ma Thiri | Secretary | Keeps the files | Retyped records on his instruction, not knowing why |
| U Min Thant | Buyer | A business matter | The talks, and that he held Copy 3 |
| Ko Aung Myint | Former employee | Left the company | Raised record irregularities and was brushed off |

## Chapters
| Chapter | Places | What completes it |
|---|---|---|
| 1 The Accusation | Exterior, reception, office | Letter, key book, notes; his claim, the denial, the remembered meeting |
| 2 Conflicting Statements | Office, meeting room, reception | Attendance sheet, correspondence, meeting puzzle, Thiri's admission, Min Thant's talks |
| 3 The Altered Records | Records room, cabinet, shelf, office | Both agreements, history puzzle, retyping slip, copy ledger |
| 4 The Forgotten Witness | Workshop, work desk, back to reception | Communication log, statements, record practice, Thiri's full statement, notes compared, key book figures |
| 5 The Price of a Lie | Investigation Room | Timeline puzzle, five board questions, two proofs shown to the director |

## Evidence
| File | Found | Purpose |
|---|---|---|
| C7_EV_01 Accusation Letter | Director's desk | With 09: names a fact nobody knew yet |
| C7_EV_02 Attendance Record | Meeting table | With 03: the meeting account is false |
| C7_EV_03 Correspondence | Director's desk tray | Time of the meeting; talks with the buyer |
| C7_EV_04 Original Agreement | Records shelf | With 05: what was changed; with 08: why Nyan Lin worried |
| C7_EV_05 Altered Copy | Filing cabinet | Revision slip on the back; unlocks Thiri's statement |
| C7_EV_06 Statements | Aung Myint's desk (the Partner leaves them there) | With 07: the 6:15 claim fails |
| C7_EV_07 Key Book | Reception desk | Written-over times |
| C7_EV_08 Handwritten Notes | Director's desk | Suspicious at first, then proof of what he saw |
| C7_EV_09 Communication Log | Work desk | Timeline puzzle and first decisive proof |
| C7_EV_10 Archive Label | Director's document case, after the proof | Link to Case 08 |

Decisive proofs, dragged onto the director in the Investigation Room, in either order: **09** and **04**.
The "document revision record" is the slip on the back of 05, backed by the copy ledger on the records shelf.

## Endings
- **The Truth Revealed**: timeline, five board questions, both proofs, open the case, speak to the Partner.
  Then the label close-up, fade, "CASE 08 / THE SILENT EVENING".
- **A Partial Truth**: close the case early, or close the report without breaking his denial.
- **The Wrong Accusation**: name someone else. The case stays open to replay.

A wrong answer on the board itself behaves as in the other cases: feedback, and you try again.

## The Five Shadows
The label shows five short strokes, "VII - C3", and three older numbers: IV - 09:25 (the watch in Case 04),
V - 0418 (the seal in Case 05) and VI - CL-9 (the label in Case 06). The organisation is not named, and earlier
culprits remain responsible for what they did.

## Where this differs from your brief
- **Rank.** The brief says Junior Detective. The game's existing rank table puts case 7 in the Senior Detective tier.
  I left the table alone, because changing it would affect the other cases.
- **Availability.** Switched off, like the cases added before it, with its own test launcher.
- **Time of day.** Backgrounds use the game's dim evening look, although the visit starts in the morning.

## Asset manifest (all generated as real PNG files)
- Backgrounds: `img/C7_BG_01` to `06`. Close-ups: `img/C7_SUB_01` to `06`.
- Characters: `chars/C7_CHAR_01` to `05`, each with `_Idle_01` to `03` (20 files). Faces: `chars/c7_face_*.png` (5).
- Evidence: `items/C7_EV_01` to `10`.
- Extras: `img/C7_PZ_agreement_shelf.png`, `img/C7_PZ_agreement_file.png`, `img/C7_director_case.png`,
  `sticky_notes/c7_*.png` (one per journal entry). Audio, Detective, Partner and the Investigation Room are reused.

## Code
- New: `ui/Case7Questions.java`, `ui/TeaserScreen.java`, `game/Case7TestLauncher.java`, `engine/Case7Test.java` (test),
  `story/case7.json`, `hints/case7.json`.
- Changed: `engine/Story.java` (optional teaser), `ui/TimelinePuzzle.java` (cards can come from the story file),
  `ui/DetectiveBoardScreen.java` (one route), `ui/GameScreen.java` (show the teaser),
  `ui/EndingHistoryScreen.java` (title could appear very small), `story/cases.json` (case 7 entry).

## Testing
- `Case7Test`: every reference and picture exists; full true playthrough with save and reload after each chapter;
  both orders of the two proofs; partial and wrong endings; every person answers all ten items. Passed.
- On screen with mouse clicks (Linux, virtual display): the true ending from the opening to the Case 08 card,
  all three puzzles including a wrong attempt, the board, and Ending History. Passed.
- The partial and wrong endings were tested without the screen only.
- Earlier cases and systems: SelfTest, Case 2, 4, 5, 6, hint, progression, ending history and career UI tests.
- `CareerSystemTest` was not run again: it already had 5 failures on your original project.

## Not tested, and remaining issues
- IntelliJ, Maven, Windows, JDK 27 and sound.
- The Myanmar text has not been checked by a native speaker.
- Characters and close-ups are simple generated pixel art; you may want to replace them with drawn art.
