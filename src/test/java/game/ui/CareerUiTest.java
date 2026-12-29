package game.ui;

import game.content.CaseRegistry;
import game.db.Db;
import game.db.SaveStore;
import game.engine.GameState;
import game.engine.career.Achievement;
import game.engine.career.CareerService;
import game.engine.career.CareerSnapshot;
import game.engine.career.Rank;
import game.engine.career.ScoreBreakdown;
import game.engine.career.ScoreCalculator;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.Effect;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

/**
 * JavaFX UI verification for the Achievement & Detective Career dashboard.
 * Runs against a temporary save folder (-Dbj.data) and never touches the real save database.
 *
 * Checks:
 *  - Office menu has exactly one ACHIEVEMENT entry and opens the dashboard.
 *  - Fresh save dashboard: Rookie rank, 12 case slots (NOT COMPLETED / LOCKED, darkened),
 *    7 locked badges (grayscale ColorAdjust, descriptions, 0 progress).
 *  - Back button returns to the office.
 *  - After playing cases: dashboard refreshes to Detective, shows completed records,
 *    opens the detailed Case Closed report, closes it via button and Escape.
 *  - Unlocked badges are full color with gold highlight and unlock dates; locked badges keep
 *    grayscale effect and show real progress (1/5 boards, 3/12 S Grades).
 *  - Promotion and achievement notifications render rank/badge art and text.
 *  - Full career: Sergeant completed state, all 12 records clickable, Escape returns to office.
 */
public final class CareerUiTest {
    private static int checks;
    private static final List<String> failures = new ArrayList<>();
    private static Path dir;
    private static CareerService.CompletionOutcome outcome3;

    private static void check(boolean ok, String msg) {
        checks++;
        if (!ok) {
            failures.add(msg);
            System.out.println("  FAIL: " + msg);
        }
    }

    public static void main(String[] args) throws Exception {
        dir = Path.of(System.getProperty("java.io.tmpdir"), "bj_career_ui_test_" + System.nanoTime());
        Files.createDirectories(dir);
        System.setProperty("bj.data", dir.toString());

        CountDownLatch started = new CountDownLatch(1);
        try {
            Platform.startup(started::countDown);
            if (!started.await(15, TimeUnit.SECONDS)) throw new IllegalStateException("JavaFX did not start");
            check(Db.init(), "Db.init on fresh temp save: " + Db.lastError());
            SaveStore.setName(Db.PROFILE, "Detective Tester");
            Session.name = "Detective Tester";
            installView();
            runAll();
        } catch (Throwable t) {
            failures.add("Unhandled: " + t);
            t.printStackTrace();
        } finally {
            try { Platform.exit(); } catch (Throwable ignored) { }
            cleanup();
        }
        if (!failures.isEmpty()) {
            for (String f : failures) System.err.println("FAIL: " + f);
            throw new AssertionError(failures.size() + " career UI check(s) failed");
        }
        System.out.println("ALL CAREER UI CHECKS PASSED: " + checks + " checks");
    }

    // ------------------------------------------------------------------ harness
    private static void installView() throws Exception {
        runFx(() -> {
            try {
                Field viewField = App.class.getDeclaredField("view");
                viewField.setAccessible(true);
                viewField.set(null, new Pane());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    private static <T> T fx(Callable<T> action) throws Exception {
        if (Platform.isFxApplicationThread()) return action.call();
        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);
        try {
            return task.get(20, TimeUnit.SECONDS);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception ex) throw ex;
            if (cause instanceof Error err) throw err;
            throw new RuntimeException(cause);
        }
    }

    private static void runFx(Runnable action) throws Exception {
        fx(() -> { action.run(); return null; });
    }

    private static void cleanup() {
        try (var s = Files.walk(dir)) {
            s.sorted(java.util.Comparator.reverseOrder()).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (Exception ignored) { }
            });
        } catch (Exception ignored) { }
    }

    // ------------------------------------------------------------------ node helpers
    private static List<Node> allNodes(Node root) {
        List<Node> out = new ArrayList<>();
        if (root == null) return out;
        out.add(root);
        if (root instanceof Parent p) {
            for (Node child : p.getChildrenUnmodifiable()) out.addAll(allNodes(child));
        }
        return out;
    }

    private static Node findById(Node root, String id) {
        for (Node n : allNodes(root)) if (id.equals(n.getId())) return n;
        return null;
    }

    private static List<Label> labels(Node root) {
        List<Label> out = new ArrayList<>();
        for (Node n : allNodes(root)) if (n instanceof Label l) out.add(l);
        return out;
    }

    private static String norm(String s) {
        if (s == null) return null;
        return s.replace('\u2013', '-').replace('\u2014', '-').replace('\u00b7', '*');
    }

