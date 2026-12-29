package game.engine;

import game.content.CaseDefinition;
import game.content.CaseRegistry;
import game.engine.progression.CaseUnlockSystem;
import game.ui.DetectiveBoardScreen;

import java.io.InputStream;
import java.util.*;

/**
 * Headless check of Case 7 (The Price of a Lie): every reference and resource exists, scripted walkthroughs play the
 * whole case to all three endings, every evidence item gets a reply from every person, and saves survive a reload.
 */
public final class Case7Test {
    static void check(boolean ok, String msg) { SelfTest.check(ok, msg); }
    static boolean note(String id) { return SelfTest.st.hasNote(id); }
    static boolean flag(String id) { return SelfTest.st.flags.contains(id); }
    static boolean has(String id) { return SelfTest.st.has(id); }

    static void fresh() {
        SelfTest.ui = new SelfTest.TestUi(); SelfTest.st = new GameState();
        SelfTest.r = new Runner(SelfTest.story, SelfTest.st, SelfTest.ui);
        SelfTest.r.startNewGame();
    }
    static void reload() {
        String scene = SelfTest.st.scene;
        int items = SelfTest.st.inventory.size(), notes = SelfTest.st.notes.size(), flags = SelfTest.st.flags.size();
        SelfTest.st = GameState.fromJson(SelfTest.st.toJson());
        SelfTest.r = new Runner(SelfTest.story, SelfTest.st, SelfTest.ui); SelfTest.r.resume();
        check(scene.equals(SelfTest.st.scene) && items == SelfTest.st.inventory.size() && notes == SelfTest.st.notes.size()
                && flags == SelfTest.st.flags.size(), "save and reload keep progress");
    }
    static void click(String id) { SelfTest.click(SelfTest.st.scene, id); }
    static void drop(String id, String item) { SelfTest.drop(SelfTest.st.scene, id, item); }
    static void leave() { check(SelfTest.r.leave(), "leave " + SelfTest.st.scene); }
    static void at(String scene) { check(scene.equals(SelfTest.st.scene), "expected " + scene + ", in " + SelfTest.st.scene); }
    static void open(String object, String scene) { click(object); at(scene); }
    static void hidden(String id) { check(!SelfTest.r.visible(SelfTest.obj(SelfTest.story, SelfTest.st.scene, id)), id + " should be hidden"); }
    static List<String> labels(String menu) {
        List<String> out = new ArrayList<>();
        for (Story.Option o : SelfTest.story.menus.get(menu).options) if (SelfTest.st.eval(o.when)) out.add(o.label.en);
        return out;
    }
    static void ask(String who, String person, String question) {
        int i = labels(who).indexOf(question);
        check(i >= 0, who + " does not offer: " + question + " " + labels(who));
        if (i < 0) return;
        SelfTest.picks(i, -1);
        click(person);
    }

    static void chapter1() {
        at("c7_exterior");
        click("sign"); open("door", "c7_reception");
        click("to_meeting"); at("c7_reception");                         // locked until chapter 2
        click("nyanlin"); ask("nyanlin", "nyanlin", "Did you take the manuscript?");
        check(!labels("nyanlin").contains("Is there anything in these records you doubt?"), "meeting memory needs the records");
        open("open_desk", "c7_sub_reception"); click("visitors"); click("pad"); hidden("overwrite"); click("keybook"); click("keybook"); leave();
        open("to_office", "c7_office");
        click("kyawzin"); click("computers"); click("shelves");
        ask("kyawzin", "kyawzin", "Tell me what was taken."); ask("kyawzin", "kyawzin", "Why Ko Nyan Lin?");
        click("to_records"); at("c7_office");                             // locked until chapter 3
        open("open_dir", "c7_sub_director"); hidden("tray");
        click("letter"); click("notes"); leave(); leave(); at("c7_reception");
        check(!flag("c7_ch2"), "chapter 2 waits");
        ask("nyanlin", "nyanlin", "Is there anything in these records you doubt?");
        check(flag("c7_ch2") && SelfTest.st.inventory.size() == 3, "chapter 2 with three items");
    }

    static void chapter2() {
        click("thiri"); ask("thiri", "thiri", "How are records kept here?");
        check(!labels("thiri").contains("The record says 5:30. The messages say ten."), "needs the comparison");
        open("to_office", "c7_office"); open("open_dir", "c7_sub_director"); click("tray"); leave(); leave();
        open("to_meeting", "c7_meeting");
        click("minthant");
        click("compare_meet"); check(!note("c7_mismatch"), "comparison needs both");
        open("open_table", "c7_sub_table"); click("cups"); click("projector"); click("namecard"); click("attendance"); leave();
        click("compare_meet"); check(note("c7_mismatch"), "meeting puzzle");
        ask("minthant", "minthant", "Were you discussing this manuscript?");
        check(!flag("c7_ch3"), "secretary still to hear");
        leave(); at("c7_reception");
        ask("thiri", "thiri", "The record says 5:30. The messages say ten.");
        check(flag("c7_ch3"), "chapter 3");
    }

