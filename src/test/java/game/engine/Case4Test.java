package game.engine;

import game.content.CaseDefinition;
import game.content.CaseRegistry;
import game.engine.progression.CaseUnlockSystem;
import game.ui.DetectiveBoardScreen;

import java.io.InputStream;
import java.util.*;

/**
 * Headless check of Case 4 (The First Death): every reference exists, then scripted walkthroughs play the whole case
 * to the true ending and to both routes of the incomplete ending.
 * Run:  java -cp target/classes:target/test-classes:<gson.jar> game.engine.Case4Test
 */
public final class Case4Test {
    static void check(boolean ok, String msg) { SelfTest.check(ok, msg); }
    static boolean note(String id) { return SelfTest.st.hasNote(id); }
    static boolean flag(String id) { return SelfTest.st.flags.contains(id); }

    static void fresh() {
        SelfTest.ui = new SelfTest.TestUi(); SelfTest.st = new GameState();
        SelfTest.r = new Runner(SelfTest.story, SelfTest.st, SelfTest.ui);
        SelfTest.r.startNewGame();
    }
    static void click(String scene, String id) { SelfTest.click(scene, id); }
    static void drop(String scene, String id, String item) { SelfTest.drop(scene, id, item); }
    static void go(String id) {                       // walk through the real doors
        String at = SelfTest.st.scene;
        if (at.equals(id)) return;
        List<String> line = List.of("c4_apartment", "c4_corridor", "c4_entrance", "c4_exterior", "c4_office");
        int from = line.indexOf(at), to = line.indexOf(id);
        if (at.equals("c4_exterior") && id.equals("c4_office")) { click("c4_exterior", "to_office"); return; }
        if (to > from) check(SelfTest.r.leave(), "leave " + at);
        else click(at, Map.of("c4_exterior", "to_entrance", "c4_entrance", "stairs", "c4_corridor", "flat4b").get(at));
        go(id);
    }
    static List<String> labels(String menu) {
        List<String> out = new ArrayList<>();
        for (Story.Option o : SelfTest.story.menus.get(menu).options) if (SelfTest.st.eval(o.when)) out.add(o.label.en);
        check(new HashSet<>(out).size() == out.size(), "duplicate question shown in " + menu + ": " + out);
        return out;
    }
    /** Ask one question (by its English text) of the person in the scene. */
    static void ask(String scene, String who, String question) {
        int i = labels(who).indexOf(question);
        check(i >= 0, who + " does not offer: " + question + " " + labels(who));
        SelfTest.picks(i, -1);
        click(scene, who);
    }

    static void chapter1() {
        check("c4_exterior".equals(SelfTest.st.scene), "starts outside");
        click("c4_exterior", "to_entrance"); click("c4_entrance", "monitor"); check(!SelfTest.st.has("ev_cctv"), "monitor needs the manager first");
        click("c4_entrance", "stairs"); click("c4_corridor", "flat4b");
        click("c4_apartment", "desk"); click("c4_apartment", "watch"); click("c4_apartment", "drawer"); click("c4_apartment", "photo");
        click("c4_apartment", "desk"); click("c4_apartment", "drawer");
        check(SelfTest.st.inventory.size() == 4, "four items, no duplicates: " + SelfTest.st.inventory);
        check(!flag("c4_ch2"), "chapter 2 waits for window and door");
        click("c4_apartment", "window"); click("c4_apartment", "door"); click("c4_apartment", "bed");
        click("c4_apartment", "lower_stuck"); click("c4_apartment", "bin_early");
        check(flag("c4_ch2"), "chapter 2 unlocked");
        check(!SelfTest.r.visible(SelfTest.obj(SelfTest.story, "c4_apartment", "watch")), "watch is gone from the floor");
    }