    private static boolean hasLabel(Node root, String substring) {
        for (Label l : labels(root)) {
            if (l.getText() != null && norm(l.getText()).contains(norm(substring))) return true;
        }
        return false;
    }

    private static long exactLabelCount(Node root, String text) {
        return labels(root).stream().filter(l -> norm(text).equals(norm(l.getText()))).count();
    }

    private static List<Button> buttons(Node root) {
        List<Button> out = new ArrayList<>();
        for (Node n : allNodes(root)) if (n instanceof Button b) out.add(b);
        return out;
    }

    private static Button buttonByText(Node root, String text) {
        for (Button b : buttons(root)) if (text.equals(b.getText())) return b;
        return null;
    }

    private static boolean hasImageContaining(Node root, String part) {
        for (Node n : allNodes(root)) {
            if (n instanceof ImageView iv && iv.getImage() != null && iv.getImage().getUrl() != null
                    && iv.getImage().getUrl().contains(part)) return true;
        }
        return false;
    }

    private static boolean hasLockedGrayscale(Node root) {
        for (Node n : allNodes(root)) {
            if (n instanceof ImageView iv) {
                Effect e = iv.getEffect();
                if (e instanceof ColorAdjust ca && Math.abs(ca.getSaturation() + 1.0) < 1e-9 && ca.getBrightness() < 0) return true;
            }
        }
        return false;
    }

    private static boolean hasImageEffect(Node root) {
        for (Node n : allNodes(root)) if (n instanceof ImageView iv && iv.getEffect() != null) return true;
        return false;
    }

    private static String labelText(Node root, String id) {
        Node n = findById(root, id);
        return n instanceof Label l ? l.getText() : null;
    }