    static void chapter3() {
        open("to_office", "c7_office"); open("to_records", "c7_records");
        click("compare_doc"); check(!note("c7_history"), "comparison needs both");
        click("locked");
        open("open_cab", "c7_sub_cabinet"); click("minutes"); click("policy"); click("altered"); leave();
        open("open_shelf", "c7_sub_shelf"); click("oldboxes"); click("registry"); click("ledger"); leave();
        click("compare_doc");
        check(flag("c7_ch4"), "chapter 4");
        leave(); at("c7_office"); open("open_dir", "c7_sub_director"); click("calendar"); leave(); leave(); leave(); at("c7_exterior");
    }

    static void chapter4() {
        open("to_work", "c7_workplace");
        click("aungmyint");
        ask("aungmyint", "aungmyint", "How were originals kept?"); ask("aungmyint", "aungmyint", "Did Nyan Lin ever speak of the agreement?");
        open("open_work", "c7_sub_work"); click("oldpc"); click("oldnotes"); click("statements"); click("commlog"); leave();
        ask("aungmyint", "aungmyint", "How do you know about the bookseller?");
        click("wall"); leave(); at("c7_exterior");
        check(!flag("c7_ch5"), "chapter 5 waits");
        open("door", "c7_reception");
        drop("thiri", "ev_altered");
        ask("thiri", "thiri", "Who told you to retype them?");
        ask("nyanlin", "nyanlin", "Read your notes against the real agreement with me.");
        check(!flag("c7_ch5"), "key book still to check");
        open("open_desk", "c7_sub_reception"); click("overwrite"); leave();
        check(flag("c7_ch5") && SelfTest.st.inventory.size() == 9, "chapter 5 with nine items: " + SelfTest.st.inventory);
        leave(); at("c7_exterior");
    }

    static void toEndOfChapter4() { fresh(); chapter1(); chapter2(); chapter3(); chapter4(); }
    static void toBoard() {
        open("to_station", "c7_station");
        click("corkboard"); check(note("c7_early"), "timeline puzzle first");
        SelfTest.ui.choicePicks.add(2); click("corkboard"); check(!SelfTest.ui.ended && !flag("c7_board_done"), "'Not yet' keeps it open");
        SelfTest.ui.choicePicks.add(0); click("corkboard"); check(flag("c7_board_done"), "board done");
    }
    static void expect(String headline, String id) {
        var alt = SelfTest.story.altEnding(SelfTest.st);
        check(SelfTest.ui.ended && alt != null && headline.equals(alt.headline) && alt.hideCulprit && id.equals(alt.id), "ending " + headline + " " + SelfTest.ui.ended);
    }

