# Puzzle plan

Object ids come from the story files as last reviewed. **Verify them on the current branch.**
Rows without an idea need one designed in `/inv-plan`. Check every idea against the dialogue, so it never contradicts the story.

## Case 1

| Evidence | Scene / object | Puzzle | Interaction |
|---|---|---|---|
| `locker_key` | `bag_view` / `key` | Layered bag search | Key is in an inner pocket; same bag, separate discovery |
| `phone` | `bag_view` / `phone` | Layered bag search | Open compartments and move items |
| `medical_report` | `toilet_body` / `body` | Design in /inv-plan |  |
| `call_log` | `toilet_body` / `body` | Design in /inv-plan |  |
| `knife` | `toilet_body` / `trash_can` | Layered search (the pilot) | Top-down can; drag paper, wrappers, a rag; inspect the knife front and back |
| `wallet` | `storeroom_zoom` / `wallet` | Move objects | Shift storeroom items until the wallet shows |
| `iron_stick` | `window` / `rod` | Close-up observation | Zoom along the window sill, find the broken end |
| `photo` | `locker_open` / `photo` | Search and flip | Search the locker, turn the photo over |

## Case 2

| Evidence | Scene / object | Puzzle | Interaction |
|---|---|---|---|
| `pocket_watch` | `bedside` / `watch` | Rotate and inspect | Face, back, glass; note the stopped time |
| `handkerchief` | `bedside` / `towel` | Unfold layers | Unfold the towel to find the embroidery |
| `burned_letter` | `desk` / `paper` | Torn-paper reconstruction | Drag and rotate charred pieces |
| `red_kimono` | `under_bed` / `kimono` | Move and reach | Clear luggage under the bed |
| `clipping` | `bag_view` / `clipping` | Design in /inv-plan |  |
| `child_photo` | `bag_view` / `photo` | Flip and magnify | Read the writing on the back |

## Case 4

| Evidence | Scene / object | Puzzle | Interaction |
|---|---|---|---|
| `ev_cctv` | `c4_entrance` / `monitor` | Design in /inv-plan |  |
| `ev_letter` | `c4_apartment` / `desk` | Desk layers | Lift notebook and papers |
| `ev_key` | `c4_apartment` / `drawer` | Design in /inv-plan |  |
| `ev_torn` | `c4_apartment` / `lower` | Torn-paper reconstruction | Free the stuck drawer, then assemble the note |
| `ev_receipt` | `c4_apartment` / `bin` | Layered bin search | Uncrumple and read the time |
| `ev_watch` | `c4_apartment` / `watch` | Rotate and inspect | Cracked glass, stopped hands |
| `ev_photo` | `c4_apartment` / `photo` | Flip and magnify | Find the second man, then compare with later statements |
| `ev_medical` | `c4_office` / `medfile` | Document comparison | Match the report times against the watch |

## Case 5

| Evidence | Scene / object | Puzzle | Interaction |
|---|---|---|---|
| `ev_frame` | `c5_hall` / `frame` | Design in /inv-plan |  |
| `ev_seal` | `c5_hall` / `seal` | Fragment matching | Fit the two halves, read the number |
| `ev_register` | `c5_hall` / `desk` | Contradiction detection | Find the entry written later than it claims |
| `ev_letter` | `c5_office` / `drawer` | Desk layers and handwriting | Lift receipts; compare the signature |
| `ev_inventory` | `c5_office` / `cabinet` | Design in /inv-plan |  |
| `ev_cert` | `c5_office` / `chest` | Design in /inv-plan |  |
| `ev_repair` | `c5_storage` / `table` | Measurement comparison | Compare package size with the painting |

## Connected chains to design (later milestones)
- Case 4: torn note + receipt + watch + medical report feed the existing timeline puzzle.
- Case 5: seal + register + repair slip + storage-room clues lead to the existing `c5_method` puzzle.
- Cases 4 and 5 need a few cross-location comparisons before the final board.

## For each puzzle record
Why, what is discovered, clues available, interactions, solution, reward actions, later effect, three hints, difficulty changes, art needed.

## Art
Close-up views need new art (can interior, trash pieces, paper fragments, object sides). List every missing file and ask the owner. Do not ship flat rectangles as final art.
