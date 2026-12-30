package game.engine;

import game.content.CaseDefinition;
import game.content.CaseRegistry;
import game.db.Db;
import game.db.SaveStore;
import game.engine.career.Achievement;
import game.engine.career.CareerService;
import game.engine.career.CareerSnapshot;
import game.engine.career.CareerStore;
import game.engine.career.CaseRecord;
import game.engine.career.Grade;
import game.engine.career.Rank;
import game.engine.career.ScoreBreakdown;
import game.engine.career.ScoreCalculator;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Headless verification of the Achievement & Detective Career system.
 * Covers the 16 required scenarios: new player Rookie; First Case Closed; 3 cases -> Detective;
 * hints affect grade not rank; Flawless Logic; 5 flawless boards -> Master of Deduction; No Hint Needed;
 * S -> Perfect Investigation; 3 consecutive S -> Unbreakable Mind; 12 S -> Legendary Detective;
 * replay no duplicate progress; worse replay keeps best; restart persistence; all images load;
 * locked/unlocked data; and dashboard data for open/return (UI checks live in CareerUiTest).
 */
public final class CareerSystemTest {
    private static int checks;
    private static final List<String> failures = new ArrayList<>();
    private static Path dir;

    private static void check(boolean ok, String msg) {
        checks++;
        if (!ok) {
            failures.add(msg);
            System.out.println("  FAIL: " + msg);
        }
    }

    public static void main(String[] args) throws Exception {
        dir = Path.of(System.getProperty("java.io.tmpdir"), "bj_career_test_" + System.nanoTime());
        Files.createDirectories(dir);
        System.setProperty("bj.data", dir.toString());
        try {
            assetChecks();
            scenarioNewPlayerRookie();
            scenarioFirstCaseClosed();
            scenarioThreeCasesPromoteDetectiveAndHintsAffectGradeOnly();
            scenarioFlawlessLogic();
            scenarioFiveFlawlessBoardsMasterOfDeduction();
            scenarioNoHintNeeded();
            scenarioSGradeUnlocksPerfectInvestigation();
            scenarioThreeConsecutiveSUnlocksUnbreakableMind();
            scenarioTwelveSUnlocksLegendaryDetective();
            scenarioReplayDoesNotDuplicateProgress();
            scenarioWorseReplayKeepsBestRecord();
            scenarioRestartPersistenceAndJsonFallback();
            scenarioRankThresholdsAndDashboardSlots();
            scenarioScoringEdgeCases();
        } finally {
            cleanup();
        }
        if (!failures.isEmpty()) {
            for (String f : failures) System.err.println("FAIL: " + f);
            throw new AssertionError(failures.size() + " career check(s) failed");
        }
        System.out.println("ALL CAREER CHECKS PASSED: " + checks + " checks");
    }

