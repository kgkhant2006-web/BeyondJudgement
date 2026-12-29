# Proposed architecture (verify against the code first)

## What already exists
- `Runner` runs JSON actions. `{"do":"puzzle","id":"...","then":[...]}` calls `Ui.puzzle`; `then` runs only when solved. **Use this hook.**
- Existing puzzle ids: `language`, `key`, `newspaper`, `timeline`, `c5_method`, `detective_board`. Keep them working.
- Rewards already exist as actions: `give`, `note`, `flag`, `toast`, `dialogue`.
- `GameState` is serialized with Gson and holds flags, inventory, notes, used items and hint progress.

## New pieces
    resources/puzzles/<id>.json      definition: type, art, pieces, solution, hints per difficulty
    game.engine.puzzle               PuzzleDef, PuzzleModel (state, rules, snapshot/restore, reset), one model per type
    game.ui.puzzle                   PuzzleScreen (frame: close, reset, hint, feedback), one view per type,
                                     shared Draggable, Zoomable, Rotatable handlers

- `Ui.puzzle(id, result)`: if `resources/puzzles/<id>.json` exists, open `PuzzleScreen`; else use the existing branches.
- Keep `then` as the only place rewards are given, so evidence cannot be granted twice.
- Save: add `Map<String,String> puzzleState` to `GameState`. Old saves must load (handle null). Save on leaving a puzzle.
- Difficulty: a setting with Easy, Normal, Hard. It changes guidance and hints, never the story solution.
- Hints: reuse `ProgressiveHint` / `HintCatalog`.
- Text: player-facing strings use the existing localized `Text` type.
- Stop timers and animations in the screen's `leave()`.

## Old saves
A player who already owns the reward must never be asked to solve that puzzle: gate the object with `!has:<item>` as the story files do now.

## Tests
- Unit test each model: solvable, wrong answer rejected, reset, snapshot and restore.
- Load every puzzle JSON and check its art files and reward ids exist.
- Existing case tests drive clicks through a fake `Ui`. Keep them passing; the fake should report puzzles as solved, plus one test where it cancels and no evidence is given.
