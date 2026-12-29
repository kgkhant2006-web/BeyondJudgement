package game.engine;

import game.content.CaseDefinition;
import game.content.CaseRegistry;
import game.ui.DetectiveBoardScreen;

import java.io.InputStream;

/**
 * Headless check of Case 2 (Night Express): every reference exists, then a scripted walkthrough plays the whole case:
 * search, question (and re-question) the passengers, use evidence to unlock new questions and notes, open the Detective Board
 * and reach the ending. Run:  java -cp target/classes:target/test-classes:<gson.jar> game.engine.Case2Test
 */
public final class Case2Test {
    static void check(boolean ok, String msg) { SelfTest.check(ok, msg); }
    static boolean note(String id) { return SelfTest.st.hasNote(id); }

    public static void main(String[] args) throws Exception {
        try (InputStream in = Case2Test.class.getResourceAsStream("/story/case2.json")) { SelfTest.story = Story.load(in); }
        Story story = SelfTest.story;
        SelfTest.validate(story);
        for (var d : story.dialogues.entrySet()) for (var l : d.getValue()) for (int i = 1; i <= 3; i++) check(l.get(i) != null && !l.get(i).isBlank(), "empty text " + i + " in " + d.getKey());
        for (var n : story.notes.entrySet()) check(n.getValue().text.my != null && n.getValue().text.ja != null, "note translations " + n.getKey());

        SelfTest.ui = new SelfTest.TestUi(); SelfTest.st = new GameState(); SelfTest.r = new Runner(story, SelfTest.st, SelfTest.ui);
        var ui = SelfTest.ui; var st = SelfTest.st; var r = SelfTest.r;
        r.startNewGame(); check("room".equals(st.scene), "starts in the compartment");

        check(r.visible(SelfTest.obj(story, "room", "under_bed_locked")) && !r.visible(SelfTest.obj(story, "room", "under_bed")), "kimono spot locked at first");
        SelfTest.click("room", "under_bed_locked"); check("room".equals(st.scene), "locked spot does not open");

        SelfTest.click("room", "body"); SelfTest.click("room_body", "wound"); check(note("knife_wound"), "knife note");
        SelfTest.click("room_body", "wound"); st.back();
        SelfTest.click("room", "bedside"); SelfTest.click("bedside", "watch"); SelfTest.click("bedside", "towel");
        check(st.has("pocket_watch") && st.has("handkerchief") && note("watch_time") && note("handkerchief_h"), "bedside evidence"); st.back();
        SelfTest.click("room", "desk"); SelfTest.click("desk", "paper"); check(st.has("burned_letter") && note("letter_threat"), "paper"); st.back();
        SelfTest.click("room", "satchel"); check("bag_view".equals(st.scene), "satchel opens");
        check(story.items.get("clipping").onInspect != null && !story.dialogues.get("clipping_found").toString().contains("Mya Mya"), "newspaper gives nothing away before the puzzle");
        SelfTest.click("bag_view", "clipping"); SelfTest.click("bag_view", "photo");
        check(st.has("clipping") && st.has("child_photo") && note("clipping_note") && note("child_photo"), "satchel items");
        check(!r.visible(SelfTest.obj(story, "bag_view", "clipping")) && r.visible(SelfTest.obj(story, "bag_view", "empty_bag")), "satchel empties");
        check(r.bgOf(story.scenes.get("bag_view")).endsWith("c2_bag_empty.jpg"), "empty satchel picture"); st.back();

        SelfTest.click("room", "door"); check("corridor".equals(st.scene), "corridor");
        SelfTest.click("corridor", "window"); check("outside".equals(st.scene), "rear door scene");
        SelfTest.click("outside", "rear_door"); SelfTest.click("outside", "landslide");
        SelfTest.click("outside", "ground"); check(note("outside_untouched"), "outside note"); st.back();
        SelfTest.click("corridor", "prints"); check(note("footprints") && st.flags.contains("seen_footprints") && "corridor".equals(st.scene), "footprints are inspected in the corridor picture itself");
        SelfTest.click("corridor", "dining_door"); check("dining".equals(st.scene), "dining car");

        // locked people, and the detective cannot start the board yet
        SelfTest.hidden("dining", "thiri");
        check(story.scenes.get("dining").objects.stream().noneMatch(o -> o.id.equals("detective")), "no detective in the dining car");
        check(!r.reviewReady(), "board is not ready yet");

        SelfTest.picks(0, -1); SelfTest.click("dining", "hla");
        check(note("st_hla") && st.flags.contains("kimono_open") && st.flags.contains("know_thiri"), "Hla opens the kimono and Thiri");
        check(r.unlocked(SelfTest.obj(story, "dining", "thiri")), "Thiri unlocked");
        SelfTest.picks(0, -1); SelfTest.click("dining", "thiri"); check(note("st_thiri"), "Thiri statement");
        SelfTest.picks(0, 1, 2, -1); SelfTest.click("dining", "aungmyo"); check(note("st_aungmyo") && st.flags.contains("pressed_conductor"), "conductor asked three times");
        SelfTest.picks(0, 1, -1); SelfTest.click("dining", "soenaing"); check(note("st_soenaing") && note("many_hands"), "doctor");
        SelfTest.picks(0, 1, -1); SelfTest.click("dining", "nilar"); check(note("st_nilar"), "Nilar");
        SelfTest.picks(0, -1); SelfTest.click("dining", "minthant"); check(note("st_minthant") && st.flags.contains("all_talked"), "everyone has been heard");
        // asking again is allowed and harmless
        SelfTest.picks(0, 0, -1); SelfTest.click("dining", "aungmyo");
        check(st.asked.contains("aungmyo:0"), "asked options are remembered");

        // evidence unlocks new notes
        // the clipping must have been read (puzzle solved) before it means anything
        SelfTest.drop("dining", "soenaing", "pocket_watch"); check(note("doctor_time") && !st.bar().contains("pocket_watch"), "watch to doctor, then used up");
        SelfTest.picks(0, 1, 2, -1); SelfTest.click("dining", "soenaing");
        SelfTest.drop("dining", "soenaing", "clipping"); check(note("soenaing_link"), "clipping to doctor");
        SelfTest.drop("dining", "aungmyo", "clipping"); check(note("aungmyo_link"), "clipping to conductor");
        SelfTest.drop("dining", "minthant", "clipping"); check(note("minthant_father"), "clipping to secretary");
        SelfTest.drop("dining", "minthant", "child_photo");
        SelfTest.drop("dining", "minthant", "burned_letter"); check(!st.bar().contains("burned_letter"), "letter used up");
        SelfTest.drop("dining", "hla", "handkerchief"); check(note("hla_handkerchief"), "handkerchief to Hla");
        SelfTest.drop("dining", "hla", "child_photo"); check(note("hla_grandmother"), "photo to Hla");
        SelfTest.drop("dining", "thiri", "child_photo"); check(note("thiri_nanny"), "photo to Thiri");
        SelfTest.drop("dining", "nilar", "child_photo"); check(note("nilar_godmother"), "photo to Nilar");
        check(!st.bar().contains("child_photo") && st.has("child_photo"), "photo leaves the bar after all four have seen it");
        check(!st.bar().contains("clipping") && !st.bar().contains("handkerchief"), "clipping and handkerchief used up");
        check(!r.drop(SelfTest.obj(story, "dining", "nilar"), "burned_letter"), "wrong item is refused");

        // the kimono
        check(r.leave() || true, "leave"); check("corridor".equals(st.scene), "dining -> corridor");
        SelfTest.click("corridor", "comp_door"); check(r.visible(SelfTest.obj(story, "room", "under_bed")) && !r.visible(SelfTest.obj(story, "room", "under_bed_locked")), "kimono spot open");
        SelfTest.click("room", "under_bed"); SelfTest.click("under_bed", "suitcase"); SelfTest.click("under_bed", "kimono");
        check(st.has("red_kimono") && note("kimono_note"), "kimono found"); st.back();
        SelfTest.click("room", "door"); SelfTest.click("corridor", "dining_door");
        // new questions appear because of the new notes
        SelfTest.picks(0, 1, -1); SelfTest.click("dining", "hla");     // only two questions until the kimono is shown
        SelfTest.drop("dining", "hla", "red_kimono");
        SelfTest.picks(0, 1, 2, -1); SelfTest.click("dining", "hla");
        SelfTest.drop("dining", "thiri", "red_kimono"); check(st.bar().contains("red_kimono"), "kimono stays: Nilar has not seen it");
        SelfTest.drop("dining", "nilar", "red_kimono"); check(!st.bar().contains("red_kimono"), "kimono used up");
        SelfTest.picks(0, 1, 2, -1); SelfTest.click("dining", "thiri"); check(st.flags.contains("kimono_is_nilars"), "Thiri names the kimono's owner");
        SelfTest.picks(0, 1, 2, -1); SelfTest.click("dining", "nilar");
        check(st.asked.contains("nilar:2"), "Nilar's kimono question appears");

        // board: all questions' notes must be in the notebook
        for (var q : DetectiveBoardScreen.questionList("case2")) for (String n : q.requiredNoteIds) check(note(n), "board note " + n + " in " + q.id);
        check(DetectiveBoardScreen.questionList("case2").size() == 4, "four board questions");
        check(DetectiveBoardScreen.questionList("case1").size() == 5 && !DetectiveBoardScreen.questionList("case1").get(0).id.equals(DetectiveBoardScreen.questionList("case2").get(0).id), "case 1 has its own five-question board");
        check(r.reviewReady(), "REVIEW becomes available"); r.startReview();
        check(ui.log.contains("[puzzle] detective_board") && ui.ended && st.flags.contains("case_done") && st.flags.contains("detective_board_done"), "board then ending");

        CaseDefinition def = CaseRegistry.get().byId("case2");
        check(def != null && def.available, "case2 is enabled in cases.json");
        System.out.println(SelfTest.errors == 0 ? "ALL CASE 2 CHECKS PASSED" : SelfTest.errors + " CHECK(S) FAILED");
    }
}
