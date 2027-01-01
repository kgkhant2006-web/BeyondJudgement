package game.ui;

import game.db.SaveStore;
import game.engine.ProfileRules;
import game.engine.career.CareerService;
import game.engine.career.CareerSnapshot;
import game.engine.career.Rank;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * The player's profile card, opened from the ID slip in the top-right corner of the office.
 * Shows career level / rank progress and lets the player change the local profile name and portrait
 * (default rank portraits, a custom image cropped to a square, or follow the rank portrait).
 */
public final class ProfilePanel {
    private static final Color INK = Color.web("#1d1a14");
    private static final Color INK_SOFT = Color.web("#4a3a27");
    private static final Color INK_MUTED = Color.web("#776447");
    private static final Color STAMP = Color.web("#7a1f24");
    private static final Color RED = Color.web("#8e1b1b");
    private static final Color ERR = Color.web("#a02020");
    private static final double PANEL_W = 1060, PANEL_H = 580;
    private static final double SHEET_W = 1000, SHEET_H = 446;
    private static final double TRACK_W = 492;

    private final Pane root = new Pane();
    private final Runnable onClose;
    private final Runnable onChanged;
    private final TextField nameField = new TextField();
    private final Label nameCount = new Label("0 / " + NameScreen.MAX_LENGTH);
    private final Label nameStatus = new Label("");
    private final Label avatarStatus = new Label("");
    private final ImageView portrait = new ImageView();
    private final ImageView emblem = new ImageView();
    private final Label levelLabel = new Label("LEVEL 1 / " + Rank.values().length);
    private final Label rankName = new Label(Rank.ROOKIE.displayName);
    private final Label progressText = new Label("0 / 12 CASES CLOSED");
    private final Label nextRankText = new Label("");
    private final Rectangle progressFill = new Rectangle(0, 14);
    private final Pane[] thumbs = new Pane[PlayerAvatar.DEFAULTS.length];
    private final ImageView[] thumbArt = new ImageView[PlayerAvatar.DEFAULTS.length];
    private final Tooltip[] thumbTips = new Tooltip[PlayerAvatar.DEFAULTS.length];
    private final Pane uploadSlot = new Pane();
    private final ImageView uploadArt = new ImageView();
    private final Label uploadPlus = new Label("+");
    private final Label uploadHint = new Label("PHOTO");
    private final String[] chosenAvatar;
    private final List<String> pendingCustom = new ArrayList<>();
    private final List<Animation> anims = new ArrayList<>();
    private Animation progressAnim;
    private Circle rankGlow;
    private Pane cropOverlay;
    private Pane rankUpOverlay;
    private Timeline rankUpTimeline;
    private boolean committed;
    private boolean closed;
    private Rank currentRank = Rank.ROOKIE;
    /** Last rank the player has seen in their personnel file (in-memory only, not saved). */
    private static Rank lastSeenRank;

    public ProfilePanel(Runnable onClose, Runnable onChanged) {
        this.onClose = onClose;
        this.onChanged = onChanged == null ? () -> { } : onChanged;
        this.chosenAvatar = new String[]{Session.avatar == null ? "" : Session.avatar};
        build();
        refreshAvatarUi();
        loadRank();
    }

    /** The panel node to hand to Screen.showModal. */
    public Pane view() { return root; }

    /** Applies the staged name and portrait only when the player clicks DONE. */
    private void confirmAndClose() {
        String raw = nameField.getText() == null ? "" : nameField.getText().trim();
        String nameMsg = ProfileRules.validateName(raw);
        if (nameMsg != null) {
            App.sfx("error");
            setNameStatus(nameMsg, true);
            track(Motion.shakeX(nameField, 5, 240));
            nameField.requestFocus();
            return;
        }
        String n = ProfileRules.cleanName(raw);
        if (!n.equals(nameField.getText())) nameField.setText(n);
        setNameStatus("", false);

        String originalName = Session.name;
        if (!n.equals(originalName)) {
            Session.name = n;
            final int pid = Session.pid;
            final String value = n;
            App.BG.execute(() -> SaveStore.setName(pid, value));
        }

        String oldAvatar = Session.avatar == null ? "" : Session.avatar;
        String staged = chosenAvatar[0] == null ? "" : chosenAvatar[0];
        if (!staged.equals(oldAvatar)) {
            Session.avatar = staged;
            final int pid = Session.pid;
            App.BG.execute(() -> SaveStore.setAvatar(pid, staged));
            if (PlayerAvatar.isCustom(oldAvatar)) PlayerAvatar.deleteCustom(oldAvatar);
        }

        // Remove temporary crops from this session that were never chosen.
        for (String v : pendingCustom) {
            if (!v.equals(staged)) PlayerAvatar.deleteCustom(v);
        }
        pendingCustom.clear();
        committed = true;
        onChanged.run();
        onClose.run();
    }

    /** Called when the modal finishes closing (DONE, X or Escape). Discards unconfirmed edits. */
    public void closed() {
        closed = true;
        Motion.stopAll(anims);
        anims.clear();
        progressAnim = null;
        rankUpTimeline = null;
        if (rankUpOverlay != null) {
            root.getChildren().remove(rankUpOverlay);
            rankUpOverlay = null;
        }
        if (committed) return;
        for (String v : pendingCustom) PlayerAvatar.deleteCustom(v);
        pendingCustom.clear();
    }

