package game.engine;

import java.io.InputStream;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * Headless check of the story (no JavaFX, no database):
 *   1) every dialogue / menu / scene / item / note / image that the story mentions really exists;
 *   2) a scripted walkthrough plays the whole case from the entrance to the ending.
 * Run:  java -cp target/classes:target/test-classes:<gson.jar> game.engine.SelfTest
 */
public final class SelfTest {
    static boolean nonBlank(String s) { return s != null && !s.isBlank(); }
    static int errors = 0;
    static void check(boolean ok, String msg) { if (!ok) { errors++; System.out.println("  FAIL: " + msg); } }

    // ------------------------------------------------------------------ reference check
    static void validate(Story s) {
        Set<String> seenImgs = new TreeSet<>();
        for (Story.Scene sc : s.scenes.values()) {
            seenImgs.add(sc.bg);
            if (sc.bgs != null) for (Story.BgRule r : sc.bgs) seenImgs.add(r.bg);
            acts(s, sc.onEnter, sc.id); acts(s, sc.onFirstEnter, sc.id);
            boolean localized = sc.titles != null && nonBlank(sc.titles.my) && nonBlank(sc.titles.en) && nonBlank(sc.titles.ja);
            check(localized || nonBlank(sc.title), "location title missing for scene " + sc.id);
            for (String lang : new String[]{"my", "en", "ja"})
                check(nonBlank(sc.titleFor(lang)), "blank " + lang + " location title for scene " + sc.id);
            for (Story.Obj o : sc.objects) {
                if (o.img != null) seenImgs.add(o.img);
                acts(s, o.click, sc.id + "/" + o.id);
                if (o.drops != null) for (var e : o.drops.entrySet()) { check(s.items.containsKey(e.getKey()), "drop item " + e.getKey()); acts(s, e.getValue(), sc.id + "/" + o.id); }
                if (o.charId != null) check(s.chars.containsKey(o.charId), "char " + o.charId + " in " + sc.id);
                boolean box = o.x != null && o.y != null && o.w != null && o.h != null;
                boolean spr = o.cx != null && o.by != null && o.size != null && o.img != null;
                check(box || spr, "object has neither box nor sprite: " + sc.id + "/" + o.id);
            }
        }
        for (var m : s.menus.entrySet()) {
            for (Story.Option o : m.getValue().options) acts(s, o.acts, "menu " + m.getKey());
            acts(s, m.getValue().bye, "menu " + m.getKey());
        }
        acts(s, s.reviewActs, "reviewActs");
        for (var d : s.dialogues.entrySet()) for (List<String> l : d.getValue()) {
            check(l.size() == 4 || l.size() == 5, "dialogue line must have 4 parts: " + d.getKey());
            check("@".equals(l.get(0)) || s.chars.containsKey(l.get(0)), "unknown speaker " + l.get(0) + " in " + d.getKey());
        }
        for (var e : s.items.entrySet()) {
            Story.Item it = e.getValue();
            seenImgs.add(it.img);
            if (it.big != null) seenImgs.addAll(it.big);
            if (it.usedOn != null) for (String c : it.usedOn)
                check(s.chars.containsKey(c), "usedOn character " + c + " for item " + e.getKey());
        }
        for (Story.Chr c : s.chars.values()) if (c.sprite != null) seenImgs.add(c.sprite);
        if (s.puzzles != null) for (var pe : s.puzzles.entrySet()) {
            Story.Puzzle p = pe.getValue();
            check(p != null, "null puzzle " + pe.getKey());
            if (p == null) continue;
            if (p.left != null) seenImgs.add(p.left);
            if (p.right != null) seenImgs.add(p.right);
            if (p.cards != null) for (Story.Card c : p.cards) if (c != null && c.img != null) seenImgs.add(c.img);
        }
        if (s.altEndings != null) for (Story.AltEnding e : s.altEndings) {
            check(e != null && nonBlank(e.when) && nonBlank(e.headline) && nonBlank(e.finalWords),
                    "alternative ending missing condition/headline/final words");
        }
        for (String p : seenImgs) check(SelfTest.class.getResource("/" + p) != null, "missing resource " + p);
        System.out.println("validated: " + s.scenes.size() + " scenes, " + s.dialogues.size() + " dialogues, " + seenImgs.size() + " images");
    }

