package game.engine;

import game.content.CaseDefinition;
import game.content.CaseRegistry;
import game.ui.DetectiveBoardScreen;

import java.io.InputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Headless check of Case 6 (The Borrowed Promise): references, puzzles, hints, walkthrough, endings and board. */
public final class Case6Test {
    static void check(boolean ok, String msg) { SelfTest.check(ok, msg); }

    private static void checkText(Text t, String what, boolean expectJapaneseFallback) {
        check(t != null && t.my != null && !t.my.isBlank() && t.en != null && !t.en.isBlank(),
                what + " my/en populated");
        if (t == null) return;
        String ja = t.get("ja");
        check(ja != null && !ja.isBlank(), what + " Japanese never blank through fallback");
        if (expectJapaneseFallback) check(ja.equals(t.en), what + " blank Japanese falls back to English");
    }

    private static void checkEnding(Story.AltEnding alt, String when, String id, String type, String headline,
                                    String title, String words, String msg) {
        check(alt != null, msg + " exists");
        if (alt == null) return;
        check(when.equals(alt.when), msg + " condition");
        check(id.equals(alt.id), msg + " id");
        check(type.equals(alt.type), msg + " type");
        check(headline.equals(alt.headline), msg + " headline");
        check(title.equals(alt.title), msg + " title");
        check(alt.hideCulprit, msg + " hides culprit");
        check(alt.unansweredBoardCounts, msg + " counts unanswered board questions");
        check(alt.finalWords != null && alt.finalWords.contains(words), msg + " final words");
    }

