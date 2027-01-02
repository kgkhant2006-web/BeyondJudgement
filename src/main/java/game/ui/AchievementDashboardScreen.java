package game.ui;

import game.content.CaseDefinition;
import game.content.CaseRegistry;
import game.engine.career.Achievement;
import game.engine.career.CareerService;
import game.engine.career.CareerSnapshot;
import game.engine.career.CaseRecord;
import game.engine.career.Rank;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * Achievement & Detective Career dashboard.
 * One screen with three tabbed sections: RANK, CASE RECORDS and BADGES & ACHIEVEMENTS.
 * The theme is an investigator's case-file desk: aged paper dossiers, typewriter ink,
 * burgundy rubber stamps, brass pins and the dark office behind them.
 * Data is read fresh from the save (SQLite / JSON fallback) each time the screen is opened.
 */
public final class AchievementDashboardScreen extends Screen {
    private static final Color IVORY = Color.web("#f1e8cc");
    private static final Color IVORY_DIM = Color.web("#cfc3a0");
    private static final Color GOLD = Color.web("#c9a24a");
    private static final Color GOLD_L = Color.web("#e8cf8a");
    private static final Color BRONZE = Color.web("#8a6a2f");
    private static final Color MUTED = Color.web("#9c927c");
    private static final Color MUTED_DARK = Color.web("#6e6a60");
    private static final Color BURGUNDY = Color.web("#6e1f26");

    // Paper dossier palette (dark ink on aged ivory).
    private static final Color INK = Color.web("#241a0f");
    private static final Color INK_SOFT = Color.web("#4a3a27");
    private static final Color INK_MUTED = Color.web("#776447");
    private static final Color STAMP = Color.web("#7a1f24");

    // Dark archive-card palette.
    private static final Color DARK_BG = Color.web("#111520");
    private static final Color DARK_ROW = Color.web("#171c29");
    private static final Color DARK_LINE = Color.web("#3c3426");
    private static final Color ARCHIVE_TEXT = Color.web("#a79d86");

    private static final String THEME = "assets/achievement/theme/";
    private static final double CONTENT_X = 48, CONTENT_Y = 170, CONTENT_W = 1184, CONTENT_H = 520;

    private enum Tab { RANK, CASES, BADGES }

    private final Pane content = new Pane();
    private final Pane board = new Pane();
    /** Short entrance / shine animations on the current tab (stopped when the tab changes). */
    private final List<Animation> boardAnims = new ArrayList<>();
    private ParticleSystem dust;
    private ParticleSystem badgeFx;
    private FilmGrain grain;
    private final Label profileName = pixel("Detective", 18, INK, true);
    private final Label profileRank = pixel("ROOKIE", 12, STAMP, true);
    private final Label profileCases = pixel("0 / 12 CASES CLOSED", 11, INK_SOFT, false);
    private final ImageView profileAvatar = new ImageView();
    private final Button tabRank = tabButton("RANK", Tab.RANK);
    private final Button tabCases = tabButton("CASE RECORDS", Tab.CASES);
    private final Button tabBadges = tabButton("BADGES & ACHIEVEMENTS", Tab.BADGES);

    private Tab currentTab = Tab.RANK;
    private CareerSnapshot snapshot;

    public AchievementDashboardScreen() {
        this(null);
    }

    /** Preloaded constructor is handy for previews and UI tests. */
    public AchievementDashboardScreen(CareerSnapshot preloaded) {
        App.AUDIO.stopMusic();
        setId("achievement-dashboard");
        setStyle("-fx-background-color: #07080d;");
        buildBackdrop();
        dust = new ParticleSystem(App.W, App.H, 0xAC41EL);
        dust.addDust(16, 0, 0, App.W, App.H, 0.75);
        dust.setOpacity(0.38);
        dust.start();
        getChildren().add(dust);
        // One-shot amber bursts on unlocked badge medallions (pooled, only shown on the badges tab).
        badgeFx = new ParticleSystem(CONTENT_W, CONTENT_H, 0xBADC0DEL);
        buildHeader();
        buildTabs();
        buildDesk();
        getChildren().add(content);

        Label footer = pixel("Rank is earned only by closing distinct case files. Hints and grades never change rank.", 11, MUTED, false);
        footer.setLayoutX(50);
        footer.setLayoutY(696);
        getChildren().add(footer);
        grain = FilmGrain.screen(App.W, App.H, 0.40);
        grain.start();
        getChildren().add(grain);

        if (preloaded != null) {
            applySnapshot(preloaded);
        } else {
            showLoading();
            final int pid = Session.pid;
            App.BG.execute(() -> {
                CareerSnapshot loaded;
                try { loaded = CareerService.buildDashboard(pid); }
                catch (Exception e) { loaded = null; }
                final CareerSnapshot result = loaded;
                Platform.runLater(() -> {
                    if (result != null) applySnapshot(result);
                    else showLoadError();
                });
            });
        }
    }