    static void acts(Story s, List<Story.Act> list, String where) {
        if (list == null) return;
        for (Story.Act a : list) {
            switch (a.op) {
                case "dialogue" -> check(s.dialogues.containsKey(a.id), where + ": dialogue " + a.id);
                case "menu" -> check(s.menus.containsKey(a.id), where + ": menu " + a.id);
                case "goto" -> check(s.scenes.containsKey(a.scene), where + ": scene " + a.scene);
                case "give", "remove", "use" -> check(s.items.containsKey(a.item), where + ": item " + a.item);
                case "shown" -> check(s.items.containsKey(a.item) && s.items.get(a.item).usedOn != null, where + ": shown " + a.item);
                case "note" -> check(s.notes.containsKey(a.id), where + ": note " + a.id);
                case "choice" -> { for (Story.Choice c : a.choices) acts(s, c.acts, where); }
                case "if" -> { acts(s, a.then, where); acts(s, a.otherwise, where); }
                case "puzzle" -> acts(s, a.then, where);
                case "elevator" -> check(s.scenes.containsKey(a.scene), where + ": scene " + a.scene);
                case "flag", "toast", "popup", "show", "sfx", "ending", "scare" -> { }
                default -> check(false, where + ": unknown action " + a.op);
            }
        }
    }

    // ------------------------------------------------------------------ headless Ui
    static final class TestUi implements Ui {
        final Deque<Integer> menuPicks = new ArrayDeque<>(), choicePicks = new ArrayDeque<>();
        final List<String> log = new ArrayList<>();
        boolean ended; String scene;
        /** Room-to-room changes routed through Ui.transition (the same hook GameScreen animates). */
        int transitions;
        @Override public void transition(Runnable swap, Runnable after) {
            transitions++;
            swap.run();
            if (after != null) after.run();
        }
        public void dialogue(List<Line> lines, Runnable done) { for (Line l : lines) log.add(l.speaker + ": " + l.text.get("en")); done.run(); }
        public void menu(Story.Menu m, List<Story.Option> vis, IntConsumer picked) {
            int p = menuPicks.isEmpty() ? -1 : menuPicks.poll();
            check(p < vis.size(), "menu pick " + p + " out of " + vis.size() + " in " + m.title.en());
            picked.accept(p);
        }
        public void choice(List<Story.Choice> vis, IntConsumer picked) { picked.accept(choicePicks.isEmpty() ? 0 : choicePicks.poll()); }
        public void toast(String m) { log.add("[toast] " + m); }
        public void sceneChanged(Story.Scene s) { scene = s.id; }
        public void show(List<String> imgs, Runnable done) { log.add("[show] " + imgs); done.run(); }
        @Override public void show(List<String> imgs, Text caption, Runnable done) {
            log.add("[show] " + imgs + (caption == null ? "" : " | " + caption.en)); done.run();
        }
        @Override public void flip(String image, Text back, Runnable done) {
            log.add("[flip] " + image + (back == null ? "" : " | " + back.en)); done.run();
        }
        public void puzzle(String id, Consumer<Boolean> r) { log.add("[puzzle] " + id); r.accept(true); }
        public void ending() { ended = true; }
        public void refresh() { }
        public void sfx(String n) { }
        public void elevator(int from, int to, String title, Runnable mid, Runnable done) {
            transitions++;                    // the elevator has its own door/ride animation instead of the fade
            mid.run(); done.run();
        }
        public void scare(String kind, Runnable done) { done.run(); }
    }

    static Story.Obj obj(Story s, String scene, String id) {
        for (Story.Obj o : s.scenes.get(scene).objects) if (o.id.equals(id)) return o;
        throw new IllegalStateException("no object " + scene + "/" + id);
    }

