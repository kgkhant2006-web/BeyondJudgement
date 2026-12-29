# BEYOND JUDGEMENT: rules for coding agents

## What this project is
- Java + **JavaFX** detective game built with Maven (see `pom.xml`). It is NOT LibGDX. Do not add LibGDX or migrate.
- Story data: `src/main/resources/story/case*.json` and `cases.json`.
- Engine: `game.engine` (`Story`, `Runner`, `GameState`, `Ui`). Screens and puzzles: `game.ui`. Saves: `game.db`.
- Playable cases: 1, 2, 4, 5. Cases 3 and 6+ are locked placeholders. Do not invent stories for them.

## Hard rules
1. Read the real code before planning. If it disagrees with these documents, the code wins; say so.
2. Extend existing systems. Keep current story, ids, saves, tests and the three dialogue languages.
3. Puzzle logic must have no JavaFX imports, so it can be unit tested. Rendering goes in `game.ui`.
4. No placeholder puzzles. Never say something works unless you ran it; report what you did not run.
5. One milestone at a time. Commit before each, and stop for review after each.
6. No soft locks: every puzzle can be left, reset, resumed, and solved.
7. No single giant class.

## Investigation work
Read `docs/investigation/SPEC.md` (the requirement), `DESIGN.md` (architecture) and `PUZZLE_PLAN.md`.