    public static void main(String[] args) throws Exception {
        try (InputStream in = Case7Test.class.getResourceAsStream("/story/case7.json")) { SelfTest.story = Story.load(in); }
        Story story = SelfTest.story;
        SelfTest.validate(story);
        for (var d : story.dialogues.entrySet()) for (var l : d.getValue()) check(!l.get(1).isBlank() && !l.get(2).isBlank(), "empty text in " + d.getKey());
        for (var n : story.notes.entrySet()) check(!n.getValue().text.my.isBlank() && res("/sticky_notes/" + n.getKey() + ".png"), "note " + n.getKey());
        for (var c : story.chars.values()) check(res("/" + c.sprite) && res("/" + c.face), "character art " + c.name);
        for (var c : story.chars.values()) if (c.sprite.contains("C7_")) for (int k = 1; k <= 3; k++)
            check(res("/" + c.sprite.replace(".png", "_Idle_0" + k + ".png")), "idle pose " + c.name);
        check(story.items.size() == 10, "exactly ten evidence items");
        for (var i : story.items.values()) check(res("/" + i.img), "item art " + i.img);
        for (var sc : story.scenes.values()) check(res("/" + sc.bg), "background " + sc.bg);
        check(story.scenes.values().stream().filter(x -> x.bg.contains("C7_SUB_")).count() == 6, "six close-ups");
        for (var sc : story.scenes.values()) for (var o : sc.objects) if (o.x != null)
            check(o.x >= 0 && o.y >= 0 && o.x + o.w <= 100 && o.y + o.h <= 100, "hotspot off screen " + sc.id + "/" + o.id);
        // every person answers every item
        for (var sc : story.scenes.values()) for (var o : sc.objects) if (o.drops != null)
            for (String item : story.items.keySet()) check(o.drops.containsKey(item), sc.id + "/" + o.id + " has no reply for " + item);
        check(HintCatalog.forCase("case7").size() == 17, "all hints load: " + HintCatalog.forCase("case7").size());
        var questions = DetectiveBoardScreen.questionList("case7");
        check(questions.size() == 5, "five board questions");
        for (var q : questions) for (String n : q.requiredNoteIds) check(story.notes.containsKey(n), q.id + " needs unknown note " + n);
        check(story.puzzles.size() == 3 && story.puzzles.get("timeline").cards.size() == 6 && story.puzzles.get("c7_history").spots.size() == 3, "puzzle data");
        check("CASE 08".equals(story.teaser.number) && "THE SILENT EVENING".equals(story.teaser.title) && res("/" + story.teaser.img), "teaser");
        check(DetectiveBoardScreen.questionList("case6").size() == 5 && DetectiveBoardScreen.questionList("case1").size() == 5, "other boards unchanged");

        // true ending, reloading after every stage
        fresh(); chapter1(); reload(); chapter2(); reload(); chapter3(); reload(); chapter4(); reload();
        for (var q : questions) for (String n : q.requiredNoteIds) if (!n.equals("c7_early")) check(note(n), "board clue not obtainable: " + n);
        check(!note("c7_label") && !has("ev_label"), "label not before the proof");
        toBoard(); reload();
        hidden("case");
        click("kyawzin");
        for (String item : story.items.keySet()) if (has(item) && !item.equals("ev_timeline") && !item.equals("ev_original")) drop("kyawzin", item);
        check(!flag("c7_proved") && !SelfTest.ui.ended, "other items do not break him");
        drop("kyawzin", "ev_timeline"); check(flag("c7_p_time") && !flag("c7_proved"), "one proof is not enough"); reload();
        drop("kyawzin", "ev_original"); check(flag("c7_proved"), "two proofs");
        click("police"); check(!SelfTest.ui.ended, "look in the case first");
        click("case"); check(has("ev_label") && note("c7_label") && SelfTest.st.inventory.size() == 10, "tenth item");
        SelfTest.ui.log.clear(); click("police");
        check(SelfTest.ui.ended && story.altEnding(SelfTest.st) == null && flag("completed_final_puzzle"), "true ending");
        check(SelfTest.ui.log.equals(List.of("police: This reference looks familiar.", "detective: You're right. We've seen something similar before.",
                "police: Are you saying these cases might be connected?", "detective: I don't know yet. But someone has been keeping records.",
                "police: Then the next case may be more important than we thought.")), "closing lines: " + SelfTest.ui.log);

        // other order of the two proofs
        toEndOfChapter4(); toBoard(); drop("kyawzin", "ev_original"); check(!flag("c7_proved"), "agreement alone"); drop("kyawzin", "ev_timeline");
        check(flag("c7_proved"), "either order works");

        // incomplete: close before the board
        toEndOfChapter4(); open("to_station", "c7_station"); click("corkboard");
        SelfTest.ui.choicePicks.addAll(List.of(1, 0)); click("corkboard"); expect("A PARTIAL TRUTH", "partial_truth");
        // wrong: name each innocent person
        for (int who = 0; who < 4; who++) {
            toEndOfChapter4(); open("to_station", "c7_station"); click("corkboard");
            SelfTest.ui.choicePicks.addAll(List.of(1, 1, who)); click("corkboard"); expect("THE WRONG ACCUSATION", "wrong_accusation");
        }
        // after the board: close with his denial standing, or blame someone else
        toEndOfChapter4(); toBoard(); SelfTest.picks(1, -1); SelfTest.ui.choicePicks.add(1); click("kyawzin");
        check(!SelfTest.ui.ended, "can step back");
        SelfTest.picks(1, -1); SelfTest.ui.choicePicks.add(0); click("kyawzin"); expect("A PARTIAL TRUTH", "partial_truth");
        toEndOfChapter4(); toBoard(); SelfTest.picks(2, -1); SelfTest.ui.choicePicks.add(1); click("kyawzin"); expect("THE WRONG ACCUSATION", "wrong_accusation");

        CaseDefinition c7 = CaseRegistry.get().byId("case7");
        check("The Price of a Lie".equals(c7.title) && c7.available == CaseUnlockSystem.isUnlocked(c7, Set.of("case1", "case2", "case4", "case5", "case6", "case8")), "opens only when switched on");

        System.out.println(SelfTest.errors == 0 ? "ALL CASE 7 CHECKS PASSED" : SelfTest.errors + " CHECK(S) FAILED");
        System.exit(SelfTest.errors == 0 ? 0 : 1);
    }

    private static boolean res(String path) { return Case7Test.class.getResource(path) != null; }
}