    static void chapter2() {
        go("c4_corridor");
        check(labels("than").contains("When did you hear it?"), "locked question is offered");
        ask("c4_corridor", "than", "When did you hear it?"); check(!note("c4_thud"), "locked question gives no note");
        ask("c4_corridor", "than", "What did you hear?"); ask("c4_corridor", "than", "When did you hear it?");
        ask("c4_corridor", "than", "Did you see anyone?"); ask("c4_corridor", "than", "Did the victim have visitors?");
        for (String n : List.of("c4_than", "c4_heard", "c4_thud", "c4_saw", "c4_visitors")) check(note(n), n);
        drop("c4_corridor", "than", "ev_photo"); drop("c4_corridor", "than", "ev_watch");

        go("c4_entrance");
        ask("c4_entrance", "basoe", "Why did you hide the visitor information?"); check(!note("c4_paid"), "cannot accuse without proof");
        ask("c4_entrance", "basoe", "Who has access to the spare key?"); ask("c4_entrance", "basoe", "Did anyone visit that night?");
        drop("c4_entrance", "basoe", "ev_key"); check(note("c4_keyreturned"), "key shown");
        ask("c4_entrance", "basoe", "When did he take the key back?");
        ask("c4_entrance", "basoe", "Is there CCTV?");
        click("c4_entrance", "monitor"); check(!SelfTest.st.has("ev_cctv"), "a face without a name is not enough");

        ask("c4_entrance", "minhtet", "What was your relationship?"); ask("c4_entrance", "minhtet", "What financial problem?");
        ask("c4_entrance", "minhtet", "Did you argue with him?"); ask("c4_entrance", "minhtet", "Do you recognise this photograph?");
        check(!note("c4_photo_id"), "the photograph has to be shown");
        drop("c4_entrance", "minhtet", "ev_photo"); check(note("c4_photo_id"), "Zaw Lin named");
        ask("c4_entrance", "minhtet", "Tell me about Ko Zaw Lin.");

        click("c4_entrance", "monitor"); check(SelfTest.st.has("ev_cctv") && note("c4_cctv"), "CCTV photograph");
        click("c4_entrance", "monitor");
        check(!flag("c4_ch3"), "manager still has to explain");
        ask("c4_entrance", "basoe", "Why did you hide the visitor information?"); check(note("c4_paid"), "bribe admitted");
        drop("c4_entrance", "basoe", "ev_cctv");
        ask("c4_entrance", "basoe", "The recording jumps from 9:31 to 9:49. Why?");
        check(note("c4_deleted") && flag("c4_ch3"), "chapter 3 unlocked");
        click("c4_entrance", "clock"); click("c4_entrance", "visitorbook");
    }

    static void chapter3() {
        go("c4_office");
        click("c4_office", "corkboard"); check(!note("c4_timeline"), "timeline needs the three finds");
        SelfTest.r.leave(); click("c4_exterior", "to_entrance"); click("c4_entrance", "stairs");
        click("c4_corridor", "corrcam"); click("c4_corridor", "flat4b");
        click("c4_apartment", "bin"); click("c4_apartment", "lower"); click("c4_apartment", "bin"); click("c4_apartment", "lower");
        drop("c4_apartment", "police", "ev_torn");
        check(SelfTest.st.has("ev_receipt") && SelfTest.st.has("ev_torn"), "receipt and torn note");
        go("c4_office");
        click("c4_office", "medfile"); check(SelfTest.st.has("ev_medical") && SelfTest.st.inventory.size() == 8, "all eight pieces of evidence");
        click("c4_office", "corkboard");
        check(note("c4_timeline") && flag("c4_ch4"), "timeline solved, chapter 4");
    }

    static void chapter4(boolean everyItem) {
        check(!labels("zawlin").contains("Lay out the whole night."), "no confession yet");
        ask("c4_office", "zawlin", "Why did you visit him?"); check(!flag("c4_zq1"), "denies the visit without proof");
        ask("c4_office", "zawlin", "What happened after the meeting?"); check(!flag("c4_zq6"), "locked");
        ask("c4_office", "zawlin", "What was your relationship?");
        drop("c4_office", "zawlin", "ev_key");
        if (everyItem) {
            drop("c4_office", "zawlin", "ev_letter"); drop("c4_office", "zawlin", "ev_receipt");
        }
        drop("c4_office", "zawlin", "ev_cctv"); ask("c4_office", "zawlin", "Why did you visit him?");
        drop("c4_office", "zawlin", "ev_photo"); ask("c4_office", "zawlin", "What was your relationship?");
        ask("c4_office", "zawlin", "Why did you hide your visit?");
        drop("c4_office", "zawlin", "ev_torn"); ask("c4_office", "zawlin", "Why did you argue?");
        ask("c4_office", "zawlin", "What happened to the original ledger?");
        drop("c4_office", "zawlin", "ev_watch"); ask("c4_office", "zawlin", "What happened after the meeting?");
        drop("c4_office", "zawlin", "ev_medical"); ask("c4_office", "zawlin", "What happened after the meeting?");
        ask("c4_office", "zawlin", "Lay out the whole night.");
        check(note("c4_confession") && flag("c4_ch5"), "confession, chapter 5");
        click("c4_office", "zawlin");
    }

