# Requirement (from the project owner)

> Correction: the text below says LibGDX, but this project is JavaFX. Build it in JavaFX.
> "Cases 1-3" and "Cases 4-6": only cases 1, 2, 4 and 5 exist today.

## Goal
Players solve puzzles and interact with the environment to obtain evidence. Clicking an object must not simply add it to the inventory. Players investigate, examine, move, rotate, compare, reconstruct, search and connect clues.

## Reference example: the knife in the trash can (Case 1)
Find the can, click it, camera moves to a top-down close-up, move or remove pieces of trash, gradually uncover the bottom, find the knife, click and examine its details, then it enters the inventory and is recorded in the notebook and investigation board. Animation, sound, cursor feedback and effects make it satisfying. A "Knife Found" message alone is not acceptable.

## Discovery interactions
- Searching: drawers, cabinets, covering objects, under furniture, books, boxes, scattered papers, pockets and bags, desk layers, multiple angles.
- Close-up: zoom, rotate, front/back/sides, unusual marks, compare two objects, magnifier, separate parts.
- Documents: torn letters, fragments, two versions, missing information, signatures, page order, coded messages, linking documents.
- Photographs: reconstruct, spot differences, zoom for details, match to places, order in time, recurring objects.
- Environment: suspicious places, blocking objects, hidden compartments, marks, comparing clues, out-of-place objects, restoring a room's original layout.

## Puzzle types for the reusable system
Hidden object; layered search; object rotation; image reconstruction; torn paper; logic grid; timeline; suspect/alibi matching; contradiction detection; cryptography/symbols; number sequence; pattern recognition; memory sequence; sound identification; map reconstruction; photograph comparison; document comparison; handwriting comparison; evidence matching; object combination; symbol arrangement; spatial arrangement; archive investigation; witness statement analysis; interrogation deduction; clue connection; environmental observation; final deduction. Add others where the story calls for them.

## Multi-step and connected
Important evidence takes several steps (find, examine, discover detail, solve, unlock, obtain, connect). Some puzzles need evidence from other locations. Discoveries lead to further discoveries.

## Puzzle features (use what fits each one)
Mouse control, drag, move, rotate, zoom, layers, inspect, visual and sound feedback, animation, correct/incorrect feedback, reset, hints, difficulty, completion tracking, evidence rewards, notebook and board updates, save/restore of progress, unlocks, optional bonus clues.

## Story connection
For every important puzzle define: why, what to discover, available clues, interactions, what solving does, what unlocks, later effect.

## Difficulty and hints
Easy, Normal, Hard. Three progressive hints: general direction, then the relevant clue or interaction, then the next logical step without completing it. Retrying never loses investigation progress.

## Technical
Reusable components and interaction handlers; logic separate from rendering; data-driven where practical; correct mouse input; screen transitions; inventory, notebook, board and save integration; completion tracking; resource disposal and performance.

## All cases
Keep existing stories, evidence, characters, locations and working gameplay. Add deeper discovery where it fits. Later cases get substantial new interconnected investigations.

## Quality bar
In each location the player should wonder what can be inspected, moved, combined or contradicted. Do not delete content, invent incompatible story, use placeholders, or claim untested features work.
