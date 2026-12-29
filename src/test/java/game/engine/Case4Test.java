package game.engine;

import game.content.CaseDefinition;
import game.content.CaseRegistry;
import game.ui.DetectiveBoardScreen;

import java.io.InputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Headless check of Case 4 (The First Death): references, hints, walkthrough, endings, board and save/reload. */
public final class Case4Test {
    static void check(boolean ok, String msg) { SelfTest.check(ok, msg); }

    /** Index of an original menu option inside the currently visible option list, or -1 when hidden. */
    static int visibleIndex(Story.Menu menu, int original) {
        int visible = 0;
        for (int i = 0; i < menu.options.size(); i++) {
            if (!SelfTest.st.eval(menu.options.get(i).when)) continue;
            if (i == original) return visible;
            visible++;
        }
        return -1;
    }

    static void ask(String scene, String objId, String menuId, int original) {
        Story.Menu menu = SelfTest.story.menus.get(menuId);
        int index = visibleIndex(menu, original);
        check(index >= 0, menuId + " option " + original + " should be visible");
        SelfTest.picks(index, -1);
        SelfTest.click(scene, objId);
    }

    static SelfTest.TestUi newUi() { return new SelfTest.TestUi(); }

    public static void main(String[] args) throws Exception {
        try (InputStream in = Case4Test.class.getResourceAsStream("/story/case4.json")) { SelfTest.story = Story.load(in); }
        Story story = SelfTest.story;
        check(story != null, "case4 story loads");
        SelfTest.validate(story);
        check("c4_exterior".equals(story.start), "case4 starts outside the apartment block");
        check("c4_ch5 & !completed_final_puzzle".equals(story.reviewNeeds), "case4 review gate");
        check("c4_ch5".equals(story.evidenceDoneWhen), "case4 evidence retirement gate");
        check(story.scenes.size() == 5, "case4 has five scenes");
        check("rain".equals(story.scenes.get("c4_exterior").weather), "case4 exterior rain weather");
        check("dust".equals(story.scenes.get("c4_entrance").weather), "case4 entrance dust weather");

        for (var d : story.dialogues.entrySet())
            for (var l : d.getValue())
                for (int i = 1; i <= 3; i++)
                    check(l.get(i) != null && !l.get(i).isBlank(), "empty text " + i + " in dialogue " + d.getKey());
        for (var n : story.notes.entrySet()) {
            check(n.getValue().text != null && !n.getValue().text.my.isBlank() && !n.getValue().text.en.isBlank(),
                    "note translations " + n.getKey());
            check(!n.getValue().text.get("ja").isBlank(), "Japanese fallback for note " + n.getKey());
        }
        for (var it : story.items.entrySet()) {
            check(it.getValue().name != null && !it.getValue().name.my.isBlank() && !it.getValue().name.en.isBlank(),
                    "item name translations " + it.getKey());
            check(it.getValue().desc != null && !it.getValue().desc.my.isBlank() && !it.getValue().desc.en.isBlank(),
                    "item description translations " + it.getKey());
        }
        for (Story.Step step : story.guide) {
            check(step.text != null && !step.text.my.isBlank() && !step.text.en.isBlank(), "guide translations");
            check(!step.text.get("ja").isBlank(), "guide Japanese fallback");
        }

        // Alternative ending metadata.
        check(story.altEndings != null && story.altEndings.size() == 1, "case4 has one alternative ending");
        Story.AltEnding alt = story.altEndings.get(0);
        check("c4_incomplete".equals(alt.when), "case4 incomplete condition");
        check("THE MISSING TRUTH".equals(alt.headline), "case4 incomplete headline");
        check(alt.unansweredBoardCounts, "case4 incomplete counts unanswered board questions");
        check(alt.finalWords != null && alt.finalWords.contains("THE CASE IS CLOSED. BUT THE TRUTH REMAINS INCOMPLETE."),
                "case4 incomplete final words");
        GameState altState = new GameState();
        check(story.altEnding(altState) == null, "no alternative ending on a fresh state");
        altState.flags.add("c4_incomplete");
        check(story.altEnding(altState) == alt, "alternative ending matches its flag");

        // Manifest metadata.
        CaseDefinition def = CaseRegistry.get().byId("case4");
        check(def != null, "case4 registered in story/cases.json");
        check(def != null && def.available, "case4 is available in cases.json");
        check(def != null && def.number == 4 && "case4".equals(def.id), "case4 manifest id/number");
        check(def != null && "/story/case4.json".equals(def.file), "case4 manifest file");
        check(def != null && "The First Death".equals(def.title), "case4 manifest title");
        check(def != null && def.description != null && !def.description.isBlank(), "case4 manifest description");
        check(def != null && "Ko Zaw Lin".equals(def.killerName), "case4 killer name");
        check(def != null && "chars/c4_face_zawlin.png".equals(def.killerAsset)
                && Case4Test.class.getResource("/" + def.killerAsset) != null, "case4 killer asset exists");
        check(def != null && "HE CAUSED THE DEATH OF KO AUNG KYAW".equals(def.killerAlias), "case4 killer alias");
        check(def != null && "RESPONSIBLE".equals(def.killerTag), "case4 killer tag");
        check(def != null && "THE TRUTH REVEALED".equals(def.endingHeadline), "case4 ending headline");
        check(def != null && def.finalWords != null && !def.finalWords.isBlank(), "case4 final words");
        CaseDefinition altDef = def.withEnding(alt.headline, alt.finalWords);
        check("THE MISSING TRUTH".equals(altDef.endingHeadline), "withEnding overrides headline");
        check(alt.finalWords.equals(altDef.finalWords("en")) && alt.finalWords.equals(altDef.finalWords),
                "withEnding overrides final words in English");
        check("Ko Zaw Lin".equals(altDef.killerName) && "RESPONSIBLE".equals(altDef.killerTag)
                && "chars/c4_face_zawlin.png".equals(altDef.killerAsset), "withEnding preserves killer metadata");
        check("THE TRUTH REVEALED".equals(def.endingHeadline), "withEnding leaves the manifest untouched");

        // Progressive hints.
        List<ProgressiveHint> hints = HintCatalog.forCase("case4");
        check(hints.size() == 12, "case4 has twelve hint groups, got " + hints.size());
        check(hints.size() == 12 && hints.stream().mapToInt(h -> h.tiers.size()).sum() == 18,
                "case4 has eighteen hint tiers");
        Set<String> hintIds = new HashSet<>();
        Set<String> hintScopes = new HashSet<>();
        var case4State = new GameState();
        for (ProgressiveHint h : hints) {
            check(h.id != null && !h.id.isBlank() && hintIds.add(h.id), "unique hint id " + h.id);
            hintScopes.add(h.scope);
            check(h.title != null && !h.title.my.isBlank() && !h.title.en.isBlank(), "hint title translations " + h.id);
            check(h.title.get("ja").equals(h.title.en), "blank Japanese hint title falls back to English " + h.id);
            check(h.when == null || h.when.isBlank(), "case4 base hint has no extra condition " + h.id);
            check(h.tiers != null && !h.tiers.isEmpty(), "hint tiers present " + h.id);
            int level = 1;
            for (HintTier t : h.tiers) {
                check(t.level == level++, "contiguous hint levels " + h.id);
                check(t.text != null && !t.text.my.isBlank() && !t.text.en.isBlank(), "hint tier translations " + h.id);
                check(t.text.get("ja").equals(t.text.en), "blank Japanese hint tier falls back to English " + h.id);
                check(t.when == null || t.when.isBlank(), "case4 hint tier has no hidden condition " + h.id);
            }
            if ("scene".equals(h.scope)) check(story.scenes.containsKey(h.scene), "hint scene exists " + h.id);
            check(!HintSelector.available(case4State, "case4", h.scope, h.scene).isEmpty(), "hint is available " + h.id);
        }
        Set<String> expectedScopes = Set.of("scene", "puzzle_timeline",
                "detective_board_c4_q1_visitor", "detective_board_c4_q2_meeting", "detective_board_c4_q3_time",
                "detective_board_c4_q4_heard", "detective_board_c4_q5_hidden", "detective_board_c4_q6_responsible");
        check(hintScopes.equals(expectedScopes), "case4 hint scopes, got " + hintScopes);
        check(HintSelector.available(case4State, "case4", "puzzle_timeline", null).size() == 1,
                "timeline puzzle hint resolves");

        // Detective Board questions.
        List<DetectiveBoardScreen.BoardQuestion> board = DetectiveBoardScreen.questionList("case4");
        check(board.size() == 6, "case4 has six board questions, got " + board.size());
        String[] boardIds = {"c4_q1_visitor", "c4_q2_meeting", "c4_q3_time", "c4_q4_heard", "c4_q5_hidden", "c4_q6_responsible"};
        List<List<String>> boardNotes = List.of(
                List.of("c4_cctv", "c4_photo_id"),
                List.of("c4_letter", "c4_torn"),
                List.of("c4_medical", "c4_watch", "c4_timeline"),
                List.of("c4_than", "c4_heard"),
                List.of("c4_photo_id", "c4_paid", "c4_deleted"),
                List.of("c4_confession", "c4_cctv", "c4_timeline"));
        for (int i = 0; i < board.size() && i < boardIds.length; i++) {
            DetectiveBoardScreen.BoardQuestion q = board.get(i);
            check(boardIds[i].equals(q.id), "board question id " + boardIds[i] + ", got " + q.id);
            check(boardNotes.get(i).equals(q.requiredNoteIds), "board notes for " + q.id);
            check(q.title != null && !q.title.my.isBlank() && !q.title.en.isBlank(), "board title " + q.id);
            check(q.title != null && q.title.get("ja").equals(q.title.en), "board title Japanese fallback " + q.id);
            check(q.connectionExplanation != null && !q.connectionExplanation.en.isBlank()
                    && !q.connectionExplanation.my.isBlank(), "board explanation " + q.id);
            check(q.detectiveDeduction != null && !q.detectiveDeduction.en.isBlank()
                    && !q.detectiveDeduction.my.isBlank(), "board deduction " + q.id);
            for (String n : q.requiredNoteIds) check(story.notes.containsKey(n), "board note exists " + n + " for " + q.id);
            check(DetectiveBoardScreen.flagFor(q).equals("detective_board_" + q.id), "board flag " + q.id);
        }
        check(DetectiveBoardScreen.questionList("case1").size() == 5, "case1 board has five questions");
        check(DetectiveBoardScreen.questionList("case2").size() == 4, "case2 board list unchanged");

        // ---------------------------------------------------------------- walkthrough
        var ui = SelfTest.ui = newUi();
        var st = SelfTest.st = new GameState();
        var r = SelfTest.r = new Runner(story, st, ui);
        r.startNewGame();
        check("c4_exterior".equals(st.scene), "starts outside the building");
        check(!r.reviewReady(), "review is not ready at the start");

        SelfTest.click("c4_exterior", "to_entrance");
        check("c4_entrance".equals(st.scene), "entrance reached");
        SelfTest.click("c4_entrance", "stairs");
        SelfTest.click("c4_corridor", "flat4b");
        check("c4_apartment".equals(st.scene), "flat 4B reached");
        check(!r.visible(SelfTest.obj(story, "c4_apartment", "lower")), "lower drawer hidden before chapter 3");
        check(!r.visible(SelfTest.obj(story, "c4_apartment", "bin")), "bin spot hidden before chapter 3");
        check(r.visible(SelfTest.obj(story, "c4_apartment", "lower_stuck")), "stuck lower drawer shown before chapter 3");
        check(r.visible(SelfTest.obj(story, "c4_apartment", "bin_early")), "early bin shown before chapter 3");

        SelfTest.click("c4_apartment", "desk");
        check(st.has("ev_letter") && st.hasNote("c4_letter"), "letter found in desk");
        SelfTest.click("c4_apartment", "drawer");
        check(st.has("ev_key") && st.hasNote("c4_key"), "spare key found in drawer");
        SelfTest.click("c4_apartment", "watch");
        check(st.has("ev_watch") && st.hasNote("c4_watch"), "broken watch found");
        check(!r.visible(SelfTest.obj(story, "c4_apartment", "watch")), "watch spot hidden once taken");
        SelfTest.click("c4_apartment", "photo");
        check(st.has("ev_photo") && st.hasNote("c4_photo"), "photograph found");
        SelfTest.click("c4_apartment", "window");
        check(st.hasNote("c4_window") && !st.flags.contains("c4_ch2"), "window note but chapter 1 not finished yet");
        SelfTest.click("c4_apartment", "door");
        check(st.hasNote("c4_door") && st.flags.contains("c4_ch2"), "chapter 2 opens after inspecting the flat");
        check(r.bgOf(story.scenes.get("c4_apartment")).endsWith("c4_apt_none.jpg"),
                "empty flat background after all three items are removed");

        r.leave();
        check("c4_corridor".equals(st.scene), "back in the fourth floor corridor");
        check(r.visible(SelfTest.obj(story, "c4_corridor", "than")), "Daw Than Than appears in chapter 2");
        Story.Menu thanMenu = story.menus.get("than");
        check(visibleIndex(thanMenu, 1) < 0 && visibleIndex(thanMenu, 3) < 0, "Than's follow-up questions locked at first");
        check(visibleIndex(thanMenu, 2) >= 0 && visibleIndex(thanMenu, 4) >= 0, "Than's locked-question decoys visible");
        ask("c4_corridor", "than", "than", 2);
        check(st.hasNote("c4_than") && !st.hasNote("c4_thud"), "when-question locked before the first answer");
        ask("c4_corridor", "than", "than", 0);
        check(st.hasNote("c4_heard"), "Than heard the argument");
        check(visibleIndex(thanMenu, 1) >= 0, "when-question unlocks after hearing");
        ask("c4_corridor", "than", "than", 1);
        check(st.hasNote("c4_thud"), "time of the thud noted");
        ask("c4_corridor", "than", "than", 3);
        check(st.hasNote("c4_saw"), "man leaving noted");
        ask("c4_corridor", "than", "than", 5);
        check(st.hasNote("c4_visitors"), "visitors note");

        r.leave();
        check("c4_entrance".equals(st.scene), "back at the entrance");
        check(r.visible(SelfTest.obj(story, "c4_entrance", "minhtet")), "Ko Min Htet appears in chapter 2");
        Story.Menu minhtetMenu = story.menus.get("minhtet");
        check(visibleIndex(minhtetMenu, 4) < 0, "Min Htet photo-locked option hidden while carrying the photo");
        check(visibleIndex(minhtetMenu, 5) < 0, "Zaw Lin question locked until photo identified");
        ask("c4_entrance", "minhtet", "minhtet", 1);
        check(st.hasNote("c4_finance"), "financial trouble noted");
        ask("c4_entrance", "minhtet", "minhtet", 0);
        check(st.hasNote("c4_friend"), "friendship noted");
        ask("c4_entrance", "minhtet", "minhtet", 2);
        check(!st.hasNote("c4_quarrel"), "argument question dodged before the receipt");
        SelfTest.drop("c4_entrance", "minhtet", "ev_photo");
        check(st.hasNote("c4_photo_id") && st.flags.contains("shown_ev_photo_minhtet"), "Zaw Lin identified from the photo");
        SelfTest.drop("c4_entrance", "minhtet", "ev_letter");
        check(st.flags.contains("shown_ev_letter_minhtet"), "letter shown to Min Htet");
        SelfTest.drop("c4_entrance", "minhtet", "ev_watch");
        check(!st.flags.contains("shown_ev_watch_minhtet"), "wrong item gives no evidence flag at Min Htet");
        check(visibleIndex(minhtetMenu, 5) >= 0, "Zaw Lin question unlocked");
        ask("c4_entrance", "minhtet", "minhtet", 5);
        check(st.hasNote("c4_photo_id"), "Zaw Lin question asks without losing the note");

        Story.Menu basoeMenu = story.menus.get("basoe");
        check(visibleIndex(basoeMenu, 1) < 0 && visibleIndex(basoeMenu, 4) < 0 && visibleIndex(basoeMenu, 6) < 0,
                "Ba Soe's follow-up questions locked before evidence");
        check(visibleIndex(basoeMenu, 5) >= 0, "Ba Soe's locked hide-question visible first");
        ask("c4_entrance", "basoe", "basoe", 0);
        check(st.hasNote("c4_spare"), "spare key access noted");
        ask("c4_entrance", "basoe", "basoe", 2);
        check(st.flags.contains("c4_cctv_told"), "CCTV mentioned");
        ask("c4_entrance", "basoe", "basoe", 3);
        check(!st.hasNote("c4_paid"), "visitor question answered vaguely before proof");
        ask("c4_entrance", "basoe", "basoe", 5);
        check(!st.hasNote("c4_cctv"), "hidden visitor answer locked before the footage is named");
        SelfTest.drop("c4_entrance", "basoe", "ev_key");
        check(st.hasNote("c4_keyreturned") && st.flags.contains("shown_ev_key_basoe"), "key returned at 6 PM noted");
        check(visibleIndex(basoeMenu, 1) >= 0, "key-return question visible after the key");
        ask("c4_entrance", "basoe", "basoe", 1);
        check(st.hasNote("c4_keyreturned"), "key return question answered");
        SelfTest.click("c4_entrance", "monitor");
        check(st.has("ev_cctv") && st.hasNote("c4_cctv") && st.flags.contains("c4_gap_seen"),
                "CCTV footage obtained once photo is identified");
        SelfTest.click("c4_entrance", "monitor");
        check(st.has("ev_cctv") && st.hasNote("c4_cctv"), "re-checking the monitor is harmless");
        SelfTest.drop("c4_entrance", "basoe", "ev_cctv");
        check(st.hasNote("c4_paid") && st.flags.contains("shown_ev_cctv_basoe"), "bribe noted from footage");
        ask("c4_entrance", "basoe", "basoe", 4);
        check(st.hasNote("c4_paid"), "hiding the visitor info admitted");
        check(!st.flags.contains("c4_ch3"), "chapter 3 still waits for the deleted footage question");
        ask("c4_entrance", "basoe", "basoe", 6);
        check(st.hasNote("c4_deleted") && st.flags.contains("c4_ch3"), "deleted footage admitted, chapter 3 opens");
        check(ui.log.contains("[toast] CHAPTER 03 - THE HIDDEN TRUTH"), "chapter 3 toast shown");

        SelfTest.click("c4_entrance", "stairs");
        SelfTest.click("c4_corridor", "flat4b");
        check(r.visible(SelfTest.obj(story, "c4_apartment", "lower")) && r.visible(SelfTest.obj(story, "c4_apartment", "bin")),
                "lower drawer and bin appear in chapter 3");
        check(!r.visible(SelfTest.obj(story, "c4_apartment", "lower_stuck"))
                && !r.visible(SelfTest.obj(story, "c4_apartment", "bin_early")), "early flat spots hidden in chapter 3");
        SelfTest.click("c4_apartment", "bin");
        check(st.has("ev_receipt") && st.hasNote("c4_receipt"), "tea-shop receipt found");
        SelfTest.click("c4_apartment", "lower");
        check(st.has("ev_torn") && st.hasNote("c4_torn"), "torn meeting note found");
        r.leave();
        r.leave();
        check("c4_entrance".equals(st.scene), "back at the entrance with the receipt");
        SelfTest.drop("c4_entrance", "minhtet", "ev_receipt");
        check(st.hasNote("c4_quarrel") && st.flags.contains("shown_ev_receipt_minhtet"), "argument receipt identified");
        ask("c4_entrance", "minhtet", "minhtet", 2);
        check(st.hasNote("c4_quarrel"), "Min Htet admits the quarrel");
        r.leave();
        check("c4_exterior".equals(st.scene), "back outside");
        check(r.visible(SelfTest.obj(story, "c4_exterior", "to_office")), "office route opens in chapter 3");
        SelfTest.click("c4_exterior", "to_office");
        check("c4_office".equals(st.scene), "investigation room reached");
        SelfTest.click("c4_office", "medfile");
        check(st.has("ev_medical") && st.hasNote("c4_medical"), "medical file read");
        SelfTest.click("c4_office", "corkboard");
        check(ui.log.contains("[puzzle] timeline"), "timeline puzzle opened");
        check(st.hasNote("c4_timeline") && st.flags.contains("c4_ch4"), "timeline solved, chapter 4 opens");

        check(r.visible(SelfTest.obj(story, "c4_office", "zawlin")), "Ko Zaw Lin appears in chapter 4");
        Story.Menu zawlinMenu = story.menus.get("zawlin");
        check(visibleIndex(zawlinMenu, 1) >= 0 && visibleIndex(zawlinMenu, 12) < 0, "Zaw Lin locked questions visible before evidence");
        SelfTest.drop("c4_office", "zawlin", "ev_cctv");
        SelfTest.drop("c4_office", "zawlin", "ev_torn");
        SelfTest.drop("c4_office", "zawlin", "ev_watch");
        SelfTest.drop("c4_office", "zawlin", "ev_medical");
        check(st.flags.containsAll(Set.of("c4_zl_cctv", "c4_zl_torn", "c4_zl_watch", "c4_zl_med")),
                "all four key exhibits shown to Zaw Lin");
        SelfTest.drop("c4_office", "zawlin", "ev_key");
        check(!st.flags.contains("shown_ev_key_zawlin") && !st.flags.contains("c4_zl_key"),
                "wrong item gives no evidence flag at Zaw Lin");
        check(visibleIndex(zawlinMenu, 1) < 0 && visibleIndex(zawlinMenu, 4) < 0
                && visibleIndex(zawlinMenu, 10) < 0 && visibleIndex(zawlinMenu, 11) < 0,
                "Zaw Lin decoys hidden after evidence");
        check(visibleIndex(zawlinMenu, 6) >= 0 && visibleIndex(zawlinMenu, 8) >= 0,
                "Zaw Lin later decoys visible while their questions are unproven");
        ask("c4_office", "zawlin", "zawlin", 0);
        check(st.flags.contains("c4_zq1"), "why he visited answered");
        check(visibleIndex(zawlinMenu, 7) >= 0 && visibleIndex(zawlinMenu, 9) >= 0, "more questions unlocked");
        check(visibleIndex(zawlinMenu, 8) < 0, "why-he-hid decoy hidden after first answer");
        ask("c4_office", "zawlin", "zawlin", 2);
        check(st.flags.contains("c4_zq2"), "relationship answered");
        ask("c4_office", "zawlin", "zawlin", 3);
        check(st.flags.contains("c4_zq3"), "argument answered");
        check(visibleIndex(zawlinMenu, 6) < 0, "ledger decoy hidden after argument answered");
        ask("c4_office", "zawlin", "zawlin", 5);
        check(st.flags.contains("c4_zq4"), "ledger answered");
        ask("c4_office", "zawlin", "zawlin", 7);
        check(st.flags.contains("c4_zq5"), "hidden visit answered");
        ask("c4_office", "zawlin", "zawlin", 9);
        check(st.flags.contains("c4_zq6"), "after the meeting answered");
        check(visibleIndex(zawlinMenu, 12) >= 0, "final confrontation unlocked");
        ask("c4_office", "zawlin", "zawlin", 12);
        check(st.hasNote("c4_confession") && st.flags.contains("c4_confessed") && st.flags.contains("c4_ch5"),
                "Zaw Lin confesses, chapter 5 opens");
        check(st.has("ev_cctv") && st.bar().isEmpty(), "evidence filed in the notebook once the case evidence is done");
        SelfTest.click("c4_office", "zawlin");
        check(st.flags.contains("c4_confessed"), "post-confession click is harmless");
        check(r.reviewReady(), "review is ready after chapter 5");
        check(story.altEnding(st) == null, "true-ending state has no alternative ending flag");
        for (DetectiveBoardScreen.BoardQuestion q : board)
            for (String n : q.requiredNoteIds) check(st.hasNote(n), "walkthrough collected board note " + n);

        // Save / reload round trip and resume.
        String saved = st.toJson();
        GameState loaded = GameState.fromJson(saved);
        check(loaded.flags.equals(st.flags) && loaded.inventory.equals(st.inventory)
                && loaded.notes.equals(st.notes) && loaded.used.equals(st.used) && loaded.history.equals(st.history)
                && "c4_office".equals(loaded.scene), "case4 save/reload round trip");
        SelfTest.TestUi resumeUi = new SelfTest.TestUi();
        GameState resumed = GameState.fromJson(saved);
        Runner resumedRunner = new Runner(story, resumed, resumeUi);
        resumedRunner.resume();
        check("c4_office".equals(resumeUi.scene), "case4 resume returns to the saved room");
        check(resumed.bar().isEmpty(), "case4 resume keeps completed evidence filed");
        check(resumedRunner.reviewReady(), "case4 resumed save is ready for review");

        // True ending, starting from a reloaded save.
        SelfTest.TestUi trueUi = new SelfTest.TestUi();
        GameState trueState = GameState.fromJson(saved);
        Runner trueRunner = new Runner(story, trueState, trueUi);
        trueUi.choicePicks.add(0);
        trueUi.choicePicks.add(0);
        trueRunner.startReview();
        check(trueUi.ended && trueState.flags.contains("case_done"), "case4 true ending reached");
        check(trueState.flags.contains("completed_final_puzzle") && trueState.flags.contains("c4_board_done"),
                "case4 true ending marks puzzle and board solved");
        check(!trueState.flags.contains("c4_incomplete") && story.altEnding(trueState) == null,
                "case4 true ending shows the normal ending");
        check(!trueRunner.reviewReady(), "case4 review closes after the ending");

        // Wrong suspect: case stays open, then the true ending is still reachable.
        SelfTest.TestUi wrongUi = new SelfTest.TestUi();
        GameState wrongState = GameState.fromJson(saved);
        Runner wrongRunner = new Runner(story, wrongState, wrongUi);
        wrongUi.choicePicks.add(0);
        wrongUi.choicePicks.add(2);
        wrongRunner.startReview();
        check(!wrongUi.ended, "wrong suspect does not close case 4");
        check(!wrongState.flags.contains("completed_final_puzzle") && wrongState.flags.contains("c4_board_done"),
                "wrong suspect keeps the board and the case open");
        check(wrongRunner.reviewReady(), "review still available after the wrong verdict");
        wrongUi.choicePicks.add(0);
        wrongRunner.startReview();
        check(wrongUi.ended && wrongState.flags.contains("completed_final_puzzle")
                && !wrongState.flags.contains("c4_incomplete"), "correct verdict after the wrong suspect reaches true ending");

        // Incomplete verdict (both suspects equally responsible).
        SelfTest.TestUi incUi = new SelfTest.TestUi();
        GameState incState = GameState.fromJson(saved);
        Runner incRunner = new Runner(story, incState, incUi);
        incUi.choicePicks.add(0);
        incUi.choicePicks.add(1);
        incRunner.startReview();
        check(incUi.ended && incState.flags.contains("completed_final_puzzle")
                && incState.flags.contains("c4_incomplete"), "case4 incomplete verdict reaches the alternative ending");
        Story.AltEnding incAlt = story.altEnding(incState);
        check(incAlt != null && "THE MISSING TRUTH".equals(incAlt.headline) && incAlt.unansweredBoardCounts,
                "case4 incomplete state selects THE MISSING TRUTH");

        // Close the case early: incomplete ending.
        SelfTest.TestUi earlyUi = new SelfTest.TestUi();
        GameState earlyState = GameState.fromJson(saved);
        Runner earlyRunner = new Runner(story, earlyState, earlyUi);
        earlyUi.choicePicks.add(1);
        earlyUi.choicePicks.add(0);
        earlyRunner.startReview();
        check(earlyUi.ended && earlyState.flags.contains("completed_final_puzzle")
                && earlyState.flags.contains("c4_incomplete"), "closing early with an incomplete case reaches the alternative ending");
        check(!earlyState.flags.contains("c4_board_done"), "closing early leaves the board undone");
        check(story.altEnding(earlyState) == incAlt, "early incomplete state selects THE MISSING TRUTH");

        // Not yet / keep working keeps the case open, then the true ending works.
        SelfTest.TestUi waitUi = new SelfTest.TestUi();
        GameState waitState = GameState.fromJson(saved);
        Runner waitRunner = new Runner(story, waitState, waitUi);
        waitUi.choicePicks.add(2);
        waitRunner.startReview();
        check(!waitUi.ended && !waitState.flags.contains("completed_final_puzzle"), "not yet keeps case 4 open");
        waitUi.choicePicks.add(1);
        waitUi.choicePicks.add(1);
        waitRunner.startReview();
        check(!waitUi.ended && !waitState.flags.contains("completed_final_puzzle"), "closing early and waiting keeps case 4 open");
        waitUi.choicePicks.add(0);
        waitUi.choicePicks.add(0);
        waitRunner.startReview();
        check(waitUi.ended && waitState.flags.contains("completed_final_puzzle")
                && !waitState.flags.contains("c4_incomplete"), "case 4 true ending still works after waiting");

        System.out.println(SelfTest.errors == 0 ? "ALL CASE 4 CHECKS PASSED" : SelfTest.errors + " CHECK(S) FAILED");
        if (SelfTest.errors > 0) System.exit(1);
    }
}
