package game.ui;

import game.db.SaveStore;
import game.engine.ProfileRules;
import game.engine.career.Rank;
import javafx.animation.Animation;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.List;

/**
 * Shown once, on the very first start: the bureau intake card. The player types the name of the
 * detective and picks a default portrait or uploads a local photo (cropped square). Both are saved
 * in the 'profile' table; a custom image can also be changed later from the profile card.
 */
public final class NameScreen extends Screen {
    public static final int MAX_LENGTH = ProfileRules.MAX_NAME_LENGTH;

    private static final Color INK = Color.web("#1d1a14");
    private static final Color INK_SOFT = Color.web("#4a3a27");
    private static final Color INK_MUTED = Color.web("#776447");
    private static final Color STAMP = Color.web("#7a1f24");

    private final TextField field = new TextField();
    private final CheckBox ageConfirm = new CheckBox();
    private final Label error = new Label("");
    private final Label ageError = new Label("");
    private final Label count = new Label("0 / " + MAX_LENGTH);
    private final ImageView preview = new ImageView();
    private final Label avatarStatus = new Label("");
    private final Pane[] thumbs = new Pane[PlayerAvatar.DEFAULTS.length];
    private final ImageView[] thumbArt = new ImageView[PlayerAvatar.DEFAULTS.length];
    private final String[] chosenAvatar;
    private final Runnable done;
    private final boolean existingProfile;
    private final List<Animation> anims = new ArrayList<>();
    private ParticleSystem dust;
    private FilmGrain grain;
    private Pane cropOverlay;