    // --------------------------------------------------------------- chrome
    private void buildBackdrop() {
        ImageView bg = new ImageView(Fx.bg("img/detective_office.jpg"));
        bg.setFitWidth(App.W);
        bg.setFitHeight(App.H);
        // Keep the detective office readable behind the archive, like a lamp-lit desk at night.
        Rectangle shade = new Rectangle(App.W, App.H, Color.rgb(8, 9, 15, 0.84));
        Rectangle vignette = new Rectangle(App.W, App.H);
        vignette.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.78, true, CycleMethod.NO_CYCLE,
                new Stop(0.45, Color.rgb(0, 0, 0, 0)), new Stop(1, Color.rgb(0, 0, 0, 0.70))));
        ImageView header = themeImage("header_leather.png", App.W, 104);
        if (header != null) header.setLayoutY(0);
        Rectangle topBar = new Rectangle(App.W, 104);
        if (header == null) {
            topBar.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.rgb(30, 23, 18, 0.98)), new Stop(1, Color.rgb(20, 15, 12, 0.96))));
        }
        Rectangle topRule = new Rectangle(App.W, 2, Color.web("#5c3a1e"));
        topRule.setLayoutY(102);
        Rectangle topGlint = new Rectangle(App.W, 1, GOLD);
        topGlint.setLayoutY(102);
        Rectangle topInset = new Rectangle(App.W, 1, Color.rgb(201, 162, 74, 0.35));
        topInset.setLayoutY(6);
        getChildren().addAll(bg, shade, vignette);
        if (header != null) getChildren().add(header);
        else getChildren().add(topBar);
        getChildren().addAll(topRule, topGlint, topInset);
    }

    private void buildHeader() {
        ImageView glass = themeImage("magnifier.png", 50, 50);
        if (glass != null) {
            glass.setLayoutX(46);
            glass.setLayoutY(24);
            getChildren().add(glass);
        }

        Label title = new Label("ACHIEVEMENT");
        title.setFont(Fx.ui(FontWeight.BOLD, 44));
        title.setTextFill(IVORY);
        title.setLayoutX(glass != null ? 104 : 48);
        title.setLayoutY(16);
        title.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.85), 6, 0.2, 2, 3);");

        Label subtitle = pixel("DETECTIVE CAREER ARCHIVE  ·  BUREAU RECORDS", 12, GOLD, true);
        subtitle.setLayoutX(glass != null ? 108 : 52);
        subtitle.setLayoutY(76);

        // Profile as a manila bureau ID slip clipped with a brass paperclip.
        Pane profile = new Pane();
        profile.setLayoutX(694);
        profile.setLayoutY(14);
        profile.setPrefSize(380, 80);
        profile.setMinSize(380, 80);
        profile.setMaxSize(380, 80);
        ImageView slip = themeImage("paper_profile.png", 380, 80);
        if (slip != null) {
            roundClip(slip, 380, 80, 6);
            profile.getChildren().add(slip);
        }
        profile.setStyle("-fx-background-color: #e2d2ac; -fx-border-width: 1 2 2 1; " +
                "-fx-border-color: #8a6a2f #4a3a22 #4a3a22 #c9a24a; -fx-background-radius: 6; -fx-border-radius: 6; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 7, 0.2, 2, 3);");

        Pane avatarFrame = new Pane();
        avatarFrame.setLayoutX(10);
        avatarFrame.setLayoutY(8);
        avatarFrame.setPrefSize(64, 64);
        profileAvatar.setFitWidth(64);
        profileAvatar.setFitHeight(64);
        profileAvatar.setPreserveRatio(true);
        profileAvatar.setSmooth(true);
        profileAvatar.setLayoutX(0);
        profileAvatar.setLayoutY(0);
        avatarFrame.getChildren().add(profileAvatar);
        profile.getChildren().add(avatarFrame);

        profileName.setId("profile-name");
        profileName.setLayoutX(86);
        profileName.setLayoutY(8);
        profileName.setPrefWidth(270);
        profileRank.setId("profile-rank");
        profileRank.setLayoutX(86);
        profileRank.setLayoutY(32);
        profileCases.setId("profile-cases");
        profileCases.setLayoutX(86);
        profileCases.setLayoutY(52);
        profile.getChildren().addAll(profileName, profileRank, profileCases);

        ImageView clip = themeImage("paperclip.png", 14, 32);
        if (clip != null) {
            clip.setLayoutX(352);
            clip.setLayoutY(-9);
            clip.setRotate(5);
            profile.getChildren().add(clip);
        }

        Button back = new Button("BACK");
        back.setId("dashboard-back");
        back.setFocusTraversable(false);
        back.setPrefSize(124, 44);
        back.setLayoutX(App.W - 48 - 124);
        back.setLayoutY(32);
        back.setStyle(buttonStyle(false));
        back.setOnMouseEntered(e -> { back.setStyle(buttonStyle(true)); Motion.scaleTo(back, 1.035, 120); });
        back.setOnMouseExited(e -> { back.setStyle(buttonStyle(false)); Motion.scaleTo(back, 1.0, 170); });
        back.setOnAction(e -> { App.sfx("click"); App.show(new OfficeScreen()); });
        Cursors.handButton(back);
        Motion.tactile(back);
        Motion.interactive(back, 1.035, 0.97, 120, 170);

        getChildren().addAll(title, subtitle, profile, back);
        Motion.playScoped(this,
                Motion.slideFadeIn(title, -14, 0, 300, 20),
                Motion.slideFadeIn(subtitle, -10, 0, 260, 70),
                Motion.slideFadeIn(profile, 12, 0, 300, 60),
                Motion.slideFadeIn(back, 12, 0, 260, 100));
    }

    private Button tabButton(String text, Tab tab) {
        Button b = new Button(text);
        b.setFocusTraversable(false);
        b.setPrefHeight(44);
        b.setMinHeight(44);
        b.setMaxHeight(44);
        b.setOnAction(e -> { App.sfx("click"); selectTab(tab); });
        Cursors.handButton(b);
        return b;
    }

    private void buildTabs() {
        tabRank.setId("tab-rank");
        tabCases.setId("tab-cases");
        tabBadges.setId("tab-badges");
        tabRank.setLayoutX(CONTENT_X);
        tabRank.setLayoutY(119);
        tabRank.setPrefWidth(150);
        tabCases.setLayoutX(CONTENT_X + 160);
        tabCases.setLayoutY(119);
        tabCases.setPrefWidth(232);
        tabBadges.setLayoutX(CONTENT_X + 402);
        tabBadges.setLayoutY(119);
        tabBadges.setPrefWidth(330);
        getChildren().addAll(tabRank, tabCases, tabBadges);
        for (Button b : new Button[]{tabRank, tabCases, tabBadges}) {
            b.setOnMouseEntered(e -> {
                b.setStyle(tabStyle(isActiveTab(b), true));
                Motion.scaleTo(b, 1.03, 120);
            });
            b.setOnMouseExited(e -> {
                b.setStyle(tabStyle(isActiveTab(b), false));
                Motion.scaleTo(b, 1.0, 170);
            });
            Motion.interactive(b, 1.03, 0.97, 120, 170);
        }
        styleTabs();
    }

    private boolean isActiveTab(Button b) {
        return (b == tabRank && currentTab == Tab.RANK)
                || (b == tabCases && currentTab == Tab.CASES)
                || (b == tabBadges && currentTab == Tab.BADGES);
    }

    private void styleTabs() {
        styleTab(tabRank, currentTab == Tab.RANK);
        styleTab(tabCases, currentTab == Tab.CASES);
        styleTab(tabBadges, currentTab == Tab.BADGES);
        Motion.glide(tabRank, 0, currentTab == Tab.RANK ? -2 : 0, 150);
        Motion.glide(tabCases, 0, currentTab == Tab.CASES ? -2 : 0, 150);
        Motion.glide(tabBadges, 0, currentTab == Tab.BADGES ? -2 : 0, 150);
    }

    /** Manila folder tabs sticking out above the desk. Active tab is aged paper; the rest are dark leather folders. */
    private static void styleTab(Button b, boolean active) {
        b.setStyle(tabStyle(active, false));
    }

    private static String tabStyle(boolean active, boolean hover) {
        if (active) {
            return "-fx-background-color: linear-gradient(to bottom, " + (hover ? "#fcf4df" : "#efe4c9")
                    + ", #dccba5); " +
                    "-fx-text-fill: #281b10; -fx-font-family: 'Palatino Linotype'; -fx-font-weight: bold; " +
                    "-fx-font-size: 17px; -fx-padding: 4 14 4 14; " +
                    "-fx-background-radius: 7 7 0 0; -fx-border-radius: 7 7 0 0; " +
                    "-fx-border-color: " + (hover ? "#fff0c2 #8a6a2f #c9a24a #8a6a2f" : "#e8cf8a #8a6a2f #c9a24a #8a6a2f")
                    + "; -fx-border-width: 2 2 3 2; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.45), 5, 0.1, 0, 2);";
        }
        return "-fx-background-color: " + (hover ? "rgba(48, 36, 24, 0.98)" : "rgba(24, 18, 13, 0.95)") + "; " +
                "-fx-text-fill: " + (hover ? "#f1e8cc" : "#b9a67d") + "; -fx-font-family: 'Palatino Linotype'; -fx-font-weight: bold; " +
                "-fx-font-size: 17px; -fx-padding: 4 14 4 14; " +
                "-fx-background-radius: 7 7 0 0; -fx-border-radius: 7 7 0 0; " +
                "-fx-border-color: " + (hover ? "#c9a24a #6b5636 transparent #6b5636" : "#6b5636 #3a2c1c transparent #3a2c1c")
                + "; -fx-border-width: 2 2 0 2;";
    }

    private void buildDesk() {
        content.setLayoutX(CONTENT_X);
        content.setLayoutY(CONTENT_Y);
        content.setPrefSize(CONTENT_W, CONTENT_H);
        content.setMinSize(CONTENT_W, CONTENT_H);
        content.setMaxSize(CONTENT_W, CONTENT_H);
        content.setStyle("-fx-background-color: #1b130f; -fx-border-width: 2; " +
                "-fx-border-color: #c9a24a #241810 #241810 #8a6a2f; " +
                "-fx-background-radius: 10; -fx-border-radius: 10; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.65), 12, 0.15, 0, 5);");

        ImageView desk = themeImage("desk_wood.png", CONTENT_W, CONTENT_H);
        if (desk != null) {
            roundClip(desk, CONTENT_W, CONTENT_H, 9);
            content.getChildren().add(desk);
        }

        board.setPrefSize(CONTENT_W, CONTENT_H);
        board.setMinSize(CONTENT_W, CONTENT_H);
        board.setMaxSize(CONTENT_W, CONTENT_H);
        content.getChildren().add(board);

        // small brass corner studs on the desk frame
        for (double[] xy : new double[][]{{9, 9}, {CONTENT_W - 9, 9}, {9, CONTENT_H - 9}, {CONTENT_W - 9, CONTENT_H - 9}}) {
            Circle stud = new Circle(xy[0], xy[1], 3, Color.web("#b8892f"));
            stud.setStroke(Color.web("#5c3a1e"));
            stud.setStrokeWidth(1);
            stud.setMouseTransparent(true);
            content.getChildren().add(stud);
        }
    }

    private void selectTab(Tab tab) {
        currentTab = tab;
        styleTabs();
        Button active = switch (tab) {
            case RANK -> tabRank;
            case CASES -> tabCases;
            case BADGES -> tabBadges;
        };
        Motion.pulse(active, 1.04, 170);
        renderTab();
    }

    private void applySnapshot(CareerSnapshot s) {
        this.snapshot = s;
        Rank rank = s.rank;
        profileName.setText(s.detectiveName);
        profileRank.setText(rank.displayName);
        profileCases.setText(s.completedCases + " / " + s.totalCases + " CASES CLOSED");
        javafx.scene.image.Image chosenPortrait = PlayerAvatar.resolve(Session.avatar, rank);
        profileAvatar.setSmooth(true);
        if (chosenPortrait != null) profileAvatar.setImage(chosenPortrait);
        renderTab();
    }

    private void showLoading() {
        stopBoardAnims();
        board.getChildren().clear();
        Label l = pixel("READING CAREER RECORD...", 16, IVORY_DIM, true);
        l.setLayoutX(40);
        l.setLayoutY(40);
        board.getChildren().add(l);
    }

    private void showLoadError() {
        stopBoardAnims();
        board.getChildren().clear();
        Label l = pixel("The career record could not be read right now. Your progress is safe in the save file.", 16, IVORY_DIM, false);
        l.setLayoutX(40);
        l.setLayoutY(40);
        l.setWrapText(true);
        l.setMaxWidth(1000);
        board.getChildren().add(l);
    }

    private void renderTab() {
        stopBoardAnims();
        board.getChildren().clear();
        content.setId("section-" + currentTab.name().toLowerCase());
        if (snapshot == null) return;
        switch (currentTab) {
            case RANK -> renderRank(snapshot);
            case CASES -> renderCases(snapshot);
            case BADGES -> renderBadges(snapshot);
        }
    }

    // --------------------------------------------------------------- RANK
    private void renderRank(CareerSnapshot s) {
        Rank rank = s.rank;

        // --- left: personnel dossier on aged paper
        Pane dossier = new Pane();
        dossier.setLayoutX(20);
        dossier.setLayoutY(18);
        dossier.setPrefSize(352, 484);
        dossier.setMinSize(352, 484);
        dossier.setMaxSize(352, 484);
        dossier.setStyle("-fx-background-color: #e6d8b6; -fx-border-width: 1; " +
                "-fx-border-color: #7d6641 #4a3a24 #3a2c1a #6b5636; -fx-background-radius: 8; -fx-border-radius: 8; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 9, 0.15, 3, 4);");
        addImage(dossier, "paper_personnel.png", 352, 484);
        Label fileTag = pixel("PERSONNEL FILE", 11, STAMP, true);
        fileTag.setLayoutX(22);
        fileTag.setLayoutY(12);
        Label copyTag = pixel("BUREAU COPY", 9, INK_MUTED, false);
        copyTag.setLayoutX(224);
        copyTag.setLayoutY(14);
        copyTag.setPrefWidth(88);
        copyTag.setAlignment(Pos.CENTER_RIGHT);
        Rectangle topRule = new Rectangle(308, 1, Color.rgb(74, 58, 39, 0.42));
        topRule.setLayoutX(22);
        topRule.setLayoutY(36);
        dossier.getChildren().addAll(fileTag, copyTag, topRule);

        ImageView clip = themeImage("paperclip.png", 14, 32);
        if (clip != null) {
            clip.setLayoutX(324);
            clip.setLayoutY(-10);
            clip.setRotate(6);
            dossier.getChildren().add(clip);
        }

        Label kicker = pixel("CURRENT RANK", 11, INK_MUTED, true);
        kicker.setLayoutX(24);
        kicker.setLayoutY(46);

        Pane frame = new Pane();
        frame.setLayoutX(24);
        frame.setLayoutY(68);
        frame.setPrefSize(166, 166);
        ImageView avatar = sprite(rank.avatarAsset, 166);
        if (avatar != null) {
            avatar.setLayoutX(0);
            avatar.setLayoutY(0);
            frame.getChildren().add(avatar);
        }
        dossier.getChildren().addAll(kicker, frame);

        ImageView emblem = sprite(rank.iconAsset, 56);
        if (emblem != null) {
            emblem.setLayoutX(208);
            emblem.setLayoutY(74);
            dossier.getChildren().add(emblem);
        }
        Label emblemCap = pixel("RANK EMBLEM", 8, INK_MUTED, true);
        emblemCap.setLayoutX(208);
        emblemCap.setLayoutY(134);

        Label duty = new Label("ACTIVE DUTY");
        duty.setFont(Fx.ui(FontWeight.BOLD, 11));
        duty.setTextFill(STAMP);
        duty.setStyle("-fx-border-color: #7a1f24; -fx-border-width: 2; -fx-padding: 3 7 3 7; " +
                "-fx-background-color: rgba(122,31,36,0.06); -fx-background-radius: 4; -fx-border-radius: 4;");
        duty.setLayoutX(204);
        duty.setLayoutY(166);
        duty.setRotate(-5);
        dossier.getChildren().addAll(emblemCap, duty);

        Label rankName = new Label(rank.displayName);
        rankName.setId("current-rank-name");
        rankName.setFont(Fx.ui(FontWeight.BOLD, 27));
        rankName.setTextFill(INK);
        rankName.setLayoutX(24);
        rankName.setLayoutY(242);
        rankName.setMaxWidth(304);
        rankName.setWrapText(true);

        Rectangle midRule = new Rectangle(304, 1, Color.rgb(74, 58, 39, 0.42));
        midRule.setLayoutX(24);
        midRule.setLayoutY(280);

        Label desc = pixel(rank.description, 13, INK_SOFT, false);
        desc.setLayoutX(24);
        desc.setLayoutY(292);
        desc.setWrapText(true);
        desc.setMaxWidth(304);
        desc.setLineSpacing(3);

        Label range = pixel("RANK RANGE: " + rank.rangeLabel().toUpperCase(), 11, STAMP, true);
        range.setLayoutX(24);
        range.setLayoutY(430);

        Rectangle botRule = new Rectangle(304, 1, Color.rgb(74, 58, 39, 0.28));
        botRule.setLayoutX(24);
        botRule.setLayoutY(452);
        Label archiveNote = pixel("CASE FILES DIVISION  ·  ARCHIVE COPY", 9, INK_MUTED, false);
        archiveNote.setLayoutX(24);
        archiveNote.setLayoutY(460);

        dossier.getChildren().addAll(rankName, midRule, desc, range, botRule, archiveNote);
        board.getChildren().add(dossier);

        // --- centre: career ledger on aged paper
        Pane ledger = new Pane();
        ledger.setLayoutX(386);
        ledger.setLayoutY(18);
        ledger.setPrefSize(456, 484);
        ledger.setStyle("-fx-background-color: #e8dcc0; -fx-border-width: 1; " +
                "-fx-border-color: #7d6641 #4a3a24 #3a2c1a #6b5636; -fx-background-radius: 8; -fx-border-radius: 8; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 9, 0.15, 3, 4);");
        addImage(ledger, "paper_ledger.png", 456, 484);

        Label progressTitle = pixel("CAREER PROGRESS", 13, STAMP, true);
        progressTitle.setLayoutX(24);
        progressTitle.setLayoutY(14);
        Label ledgerTag = pixel("CASE LEDGER", 9, INK_MUTED, true);
        ledgerTag.setLayoutX(340);
        ledgerTag.setLayoutY(17);
        ledgerTag.setPrefWidth(94);
        ledgerTag.setAlignment(Pos.CENTER_RIGHT);
        ledger.getChildren().addAll(progressTitle, ledgerTag);

        // 12 ledger stamps
        Pane bar = new Pane();
        bar.setLayoutX(24);
        bar.setLayoutY(46);
        int total = Math.max(12, s.totalCases);
        int filled = Math.min(total, s.completedCases);
        double segW = 30, gap = 4;
        for (int i = 0; i < total; i++) {
            Rectangle seg = new Rectangle(segW, 24);
            seg.setArcWidth(6);
            seg.setArcHeight(6);
            seg.setX(i * (segW + gap));
            seg.setY(0);
            boolean on = i < filled;
            if (on) {
                seg.setFill(Color.web("#b8892f"));
                seg.setStroke(Color.web("#5c3a1e"));
                seg.setStrokeWidth(1.5);
                Rectangle glint = new Rectangle(segW - 4, 2);
                glint.setArcWidth(2);
                glint.setArcHeight(2);
                glint.setX(seg.getX() + 2);
                glint.setY(2);
                glint.setFill(GOLD_L);
                glint.setOpacity(0.65);
                bar.getChildren().add(glint);
            } else {
                seg.setFill(Color.web("#d3c29e"));
                seg.setStroke(Color.web("#9d8760"));
                seg.setStrokeWidth(1);
                seg.getStrokeDashArray().addAll(3.0, 3.0);
            }
            bar.getChildren().add(seg);
        }
        ledger.getChildren().add(bar);

        Label bigCount = new Label(s.completedCases + " / " + s.totalCases);
        bigCount.setFont(Fx.ui(FontWeight.BOLD, 34));
        bigCount.setTextFill(INK);
        bigCount.setLayoutX(24);
        bigCount.setLayoutY(80);
        Label countLabel = pixel("COMPLETED CASES", 11, STAMP, true);
        countLabel.setLayoutX(26);
        countLabel.setLayoutY(126);
        ledger.getChildren().addAll(bigCount, countLabel);

        Rectangle rule = new Rectangle(404, 1, Color.rgb(74, 58, 39, 0.42));
        rule.setLayoutX(24);
        rule.setLayoutY(152);
        ledger.getChildren().add(rule);

        int y = 168;
        Label cur = pixel("CURRENT RANK: " + rank.displayName, 13, INK, true);
        cur.setLayoutX(24);
        cur.setLayoutY(y);
        ledger.getChildren().add(cur);
        y += 30;

        if (s.nextRank != null) {
            Label next = pixel("NEXT RANK: " + s.nextRank.displayName + "  (" + s.nextRank.minCompleted + " cases)", 13, INK_SOFT, false);
            next.setLayoutX(24);
            next.setLayoutY(y);
            ledger.getChildren().add(next);
            y += 28;
            Label remain = pixel("CASES REMAINING TO NEXT RANK: " + s.casesToNextRank, 14, STAMP, true);
            remain.setLayoutX(24);
            remain.setLayoutY(y);
            ledger.getChildren().add(remain);
            y += 34;
        } else {
            Label complete = pixel("CAREER STATUS: COMPLETE — HIGHEST RANK ACHIEVED", 13, STAMP, true);
            complete.setLayoutX(24);
            complete.setLayoutY(y);
            ledger.getChildren().add(complete);
            y += 28;
            String remainText = s.casesRemainingForCareer > 0
                    ? "CASE FILES REMAINING: " + s.casesRemainingForCareer
                    : "ALL 12 CASE FILES CLOSED";
            Label remain = pixel(remainText, 13, INK_SOFT, false);
            remain.setLayoutX(24);
            remain.setLayoutY(y);
            ledger.getChildren().add(remain);
            y += 34;
        }

        Label stats1 = pixel("FLAWLESS BOARDS: " + s.flawlessBoards + "   ·   NO-HINT CLEARS: " + s.stats.noHintClears, 11, INK_SOFT, false);
        stats1.setLayoutX(24);
        stats1.setLayoutY(y);
        Label stats2 = pixel("S GRADES: " + s.sGradeCases + " / 12   ·   BEST S STREAK: " + s.bestSStreak
                + "   ·   COMPLETIONS: " + s.stats.totalCompletions, 11, INK_SOFT, false);
        stats2.setLayoutX(24);
        stats2.setLayoutY(y + 24);
        Label note = pixel("Only distinct completed cases count toward rank.", 10, INK_MUTED, false);
        note.setLayoutX(24);
        note.setLayoutY(446);
        ledger.getChildren().addAll(stats1, stats2, note);
        board.getChildren().add(ledger);

        // --- right: rank ladder as a dark archive board
        Pane ladder = new Pane();
        ladder.setLayoutX(860);
        ladder.setLayoutY(18);
        ladder.setPrefSize(296, 484);
        ladder.setStyle("-fx-background-color: #111520; -fx-border-width: 1 2 2 1; " +
                "-fx-border-color: #8a6a2f #241810 #241810 #5c3a1e; -fx-background-radius: 8; -fx-border-radius: 8; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 9, 0.15, 3, 4);");
        Label ladderTitle = pixel("RANK LADDER", 13, GOLD, true);
        ladderTitle.setLayoutX(18);
        ladderTitle.setLayoutY(14);
        Rectangle ladderRule = new Rectangle(260, 1, Color.rgb(138, 106, 47, 0.55));
        ladderRule.setLayoutX(18);
        ladderRule.setLayoutY(38);
        ladder.getChildren().addAll(ladderTitle, ladderRule);

        Rank[] ranks = Rank.values();
        List<Node> rankRows = new ArrayList<>();
        Pane currentRow = null;
        for (int i = 0; i < ranks.length; i++) {
            Rank r = ranks[i];
            double ry = 48 + i * 104;
            boolean current = r == rank;
            boolean completedRank = r.minCompleted <= s.completedCases && !current;
            Pane row = new Pane();
            row.setLayoutX(14);
            row.setLayoutY(ry);
            row.setPrefSize(268, 92);
            row.setMinSize(268, 92);
            row.setMaxSize(268, 92);
            if (current) {
                addImage(row, "paper_ladderrow.png", 268, 92, 6);
                row.setStyle("-fx-background-color: #e4d4ad; -fx-border-width: 2; " +
                        "-fx-border-color: #e8cf8a #8a6a2f #8a6a2f #c9a24a; -fx-background-radius: 6; -fx-border-radius: 6; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.45), 5, 0.1, 0, 2);");
                Rectangle tab = new Rectangle(5, 72, BURGUNDY);
                tab.setArcWidth(6);
                tab.setArcHeight(6);
                tab.setLayoutX(2);
                tab.setLayoutY(10);
                row.getChildren().add(tab);
            } else {
                row.setStyle(completedRank
                        ? "-fx-background-color: #171c29; -fx-border-width: 1; -fx-border-color: #3c3426; -fx-background-radius: 6; -fx-border-radius: 6;"
                        : "-fx-background-color: #0e1119; -fx-border-width: 1; -fx-border-color: #272b36; -fx-background-radius: 6; -fx-border-radius: 6;");
            }
            ImageView icon = sprite(r.iconAsset, 42);
            if (icon != null) {
                icon.setLayoutX(12);
                icon.setLayoutY(25);
                if (!current) {
                    if (completedRank) {
                        icon.setOpacity(0.82);
                    } else {
                        icon.setOpacity(0.42);
                        ColorAdjust grey = new ColorAdjust();
                        grey.setSaturation(-1.0);
                        grey.setBrightness(-0.18);
                        icon.setEffect(grey);
                    }
                }
                row.getChildren().add(icon);
            }
            Label rn = pixel(r.displayName, 13, current ? INK : completedRank ? IVORY_DIM : Color.web("#807b6e"), true);
            rn.setLayoutX(66);
            rn.setLayoutY(15);
            rn.setMaxWidth(190);
            Label rng = pixel(r.rangeLabel(), 11, current ? INK_SOFT : completedRank ? MUTED : Color.web("#5e5a51"), false);
            rng.setLayoutX(66);
            rng.setLayoutY(38);
            String state = current ? (r == Rank.SERGEANT ? "CURRENT · HIGHEST" : "CURRENT")
                    : completedRank ? "COMPLETE" : "LOCKED";
            Color stateColor = current ? STAMP : completedRank ? GOLD : MUTED_DARK;
            Label st = pixel(state, 10, stateColor, true);
            st.setLayoutX(66);
            st.setLayoutY(58);
            if (current) {
                st.setStyle("-fx-border-color: #7a1f24; -fx-border-width: 1; -fx-padding: 0 4 0 4; " +
                        "-fx-background-color: rgba(122,31,36,0.06); -fx-background-radius: 4; -fx-border-radius: 4;");
            }
            row.getChildren().addAll(rn, rng, st);
            ladder.getChildren().add(row);
            rankRows.add(row);
            if (current) currentRow = row;
        }
        board.getChildren().add(ladder);

        // Entrance: the dossier and ledger land on the desk, then the rank ladder cascades in.
        playBoard(Motion.slideFadeIn(dossier, -24, 0, 320, 0));
        playBoard(Motion.slideFadeIn(ledger, 0, 16, 320, 90));
        for (Timeline t : Motion.staggerIn(rankRows, 18, 0, 280, 70, 170)) playBoard(t);
        // Life on the rank art: the portrait pops in and the emblem breathes.
        playBoard(pop(frame, 340, 0.92, 140));
        playBoard(breath(emblem, 620, 1.10, 2, 340));
        playBoard(breath(currentRow, 700, 1.015, 2, 280));
    }

    // --------------------------------------------------------------- CASE RECORDS
    private void renderCases(CareerSnapshot s) {
        Label heading = pixel("CASE RECORDS — 12 FILE SLOTS", 13, GOLD, true);
        heading.setLayoutX(24);
        heading.setLayoutY(14);
        Label sub = pixel("Saved progress only  ·  completed files open a full report", 11, MUTED, false);
        sub.setAlignment(Pos.CENTER_RIGHT);
        sub.setPrefWidth(430);
        sub.setLayoutX(CONTENT_W - 24 - 430);
        sub.setLayoutY(15);
        board.getChildren().addAll(heading, sub);

        List<CareerSnapshot.CaseSlot> slots = s.caseSlots;
        double cardW = 275, cardH = 144, gapX = 12, gapY = 10;
        double x0 = 20, y0 = 42;
        List<Node> cards = new ArrayList<>();
        for (int i = 0; i < slots.size() && i < 12; i++) {
            int col = i % 4, row = i / 4;
            Pane card = caseCard(slots.get(i), cardW, cardH);
            card.setLayoutX(x0 + col * (cardW + gapX));
            card.setLayoutY(y0 + row * (cardH + gapY));
            board.getChildren().add(card);
            cards.add(card);
        }
        for (Timeline t : Motion.staggerLift(cards, 16, 280, 45, 25)) playBoard(t);
    }

    private Pane caseCard(CareerSnapshot.CaseSlot slot, double w, double h) {
        Pane card = new Pane();
        card.setId("case-card-" + slot.caseId);
        card.setPrefSize(w, h);
        card.setMinSize(w, h);
        card.setMaxSize(w, h);

        if (slot.completed) {
            addImage(card, "paper_case.png", w, h);
            // red ledger margin line down the left of the typed report
            Rectangle marginRule = new Rectangle(1, h, Color.rgb(122, 31, 36, 0.24));
            marginRule.setX(10);
            marginRule.setMouseTransparent(true);
            card.getChildren().add(marginRule);
            // folded paper corner
            Polygon fold = new Polygon(w - 15, h, w, h - 15, w, h);
            fold.setFill(Color.rgb(138, 106, 47, 0.45));
            fold.setMouseTransparent(true);
            card.getChildren().add(fold);

            final String base = "-fx-background-color: transparent; -fx-border-width: 1; " +
                    "-fx-border-color: #8a6f45 #4a3a24 #3a2c1a #7d6641; -fx-background-radius: 8; -fx-border-radius: 8; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 7, 0.15, 2, 3);";
            final String hover = "-fx-background-color: rgba(255,244,214,0.10); -fx-border-width: 2; " +
                    "-fx-border-color: #e8cf8a #c9a24a #8a6a2f #c9a24a; -fx-background-radius: 8; -fx-border-radius: 8; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.65), 10, 0.2, 3, 5);";
            card.setStyle(base);
            Cursors.hand(card);
            card.setOnMouseEntered(e -> { card.setStyle(hover); Motion.glide(card, 0, -4, 130); Motion.scaleTo(card, 1.018, 140); });
            card.setOnMouseExited(e -> { card.setStyle(base); Motion.glide(card, 0, 0, 180); Motion.scaleTo(card, 1.0, 190); });
            card.setOnMouseClicked(e -> { App.sfx("click"); openCaseReport(slot); });

            ImageView pin = themeImage("pin.png", 12, 14);
            if (pin != null) {
                pin.setLayoutX(w / 2.0 - 6);
                pin.setLayoutY(-5);
                pin.setMouseTransparent(true);
                card.getChildren().add(pin);
            }
        } else {
            addImage(card, "card_locked.png", w, h);
            card.setStyle("-fx-border-width: 1; -fx-border-color: #353126; -fx-background-radius: 8; -fx-border-radius: 8; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.45), 6, 0.1, 2, 3);");
            card.setOpacity(0.78);
            ImageView lock = themeImage("lock.png", 18, 22);
            if (lock != null) {
                lock.setLayoutX(w - 33);
                lock.setLayoutY(h - 32);
                lock.setOpacity(0.85);
                lock.setMouseTransparent(true);
                card.getChildren().add(lock);
            }
        }

        Label no = pixel(slot.label, 12, slot.completed ? STAMP : Color.web("#c2b089"), true);
        no.setLayoutX(14);
        no.setLayoutY(10);
        card.getChildren().add(no);

        Label status = pixel(slot.status, 10, statusColor(slot.status), true);
        status.setId("case-status-" + slot.caseId);
        double stampW = slot.status.length() * 6.0 + 16;
        status.setAlignment(Pos.CENTER);
        status.setPrefWidth(stampW);
        status.setLayoutX(w - 14 - stampW);
        status.setLayoutY(9);
        if (slot.completed) {
            status.setStyle("-fx-border-color: #7a1f24; -fx-border-width: 1; -fx-padding: 1 5 1 5; " +
                    "-fx-background-color: rgba(122,31,36,0.07); -fx-background-radius: 4; -fx-border-radius: 4;");
            status.setRotate(-2.5);
        } else {
            status.setStyle("-fx-border-color: " + (slot.locked ? "#5c574b" : "#8a6a2f") + "; -fx-border-width: 1; " +
                    "-fx-padding: 1 5 1 5; -fx-background-radius: 4; -fx-border-radius: 4;");
        }
        card.getChildren().add(status);

        Label title = pixel(slot.title, 15, slot.completed ? INK : Color.web("#a9a08b"), true);
        title.setLayoutX(14);
        title.setLayoutY(30);
        title.setWrapText(true);
        title.setMaxWidth(w - 30);
        card.getChildren().add(title);

        if (slot.completed && slot.record != null) {
            CaseRecord r = slot.record.copy();
            if (r.legacyUnscored) {
                Label score = pixel("SCORE —   ·   GRADE —", 14, STAMP, true);
                score.setLayoutX(14);
                score.setLayoutY(69);
                Label legacy = pixel("LEGACY COMPLETION", 11, INK_MUTED, true);
                legacy.setLayoutX(14);
                legacy.setLayoutY(94);
                Label note = pixel("Closed before scoring · report available", 10, INK_MUTED, false);
                note.setLayoutX(14);
                note.setLayoutY(114);
                card.getChildren().addAll(score, legacy, note);
            } else {
                Label score = pixel("SCORE " + r.bestScore + "   ·   GRADE " + (r.grade == null ? "—" : r.grade), 14, STAMP, true);
                score.setLayoutX(14);
                score.setLayoutY(68);
                String date = r.completedAt == null ? "—" : (r.completedAt.length() >= 10 ? r.completedAt.substring(0, 10) : r.completedAt);
                boolean oldScoring = r.scoringVersion < 2;
                String summary;
                String footSummary;
                if (oldScoring) {
                    String acc = r.totalRequiredPlacements <= 0 ? "N/A"
                            : Math.round(r.deductionAccuracy * 100) + "%";
                    summary = "HINTS " + r.hintsUsed + "/" + r.totalHints + "   ·   DEDUCTION " + acc;
                    String first = r.totalRequiredPlacements <= 0 ? "no board"
                            : r.correctFirstAttempts + "/" + r.totalRequiredPlacements;
                    footSummary = "FIRST TRY " + first;
                } else {
                    summary = "HINTS " + r.hintsUsed + "/" + r.totalHints
                            + "   ·   DEDUCTION " + String.format("%.1f/50", r.deductionScore);
                    footSummary = r.totalRequiredPlacements <= 0 ? "NO BOARD"
                            : "SOLVED " + r.solvedQuestions + "/" + r.totalQuestions
                            + "   ·   WRONG " + r.wrongRounds;
                }
                Label hints = pixel(summary, 11, INK_SOFT, false);
                hints.setLayoutX(14);
                hints.setLayoutY(93);
                Label foot = pixel(footSummary + "   ·   " + date, 10, INK_MUTED, false);
                foot.setLayoutX(14);
                foot.setLayoutY(114);
                card.getChildren().addAll(score, hints, foot);
            }
        } else {
            String notCompletedLine = slot.comingSoon ? "CASE FILE NOT YET RELEASED" : "LOCKED CASE FILE";
            Label line = pixel(slot.locked ? notCompletedLine : "NO SCORE RECORDED", 11, Color.web("#c0b292"), true);
            line.setLayoutX(14);
            line.setLayoutY(74);
            String notCompletedHint = slot.comingSoon ? "A new case is on its way"
                    : "Close earlier files to open this slot";
            Label hint = pixel(slot.locked ? notCompletedHint : "Close this case to record a score", 10, Color.web("#9c9483"), false);
            hint.setLayoutX(14);
            hint.setLayoutY(96);
            card.getChildren().addAll(line, hint);
        }
        return card;
    }

    private static Color statusColor(String status) {
        if ("COMPLETED".equals(status)) return STAMP;
        if ("LOCKED".equals(status)) return Color.web("#aca593");
        return Color.web("#cdb88a");
    }

    /** Opens the detailed Case Closed report for a completed case. */
    public void openCaseReport(CareerSnapshot.CaseSlot slot) {
        if (slot == null || !slot.completed || slot.record == null) return;
        CaseRecord r = slot.record.copy();
        CaseDefinition def = CaseRegistry.get().byId(slot.caseId);

        Pane panel = new Pane();
        List<Node> reveal = new ArrayList<>();
        Label gradeStamp = null;
        panel.setId("case-report-panel");
        panel.setPrefSize(920, 584);
        panel.setMinSize(920, 584);
        panel.setMaxSize(920, 584);
        panel.setStyle("-fx-background-color: #e8dcc0; -fx-border-width: 1; " +
                "-fx-border-color: #7d6641 #4a3a24 #3a2c1a #6b5636; -fx-background-radius: 10; -fx-border-radius: 10; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.65), 18, 0.2, 0, 8);");
        addImage(panel, "paper_report.png", 920, 584, 10);

        ImageView clip = themeImage("paperclip.png", 18, 40);
        if (clip != null) {
            clip.setLayoutX(842);
            clip.setLayoutY(-6);
            clip.setRotate(7);
            panel.getChildren().add(clip);
        }

        Label eyebrow = new Label("BEYOND JUDGEMENT  |  " + slot.label + "  |  " + slot.title.toUpperCase());
        eyebrow.setFont(Fx.serif(12));
        eyebrow.setTextFill(INK_SOFT);
        eyebrow.setLayoutX(44);
        eyebrow.setLayoutY(26);

        Label title = new Label("CASE CLOSED");
        title.setFont(Fx.ui(FontWeight.BOLD, 42));
        title.setTextFill(STAMP);
        title.setLayoutX(42);
        title.setLayoutY(44);

        String subText = "THE KILLER HAS BEEN IDENTIFIED";
        if (def != null && def.killerName != null && !def.killerName.isBlank()) {
            subText += "   |   KILLER: " + def.killerName.toUpperCase();
        }
        Label subtitle = new Label(subText);
        subtitle.setFont(Fx.serif(11));
        subtitle.setTextFill(INK_SOFT);
        subtitle.setLayoutX(46);
        subtitle.setLayoutY(102);

        Rectangle rule = new Rectangle(832, 1, Color.rgb(74, 58, 39, 0.5));
        rule.setLayoutX(44);
        rule.setLayoutY(128);

        panel.getChildren().addAll(eyebrow, title, subtitle, rule);
        reveal.add(eyebrow);
        reveal.add(title);
        reveal.add(subtitle);
        reveal.add(rule);

        if (r.legacyUnscored) {
            Label legacy = pixel("LEGACY COMPLETION", 18, STAMP, true);
            legacy.setLayoutX(46);
            legacy.setLayoutY(164);
            Label note = new Label("This case was closed before the investigation scoring system was added. "
                    + "It counts toward your career rank, but no score, grade, hints or deduction accuracy were invented for it.\n\n"
                    + "Completion date: " + safe(r.completedAt));
            note.setFont(Fx.serif(15));
            note.setTextFill(INK);
            note.setWrapText(true);
            note.setMaxWidth(800);
            note.setLayoutX(46);
            note.setLayoutY(204);
            panel.getChildren().addAll(legacy, note);
            reveal.add(legacy);
            reveal.add(note);
        } else {
            // big grade stamp box
            Pane gradeBox = new Pane();
            gradeBox.setLayoutX(46);
            gradeBox.setLayoutY(154);
            gradeBox.setPrefSize(190, 214);
            gradeBox.setStyle("-fx-background-color: rgba(250,244,226,0.55); -fx-border-width: 2; " +
                    "-fx-border-color: #7a1f24; -fx-background-radius: 8; -fx-border-radius: 8;");
            Rectangle innerFrame = new Rectangle(176, 200);
            innerFrame.setX(7);
            innerFrame.setY(7);
            innerFrame.setArcWidth(12);
            innerFrame.setArcHeight(12);
            innerFrame.setFill(Color.TRANSPARENT);
            innerFrame.setStroke(Color.rgb(122, 31, 36, 0.42));
            innerFrame.setStrokeWidth(1);
            gradeBox.getChildren().add(innerFrame);
            Label gradeCap = pixel("FINAL GRADE", 12, STAMP, true);
            gradeCap.setLayoutX(18);
            gradeCap.setLayoutY(16);
            String gradeText = r.grade == null ? "—" : r.grade;
            Label grade = new Label(gradeText);
            grade.setId("report-grade");
            grade.setFont(Fx.ui(FontWeight.BOLD, 122));
            grade.setTextFill(STAMP);
            grade.setAlignment(Pos.CENTER);
            grade.setPrefWidth(190);
            grade.setLayoutX(0);
            grade.setLayoutY(28);
            Label gradeSub = pixel("CASE FILE " + String.format("%03d", slot.number), 11, INK_MUTED, true);
            gradeSub.setAlignment(Pos.CENTER);
            gradeSub.setPrefWidth(190);
            gradeSub.setLayoutX(0);
            gradeSub.setLayoutY(180);
            gradeBox.getChildren().addAll(gradeCap, grade, gradeSub);
            panel.getChildren().add(gradeBox);
            reveal.add(gradeBox);
            gradeStamp = grade;

            Label scoreCap = pixel("FINAL SCORE", 12, STAMP, true);
            scoreCap.setLayoutX(278);
            scoreCap.setLayoutY(158);
            Label score = new Label((r.bestScore < 0 ? "—" : String.valueOf(r.bestScore)) + " / 100");
            score.setId("report-score");
            score.setFont(Fx.ui(FontWeight.BOLD, 38));
            score.setTextFill(INK);
            score.setLayoutX(276);
            score.setLayoutY(178);
            panel.getChildren().addAll(scoreCap, score);
            reveal.add(scoreCap);
            reveal.add(score);

            boolean oldScoring = r.scoringVersion < 2;
            double hintMax = oldScoring ? 60.0 : 50.0, dedMax = oldScoring ? 40.0 : 50.0;
            addReportRow(panel, reveal, 278, 258, "HINT SCORE", String.format("%.1f / %.0f", r.hintScore, hintMax),
                    "Hints used: " + r.hintsUsed + " of " + r.totalHints + " available");
            String deductionDetail;
            if (r.totalRequiredPlacements <= 0) {
                deductionDetail = "No deduction board in this case";
            } else if (oldScoring) {
                deductionDetail = "First-attempt accuracy: " + Math.round(r.deductionAccuracy * 100) + "%  ("
                        + r.correctFirstAttempts + " / " + r.totalRequiredPlacements + " required placements)";
            } else {
                deductionDetail = "Solved " + r.solvedQuestions + " / " + r.totalQuestions + " questions  ·  wrong rounds: "
                        + r.wrongRounds + "  ·  first-try " + Math.round(r.deductionAccuracy * 100) + "%  ("
                        + r.correctFirstAttempts + " / " + r.totalRequiredPlacements + " notes)";
            }
            addReportRow(panel, reveal, 278, 326, "DEDUCTION SCORE", String.format("%.1f / %.0f", r.deductionScore, dedMax),
                    deductionDetail);
            addReportRow(panel, reveal, 278, 394, "COMPLETED", safe(r.completedAt),
                    "Best record kept  ·  completions: " + r.completions
                            + (r.updatedAt != null && !r.updatedAt.isBlank() ? "  ·  best updated " + r.updatedAt : ""));
        }

        Button close = Fx.button("Close report", this::closeModal);
        close.setId("case-report-close");
        close.setLayoutX(44);
        close.setLayoutY(512);
        close.setStyle(buttonStyle(false));
        close.setOnMouseEntered(e -> close.setStyle(buttonStyle(true)));
        close.setOnMouseExited(e -> close.setStyle(buttonStyle(false)));
        Motion.tactile(close);
        Motion.interactive(close, 1.03, 0.97, 120, 170);
        panel.getChildren().add(close);
        reveal.add(close);

        boolean oldScoring = r.scoringVersion < 2;
        Label scoring = pixel(oldScoring ? "TOTAL 100 = HINT 60 + DEDUCTION 40"
                : "TOTAL 100 = HINT 50 + DEDUCTION 50", 10, INK_MUTED, true);
        scoring.setLayoutX(640);
        scoring.setLayoutY(534);
        panel.getChildren().add(scoring);
        reveal.add(scoring);

        Label archive = pixel("BUREAU RECORDS  ·  ARCHIVE COPY", 9, INK_MUTED, false);
        archive.setLayoutX(710);
        archive.setLayoutY(26);
        panel.getChildren().add(archive);
        reveal.add(archive);

        showModal(panel, true, null);
        List<Animation> modalAnims = new ArrayList<>();
        modalAnims.add(Motion.panelRise(panel, 14, 0.984, 240));
        modalAnims.addAll(Motion.staggerIn(reveal, 0, 6, 180, 14, 30));
        if (gradeStamp != null) modalAnims.add(Motion.popIn(gradeStamp, 300, 0.74, 170));
        Motion.playScoped(panel, modalAnims.toArray(new Animation[0]));
    }

    private static void addReportRow(Pane panel, List<Node> reveal, double x, double y, String label, String value, String detail) {
        Label cap = pixel(label, 11, STAMP, true);
        cap.setLayoutX(x);
        cap.setLayoutY(y);
        Label val = pixel(value, 17, INK, true);
        val.setLayoutX(x + 170);
        val.setLayoutY(y - 3);
        Label det = pixel(detail, 11, INK_SOFT, false);
        det.setLayoutX(x);
        det.setLayoutY(y + 22);
        det.setWrapText(true);
        det.setMaxWidth(540);
        panel.getChildren().addAll(cap, val, det);
        reveal.add(cap);
        reveal.add(val);
        reveal.add(det);
    }

    private static String safe(String s) {
        return s == null || s.isBlank() ? "—" : s;
    }

    // --------------------------------------------------------------- BADGES
    private void renderBadges(CareerSnapshot s) {
        Label heading = pixel("BADGES & ACHIEVEMENTS — 7 RECORDS", 13, GOLD, true);
        heading.setLayoutX(24);
        heading.setLayoutY(14);
        Label sub = pixel("Unlocked badges stay unlocked forever", 11, MUTED, false);
        sub.setAlignment(Pos.CENTER_RIGHT);
        sub.setPrefWidth(360);
        sub.setLayoutX(CONTENT_W - 24 - 360);
        sub.setLayoutY(15);
        board.getChildren().addAll(heading, sub);

        double cardW = 275, cardH = 224, gapX = 12, gapY = 10;
        double x0 = 20, y0 = 42;
        List<CareerSnapshot.AchievementState> list = s.achievements;
        List<Node> cards = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            int col = i % 4, row = i / 4;
            Pane card = badgeCard(list.get(i), cardW, cardH, 40 + i * 55);
            card.setLayoutX(x0 + col * (cardW + gapX));
            card.setLayoutY(y0 + row * (cardH + gapY));
            board.getChildren().add(card);
            cards.add(card);
        }
        // Amber motes only for unlocked records, as a gentle one-shot sparkle over the medallion.
        badgeFx.clearOneShots();
        if (badgeFx.getParent() == null) board.getChildren().add(badgeFx);
        for (int i = 0; i < list.size(); i++) {
            CareerSnapshot.AchievementState st = list.get(i);
            if (!st.unlocked) continue;
            int col = i % 4, row = i / 4;
            double cx = x0 + col * (cardW + gapX) + 48;
            double cy = y0 + row * (cardH + gapY) + 48;
            int count = st.achievement.rare ? 9 : 5;
            badgeFx.scheduleBurst(cx, cy, count, 40 + i * 55 + 430, 20);
        }
        badgeFx.start();
        for (Timeline t : Motion.staggerIn(cards, 0, 16, 300, 55, 30)) playBoard(t);
    }

    private Pane badgeCard(CareerSnapshot.AchievementState st, double w, double h, double delay) {
        Achievement a = st.achievement;
        boolean unlocked = st.unlocked;
        Pane card = new Pane();
        card.setId("badge-card-" + a.code);
        card.setPrefSize(w, h);
        card.setMinSize(w, h);
        card.setMaxSize(w, h);

        if (unlocked) {
            // Dark investigation-record card with a muted gold frame; the badge art stays full colour.
            card.setStyle("-fx-background-color: linear-gradient(to bottom, #2c241a, #1a140e 62%, #120d09); " +
                    "-fx-border-width: 2; " +
                    "-fx-border-color: #c9a24a #4a3520 #3a2817 #8a6a2f; -fx-background-radius: 8; -fx-border-radius: 8; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.62), 9, 0.18, 2, 4);");
            Rectangle highlight = new Rectangle(w - 12, 2, GOLD_L);
            highlight.setArcWidth(2);
            highlight.setArcHeight(2);
            highlight.setLayoutX(6);
            highlight.setLayoutY(5);
            highlight.setOpacity(0.55);
            card.getChildren().add(highlight);

            if (a.rare) addRareEffects(card, delay);

            // dark medallion behind the full-colour badge art
            Pane medallion = new Pane();
            medallion.setLayoutX(13);
            medallion.setLayoutY(13);
            medallion.setPrefSize(70, 70);
            medallion.setStyle("-fx-background-color: #1a140e; -fx-border-color: #8a6a2f; -fx-border-width: 2; " +
                    "-fx-background-radius: 6; -fx-border-radius: 6;");
            if (a.rare) {
                javafx.scene.effect.DropShadow goldGlow = new javafx.scene.effect.DropShadow(16, Color.rgb(232, 207, 138, 0.70));
                goldGlow.setSpread(0.18);
                medallion.setEffect(goldGlow);
            }
            Rectangle inner = new Rectangle(60, 60);
            inner.setX(3);
            inner.setY(3);
            inner.setArcWidth(10);
            inner.setArcHeight(10);
            inner.setFill(Color.TRANSPARENT);
            inner.setStroke(Color.rgb(201, 162, 74, 0.4));
            inner.setStrokeWidth(1);
            medallion.getChildren().add(inner);

            // One-time light sweep across the medallion, then a soft breath on the badge.
            Pane shine = new Pane();
            shine.setPrefSize(70, 70);
            shine.setMinSize(70, 70);
            shine.setMaxSize(70, 70);
            shine.setMouseTransparent(true);
            Rectangle shineClip = new Rectangle(70, 70);
            shineClip.setArcWidth(12);
            shineClip.setArcHeight(12);
            shine.setClip(shineClip);
            Rectangle glint = new Rectangle(12, 70, Color.rgb(255, 240, 200, 0.30));
            glint.setLayoutX(-16);
            shine.getChildren().add(glint);
            medallion.getChildren().add(shine);
            Timeline sweep = new Timeline(
                    new KeyFrame(Duration.ZERO, new KeyValue(glint.layoutXProperty(), -16)),
                    new KeyFrame(Duration.millis(520), new KeyValue(glint.layoutXProperty(), 76, Interpolator.EASE_BOTH)));
            sweep.setDelay(Duration.millis(delay + 140));
            sweep.setCycleCount(2);
            playBoard(sweep);
            playBoard(breath(medallion, 620, 1.10, 2, delay + 260));

            card.getChildren().add(medallion);
        } else {
            addImage(card, "card_locked_badge.png", w, h);
            card.setStyle("-fx-background-color: #111520; -fx-border-width: 1; -fx-border-color: #353126; " +
                    "-fx-background-radius: 8; -fx-border-radius: 8; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.45), 6, 0.1, 2, 3);");
            Pane medallion = new Pane();
            medallion.setLayoutX(13);
            medallion.setLayoutY(13);
            medallion.setPrefSize(70, 70);
            medallion.setStyle("-fx-background-color: #0c0f17; -fx-border-color: #2a2c35; -fx-border-width: 2; " +
                    "-fx-background-radius: 6; -fx-border-radius: 6;");
            card.getChildren().add(medallion);
        }

        ImageView art = sprite(a.asset, 64);
        if (art != null) {
            art.setId("badge-image-" + a.code);
            art.setLayoutX(16);
            art.setLayoutY(16);
            if (!unlocked) {
                ColorAdjust grey = new ColorAdjust();
                grey.setSaturation(-1.0);
                grey.setBrightness(-0.34);
                grey.setContrast(-0.05);
                art.setEffect(grey);
                art.setOpacity(0.9);
            } else {
                playBoard(pop(art, 280, 0.82, delay + 90));
            }
            card.getChildren().add(art);
        }

        Label title = pixel(a.title, 15, unlocked ? IVORY : Color.web("#a6a08f"), true);
        title.setId("badge-title-" + a.code);
        title.setLayoutX(94);
        title.setLayoutY(20);
        title.setWrapText(true);
        title.setMaxWidth(w - 108);

        Label desc = pixel(a.description, 11, unlocked ? Color.web("#c9bb9c") : Color.web("#8a8475"), false);
        desc.setLayoutX(16);
        desc.setLayoutY(92);
        desc.setWrapText(true);
        desc.setMaxWidth(w - 32);
        desc.setLineSpacing(2);

        Label status = pixel(unlocked ? "UNLOCKED" : "LOCKED", 12, unlocked ? GOLD_L : Color.web("#9f9988"), true);
        status.setId("badge-status-" + a.code);
        status.setLayoutX(16);
        status.setLayoutY(152);
        if (unlocked) {
            status.setStyle("-fx-border-color: #8a6a2f; -fx-border-width: 1; -fx-padding: 1 6 1 6; " +
                    "-fx-background-color: rgba(201,162,74,0.10); -fx-background-radius: 4; -fx-border-radius: 4;");
        }

        Label foot;
        if (unlocked) {
            foot = pixel(st.unlockedAt == null || st.unlockedAt.isBlank()
                    ? "Badge recorded in your career archive"
                    : "Unlocked  " + st.unlockedAt, 10, Color.web("#a89a76"), false);
        } else {
            foot = pixel(st.progressText, 12, Color.web("#c2a26a"), true);
        }
        foot.setId("badge-progress-" + a.code);
        foot.setLayoutX(16);
        foot.setLayoutY(180);
        foot.setWrapText(true);
        foot.setMaxWidth(w - 32);

        card.getChildren().addAll(title, desc, status, foot);

        // Animated progress bar for locked badges: track + gold fill grows from empty.
        if (!unlocked) {
            double barW = w - 32;
            Rectangle track = new Rectangle(barW, 5);
            track.setArcWidth(5);
            track.setArcHeight(5);
            track.setLayoutX(16);
            track.setLayoutY(208);
            track.setFill(Color.rgb(20, 24, 34, 0.9));
            track.setStroke(Color.rgb(201, 162, 74, 0.35));
            track.setStrokeWidth(1);
            Rectangle fill = new Rectangle(0, 5);
            fill.setArcWidth(5);
            fill.setArcHeight(5);
            fill.setLayoutX(16);
            fill.setLayoutY(208);
            fill.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                    new Stop(0, BRONZE), new Stop(1, GOLD_L)));
            double frac = Math.max(0, Math.min(1, st.current / (double) st.target));
            card.getChildren().addAll(track, fill);
            Timeline barAnim = Motion.widthTo(fill, barW * frac, 420, Math.min(delay + 120, 320));
            if (barAnim != null) boardAnims.add(barAnim);
        }

        // Hover: only unlocked record cards respond; locked records stay still and darkened.
        if (unlocked) {
            final String baseStyle = card.getStyle();
            final String hoverStyle = "-fx-background-color: linear-gradient(to bottom, #3a2e20, #201810 62%, #130e09); " +
                    "-fx-border-width: 2; " +
                    "-fx-border-color: #f0d581 #6b5636 #5c4526 #c9a24a; -fx-background-radius: 8; -fx-border-radius: 8; " +
                    "-fx-effect: dropshadow(gaussian, rgba(232,207,138,0.38), 13, 0.22, 2, 4);";
            card.setOnMouseEntered(e -> {
                card.setStyle(hoverStyle);
                Motion.scaleTo(card, 1.03, 140);
            });
            card.setOnMouseExited(e -> {
                card.setStyle(baseStyle);
                Motion.scaleTo(card, 1.0, 190);
            });
            Motion.interactive(card, 1.03, 0.985, 140, 190);
        }
        return card;
    }

    /** Rare unlocked badges get a soft golden halo and a few slow drifting motes. */
    private void addRareEffects(Pane card, double delay) {
        Circle halo = new Circle(48, 48, 46);
        halo.setMouseTransparent(true);
        halo.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 229, 150, 0.55)),
                new Stop(0.55, Color.rgb(232, 207, 138, 0.20)),
                new Stop(1, Color.rgb(232, 207, 138, 0))));
        card.getChildren().add(halo);
        Timeline haloBreath = Motion.breatheOpacity(halo, 0.35, 0.85, 1500 + (delay % 400), delay);
        if (haloBreath != null) boardAnims.add(haloBreath);

        double[][] motes = {{-2, 18, 1.8}, {86, 30, 1.5}, {72, 86, 1.9}, {8, 82, 1.4}};
        for (int i = 0; i < motes.length; i++) {
            Circle mote = new Circle(motes[i][0], motes[i][1], motes[i][2], Color.rgb(255, 236, 176, 0.85));
            mote.setMouseTransparent(true);
            card.getChildren().add(mote);
            double drift = 7 + i * 2;
            Timeline twinkle = new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(mote.translateYProperty(), 0),
                            new KeyValue(mote.opacityProperty(), 0.15)),
                    new KeyFrame(Duration.millis(900 + i * 260),
                            new KeyValue(mote.translateYProperty(), -drift, Interpolator.EASE_BOTH),
                            new KeyValue(mote.opacityProperty(), 0.85, Interpolator.EASE_BOTH)),
                    new KeyFrame(Duration.millis(1800 + i * 520),
                            new KeyValue(mote.translateYProperty(), -drift * 1.8),
                            new KeyValue(mote.opacityProperty(), 0.10)));
            twinkle.setCycleCount(Animation.INDEFINITE);
            twinkle.setDelay(Duration.millis(delay + 180 + i * 160));
            boardAnims.add(twinkle);
            twinkle.play();
        }
    }

    // --------------------------------------------------------------- motion
    /** Stops the short animations of the tab that is being replaced. */
    private void stopBoardAnims() {
        for (Animation a : boardAnims) if (a != null) a.stop();
        boardAnims.clear();
        if (badgeFx != null) {
            badgeFx.stop();
            badgeFx.clearOneShots();
        }
    }

    private void playBoard(Animation a) {
        if (a == null) return;
        boardAnims.add(a);
        a.play();
    }

    /** One-time pop from a slightly smaller scale back to the resting size. */
    private static Animation pop(Node n, double millis, double fromScale, double delay) {
        if (n == null) return null;
        double sx = n.getScaleX(), sy = n.getScaleY();
        n.setScaleX(sx * fromScale);
        n.setScaleY(sy * fromScale);
        Timeline t = new Timeline(new KeyFrame(Duration.millis(millis),
                new KeyValue(n.scaleXProperty(), sx, Interpolator.EASE_OUT),
                new KeyValue(n.scaleYProperty(), sy, Interpolator.EASE_OUT)));
        t.setDelay(Duration.millis(delay));
        return t;
    }

    /** Gentle scale "breath" (out and back) used on rank and badge art. */
    private static Animation breath(Node n, double millis, double scale, int cycles, double delay) {
        if (n == null) return null;
        ScaleTransition t = new ScaleTransition(Duration.millis(millis), n);
        t.setFromX(1); t.setFromY(1);
        t.setToX(scale); t.setToY(scale);
        t.setAutoReverse(true);
        t.setCycleCount(cycles * 2);
        t.setInterpolator(Interpolator.EASE_BOTH);
        t.setDelay(Duration.millis(delay));
        return t;
    }

    // --------------------------------------------------------------- helpers
    private static ImageView themeImage(String name, double w, double h) {
        String path = THEME + name;
        if (!Fx.exists(path)) return null;
        ImageView v = new ImageView(Fx.img(path));
        v.setFitWidth(w);
        v.setFitHeight(h);
        v.setSmooth(false);
        v.setMouseTransparent(true);
        return v;
    }

    private static void addImage(Pane pane, String name, double w, double h) {
        addImage(pane, name, w, h, 8);
    }

    private static void addImage(Pane pane, String name, double w, double h, double radius) {
        ImageView v = themeImage(name, w, h);
        if (v != null) {
            roundClip(v, w, h, radius);
            pane.getChildren().add(v);
        }
    }

    private static void roundClip(ImageView v, double w, double h, double radius) {
        if (v == null) return;
        Rectangle clip = new Rectangle(w, h);
        clip.setArcWidth(radius * 2);
        clip.setArcHeight(radius * 2);
        v.setClip(clip);
    }

    private static ImageView sprite(String asset, double size) {
        if (asset == null || !Fx.exists(asset)) return null;
        ImageView v = new ImageView(Fx.img(asset));
        v.setFitWidth(size);
        v.setFitHeight(size);
        v.setPreserveRatio(true);
        v.setSmooth(true);
        return v;
    }

    private static Label pixel(String text, double size, Color color, boolean bold) {
        Label l = new Label(text);
        l.setFont(Fx.ui(bold ? FontWeight.BOLD : FontWeight.NORMAL, size));
        l.setTextFill(color);
        return l;
    }

    private static String buttonStyle(boolean hover) {
        return "-fx-background-color: " + (hover ? "#33231a" : "#241810") + "; -fx-text-fill: #f1e8cc; " +
                "-fx-font-family: 'Palatino Linotype'; -fx-font-weight: bold; -fx-font-size: 17px; " +
                "-fx-background-radius: 6; -fx-border-radius: 6; -fx-border-width: 2; " +
                "-fx-border-color: " + (hover ? "#e8cf8a" : "#c9a24a") + " #3a2618 #3a2618 " + (hover ? "#e8cf8a" : "#8a6a2f") + ";";
    }

    @Override public void leave() {
        stopBoardAnims();
        if (dust != null) dust.stop();
        if (grain != null) grain.stop();
    }

    @Override public void key(KeyEvent e) {
        super.key(e);
        if (e.isConsumed()) return;
        if (e.getCode() == KeyCode.ESCAPE && !hasModal()) {
            e.consume();
            App.show(new OfficeScreen());
        }
    }
}