    private static KeyEvent escape() {
        return new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false, false, false, false);
    }

    private static AchievementDashboardScreen waitForDashboard(String expectedRank) throws Exception {
        long deadline = System.currentTimeMillis() + 10_000;
        while (System.currentTimeMillis() < deadline) {
            AchievementDashboardScreen d = fx(() -> App.current() instanceof AchievementDashboardScreen s ? s : null);
            if (d != null) {
                boolean ready = fx(() -> {
                    Node n = findById(d, "current-rank-name");
                    return n instanceof Label l && expectedRank.equals(l.getText());
                });
                if (ready) return d;
            }
            Thread.sleep(35);
        }
        throw new AssertionError("Dashboard did not load with rank " + expectedRank);
    }

    // ------------------------------------------------------------------ gameplay helpers
    private static final String[] QUESTIONS = {
            "q1_real_murder_weapon", "q2_framing_nann_khin", "q3_locked_room_slip1",
            "q4_framing_hein_slip2", "q5_kaung_traps"};
    private static final int[] REQUIRED = {2, 3, 2, 3, 1};

    private static GameState perfectBoardState() {
        GameState st = new GameState();
        for (int i = 0; i < QUESTIONS.length; i++) st.recordBoardAttempt(QUESTIONS[i], REQUIRED[i], true);
        return st;
    }

    private static CareerService.CompletionOutcome completeCase(String caseId, boolean perfectCase1Board, int hints) {
        GameState st = caseId.equals("case1") && perfectCase1Board ? perfectBoardState() : new GameState();
        for (int i = 0; i < hints; i++) st.recordHintActivation();
        ScoreBreakdown score = ScoreCalculator.score(st, caseId);
        return CareerService.recordCaseCompletion(Db.PROFILE, caseId, score);
    }

    // ------------------------------------------------------------------ test body
    private static void runAll() throws Exception {
        // ---------- 1. Office menu + fresh dashboard ----------
        runFx(() -> {
            OfficeScreen office = new OfficeScreen();
            App.show(office);
            check(App.current() == office, "App.show displays the office");
            long count = buttons(office).stream().filter(b -> "ACHIEVEMENT".equals(b.getText())).count();
            check(count == 1, "office has exactly one ACHIEVEMENT button, got " + count);
            Button ach = buttonByText(office, "ACHIEVEMENT");
            check(ach != null, "ACHIEVEMENT button exists in office menu");
            if (ach != null) ach.fire();
        });
        AchievementDashboardScreen fresh = waitForDashboard("ROOKIE");
        check(fresh != null, "dashboard opens from ACHIEVEMENT button");

        runFx(() -> {
            check("Detective Tester".equals(labelText(fresh, "profile-name")), "profile name shown");
            check("ROOKIE".equals(labelText(fresh, "profile-rank")), "profile rank ROOKIE on new save");
            check("0 / 12 CASES CLOSED".equals(labelText(fresh, "profile-cases")), "profile cases 0 / 12");
            check("ROOKIE".equals(labelText(fresh, "current-rank-name")), "rank section title ROOKIE");
            check(findById(fresh, "section-rank") != null, "rank tab is active by default");
            check(hasLabel(fresh, "CASES REMAINING TO NEXT RANK: 3"), "Rookie shows 3 cases remaining to next rank");
            check(hasLabel(fresh, "COMPLETED CASES"), "completed cases caption");
            check(hasLabel(fresh, "0 / 12"), "big completed counter 0 / 12");
            check(hasLabel(fresh, "RANK RANGE: 0-2 CASES"), "Rookie range 0-2 cases");
            check(hasLabel(fresh, "RANK LADDER"), "rank ladder present");
            check(exactLabelCount(fresh, "CURRENT") == 1, "exactly one CURRENT rank in ladder");
            check(exactLabelCount(fresh, "LOCKED") == 3, "three locked ranks in ladder for Rookie");
            check(hasImageContaining(fresh, "rookie_avatar.png"), "Rookie avatar image loaded");
            check(hasImageContaining(fresh, "rookie_icon.png"), "Rookie emblem image loaded");
            check(fresh.getChildren().stream().anyMatch(n -> n.getId() != null && n.getId().equals("dashboard-back")),
                    "Back button present");
            check(findById(fresh, "dashboard-back") instanceof Button, "Back button is a Button");
        });

        // Fresh case records tab
        runFx(() -> {
            Button tabCases = (Button) findById(fresh, "tab-cases");
            check(tabCases != null, "CASE RECORDS tab button exists");
            if (tabCases != null) tabCases.fire();
            check(findById(fresh, "section-cases") != null, "case records section rendered");
            int cards = 0;
            for (int i = 1; i <= 12; i++) {
                Node card = findById(fresh, "case-card-case" + i);
                check(card != null, "fresh case card " + i + " exists");
                if (card == null) continue;
                cards++;
                check(card.getOnMouseClicked() == null, "unfinished case card " + i + " is not clickable");
                check(Math.abs(card.getOpacity() - 0.78) < 1e-6, "unfinished case card " + i + " is darkened");
            }
            check(cards == 12, "12 case slots rendered, got " + cards);
            check("NOT COMPLETED".equals(labelText(fresh, "case-status-case1")), "case1 fresh status NOT COMPLETED");
            check("NOT COMPLETED".equals(labelText(fresh, "case-status-case2")), "case2 fresh status NOT COMPLETED (same Rookie rank)");
            check("LOCKED".equals(labelText(fresh, "case-status-case4")), "case4 fresh status LOCKED (needs Detective rank)");
            check("LOCKED".equals(labelText(fresh, "case-status-case12")), "case12 fresh status LOCKED");
            check(hasLabel(findById(fresh, "case-card-case4"), "LOCKED CASE FILE"), "fresh case4 card explains lock");
            Node c1 = findById(fresh, "case-card-case1");
            check(hasLabel(c1, "NO SCORE RECORDED"), "unfinished case shows no score");
            boolean inventedGrade = labels(c1).stream().anyMatch(l -> l.getText() != null && l.getText().contains("GRADE"));
            check(!inventedGrade, "unfinished case invents no grade");
            check(hasLabel(findById(fresh, "case-card-case2"), "NO SCORE RECORDED"), "open unfinished case shows no score");
            check(hasLabel(findById(fresh, "case-card-case12"), "LOCKED CASE FILE"), "locked case card explains lock");
        });

        // Fresh badges tab
        runFx(() -> {
            Button tabBadges = (Button) findById(fresh, "tab-badges");
            check(tabBadges != null, "BADGES tab button exists");
            if (tabBadges != null) tabBadges.fire();
            check(findById(fresh, "section-badges") != null, "badges section rendered");
            int badgeCards = 0;
            for (Achievement a : Achievement.values()) {
                Node card = findById(fresh, "badge-card-" + a.code);
                check(card != null, "badge card " + a.code + " exists");
                if (card == null) continue;
                badgeCards++;
                check("LOCKED".equals(labelText(fresh, "badge-status-" + a.code)), a.code + " starts LOCKED");
                check(a.title.equals(labelText(fresh, "badge-title-" + a.code)), a.code + " title text");
                check(hasLabel(card, a.description), a.code + " description shown");
                check(hasLockedGrayscale(card), a.code + " locked art is grayscale/darkened");
                check(hasImageContaining(card, a.code + ".png"), a.code + " badge art loaded");
                check(findById(fresh, "badge-image-" + a.code) instanceof ImageView, a.code + " uses ImageView art");
                String foot = labelText(fresh, "badge-progress-" + a.code);
                check(foot != null && !foot.startsWith("Unlocked") && !foot.contains("Unlocked"),
                        a.code + " locked card shows progress, not an unlock date");
            }
            check(badgeCards == 7, "exactly seven badge cards, got " + badgeCards);
            check("0/5 boards".equals(labelText(fresh, "badge-progress-master_of_deduction")), "Master progress 0/5 boards");
            check("0/3 consecutive S Grades".equals(labelText(fresh, "badge-progress-unbreakable_mind")), "Unbreakable progress 0/3");
            check("0/12 S Grades".equals(labelText(fresh, "badge-progress-legendary_detective")), "Legendary progress 0/12");
        });

        // Back button returns to office
        runFx(() -> {
            Button back = (Button) findById(fresh, "dashboard-back");
            check(back != null, "Back button found");
            if (back != null) back.fire();
            check(App.current() instanceof OfficeScreen, "Back returns to OfficeScreen");
        });

        // ---------- 2. Play three cases (board flawless + S grades) ----------
        CareerService.BoardOutcome board1 = CareerService.recordBoardCompletion(Db.PROFILE, "case1", perfectBoardState(), 5);
        check(board1.recorded() && board1.flawless()
                        && board1.newlyUnlocked().contains(Achievement.FLAWLESS_LOGIC),
                "flawless board unlocks FLAWLESS LOGIC before case completion");
        CareerService.CompletionOutcome outcome1 = completeCase("case1", true, 0);
        check(outcome1.score().finalScore() == 100 && outcome1.score().grade().name().equals("S"), "case1 seeded with 100 S");
        check(outcome1.newlyUnlocked().contains(Achievement.FIRST_CASE_CLOSED)
                        && outcome1.newlyUnlocked().contains(Achievement.NO_HINT_NEEDED)
                        && outcome1.newlyUnlocked().contains(Achievement.PERFECT_INVESTIGATION),
                "case1 S unlocks First/NoHint/Perfect, got " + outcome1.newlyUnlocked());
        CareerService.CompletionOutcome outcome2 = completeCase("case2", false, 0);
        check(outcome2.completedCases() == 2 && outcome2.currentRank() == Rank.ROOKIE, "after 2 cases still Rookie");
        outcome3 = completeCase("case3", false, 0);
        check(outcome3.completedCases() == 3 && outcome3.currentRank() == Rank.DETECTIVE && outcome3.promoted(),
                "third case promotes to DETECTIVE");
        check(outcome3.newlyUnlocked().contains(Achievement.UNBREAKABLE_MIND),
                "third consecutive S unlocks UNBREAKABLE MIND");

        // Reopen from office
        runFx(() -> {
            Screen cur = App.current();
            check(cur instanceof OfficeScreen, "still in office before reopening");
            Button ach = buttonByText(cur, "ACHIEVEMENT");
            check(ach != null, "ACHIEVEMENT button present after returning");
            if (ach != null) ach.fire();
        });
        AchievementDashboardScreen dash = waitForDashboard("DETECTIVE");

        runFx(() -> {
            check("DETECTIVE".equals(labelText(dash, "profile-rank")), "refreshed profile rank DETECTIVE");
            check("3 / 12 CASES CLOSED".equals(labelText(dash, "profile-cases")), "refreshed profile cases 3 / 12");
            check("DETECTIVE".equals(labelText(dash, "current-rank-name")), "refreshed current rank DETECTIVE");
            check(hasLabel(dash, "RANK RANGE: 3-5 CASES"), "Detective range label");
            check(hasLabel(dash, "CURRENT RANK: DETECTIVE"), "current rank line");
            check(hasLabel(dash, "NEXT RANK: SENIOR DETECTIVE"), "next rank line");
            check(hasLabel(dash, "CASES REMAINING TO NEXT RANK: 3"), "3 cases to Senior Detective");
            check(hasLabel(dash, "FLAWLESS BOARDS: 1"), "flawless board count 1");
            check(hasLabel(dash, "NO-HINT CLEARS: 3"), "no-hint clears 3");
            check(hasLabel(dash, "S GRADES: 3 / 12"), "S grade count 3 / 12");
            check(hasLabel(dash, "BEST S STREAK: 3"), "best S streak 3");
            check(hasLabel(dash, "COMPLETIONS: 3"), "completions 3");
            check(exactLabelCount(dash, "COMPLETE") == 1, "one completed rank in ladder");
            check(exactLabelCount(dash, "CURRENT") == 1, "one current rank in ladder");
            check(exactLabelCount(dash, "LOCKED") == 2, "two locked ranks in ladder");
            check(hasImageContaining(dash, "detective_avatar.png"), "Detective avatar shown");
            check(hasImageContaining(dash, "detective_icon.png"), "Detective emblem shown");
            check(!hasImageContaining(dash, "rookie_avatar.png"),
                    "Rookie avatar no longer shown as the current rank avatar");
        });

        // Refreshed case records
        runFx(() -> {
            Button tabCases = (Button) findById(dash, "tab-cases");
            if (tabCases != null) tabCases.fire();
            check(findById(dash, "section-cases") != null, "case records tab opens after refresh");
            for (int i = 1; i <= 3; i++) {
                check("COMPLETED".equals(labelText(dash, "case-status-case" + i)), "case" + i + " status COMPLETED");
                Node card = findById(dash, "case-card-case" + i);
                check(card != null && card.getOnMouseClicked() != null, "completed case" + i + " is clickable");
            }
            for (int i = 4; i <= 6; i++) {
                check("NOT COMPLETED".equals(labelText(dash, "case-status-case" + i)),
                        "case" + i + " is open but NOT COMPLETED after 3 completed");
                Node openCard = findById(dash, "case-card-case" + i);
                check(openCard != null && openCard.getOnMouseClicked() == null,
                        "open unfinished case" + i + " is not clickable");
                check(hasLabel(openCard, "NO SCORE RECORDED"), "case" + i + " card shows no score");
                check(hasLabel(openCard, "Close this case to record a score"),
                        "case" + i + " card prompts to close the case");
                check(!hasLabel(openCard, "CASE FILE NOT YET RELEASED"),
                        "case" + i + " card no longer claims it is unreleased");
                boolean invented = labels(openCard).stream()
                        .anyMatch(l -> l.getText() != null && l.getText().contains("GRADE"));
                check(!invented, "case" + i + " open card has no invented grade");
            }
            check("LOCKED".equals(labelText(dash, "case-status-case7")), "case7 LOCKED below Senior Detective rank");
            check(hasLabel(findById(dash, "case-card-case7"), "LOCKED CASE FILE"),
                    "case7 card explains the rank lock");
            Node c1 = findById(dash, "case-card-case1");
            check(hasLabel(c1, "SCORE 100"), "case1 card shows SCORE 100");
            check(hasLabel(c1, "GRADE S"), "case1 card shows GRADE S");
            check(hasLabel(c1, "HINTS 0/"), "case1 card shows hints 0/total");
            check(hasLabel(c1, "DEDUCTION 50.0/50"), "case1 card shows full deduction 50.0/50");
            check(hasLabel(c1, "SOLVED 5/5") && hasLabel(c1, "WRONG 0"), "case1 card shows solved/wrong-round stats");
            Node c2 = findById(dash, "case-card-case2");
            check(hasLabel(c2, "SCORE 100") && hasLabel(c2, "GRADE S"), "case2 card score/grade");
            check(hasLabel(c2, "DEDUCTION 50.0/50") && hasLabel(c2, "NO BOARD"), "case2 card records no board");
            int completedCards = 0;
            for (int i = 1; i <= 12; i++) {
                Node card = findById(dash, "case-card-case" + i);
                if (card != null && card.getOnMouseClicked() != null) completedCards++;
            }
            check(completedCards == 3, "exactly 3 clickable completed cards, got " + completedCards);

            // open case 1 report
            Node card1 = findById(dash, "case-card-case1");
            check(card1 != null && card1.getOnMouseClicked() != null, "case1 report handler exists");
            if (card1 != null && card1.getOnMouseClicked() != null) card1.getOnMouseClicked().handle(null);
            check(dash.hasModal(), "case report modal opens");
            Node panel = findById(dash, "case-report-panel");
            check(panel != null, "case report panel exists");
            if (panel != null) {
                check(hasLabel(panel, "CASE CLOSED"), "report shows CASE CLOSED");
                check(hasLabel(panel, "BEYOND JUDGEMENT"), "report has Beyond Judgement eyebrow");
                check(hasLabel(panel, "CASE 001"), "report shows case number");
                check(hasLabel(panel, "THE WHISPER PATH"), "report shows case title");
                check(hasLabel(panel, "KILLER: KAUNG KHANT KYAW"), "report shows killer from case manifest");
                check("S".equals(labelText(panel, "report-grade")), "report grade S");
                check("100 / 100".equals(labelText(panel, "report-score")), "report score 100 / 100");
                check(hasLabel(panel, "HINT SCORE") && hasLabel(panel, "50.0 / 50"), "report hint score 50.0 / 50");
                check(hasLabel(panel, "DEDUCTION SCORE") && hasLabel(panel, "50.0 / 50"), "report deduction score 50.0 / 50");
                check(hasLabel(panel, "Hints used: 0 of "), "report hints used 0 of total");
                check(hasLabel(panel, "Solved 5 / 5 questions") && hasLabel(panel, "first-try 100%  (11 / 11 notes)"),
                        "report solved/wrong-round and first-try details");
                check(hasLabel(panel, "TOTAL 100 = HINT 50 + DEDUCTION 50"), "report explains 50/50 split");
                check(hasLabel(panel, "Best record kept"), "report notes best record preserved");
                check(hasLabel(panel, "completions: 1"), "report completion count 1");
            }
            Button close = (Button) findById(dash, "case-report-close");
            check(close != null, "report close button exists");
            if (close != null) close.fire();
            check(!dash.hasModal(), "report closes with Close button");
            check(findById(dash, "case-report-panel") == null, "report panel removed after close");

            // case 2 report: no deduction board; close with Escape
            Node card2 = findById(dash, "case-card-case2");
            if (card2 != null && card2.getOnMouseClicked() != null) card2.getOnMouseClicked().handle(null);
            check(dash.hasModal(), "case2 report opens");
            Node panel2 = findById(dash, "case-report-panel");
            if (panel2 != null) {
                check(hasLabel(panel2, "SCORE 100") || "100 / 100".equals(labelText(panel2, "report-score")),
                        "case2 report score 100 / 100");
                check(hasLabel(panel2, "No deduction board in this case"), "case2 report explains no deduction board");
                check(hasLabel(panel2, "50.0 / 50"), "case2 full hint+deduction scores");
                check(hasLabel(panel2, "TOTAL 100 = HINT 50 + DEDUCTION 50"), "case2 report explains 50/50 split");
            }
            dash.key(escape());
            check(!dash.hasModal(), "Escape closes the case report modal");
            check(App.current() == dash, "Escape on modal keeps dashboard open");
        });

        // Refreshed badges: unlocked vs locked visuals
        runFx(() -> {
            Button tabBadges = (Button) findById(dash, "tab-badges");
            if (tabBadges != null) tabBadges.fire();
            check(findById(dash, "section-badges") != null, "badges tab opens after refresh");
            List<Achievement> expectUnlocked = List.of(
                    Achievement.FIRST_CASE_CLOSED, Achievement.FLAWLESS_LOGIC, Achievement.NO_HINT_NEEDED,
                    Achievement.PERFECT_INVESTIGATION, Achievement.UNBREAKABLE_MIND);
            List<Achievement> expectLocked = List.of(Achievement.MASTER_OF_DEDUCTION, Achievement.LEGENDARY_DETECTIVE);
            for (Achievement a : expectUnlocked) {
                check("UNLOCKED".equals(labelText(dash, "badge-status-" + a.code)), a.code + " shows UNLOCKED");
                Node card = findById(dash, "badge-card-" + a.code);
                check(card != null, a.code + " card exists");
                if (card != null) {
                    check(!hasLockedGrayscale(card), a.code + " unlocked art is full color (no grayscale)");
                    check(hasImageContaining(card, a.code + ".png"), a.code + " unlocked badge art loaded");
                    boolean highlight = false;
                    for (Node n : allNodes(card)) {
                        if (n instanceof Rectangle r && Math.abs(r.getWidth() - 263) < 1e-6
                                && Math.abs(r.getHeight() - 2) < 1e-6) highlight = true;
                    }
                    check(highlight, a.code + " unlocked card has gold highlight strip");
                    String foot = labelText(dash, "badge-progress-" + a.code);
                    check(foot != null && foot.startsWith("Unlocked"), a.code + " shows unlock date/archive note: " + foot);
                    check(hasLabel(card, a.description), a.code + " description still shown when unlocked");
                }
            }
            for (Achievement a : expectLocked) {
                check("LOCKED".equals(labelText(dash, "badge-status-" + a.code)), a.code + " still LOCKED");
                Node card = findById(dash, "badge-card-" + a.code);
                if (card != null) {
                    check(hasLockedGrayscale(card), a.code + " locked art is grayscale");
                    check(hasImageContaining(card, a.code + ".png"), a.code + " locked badge art still loaded");
                    check(hasLabel(card, a.description), a.code + " locked description shown");
                }
            }
            check("1/5 boards".equals(labelText(dash, "badge-progress-master_of_deduction")), "Master locked progress 1/5 boards");
            check("3/12 S Grades".equals(labelText(dash, "badge-progress-legendary_detective")), "Legendary locked progress 3/12 S Grades");
            check("LOCKED".equals(labelText(dash, "badge-status-master_of_deduction")),
                    "Master remains locked at 1 flawless board");
        });

        // Back button returns to office again
        runFx(() -> {
            Button back = (Button) findById(dash, "dashboard-back");
            if (back != null) back.fire();
            check(App.current() instanceof OfficeScreen, "Back returns from refreshed dashboard to OfficeScreen");
        });

        // ---------- 3. Notifications ----------
        runFx(() -> {
            EndingScreen ending = new EndingScreen(null, CaseRegistry.get().byId("case1"), outcome3);
            App.show(ending);
            check(hasLabel(ending, "SCORE 100") && hasLabel(ending, "GRADE S"), "EndingScreen shows score/grade");
            boolean fullFrameMugshot = false;
            for (Node n : allNodes(ending)) {
                if (n instanceof ImageView iv && iv.getImage() != null && iv.getImage().getUrl() != null
                        && iv.getImage().getUrl().contains("prison_kaung.jpg")
                        && iv.isPreserveRatio() && iv.getFitHeight() >= 320) fullFrameMugshot = true;
            }
            check(fullFrameMugshot, "Case 1 ending shows the uncropped full-frame prison mugshot");
            check(hasLabel(ending, "ACHIEVEMENT") || hasLabel(ending, "PROMOTION"), "EndingScreen hosts notifications");
            check(hasLabel(ending, "PROMOTION"), "promotion toast appears first");
            check(hasLabel(ending, "RANK UP - DETECTIVE"), "promotion toast names new rank");
            check(hasLabel(ending, "Promoted from ROOKIE to DETECTIVE."), "promotion toast describes promotion");
            check(hasImageContaining(ending, "detective_avatar.png"), "promotion toast shows new rank avatar");
            check(hasImageContaining(ending, "detective_icon.png"), "promotion toast shows new rank emblem");

            Screen host = new Screen() { };
            App.show(host);
            CareerNotifications.showAchievements(host, List.of(Achievement.FLAWLESS_LOGIC));
            check(hasLabel(host, "ACHIEVEMENT UNLOCKED"), "achievement toast header");
            check(hasLabel(host, "FLAWLESS LOGIC"), "achievement toast title");
            check(hasLabel(host, "Prove your deduction skills"), "achievement toast description");
            check(hasImageContaining(host, "flawless_logic.png"), "achievement toast shows badge art");
        });

        // ---------- 4. Complete the 12-case career (Sergeant) ----------
        for (int i = 4; i <= 12; i++) {
            CareerService.CompletionOutcome o = completeCase("case" + i, false, 0);
            check(o.completedCases() == i, "seeded case" + i + " completed count " + i);
            if (i == 6) check(o.currentRank() == Rank.SENIOR_DETECTIVE && o.promoted(), "case6 promotes Senior Detective");
            if (i == 9) check(o.currentRank() == Rank.SERGEANT && o.promoted(), "case9 promotes Sergeant");
            if (i == 12) check(o.newlyUnlocked().contains(Achievement.LEGENDARY_DETECTIVE), "case12 S set unlocks Legendary");
        }
        CareerSnapshot full = CareerService.buildDashboard(Db.PROFILE);
        check(full.rank == Rank.SERGEANT && full.completedCases == 12 && full.sGradeCases == 12,
                "full snapshot is Sergeant with 12 S grades");
        check(full.achievements.stream().filter(a -> a.unlocked).count() == 6,
                "6 badges unlocked at full career (Master still locked)");

        runFx(() -> {
            AchievementDashboardScreen fullDash = new AchievementDashboardScreen(full);
            App.show(fullDash);
            check("SERGEANT".equals(labelText(fullDash, "profile-rank")), "Sergeant profile rank");
            check("12 / 12 CASES CLOSED".equals(labelText(fullDash, "profile-cases")), "Sergeant 12 / 12 cases closed");
            check("SERGEANT".equals(labelText(fullDash, "current-rank-name")), "Sergeant current rank title");
            check(hasLabel(fullDash, "RANK RANGE: 9-12 CASES"), "Sergeant range label");
            check(hasLabel(fullDash, "CAREER STATUS: COMPLETE - HIGHEST RANK ACHIEVED"), "Sergeant completed career status");
            check(hasLabel(fullDash, "ALL 12 CASE FILES CLOSED"), "Sergeant shows all 12 files closed");
            check(hasLabel(fullDash, "COMPLETED CASES") && hasLabel(fullDash, "12 / 12"), "Sergeant 12 / 12 completed");
            check(!hasLabel(fullDash, "CASES REMAINING TO NEXT RANK"), "Sergeant has no next rank");
            check(!hasLabel(fullDash, "NEXT RANK:"), "Sergeant shows no next rank line");
            check(exactLabelCount(fullDash, "COMPLETE") == 3, "three completed lower ranks in ladder");
            check(exactLabelCount(fullDash, "LOCKED") == 0, "no locked ranks in ladder at Sergeant");
            check(hasLabel(fullDash, "HIGHEST"), "Sergeant marked as highest rank");
            check(hasImageContaining(fullDash, "sergeant_avatar.png"), "Sergeant avatar shown");
            check(hasImageContaining(fullDash, "sergeant_icon.png"), "Sergeant emblem shown");
            check(!hasImageContaining(fullDash, "rookie_avatar.png"), "Rookie avatar replaced in header");
            check(App.W == 1280 && App.H == 720, "dashboard uses the 1280x720 screen size");

            Button tabCases = (Button) findById(fullDash, "tab-cases");
            if (tabCases != null) tabCases.fire();
            int clickable = 0;
            for (int i = 1; i <= 12; i++) {
                Node card = findById(fullDash, "case-card-case" + i);
                check(card != null, "full career case card " + i + " exists");
                if (card != null && card.getOnMouseClicked() != null) clickable++;
                check("COMPLETED".equals(labelText(fullDash, "case-status-case" + i)), "full case" + i + " COMPLETED");
            }
            check(clickable == 12, "all 12 completed case cards are clickable, got " + clickable);
            Node c12 = findById(fullDash, "case-card-case12");
            check(hasLabel(c12, "SCORE 100") && hasLabel(c12, "GRADE S"), "case12 card shows 100 S");
            if (c12 != null && c12.getOnMouseClicked() != null) c12.getOnMouseClicked().handle(null);
            Node panel12 = findById(fullDash, "case-report-panel");
            check(panel12 != null && hasLabel(panel12, "No deduction board in this case"),
                    "case12 report opens with no-board detail");
            fullDash.key(escape());
            check(!fullDash.hasModal() && App.current() == fullDash, "Escape closes case12 report only");

            Button tabBadges = (Button) findById(fullDash, "tab-badges");
            if (tabBadges != null) tabBadges.fire();
            for (Achievement a : Achievement.values()) {
                Node card = findById(fullDash, "badge-card-" + a.code);
                check(card != null, "full career badge card " + a.code + " exists");
                boolean shouldUnlock = a != Achievement.MASTER_OF_DEDUCTION;
                check((shouldUnlock ? "UNLOCKED" : "LOCKED").equals(labelText(fullDash, "badge-status-" + a.code)),
                        "full career " + a.code + " status is " + (shouldUnlock ? "UNLOCKED" : "LOCKED"));
                if (card != null) {
                    if (shouldUnlock) {
                        check(!hasImageEffect(card), a.code + " unlocked art has no locked grayscale effect");
                        String foot = labelText(fullDash, "badge-progress-" + a.code);
                        check(foot != null && foot.startsWith("Unlocked"), a.code + " full career unlock date shown");
                    } else {
                        check(hasLockedGrayscale(card), a.code + " still grayscale when locked");
                        check("1/5 boards".equals(labelText(fullDash, "badge-progress-" + a.code)),
                                "Master progress unchanged at 1/5 boards without more boards");
                    }
                }
            }

            // Escape without modal also returns to office
            fullDash.key(escape());
            check(App.current() instanceof OfficeScreen, "Escape on dashboard returns to OfficeScreen");
        });

        // ---------- 9. Initial profile screen: age confirmation + safe name input ----------
        runFx(() -> {
            String oldName = Session.name, oldAvatar = Session.avatar;
            boolean oldAge = Session.ageConfirmed;
            Session.name = "";
            Session.avatar = "";
            Session.ageConfirmed = false;
            boolean[] done = {false};
            NameScreen ns = new NameScreen(() -> done[0] = true);
            TextField name = (TextField) findById(ns, "name-field");
            CheckBox age = (CheckBox) findById(ns, "name-age-confirm");
            Button start = (Button) findById(ns, "name-start");
            check(name != null && age != null && start != null, "name screen has name, age confirm and start controls");
            check(findById(ns, "name-age-field") == null, "numeric age field is gone");
            check(hasLabel(ns, "CONTENT WARNING"), "content warning is shown");
            check(hasLabel(ns, "disturbing scenes"), "content warning mentions dark scenes");
            check(age != null && age.getText() != null && age.getText().contains("13 years old or older"),
                    "age confirmation text states 13+");

            // unchecked confirmation cannot start
            name.setText("A. Marlowe");
            age.setSelected(false);
            start.fire();
            check(!done[0] && !Session.ageConfirmed, "unconfirmed age blocked on initial profile screen");
            check(hasLabel(ns, "confirm that you are 13 or older"), "unconfirmed age shows requirement message");

            // confirmed 13+ is accepted, but malicious name text is rejected
            age.setSelected(true);
            name.setText("'; DROP TABLE profile;--");
            start.fire();
            check(!done[0] && !Session.ageConfirmed, "malicious name blocked on initial profile screen");
            check(findById(ns, "name-error") instanceof Label le && le.getText() != null && !le.getText().isBlank(),
                    "malicious name shows validation error");

            // valid name + confirmation starts and records confirmation
            name.setText("A. Marlowe");
            start.fire();
            check(done[0] && Session.ageConfirmed && "A. Marlowe".equals(Session.name)
                            && "A. Marlowe".equals(name.getText()),
                    "valid name and age confirmation continue to the game");
            try { App.BG.submit(() -> { }).get(5, TimeUnit.SECONDS); }
            catch (Exception e) { throw new RuntimeException(e); }
            Session.name = oldName;
            Session.avatar = oldAvatar;
            Session.ageConfirmed = oldAge;
        });
    }
}