    public static void main(String[] args) throws Exception {
        try (InputStream in = Case4Test.class.getResourceAsStream("/story/case4.json")) { SelfTest.story = Story.load(in); }
        Story story = SelfTest.story;
        SelfTest.validate(story);
        for (var d : story.dialogues.entrySet()) for (var l : d.getValue()) check(!l.get(1).isBlank() && !l.get(2).isBlank(), "empty text in " + d.getKey());
        for (var n : story.notes.entrySet()) check(!n.getValue().text.my.isBlank(), "note translation " + n.getKey());
        for (var n : story.notes.keySet()) check(Case4Test.class.getResource("/sticky_notes/" + n + ".png") != null, "sticky picture " + n);
        for (var sc : story.scenes.values()) for (var o : sc.objects) if (o.x != null)
            check(o.x >= 0 && o.y >= 0 && o.x + o.w <= 100 && o.y + o.h <= 100, "hotspot off screen " + sc.id + "/" + o.id);
        for (String a : List.of("c4_rain")) check(Case4Test.class.getResource("/audio/" + a + ".wav") != null, "audio " + a);

        var questions = DetectiveBoardScreen.questionList("case4");
        check(questions.size() == 6, "six board questions");
        for (var q : questions) for (String n : q.requiredNoteIds) check(story.notes.containsKey(n), q.id + " needs unknown note " + n);
        check(DetectiveBoardScreen.questionList("case1").size() == 4 && DetectiveBoardScreen.questionList("case2").size() == 4, "cases 1 and 2 keep their boards");

        // ---------------- true ending, with a save and reload in the middle
        fresh(); chapter1(); chapter2();
        SelfTest.st = GameState.fromJson(SelfTest.st.toJson());
        SelfTest.r = new Runner(story, SelfTest.st, SelfTest.ui); SelfTest.r.resume();
        check("c4_entrance".equals(SelfTest.st.scene) && flag("c4_ch3") && SelfTest.st.has("ev_cctv"), "save and reload keep progress");
        chapter3(); chapter4(true);
        for (var q : questions) for (String n : q.requiredNoteIds) check(note(n), "board clue not obtainable before chapter 5: " + n);
        check(SelfTest.r.reviewReady(), "notebook can open the board");
        SelfTest.ui.choicePicks.addAll(List.of(2));            // "Not yet"
        click("c4_office", "corkboard"); check(!SelfTest.ui.ended, "not yet keeps the case open");
        SelfTest.ui.choicePicks.addAll(List.of(0, 2, 0));      // board, blame the friend (refused), then the right answer
        click("c4_office", "corkboard"); check(!SelfTest.ui.ended && flag("c4_board_done"), "wrong verdict does not end the case");
        SelfTest.ui.choicePicks.clear(); SelfTest.ui.choicePicks.add(0);
        click("c4_office", "corkboard");
        check(SelfTest.ui.ended && !flag("c4_incomplete") && story.altEnding(SelfTest.st) == null, "true ending");
        check(!SelfTest.r.reviewReady(), "review closes after the ending");

        // ---------------- incomplete ending: close the case without the board
        fresh(); chapter1(); chapter2(); chapter3(); chapter4(false);
        SelfTest.ui.choicePicks.addAll(List.of(1, 1));
        click("c4_office", "corkboard"); check(!SelfTest.ui.ended, "can change your mind");
        SelfTest.ui.choicePicks.addAll(List.of(1, 0));
        click("c4_office", "corkboard");
        var alt = story.altEnding(SelfTest.st);
        check(SelfTest.ui.ended && flag("c4_incomplete") && alt != null && "THE MISSING TRUTH".equals(alt.headline), "incomplete ending");

        // ---------------- incomplete ending: board done but the two faults are confused; opened from the notebook
        fresh(); chapter1(); chapter2(); chapter3(); chapter4(false);
        SelfTest.ui.choicePicks.addAll(List.of(0, 1));
        SelfTest.r.startReview();
        check(SelfTest.ui.ended && flag("c4_incomplete"), "equal blame gives the incomplete ending");

        // ---------------- unlocking
        CaseDefinition c3 = CaseRegistry.get().byId("case3"), c4 = CaseRegistry.get().byId("case4"), c5 = CaseRegistry.get().byId("case5");
        check(!c3.available && c4.available && !c5.available, "only case 4 is newly released");
        check(!CaseUnlockSystem.isUnlocked(c4, Set.of()) && !CaseUnlockSystem.isUnlocked(c4, Set.of("case1")), "locked until both earlier cases close");
        check(CaseUnlockSystem.isUnlocked(c4, Set.of("case1", "case2")), "opens after cases 1 and 2");
        check(!CaseUnlockSystem.isUnlocked(c5, Set.of("case1", "case2")), "case 5 stays closed");
        var shown = c4.withEnding("X", "Y");
        check("THE TRUTH REVEALED".equals(c4.endingHeadline) && "X".equals(shown.endingHeadline) && "Y".equals(shown.finalWords), "ending copy");

        System.out.println(SelfTest.errors == 0 ? "ALL CASE 4 CHECKS PASSED" : SelfTest.errors + " CHECK(S) FAILED");
        System.exit(SelfTest.errors == 0 ? 0 : 1);
    }
}