    public static void main(String[] args) throws Exception {
        try (InputStream in = Case6Test.class.getResourceAsStream("/story/case6.json")) { SelfTest.story = Story.load(in); }
        Story story = SelfTest.story;
        check(story != null, "case6 story loads");
        SelfTest.validate(story);
        check("c6_home".equals(story.start), "case6 starts at Daw Mya Thida's house");
        check("c6_ch5 & !completed_final_puzzle".equals(story.reviewNeeds), "case6 review gate");
        check(story.evidenceDoneWhen == null || story.evidenceDoneWhen.isBlank(),
                "case6 keeps its evidence in the bar (no retirement gate)");
        check(story.scenes.size() == 14, "case6 has fourteen scenes, got " + story.scenes.size());
        for (Story.Scene sc : story.scenes.values())
            check(sc.weather == null || sc.weather.isBlank(), "case6 has no weather layer in " + sc.id);

        // Case 6 dialogue is localized in Myanmar + English; Japanese is blank in the story data and must fall back.
        int dialogueLines = 0;
        for (var d : story.dialogues.entrySet())
            for (List<String> l : d.getValue()) {
                dialogueLines++;
                check(l.get(1) != null && !l.get(1).isBlank() && l.get(2) != null && !l.get(2).isBlank(),
                        "dialogue my/en populated " + d.getKey());
                Text t = new Text();
                t.my = l.get(1); t.en = l.get(2); t.ja = l.get(3);
                if (l.get(3) == null || l.get(3).isBlank())
                    check(t.get("ja").equals(l.get(2)), "dialogue blank Japanese falls back to English " + d.getKey());
                else
                    check(t.get("ja").equals(l.get(3)), "dialogue Japanese selected " + d.getKey());
            }
        check(dialogueLines == 179, "case6 has 179 dialogue lines, got " + dialogueLines);
        for (var n : story.notes.entrySet()) checkText(n.getValue().text, "note " + n.getKey(), true);
        for (var it : story.items.entrySet()) {
            checkText(it.getValue().name, "item name " + it.getKey(), true);
            checkText(it.getValue().desc, "item description " + it.getKey(), true);
        }
        check(!story.guide.isEmpty(), "case6 guide present");
        for (Story.Step step : story.guide) checkText(step.text, "guide step", true);

        // Story-defined puzzles.
        check(story.puzzles != null && story.puzzles.size() == 2, "case6 defines two puzzles");
        Story.Puzzle photo = story.puzzles.get("c6_photo");
        check(photo != null && "spot".equals(photo.type), "c6_photo is a spot-the-difference puzzle");
        check(photo != null && "puzzle_photo".equals(photo.hintScope), "c6_photo hint scope");
        check(photo != null && "img/C6_PZ_photo_original.png".equals(photo.left)
                && Case6Test.class.getResource("/" + photo.left) != null, "c6_photo left image exists");
        check(photo != null && "img/C6_PZ_photo_altered.png".equals(photo.right)
                && Case6Test.class.getResource("/" + photo.right) != null, "c6_photo right image exists");
        if (photo != null) {
            checkText(photo.title, "c6_photo title", true);
            checkText(photo.help, "c6_photo help", true);
            checkText(photo.solved, "c6_photo solved", true);
            checkText(photo.leftLabel, "c6_photo left label", true);
            checkText(photo.rightLabel, "c6_photo right label", true);
            check(photo.spots != null && photo.spots.size() == 3, "c6_photo has three differences");
            double[][] rects = {{63, 20, 22, 49}, {71, 69.5, 11, 10}, {67, 88, 19, 11}};
            for (int i = 0; photo.spots != null && i < photo.spots.size() && i < rects.length; i++) {
                Story.Spot sp = photo.spots.get(i);
                check(Math.abs(sp.x - rects[i][0]) < 1e-6 && Math.abs(sp.y - rects[i][1]) < 1e-6
                        && Math.abs(sp.w - rects[i][2]) < 1e-6 && Math.abs(sp.h - rects[i][3]) < 1e-6,
                        "c6_photo spot rect " + i);
                checkText(sp.label, "c6_photo spot label " + i, true);
            }
        }
        Story.Puzzle compare = story.puzzles.get("c6_compare");
        check(compare != null && "choices".equals(compare.type), "c6_compare is a choices puzzle");
        check(compare != null && "puzzle_method".equals(compare.hintScope), "c6_compare hint scope");
        if (compare != null) {
            checkText(compare.title, "c6_compare title", true);
            checkText(compare.help, "c6_compare help", true);
            checkText(compare.solved, "c6_compare solved", true);
            check(compare.columns != null && compare.columns.size() == 4, "c6_compare has four columns");
            int[] answers = {2, 0, 1, 3};
            for (int i = 0; compare.columns != null && i < compare.columns.size() && i < answers.length; i++) {
                Story.Column col = compare.columns.get(i);
                check(col.answer == answers[i], "c6_compare column " + i + " answer");
                check(col.options != null && col.options.size() == 4, "c6_compare column " + i + " options");
                checkText(col.head, "c6_compare column " + i + " head", true);
                for (int j = 0; col.options != null && j < col.options.size(); j++)
                    checkText(col.options.get(j), "c6_compare column " + i + " option " + j, true);
            }
        }

        // Alternative endings and their precedence.
        check(story.altEndings != null && story.altEndings.size() == 2, "case6 has two alternative endings");
        Story.AltEnding wrongAlt = story.altEndings == null || story.altEndings.isEmpty() ? null : story.altEndings.get(0);
        Story.AltEnding incompleteAlt = story.altEndings == null || story.altEndings.size() < 2 ? null : story.altEndings.get(1);
        checkEnding(wrongAlt, "c6_wrong", "false_conclusion", "wrong", "A FALSE CONCLUSION", "CASE UNRESOLVED",
                "An accusation without proof is one more letter from a well-wisher.", "case6 wrong ending");
        check(wrongAlt != null && wrongAlt.finalWords.contains("Play the case again to find what they point to."),
                "case6 wrong ending replay hint");
        checkEnding(incompleteAlt, "c6_incomplete", "hidden_part", "incomplete", "THE HIDDEN PART", "CASE UNRESOLVED",
                "Part of it is still hidden.", "case6 incomplete ending");
        GameState altState = new GameState();
        check(story.altEnding(altState) == null, "no alternative ending on a fresh state");
        altState.flags.add("c6_incomplete");
        check(story.altEnding(altState) == incompleteAlt, "incomplete flag selects the hidden-part ending");
        altState.flags.add("c6_wrong");
        check(story.altEnding(altState) == wrongAlt, "wrong flag takes precedence over incomplete flag");

        // Manifest metadata and alternative-ending override copy.
        CaseDefinition def = CaseRegistry.get().byId("case6");
        check(def != null, "case6 registered in story/cases.json");
        check(def != null && def.available, "case6 is available in cases.json");
        check(def != null && def.number == 6 && "case6".equals(def.id), "case6 manifest id/number");
        check(def != null && "/story/case6.json".equals(def.file), "case6 manifest file");
        check(def != null && "The Borrowed Promise".equals(def.title), "case6 manifest title");
        check(def != null && def.description != null && !def.description.isBlank(), "case6 manifest description");
        check(def != null && "Ko Min Zaw".equals(def.killerName), "case6 killer name");
        check(def != null && "chars/c6_face_minzaw.png".equals(def.killerAsset)
                && Case6Test.class.getResource("/" + def.killerAsset) != null, "case6 killer asset exists");
        check(def != null && "HE BUILT THE ACCUSATION FOR THE HOUSE".equals(def.killerAlias), "case6 killer alias");
        check(def != null && "RESPONSIBLE".equals(def.killerTag), "case6 killer tag");
        check(def != null && "THE TRUTH RESTORED".equals(def.endingHeadline), "case6 ending headline");
        check(def != null && def.finalWords != null && !def.finalWords.isBlank(), "case6 final words");
        check(def != null && wrongAlt != null && incompleteAlt != null, "alternative endings available for override checks");
        if (def != null && wrongAlt != null && incompleteAlt != null) {
            CaseDefinition wrongDef = def.withEnding(wrongAlt.headline, wrongAlt.finalWords);
            wrongDef.closedTitle = wrongAlt.title;
            check("A FALSE CONCLUSION".equals(wrongDef.endingHeadline), "withEnding overrides headline");
            check(wrongAlt.finalWords.equals(wrongDef.finalWords("en"))
                    && wrongAlt.finalWords.equals(wrongDef.finalWords), "withEnding overrides final words");
            check("CASE UNRESOLVED".equals(wrongDef.closedTitle), "closed title can be carried on the override copy");
            check("Ko Min Zaw".equals(wrongDef.killerName) && "RESPONSIBLE".equals(wrongDef.killerTag)
                    && "chars/c6_face_minzaw.png".equals(wrongDef.killerAsset), "withEnding preserves killer metadata");
            check("THE TRUTH RESTORED".equals(def.endingHeadline) && def.closedTitle == null,
                    "withEnding leaves the manifest untouched");
            CaseDefinition hiddenDef = def.withEnding(incompleteAlt.headline, incompleteAlt.finalWords);
            check("THE HIDDEN PART".equals(hiddenDef.endingHeadline), "incomplete override headline");
            check(incompleteAlt.finalWords.equals(hiddenDef.finalWords("en")), "incomplete override final words");
        }

        // Character sprites, idle frames and sub-location backgrounds.
        String[] sprites = {"C6_CHAR_01_Mya_Thida", "C6_CHAR_02_Nay_Lin", "C6_CHAR_03_Thandar",
                "C6_CHAR_04_Htet_Aung", "C6_CHAR_05_Min_Zaw"};
        for (String name : sprites) {
            check(Case6Test.class.getResource("/chars/" + name + ".png") != null, "case6 sprite exists " + name);
            for (int i = 1; i <= 3; i++)
                check(Case6Test.class.getResource("/chars/" + name + "_Idle_0" + i + ".png") != null,
                        "case6 idle sprite exists " + name + " #" + i);
        }
        String[] subs = {"C6_SUB_01_Residence_Desk", "C6_SUB_02_Accusation_Letter_Closeup",
                "C6_SUB_03_Guesthouse_Registration_Desk", "C6_SUB_04_Meeting_Table",
                "C6_SUB_05_Foundation_Filing_Cabinet", "C6_SUB_06_Photographer_Workstation",
                "C6_SUB_07_Property_Agreement_Closeup"};
        for (String sub : subs)
            check(Case6Test.class.getResource("/img/" + sub + ".png") != null, "case6 sub background exists " + sub);

        // Progressive hints (no Japanese in the data; English fallback).
        List<ProgressiveHint> hints = HintCatalog.forCase("case6");
        check(hints.size() == 16, "case6 has sixteen hint groups, got " + hints.size());
        check(hints.size() == 16 && hints.stream().mapToInt(h -> h.tiers.size()).sum() == 22,
                "case6 has twenty-two hint tiers");
        Set<String> hintIds = new HashSet<>();
        Set<String> hintScopes = new HashSet<>();
        var case6State = new GameState();
        for (ProgressiveHint h : hints) {
            check(h.id != null && !h.id.isBlank() && hintIds.add(h.id), "unique hint id " + h.id);
            hintScopes.add(h.scope);
            checkText(h.title, "hint title " + h.id, true);
            check(h.when == null || h.when.isBlank(), "case6 base hint has no extra condition " + h.id);
            check(h.tiers != null && !h.tiers.isEmpty(), "hint tiers present " + h.id);
            int level = 1;
            for (HintTier t : h.tiers) {
                check(t.level == level++, "contiguous hint levels " + h.id);
                checkText(t.text, "hint tier " + h.id, true);
                check(t.when == null || t.when.isBlank(), "case6 hint tier has no hidden condition " + h.id);
            }
            if ("scene".equals(h.scope)) check(story.scenes.containsKey(h.scene), "hint scene exists " + h.id);
            check(!HintSelector.available(case6State, "case6", h.scope, h.scene).isEmpty(), "hint is available " + h.id);
        }
        Set<String> expectedScopes = Set.of("scene", "puzzle_timeline", "puzzle_photo", "puzzle_method",
                "detective_board_c6_q1_accusation", "detective_board_c6_q2_photo", "detective_board_c6_q3_timeline",
                "detective_board_c6_q4_property", "detective_board_c6_q5_culprit");
        check(hintScopes.equals(expectedScopes), "case6 hint scopes, got " + hintScopes);
        check(HintSelector.available(case6State, "case6", "puzzle_timeline", null).size() == 1,
                "timeline puzzle hint resolves");
        check(HintSelector.available(case6State, "case6", "puzzle_photo", null).size() == 1,
                "photo puzzle hint resolves");
        check(HintSelector.available(case6State, "case6", "puzzle_method", null).size() == 1,
                "method puzzle hint resolves");

        // Detective Board questions.
        List<DetectiveBoardScreen.BoardQuestion> board = DetectiveBoardScreen.questionList("case6");
        check(board.size() == 5, "case6 has five board questions, got " + board.size());
        String[] boardIds = {"c6_q1_accusation", "c6_q2_photo", "c6_q3_timeline", "c6_q4_property", "c6_q5_culprit"};
        List<List<String>> boardNotes = List.of(
                List.of("c6_private", "c6_reason"),
                List.of("c6_log", "c6_crop"),
                List.of("c6_claim", "c6_out"),
                List.of("c6_clause", "c6_corr"),
                List.of("c6_draft", "c6_mz_hand", "c6_promise"));
        for (int i = 0; i < board.size() && i < boardIds.length; i++) {
            DetectiveBoardScreen.BoardQuestion q = board.get(i);
            check(boardIds[i].equals(q.id), "board question id " + boardIds[i] + ", got " + q.id);
            check(boardNotes.get(i).equals(q.requiredNoteIds), "board notes for " + q.id);
            checkText(q.title, "board title " + q.id, true);
            checkText(q.connectionExplanation, "board explanation " + q.id, true);
            checkText(q.detectiveDeduction, "board deduction " + q.id, true);
            for (String n : q.requiredNoteIds) check(story.notes.containsKey(n), "board note exists " + n + " for " + q.id);
            check(DetectiveBoardScreen.flagFor(q).equals("detective_board_" + q.id), "board flag " + q.id);
        }

        // ---------------------------------------------------------------- walkthrough
        var ui = SelfTest.ui = new SelfTest.TestUi();
        var st = SelfTest.st = new GameState();
        var r = SelfTest.r = new Runner(story, st, ui);
        r.startNewGame();
        check("c6_home".equals(st.scene), "starts at the house");
        check(st.hasNote("c6_request") && ui.log.contains("[toast] CHAPTER 01 - THE ACCUSATION"),
                "case 6 intro note and chapter 1 toast");
        check(!r.reviewReady(), "review is not ready at the start");
        check(!r.visible(SelfTest.obj(story, "c6_exterior", "to_station")), "station route hidden before chapter 5");

        SelfTest.click("c6_home", "door");
        check("c6_home".equals(st.scene) && !st.flags.contains("c6_ch2"), "door stays shut in chapter 1");
        SelfTest.click("c6_home", "open_letter");
        check("c6_sub_letter".equals(st.scene), "letter closeup opened");
        SelfTest.click("c6_sub_letter", "times");
        SelfTest.click("c6_sub_letter", "signature");
        SelfTest.click("c6_sub_letter", "letter");
        check(st.has("ev_letter") && st.hasNote("c6_claim"), "accusation letter read");
        check(!st.flags.contains("c6_ch2"), "chapter 2 waits for photo and schedule");
        r.leave();
        check("c6_home".equals(st.scene), "back in the room");
        SelfTest.click("c6_home", "photo");
        check(st.has("ev_photo") && !st.flags.contains("c6_ch2"), "photograph taken, chapter 2 still waits");
        SelfTest.click("c6_home", "calendar");
        check(st.has("ev_schedule") && st.hasNote("c6_auction"), "printed schedule noted");
        check(st.flags.contains("c6_ch2") && ui.log.contains("[toast] CHAPTER 02 - THE PEOPLE INVOLVED"),
                "chapter 2 opens after inspecting the room");

        SelfTest.click("c6_home", "open_desk");
        check("c6_sub_desk".equals(st.scene), "writing desk opened");
        SelfTest.click("c6_sub_desk", "family");
        SelfTest.click("c6_sub_desk", "bank");
        check(!st.hasNote("c6_bank"), "bank notice waits for the private note");
        SelfTest.click("c6_sub_desk", "diary");
        check(st.hasNote("c6_diary_page"), "diary page noted");
        SelfTest.click("c6_sub_desk", "envelope");
        check(st.hasNote("c6_postmark"), "postmark noted");
        r.leave();
        SelfTest.click("c6_home", "door");
        check("c6_exterior".equals(st.scene), "street reached in chapter 2");
        SelfTest.click("c6_exterior", "to_office");
        check("c6_exterior".equals(st.scene), "foundation office locked before chapter 3");
        SelfTest.click("c6_exterior", "to_work");
        check("c6_exterior".equals(st.scene), "photographer's workroom locked before chapter 3");
        SelfTest.click("c6_exterior", "front");
        check("c6_lobby".equals(st.scene), "guesthouse lobby reached");

        // Lobby: Mya before the register, then the register, then her confession.
        Story.Menu myaMenu = story.menus.get("mya");
        check(Case4Test.visibleIndex(myaMenu, 1) >= 0 && Case4Test.visibleIndex(myaMenu, 2) < 0,
                "Mya's register question locked before the register is read");
        Case4Test.ask("c6_lobby", "mya", "mya", 1);
        check(!st.has("ev_note") && !st.hasNote("c6_private"), "Mya denies meeting privately before the register");
        Case4Test.ask("c6_lobby", "mya", "mya", 0);
        Case4Test.ask("c6_lobby", "mya", "mya", 3);
        SelfTest.click("c6_lobby", "open_reg");
        check("c6_sub_reg".equals(st.scene), "registration desk opened");
        SelfTest.click("c6_sub_reg", "keys");
        SelfTest.click("c6_sub_reg", "bell");
        SelfTest.click("c6_sub_reg", "register");
        check(st.has("ev_register") && st.hasNote("c6_out"), "visitor register read");
        check(!st.flags.contains("c6_ch3"), "chapter 3 waits for the witness accounts");
        r.leave();
        check("c6_lobby".equals(st.scene), "back in the lobby");
        check(Case4Test.visibleIndex(myaMenu, 1) < 0 && Case4Test.visibleIndex(myaMenu, 2) >= 0,
                "Mya's register question unlocked after reading the register");
        Case4Test.ask("c6_lobby", "mya", "mya", 2);
        check(st.has("ev_note") && st.hasNote("c6_private"), "Mya admits the private meeting and hands over her note");

        // Detour home to read the bank notice with the note in hand.
        r.leave();
        check("c6_exterior".equals(st.scene), "street from the lobby");
        SelfTest.click("c6_exterior", "to_home");
        check("c6_home".equals(st.scene), "home revisited");
        SelfTest.click("c6_home", "open_desk");
        SelfTest.click("c6_sub_desk", "bank");
        check(st.hasNote("c6_bank"), "bank notice readable with Mya's note");
        r.leave();
        SelfTest.click("c6_home", "door");
        SelfTest.click("c6_exterior", "front");
        check("c6_lobby".equals(st.scene), "back in the lobby");

        // Meeting room: table, Nay Lin and Htet.
        SelfTest.click("c6_lobby", "to_meeting");
        check("c6_meeting".equals(st.scene), "meeting room reached");
        SelfTest.click("c6_meeting", "wallclock");
        SelfTest.click("c6_meeting", "sideboard");
        SelfTest.click("c6_meeting", "open_table");
        check("c6_sub_table".equals(st.scene), "meeting table opened");
        SelfTest.click("c6_sub_table", "cups");
        check(st.hasNote("c6_three_cups"), "three cups noted");
        SelfTest.click("c6_sub_table", "placecard");
        SelfTest.click("c6_sub_table", "notepad");
        r.leave();
        Story.Menu naylinMenu = story.menus.get("naylin");
        check(Case4Test.visibleIndex(naylinMenu, 4) < 0, "Nay Lin's photo question locked before the photo log");
        check(Case4Test.visibleIndex(naylinMenu, 1) >= 0, "Nay Lin's work question available once Mya's note is held");
        Case4Test.ask("c6_meeting", "naylin", "naylin", 0);
        Case4Test.ask("c6_meeting", "naylin", "naylin", 2);
        Case4Test.ask("c6_meeting", "naylin", "naylin", 3);
        SelfTest.drop("c6_meeting", "naylin", "ev_note");
        check(st.hasNote("c6_reason") == false, "showing the note alone does not record Nay Lin's reason");
        Case4Test.ask("c6_meeting", "naylin", "naylin", 1);
        check(st.hasNote("c6_reason"), "Nay Lin's reason for checking the agreement noted");
        Story.Menu htetMenu = story.menus.get("htet");
        check(Case4Test.visibleIndex(htetMenu, 2) < 0 && Case4Test.visibleIndex(htetMenu, 3) < 0,
                "Htet's payment and USB questions locked early");
        Case4Test.ask("c6_meeting", "htet", "htet", 0);
        check(st.hasNote("c6_photos"), "Htet denies altering pictures");
        Case4Test.ask("c6_meeting", "htet", "htet", 1);
        r.leave();
        check("c6_lobby".equals(st.scene), "back in the lobby");

        // Thandar and Min Zaw trigger chapter 3.
        Story.Menu thandarMenu = story.menus.get("thandar");
        check(Case4Test.visibleIndex(thandarMenu, 3) < 0 && Case4Test.visibleIndex(thandarMenu, 4) < 0
                && Case4Test.visibleIndex(thandarMenu, 5) < 0, "Thandar's later questions hidden");
        Case4Test.ask("c6_lobby", "thandar", "thandar", 0);
        check(st.hasNote("c6_diary"), "Thandar's duties noted");
        Case4Test.ask("c6_lobby", "thandar", "thandar", 1);
        check(st.hasNote("c6_th_denies"), "Thandar's alibi noted");
        Case4Test.ask("c6_lobby", "thandar", "thandar", 2);
        Story.Menu minzawMenu = story.menus.get("minzaw");
        check(Case4Test.visibleIndex(minzawMenu, 3) < 0 && Case4Test.visibleIndex(minzawMenu, 4) < 0,
                "Min Zaw's later questions hidden");
        Case4Test.ask("c6_lobby", "minzaw", "minzaw", 0);
        Case4Test.ask("c6_lobby", "minzaw", "minzaw", 2);
        check(!st.flags.contains("c6_ch3"), "chapter 3 still waits for Min Zaw's early knowledge");
        Case4Test.ask("c6_lobby", "minzaw", "minzaw", 1);
        check(st.hasNote("c6_mz_early") && st.flags.contains("c6_ch3")
                && ui.log.contains("[toast] CHAPTER 03 - THE ORIGINAL RECORDS"), "chapter 3 opens after witness accounts");

        // Chapter 3: office originals, workroom photo comparison, pinboard timeline.
        r.leave();
        check("c6_exterior".equals(st.scene), "street from the lobby");
        SelfTest.click("c6_exterior", "to_office");
        check("c6_office".equals(st.scene), "foundation office reached in chapter 3");
        SelfTest.click("c6_office", "computer");
        check(st.has("ev_revision") && st.hasNote("c6_revision"), "computer revision record noted");
        SelfTest.click("c6_office", "bin");
        check(st.has("ev_draft") && st.hasNote("c6_draft"), "blue-ink draft found in the bin");
        SelfTest.click("c6_office", "open_cab");
        check("c6_sub_cab".equals(st.scene), "filing cabinet opened");
        SelfTest.click("c6_sub_cab", "draft2");
        check(st.hasNote("c6_draft2"), "earlier agreement draft noted");
        SelfTest.click("c6_sub_cab", "sticker");
        check(st.has("ev_label") && st.hasNote("c6_label"), "archive label found");
        SelfTest.click("c6_sub_cab", "cabinet");
        check(st.has("ev_agreement") && st.hasNote("c6_clause"), "agreement clause noted");
        SelfTest.click("c6_sub_cab", "open_agreement");
        check("c6_sub_agreement".equals(st.scene), "agreement closeup opened");
        SelfTest.click("c6_sub_agreement", "clause9");
        SelfTest.click("c6_sub_agreement", "prepared");
        SelfTest.click("c6_sub_agreement", "chair_line");
        r.leave();
        check("c6_sub_cab".equals(st.scene), "back at the cabinet");
        r.leave();
        check("c6_office".equals(st.scene), "back in the office");
        r.leave();
        check("c6_exterior".equals(st.scene), "street from the office");

        SelfTest.click("c6_exterior", "to_work");
        check("c6_workroom".equals(st.scene), "photographer's workroom reached");
        SelfTest.click("c6_workroom", "lighttable");
        SelfTest.click("c6_workroom", "prints");
        SelfTest.click("c6_workroom", "cameras");
        SelfTest.click("c6_workroom", "envelope");
        check(st.hasNote("c6_payment"), "Golden Gate payment noted");
        SelfTest.click("c6_workroom", "open_station");
        check("c6_sub_station".equals(st.scene), "workstation opened");
        SelfTest.click("c6_sub_station", "usb");
        SelfTest.click("c6_sub_station", "compare_print");
        check(!st.hasNote("c6_crop"), "photo comparison waits for the camera log");
        SelfTest.click("c6_sub_station", "monitor");
        check(st.has("ev_photolog") && st.hasNote("c6_log"), "camera log read");
        SelfTest.click("c6_sub_station", "compare_print");
        check(ui.log.contains("[puzzle] c6_photo"), "photo comparison puzzle opened");
        check(st.hasNote("c6_crop"), "altered photograph noted");
        r.leave();
        check("c6_workroom".equals(st.scene), "back in the workroom");
        r.leave();
        check("c6_exterior".equals(st.scene), "street from the workroom");

        // Finish the meeting room statements with the photo log and payment in hand.
        SelfTest.click("c6_exterior", "front");
        SelfTest.click("c6_lobby", "to_meeting");
        check(Case4Test.visibleIndex(naylinMenu, 4) >= 0, "Nay Lin's photo-log question unlocked");
        Case4Test.ask("c6_meeting", "naylin", "naylin", 4);
        check(Case4Test.visibleIndex(htetMenu, 2) >= 0 && Case4Test.visibleIndex(htetMenu, 3) >= 0,
                "Htet's payment and USB questions unlocked");
        Case4Test.ask("c6_meeting", "htet", "htet", 2);
        Case4Test.ask("c6_meeting", "htet", "htet", 3);
        check(st.hasNote("c6_usb"), "USB recipient noted");
        r.leave();
        r.leave();
        check("c6_exterior".equals(st.scene), "street after the meeting room");

        SelfTest.click("c6_exterior", "to_office");
        check("c6_office".equals(st.scene), "office revisited");
        check(!st.flags.contains("c6_ch4"), "chapter 4 still waits for the timeline");
        SelfTest.click("c6_office", "desk2");
        SelfTest.click("c6_office", "pinboard");
        check(ui.log.contains("[puzzle] timeline"), "timeline puzzle opened");
        check(st.hasNote("c6_timeline"), "timeline noted");
        check(st.flags.contains("c6_ch4") && ui.log.contains("[toast] CHAPTER 04 - THE BORROWED PROMISE"),
                "chapter 4 opens after the timeline");
        r.leave();
        check("c6_exterior".equals(st.scene), "street from the office");
        SelfTest.click("c6_exterior", "front");
        check("c6_lobby".equals(st.scene), "lobby revisited");

        // Chapter 4/5: Thandar's promise, the rebuilt agreement and Min Zaw's confrontation.
        SelfTest.drop("c6_lobby", "thandar", "ev_draft");
        check(st.hasNote("c6_promise") && st.has("ev_corr") && st.hasNote("c6_corr"),
                "Thandar's promise and Golden Gate letter obtained");
        check(Case4Test.visibleIndex(thandarMenu, 3) < 0, "Thandar's Sunday question closed once the promise is known");
        check(Case4Test.visibleIndex(thandarMenu, 4) >= 0 && Case4Test.visibleIndex(thandarMenu, 5) >= 0,
                "Thandar's handwriting question unlocked");
        Case4Test.ask("c6_lobby", "thandar", "thandar", 4);
        check(st.hasNote("c6_mz_hand"), "draft identified as Min Zaw's handwriting");
        Case4Test.ask("c6_lobby", "thandar", "thandar", 5);
        check(!st.flags.contains("c6_ch5"), "chapter 5 waits for the other evidence");

        check(Case4Test.visibleIndex(myaMenu, 5) >= 0, "Mya's comparison request unlocked");
        Case4Test.ask("c6_lobby", "mya", "mya", 5);
        check(ui.log.contains("[puzzle] c6_compare"), "agreement comparison puzzle opened");
        check(st.hasNote("c6_altered"), "altered clause noted");
        check(!st.flags.contains("c6_ch5"), "chapter 5 still waits for Min Zaw's confrontation");
        check(Case4Test.visibleIndex(minzawMenu, 4) >= 0, "Min Zaw's final confrontation unlocked");
        Case4Test.ask("c6_lobby", "minzaw", "minzaw", 4);
        check(st.flags.contains("c6_ch5") && ui.log.contains("[toast] CHAPTER 05 - THE FINAL DEDUCTION"),
                "Min Zaw confronted, chapter 5 opens");
        check(st.has("ev_corr") && !st.bar().isEmpty(), "case6 evidence stays in the item bar (no retirement gate)");
        check(r.reviewReady(), "review is ready after chapter 5");
        check(story.altEnding(st) == null, "true-ending state has no alternative ending flag");
        for (DetectiveBoardScreen.BoardQuestion q : board)
            for (String n : q.requiredNoteIds) check(st.hasNote(n), "walkthrough collected board note " + n);

        r.leave();
        check("c6_exterior".equals(st.scene), "street after chapter 5");
        check(r.visible(SelfTest.obj(story, "c6_exterior", "to_station")), "station route visible after chapter 5");
        SelfTest.click("c6_exterior", "to_station");
        check("c6_station".equals(st.scene), "investigation room reached");

        // Save / reload round trip and resume.
        String saved = st.toJson();
        GameState loaded = GameState.fromJson(saved);
        check(loaded.flags.equals(st.flags) && loaded.inventory.equals(st.inventory)
                && loaded.notes.equals(st.notes) && loaded.used.equals(st.used) && loaded.history.equals(st.history)
                && "c6_station".equals(loaded.scene), "case6 save/reload round trip");
        SelfTest.TestUi resumeUi = new SelfTest.TestUi();
        GameState resumed = GameState.fromJson(saved);
        Runner resumedRunner = new Runner(story, resumed, resumeUi);
        resumedRunner.resume();
        check("c6_station".equals(resumeUi.scene), "case6 resume returns to the saved room");
        check(!resumed.bar().isEmpty() && resumed.bar().contains("ev_corr"),
                "case6 resume keeps evidence in the bar");
        check(resumedRunner.reviewReady(), "case6 resumed save is ready for review");

        // True ending with the label already collected in the cabinet.
        SelfTest.TestUi trueUi = new SelfTest.TestUi();
        GameState trueState = GameState.fromJson(saved);
        Runner trueRunner = new Runner(story, trueState, trueUi);
        trueUi.choicePicks.add(0);
        trueUi.choicePicks.add(0);
        trueUi.choicePicks.add(0);
        trueRunner.startReview();
        check(trueUi.ended && trueState.flags.contains("case_done"), "case6 true ending reached");
        check(trueState.flags.contains("completed_final_puzzle") && trueState.flags.contains("c6_board_done"),
                "case6 true ending marks puzzle and board solved");
        check(!trueState.flags.contains("c6_wrong") && !trueState.flags.contains("c6_incomplete")
                && story.altEnding(trueState) == null, "case6 true ending shows the normal ending");
        check(trueState.has("ev_label") && trueState.hasNote("c6_label"), "case6 true ending keeps the archive label");
        check(!trueRunner.reviewReady(), "case6 review closes after the ending");

        // True ending when the archive label was skipped earlier: the ending hands it over.
        SelfTest.TestUi labelUi = new SelfTest.TestUi();
        GameState labelState = GameState.fromJson(saved);
        labelState.inventory.remove("ev_label");
        labelState.notes.remove("c6_label");
        Runner labelRunner = new Runner(story, labelState, labelUi);
        labelUi.choicePicks.add(0);
        labelUi.choicePicks.add(0);
        labelUi.choicePicks.add(0);
        labelRunner.startReview();
        check(labelUi.ended && labelState.flags.contains("completed_final_puzzle")
                && labelState.has("ev_label") && labelState.hasNote("c6_label"),
                "true ending supplies the archive label when it was not collected earlier");

        // Min Zaw branch, incomplete proof 1: computer revision record.
        SelfTest.TestUi revUi = new SelfTest.TestUi();
        GameState revState = GameState.fromJson(saved);
        Runner revRunner = new Runner(story, revState, revUi);
        revUi.choicePicks.add(0);
        revUi.choicePicks.add(0);
        revUi.choicePicks.add(1);
        revRunner.startReview();
        check(revUi.ended && revState.flags.contains("completed_final_puzzle")
                && revState.flags.contains("c6_incomplete") && !revState.flags.contains("c6_wrong"),
                "case6 revision-record verdict reaches the incomplete ending");
        check(story.altEnding(revState) == incompleteAlt, "case6 revision verdict selects THE HIDDEN PART");

        // Min Zaw branch, incomplete proof 2: visitor register.
        SelfTest.TestUi regUi = new SelfTest.TestUi();
        GameState regState = GameState.fromJson(saved);
        Runner regRunner = new Runner(story, regState, regUi);
        regUi.choicePicks.add(0);
        regUi.choicePicks.add(0);
        regUi.choicePicks.add(2);
        regRunner.startReview();
        check(regUi.ended && regState.flags.contains("completed_final_puzzle")
                && regState.flags.contains("c6_incomplete") && !regState.flags.contains("c6_wrong"),
                "case6 register verdict reaches the incomplete ending");
        check(story.altEnding(regState) == incompleteAlt, "case6 register verdict selects THE HIDDEN PART");

        // Ma Thandar alone: incomplete ending.
        SelfTest.TestUi thUi = new SelfTest.TestUi();
        GameState thState = GameState.fromJson(saved);
        Runner thRunner = new Runner(story, thState, thUi);
        thUi.choicePicks.add(0);
        thUi.choicePicks.add(1);
        thRunner.startReview();
        check(thUi.ended && thState.flags.contains("completed_final_puzzle")
                && thState.flags.contains("c6_incomplete") && !thState.flags.contains("c6_wrong"),
                "case6 Thandar verdict reaches the incomplete ending");
        check(story.altEnding(thState) == incompleteAlt, "case6 Thandar verdict selects THE HIDDEN PART");

        // U Htet Aung: wrong ending.
        SelfTest.TestUi haUi = new SelfTest.TestUi();
        GameState haState = GameState.fromJson(saved);
        Runner haRunner = new Runner(story, haState, haUi);
        haUi.choicePicks.add(0);
        haUi.choicePicks.add(2);
        haRunner.startReview();
        check(haUi.ended && haState.flags.contains("completed_final_puzzle")
                && haState.flags.contains("c6_wrong") && !haState.flags.contains("c6_incomplete"),
                "case6 Htet verdict reaches the wrong ending");
        check(story.altEnding(haState) == wrongAlt, "case6 Htet verdict selects A FALSE CONCLUSION");

        // Ko Nay Lin: wrong ending.
        SelfTest.TestUi nlUi = new SelfTest.TestUi();
        GameState nlState = GameState.fromJson(saved);
        Runner nlRunner = new Runner(story, nlState, nlUi);
        nlUi.choicePicks.add(0);
        nlUi.choicePicks.add(3);
        nlRunner.startReview();
        check(nlUi.ended && nlState.flags.contains("completed_final_puzzle")
                && nlState.flags.contains("c6_wrong") && !nlState.flags.contains("c6_incomplete"),
                "case6 Nay Lin verdict reaches the wrong ending");
        check(story.altEnding(nlState) == wrongAlt, "case6 Nay Lin verdict selects A FALSE CONCLUSION");

        // Close the case early: incomplete ending with the board undone.
        SelfTest.TestUi earlyUi = new SelfTest.TestUi();
        GameState earlyState = GameState.fromJson(saved);
        Runner earlyRunner = new Runner(story, earlyState, earlyUi);
        earlyUi.choicePicks.add(1);
        earlyUi.choicePicks.add(0);
        earlyRunner.startReview();
        check(earlyUi.ended && earlyState.flags.contains("completed_final_puzzle")
                && earlyState.flags.contains("c6_incomplete"), "closing early reaches the incomplete ending");
        check(!earlyState.flags.contains("c6_board_done"), "closing early leaves the board undone");
        check(story.altEnding(earlyState) == incompleteAlt, "early close selects THE HIDDEN PART");

        // Wait paths keep the case open, then the true ending still works.
        SelfTest.TestUi waitUi = new SelfTest.TestUi();
        GameState waitState = GameState.fromJson(saved);
        Runner waitRunner = new Runner(story, waitState, waitUi);
        waitUi.choicePicks.add(2);
        waitRunner.startReview();
        check(!waitUi.ended && waitState.flags.contains("c6_waited")
                && !waitState.flags.contains("completed_final_puzzle"), "not yet keeps case 6 open");
        waitUi.choicePicks.add(1);
        waitUi.choicePicks.add(1);
        waitRunner.startReview();
        check(!waitUi.ended && !waitState.flags.contains("completed_final_puzzle"),
                "closing early and waiting keeps case 6 open");
        waitUi.choicePicks.add(0);
        waitUi.choicePicks.add(0);
        waitUi.choicePicks.add(0);
        waitRunner.startReview();
        check(waitUi.ended && waitState.flags.contains("completed_final_puzzle")
                && !waitState.flags.contains("c6_incomplete") && !waitState.flags.contains("c6_wrong"),
                "case 6 true ending still works after waiting");

        System.out.println(SelfTest.errors == 0 ? "ALL CASE 6 CHECKS PASSED" : SelfTest.errors + " CHECK(S) FAILED");
        if (SelfTest.errors > 0) System.exit(1);
    }
}
