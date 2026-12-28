package game.engine;

import game.content.CaseDefinition;
import game.content.CaseRegistry;
import game.ui.DetectiveBoardScreen;

import java.io.InputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Headless check of Case 5 (The Second Precept): references, hints, walkthrough, endings, board and save/reload. */
public final class Case5Test {
    static void check(boolean ok, String msg) { SelfTest.check(ok, msg); }

    public static void main(String[] args) throws Exception {
        try (InputStream in = Case5Test.class.getResourceAsStream("/story/case5.json")) { SelfTest.story = Story.load(in); }
        Story story = SelfTest.story;
        check(story != null, "case5 story loads");
        SelfTest.validate(story);
        check("c5_exterior".equals(story.start), "case5 starts outside the gallery");
        check("c5_ch5 & !completed_final_puzzle".equals(story.reviewNeeds), "case5 review gate");
        check("c5_ch5".equals(story.evidenceDoneWhen), "case5 evidence retirement gate");
        check(story.scenes.size() == 5, "case5 has five scenes");
        check("fireflies".equals(story.scenes.get("c5_exterior").weather), "case5 exterior fireflies weather");

        for (var d : story.dialogues.entrySet())
            for (var l : d.getValue())
                for (int i = 1; i <= 3; i++)
                    check(l.get(i) != null && !l.get(i).isBlank(), "empty text " + i + " in dialogue " + d.getKey());
        for (var n : story.notes.entrySet()) {
            check(n.getValue().text != null && !n.getValue().text.my.isBlank() && !n.getValue().text.en.isBlank(),
                    "note translations " + n.getKey());
            check(n.getValue().text.get("ja").equals(n.getValue().text.en), "Japanese fallback for note " + n.getKey());
        }
        for (var it : story.items.entrySet()) {
            check(it.getValue().name != null && !it.getValue().name.my.isBlank() && !it.getValue().name.en.isBlank(),
                    "item name translations " + it.getKey());
            check(it.getValue().name.get("ja").equals(it.getValue().name.en), "item name Japanese fallback " + it.getKey());
            check(it.getValue().desc != null && !it.getValue().desc.my.isBlank() && !it.getValue().desc.en.isBlank(),
                    "item description translations " + it.getKey());
            check(it.getValue().desc.get("ja").equals(it.getValue().desc.en), "item description Japanese fallback " + it.getKey());
        }
        for (Story.Step step : story.guide) {
            check(step.text != null && !step.text.my.isBlank() && !step.text.en.isBlank(), "guide translations");
            check(step.text.get("ja").equals(step.text.en), "guide Japanese fallback");
        }

        // Alternative ending metadata.
        check(story.altEndings != null && story.altEndings.size() == 1, "case5 has one alternative ending");
        Story.AltEnding alt = story.altEndings.get(0);
        check("c5_incomplete".equals(alt.when), "case5 incomplete condition");
        check("HALF THE TRUTH".equals(alt.headline), "case5 incomplete headline");
        check(alt.unansweredBoardCounts, "case5 incomplete counts unanswered board questions");
        check(alt.finalWords != null && alt.finalWords.contains("THE PICTURE CAME BACK. THE TRUTH DID NOT."),
                "case5 incomplete final words");
        GameState altState = new GameState();
        check(story.altEnding(altState) == null, "no alternative ending on a fresh state");
        altState.flags.add("c5_incomplete");
        check(story.altEnding(altState) == alt, "alternative ending matches its flag");

        // Manifest metadata.
        CaseDefinition def = CaseRegistry.get().byId("case5");
        check(def != null, "case5 registered in story/cases.json");
        check(def != null && def.available, "case5 is available in cases.json");
        check(def != null && def.number == 5 && "case5".equals(def.id), "case5 manifest id/number");
        check(def != null && "/story/case5.json".equals(def.file), "case5 manifest file");
        check(def != null && "The Second Precept".equals(def.title), "case5 manifest title");
        check(def != null && def.description != null && !def.description.isBlank(), "case5 manifest description");
        check(def != null && "Ko Thura".equals(def.killerName), "case5 killer name");
        check(def != null && "chars/c5_face_curator.png".equals(def.killerAsset)
                && Case5Test.class.getResource("/" + def.killerAsset) != null, "case5 killer asset exists");
        check(def != null && "HE TOOK WHAT WAS NOT GIVEN".equals(def.killerAlias), "case5 killer alias");
        check(def != null && "RESPONSIBLE".equals(def.killerTag), "case5 killer tag");
        check(def != null && "THE TRUTH REVEALED".equals(def.endingHeadline), "case5 ending headline");
        check(def != null && def.finalWords != null && !def.finalWords.isBlank(), "case5 final words");
        CaseDefinition altDef = def.withEnding(alt.headline, alt.finalWords);
        check("HALF THE TRUTH".equals(altDef.endingHeadline), "withEnding overrides headline");
        check(alt.finalWords.equals(altDef.finalWords("en")) && alt.finalWords.equals(altDef.finalWords),
                "withEnding overrides final words in English");
        check("Ko Thura".equals(altDef.killerName) && "RESPONSIBLE".equals(altDef.killerTag)
                && "chars/c5_face_curator.png".equals(altDef.killerAsset), "withEnding preserves killer metadata");
        check("THE TRUTH REVEALED".equals(def.endingHeadline), "withEnding leaves the manifest untouched");

        // Progressive hints.
        List<ProgressiveHint> hints = HintCatalog.forCase("case5");
        check(hints.size() == 13, "case5 has thirteen hint groups, got " + hints.size());
        check(hints.size() == 13 && hints.stream().mapToInt(h -> h.tiers.size()).sum() == 19,
                "case5 has nineteen hint tiers");
        Set<String> hintIds = new HashSet<>();
        Set<String> hintScopes = new HashSet<>();
        var case5State = new GameState();
        for (ProgressiveHint h : hints) {
            check(h.id != null && !h.id.isBlank() && hintIds.add(h.id), "unique hint id " + h.id);
            hintScopes.add(h.scope);
            check(h.title != null && !h.title.my.isBlank() && !h.title.en.isBlank(), "hint title translations " + h.id);
            check(h.title.get("ja").equals(h.title.en), "blank Japanese hint title falls back to English " + h.id);
            check(h.when == null || h.when.isBlank(), "case5 base hint has no extra condition " + h.id);
            check(h.tiers != null && !h.tiers.isEmpty(), "hint tiers present " + h.id);
            int level = 1;
            for (HintTier t : h.tiers) {
                check(t.level == level++, "contiguous hint levels " + h.id);
                check(t.text != null && !t.text.my.isBlank() && !t.text.en.isBlank(), "hint tier translations " + h.id);
                check(t.text.get("ja").equals(t.text.en), "blank Japanese hint tier falls back to English " + h.id);
                check(t.when == null || t.when.isBlank(), "case5 hint tier has no hidden condition " + h.id);
            }
            if ("scene".equals(h.scope)) check(story.scenes.containsKey(h.scene), "hint scene exists " + h.id);
            check(!HintSelector.available(case5State, "case5", h.scope, h.scene).isEmpty(), "hint is available " + h.id);
        }
        Set<String> expectedScopes = Set.of("scene", "puzzle_timeline", "puzzle_method",
                "detective_board_c5_q1_who", "detective_board_c5_q2_how", "detective_board_c5_q3_chance",
                "detective_board_c5_q4_when", "detective_board_c5_q5_why", "detective_board_c5_q6_lie");
        check(hintScopes.equals(expectedScopes), "case5 hint scopes, got " + hintScopes);
        check(HintSelector.available(case5State, "case5", "puzzle_timeline", null).size() == 1,
                "timeline puzzle hint resolves");
        check(HintSelector.available(case5State, "case5", "puzzle_method", null).size() == 1,
                "method puzzle hint resolves");

        // Detective Board questions.
        List<DetectiveBoardScreen.BoardQuestion> board = DetectiveBoardScreen.questionList("case5");
        check(board.size() == 6, "case5 has six board questions, got " + board.size());
        String[] boardIds = {"c5_q1_who", "c5_q2_how", "c5_q3_chance", "c5_q4_when", "c5_q5_why", "c5_q6_lie"};
        List<List<String>> boardNotes = List.of(
                List.of("c5_record7", "c5_handles"),
                List.of("c5_seal_cut", "c5_turnbuttons", "c5_found"),
                List.of("c5_guard_absent", "c5_cctv_all"),
                List.of("c5_round8", "c5_timeline"),
                List.of("c5_letter", "c5_thura_offer"),
                List.of("c5_statement", "c5_register_blank", "c5_cctv_all"));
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

        // ---------------------------------------------------------------- walkthrough
        var ui = SelfTest.ui = new SelfTest.TestUi();
        var st = SelfTest.st = new GameState();
        var r = SelfTest.r = new Runner(story, st, ui);
        r.startNewGame();
        check("c5_exterior".equals(st.scene), "starts outside the gallery");
        check(!r.reviewReady(), "review is not ready at the start");
        check(!r.visible(SelfTest.obj(story, "c5_exterior", "to_station")), "station route hidden before chapter 5");
        check(r.visible(SelfTest.obj(story, "c5_exterior", "owner")), "owner visible outside before chapter 2");

        SelfTest.click("c5_exterior", "door");
        check("c5_exterior".equals(st.scene) && !st.flags.contains("c5_met_owner"), "gallery door waits until the owner is met");
        SelfTest.click("c5_exterior", "owner");
        check(st.flags.contains("c5_met_owner"), "owner met");
        SelfTest.click("c5_exterior", "door");
        check("c5_hall".equals(st.scene), "main hall reached");
        check(ui.log.contains("[toast] CHAPTER 01 - THE MISSING MASTERPIECE"), "chapter 1 toast shown");
        check(!r.visible(SelfTest.obj(story, "c5_hall", "guard"))
                && !r.visible(SelfTest.obj(story, "c5_hall", "owner"))
                && !r.visible(SelfTest.obj(story, "c5_hall", "collector")), "witnesses hidden until chapter 2");
        SelfTest.click("c5_hall", "to_office");
        check("c5_hall".equals(st.scene), "office locked in chapter 1");

        SelfTest.click("c5_hall", "frame");
        check(st.has("ev_frame") && st.hasNote("c5_frame"), "empty frame noted");
        check(r.bgOf(story.scenes.get("c5_hall")).endsWith("c5_hall_sr.jpg"), "frame state background before seal/register");
        SelfTest.click("c5_hall", "seal");
        check(st.has("ev_seal") && st.hasNote("c5_sealfound"), "torn seal found");
        check(!r.visible(SelfTest.obj(story, "c5_hall", "seal")), "seal spot hidden once taken");
        check(r.bgOf(story.scenes.get("c5_hall")).endsWith("c5_hall_r.jpg"), "frame state background after seal");
        SelfTest.click("c5_hall", "desk");
        check(st.has("ev_register") && st.hasNote("c5_regsheet"), "register note found");
        check(st.flags.contains("c5_ch2") && ui.log.contains("[toast] CHAPTER 02 - PEOPLE BEHIND THE GALLERY"),
                "chapter 2 opens after inspecting the hall");
        check(r.bgOf(story.scenes.get("c5_hall")).endsWith("c5_hall_none.jpg"),
                "empty hall background after all three chapter 1 items are removed");

        // Chapter 2 witnesses.
        Story.Menu guardMenu = story.menus.get("guard");
        check(Case4Test.visibleIndex(guardMenu, 4) < 0, "guard's chapter 4 question hidden early");
        Case4Test.ask("c5_hall", "guard", "guard", 0);
        check(st.has("ev_cctv") && st.hasNote("c5_cctv_all"), "camera footage noted from guard");
        Case4Test.ask("c5_hall", "guard", "guard", 1);
        check(st.hasNote("c5_round8") && st.hasNote("c5_cctv_all"), "8 o'clock round noted");
        Case4Test.ask("c5_hall", "guard", "guard", 2);
        check(!st.hasNote("c5_guard_absent"), "leaving post only admitted with footage");
        Case4Test.ask("c5_hall", "guard", "guard", 3);
        SelfTest.drop("c5_hall", "guard", "ev_cctv");
        check(st.hasNote("c5_guard_absent") && st.flags.contains("shown_ev_cctv_guard"), "guard's absence noted from CCTV");
        Case4Test.ask("c5_hall", "guard", "guard", 2);
        check(st.hasNote("c5_guard_absent"), "guard confirms leaving post once footage shown");

        Story.Menu ownerMenu = story.menus.get("owner");
        check(Case4Test.visibleIndex(ownerMenu, 3) < 0, "owner's certificate question hidden before chapter 4");
        Case4Test.ask("c5_hall", "owner", "owner", 0);
        check(st.hasNote("c5_value"), "painting value noted");
        Case4Test.ask("c5_hall", "owner", "owner", 1);
        check(st.hasNote("c5_keys"), "frame protection noted");
        Case4Test.ask("c5_hall", "owner", "owner", 2);
        check(st.hasNote("c5_owner_claim"), "owner claim noted");
        Case4Test.ask("c5_hall", "owner", "owner", 4);
        check(st.hasNote("c5_owner_claim"), "owner knowledge answer heard");

        Story.Menu collectorMenu = story.menus.get("collector");
        Case4Test.ask("c5_hall", "collector", "collector", 0);
        check(st.hasNote("c5_visit"), "collector visit noted");
        Case4Test.ask("c5_hall", "collector", "collector", 1);
        Case4Test.ask("c5_hall", "collector", "collector", 2);
        check(!st.hasNote("c5_thura_offer"), "offer only admitted with the letter");

        SelfTest.click("c5_hall", "to_office");
        check("c5_office".equals(st.scene), "gallery office reached in chapter 2");
        Story.Menu curatorMenu = story.menus.get("curator");
        check(Case4Test.visibleIndex(curatorMenu, 3) < 0, "curator's final confrontation hidden early");
        Case4Test.ask("c5_office", "curator", "curator", 0);
        check(st.hasNote("c5_statement"), "curator statement noted");
        Case4Test.ask("c5_office", "curator", "curator", 1);
        check(st.hasNote("c5_handles"), "handling duty noted");
        Case4Test.ask("c5_office", "curator", "curator", 2);
        check(st.hasNote("c5_theory"), "curator theory noted");

        Case4Test.ask("c5_office", "restorer", "restorer", 1);
        check(st.hasNote("c5_parcel"), "restorer parcel noted");
        Case4Test.ask("c5_office", "restorer", "restorer", 2);
        check(st.hasNote("c5_turnbuttons"), "turn-button method noted");
        check(!st.flags.contains("c5_ch3"), "chapter 3 waits for the seal examination");
        SelfTest.drop("c5_office", "restorer", "ev_seal");
        check(st.hasNote("c5_seal_cut") && st.flags.contains("shown_ev_seal_restorer"), "cut seal noted");
        check(st.flags.contains("c5_ch3") && ui.log.contains("[toast] CHAPTER 03 - WHAT WAS TAKEN?"),
                "chapter 3 opens after all witness notes");

        // Chapter 3: inventory, receipt, timeline, hidden painting, certificate and letter.
        SelfTest.click("c5_office", "cabinet");
        check(st.has("ev_inventory") && st.hasNote("c5_record7"), "inventory record found");
        SelfTest.click("c5_office", "to_storage");
        check("c5_storage".equals(st.scene), "storage room reached");
        SelfTest.click("c5_storage", "table");
        check(st.has("ev_repair") && st.hasNote("c5_receipt"), "repair receipt found");
        r.leave();
        check("c5_office".equals(st.scene), "back in the office");
        SelfTest.click("c5_office", "papers");
        check(ui.log.contains("[puzzle] timeline"), "timeline puzzle opened");
        check(st.hasNote("c5_timeline"), "timeline noted");
        SelfTest.click("c5_office", "to_storage");
        SelfTest.click("c5_storage", "covered");
        check(ui.log.contains("[puzzle] c5_method"), "method puzzle opened");
        check(st.hasNote("c5_found"), "painting found under the sheet");
        check(!st.flags.contains("c5_ch4"), "chapter 4 still waits for certificate and letter");
        r.leave();
        SelfTest.click("c5_office", "chest");
        check(st.has("ev_cert") && st.hasNote("c5_cert"), "certificate found");
        check(!st.flags.contains("c5_ch4"), "chapter 4 still waits for the letter");
        SelfTest.click("c5_office", "drawer");
        check(st.has("ev_letter") && st.hasNote("c5_letter"), "curator letter found");
        check(st.flags.contains("c5_ch4") && ui.log.contains("[toast] CHAPTER 04 - THE FALSE STORY"),
                "chapter 4 opens after certificate and letter");

        // Chapter 4: confront the curator.
        check(Case4Test.visibleIndex(curatorMenu, 3) < 0, "final confrontation still locked before exhibits");
        SelfTest.drop("c5_office", "curator", "ev_cctv");
        SelfTest.drop("c5_office", "curator", "ev_inventory");
        SelfTest.drop("c5_office", "curator", "ev_letter");
        check(st.flags.containsAll(Set.of("c5_t_cctv", "c5_t_inv", "c5_t_letter")),
                "all three exhibits shown to the curator");
        SelfTest.drop("c5_office", "restorer", "ev_inventory");
        check(st.hasNote("c5_no_repair") && st.flags.contains("shown_ev_inventory_restorer"),
                "restorer denies the Monday repair");
        check(Case4Test.visibleIndex(curatorMenu, 3) < 0, "final confrontation waits for the collector and guard");
        r.leave();
        check("c5_hall".equals(st.scene), "back in the hall");
        SelfTest.drop("c5_hall", "collector", "ev_letter");
        check(st.hasNote("c5_thura_offer") && st.flags.contains("shown_ev_letter_collector"), "collector's offer noted");
        check(Case4Test.visibleIndex(guardMenu, 4) >= 0, "guard's chapter 4 question now visible");
        Case4Test.ask("c5_hall", "guard", "guard", 4);
        check(st.hasNote("c5_register_blank"), "blank register line noted");
        check(Case4Test.visibleIndex(curatorMenu, 3) >= 0, "final confrontation unlocked");
        SelfTest.click("c5_hall", "to_office");
        Case4Test.ask("c5_office", "curator", "curator", 3);
        check(st.flags.contains("c5_ch5") && ui.log.contains("[toast] CHAPTER 05 - THE FINAL DEDUCTION"),
                "curator confronted, chapter 5 opens");
        check(st.bar().isEmpty(), "evidence filed in the notebook once the case evidence is done");
        check(st.has("ev_cctv") && st.has("ev_letter"), "filed evidence stays in the notebook inventory");
        check(r.reviewReady(), "review is ready after chapter 5");
        check(story.altEnding(st) == null, "true-ending state has no alternative ending flag");
        for (DetectiveBoardScreen.BoardQuestion q : board)
            for (String n : q.requiredNoteIds) check(st.hasNote(n), "walkthrough collected board note " + n);

        // Reach the investigation room and save there.
        r.leave();
        check("c5_hall".equals(st.scene), "back in the hall after chapter 5");
        r.leave();
        check("c5_exterior".equals(st.scene), "back outside after chapter 5");
        check(r.visible(SelfTest.obj(story, "c5_exterior", "to_station")), "station route visible after chapter 5");
        SelfTest.click("c5_exterior", "to_station");
        check("c5_station".equals(st.scene), "investigation room reached");

        // Save / reload round trip and resume.
        String saved = st.toJson();
        GameState loaded = GameState.fromJson(saved);
        check(loaded.flags.equals(st.flags) && loaded.inventory.equals(st.inventory)
                && loaded.notes.equals(st.notes) && loaded.used.equals(st.used) && loaded.history.equals(st.history)
                && "c5_station".equals(loaded.scene), "case5 save/reload round trip");
        SelfTest.TestUi resumeUi = new SelfTest.TestUi();
        GameState resumed = GameState.fromJson(saved);
        Runner resumedRunner = new Runner(story, resumed, resumeUi);
        resumedRunner.resume();
        check("c5_station".equals(resumeUi.scene), "case5 resume returns to the saved room");
        check(resumed.bar().isEmpty(), "case5 resume keeps completed evidence filed");
        check(resumedRunner.reviewReady(), "case5 resumed save is ready for review");

        // True ending, starting from a reloaded save.
        SelfTest.TestUi trueUi = new SelfTest.TestUi();
        GameState trueState = GameState.fromJson(saved);
        Runner trueRunner = new Runner(story, trueState, trueUi);
        trueUi.choicePicks.add(0);
        trueUi.choicePicks.add(0);
        trueRunner.startReview();
        check(trueUi.ended && trueState.flags.contains("case_done"), "case5 true ending reached");
        check(trueState.flags.contains("completed_final_puzzle") && trueState.flags.contains("c5_board_done"),
                "case5 true ending marks puzzle and board solved");
        check(!trueState.flags.contains("c5_incomplete") && story.altEnding(trueState) == null,
                "case5 true ending shows the normal ending");
        check(!trueRunner.reviewReady(), "case5 review closes after the ending");

        // Incomplete verdicts: each alternative suspect.
        for (int pick = 1; pick <= 3; pick++) {
            SelfTest.TestUi incUi = new SelfTest.TestUi();
            GameState incState = GameState.fromJson(saved);
            Runner incRunner = new Runner(story, incState, incUi);
            incUi.choicePicks.add(0);
            incUi.choicePicks.add(pick);
            incRunner.startReview();
            check(incUi.ended && incState.flags.contains("completed_final_puzzle")
                    && incState.flags.contains("c5_incomplete") && incState.flags.contains("c5_board_done"),
                    "case5 incomplete verdict " + pick + " reaches the alternative ending");
            Story.AltEnding incAlt = story.altEnding(incState);
            check(incAlt != null && "HALF THE TRUTH".equals(incAlt.headline) && incAlt.unansweredBoardCounts,
                    "case5 incomplete state selects HALF THE TRUTH");
        }

        // Close the case early: incomplete ending.
        SelfTest.TestUi earlyUi = new SelfTest.TestUi();
        GameState earlyState = GameState.fromJson(saved);
        Runner earlyRunner = new Runner(story, earlyState, earlyUi);
        earlyUi.choicePicks.add(1);
        earlyUi.choicePicks.add(0);
        earlyRunner.startReview();
        check(earlyUi.ended && earlyState.flags.contains("completed_final_puzzle")
                && earlyState.flags.contains("c5_incomplete"), "closing early reaches the alternative ending");
        check(!earlyState.flags.contains("c5_board_done"), "closing early leaves the board undone");
        check(story.altEnding(earlyState) == alt, "early incomplete state selects HALF THE TRUTH");

        // Wait paths keep the case open, then the true ending still works.
        SelfTest.TestUi waitUi = new SelfTest.TestUi();
        GameState waitState = GameState.fromJson(saved);
        Runner waitRunner = new Runner(story, waitState, waitUi);
        waitUi.choicePicks.add(2);
        waitRunner.startReview();
        check(!waitUi.ended && waitState.flags.contains("c5_waited")
                && !waitState.flags.contains("completed_final_puzzle"), "not yet keeps case 5 open");
        waitUi.choicePicks.add(1);
        waitUi.choicePicks.add(1);
        waitRunner.startReview();
        check(!waitUi.ended && !waitState.flags.contains("completed_final_puzzle"),
                "closing early and waiting keeps case 5 open");
        waitUi.choicePicks.add(0);
        waitUi.choicePicks.add(0);
        waitRunner.startReview();
        check(waitUi.ended && waitState.flags.contains("completed_final_puzzle")
                && !waitState.flags.contains("c5_incomplete"), "case 5 true ending still works after waiting");

        System.out.println(SelfTest.errors == 0 ? "ALL CASE 5 CHECKS PASSED" : SelfTest.errors + " CHECK(S) FAILED");
        if (SelfTest.errors > 0) System.exit(1);
    }
}