    private void track(Animation a) {
        if (a != null) anims.add(a);
    }

    /** Closes the crop dialog on Escape if it is open. Returns true when it was open. */
    public boolean cancelCropIfOpen() {
        if (cropOverlay == null) return false;
        removeCropOverlay();
        App.sfx("click");
        return true;
    }

    // ---------------------------------------------------------------- layout
    private void build() {
        root.setId("profile-panel");
        root.getStyleClass().add("panel");
        root.setPrefSize(PANEL_W, PANEL_H);
        root.setMinSize(PANEL_W, PANEL_H);
        root.setMaxSize(PANEL_W, PANEL_H);

        Label title = new Label(UiText.of("DETECTIVE PROFILE"));
        title.setFont(Fx.serif(34));
        title.setTextFill(Color.web("#f1e8cc"));
        title.setLayoutX(40);
        title.setLayoutY(18);

        Button done = headerButton("DONE", this::confirmAndClose);
        done.setId("profile-done");
        done.setLayoutX(894);
        done.setLayoutY(26);
        done.setPrefSize(106, 40);

        Button x = new Button("✕");
        x.setStyle("-fx-background-color: transparent; -fx-text-fill: #f1e8cc; -fx-font-size: 26px;");
        x.setFocusTraversable(false);
        Cursors.handButton(x);
        x.setLayoutX(1016);
        x.setLayoutY(14);
        x.setOnAction(e -> { App.sfx("click"); onClose.run(); });
        Motion.tactile(x);
        Motion.tactile(done);
        Motion.interactive(done, 1.035, 0.97, 120, 170);
        Motion.interactive(x, 1.08, 0.94, 120, 170);

        Pane sheet = new Pane();
        sheet.setId("profile-sheet");
        sheet.setLayoutX((PANEL_W - SHEET_W) / 2.0);
        sheet.setLayoutY(82);
        sheet.setPrefSize(SHEET_W, SHEET_H);
        sheet.setMinSize(SHEET_W, SHEET_H);
        sheet.setMaxSize(SHEET_W, SHEET_H);
        sheet.setStyle("-fx-background-color: linear-gradient(to bottom, #f8f1dd, #f1e8cc 55%, #e7d9b4); " +
                "-fx-border-color: #3b2f1f; -fx-border-width: 2; -fx-background-radius: 12; -fx-border-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 14, 0.2, 4, 6);");

        // Double ruled inner frame, matching the dialogue box and the first-run card.
        Rectangle inner1 = new Rectangle(SHEET_W - 20, SHEET_H - 20);
        inner1.setX(10); inner1.setY(10);
        inner1.setArcWidth(22); inner1.setArcHeight(22);
        inner1.setFill(null); inner1.setStroke(Color.web("#b7a679")); inner1.setStrokeWidth(1); inner1.setMouseTransparent(true);
        Rectangle inner2 = new Rectangle(SHEET_W - 26, SHEET_H - 26);
        inner2.setX(13); inner2.setY(13);
        inner2.setArcWidth(17); inner2.setArcHeight(17);
        inner2.setFill(null); inner2.setStroke(Color.web("#d6c8a2")); inner2.setStrokeWidth(1); inner2.setMouseTransparent(true);

        // ---- left column: portrait + avatar picker
        Pane frame = new Pane();
        frame.setLayoutX(40); frame.setLayoutY(36);
        frame.setPrefSize(220, 220); frame.setMinSize(220, 220); frame.setMaxSize(220, 220);
        portrait.setId("profile-avatar");
        portrait.setFitWidth(220); portrait.setFitHeight(220);
        portrait.setPreserveRatio(true); portrait.setSmooth(true);
        portrait.setLayoutX(0); portrait.setLayoutY(0);
        frame.getChildren().add(portrait);

        for (int i = 0; i < thumbs.length; i++) {
            final int idx = i;
            String asset = PlayerAvatar.DEFAULTS[i][0];
            Pane t = new Pane();
            t.setId("avatar-option-" + i);
            t.setLayoutX(40 + i * 82);
            t.setLayoutY(270);
            t.setPrefSize(78, 78); t.setMinSize(78, 78); t.setMaxSize(78, 78);
            ImageView iv = new ImageView(Fx.exists(asset) ? Fx.img(asset) : null);
            iv.setFitWidth(64); iv.setFitHeight(64);
            iv.setPreserveRatio(true); iv.setSmooth(true);
            iv.setLayoutX(7); iv.setLayoutY(7);
            iv.setMouseTransparent(true);
            thumbArt[i] = iv;
            t.getChildren().add(iv);
            Cursors.hand(t);
            Tooltip tip = new Tooltip("Default portrait — " + PlayerAvatar.DEFAULTS[i][1]);
            thumbTips[i] = tip;
            Tooltip.install(t, tip);
            t.setOnMouseClicked(e -> { App.sfx("click"); selectAvatar(PlayerAvatar.DEFAULTS[idx][0]); });
            t.setOnMouseEntered(e -> Motion.glide(t, 0, -2, 120));
            t.setOnMouseExited(e -> Motion.glide(t, 0, 0, 170));
            Motion.interactive(t, 1.045, 0.97, 120, 170);
            thumbs[i] = t;
            sheet.getChildren().add(t);
        }

        // One slot for the latest uploaded photo, next to the default rank portraits.
        uploadSlot.setId("profile-upload-slot");
        uploadSlot.setLayoutX(40 + thumbs.length * 82);
        uploadSlot.setLayoutY(270);
        uploadSlot.setPrefSize(78, 78); uploadSlot.setMinSize(78, 78); uploadSlot.setMaxSize(78, 78);
        uploadArt.setFitWidth(64); uploadArt.setFitHeight(64);
        uploadArt.setPreserveRatio(true); uploadArt.setSmooth(true);
        uploadArt.setLayoutX(7); uploadArt.setLayoutY(7);
        uploadArt.setMouseTransparent(true);
        uploadPlus.setFont(Fx.ui(FontWeight.BOLD, 30));
        uploadPlus.setTextFill(Color.web("#8a6a2f"));
        uploadPlus.setPrefWidth(78); uploadPlus.setAlignment(Pos.CENTER);
        uploadPlus.setLayoutX(0); uploadPlus.setLayoutY(13);
        uploadPlus.setMouseTransparent(true);
        uploadHint.setFont(Fx.ui(FontWeight.BOLD, 9));
        uploadHint.setTextFill(Color.web("#8a6a2f"));
        uploadHint.setPrefWidth(78); uploadHint.setAlignment(Pos.CENTER);
        uploadHint.setLayoutX(0); uploadHint.setLayoutY(50);
        uploadHint.setMouseTransparent(true);
        uploadSlot.getChildren().addAll(uploadArt, uploadPlus, uploadHint);
        Cursors.hand(uploadSlot);
        Tooltip.install(uploadSlot, new Tooltip("Upload a photo or use your latest upload"));
        uploadSlot.setOnMouseClicked(e -> {
            String latest = PlayerAvatar.latestUpload();
            if (latest == null) { uploadImage(); return; }
            App.sfx("click");
            selectAvatar(latest);
        });
        uploadSlot.setOnMouseEntered(e -> Motion.glide(uploadSlot, 0, -2, 120));
        uploadSlot.setOnMouseExited(e -> Motion.glide(uploadSlot, 0, 0, 170));
        Motion.interactive(uploadSlot, 1.045, 0.97, 120, 170);
        sheet.getChildren().add(uploadSlot);

        Button upload = Fx.compactButton("UPLOAD PHOTO", 14, this::uploadImage);
        upload.setId("profile-upload");
        upload.setLayoutX(40); upload.setLayoutY(362);
        upload.setPrefSize(160, 40);
        Motion.tactile(upload);
        Motion.interactive(upload, 1.03, 0.97, 120, 170);

        Button follow = Fx.compactButton("RANK PORTRAIT", 14, () -> selectAvatar(""));
        follow.setId("profile-rank-portrait");
        follow.setLayoutX(212); follow.setLayoutY(362);
        follow.setPrefSize(178, 40);
        Motion.tactile(follow);
        Motion.interactive(follow, 1.03, 0.97, 120, 170);
        Tooltip.install(follow, new Tooltip("Follow your current rank portrait"));

        avatarStatus.setId("profile-avatar-status");
        avatarStatus.setFont(Fx.ui(FontWeight.BOLD, 13));
        avatarStatus.setTextFill(INK_SOFT);
        avatarStatus.setLayoutX(40); avatarStatus.setLayoutY(412);
        avatarStatus.setPrefWidth(360); avatarStatus.setMaxWidth(360);
        avatarStatus.setWrapText(true);

        // ---- right column: name + career level
        Label nameTag = mono("NAME", 12, INK_MUTED, true);
        nameTag.setLayoutX(464); nameTag.setLayoutY(38);

        nameCount.setId("profile-name-count");
        nameCount.setFont(Fx.ui(FontWeight.BOLD, 13));
        nameCount.setTextFill(INK_MUTED);
        nameCount.setAlignment(Pos.CENTER_RIGHT);
        nameCount.setLayoutX(640); nameCount.setLayoutY(38);
        nameCount.setPrefWidth(156);

        nameField.setId("profile-name-field");
        nameField.setLayoutX(464); nameField.setLayoutY(62);
        nameField.setPrefSize(334, 46);
        nameField.setStyle("-fx-font-family: 'Palatino Linotype'; -fx-font-weight: bold; -fx-font-size: 22px; " +
                "-fx-background-color: #fff6d8; -fx-border-color: #3b2f1f; -fx-border-width: 2; " +
                "-fx-background-radius: 6; -fx-border-radius: 6; " +
                "-fx-text-fill: #1d1a14; -fx-prompt-text-fill: #9a8f72; -fx-padding: 6 10 6 10;");
        nameField.setPromptText("Type a name");
        String startName = Session.name == null ? "" : Session.name;
        if (startName.isBlank()) startName = "Detective";
        nameField.setText(startName);
        nameField.textProperty().addListener((o, a, b) -> {
            if (b != null && b.length() > NameScreen.MAX_LENGTH) {
                nameField.setText(b.substring(0, NameScreen.MAX_LENGTH));
                return;
            }
            updateNameCount();
            if (b == null || b.trim().isEmpty()) setNameStatus("", false);
            else {
                String msg = ProfileRules.validateName(b);
                setNameStatus(msg == null ? "" : msg, msg != null);
            }
        });
        nameField.setOnAction(e -> {
            if (cropOverlay != null) return;
            App.sfx("click");
            saveName();
        });

        Button saveNameBtn = Fx.compactButton("SAVE", 16, this::saveName);
        saveNameBtn.getStyleClass().add("btn-red");
        saveNameBtn.setId("profile-save-name");
        saveNameBtn.setLayoutX(810); saveNameBtn.setLayoutY(62);
        saveNameBtn.setPrefSize(146, 46);
        Motion.tactile(saveNameBtn);
        Motion.interactive(saveNameBtn, 1.03, 0.97, 120, 170);

        nameStatus.setId("profile-name-status");
        nameStatus.setFont(Fx.ui(FontWeight.BOLD, 13));
        nameStatus.setTextFill(INK_SOFT);
        nameStatus.setLayoutX(464); nameStatus.setLayoutY(114);
        nameStatus.setPrefWidth(320);

        Rectangle rule = new Rectangle(492, 1, Color.rgb(74, 58, 39, 0.42));
        rule.setX(464); rule.setY(144);

        Label levelTag = mono("CAREER LEVEL", 12, INK_MUTED, true);
        levelTag.setLayoutX(464); levelTag.setLayoutY(158);

        levelLabel.setId("profile-level");
        levelLabel.setFont(Fx.ui(FontWeight.BOLD, 30));
        levelLabel.setTextFill(INK);
        levelLabel.setLayoutX(464); levelLabel.setLayoutY(178);

        emblem.setId("profile-rank-emblem");
        emblem.setFitWidth(58); emblem.setFitHeight(58);
        emblem.setPreserveRatio(true); emblem.setSmooth(true);
        emblem.setLayoutX(898); emblem.setLayoutY(168);
        Tooltip.install(emblem, new Tooltip("Rank emblem"));
        emblem.setOnMouseEntered(e -> {
            Motion.scaleTo(emblem, 1.10, 140);
            emblem.setEffect(new DropShadow(12, Color.rgb(201, 162, 74, 0.78)));
        });
        emblem.setOnMouseExited(e -> {
            Motion.scaleTo(emblem, 1.0, 190);
            emblem.setEffect(null);
        });

        // Dark metallic badge plate: brushed gunmetal with a muted brass bevel, so the rank emblem
        // sits like a real desk badge rather than floating on the paper.
        Pane badgePlate = new Pane();
        badgePlate.setLayoutX(884);
        badgePlate.setLayoutY(154);
        badgePlate.setPrefSize(86, 86);
        badgePlate.setMinSize(86, 86);
        badgePlate.setMaxSize(86, 86);
        badgePlate.setMouseTransparent(true);
        badgePlate.setStyle("-fx-background-color: linear-gradient(to bottom, #3a322a, #1a1511 55%, #0c0906); " +
                "-fx-border-color: #d8b869 #5c4524 #3a2a16 #8a6a2f; -fx-border-width: 2; " +
                "-fx-background-radius: 43; -fx-border-radius: 43; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.62), 10, 0.25, 2, 4);");
        Circle plateInner = new Circle(43, 43, 33);
        plateInner.setFill(null);
        plateInner.setStroke(Color.rgb(232, 207, 138, 0.26));
        plateInner.setStrokeWidth(1);
        badgePlate.getChildren().add(plateInner);

        // Soft golden halo behind the emblem, flashed once when the rank record finishes loading.
        Circle rankGlow = new Circle(898 + 29, 168 + 29, 42);
        rankGlow.setMouseTransparent(true);
        rankGlow.setOpacity(0);
        rankGlow.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(232, 207, 138, 0.60)),
                new Stop(0.55, Color.rgb(201, 162, 74, 0.22)),
                new Stop(1, Color.rgb(201, 162, 74, 0))));
        this.rankGlow = rankGlow;

        rankName.setId("profile-rank-name");
        rankName.setFont(Fx.ui(FontWeight.BOLD, 21));
        rankName.setTextFill(STAMP);
        rankName.setLayoutX(464); rankName.setLayoutY(228);

        Rectangle track = new Rectangle(TRACK_W, 16);
        track.setX(464); track.setY(272);
        track.setArcWidth(12); track.setArcHeight(12);
        track.setFill(Color.web("#d8c89f"));
        track.setStroke(Color.web("#6b5636"));
        track.setStrokeWidth(1);

        progressFill.setId("profile-progress-fill");
        progressFill.setX(465); progressFill.setY(273);
        progressFill.setArcWidth(10); progressFill.setArcHeight(10);
        progressFill.setWidth(0);
        progressFill.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#b5372f")), new Stop(1, RED)));

        progressText.setId("profile-progress-text");
        progressText.setFont(Fx.ui(FontWeight.BOLD, 14));
        progressText.setTextFill(INK);
        progressText.setLayoutX(464); progressText.setLayoutY(300);

        nextRankText.setId("profile-next-rank");
        nextRankText.setFont(Fx.ui(FontWeight.BOLD, 14));
        nextRankText.setTextFill(INK_SOFT);
        nextRankText.setLayoutX(464); nextRankText.setLayoutY(330);

        sheet.getChildren().addAll(inner1, inner2, frame, upload, follow, avatarStatus,
                nameTag, nameCount, nameField, saveNameBtn, nameStatus, rule,
                levelTag, levelLabel, badgePlate, rankGlow, emblem, rankName, track, progressFill, progressText, nextRankText);
        root.getChildren().addAll(title, done, x, sheet);
        updateNameCount();
        track(Motion.enterPanel(sheet, 16, 0.985, 320, 20));
        track(Motion.slideFadeIn(title, -12, 0, 260, 20));
        track(Motion.slideFadeIn(done, 10, 0, 260, 90));
        track(Motion.slideFadeIn(emblem, 0, 8, 260, 130));
        track(Motion.slideFadeIn(levelTag, -8, 0, 240, 130));
        track(Motion.slideFadeIn(levelLabel, -8, 0, 260, 160));
        track(Motion.slideFadeIn(rankName, -8, 0, 260, 190));
        track(Motion.slideFadeIn(progressText, 0, 6, 260, 230));
        track(Motion.slideFadeIn(nextRankText, 0, 6, 260, 260));
    }

    // ---------------------------------------------------------------- data
    private void loadRank() {
        final int pid = Session.pid;
        App.BG.execute(() -> {
            CareerSnapshot loaded;
            try { loaded = CareerService.buildDashboard(pid); }
            catch (Exception e) { loaded = null; }
            final CareerSnapshot result = loaded;
            Platform.runLater(() -> {
                if (closed) return;
                if (result != null) applySnapshot(result);
                else showLoadError();
            });
        });
    }

    private void applySnapshot(CareerSnapshot s) {
        Rank r = s.rank == null ? Rank.ROOKIE : s.rank;
        currentRank = r;
        // A portrait from a rank that was never reached falls back to the rank portrait.
        Rank chosenRank = rankOfDefault(chosenAvatar[0]);
        if (chosenRank != null && chosenRank.ordinal() > r.ordinal()) chosenAvatar[0] = "";
        levelLabel.setText("LEVEL " + (r.ordinal() + 1) + " / " + Rank.values().length);
        rankName.setText(r.displayName);
        if (Fx.exists(r.iconAsset)) emblem.setImage(Fx.img(r.iconAsset));
        progressText.setText(s.completedCases + " / " + s.totalCases + " CASES CLOSED");
        if (s.nextRank == null) {
            nextRankText.setText("HIGHEST CAREER RANK REACHED");
        } else {
            nextRankText.setText(s.casesToNextRank + (s.casesToNextRank == 1 ? " MORE CASE TO REACH " : " MORE CASES TO REACH ")
                    + s.nextRank.displayName);
        }
        double p = Math.max(0, Math.min(1, s.careerProgress));
        if (progressAnim != null) {
            progressAnim.stop();
            anims.remove(progressAnim);
        }
        progressAnim = Motion.widthTo(progressFill, (TRACK_W - 2) * p, 620, 110);
        track(progressAnim);

        // Reward beat when the rank record arrives: emblem pops in, a golden halo flashes, text settles.
        track(Motion.popIn(emblem, 400, 0.80, 40));
        if (rankGlow != null) {
            rankGlow.setOpacity(0);
            rankGlow.setScaleX(0.75);
            rankGlow.setScaleY(0.75);
            Timeline glow = new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(rankGlow.opacityProperty(), 0),
                            new KeyValue(rankGlow.scaleXProperty(), 0.75),
                            new KeyValue(rankGlow.scaleYProperty(), 0.75)),
                    new KeyFrame(Duration.millis(170),
                            new KeyValue(rankGlow.opacityProperty(), 0.90, Interpolator.EASE_OUT),
                            new KeyValue(rankGlow.scaleXProperty(), 1.04, Interpolator.EASE_OUT),
                            new KeyValue(rankGlow.scaleYProperty(), 1.04, Interpolator.EASE_OUT)),
                    new KeyFrame(Duration.millis(680),
                            new KeyValue(rankGlow.opacityProperty(), 0, Interpolator.EASE_IN),
                            new KeyValue(rankGlow.scaleXProperty(), 1.38, Interpolator.EASE_OUT),
                            new KeyValue(rankGlow.scaleYProperty(), 1.38, Interpolator.EASE_OUT)));
            track(glow);
            glow.play();
        }
        track(Motion.pulse(levelLabel, 1.05, 360));
        refreshAvatarUi();

        // Cinematic promotion beat: only when this profile already showed a lower rank before.
        Rank seenBefore = lastSeenRank;
        lastSeenRank = r;
        if (!closed && seenBefore != null && r.ordinal() > seenBefore.ordinal()) {
            playRankUp(seenBefore, r);
        }
    }

    /** Cinematic rank-up: darken the file, reveal the new badge in gold light, then the new rank title. */
    private void playRankUp(Rank from, Rank to) {
        removeRankUpOverlay();
        Pane overlay = new Pane();
        overlay.setPrefSize(PANEL_W, PANEL_H);
        overlay.setMinSize(PANEL_W, PANEL_H);
        overlay.setMaxSize(PANEL_W, PANEL_H);
        overlay.setMouseTransparent(true);
        overlay.setOpacity(0);

        Rectangle dim = new Rectangle(PANEL_W, PANEL_H, Color.rgb(6, 4, 2, 0.90));
        dim.setArcWidth(20);
        dim.setArcHeight(20);

        double cx = PANEL_W / 2.0, badgeCy = 228;
        Circle halo = new Circle(cx, badgeCy, 170);
        halo.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 232, 164, 0.72)),
                new Stop(0.42, Color.rgb(232, 196, 110, 0.28)),
                new Stop(1, Color.rgb(201, 162, 74, 0))));
        halo.setOpacity(0);

        Pane badgeWrap = new Pane();
        ImageView badge = new ImageView();
        if (Fx.exists(to.iconAsset)) badge.setImage(Fx.img(to.iconAsset));
        badge.setFitWidth(154);
        badge.setFitHeight(154);
        badge.setPreserveRatio(true);
        badge.setSmooth(true);
        badge.setLayoutX(cx - 77);
        badge.setLayoutY(badgeCy - 77);
        badgeWrap.getChildren().add(badge);
        badgeWrap.setOpacity(0);

        Label kicker = new Label("RANK PROMOTION");
        kicker.setFont(Fx.ui(FontWeight.BOLD, 14));
        kicker.setTextFill(ArchiveTheme.BRASS_LIGHT);
        kicker.setPrefWidth(PANEL_W);
        kicker.setAlignment(Pos.CENTER);
        kicker.setLayoutY(338);

        Label title = new Label(to.displayName);
        title.setFont(Fx.ui(FontWeight.BOLD, 44));
        title.setTextFill(ArchiveTheme.PAPER_LIGHT);
        title.setPrefWidth(PANEL_W);
        title.setAlignment(Pos.CENTER);
        title.setLayoutY(358);
        title.setEffect(new DropShadow(14, Color.rgb(232, 196, 110, 0.45)));

        Label message = new Label("Promoted from " + from.displayName + " to " + to.displayName + ".");
        message.setFont(Fx.ui(FontWeight.BOLD, 19));
        message.setTextFill(Color.web("#d8c89a"));
        message.setPrefWidth(PANEL_W);
        message.setAlignment(Pos.CENTER);
        message.setLayoutY(420);

        Label note = new Label(to.description);
        note.setFont(Fx.ui(15));
        note.setTextFill(Color.web("#a89a76"));
        note.setWrapText(true);
        note.setPrefWidth(700);
        note.setAlignment(Pos.CENTER);
        note.setLayoutX((PANEL_W - 700) / 2.0);
        note.setLayoutY(454);
        note.setStyle("-fx-text-alignment: center;");

        Rectangle rule = new Rectangle(cx - 150, 410, 300, 2);
        rule.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(201, 162, 74, 0)),
                new Stop(0.5, ArchiveTheme.BRASS),
                new Stop(1, Color.rgb(201, 162, 74, 0))));

        overlay.getChildren().addAll(dim, halo, badgeWrap, kicker, title, rule, message, note);
        root.getChildren().add(overlay);
        rankUpOverlay = overlay;

        for (Label l : new Label[]{kicker, title, message, note}) {
            l.setOpacity(0);
            l.setTranslateY(10);
        }
        badgeWrap.setScaleX(0.72);
        badgeWrap.setScaleY(0.72);
        halo.setScaleX(0.7);
        halo.setScaleY(0.7);

        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(overlay.opacityProperty(), 0),
                        new KeyValue(badgeWrap.opacityProperty(), 0),
                        new KeyValue(badgeWrap.scaleXProperty(), 0.72),
                        new KeyValue(badgeWrap.scaleYProperty(), 0.72),
                        new KeyValue(halo.opacityProperty(), 0),
                        new KeyValue(halo.scaleXProperty(), 0.70),
                        new KeyValue(halo.scaleYProperty(), 0.70),
                        new KeyValue(kicker.opacityProperty(), 0),
                        new KeyValue(kicker.translateYProperty(), 10),
                        new KeyValue(title.opacityProperty(), 0),
                        new KeyValue(title.translateYProperty(), 10),
                        new KeyValue(rule.opacityProperty(), 0),
                        new KeyValue(message.opacityProperty(), 0),
                        new KeyValue(message.translateYProperty(), 10),
                        new KeyValue(note.opacityProperty(), 0),
                        new KeyValue(note.translateYProperty(), 10)),
                new KeyFrame(Duration.millis(240),
                        new KeyValue(overlay.opacityProperty(), 1, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(480),
                        new KeyValue(badgeWrap.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(badgeWrap.scaleXProperty(), 1.04, Interpolator.EASE_OUT),
                        new KeyValue(badgeWrap.scaleYProperty(), 1.04, Interpolator.EASE_OUT),
                        new KeyValue(halo.opacityProperty(), 0.95, Interpolator.EASE_OUT),
                        new KeyValue(halo.scaleXProperty(), 1.06, Interpolator.EASE_OUT),
                        new KeyValue(halo.scaleYProperty(), 1.06, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(640),
                        new KeyValue(badgeWrap.scaleXProperty(), 1.0, Interpolator.EASE_BOTH),
                        new KeyValue(badgeWrap.scaleYProperty(), 1.0, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(800),
                        new KeyValue(kicker.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(kicker.translateYProperty(), 0, Interpolator.EASE_OUT),
                        new KeyValue(title.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(title.translateYProperty(), 0, Interpolator.EASE_OUT),
                        new KeyValue(rule.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(halo.opacityProperty(), 0.68, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(1120),
                        new KeyValue(message.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(message.translateYProperty(), 0, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(1400),
                        new KeyValue(note.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(note.translateYProperty(), 0, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(480), e -> App.sfx("ding")),
                new KeyFrame(Duration.millis(2900),
                        new KeyValue(overlay.opacityProperty(), 1)),
                new KeyFrame(Duration.millis(3360),
                        new KeyValue(overlay.opacityProperty(), 0, Interpolator.EASE_IN)));
        t.setOnFinished(e -> {
            root.getChildren().remove(overlay);
            if (rankUpOverlay == overlay) rankUpOverlay = null;
            if (rankUpTimeline == t) rankUpTimeline = null;
        });
        rankUpTimeline = t;
        anims.add(t);
        t.play();
    }

    private void removeRankUpOverlay() {
        if (rankUpTimeline != null) {
            rankUpTimeline.stop();
            anims.remove(rankUpTimeline);
            rankUpTimeline = null;
        }
        if (rankUpOverlay != null) {
            root.getChildren().remove(rankUpOverlay);
            rankUpOverlay = null;
        }
    }

    private void showLoadError() {
        levelLabel.setText("LEVEL — / " + Rank.values().length);
        rankName.setText("RECORD UNAVAILABLE");
        progressText.setText("CAREER RECORD COULD NOT BE READ RIGHT NOW");
        nextRankText.setText("Your saved progress is safe.");
        progressFill.setWidth(0);
    }

    // ---------------------------------------------------------------- name
    private void updateNameCount() {
        int len = nameField.getText() == null ? 0 : nameField.getText().length();
        nameCount.setText(len + " / " + NameScreen.MAX_LENGTH);
    }

    private void setNameStatus(String msg, boolean error) {
        nameStatus.setText(msg == null ? "" : msg);
        nameStatus.setTextFill(error ? ERR : Color.web("#2f5a1f"));
    }

    private void saveName() {
        String raw = nameField.getText() == null ? "" : nameField.getText().trim();
        String nameMsg = ProfileRules.validateName(raw);
        if (nameMsg != null) {
            App.sfx("error");
            setNameStatus(nameMsg, true);
            track(Motion.shakeX(nameField, 5, 240));
            return;
        }
        String n = ProfileRules.cleanName(raw);
        if (!n.equals(nameField.getText())) nameField.setText(n);
        if (n.equals(Session.name)) {
            setNameStatus("Name is unchanged.", false);
            return;
        }
        setNameStatus("Name ready — click DONE to save.", false);
    }

    // ---------------------------------------------------------------- avatar
    /** Rank a default portrait belongs to, or null when the value is not a rank portrait. */
    private static Rank rankOfDefault(String asset) {
        return PlayerAvatar.rankOfDefault(asset);
    }

    /** A rank portrait can only be picked after that rank has been reached. */
    private boolean portraitUnlocked(int index) {
        Rank r = rankOfDefault(PlayerAvatar.DEFAULTS[index][0]);
        return r == null || r.ordinal() <= currentRank.ordinal();
    }

    private void selectAvatar(String value) {
        String v = value == null ? "" : value;
        Rank wanted = rankOfDefault(v);
        if (wanted != null && wanted.ordinal() > currentRank.ordinal()) {
            App.sfx("error");
            setAvatarStatus("Reach " + wanted.displayName + " to use this portrait.", true);
            int idx = defaultAvatarIndex(v);
            if (idx >= 0) track(Motion.shakeX(thumbs[idx], 5, 260));
            return;
        }
        String old = chosenAvatar[0];
        setAvatarStatus("", false);
        if (v.equals(old)) {
            refreshAvatarUi();
            animateAvatarSelection(v);
            return;
        }
        chosenAvatar[0] = v;
        String saved = Session.avatar == null ? "" : Session.avatar;
        if (!v.equals(saved)) setAvatarStatus("Portrait selected — click DONE to save.", false);
        refreshAvatarUi();
        animateAvatarSelection(v);
    }

    private int defaultAvatarIndex(String value) {
        if (value == null) return -1;
        for (int i = 0; i < PlayerAvatar.DEFAULTS.length; i++) {
            if (value.equals(PlayerAvatar.DEFAULTS[i][0])) return i;
        }
        return -1;
    }

    private void animateAvatarSelection(String value) {
        track(Motion.pulse(portrait, 1.035, 260));
        int idx = defaultAvatarIndex(value);
        if (idx >= 0) track(Motion.pulse(thumbs[idx], 1.10, 230));
        else if (value != null && !value.isEmpty() && value.equals(PlayerAvatar.latestUpload())) {
            track(Motion.pulse(uploadSlot, 1.10, 230));
        }
    }

    private void refreshAvatarUi() {
        String chosen = chosenAvatar[0];
        String effective = PlayerAvatar.effective(chosen, currentRank);
        Image img = PlayerAvatar.resolve(chosen, currentRank);
        portrait.setSmooth(true);
        portrait.setImage(img);
        for (int i = 0; i < thumbs.length; i++) {
            boolean locked = !portraitUnlocked(i);
            boolean on = !locked && PlayerAvatar.DEFAULTS[i][0].equals(effective);
            thumbs[i].setStyle(on
                    ? "-fx-background-color: transparent; " +
                      "-fx-effect: dropshadow(gaussian, rgba(142,27,27,0.85), 10, 0.45, 0, 0);"
                    : "-fx-background-color: transparent;");
            thumbs[i].setOpacity(locked ? 0.5 : 1);
            if (locked) Cursors.arrow(thumbs[i]); else Cursors.hand(thumbs[i]);
            if (thumbTips[i] != null) {
                Rank r = rankOfDefault(PlayerAvatar.DEFAULTS[i][0]);
                thumbTips[i].setText(locked
                        ? "Locked — reach " + (r == null ? "a higher rank" : r.displayName)
                        : "Default portrait — " + PlayerAvatar.DEFAULTS[i][1]);
            }
            ImageView art = thumbArt[i];
            if (art != null) {
                if (locked) {
                    javafx.scene.effect.ColorAdjust grey = new javafx.scene.effect.ColorAdjust();
                    grey.setSaturation(-1);
                    grey.setBrightness(-0.18);
                    art.setEffect(grey);
                } else {
                    art.setEffect(null);
                }
            }
        }
        String latest = PlayerAvatar.latestUpload();
        Image uploadImg = latest == null ? null : PlayerAvatar.resolve(latest, currentRank);
        boolean hasUpload = uploadImg != null;
        uploadArt.setImage(uploadImg);
        uploadPlus.setVisible(!hasUpload);
        uploadHint.setVisible(!hasUpload);
        boolean uploadOn = hasUpload && latest.equals(effective);
        uploadSlot.setStyle(uploadOn
                ? "-fx-background-color: #fff6d8; -fx-border-color: #8e1b1b; -fx-border-width: 3; " +
                  "-fx-background-radius: 6; -fx-border-radius: 6; " +
                  "-fx-effect: dropshadow(gaussian, rgba(142,27,27,0.55), 8, 0.3, 0, 0);"
                : "-fx-background-color: #19120c; -fx-border-color: #8a6a2f; -fx-border-width: 2; " +
                  "-fx-background-radius: 6; -fx-border-radius: 6;");
        uploadSlot.setOpacity(1);
    }

    private void setAvatarStatus(String msg, boolean error) {
        avatarStatus.setText(msg == null ? "" : msg);
        avatarStatus.setTextFill(error ? ERR : INK_SOFT);
        if (error && msg != null && !msg.isEmpty()) track(Motion.shakeX(avatarStatus, 3, 220));
    }

    private void uploadImage() {
        if (cropOverlay != null) return;
        AvatarCropper.choose(this::openCropper, msg -> {
            App.sfx("error");
            setAvatarStatus(msg, true);
        });
    }

    /** Shows the square crop dialog for a freshly read local image. */
    void openCropper(PlayerAvatar.Upload upload) {
        if (upload == null) return;
        removeCropOverlay();
        cropOverlay = AvatarCropper.create(upload, PANEL_W, PANEL_H, this::removeCropOverlay, stored -> {
            if (closed || cropOverlay == null) {
                PlayerAvatar.deleteCustom(stored);
                return;
            }
            removeCropOverlay();
            pendingCustom.add(stored);
            selectAvatar(stored);
            setAvatarStatus("Photo ready — click DONE to save.", false);
        });
        root.getChildren().add(cropOverlay);
    }

    private void removeCropOverlay() {
        if (cropOverlay == null) return;
        root.getChildren().remove(cropOverlay);
        cropOverlay = null;
    }

    // ---------------------------------------------------------------- widgets
    /** Dark archive-style button used in the panel header. */
    private static Button headerButton(String text, Runnable action) {
        Button b = new Button(text);
        b.setFocusTraversable(false);
        Cursors.handButton(b);
        String base = "-fx-background-color: #241810; -fx-text-fill: #f1e8cc; -fx-font-family: 'Palatino Linotype'; " +
                "-fx-font-weight: bold; -fx-font-size: 16px; -fx-border-width: 2; " +
                "-fx-border-color: #c9a24a #3a2618 #3a2618 #8a6a2f; -fx-background-radius: 6; -fx-border-radius: 6;";
        String hover = "-fx-background-color: #33231a; -fx-text-fill: #fff6d8; -fx-font-family: 'Palatino Linotype'; " +
                "-fx-font-weight: bold; -fx-font-size: 16px; -fx-border-width: 2; " +
                "-fx-border-color: #e8cf8a #3a2618 #3a2618 #e8cf8a; -fx-background-radius: 6; -fx-border-radius: 6;";
        b.setStyle(base);
        b.setOnMouseEntered(e -> { b.setStyle(hover); Motion.scaleTo(b, 1.035, 130); });
        b.setOnMouseExited(e -> { b.setStyle(base); Motion.scaleTo(b, 1.0, 180); });
        b.setOnAction(e -> { App.sfx("click"); action.run(); });
        return b;
    }

    private static Label mono(String text, double size, Color color, boolean bold) {
        Label l = new Label(text);
        l.setFont(Fx.ui(bold ? FontWeight.BOLD : FontWeight.NORMAL, size));
        l.setTextFill(color);
        return l;
    }
}