    static TestUi ui; static Runner r; static GameState st; static Story story;
    static void click(String scene, String id) {
        check(scene.equals(st.scene), "expected to be in " + scene + " but in " + st.scene);
        Story.Obj o = obj(story, scene, id);
        check(r.visible(o), scene + "/" + id + " should be visible");
        int before = ui.transitions;
        r.click(o); check(!r.busy() || ui.ended, "runner stuck after click " + scene + "/" + id);
        if (!scene.equals(st.scene))
            check(ui.transitions == before + 1, "room change must use one transition: " + scene + " -> " + st.scene);
        else
            check(ui.transitions == before, "in-room action must not fade/transition: " + scene + "/" + id);
    }
    static void drop(String scene, String id, String item) {
        check(scene.equals(st.scene), "expected to be in " + scene + " but in " + st.scene);
        check(st.has(item), "should own " + item);
        check(r.drop(obj(story, scene, id), item), "drop " + item + " on " + scene + "/" + id + " should work");
    }
    static void picks(Integer... p) { ui.menuPicks.addAll(Arrays.asList(p)); }
    static void hidden(String scene, String id) { check(!r.unlocked(obj(story, scene, id)), scene + "/" + id + " should still be locked"); }
    static void inspect(String id) {
        Story.Item it = story.items.get(id);
        check(it != null && it.onInspect != null, "item " + id + " has an inspect hook");
        if (it == null || it.onInspect == null) return;
        if (it.inspectWhen != null) check(st.eval(it.inspectWhen), id + " should be inspectable");
        r.runActs(it.onInspect);
        check(!r.busy() || ui.ended, "runner stuck after inspecting " + id);
    }