    // ------------------------------------------------------------------ helpers
    private static void cleanup() {
        try {
            if (Db.dbFile() != null) Files.deleteIfExists(Db.dbFile());
        } catch (Exception ignored) { }
        try (var s = Files.walk(dir)) {
            s.sorted(java.util.Comparator.reverseOrder()).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (Exception ignored) { }
            });
        } catch (Exception ignored) { }
    }

    private static void fresh() throws Exception {
        if (Db.dbFile() != null) Files.deleteIfExists(Db.dbFile());
        Files.deleteIfExists(dir.resolve("career_fallback.json"));
        deleteRecursively(dir.resolve("backup"));
        check(Db.init(), "Db.init succeeds: " + Db.lastError());
    }

    private static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (var s = Files.walk(p)) {
            s.sorted(java.util.Comparator.reverseOrder()).forEach(x -> {
                try { Files.deleteIfExists(x); } catch (Exception ignored) { }
            });
        } catch (Exception ignored) { }
    }

    private static final String Q1 = "q1_real_murder_weapon";
    private static final String Q2 = "q2_framing_nann_khin";
    private static final String Q3 = "q3_locked_room_slip1";
    private static final String Q4 = "q4_framing_hein_slip2";
    private static final String Q5 = "q5_kaung_traps";
    private static final String[] QUESTIONS = {Q1, Q2, Q3, Q4, Q5};
    private static final int[] REQUIRED = {2, 3, 2, 3, 1};
    private static final int TOTAL_REQUIRED = 11;

    /** Game state of a perfect case1 deduction board: every question correct on its very first attempt. */
    private static GameState perfectBoard() {
        GameState st = new GameState();
        for (int i = 0; i < QUESTIONS.length; i++) st.recordBoardAttempt(QUESTIONS[i], REQUIRED[i], true);
        return st;
    }

    /** Game state with one wrong round on Q1 followed by a correct retry: solved, but not flawless. */
    private static GameState oneWrongBoard() {
        GameState st = new GameState();
        st.recordBoardAttempt(Q1, REQUIRED[0], false);
        st.recordBoardAttempt(Q1, REQUIRED[0], true);   // retry solves it; firstAttemptCorrect stays false
        for (int i = 1; i < QUESTIONS.length; i++) st.recordBoardAttempt(QUESTIONS[i], REQUIRED[i], true);
        return st;
    }

    /** Board where each question has the listed number of wrong rounds before being solved. */
    private static GameState boardWithWrongRounds(int... wrongBeforeSolve) {
        GameState st = new GameState();
        for (int i = 0; i < QUESTIONS.length; i++) {
            int wrong = i < wrongBeforeSolve.length ? Math.max(0, wrongBeforeSolve[i]) : 0;
            for (int w = 0; w < wrong; w++) st.recordBoardSubmission(QUESTIONS[i], REQUIRED[i], false);
            st.recordBoardSubmission(QUESTIONS[i], REQUIRED[i], true);
        }
        return st;
    }

    private static CareerService.CompletionOutcome complete(int hintsUsed, boolean perfectBoard, String caseId) {
        GameState st = caseId.equals("case1") ? (perfectBoard ? perfectBoard() : oneWrongBoard()) : new GameState();
        if (hintsUsed > 0) {
            st.recordHintOpen(); // must not count
            for (int i = 0; i < hintsUsed; i++) st.recordHintActivation();
        }
        ScoreBreakdown score = ScoreCalculator.score(st, caseId);
        return CareerService.recordCaseCompletion(Db.PROFILE, caseId, score);
    }

    private static CareerService.BoardOutcome board(boolean flawless) {
        if (flawless) {
            GameState st = perfectBoard();
            return CareerService.recordBoardCompletion(Db.PROFILE, "case1", st, QUESTIONS.length);
        }
        GameState st = oneWrongBoard();
        return CareerService.recordBoardCompletion(Db.PROFILE, "case1", st, QUESTIONS.length);
    }

    private static boolean unlocked(Achievement a) {
        return CareerStore.loadUnlocked(Db.PROFILE).containsKey(a.code);
    }

    private static CareerSnapshot.AchievementState ach(CareerSnapshot s, Achievement a) {
        for (CareerSnapshot.AchievementState st : s.achievements) if (st.achievement == a) return st;
        return null;
    }

    private static int dbCount(String table) throws Exception {
        try (Connection c = Db.conn(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() ? rs.getInt(1) : -1;
        }
    }

    private static int dbCountWhere(String sql) throws Exception {
        try (Connection c = Db.conn(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : -1;
        }
    }

    private static boolean containsOutcome(List<Achievement> list, Achievement a) {
        return list != null && list.contains(a);
    }

    // ------------------------------------------------------------------ assets
    private static void assetChecks() throws Exception {
        check(Rank.values().length == 4, "exactly four career ranks");
        check(Achievement.values().length == 7, "exactly seven achievements");
        Map<Rank, int[]> expectedRanges = Map.of(
                Rank.ROOKIE, new int[]{0, 2},
                Rank.DETECTIVE, new int[]{3, 5},
                Rank.SENIOR_DETECTIVE, new int[]{6, 8},
                Rank.SERGEANT, new int[]{9, 12});
        for (Rank r : Rank.values()) {
            int[] range = expectedRanges.get(r);
            check(r.minCompleted == range[0] && r.maxCompleted == range[1], "rank range " + r + " is " + range[0] + "-" + range[1]);
        }
        check(Rank.forCompleted(0) == Rank.ROOKIE && Rank.forCompleted(2) == Rank.ROOKIE, "0-2 -> Rookie");
        check(Rank.forCompleted(3) == Rank.DETECTIVE && Rank.forCompleted(5) == Rank.DETECTIVE, "3-5 -> Detective");
        check(Rank.forCompleted(6) == Rank.SENIOR_DETECTIVE && Rank.forCompleted(8) == Rank.SENIOR_DETECTIVE, "6-8 -> Senior Detective");
        check(Rank.forCompleted(9) == Rank.SERGEANT && Rank.forCompleted(12) == Rank.SERGEANT, "9-12 -> Sergeant");

        String[] expectedTitles = {"FIRST CASE CLOSED", "FLAWLESS LOGIC", "NO HINT NEEDED", "MASTER OF DEDUCTION",
                "PERFECT INVESTIGATION", "UNBREAKABLE MIND", "LEGENDARY DETECTIVE"};
        String[] expectedDescriptions = {"Complete your first case", "Prove your deduction skills",
                "Trust your own investigation", "Become an expert at connecting evidence", "Leave no room for doubt",
                "Maintain perfect investigative performance", "Reach the highest level of investigative excellence"};
        for (int i = 0; i < Achievement.values().length; i++) {
            Achievement a = Achievement.values()[i];
            check(a.title.equals(expectedTitles[i]), "achievement title " + i + ": " + a.title);
            check(a.description.equals(expectedDescriptions[i]), "achievement description " + i + ": " + a.description);
            check(a.asset.equals("assets/achievement/badges/" + a.code + ".png"), "badge asset path " + a.asset);
        }

        Set<String> hashes = new HashSet<>();
        int images = 0;
        for (Rank r : Rank.values()) {
            images += checkImage(r.avatarAsset, 512, 512, false, hashes);
            images += checkImage(r.iconAsset, 256, 256, false, hashes);
        }
        for (Achievement a : Achievement.values()) {
            images += checkImage(a.asset, 64, 64, true, hashes);
        }
        check(images == 15, "15 rank/badge images load, got " + images);
        check(hashes.size() == 15, "all 15 rank/badge images are visually distinct, unique=" + hashes.size());
    }

    private static int checkImage(String resource, int w, int h, boolean transparent, Set<String> hashes) throws Exception {
        String path = "/" + resource;
        boolean exists = CareerSystemTest.class.getResource(path) != null;
        check(exists, "resource exists: " + resource);
        if (!exists) return 0;
        try (InputStream in = CareerSystemTest.class.getResourceAsStream(path)) {
            BufferedImage img = ImageIO.read(in);
            check(img != null, "image decodes: " + resource);
            if (img == null) return 0;
            check(img.getWidth() == w && img.getHeight() == h,
                    resource + " dimensions " + img.getWidth() + "x" + img.getHeight() + " expected " + w + "x" + h);
            int opaque = 0;
            for (int y = 0; y < img.getHeight(); y++) for (int x = 0; x < img.getWidth(); x++) {
                if (((img.getRGB(x, y) >>> 24) & 0xFF) > 200) opaque++;
            }
            check(opaque > (w * h) / 10, resource + " has real drawn content (" + opaque + " opaque pixels)");
            if (transparent) {
                check(((img.getRGB(0, 0) >>> 24) & 0xFF) == 0, resource + " badge background is transparent");
                int transparentPixels = 0;
                for (int y = 0; y < img.getHeight(); y++) for (int x = 0; x < img.getWidth(); x++) {
                    if (((img.getRGB(x, y) >>> 24) & 0xFF) == 0) transparentPixels++;
                }
                check(transparentPixels > 20, resource + " badge has transparent background pixels");
            }
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(Files.readAllBytes(Path.of(CareerSystemTest.class.getResource(path).toURI())));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            hashes.add(sb.toString());
            return 1;
        }
    }

    // ------------------------------------------------------------------ scenario 1
    private static void scenarioNewPlayerRookie() throws Exception {
        fresh();
        CareerSnapshot s = CareerService.buildDashboard(Db.PROFILE);
        check(s.completedCases == 0 && s.totalCases == 12, "new player: 0/12 cases");
        check(s.rank == Rank.ROOKIE, "new player is ROOKIE");
        check(s.nextRank == Rank.DETECTIVE && s.casesToNextRank == 3, "Rookie needs 3 cases to reach Detective");
        check(s.casesRemainingForCareer == 12, "12 cases remaining for career");
        check(s.caseSlots.size() == 12, "12 case record slots");
        for (int i = 0; i < s.caseSlots.size(); i++) {
            CareerSnapshot.CaseSlot slot = s.caseSlots.get(i);
            check(slot.number == i + 1, "slot number " + (i + 1));
            check(!slot.completed && slot.record == null, "fresh slot is unfinished without record: " + slot.caseId);
            check(slot.status.equals("NOT COMPLETED") || slot.status.equals("LOCKED"), "fresh slot status: " + slot.status);
            check(!slot.clickable(), "unfinished slot is not clickable: " + slot.caseId);
            check(slot.label.equals(String.format("CASE %03d", i + 1)), "fresh slot label " + slot.label);
        }
        check(s.caseSlots.get(0).status.equals("NOT COMPLETED"), "case1 is open and not completed on a new save");
        check(s.caseSlots.get(1).status.equals("NOT COMPLETED"), "case2 is open in the same Rookie rank on a new save");
        check(s.achievements.size() == 7, "seven achievement cards");
        for (CareerSnapshot.AchievementState a : s.achievements) {
            check(!a.unlocked && a.unlockedAt.isEmpty(), "fresh achievement locked: " + a.achievement.title);
            check(a.progressText.matches("0/.*"), "fresh achievement progress starts at 0: " + a.progressText);
        }
        check(ach(s, Achievement.MASTER_OF_DEDUCTION).progressText.equals("0/5 boards"), "Master progress format 0/5 boards");
        check(ach(s, Achievement.UNBREAKABLE_MIND).progressText.equals("0/3 consecutive S Grades"), "Unbreakable format");
        check(ach(s, Achievement.LEGENDARY_DETECTIVE).progressText.equals("0/12 S Grades"), "Legendary format");
        check(dbCount("career_case_records") == 0, "no case records stored for new player");
        check(dbCount("career_achievements") == 0, "no achievements stored for new player");
    }

    private static String label(CareerSnapshot.CaseSlot slot) { return slot.label; }

    // ------------------------------------------------------------------ scenario 2
    private static void scenarioFirstCaseClosed() throws Exception {
        fresh();
        CareerService.CompletionOutcome o = complete(1, false, "case1");
        check(o.newCompletion(), "first completion is a new case record");
        check(o.bestImproved(), "first completion sets the best record");
        check(o.completedCases() == 1, "one completed case");
        check(o.previousRank() == Rank.ROOKIE && o.currentRank() == Rank.ROOKIE && !o.promoted(), "no promotion at 1 case");
        check(o.newlyUnlocked().size() == 1 && o.newlyUnlocked().get(0) == Achievement.FIRST_CASE_CLOSED,
                "first completion unlocks only FIRST CASE CLOSED, got " + o.newlyUnlocked());
        check(unlocked(Achievement.FIRST_CASE_CLOSED), "FIRST CASE CLOSED persisted");
        check(!unlocked(Achievement.FLAWLESS_LOGIC) && !unlocked(Achievement.NO_HINT_NEEDED)
                && !unlocked(Achievement.PERFECT_INVESTIGATION), "non-flawless hinted case does not unlock other badges");
        String at = CareerStore.loadUnlocked(Db.PROFILE).get(Achievement.FIRST_CASE_CLOSED.code);
        check(at != null && !at.isBlank(), "unlock date recorded for FIRST CASE CLOSED");
        check(dbCount("career_case_records") == 1, "exactly one career case record row");
        check(o.score().grade() == Grade.B && o.score().finalScore() == 89, "one hint + one wrong round => 89 B, got "
                + o.score().finalScore() + " " + o.score().grade());

        CareerSnapshot s = CareerService.buildDashboard(Db.PROFILE);
        check(s.completedCases == 1 && s.rank == Rank.ROOKIE && s.casesToNextRank == 2, "dashboard after 1 case");
        CareerSnapshot.CaseSlot c1 = s.caseSlots.get(0);
        check(c1.completed && c1.status.equals("COMPLETED") && c1.clickable(), "case1 slot is completed & clickable");
        check(c1.record != null && c1.record.bestScore == 89 && "B".equals(c1.record.grade), "case1 slot shows saved score/grade");
        check(c1.record.hintsUsed == 1 && c1.record.totalHints == ScoreCalculator.totalHints("case1"), "case1 hint usage recorded");
        check(c1.record.correctFirstAttempts == 9 && c1.record.totalRequiredPlacements == 11,
                "case1 first-attempt stats recorded, got " + c1.record.correctFirstAttempts + "/" + c1.record.totalRequiredPlacements);
        check(c1.record.solvedQuestions == 5 && c1.record.totalQuestions == 5 && c1.record.wrongRounds == 1
                && c1.record.scoringVersion == 2, "case1 solved/wrong-round stats recorded");
        check(Math.abs(c1.record.deductionAccuracy - 9.0 / 11.0) < 1e-9, "deduction accuracy stored");
        check(c1.record.completedAt != null && !c1.record.completedAt.isBlank(), "completion date recorded");
        CareerSnapshot.CaseSlot c2 = s.caseSlots.get(1);
        check(!c2.completed && c2.record == null && c2.status.equals("NOT COMPLETED"), "case2 unlocked but not completed");
        check(ach(s, Achievement.FIRST_CASE_CLOSED).unlocked, "dashboard FIRST CASE CLOSED unlocked");
        check(ach(s, Achievement.FIRST_CASE_CLOSED).progressText.equals("1/1 case completed"), "unlocked progress text");
    }

    // ------------------------------------------------------------------ scenario 3
    private static void scenarioThreeCasesPromoteDetectiveAndHintsAffectGradeOnly() throws Exception {
        fresh();
        // Same perfect board, zero hints => 100 S. One hint => 99 A. Only the grade changes.
        GameState clean = perfectBoard();
        GameState hinted = perfectBoard();
        hinted.recordHintActivation();
        ScoreBreakdown cleanScore = ScoreCalculator.score(clean, "case1");
        ScoreBreakdown hintedScore = ScoreCalculator.score(hinted, "case1");
        check(cleanScore.finalScore() == 100 && cleanScore.grade() == Grade.S, "zero-hint perfect board => 100 S");
        check(hintedScore.finalScore() == 99 && hintedScore.grade() == Grade.A, "one hint with perfect board => 99 A");

        CareerService.CompletionOutcome o1 = complete(1, true, "case1");
        check(o1.score().grade() == Grade.A && o1.completedCases() == 1 && o1.currentRank() == Rank.ROOKIE,
                "hinted case1: grade A, still Rookie");
        CareerService.CompletionOutcome o2 = complete(1, false, "case2");
        check(o2.score().grade() == Grade.A && o2.completedCases() == 2 && o2.currentRank() == Rank.ROOKIE,
                "case2: A, 2 cases still Rookie");
        check(o2.newlyUnlocked().contains(Achievement.FIRST_CASE_CLOSED) == false, "FIRST CASE CLOSED not unlocked twice");
        CareerService.CompletionOutcome o3 = complete(1, false, "case3");
        check(o3.completedCases() == 3, "three distinct completed cases");
        check(o3.previousRank() == Rank.ROOKIE && o3.currentRank() == Rank.DETECTIVE && o3.promoted(),
                "third completed case promotes Rookie -> Detective");
        check(!unlocked(Achievement.PERFECT_INVESTIGATION), "A grades with hints do not unlock Perfect Investigation");
        check(CareerStore.loadUnlocked(Db.PROFILE).keySet().equals(Set.of(Achievement.FIRST_CASE_CLOSED.code)),
                "only First Case Closed unlocked after three hinted/non-perfect cases");
        CareerSnapshot s = CareerService.buildDashboard(Db.PROFILE);
        check(s.rank == Rank.DETECTIVE && s.completedCases == 3, "dashboard shows Detective at 3 cases");
        check(s.nextRank == Rank.SENIOR_DETECTIVE && s.casesToNextRank == 3, "Detective needs 3 more for Senior");
        check(s.sGradeCases == 0, "no S grades recorded");
        for (int i = 0; i < 3; i++) {
            check(s.caseSlots.get(i).completed && s.caseSlots.get(i).record.grade.equals("A"),
                    "case " + (i + 1) + " shows A grade");
        }
    }

    // ------------------------------------------------------------------ scenario 4
    private static void scenarioFlawlessLogic() throws Exception {
        fresh();
        BoardOutcomeHolder h = new BoardOutcomeHolder();
        // non-flawless board first: no Flawless Logic
        CareerService.BoardOutcome bad = board(false);
        check(bad.recorded() && !bad.flawless(), "non-flawless board is recorded as non-flawless");
        check(bad.newlyUnlocked().isEmpty(), "non-flawless board unlocks nothing");
        check(CareerStore.loadStats(Db.PROFILE).boardsCompleted == 1 && CareerStore.loadStats(Db.PROFILE).flawlessBoards == 0,
                "non-flawless board only increments boardsCompleted");

        CareerService.BoardOutcome good = board(true);
        check(good.recorded() && good.flawless(), "perfect first-attempt board is flawless");
        check(good.newlyUnlocked().size() == 1 && good.newlyUnlocked().get(0) == Achievement.FLAWLESS_LOGIC,
                "first flawless board unlocks FLAWLESS LOGIC, got " + good.newlyUnlocked());
        check(unlocked(Achievement.FLAWLESS_LOGIC), "FLAWLESS LOGIC persisted");
        check(CareerStore.loadStats(Db.PROFILE).flawlessBoards == 1 && CareerStore.loadStats(Db.PROFILE).boardsCompleted == 2,
                "career stats count one flawless of two boards");
        CareerSnapshot s = CareerService.buildDashboard(Db.PROFILE);
        check(s.completedCases == 0 && s.rank == Rank.ROOKIE, "board completion is NOT a case completion");
        check(!unlocked(Achievement.FIRST_CASE_CLOSED), "board does not unlock First Case Closed");
        check(ach(s, Achievement.FLAWLESS_LOGIC).unlocked, "dashboard shows FLAWLESS LOGIC unlocked");
        check(ach(s, Achievement.FLAWLESS_LOGIC).unlockedAt != null && !ach(s, Achievement.FLAWLESS_LOGIC).unlockedAt.isBlank(),
                "Flawless Logic unlock date shown");
        check(ach(s, Achievement.MASTER_OF_DEDUCTION).progressText.equals("1/5 boards"), "Master progress counts flawless boards only");
        h.ok = true;
    }

    private static final class BoardOutcomeHolder { boolean ok; }

    // ------------------------------------------------------------------ scenario 5
    private static void scenarioFiveFlawlessBoardsMasterOfDeduction() throws Exception {
        fresh();
        // 1 flawless, 1 ordinary, then 3 more flawless => 4 flawless: Master still locked.
        check(board(true).newlyUnlocked().contains(Achievement.FLAWLESS_LOGIC), "board 1 unlocks Flawless Logic");
        check(board(false).newlyUnlocked().isEmpty(), "ordinary board unlocks nothing");
        check(board(true).newlyUnlocked().isEmpty(), "flawless board 2 unlocks nothing new");
        check(board(true).newlyUnlocked().isEmpty(), "flawless board 3 unlocks nothing new");
        CareerService.BoardOutcome fourth = board(true);
        check(fourth.newlyUnlocked().isEmpty(), "4 flawless boards still locked for Master");
        CareerSnapshot s4 = CareerService.buildDashboard(Db.PROFILE);
        CareerSnapshot.AchievementState master4 = ach(s4, Achievement.MASTER_OF_DEDUCTION);
        check(!master4.unlocked && master4.progressText.equals("4/5 boards"), "Master locked at 4/5 boards");
        check(CareerStore.loadStats(Db.PROFILE).flawlessBoards == 4 && CareerStore.loadStats(Db.PROFILE).boardsCompleted == 5,
                "four flawless of five total boards");
        CareerService.BoardOutcome fifth = board(true);
        check(fifth.newlyUnlocked().size() == 1 && fifth.newlyUnlocked().get(0) == Achievement.MASTER_OF_DEDUCTION,
                "fifth flawless board unlocks MASTER OF DEDUCTION, got " + fifth.newlyUnlocked());
        check(unlocked(Achievement.MASTER_OF_DEDUCTION), "MASTER OF DEDUCTION persisted");
        CareerSnapshot s5 = CareerService.buildDashboard(Db.PROFILE);
        check(ach(s5, Achievement.MASTER_OF_DEDUCTION).unlocked, "dashboard shows Master unlocked");
        check(s5.completedCases == 0 && s5.sGradeCases == 0, "Master of Deduction does not require completed cases or S grades");
        check(CareerStore.loadStats(Db.PROFILE).flawlessBoards == 5 && CareerStore.loadStats(Db.PROFILE).boardsCompleted == 6,
                "five flawless of six total boards");
        // A guarded GameState double-call must not double count the same board.
        GameState st = perfectBoard();
        CareerService.BoardOutcome once = CareerService.recordBoardCompletion(Db.PROFILE, "case1", st, QUESTIONS.length);
        CareerService.BoardOutcome twice = CareerService.recordBoardCompletion(Db.PROFILE, "case1", st, QUESTIONS.length);
        check(once.recorded() && !twice.recorded(), "same GameState board completion recorded once");
        check(CareerStore.loadStats(Db.PROFILE).flawlessBoards == 6, "duplicate board call did not increment");
    }

    // ------------------------------------------------------------------ scenario 6
    private static void scenarioNoHintNeeded() throws Exception {
        fresh();
        CareerService.CompletionOutcome o = complete(0, false, "case1");
        check(o.score().grade() == Grade.A && o.score().finalScore() == 90, "zero hints + one wrong round => 90 A, got "
                + o.score().finalScore() + " " + o.score().grade());
        check(o.score().hintsUsed() == 0, "opening the hint menu contributed 0 hints");
        check(containsOutcome(o.newlyUnlocked(), Achievement.NO_HINT_NEEDED), "zero-hint clear unlocks NO HINT NEEDED");
        check(containsOutcome(o.newlyUnlocked(), Achievement.FIRST_CASE_CLOSED), "first case also unlocks FIRST CASE CLOSED");
        check(!containsOutcome(o.newlyUnlocked(), Achievement.PERFECT_INVESTIGATION), "no S grade, no Perfect Investigation");
        check(!containsOutcome(o.newlyUnlocked(), Achievement.FLAWLESS_LOGIC), "wrong board does not unlock Flawless Logic");
        check(CareerStore.loadStats(Db.PROFILE).noHintClears == 1, "noHintClears counter is 1");
        // Hint opening vs activation rule on GameState.
        GameState st = new GameState();
        st.recordHintOpen(); st.recordHintOpen();
        check(st.hintsUsed == 0 && ScoreCalculator.hintsUsed(st, "case1") == 0, "opening hint menu is free");
        st.recordHintActivation();
        check(st.hintsUsed == 1 && ScoreCalculator.hintsUsed(st, "case1") == 1, "only actual reveal counts");
    }

    // ------------------------------------------------------------------ scenario 7
    private static void scenarioSGradeUnlocksPerfectInvestigation() throws Exception {
        fresh();
        CareerService.CompletionOutcome o = complete(0, true, "case1");
        check(o.score().finalScore() == 100 && o.score().grade() == Grade.S, "perfect run => 100 S");
        check(o.score().perfect(), "perfect flag set");
        check(containsOutcome(o.newlyUnlocked(), Achievement.PERFECT_INVESTIGATION), "S grade unlocks PERFECT INVESTIGATION");
        check(containsOutcome(o.newlyUnlocked(), Achievement.NO_HINT_NEEDED), "zero hints also unlocks NO HINT NEEDED");
        check(containsOutcome(o.newlyUnlocked(), Achievement.FIRST_CASE_CLOSED), "first case unlocks FIRST CASE CLOSED");
        check(unlocked(Achievement.PERFECT_INVESTIGATION), "PERFECT INVESTIGATION persisted");
        CareerSnapshot s = CareerService.buildDashboard(Db.PROFILE);
        check(s.sGradeCases == 1, "dashboard counts one S grade");
        check(ach(s, Achievement.PERFECT_INVESTIGATION).unlocked, "dashboard shows Perfect Investigation unlocked");
        check(!ach(s, Achievement.UNBREAKABLE_MIND).unlocked
                && ach(s, Achievement.UNBREAKABLE_MIND).progressText.equals("1/3 consecutive S Grades"), "streak at 1/3");
    }

    // ------------------------------------------------------------------ scenario 8
    private static void scenarioThreeConsecutiveSUnlocksUnbreakableMind() throws Exception {
        fresh();
        CareerService.CompletionOutcome a = complete(0, true, "case1");
        check(!containsOutcome(a.newlyUnlocked(), Achievement.UNBREAKABLE_MIND), "1 S doesn't unlock Unbreakable Mind");
        CareerService.CompletionOutcome b = complete(0, true, "case2");
        check(!containsOutcome(b.newlyUnlocked(), Achievement.UNBREAKABLE_MIND), "2 consecutive S don't unlock yet");
        CareerSnapshot s2 = CareerService.buildDashboard(Db.PROFILE);
        check(!ach(s2, Achievement.UNBREAKABLE_MIND).unlocked
                && ach(s2, Achievement.UNBREAKABLE_MIND).progressText.equals("2/3 consecutive S Grades"), "streak at 2/3");
        CareerService.CompletionOutcome breakStreak = complete(1, false, "case3");
        check(!containsOutcome(breakStreak.newlyUnlocked(), Achievement.UNBREAKABLE_MIND), "non-S breaks the streak");
        CareerSnapshot sBreak = CareerService.buildDashboard(Db.PROFILE);
        check(CareerStore.loadStats(Db.PROFILE).currentSStreak == 0 && CareerStore.loadStats(Db.PROFILE).bestSStreak == 2,
                "streak reset to 0, best kept at 2");
        check(ach(sBreak, Achievement.UNBREAKABLE_MIND).progressText.equals("0/3 consecutive S Grades"), "locked streak shows 0/3 after break");
        check(!unlocked(Achievement.UNBREAKABLE_MIND), "broken streak kept badge locked");

        // Replay case3 as S (improves best record to S, current streak 1), then case4 and case5 as S.
        CareerService.CompletionOutcome c3 = complete(0, true, "case3");
        check(c3.score().grade() == Grade.S && !containsOutcome(c3.newlyUnlocked(), Achievement.UNBREAKABLE_MIND), "streak 1/3");
        CareerService.CompletionOutcome c4 = complete(0, true, "case4");
        check(!containsOutcome(c4.newlyUnlocked(), Achievement.UNBREAKABLE_MIND), "streak 2/3");
        CareerService.CompletionOutcome c5 = complete(0, true, "case5");
        check(containsOutcome(c5.newlyUnlocked(), Achievement.UNBREAKABLE_MIND),
                "third consecutive S unlocks UNBREAKABLE MIND, got " + c5.newlyUnlocked());
        check(unlocked(Achievement.UNBREAKABLE_MIND), "UNBREAKABLE MIND persisted");
        CareerStatsHolder h = new CareerStatsHolder();
        check(CareerStore.loadStats(Db.PROFILE).currentSStreak == 3 && CareerStore.loadStats(Db.PROFILE).bestSStreak == 3,
                "current & best S streak are 3");
        CareerSnapshot s5 = CareerService.buildDashboard(Db.PROFILE);
        check(ach(s5, Achievement.UNBREAKABLE_MIND).unlocked, "dashboard shows Unbreakable Mind unlocked");
    }

    private static final class CareerStatsHolder { }

    // ------------------------------------------------------------------ scenario 9
    private static void scenarioTwelveSUnlocksLegendaryDetective() throws Exception {
        fresh();
        for (int i = 1; i <= 11; i++) {
            String caseId = "case" + i;
            CareerService.CompletionOutcome o = complete(0, true, caseId);
            check(o.score().grade() == Grade.S, caseId + " S grade");
            check(o.completedCases() == i, "completed count " + i);
            if (i == 3) check(o.promoted() && o.currentRank() == Rank.DETECTIVE, "3 cases -> Detective");
            if (i == 6) check(o.promoted() && o.currentRank() == Rank.SENIOR_DETECTIVE, "6 cases -> Senior Detective");
            if (i == 9) check(o.promoted() && o.currentRank() == Rank.SERGEANT, "9 cases -> Sergeant");
            if (i == 3) check(containsOutcome(o.newlyUnlocked(), Achievement.UNBREAKABLE_MIND), "3 consecutive S unlock Unbreakable Mind");
            check(!containsOutcome(o.newlyUnlocked(), Achievement.LEGENDARY_DETECTIVE), "Legendary locked before 12 S (" + i + ")");
        }
        CareerSnapshot s11 = CareerService.buildDashboard(Db.PROFILE);
        check(s11.rank == Rank.SERGEANT && s11.completedCases == 11 && s11.sGradeCases == 11, "11 S cases -> Sergeant, Legendary still locked");
        CareerSnapshot.AchievementState leg11 = ach(s11, Achievement.LEGENDARY_DETECTIVE);
        check(!leg11.unlocked && leg11.progressText.equals("11/12 S Grades"), "Legendary progress 11/12 S Grades");

        // 12th case completed with a non-S grade: rank still Sergeant, Legendary still locked.
        CareerService.CompletionOutcome c12a = complete(1, false, "case12");
        check(c12a.score().grade() != Grade.S && c12a.completedCases() == 12, "case12 completed with A");
        check(c12a.currentRank() == Rank.SERGEANT && !containsOutcome(c12a.newlyUnlocked(), Achievement.LEGENDARY_DETECTIVE),
                "A grade on case12 does not unlock Legendary");
        CareerSnapshot s12a = CareerService.buildDashboard(Db.PROFILE);
        check(s12a.casesRemainingForCareer == 0 && s12a.nextRank == null && s12a.casesToNextRank == 0,
                "Sergeant is the final rank with 12/12 cases");
        check(!ach(s12a, Achievement.LEGENDARY_DETECTIVE).unlocked
                && ach(s12a, Achievement.LEGENDARY_DETECTIVE).progressText.equals("11/12 S Grades"), "still 11/12 S Grades");

        // Replay case12 as S: best improves to S and Legendary unlocks.
        CareerService.CompletionOutcome c12b = complete(0, true, "case12");
        check(c12b.bestImproved() && c12b.bestRecord().bestScore == 100 && "S".equals(c12b.bestRecord().grade),
                "improved replay sets case12 best to 100 S");
        check(c12b.newCompletion() == false && c12b.completedCases() == 12, "replay case12 does not add a 13th case");
        check(containsOutcome(c12b.newlyUnlocked(), Achievement.LEGENDARY_DETECTIVE),
                "S grade in all 12 cases unlocks LEGENDARY DETECTIVE, got " + c12b.newlyUnlocked());
        CareerSnapshot s12b = CareerService.buildDashboard(Db.PROFILE);
        check(s12b.completedCases == 12 && s12b.sGradeCases == 12 && s12b.rank == Rank.SERGEANT,
                "dashboard: 12/12 cases, 12 S grades, Sergeant");
        check(ach(s12b, Achievement.LEGENDARY_DETECTIVE).unlocked, "dashboard shows Legendary Detective unlocked");
        check(s12b.careerProgress == 1.0, "career progress 100%");
        check(s12b.caseSlots.size() == 12 && s12b.caseSlots.stream().allMatch(x -> x.completed && x.clickable()),
                "all 12 slots completed & clickable");
        check(dbCount("career_case_records") == 12, "exactly 12 career case rows (no duplicate rows from replays)");
        check(unlocked(Achievement.FIRST_CASE_CLOSED) && unlocked(Achievement.NO_HINT_NEEDED)
                && unlocked(Achievement.PERFECT_INVESTIGATION) && unlocked(Achievement.UNBREAKABLE_MIND)
                && unlocked(Achievement.LEGENDARY_DETECTIVE), "case-driven achievements all persisted");
    }

    // ------------------------------------------------------------------ scenario 10
    private static void scenarioReplayDoesNotDuplicateProgress() throws Exception {
        fresh();
        CareerService.CompletionOutcome first = complete(1, false, "case1");
        check(first.newCompletion() && first.completedCases() == 1, "first case1 completion");
        String firstUnlock = CareerStore.loadUnlocked(Db.PROFILE).get(Achievement.FIRST_CASE_CLOSED.code);
        CareerService.CompletionOutcome replay = complete(1, false, "case1");
        check(!replay.newCompletion(), "replay is not a new case record");
        check(replay.completedCases() == 1, "replay does not increase completed case count");
        check(replay.currentRank() == Rank.ROOKIE && !replay.promoted(), "replay gives no rank progress");
        check(replay.newlyUnlocked().isEmpty(), "replay does not re-unlock achievements");
        check(replay.stats().totalCompletions == 2, "playthrough completions counter increments");
        check(replay.bestRecord().completions == 2, "case record completions increments");
        check(dbCount("career_case_records") == 1, "still one career_case_records row after replay");
        check(dbCount("career_achievements") == 1, "still one achievement row after replay");
        CareerSnapshot s = CareerService.buildDashboard(Db.PROFILE);
        check(s.completedCases == 1 && s.caseSlots.stream().filter(x -> x.completed).count() == 1,
                "dashboard still counts one completed case");
        check(CareerStore.loadUnlocked(Db.PROFILE).get(Achievement.FIRST_CASE_CLOSED.code).equals(firstUnlock),
                "original unlock date preserved on replay");
        check(s.stats.totalCompletions == 2, "dashboard shows 2 playthrough completions");
        // Case2 then replay case1: two distinct cases, not three.
        complete(1, false, "case2");
        CareerService.CompletionOutcome replayAgain = complete(0, true, "case1");
        check(replayAgain.completedCases() == 2 && replayAgain.currentRank() == Rank.ROOKIE && !replayAgain.promoted(),
                "two distinct cases still Rookie after replaying case1");
        check(dbCount("career_case_records") == 2, "still two career_case_records rows");
    }

    // ------------------------------------------------------------------ scenario 11
    private static void scenarioWorseReplayKeepsBestRecord() throws Exception {
        fresh();
        CareerService.CompletionOutcome best = complete(0, true, "case1");
        check(best.score().finalScore() == 100 && best.score().grade() == Grade.S, "first run 100 S");
        check(unlocked(Achievement.PERFECT_INVESTIGATION), "Perfect Investigation unlocked by S");
        int completionsBefore = best.bestRecord().completions;
        String completedAtBefore = best.bestRecord().completedAt;

        CareerService.CompletionOutcome worse = complete(1, false, "case1");
        check(worse.score().finalScore() == 89 && worse.score().grade() == Grade.B, "worse replay scored 89 B");
        check(!worse.newCompletion(), "worse replay is not a new case");
        check(!worse.bestImproved(), "worse replay does not improve best");
        CaseRecord kept = worse.bestRecord();
        check(kept.bestScore == 100 && "S".equals(kept.grade), "best score/grade kept 100 S");
        check(kept.hintsUsed == 0 && kept.totalHints == ScoreCalculator.totalHints("case1"),
                "best hint record kept (0 hints)");
        check(kept.correctFirstAttempts == 11 && kept.totalRequiredPlacements == 11 && Math.abs(kept.deductionAccuracy - 1.0) < 1e-9,
                "best first-attempt deduction stats kept");
        check(kept.completions == completionsBefore + 1, "completions still increments on worse replay");
        check(kept.completedAt != null && kept.completedAt.equals(completedAtBefore), "first completion date kept");
        check(unlocked(Achievement.PERFECT_INVESTIGATION), "achievement preserved after worse replay");
        check(unlocked(Achievement.NO_HINT_NEEDED), "No Hint Needed preserved");
        CareerSnapshot s = CareerService.buildDashboard(Db.PROFILE);
        CareerSnapshot.CaseSlot c1 = s.caseSlots.get(0);
        check(c1.record.bestScore == 100 && "S".equals(c1.record.grade), "dashboard slot keeps best 100 S");
        check(s.sGradeCases == 1, "S grade count not lost by worse replay");
        check(s.stats.currentSStreak == 0 && s.stats.bestSStreak == 1, "worse replay breaks current streak but keeps best streak");
        check(s.stats.noHintClears == 1, "no-hint clear count not inflated by hinted replay");
        check(dbCount("career_case_records") == 1, "one row stored");

        // Better replay DOES replace the stored best.
        CareerService.CompletionOutcome low = complete(1, false, "case2");
        check(low.bestRecord().bestScore == 98 && "A".equals(low.bestRecord().grade), "case2 first run 98 A");
        CareerService.CompletionOutcome improved = complete(0, true, "case2");
        check(improved.bestImproved(), "improved replay replaces best");
        CaseRecord rec2 = CareerStore.loadCaseRecords(Db.PROFILE).get("case2");
        check(rec2.bestScore == 100 && "S".equals(rec2.grade) && rec2.hintsUsed == 0 && rec2.completions == 2,
                "case2 stored best updated to 100 S, completions 2");
    }

    // ------------------------------------------------------------------ scenario 12
    private static void scenarioRestartPersistenceAndJsonFallback() throws Exception {
        fresh();
        String name = "Detective Persistence";
        SaveStore.setName(Db.PROFILE, name);
        board(true); // Flawless Logic unlocked from board
        CareerService.CompletionOutcome o = complete(0, true, "case1"); // case1 S, First/NoHint/Perfect
        check(o.completedCases() == 1 && unlocked(Achievement.FLAWLESS_LOGIC), "state created before restart");

        // Simulated restart: re-open the existing database from disk.
        check(Db.init(), "Db.init on existing save succeeds: " + Db.lastError());
        CareerSnapshot s = CareerService.buildDashboard(Db.PROFILE);
        check(s.detectiveName.equals(name), "detective name persisted");
        check(s.completedCases == 1 && s.rank == Rank.ROOKIE, "rank/count persisted after restart");
        CareerSnapshot.CaseSlot c1 = s.caseSlots.get(0);
        check(c1.completed && c1.record.bestScore == 100 && "S".equals(c1.record.grade), "case record persisted after restart");
        check(c1.record.hintsUsed == 0 && c1.record.correctFirstAttempts == 11, "score details persisted after restart");
        check(c1.record.solvedQuestions == 5 && c1.record.totalQuestions == 5 && c1.record.wrongRounds == 0
                && c1.record.scoringVersion == 2 && Math.abs(c1.record.deductionScore - 50.0) < 1e-9,
                "solved/wrong-round scoring details persisted after restart");
        check(s.stats.flawlessBoards == 1 && s.stats.boardsCompleted == 1, "board stats persisted after restart");
        Map<String, String> unlocks = CareerStore.loadUnlocked(Db.PROFILE);
        check(unlocks.containsKey(Achievement.FLAWLESS_LOGIC.code)
                && unlocks.containsKey(Achievement.FIRST_CASE_CLOSED.code)
                && unlocks.containsKey(Achievement.NO_HINT_NEEDED.code)
                && unlocks.containsKey(Achievement.PERFECT_INVESTIGATION.code), "unlocked achievements persisted after restart");
        check(unlocks.get(Achievement.FLAWLESS_LOGIC.code) != null && !unlocks.get(Achievement.FLAWLESS_LOGIC.code).isBlank(),
                "unlock date persisted after restart");
        check(Files.isRegularFile(dir.resolve("career_fallback.json")), "JSON fallback mirror exists next to save DB");

        // JSON fallback check: make the DB unavailable, the dashboard must still read the mirrored data.
        Path backupDb = dir.resolve("db_saved_for_fallback.db");
        Files.move(Db.dbFile(), backupDb);
        try {
            CareerSnapshot fb = CareerService.buildDashboard(Db.PROFILE);
            check(fb.completedCases == 1 && fb.rank == Rank.ROOKIE, "JSON fallback preserves completed count/rank");
            check(fb.caseSlots.get(0).completed && fb.caseSlots.get(0).record.bestScore == 100
                    && "S".equals(fb.caseSlots.get(0).record.grade), "JSON fallback preserves best case record");
            check(fb.caseSlots.get(0).record.solvedQuestions == 5 && fb.caseSlots.get(0).record.totalQuestions == 5
                    && fb.caseSlots.get(0).record.wrongRounds == 0 && fb.caseSlots.get(0).record.scoringVersion == 2,
                    "JSON fallback preserves solved/wrong-round scoring details");
            check(fb.stats.flawlessBoards == 1 && fb.stats.boardsCompleted == 1, "JSON fallback preserves board stats");
            check(ach(fb, Achievement.FLAWLESS_LOGIC).unlocked && ach(fb, Achievement.PERFECT_INVESTIGATION).unlocked,
                    "JSON fallback preserves unlocked badges");
        } finally {
            // Db.conn() may have created an empty placeholder file when the DB was missing.
            Files.deleteIfExists(Db.dbFile());
            Files.move(backupDb, Db.dbFile());
        }
        check(Db.init(), "Db re-opens after fallback check");
        check(CareerService.buildDashboard(Db.PROFILE).completedCases == 1, "DB still intact after fallback check");
    }

    // ------------------------------------------------------------------ rank thresholds & slots
    private static void scenarioRankThresholdsAndDashboardSlots() throws Exception {
        fresh();
        int[] promotedAt = {-1, -1, -1, -1};
        for (int i = 1; i <= 12; i++) {
            CareerService.CompletionOutcome o = complete(0, true, "case" + i);
            if (o.promoted()) promotedAt[o.currentRank().ordinal()] = i;
            check(o.completedCases() == i, "distinct completed count grows to " + i);
            CareerSnapshot s = CareerService.buildDashboard(Db.PROFILE);
            check(s.caseSlots.get(i - 1).completed && s.caseSlots.get(i - 1).status.equals("COMPLETED"),
                    "slot " + i + " completed");
            check(s.caseSlots.stream().filter(x -> x.completed).count() == i, "exactly " + i + " completed slots visible");
            for (int j = i; j < 12; j++) {
                CareerSnapshot.CaseSlot x = s.caseSlots.get(j);
                check(!x.completed && x.record == null && (x.status.equals("LOCKED") || x.status.equals("NOT COMPLETED")),
                        "unfinished slot " + (j + 1) + " shows no score/grade");
            }
            if (i <= 2) check(s.rank == Rank.ROOKIE && s.casesToNextRank == 3 - i, "Rookie at " + i);
            if (i >= 3 && i <= 5) check(s.rank == Rank.DETECTIVE && s.casesToNextRank == 6 - i, "Detective at " + i);
            if (i >= 6 && i <= 8) check(s.rank == Rank.SENIOR_DETECTIVE && s.casesToNextRank == 9 - i, "Senior at " + i);
            if (i >= 9) check(s.rank == Rank.SERGEANT && s.casesToNextRank == 0 && s.casesRemainingForCareer == 12 - i,
                    "Sergeant at " + i);
        }
        check(promotedAt[Rank.DETECTIVE.ordinal()] == 3, "promotion notification triggers at case 3");
        check(promotedAt[Rank.SENIOR_DETECTIVE.ordinal()] == 6, "promotion at case 6");
        check(promotedAt[Rank.SERGEANT.ordinal()] == 9, "promotion at case 9");
        check(promotedAt[Rank.ROOKIE.ordinal()] == -1, "no promotion into starting rank");
        CareerSnapshot end = CareerService.buildDashboard(Db.PROFILE);
        check(end.completedCases == 12 && end.rank == Rank.SERGEANT && end.casesRemainingForCareer == 0
                && end.nextRank == null && end.caseSlots.stream().allMatch(x -> x.completed), "completed career state");
        CareerDefinitionHolder h = new CareerDefinitionHolder();
        check(CaseRegistry.get().all().size() == 12, "12 planned cases in registry");
    }

    private static final class CareerDefinitionHolder { }

    // ------------------------------------------------------------------ scoring edge cases
    private static void scenarioScoringEdgeCases() throws Exception {
        // No hints configured: totalHints == 0 => full hint score 50.
        GameState none = new GameState();
        ScoreBreakdown plain = ScoreCalculator.score(none, "case12");
        check(plain.totalHints() == 0 && plain.hintScore() == 50.0, "no hints => full HintScore 50");
        check(plain.totalRequiredPlacements() == 0 && plain.deductionScore() == 50.0, "no board => full DeductionScore 50");
        check(plain.finalScore() == 100 && plain.grade() == Grade.S, "no-hint/no-board clean completion is 100 S");
        check(plain.deductionAccuracy() == 1.0 && plain.perfect(), "no board accuracy is full and perfect");

        // Formulas and rounding with real catalog totals.
        int total = ScoreCalculator.totalHints("case1");
        check(total > 0, "case1 hints loaded");
        GameState st = oneWrongBoard();
        st.recordHintActivation();
        ScoreBreakdown sc = ScoreCalculator.score(st, "case1");
        double expectedHint = 50.0 * (1.0 - 1.0 / total);
        // One wrong round on Q1 is within max(3, 2): all question shares earned, no perfect bonus.
        double expectedDeduction = 10.0 + 30.0;
        check(Math.abs(sc.hintScore() - expectedHint) < 1e-9, "HintScore formula uses floating division");
        check(Math.abs(sc.deductionScore() - expectedDeduction) < 1e-9, "DeductionScore uses base + question shares");
        check(sc.finalScore() == (int) Math.round(expectedHint + expectedDeduction), "FinalScore = round(hint + deduction)");
        check(sc.hintsUsed() == 1 && sc.totalHints() == total, "hint counts recorded");
        check(sc.correctFirstAttempts() == 9 && sc.totalRequiredPlacements() == 11, "first-attempt counts recorded");
        check(sc.solvedQuestions() == 5 && sc.totalQuestions() == 5 && sc.wrongRounds() == 1,
                "solved/wrong-round counts recorded");
        check(!sc.flawlessDeduction() && !sc.perfect(), "wrong round loses perfect/flawless bonus");
        check(sc.grade() == Grade.B, "score 89 -> B");

        // No hint reveal at all but one wrong round within allowance: 50 + 40 = 90 A.
        GameState noHintWrong = oneWrongBoard();
        ScoreBreakdown nh = ScoreCalculator.score(noHintWrong, "case1");
        check(nh.hintsUsed() == 0 && nh.hintScore() == 50.0, "no hints => 50 hint score");
        check(nh.finalScore() == 90 && nh.grade() == Grade.A, "90 A for zero hints + one wrong round solved");

        // Perfect board with a hint keeps the full 50 deduction but cannot be S.
        GameState hintedPerfect = perfectBoard();
        hintedPerfect.recordHintActivation();
        ScoreBreakdown hp = ScoreCalculator.score(hintedPerfect, "case1");
        check(hp.deductionScore() == 50.0 && hp.flawlessDeduction(), "perfect board still earns 50 deduction with a hint");
        check(hp.finalScore() == 99 && hp.grade() == Grade.A && !hp.perfect(), "hint caps perfect board at 99 A");

        // All wrong first attempts, never solved: only the 10 base deduction marks remain.
        GameState allWrong = new GameState();
        for (int i = 0; i < QUESTIONS.length; i++) allWrong.recordBoardAttempt(QUESTIONS[i], REQUIRED[i], false);
        ScoreBreakdown aw = ScoreCalculator.score(allWrong, "case1");
        check(aw.correctFirstAttempts() == 0 && Math.abs(aw.deductionScore() - 10.0) < 1e-9,
                "all unsolved => base 10 deduction");
        check(aw.solvedQuestions() == 0 && aw.totalQuestions() == 5 && aw.wrongRounds() == 5,
                "all unsolved stats recorded");
        check(aw.finalScore() == 60 && aw.grade() == Grade.C, "zero hints, base deduction only -> 60 C");

        // Wrong-round allowance: max(3, n_q). Q1 has 2 notes (allowance 3); Q4 has 3 notes (allowance 3).
        check(ScoreCalculator.allowedWrongRounds(2) == 3 && ScoreCalculator.allowedWrongRounds(3) == 3
                && ScoreCalculator.allowedWrongRounds(6) == 6, "allowedWrongRounds = max(3, n_q)");
        ScoreBreakdown withinQ1 = ScoreCalculator.score(boardWithWrongRounds(3, 0, 0, 0, 0), "case1");
        check(Math.abs(withinQ1.deductionScore() - 40.0) < 1e-9 && withinQ1.wrongRounds() == 3,
                "3 wrong rounds on a 2-note question still earns its full share");
        check(withinQ1.finalScore() == 90 && withinQ1.grade() == Grade.A, "full shares without perfect bonus -> 90 A");

        ScoreBreakdown overQ1 = ScoreCalculator.score(boardWithWrongRounds(4, 0, 0, 0, 0), "case1");
        double expectedOverQ1Ded = 10.0 + (15.0 * 2 + 30.0 * 9) / 11.0;
        check(Math.abs(overQ1.deductionScore() - expectedOverQ1Ded) < 1e-9,
                "4 wrong rounds on Q1 drops only Q1 to half share, got " + overQ1.deductionScore());
        check(overQ1.finalScore() == 87 && overQ1.grade() == Grade.B, "note-weighted half share -> 87 B");

        ScoreBreakdown withinQ4 = ScoreCalculator.score(boardWithWrongRounds(0, 0, 0, 3, 0), "case1");
        check(Math.abs(withinQ4.deductionScore() - 40.0) < 1e-9, "3 wrong rounds on 3-note Q4 still earns full share");

        ScoreBreakdown overQ4 = ScoreCalculator.score(boardWithWrongRounds(0, 0, 0, 4, 0), "case1");
        double expectedOverQ4Ded = 10.0 + (30.0 * 8 + 15.0 * 3) / 11.0;
        check(Math.abs(overQ4.deductionScore() - expectedOverQ4Ded) < 1e-9,
                "4 wrong rounds on Q4 drops only Q4 to half share, got " + overQ4.deductionScore());
        check(overQ4.finalScore() == 86 && overQ4.grade() == Grade.B, "large-question half share -> 86 B");

        // Never-solved question earns zero question marks, but solved questions keep their shares + base.
        GameState unsolved = new GameState();
        unsolved.recordBoardSubmission(Q1, REQUIRED[0], false);
        for (int i = 1; i < QUESTIONS.length; i++) unsolved.recordBoardSubmission(QUESTIONS[i], REQUIRED[i], true);
        ScoreBreakdown un = ScoreCalculator.score(unsolved, "case1");
        double expectedUnsolvedDed = 10.0 + (30.0 * 9) / 11.0;
        check(un.solvedQuestions() == 4 && un.totalQuestions() == 5 && un.wrongRounds() == 1,
                "unsolved question tracked separately");
        check(Math.abs(un.deductionScore() - expectedUnsolvedDed) < 1e-9,
                "never-solved question earns 0, solved questions keep shares");
        check(un.finalScore() == 85 && un.grade() == Grade.B, "unsolved Q1 with zero hints -> 85 B");

        // Legacy GameState JSON saved before wrong-round tracking is inferred safely.
        GameState legacySolved = GameState.fromJson("{\"flags\":[\"detective_board_" + Q1 + "\"],"
                + "\"boardQuestionStats\":{\"" + Q1 + "\":{\"requiredPlacements\":2,\"firstAttemptCorrect\":false,\"attempts\":2}}}");
        check(legacySolved.boardSolved(Q1) && legacySolved.boardWrongRounds(Q1) == 1
                && legacySolved.boardAttempts(Q1) == 2, "legacy save infers solved question with one wrong round");
        GameState legacyUnsolved = GameState.fromJson("{\"boardQuestionStats\":{\"" + Q1
                + "\":{\"requiredPlacements\":2,\"firstAttemptCorrect\":false,\"attempts\":1}}}");
        check(!legacyUnsolved.boardSolved(Q1) && legacyUnsolved.boardWrongRounds(Q1) == 1,
                "legacy save infers unsolved question wrong round");

        // Grades by score band.
        check(Grade.fromScore(100, true) == Grade.S && Grade.fromScore(100, false) == Grade.A, "S only when perfect");
        check(Grade.fromScore(99, true) == Grade.A && Grade.fromScore(90, true) == Grade.A, "A = 90-99");
        check(Grade.fromScore(89, false) == Grade.B && Grade.fromScore(70, false) == Grade.B, "B = 70-89");
        check(Grade.fromScore(69, false) == Grade.C && Grade.fromScore(50, false) == Grade.C, "C = 50-69");
        check(Grade.fromScore(49, false) == Grade.D && Grade.fromScore(0, false) == Grade.D, "D = 0-49");

        // HintSelector itself never increments hintsUsed (UI counts activations).
        GameState purity = new GameState();
        var hints = HintCatalog.forCase("case1");
        check(!hints.isEmpty(), "hints exist");
        if (!hints.isEmpty()) {
            HintSelector.revealNext(purity, hints.get(0));
            check(purity.hintsUsed == 0, "HintSelector does not increment hintsUsed");
        }
    }
}