    public NameScreen(Runnable done) {
        this.done = done;
        this.existingProfile = Session.name != null && !Session.name.isBlank();
        this.chosenAvatar = new String[]{Session.avatar == null ? "" : Session.avatar};
        // First run is always a Rookie: a portrait from a higher rank cannot be used yet.
        Rank savedRank = PlayerAvatar.rankOfDefault(this.chosenAvatar[0]);
        if (!existingProfile && savedRank != null && savedRank.ordinal() > Rank.ROOKIE.ordinal()) {
            this.chosenAvatar[0] = "";
        }

        ImageView bg = new ImageView(Fx.bg("img/detective_office.jpg"));
        bg.setFitWidth(App.W);
        bg.setFitHeight(App.H);
        Rectangle shade = new Rectangle(App.W, App.H, Color.rgb(4, 6, 14, 0.88));
        Rectangle vignette = new Rectangle(App.W, App.H);
        vignette.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.72, true, CycleMethod.NO_CYCLE,
                new Stop(0.35, Color.rgb(0, 0, 0, 0)), new Stop(1, Color.rgb(0, 0, 0, 0.72))));

        Pane card = new Pane();
        card.setId("name-card");
        card.setPrefSize(1000, 600);
        card.setMinSize(1000, 600);
        card.setMaxSize(1000, 600);
        card.setLayoutX((App.W - 1000) / 2.0);
        card.setLayoutY((App.H - 600) / 2.0);
        card.setStyle("-fx-background-color: linear-gradient(to bottom, #f8f1dd, #f1e8cc 55%, #e7d9b4); " +
                "-fx-border-color: #3b2f1f; -fx-border-width: 2; -fx-background-radius: 12; -fx-border-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 20, 0.25, 5, 8);");

        // Double ruled frame, matching the dialogue box and the profile card.
        Rectangle frame1 = new Rectangle(980, 580);
        frame1.setX(10); frame1.setY(10);
        frame1.setArcWidth(22); frame1.setArcHeight(22);
        frame1.setFill(null); frame1.setStroke(Color.web("#b7a679")); frame1.setStrokeWidth(1); frame1.setMouseTransparent(true);
        Rectangle frame2 = new Rectangle(974, 574);
        frame2.setX(13); frame2.setY(13);
        frame2.setArcWidth(17); frame2.setArcHeight(17);
        frame2.setFill(null); frame2.setStroke(Color.web("#d6c8a2")); frame2.setStrokeWidth(1); frame2.setMouseTransparent(true);

        Label formTag = mono("BUREAU PERSONNEL FILE", 12, STAMP, true);
        formTag.setLayoutX(42); formTag.setLayoutY(26);
        Rectangle topRule = new Rectangle(914, 1, Color.rgb(74, 58, 39, 0.42));
        topRule.setX(42); topRule.setY(50);

        Label title = new Label("WELCOME, DETECTIVE");
        title.setFont(Fx.ui(FontWeight.BOLD, 40));
        title.setTextFill(INK);
        title.setLayoutX(42); title.setLayoutY(62);

        Label intro = new Label(existingProfile
                ? "Confirm you are 13 or older to continue. You can also update your name or portrait before entering the office."
                : "Register your name, confirm you are 13 or older and choose a portrait for your office ID. You can change both later.");
        intro.setFont(Fx.ui(15));
        intro.setTextFill(INK_SOFT);
        intro.setLayoutX(42); intro.setLayoutY(120);
        intro.setMaxWidth(914);

        // ---- left column: portrait preview, rank portraits, upload
        Label portraitTag = mono("PORTRAIT", 12, INK_MUTED, true);
        portraitTag.setLayoutX(42); portraitTag.setLayoutY(166);

        Pane frame = new Pane();
        frame.setLayoutX(42); frame.setLayoutY(190);
        frame.setPrefSize(210, 210); frame.setMinSize(210, 210); frame.setMaxSize(210, 210);
        preview.setId("name-avatar-preview");
        preview.setFitWidth(210); preview.setFitHeight(210);
        preview.setPreserveRatio(true); preview.setSmooth(true);
        preview.setLayoutX(0); preview.setLayoutY(0);
        frame.getChildren().add(preview);

        Label pick = mono("CHOOSE A PORTRAIT", 12, STAMP, true);
        pick.setLayoutX(42); pick.setLayoutY(420);
        for (int i = 0; i < thumbs.length; i++) {
            final int idx = i;
            String asset = PlayerAvatar.DEFAULTS[i][0];
            Pane t = new Pane();
            t.setId("name-avatar-option-" + i);
            t.setLayoutX(42 + i * 78);
            t.setLayoutY(442);
            t.setPrefSize(72, 72); t.setMinSize(72, 72); t.setMaxSize(72, 72);
            ImageView iv = new ImageView(Fx.exists(asset) ? Fx.img(asset) : null);
            iv.setFitWidth(60); iv.setFitHeight(60);
            iv.setPreserveRatio(true); iv.setSmooth(true);
            iv.setLayoutX(6); iv.setLayoutY(6);
            iv.setMouseTransparent(true);
            thumbArt[i] = iv;
            t.getChildren().add(iv);
            Cursors.hand(t);
            Rank thumbRank = PlayerAvatar.rankOfDefault(asset);
            Tooltip.install(t, new Tooltip(thumbRank != null && thumbRank.ordinal() > Rank.ROOKIE.ordinal()
                    ? "Locked — reach " + thumbRank.displayName
                    : "Default portrait — " + PlayerAvatar.DEFAULTS[i][1]));
            t.setOnMouseClicked(e -> { App.sfx("click"); selectAvatar(PlayerAvatar.DEFAULTS[idx][0]); });
            t.setOnMouseEntered(e -> Motion.glide(t, 0, -2, 120));
            t.setOnMouseExited(e -> Motion.glide(t, 0, 0, 170));
            Motion.interactive(t, 1.045, 0.97, 120, 170);
            thumbs[i] = t;
            card.getChildren().add(t);
        }

        Button upload = Fx.compactButton("UPLOAD PHOTO", 13, this::uploadImage);
        upload.setId("name-upload");
        upload.setLayoutX(42); upload.setLayoutY(530);
        upload.setPrefSize(160, 34);
        Motion.tactile(upload);
        Motion.interactive(upload, 1.03, 0.97, 120, 170);
        card.getChildren().add(upload);
        avatarStatus.setId("name-avatar-status");
        avatarStatus.setFont(Fx.ui(FontWeight.BOLD, 13));
        avatarStatus.setTextFill(INK_SOFT);
        avatarStatus.setLayoutX(214); avatarStatus.setLayoutY(534);
        avatarStatus.setPrefWidth(208); avatarStatus.setMaxWidth(208);
        avatarStatus.setWrapText(true);

        Rectangle divider = new Rectangle(1, 420, Color.rgb(74, 58, 39, 0.35));
        divider.setX(430); divider.setY(164);

        // ---- right column: name + age confirmation + start
        Label nameTag = mono("DETECTIVE NAME", 13, INK_MUTED, true);
        nameTag.setLayoutX(466); nameTag.setLayoutY(166);

        field.setId("name-field");
        field.setPromptText("Type your detective name");
        field.setLayoutX(466); field.setLayoutY(190);
        field.setPrefSize(400, 54);
        field.setStyle("-fx-font-family: 'Palatino Linotype'; -fx-font-weight: bold; -fx-font-size: 24px; " +
                "-fx-background-color: #fff6d8; -fx-border-color: #3b2f1f; -fx-border-width: 2; " +
                "-fx-background-radius: 6; -fx-border-radius: 6; " +
                "-fx-text-fill: #1d1a14; -fx-prompt-text-fill: #9a8f72; -fx-padding: 8 12 8 12;");
        if (existingProfile) field.setText(Session.name.trim());
        field.textProperty().addListener((o, a, b) -> {
            if (b != null && b.length() > MAX_LENGTH) {
                field.setText(b.substring(0, MAX_LENGTH));
                return;
            }
            updateCount();
            if (b == null || b.trim().isEmpty()) error.setText("");
            else {
                String msg = ProfileRules.validateName(b);
                error.setText(msg == null ? "" : msg);
            }
        });
        field.setOnAction(e -> confirm());

        count.setId("name-count");
        count.setFont(Fx.ui(FontWeight.BOLD, 14));
        count.setTextFill(INK_MUTED);
        count.setLayoutX(884); count.setLayoutY(210);
        count.setPrefWidth(74);
        count.setAlignment(Pos.CENTER_RIGHT);

        error.setId("name-error");
        error.setFont(Fx.ui(FontWeight.BOLD, 14));
        error.setTextFill(Color.web("#a02020"));
        error.setLayoutX(466); error.setLayoutY(250);

        Label warning = new Label(ProfileRules.CONTENT_WARNING);
        warning.setId("name-content-warning");
        warning.setFont(Fx.ui(FontWeight.BOLD, 13));
        warning.setTextFill(Color.web("#7a1f24"));
        warning.setWrapText(true);
        warning.setPrefWidth(492); warning.setMaxWidth(492);
        warning.setLayoutX(466); warning.setLayoutY(286);
        warning.setStyle("-fx-background-color: rgba(122,31,36,0.08); -fx-border-color: rgba(122,31,36,0.45); " +
                "-fx-border-width: 1; -fx-background-radius: 4; -fx-border-radius: 4; -fx-padding: 6 8 6 8;");

        ageConfirm.setId("name-age-confirm");
        ageConfirm.setText(ProfileRules.AGE_CONFIRMATION_TEXT);
        ageConfirm.setLayoutX(466); ageConfirm.setLayoutY(348);
        ageConfirm.setStyle("-fx-font-family: 'Palatino Linotype'; -fx-font-weight: bold; -fx-font-size: 15px; " +
                "-fx-text-fill: #1d1a14; -fx-mark-color: #7a1f24;");
        ageConfirm.selectedProperty().addListener((o, a, b) -> ageError.setText(""));

        ageError.setId("name-age-error");
        ageError.setFont(Fx.ui(FontWeight.BOLD, 13));
        ageError.setTextFill(Color.web("#a02020"));
        ageError.setLayoutX(466); ageError.setLayoutY(380);
        ageError.setMaxWidth(492);
        ageError.setWrapText(true);

        Button start = Fx.button(existingProfile ? "CONFIRM & CONTINUE" : "START INVESTIGATION", this::confirm);
        start.setId("name-start");
        start.getStyleClass().add("btn-red");
        start.setStyle("-fx-font-size: 22px; -fx-padding: 12 24 12 24;");
        start.setLayoutX(466); start.setLayoutY(446);
        start.setPrefSize(400, 54);
        Motion.tactile(start);
        Motion.interactive(start, 1.025, 0.97, 120, 170);

        card.getChildren().addAll(frame1, frame2, formTag, topRule, title, intro,
                portraitTag, frame, pick, avatarStatus, divider,
                nameTag, field, count, error, warning, ageConfirm, ageError, start);
        dust = new ParticleSystem(App.W, App.H, 0x11A3EL);
        dust.addDust(18, 0, 0, App.W, App.H, 0.78);
        dust.setOpacity(0.32);
        dust.start();
        grain = FilmGrain.screen(App.W, App.H, 0.36);
        grain.start();
        getChildren().addAll(bg, shade, vignette, dust, card, grain);
        refreshAvatarUi();
        updateCount();

        track(Motion.enterPanel(card, 18, 0.985, 380, 20));
        track(Motion.popIn(frame, 360, 0.96, 160));
        for (Timeline t : Motion.staggerLift(List.of(thumbs), 8, 260, 35, 180)) {
            track(t);
            t.play();
        }
        track(Motion.slideFadeIn(start, 0, 8, 300, 220));

        Platform.runLater(existingProfile ? ageConfirm::requestFocus : field::requestFocus);
    }

    private void track(Animation a) {
        if (a != null) anims.add(a);
    }

    private int defaultAvatarIndex(String value) {
        if (value == null) return -1;
        for (int i = 0; i < PlayerAvatar.DEFAULTS.length; i++) {
            if (value.equals(PlayerAvatar.DEFAULTS[i][0])) return i;
        }
        return -1;
    }

    private void animateAvatarSelection(String value) {
        int idx = defaultAvatarIndex(value);
        if (idx >= 0) track(Motion.pulse(thumbs[idx], 1.10, 230));
        track(Motion.pulse(preview, 1.035, 260));
    }

    private void selectAvatar(String value) {
        String v = value == null ? "" : value;
        Rank wanted = PlayerAvatar.rankOfDefault(v);
        if (wanted != null && wanted.ordinal() > Rank.ROOKIE.ordinal()) {
            App.sfx("error");
            setAvatarStatus("Reach " + wanted.displayName + " to use this portrait.", true);
            int idx = defaultAvatarIndex(v);
            if (idx >= 0) track(Motion.shakeX(thumbs[idx], 5, 260));
            return;
        }
        String old = chosenAvatar[0];
        if (v.equals(old)) {
            refreshAvatarUi();
            animateAvatarSelection(v);
            return;
        }
        chosenAvatar[0] = v;
        if (PlayerAvatar.isCustom(old) && !old.equals(v)) PlayerAvatar.deleteCustom(old);
        refreshAvatarUi();
        animateAvatarSelection(v);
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
        cropOverlay = AvatarCropper.create(upload, App.W, App.H, this::removeCropOverlay, stored -> {
            removeCropOverlay();
            selectAvatar(stored);
        });
        getChildren().add(cropOverlay);
    }

    private void removeCropOverlay() {
        if (cropOverlay == null) return;
        getChildren().remove(cropOverlay);
        cropOverlay = null;
    }

    private void setAvatarStatus(String msg, boolean error) {
        avatarStatus.setText(msg == null ? "" : msg);
        avatarStatus.setTextFill(error ? Color.web("#a02020") : INK_SOFT);
        if (error && msg != null && !msg.isEmpty()) track(Motion.shakeX(avatarStatus, 3, 220));
    }

    private void refreshAvatarUi() {
        String effective = PlayerAvatar.effective(chosenAvatar[0], Rank.ROOKIE);
        preview.setSmooth(true);
        preview.setImage(PlayerAvatar.resolve(chosenAvatar[0], Rank.ROOKIE));
        for (int i = 0; i < thumbs.length; i++) {
            Rank r = PlayerAvatar.rankOfDefault(PlayerAvatar.DEFAULTS[i][0]);
            boolean locked = r != null && r.ordinal() > Rank.ROOKIE.ordinal();
            boolean on = !locked && PlayerAvatar.DEFAULTS[i][0].equals(effective);
            thumbs[i].setStyle(on
                    ? "-fx-background-color: transparent; " +
                      "-fx-effect: dropshadow(gaussian, rgba(142,27,27,0.85), 10, 0.45, 0, 0);"
                    : "-fx-background-color: transparent;");
            thumbs[i].setOpacity(locked ? 0.5 : 1);
            if (locked) Cursors.arrow(thumbs[i]); else Cursors.hand(thumbs[i]);
            if (thumbArt[i] != null) {
                if (locked) {
                    javafx.scene.effect.ColorAdjust grey = new javafx.scene.effect.ColorAdjust();
                    grey.setSaturation(-1);
                    grey.setBrightness(-0.18);
                    thumbArt[i].setEffect(grey);
                } else {
                    thumbArt[i].setEffect(null);
                }
            }
        }
        avatarStatus.setText(PlayerAvatar.describe(chosenAvatar[0], Rank.ROOKIE));
        avatarStatus.setTextFill(INK_SOFT);
    }

    private void updateCount() {
        int len = field.getText() == null ? 0 : field.getText().length();
        count.setText(len + " / " + MAX_LENGTH);
    }

    private void confirm() {
        if (cropOverlay != null) return;
        String rawName = field.getText() == null ? "" : field.getText().trim();
        String nameMsg = ProfileRules.validateName(rawName);
        if (nameMsg != null) {
            App.sfx("error");
            error.setText(nameMsg);
            track(Motion.shakeX(field, 6, 250));
            field.requestFocus();
            return;
        }
        String ageMsg = ProfileRules.validateAgeConfirmation(ageConfirm.isSelected());
        if (ageMsg != null) {
            App.sfx("error");
            ageError.setText(ageMsg);
            track(Motion.shakeX(ageConfirm, 5, 240));
            ageConfirm.requestFocus();
            return;
        }
        String n = ProfileRules.cleanName(rawName);
        if (!n.equals(field.getText())) field.setText(n);
        error.setText("");
        ageError.setText("");
        Session.name = n;
        Session.avatar = chosenAvatar[0] == null ? "" : chosenAvatar[0];
        Session.ageConfirmed = true;
        final int pid = Session.pid;
        final String savedName = n;
        final String savedAvatar = Session.avatar;
        App.BG.execute(() -> {
            SaveStore.setName(pid, savedName);
            SaveStore.setAvatar(pid, savedAvatar);
            SaveStore.setAgeConfirmed(pid, true);
        });
        done.run();
    }

    private static Label mono(String text, double size, Color color, boolean bold) {
        Label l = new Label(text);
        l.setFont(Fx.ui(bold ? FontWeight.BOLD : FontWeight.NORMAL, size));
        l.setTextFill(color);
        return l;
    }

    @Override public void key(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE && cropOverlay != null) {
            removeCropOverlay();
            App.sfx("click");
            e.consume();
            return;
        }
        super.key(e);
        if (e.getCode() == KeyCode.ESCAPE) e.consume();      // no way around the name screen
    }

    @Override public void leave() {
        Motion.stopAll(anims);
        anims.clear();
        if (dust != null) dust.stop();
        if (grain != null) grain.stop();
        removeCropOverlay();
    }
}
