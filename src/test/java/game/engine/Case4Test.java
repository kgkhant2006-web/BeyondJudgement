package game.engine;

import java.io.InputStream;

/** Headless check of Case 4 (Room Zero): validates the story, then plays it to the ending. */
public final class Case4Test {
    static void check(boolean ok, String msg) { SelfTest.check(ok, msg); }

    public static void main(String[] args) throws Exception {
        try (InputStream in = Case4Test.class.getResourceAsStream("/story/case4.json")) { SelfTest.story = Story.load(in); }
        Story story = SelfTest.story;
        SelfTest.validate(story);
        for (var d : story.dialogues.entrySet()) for (var l : d.getValue()) for (int i = 1; i <= 3; i++) check(!l.get(i).isBlank(), "empty text in " + d.getKey());

        var ui = SelfTest.ui = new SelfTest.TestUi();
        var st = SelfTest.st = new GameState();
        var r = SelfTest.r = new Runner(story, st, ui);
        r.startNewGame(); check("corridor".equals(st.scene), "starts in corridor");
        check(!r.visible(SelfTest.obj(story, "corridor", "zero_door")), "door hidden at start");

        SelfTest.click("corridor", "to_class"); SelfTest.click("classroom", "wooden_bird");
        SelfTest.drop("classroom", "thet", "wooden_bird"); check(st.hasNote("note_bird"), "bird note");
        SelfTest.picks(0, -1); SelfTest.click("classroom", "thet"); r.leave();
        SelfTest.click("corridor", "to_yard"); SelfTest.click("yard", "windows");
        SelfTest.picks(0, 1, -1); SelfTest.click("yard", "police"); r.leave();
        SelfTest.click("corridor", "to_store"); SelfTest.click("storeroom", "torn_bow"); SelfTest.click("storeroom", "oil_can");
        SelfTest.picks(0, 1, -1); SelfTest.click("storeroom", "kaung"); r.leave();
        SelfTest.click("corridor", "to_staff");
        SelfTest.click("staffroom", "desk"); check(!st.inventory.contains("rusty_key"), "no key before the reason");
        SelfTest.drop("staffroom", "headmaster", "torn_bow"); check(st.hasNote("note_room_gap"), "room gap");
        SelfTest.click("staffroom", "desk"); check(st.inventory.contains("rusty_key"), "key found");
        SelfTest.picks(0, -1); SelfTest.click("staffroom", "aye"); check(!st.flags.contains("aye_confessed"), "not confronted yet");
        check(r.dropItem("rusty_key", "oil_can") && st.inventory.contains("oiled_key") && !st.inventory.contains("rusty_key"), "oiled key");
        r.leave();
        SelfTest.drop("corridor", "zero_door", "oiled_key"); check(!st.flags.contains("door_open"), "no opening before the confession");
        SelfTest.click("corridor", "to_staff");
        SelfTest.picks(1, -1); SelfTest.click("staffroom", "aye"); check(st.flags.contains("aye_confessed"), "confession");
        check(!r.reviewReady(), "review waits for the rescue");
        r.leave();
        SelfTest.drop("corridor", "zero_door", "oiled_key");
        check("room_zero".equals(st.scene) && r.reviewReady(), "rescued");
        SelfTest.click("room_zero", "hnin");
        ui.choicePicks.add(0); r.startReview(); check(!ui.ended, "wrong answer does not close the case");
        ui.choicePicks.add(1); r.startReview(); check(ui.ended, "ending reached");
        System.out.println("ALL CASE 4 CHECKS PASSED");
    }
}
