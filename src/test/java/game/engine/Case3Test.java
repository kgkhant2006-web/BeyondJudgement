package game.engine;

import java.io.InputStream;

/** Headless check of Case 3 (Room Zero): validates the story, then plays it to the ending. */
public final class Case3Test {
    static void check(boolean ok, String msg) { SelfTest.check(ok, msg); }

    private static ProgressiveHint hint(java.util.List<ProgressiveHint> hints, String id) {
        for (ProgressiveHint h : hints) if (id.equals(h.id)) return h;
        return null;
    }

    public static void main(String[] args) throws Exception {
        try (InputStream in = Case3Test.class.getResourceAsStream("/story/case3.json")) { SelfTest.story = Story.load(in); }
        Story story = SelfTest.story;
        SelfTest.validate(story);
        for (var d : story.dialogues.entrySet()) for (var l : d.getValue()) for (int i = 1; i <= 3; i++) check(!l.get(i).isBlank(), "empty text in " + d.getKey());

        // Case 3 hints stay spoiler-safe until the clue that unlocks the next step is found.
        var hints = HintCatalog.forCase("case3");
        check(hints.size() == 7, "seven Case 3 hint groups");
        var hCase = hint(hints, "c3_case");
        var hCorridor = hint(hints, "c3_corridor");
        check(hCase != null && hCorridor != null, "case and corridor hints exist");
        GameState hs = new GameState();
        hs.scene = "corridor"; hs.visited.add("corridor");
        check(HintSelector.revealNext(hs, hCase), "case hint level 1");
        check(!HintSelector.canRevealNext(hs, hCase), "case hint 2 waits for the headmaster's plan");
        check(HintSelector.revealNext(hs, hCorridor), "corridor hint 1");
        check(HintSelector.revealNext(hs, hCorridor), "corridor hint 2");
        check(!HintSelector.canRevealNext(hs, hCorridor), "corridor bird/door hint waits for the headmaster's plan");
        hs.notes.put("note_chalk", false);
        hs.notes.put("note_room_gap", false);
        check(HintSelector.revealNext(hs, hCase), "case hint 2 unlocks after the plan");
        check(HintSelector.revealNext(hs, hCorridor), "corridor bird/door hint unlocks after the plan");
        check(!HintSelector.canRevealNext(hs, hCase), "case opening hint waits for the confession");
        check(!HintSelector.canRevealNext(hs, hCorridor), "corridor opening hint waits for the confession");
        hs.flags.add("aye_confessed");
        check(HintSelector.revealNext(hs, hCase) && HintSelector.revealNext(hs, hCorridor), "opening hints unlock after the confession");
        for (ProgressiveHint h : hints) for (HintTier t : h.tiers)
            check(t.text != null && !t.text.my.isBlank() && !t.text.en.isBlank() && !t.text.ja.isBlank(), "trilingual hint tier " + h.id);

        var ui = SelfTest.ui = new SelfTest.TestUi();
        var st = SelfTest.st = new GameState();
        var r = SelfTest.r = new Runner(story, st, ui);
        r.startNewGame();

        SelfTest.click("corridor", "chalk_true"); check(!st.hasNote("note_chalk"), "chalk needs Thet first");
        SelfTest.click("corridor", "to_class");
        SelfTest.picks(1, -1); SelfTest.click("classroom", "thet"); check(st.hasNote("note_bird"), "bird note"); r.leave();   // back to the corridor   // back to the corridor
        ui.choicePicks.add(1); SelfTest.click("corridor", "chalk_fake"); check(!st.hasNote("note_chalk"), "fake arrow is a dead end");
        ui.choicePicks.add(0); SelfTest.click("corridor", "chalk_true"); check(st.hasNote("note_chalk"), "true mark");
        check(!r.visible(SelfTest.obj(story, "corridor", "zero_door")), "Room 0 door stays hidden before the blueprint");
        check(!r.visible(SelfTest.obj(story, "corridor", "wooden_bird")), "bird stays hidden before the blueprint");
        check(!r.visible(SelfTest.obj(story, "corridor", "zero_open")), "open doorway hidden before it is unlocked");

        SelfTest.click("corridor", "to_yard"); SelfTest.click("yard", "fuse"); check("yard".equals(st.scene), "fuse needs Kaung");
        SelfTest.picks(0, -1); SelfTest.click("yard", "police");
        SelfTest.picks(0, 1, -1); SelfTest.click("yard", "kaung");
        for (int i = 1; i <= 4; i++) SelfTest.click("yard", "w" + i);
        ui.choicePicks.add(2); SelfTest.click("yard", "w5"); check(st.hasNote("note_window"), "fifth window");
        SelfTest.click("yard", "fuse"); check("fusebox".equals(st.scene), "at fuse box");
        SelfTest.click("fusebox", "sw1"); check(!st.flags.contains("lit"), "wrong order does nothing");
        for (int k : new int[]{3, 4, 1, 2}) SelfTest.click("fusebox", "sw" + k);
        check("yard_lit".equals(st.scene) && st.hasNote("note_light"), "light restored");
        r.leave();
        SelfTest.click("corridor", "to_yard"); check("yard_lit".equals(st.scene), "lit yard stays lit from the corridor");
        r.leave();

        SelfTest.click("corridor", "to_store"); SelfTest.click("storeroom", "torn_bow"); SelfTest.click("storeroom", "oil_can");
        r.leave();
        SelfTest.click("corridor", "to_staff");
        SelfTest.click("staffroom", "desk"); check(!st.inventory.contains("rusty_key"), "no drawer before the reason");
        SelfTest.drop("staffroom", "headmaster", "torn_bow"); check(st.hasNote("note_room_gap"), "room gap");
        check(r.visible(SelfTest.obj(story, "corridor", "zero_door")), "Room 0 door revealed by the old plan");
        check(r.visible(SelfTest.obj(story, "corridor", "wooden_bird")), "bird revealed at the door");
        SelfTest.click("staffroom", "desk"); check(st.inventory.contains("rusty_key"), "key");
        SelfTest.click("staffroom", "scraps"); check(st.hasNote("note_motive"), "motive");
        check(r.dropItem("rusty_key", "oil_can") && st.inventory.contains("oiled_key"), "oiled key");
        SelfTest.picks(0, -1); SelfTest.click("staffroom", "aye"); r.leave();   // hear her story first
        SelfTest.click("corridor", "wooden_bird"); check(st.hasNote("note_doll") && st.inventory.contains("wooden_bird"), "bird at the revealed door");
        SelfTest.drop("corridor", "zero_door", "oiled_key"); check(!st.flags.contains("door_open"), "no opening before the confession");
        SelfTest.click("corridor", "to_staff");
        ui.choicePicks.add(0); SelfTest.picks(1, -1); SelfTest.click("staffroom", "aye"); check(!st.flags.contains("aye_confessed"), "wrong proof fails");
        r.leave();
        SelfTest.click("corridor", "to_staff");
        ui.choicePicks.add(2); ui.choicePicks.add(1); ui.choicePicks.add(2);
        SelfTest.picks(1, -1); SelfTest.click("staffroom", "aye"); check(st.flags.contains("aye_confessed"), "three lies broken");
        check(!r.reviewReady(), "review waits for the rescue");
        r.leave();
        SelfTest.drop("corridor", "zero_door", "oiled_key");
        check("room_zero".equals(st.scene) && r.reviewReady(), "rescued");
        check(!r.visible(SelfTest.obj(story, "corridor", "zero_door")), "boarded door replaced after opening");
        check(r.visible(SelfTest.obj(story, "corridor", "zero_open")), "open doorway active after opening");
        SelfTest.click("room_zero", "hnin");
        ui.choicePicks.add(0); r.startReview(); check(!ui.ended, "wrong suspect does not close the case");
        ui.choicePicks.add(1); ui.choicePicks.add(0); ui.choicePicks.add(2); r.startReview(); check(ui.ended, "ending reached");
        System.out.println("ALL CASE 3 CHECKS PASSED");
    }
}