    public static void main(String[] args) throws Exception {
        try (InputStream in = SelfTest.class.getResourceAsStream("/story/case1.json")) { story = Story.load(in); }
        validate(story);

        ui = new TestUi(); st = new GameState(); r = new Runner(story, st, ui);
        r.startNewGame(); check("entrance".equals(st.scene), "start scene");
        check(st.history.isEmpty(), "no back on first scene");
        // entrance -> crime scene
        ui.choicePicks.add(0); click("entrance", "go_inside"); check("toilet_hall".equals(st.scene), "toilet hall after entrance");
        check(st.flags.contains("map_unlocked"), "entrance intro sets map flag");
        click("toilet_hall", "female"); check("toilet_in".equals(st.scene), "female toilet");
        click("toilet_in", "stalls"); click("toilet_stalls", "stall1"); check("toilet_empty".equals(st.scene), "wrong stall");
        st.back(); click("toilet_stalls", "stall3"); check("toilet_body".equals(st.scene), "right stall");
        click("toilet_body", "body"); check(st.has("EV_Medical_Report") && st.flags.contains("body_inspected"), "report");
        click("toilet_body", "trash_can"); check(st.has("EV_KNIFE") && st.flags.contains("knife_found"), "knife");
        click("toilet_body", "wall_footprints"); check(st.hasNote("note_01") && st.flags.contains("footprint_found"), "footprints");
        st.back(); st.back(); check("toilet_in".equals(st.scene), "back in toilet");
        drop("toilet_in", "police", "EV_Medical_Report");
        check(st.has("EV_AUTOPSY") && st.hasNote("note_02") && st.flags.contains("autopsy_received"), "autopsy");
        check(st.used.contains("EV_Medical_Report"), "medical report consumed");
        click("toilet_in", "bag");
        click("bag_view", "victim_phone"); click("bag_view", "locker_key");
        check(st.has("EV_LOCKED_PHONE") && st.has("EV_LOCKER_KEY") && st.flags.contains("phone_found") && st.flags.contains("key_found"), "bag items");
        check(r.visible(obj(story, "bag_view", "empty_bag")), "empty bag visible after taking items");
        st.back(); check("toilet_in".equals(st.scene), "back to toilet from bag");
        st.back(); check("toilet_hall".equals(st.scene), "back to toilet hall");
        click("toilet_hall", "window"); click("window", "rod");
        check(st.has("EV_CHAIR_LEG") && st.flags.contains("chair_leg_found"), "rod");
        st.back(); st.back(); check("entrance".equals(st.scene), "back to entrance, was " + st.scene);
        // hall 1: storage room and old classroom
        ui.choicePicks.add(1); click("entrance", "go_inside"); check("hall1".equals(st.scene), "hall1");
        click("hall1", "to_storage"); click("storeroom", "broken_chair");
        click("storeroom_zoom", "wallet_on_floor"); check(st.has("EV_WALLET"), "wallet");
        drop("storeroom_zoom", "broken_chair", "EV_CHAIR_LEG");
        check(st.hasNote("note_03") && st.flags.contains("chair_matched"), "chair matched");
        st.back(); st.back(); check("hall1".equals(st.scene), "back to hall1 from storage");
        click("hall1", "to_disused"); check("disused_classroom".equals(st.scene) && st.flags.contains("entered_disused"), "old classroom");
        click("disused_classroom", "plan_paper"); check(st.has("EV_PLAN_PAPER"), "plan paper");
        inspect("EV_PLAN_PAPER"); check(!st.flags.contains("paper_solved"), "plan locked before evidence complete");
        st.back(); check("hall1".equals(st.scene), "back from old classroom");
        click("hall1", "to_hall2"); check("hall2".equals(st.scene), "hall2");
        // locker
        click("hall2", "to_lockers"); click("locker_room", "left");
        drop("locker_row", "phyo_locker", "EV_LOCKER_KEY");
        check("locker_open".equals(st.scene) && st.flags.contains("locker_opened"), "locker opened");
        check(ui.log.contains("[puzzle] key"), "key puzzle opened");
        click("locker_open", "ascii_sheet"); check(st.has("EV_ASCII_SHEET") && st.flags.contains("sheet_collected"), "ascii sheet");
        click("locker_open", "locker_photo"); check(st.has("EV_PHOTO") && st.flags.contains("photo_found"), "photo");
        inspect("EV_PHOTO"); check(st.flags.contains("photo_flipped"), "photo flipped");
        check(ui.log.stream().anyMatch(l -> l.contains("Click once more to flip the photo.")), "photo caption shown");
        inspect("EV_LOCKED_PHONE");
        check(st.hasNote("note_13") && st.flags.contains("phone_unlocked"), "phone unlocked");
        check(st.has("EV_PHONE_LOG") && st.has("EV_UNKNOWN_PROFILE") && st.used.contains("EV_LOCKED_PHONE") && st.used.contains("EV_PHOTO"), "phone evidence");
        check(ui.log.contains("[puzzle] phonelock"), "phone lock puzzle opened");
        check(r.dropItem("EV_ASCII_SHEET", "EV_PHONE_LOG") && !st.flags.contains("ascii_decoded"), "sheet must be flipped first");
        inspect("EV_ASCII_SHEET"); check(st.flags.contains("sheet_flipped"), "sheet flipped");
        check(r.dropItem("EV_ASCII_SHEET", "EV_PHONE_LOG") && st.flags.contains("ascii_decoded") && st.hasNote("note_04"), "ascii decoded");
        check(ui.log.contains("[puzzle] ascii"), "ascii puzzle opened");
        check(st.used.contains("EV_ASCII_SHEET") && st.used.contains("EV_PHONE_LOG"), "ascii evidence used");
        st.back(); st.back(); st.back(); check("hall2".equals(st.scene), "back in hall2, was " + st.scene);
        // office: knife + headmaster questions
        click("hall2", "to_office"); check("office".equals(st.scene), "office");
        picks(); click("office", "headmaster"); check(!st.flags.contains("knife_asked_headmaster"), "headmaster needs the knife first");
        picks(0, 1, 2, -1); drop("office", "headmaster", "EV_KNIFE");
        check(st.flags.contains("knife_asked_headmaster") && st.hasNote("note_05"), "knife shown");
        check(st.flags.contains("hm_q0_done") && st.flags.contains("hm_q1_done") && st.flags.contains("hm_q2_done"), "headmaster questions");
        st.back(); check("hall2".equals(st.scene), "back in hall2 from office");
        // classroom interviews
        click("hall2", "to_classroom"); check("classroom".equals(st.scene) && st.flags.contains("entered_classroom"), "classroom");
        picks(0, 1, 2, -1); click("classroom", "aye");
        check(st.flags.contains("amkp_q1_done") && st.flags.contains("amkp_q2_done") && st.flags.contains("amkp_q3_done") && st.hasNote("note_06"), "aye questions");
        picks(0, 1, -1); click("classroom", "jue");
        check(st.flags.contains("jnl_q2_done") && st.has("EV_FAKE_ACC"), "jue question gives fake account");
        check(r.dropItem("EV_UNKNOWN_PROFILE", "EV_FAKE_ACC") && st.flags.contains("fake_acc_matched"), "fake account matched");
        check(st.used.contains("EV_UNKNOWN_PROFILE") && st.used.contains("EV_FAKE_ACC"), "account evidence used");
        picks(0, 1, 2, -1); click("classroom", "kaung");
        check(st.flags.contains("kkk_q2_done") && st.flags.contains("kkk_q3_done"), "kaung questions");
        picks(0, 1, -1); click("classroom", "hein");
        check(st.flags.contains("htz_q2_done"), "hein questions");
        drop("classroom", "hein", "EV_WALLET"); check(st.hasNote("note_07") && st.flags.contains("htz_wallet_shown"), "wallet note");
        picks(0, 1, -1); click("classroom", "thet");
        check(st.flags.contains("tpm_q2_done") && st.hasNote("note_08"), "thet note");
        picks(0, 1, -1); click("classroom", "nang");
        check(st.flags.contains("nk_q2_done") && st.hasNote("note_09"), "nang note");
        st.back(); check("hall2".equals(st.scene), "back in hall2 from classroom");
        // remaining headmaster question, then solve the plan
        click("hall2", "to_office"); picks(3, -1); click("office", "headmaster");
        check(st.flags.contains("hm_extra_done"), "headmaster alibi question");
        st.back(); click("hall2", "to_hall1"); check("hall1".equals(st.scene), "elevator back to 1F");
        click("hall1", "to_disused"); check("disused_classroom".equals(st.scene) && st.flags.contains("plan_notified"), "plan ready notification");
        inspect("EV_PLAN_PAPER");
        check("classroom".equals(st.scene) && st.flags.contains("paper_solved") && st.flags.contains("accusation_intro_done"), "plan solved into classroom");
        check(st.hasNote("note_10") && st.used.contains("EV_PLAN_PAPER") && ui.log.contains("[puzzle] plan"), "plan note and puzzle");
        for (int n = 1; n <= 10; n++) check(st.hasNote(String.format("note_%02d", n)), "note_" + String.format("%02d", n) + " collected");
        check(r.visible(obj(story, "classroom", "accuse_suspects")), "accusation button visible");
        click("classroom", "accuse_suspects");
        check(ui.ended, "ending reached");
        check(st.flags.contains("deduction_ready") && st.flags.contains("board_solved") && st.flags.contains("after_deduction_done") && st.flags.contains("timeline_solved") && st.flags.contains("case_done"), "final flags");
        check(st.hasNote("note_11") && st.hasNote("note_12"), "accusation notes");
        check(ui.log.contains("[puzzle] detective_board") && ui.log.contains("[puzzle] timeline"), "board and timeline puzzles opened");
        check("ending_scene".equals(st.scene), "ending scene entered");
        game.content.CaseDefinition case1 = game.content.CaseRegistry.get().byId("case1");
        check(case1 != null, "case1 registered in story/cases.json");

        // rank-based case unlocks: three cases per rank, all open together
        game.content.CaseDefinition c2def = game.content.CaseRegistry.get().byId("case2");
        game.content.CaseDefinition c3def = game.content.CaseRegistry.get().byId("case3");
        game.content.CaseDefinition c4def = game.content.CaseRegistry.get().byId("case4");
        check(game.engine.progression.CaseUnlockSystem.isUnlocked(case1, Set.of()), "case1 open on a fresh save");
        check(game.engine.progression.CaseUnlockSystem.isUnlocked(c2def, Set.of()), "case2 open on a fresh save");
        game.engine.progression.CaseUnlockSystem.UnlockState c2Open = game.engine.progression.CaseUnlockSystem.state(c2def, Set.of());
        check(c2Open.open() && !c2Open.locked() && !c2Open.comingSoon(), "case2 is open without needing case1");
        game.engine.progression.CaseUnlockSystem.UnlockState c3Fresh = game.engine.progression.CaseUnlockSystem.state(c3def, Set.of());
        check(c3Fresh.open() && !c3Fresh.locked() && !c3Fresh.comingSoon(), "case3 is open on a fresh save (same Rookie rank)");
        check("Room Zero".equals(c3def.title) && "pixel_bw".equals(c3def.cardTheme),
                "case3 manifest provides Room Zero and its black-and-white pixel card theme");
        check(c3def.killerAsset != null && SelfTest.class.getResource("/" + c3def.killerAsset) != null,
                "case3 killer portrait resource exists");
        check(game.engine.progression.CaseUnlockSystem.state(c4def, Set.of()).locked(), "case4 locked below Detective rank");
        check(!game.engine.progression.CaseUnlockSystem.isUnlocked(c4def, Set.of("case1", "case2")), "case4 waits for Detective rank");
        Set<String> detectiveRank = Set.of("case1", "case2", "case3");
        for (String id : new String[]{"case4", "case5", "case6"}) {
            game.content.CaseDefinition d = game.content.CaseRegistry.get().byId(id);
            var us = game.engine.progression.CaseUnlockSystem.state(d, detectiveRank);
            check(d != null && d.available && us.open() && !us.locked() && !us.comingSoon(),
                    id + " is open (not coming soon) once Detective rank is reached");
        }
        game.content.CaseDefinition c7def = game.content.CaseRegistry.get().byId("case7");
        check(c7def != null && game.engine.progression.CaseUnlockSystem.state(c7def, detectiveRank).locked(),
                "case7 remains locked below Senior Detective rank");

        // save / load round trip
        GameState copy = GameState.fromJson(st.toJson());
        check(copy.flags.equals(st.flags) && copy.inventory.equals(st.inventory) && copy.notes.equals(st.notes) && copy.history.equals(st.history), "save/load round trip");
        // resuming a save fades into the saved room through the same transition hook, without replaying entry actions
        TestUi resumeUi = new TestUi();
        Runner resumeRunner = new Runner(story, GameState.fromJson(st.toJson()), resumeUi);
        int resumeBefore = resumeUi.transitions;
        resumeRunner.resume();
        check(resumeUi.transitions == resumeBefore + 1 && st.scene.equals(resumeUi.scene),
                "resume must fade into the saved room (" + st.scene + " vs " + resumeUi.scene + ")");
        Story.Scene plain = new Story.Scene(); plain.title = "Plain";
        check("Plain".equals(plain.titleFor("my")) && "Plain".equals(plain.titleFor("ja")), "scene title falls back when no localized titles exist");
        // review must not be ready too early
        GameState fresh = new GameState(); check(!new Runner(story, fresh, new TestUi()).reviewReady(), "review not ready on a new game");
        System.out.println(errors == 0 ? "ALL CHECKS PASSED (" + ui.log.size() + " log lines)" : errors + " CHECK(S) FAILED");
        if (errors > 0) System.exit(1);
    }
}
