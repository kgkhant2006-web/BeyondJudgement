package game.ui;

import game.engine.GameState;
import game.engine.Story;
import game.engine.Text;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Beyond Judgement - Detective Board with four deduction questions and a classic dossier-style UI. */
public final class DetectiveBoardScreen extends Screen {

    public static final Set<String> CORRECT_NOTES = Set.of("h_k_encounter", "n_other", "k_not_home"); // backwards compat
    public static final int REQUIRED_NOTES = 3;                                                         // backwards compat
    public static final String MAIN_QUESTION = "WHO REALLY ENTERED THE STORAGE ROOM?";                // backwards compat


    private static final String BOARD_IMAGE = "img/detective_board.png";
    private static final String STICKY_IMAGE = "img/sticky_note.png";
    private static final String STATUS_STYLE =
            "-fx-background-color: rgba(22,15,10,0.94); -fx-text-fill: #ffd166; -fx-border-color: #c9a24a; -fx-border-width: 1; -fx-padding: 8 20 8 20; -fx-background-radius: 4; -fx-border-radius: 4; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 10, 0.25, 0, 3);";
    private static final String STATUS_ERROR_STYLE =
            "-fx-background-color: rgba(78,16,16,0.96); -fx-text-fill: #fff1e0; -fx-border-color: #e05a5a; -fx-border-width: 1.5; -fx-padding: 8 20 8 20; -fx-background-radius: 4; -fx-border-radius: 4; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 10, 0.25, 0, 3);";
    private static final String STATUS_EMPTY_STYLE = "-fx-background-color: transparent; -fx-padding: 8 20 8 20;";
    private static final String PAPER_CARD_STYLE =
            "-fx-background-color: linear-gradient(to bottom, #fbf5e4, #efe4c7); -fx-border-color: #c9b88f #b9a06a #b9a06a #a03428; -fx-border-width: 1 1 1 4; -fx-background-radius: 4; -fx-border-radius: 4; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 12, 0.25, 2, 4);";
    // Classic three-column / sidebar geometry shared by the header, question card and slot grid.
    private static final double AREA_X = 28, SIDEBAR_W = 292, SIDEBAR_GAP = 18;
    private static final double SLOT_W = 232, SLOT_H = 190, SLOT_GAP_X = 28, SLOT_GAP_Y = 18;
    private static final double QUESTION_CARD_W = 680, QUESTION_CARD_H = 130;
    private static final double SLOT_BAND_TOP = 218, SLOT_BAND_BOTTOM = 622;
    private static final double PANEL_W = 384;
    private static final String FLAG_PREFIX = "detective_board_";
    private static final String FLAG_ALL_DONE = "detective_board_done";

    public enum Phase { PLAYING, STRING_ANIMATION, CONNECTION, DEDUCTION, WON, LOSING }

    public static final class BoardQuestion {
        public final String id;
        public final Text title;
        public final List<String> requiredNoteIds;
        public final Text connectionExplanation;
        public final Text detectiveDeduction;
        public BoardQuestion(String id, Text title, List<String> requiredNoteIds, Text connectionExplanation, Text detectiveDeduction){
            this.id=id; this.title=title; this.requiredNoteIds=List.copyOf(requiredNoteIds);
            this.connectionExplanation=connectionExplanation; this.detectiveDeduction=detectiveDeduction;
        }
    }

    private static final class Slot {
        final int index; final StackPane node=new StackPane(); String noteId;
        Slot(int index,double x,double y){ this.index=index; node.setPrefSize(SLOT_W,SLOT_H); node.setMinSize(SLOT_W,SLOT_H); node.setMaxSize(SLOT_W,SLOT_H); node.setLayoutX(x); node.setLayoutY(y); }
    }
    private static final class Placement { final int slot; final String noteId; Placement(int slot,String noteId){this.slot=slot;this.noteId=noteId;} }

    private final Story story; private final GameState st; private final Runnable onSolved;
    private final Runnable onHintProgress;
    private final String caseId;
    private final Runnable onBack;
    private Button hintsButton;
    private Button backButton;
    private Button presentButton;
    private final List<Slot> slots=new ArrayList<>(); private final List<Placement> placed=new ArrayList<>();
    private final Set<String> ruledOut=new LinkedHashSet<>(); private final Set<String> pendingUnsupported=new LinkedHashSet<>();
    private final List<BoardQuestion> questions=new ArrayList<>(); private int questionIndex;
    private final Label status=new Label(); private final Button undo=new Button(UiText.of("Undo")); private VBox sourceRows; private VBox ruledOutRows; private Label ruledOutTitle; private ScrollPane ruledOutScroll;
    private Label questionLabel; private Label questionKicker; private VBox questionCard; private Label attemptLabel; private Pane pane; private VBox notebookSide; private Canvas stringCanvas;
    private Phase phase=Phase.PLAYING; private javafx.animation.Animation activeAnimation; private PauseTransition feedbackTimer; private boolean feedbackError; private StackPane boardPopup;

    public DetectiveBoardScreen(Story story,GameState st,Runnable onSolved){ this(story,st,onSolved,() -> { }, null, null); }

    public DetectiveBoardScreen(Story story,GameState st,Runnable onSolved,Runnable onHintProgress){ this(story,st,onSolved,onHintProgress,null,null); }

    public DetectiveBoardScreen(Story story,GameState st,Runnable onSolved,Runnable onHintProgress,String caseId){ this(story,st,onSolved,onHintProgress,caseId,null); }

    public DetectiveBoardScreen(Story story,GameState st,Runnable onSolved,Runnable onHintProgress,String caseId,Runnable onBack){
        this.story=story;this.st=st;this.onSolved=onSolved;this.onHintProgress=onHintProgress==null?() -> { }:onHintProgress;
        this.onBack=onBack;
        if(caseId!=null&&!caseId.isBlank())this.caseId=caseId;
        else{game.content.CaseDefinition def=game.content.CaseRegistry.defaultCase();this.caseId=def==null?"case1":def.id;}
        questions.addAll(questionList(this.caseId)); restoreQuestionIndex(); build(); resetQuestion();
    }

    private static Text T(String my,String en,String ja){Text t=new Text();t.my=my;t.en=en;t.ja=ja;return t;}
    private String lang(){return Session.settings==null||Session.settings.lang==null?"en":Session.settings.lang;}
    private String L(String my,String en,String ja){return"my".equals(lang())?my:"ja".equals(lang())?ja:en;}
    private String tx(Text t){return t==null?"":t.get(lang());}

    public static List<BoardQuestion> questionList(){ return QuestionData.all(); }
    /** Questions of one case (case 1 = the original four; other cases bring their own list). */
    public static List<BoardQuestion> questionList(String caseId){
        if("case2".equals(caseId))return Case2Questions.all();
        if("case4".equals(caseId))return Case4Questions.all();
        if("case5".equals(caseId))return Case5Questions.all();
        if("case6".equals(caseId))return Case6Questions.all();
        return QuestionData.all();
    }

    public static String flagFor(BoardQuestion q){return FLAG_PREFIX + q.id;}
    public BoardQuestion currentQuestion(){return questions.get(Math.min(questionIndex,questions.size()-1));}
    public int questionIndex(){return questionIndex;}
    public Phase phase(){return phase;}
    public List<Placement> placements(){return placed;}
    private void restoreQuestionIndex(){for(int i=0;i<questions.size();i++)if(!st.flags.contains(flagFor(questions.get(i)))){questionIndex=i;return;}questionIndex=questions.size()-1;}

    private static Rectangle panelRect(double x,double y,double w,double h,double arc,Color fill,Color stroke,double border){
        Rectangle r=new Rectangle(x,y,w,h);r.setArcWidth(arc*2);r.setArcHeight(arc*2);r.setFill(fill);r.setStroke(stroke);r.setStrokeWidth(border);r.setMouseTransparent(true);return r;
    }

    private void build(){
        double W=App.W,H=App.H;
        double sidebarX=W-SIDEBAR_W-16;
        double areaRight=sidebarX-SIDEBAR_GAP;
        double areaW=areaRight-AREA_X;
        Rectangle back=new Rectangle(W,H,Color.BLACK);back.setOpacity(0.72);back.setMouseTransparent(true);
        ImageView board=new ImageView(Fx.exists(BOARD_IMAGE)?Fx.img(BOARD_IMAGE):null);board.setFitWidth(W);board.setFitHeight(H);board.setPreserveRatio(true);board.setMouseTransparent(true);
        Rectangle shade=new Rectangle(W,H,Color.rgb(0,0,0,0.22));shade.setMouseTransparent(true);

        // ---- Header strip: Back, engraved title, Hints ----
        Rectangle headerBar=panelRect(AREA_X,14,areaW,46,6,Color.rgb(22,15,10,0.84),Color.web("#c9a24a",0.40),1);
        Line headerRule=new Line(AREA_X,60,areaRight,60);headerRule.setStroke(Color.web("#c9a24a",0.22));headerRule.setStrokeWidth(1);headerRule.setMouseTransparent(true);
        // Myanmar labels are longer: give the two header buttons enough room (no "..." truncation).
        double backW="my".equals(lang())?160:108, hintW="my".equals(lang())?160:130;
        double btnY=18, btnH=38;
        backButton=Fx.button(L("ပြန်သွားရန်","Back","戻る"),this::goBack);
        backButton.setStyle(Fx.cssFont(lang()));
        backButton.setFocusTraversable(false);
        backButton.setPrefWidth(backW);backButton.setMinWidth(backW);backButton.setPrefHeight(btnH);backButton.setLayoutX(AREA_X+10);backButton.setLayoutY(btnY);
        hintsButton=Fx.button(L("အရိပ်အမြွက်","Hints","ヒント"),this::openQuestionHints);
        hintsButton.setStyle(Fx.cssFont(lang()));
        hintsButton.setFocusTraversable(false);
        hintsButton.setPrefWidth(hintW);hintsButton.setMinWidth(hintW);hintsButton.setPrefHeight(btnH);hintsButton.setLayoutX(areaRight-10-hintW);hintsButton.setLayoutY(btnY);
        Label title=new Label(UiText.of("DETECTIVE BOARD"));title.setFont(Fx.serif(25));title.setTextFill(Color.web("#f1e8cc"));title.setMouseTransparent(true);
        double titleX=AREA_X+10+backW+20;title.setLayoutX(titleX);title.setLayoutY(btnY+6);
        Line titleRule=new Line(titleX-11,btnY+5,titleX-11,btnY+btnH-5);titleRule.setStroke(Color.web("#c9a24a",0.55));titleRule.setStrokeWidth(1);titleRule.setMouseTransparent(true);

        // ---- Question slip: cream paper card above the evidence row ----
        double cardX=AREA_X+(areaW-QUESTION_CARD_W)/2,cardY=78;
        questionKicker=new Label();questionKicker.setFont(Font.font(Fx.text(lang(),13).getFamily(),FontWeight.BOLD,13));questionKicker.setTextFill(Color.web("#8e1b1b"));questionKicker.setAlignment(Pos.CENTER);questionKicker.setMouseTransparent(true);
        questionLabel=new Label();questionLabel.setFont(Fx.text(lang(),26));questionLabel.setTextFill(Color.web("#241c13"));questionLabel.setWrapText(true);questionLabel.setMaxWidth(QUESTION_CARD_W-64);questionLabel.setAlignment(Pos.CENTER);questionLabel.setMouseTransparent(true);
        questionCard=new VBox(7,questionKicker,questionLabel);questionCard.setAlignment(Pos.CENTER);questionCard.setPadding(new Insets(12,28,14,32));
        questionCard.setPrefSize(QUESTION_CARD_W,QUESTION_CARD_H);questionCard.setMinSize(QUESTION_CARD_W,QUESTION_CARD_H);questionCard.setMaxSize(QUESTION_CARD_W,QUESTION_CARD_H);questionCard.setLayoutX(cardX);questionCard.setLayoutY(cardY);questionCard.setStyle(PAPER_CARD_STYLE);questionCard.setMouseTransparent(true);

        // ---- Footer strip: Undo, status, Present Deduction ----
        Rectangle footerBar=panelRect(AREA_X,626,areaW,72,6,Color.rgb(22,15,10,0.84),Color.web("#c9a24a",0.40),1);
        undo.getStyleClass().add("btn");undo.setFocusTraversable(false);Cursors.handButton(undo);undo.setPrefWidth(112);undo.setMinWidth(112);undo.setPrefHeight(40);undo.setLayoutX(AREA_X+12);undo.setLayoutY(642);undo.setOnAction(e->{App.sfx("click");undoLast();});
        status.setFont(Fx.text(lang(),20));status.setTextFill(Color.web("#ffd166"));status.setStyle(STATUS_EMPTY_STYLE);status.setWrapText(true);status.setMinWidth(540);status.setPrefWidth(540);status.setMaxWidth(540);status.setAlignment(Pos.CENTER);status.setMouseTransparent(true);
        StackPane statusBox=new StackPane(status);statusBox.setAlignment(Pos.CENTER);statusBox.setLayoutX(AREA_X+136);statusBox.setLayoutY(628);statusBox.setPrefWidth(areaW-136-238);statusBox.setPrefHeight(68);statusBox.setMaxHeight(68);
        presentButton=Fx.button(L("အနှစ်ချုပ် တင်ပြရန်","Present Deduction","推理を提示"),this::submitPresentation);
        presentButton.getStyleClass().add("btn-red");
        presentButton.setStyle(Fx.cssFont(lang())+"-fx-font-size: 18px; -fx-padding: 8 12 8 12;");
        presentButton.setFocusTraversable(false);
        presentButton.setPrefWidth(214);presentButton.setMinWidth(214);presentButton.setMaxWidth(214);presentButton.setPrefHeight(44);
        presentButton.setLayoutX(areaRight-12-214);presentButton.setLayoutY(640);
        presentButton.setDisable(true);

        // ---- Right-hand notebook dossier ----
        attemptLabel=new Label();attemptLabel.setFont(Fx.text(lang(),14));attemptLabel.setTextFill(Color.web("#d9c9a3"));attemptLabel.setWrapText(true);attemptLabel.setMaxWidth(SIDEBAR_W-24);
        sourceRows=new VBox(8);sourceRows.setPadding(new Insets(2,2,6,2));sourceRows.setStyle("-fx-background-color: transparent;");
        ScrollPane sourceScroll=new ScrollPane(sourceRows);sourceScroll.getStyleClass().add("board-scroll");sourceScroll.setFitToWidth(true);sourceScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);sourceScroll.setMinHeight(160);sourceScroll.setPrefHeight(510);VBox.setVgrow(sourceScroll,Priority.ALWAYS);sourceScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-padding: 0;");
        ruledOutTitle=new Label(L("ဤမေးခွန်းအတွက် ဖယ်ထုတ်ထားသည်","RULED OUT FOR THIS QUESTION","この質問では除外"));ruledOutTitle.setFont(Fx.text(lang(),13));ruledOutTitle.setTextFill(Color.web("#e0a0a0"));ruledOutTitle.setWrapText(true);ruledOutTitle.setMaxWidth(SIDEBAR_W-24);
        ruledOutRows=new VBox(6);ruledOutRows.setPadding(new Insets(2,2,4,2));ruledOutRows.setStyle("-fx-background-color: transparent;");
        ruledOutScroll=new ScrollPane(ruledOutRows);ruledOutScroll.getStyleClass().add("board-scroll");ruledOutScroll.setFitToWidth(true);ruledOutScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);ruledOutScroll.setPrefHeight(150);ruledOutScroll.setMinHeight(0);ruledOutScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-padding: 0;");ruledOutTitle.setVisible(false);ruledOutTitle.setManaged(false);ruledOutScroll.setVisible(false);ruledOutScroll.setManaged(false);
        rebuildSources();
        Label notesTitle=new Label(L("မှတ်စုစာအုပ်","NOTEBOOK","ノート"));notesTitle.setFont(Fx.serif(22));notesTitle.setTextFill(Color.web("#f1e8cc"));
        Region sideRule=new Region();sideRule.setPrefHeight(1);sideRule.setMinHeight(1);sideRule.setMaxWidth(Double.MAX_VALUE);sideRule.setStyle("-fx-background-color: rgba(201,162,74,0.45);");
        VBox right=new VBox(9,attemptLabel,notesTitle,sideRule,sourceScroll,ruledOutTitle,ruledOutScroll);right.setAlignment(Pos.TOP_LEFT);right.setPadding(new Insets(14,12,14,12));
        right.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(36,27,18,0.96), rgba(22,15,10,0.96)); -fx-border-color: #8a7652 #4a3d2c #4a3d2c #4a3d2c; -fx-border-width: 1; -fx-background-radius: 6; -fx-border-radius: 6; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.65), 16, 0.25, 0, 5);");
        right.setPrefWidth(SIDEBAR_W);right.setMinWidth(SIDEBAR_W);right.setMaxWidth(SIDEBAR_W);right.setLayoutX(sidebarX);right.setLayoutY(16);right.setPrefHeight(H-32);right.setMinHeight(H-32);right.setMaxHeight(H-32);notebookSide=right;

        stringCanvas=new Canvas(W,H);stringCanvas.setMouseTransparent(true);stringCanvas.setLayoutX(0);stringCanvas.setLayoutY(0);
        pane=new Pane(back,board,shade,headerBar,headerRule,footerBar,titleRule,backButton,title,questionCard,undo,statusBox,hintsButton,presentButton);pane.setPrefSize(W,H);pane.setMinSize(W,H);pane.setMaxSize(W,H);
        // canvas is inserted BEFORE slots: strings appear behind notes, not covering text
        pane.getChildren().add(stringCanvas);
        getChildren().addAll(pane,right);
        rebuildSlots();renderSlots();refreshAll();
    }

    private void openQuestionHints(){
        if(phase!=Phase.PLAYING||currentQuestion()==null||hasModal())return;
        st.recordHintOpen();notifyHintProgress();App.sfx("page");
        String scope=flagFor(currentQuestion());
        showModal(HintPanel.createScoped(caseId,story,st,scope,this::closeModal,this::notifyHintProgress),true,this::notifyHintProgress);
    }
    private void notifyHintProgress(){try{onHintProgress.run();}catch(RuntimeException ignored){}}

    private void rebuildSlots(){
        if(pane==null)return;
        for(Slot s:slots) pane.getChildren().remove(s.node);
        slots.clear();

        int need=currentQuestion().requiredNoteIds.size();
        double W=App.W;
        double areaRight=W-SIDEBAR_W-16-SIDEBAR_GAP;
        double areaW=areaRight-AREA_X;
        int cols=Math.min(3,Math.max(1,need));
        int rows=(int)Math.ceil(need/(double)cols);
        double totalW=cols*SLOT_W+(cols-1)*SLOT_GAP_X;
        double totalH=rows*SLOT_H+(rows-1)*SLOT_GAP_Y;
        double startX=AREA_X+(areaW-totalW)/2;
        double startY=SLOT_BAND_TOP+(SLOT_BAND_BOTTOM-SLOT_BAND_TOP-totalH)/2;
        for(int i=0;i<need;i++){
            int r=i/cols,c=i%cols;
            double x=startX+c*(SLOT_W+SLOT_GAP_X);
            double y=startY+r*(SLOT_H+SLOT_GAP_Y);
            Slot s=new Slot(i,x,y);
            slots.add(s);installDrop(s);pane.getChildren().add(s.node);
        }
    }

    private void rebuildSources(){
        if(sourceRows==null)return;
        sourceRows.getChildren().clear();
        List<String> ids=new ArrayList<>(st.notes.keySet());Collections.sort(ids);
        for(String id:ids){
            if(ruledOut.contains(id))continue;
            Story.Note n=story.notes.get(id);if(n!=null)sourceRows.getChildren().add(sourceRow(id,n));
        }
        if(sourceRows.getChildren().isEmpty()){
            String msg=st.notes.isEmpty()?L("မှတ်စုမရှိ","No clues yet.","手がかりはまだない"):L("ဤမေးခွန်းအတွက် မှတ်စုများ မကျန်ပါ","No active notes left for this question.","この質問で使えるメモはありません");
            Label empty=new Label(msg);empty.setFont(Fx.text(lang(),15));empty.setTextFill(Color.web("#f1e8cc"));empty.setWrapText(true);empty.setMaxWidth(240);sourceRows.getChildren().add(empty);
        }
        refreshSourceState();
        rebuildRuledOutRows();
    }

    private Node ruledOutRow(String id,Story.Note n){
        ImageView sticky=stickyImage(32,id);sticky.setOpacity(0.35);
        javafx.scene.text.Text name=new javafx.scene.text.Text(displayText(n));
        name.setFont(Fx.text(lang(),14));name.setFill(Color.web("#b8a88c"));name.setWrappingWidth(170);name.setStrikethrough(true);
        StackPane textPane=new StackPane(name);textPane.setAlignment(Pos.CENTER_LEFT);textPane.setMaxWidth(Double.MAX_VALUE);
        HBox row=new HBox(8,sticky,textPane);row.setAlignment(Pos.CENTER_LEFT);row.setPadding(new Insets(6,8,6,8));
        double rowH=Math.max(46,name.getLayoutBounds().getHeight()+18);
        row.setMinHeight(rowH);row.setPrefHeight(rowH);row.setMaxWidth(Double.MAX_VALUE);row.setOpacity(0.72);
        row.setStyle("-fx-background-color: rgba(35,27,19,0.90); -fx-border-color: #5a4630; -fx-border-width: 1; -fx-background-radius: 4; -fx-border-radius: 4;");
        row.setUserData(id);return row;
    }

    private void rebuildRuledOutRows(){
        if(ruledOutRows==null||ruledOutTitle==null||ruledOutScroll==null)return;
        ruledOutRows.getChildren().clear();
        List<String> ids=new ArrayList<>(ruledOut);Collections.sort(ids);
        int shown=0;
        for(String id:ids){
            if(!st.notes.containsKey(id))continue;
            Story.Note n=story.notes.get(id);
            if(n!=null){ruledOutRows.getChildren().add(ruledOutRow(id,n));shown++;}
        }
        boolean show=shown>0;
        ruledOutTitle.setVisible(show);ruledOutTitle.setManaged(show);
        ruledOutScroll.setVisible(show);ruledOutScroll.setManaged(show);
        if(show)ruledOutScroll.setPrefHeight(Math.min(170,18+shown*58));
    }
    private Node sourceRow(String id,Story.Note n){ImageView sticky=stickyImage(42,id);Label name=new Label(displayText(n));name.setWrapText(true);name.setMaxWidth(178);name.setPrefWidth(178);name.setFont(Fx.text(lang(),15));name.setTextFill(Color.web("#241c13"));
        // Noto/System Myanmar can wrap to 3 lines in this narrow sidebar; size the row for the real wrapped text.
        javafx.scene.text.Text measure=new javafx.scene.text.Text(name.getText());measure.setFont(name.getFont());measure.setWrappingWidth(178);
        double rowH=Math.max(54,measure.getLayoutBounds().getHeight()+30);
        HBox row=new HBox(8,sticky,name);row.setAlignment(Pos.CENTER_LEFT);row.setPadding(new Insets(6,8,6,8));row.setMaxWidth(Double.MAX_VALUE);row.setMinHeight(rowH);row.setPrefHeight(rowH);
        // black cover with a white X: shown while this note is already used on the board (see refreshSourceState)
        StackPane cover=new StackPane();cover.setStyle("-fx-background-color: rgba(0,0,0,0.85); -fx-background-radius: 3;");cover.setMouseTransparent(true);cover.setVisible(false);
        Line x1=new Line(0,0,24,24),x2=new Line(24,0,0,24);for(Line ln:new Line[]{x1,x2}){ln.setStroke(Color.WHITE);ln.setStrokeWidth(5);ln.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);}cover.getChildren().addAll(x1,x2);
        StackPane wrap=new StackPane(row,cover);wrap.getStyleClass().add("board-note");wrap.setMaxWidth(Double.MAX_VALUE);wrap.setMinHeight(rowH);wrap.setPrefHeight(rowH);wrap.setUserData(id);wrap.getProperties().put("usedCover",cover);installSourceDrag(wrap,id);return wrap;}
    private ImageView stickyImage(double size){ return stickyImage(size,null); }
    private ImageView stickyImage(double size,String noteId){String p=stickyImageFor(noteId);ImageView v=new ImageView(Fx.exists(p)?Fx.img(p):null);v.setPreserveRatio(true);v.setFitWidth(size);v.setFitHeight(size);return v;}
    private String stickyImageFor(String noteId){
        if(noteId!=null&&!noteId.isBlank()){for(String root:new String[]{"sticky_notes/","img/","sticky_notes/placeholder/"}){String upper=root+noteId+".PNG";if(Fx.exists(upper))return upper;String lower=root+noteId+".png";if(Fx.exists(lower))return lower;}}return STICKY_IMAGE;
    }
    private String displayText(Story.Note n){if(n.text==null)return"";return n.text.get(lang());}

    private void installSourceDrag(Node node,String id){node.setOnDragDetected(e->{if(phase!=Phase.PLAYING||isPlaced(id)||isRuledOut(id)){e.consume();return;}Dragboard db=node.startDragAndDrop(TransferMode.MOVE);ClipboardContent cc=new ClipboardContent();cc.putString(id);db.setContent(cc);e.consume();});}
    private void installDrop(Slot slot){slot.node.setOnDragOver(e->{if(acceptable(e))e.acceptTransferModes(TransferMode.MOVE);e.consume();});slot.node.setOnDragEntered(e->e.consume());slot.node.setOnDragExited(e->e.consume());slot.node.setOnDragDropped(e->{boolean ok=false;if(acceptable(e))ok=place(slot.index,e.getDragboard().getString());e.setDropCompleted(ok);e.consume();});slot.node.setOnMouseClicked(e->{if(phase==Phase.PLAYING&&slot.noteId!=null){removePlacedAt(slot);e.consume();}});}

    /** Takes one note back off the board so the player can swap it for another note. */
    private void removePlacedAt(Slot slot){
        if(phase!=Phase.PLAYING||slot==null||slot.noteId==null)return;
        clearFeedbackIfShown();
        placed.removeIf(p->p.slot==slot.index);
        slot.noteId=null;
        App.sfx("click");
        renderSlots();
        refreshAll();
    }
    private boolean acceptable(javafx.scene.input.DragEvent e){if(phase!=Phase.PLAYING||!e.getDragboard().hasString())return false;String id=e.getDragboard().getString();return id!=null&&!id.isEmpty()&&!isPlaced(id)&&!isRuledOut(id);}

    public boolean place(int slotIndex,String id){
        if(phase!=Phase.PLAYING||id==null||id.isEmpty()||isPlaced(id)||isRuledOut(id))return false;Slot slot=slotFor(slotIndex);if(slot==null||slot.noteId!=null)return false;if(story!=null&&!story.notes.containsKey(id))return false;
        // Notes are not judged one by one: any note can go into an empty slot. Checking happens
        // only when the player presses Present Deduction with every slot filled (see submitPresentation).
        clearFeedbackIfShown();slot.noteId=id;placed.add(new Placement(slotIndex,id));renderSlot(slot);refreshAll();return true;
    }
    private boolean isPlaced(String id){for(Placement p:placed)if(p.noteId.equals(id))return true;return false;}
    private boolean isRuledOut(String id){return id!=null&&ruledOut.contains(id);}
    private Slot slotFor(int index){for(Slot s:slots)if(s.index==index)return s;return null;}

    /** Explicit submission: one complete presentation counts as one attempt. */
    private void submitPresentation(){
        if(phase!=Phase.PLAYING||hasModal())return;
        BoardQuestion q=currentQuestion();
        if(q==null||placed.size()<q.requiredNoteIds.size())return;
        evaluate();
    }

    /** Validate after exactly required count; any order; exact ids; no duplicates; incorrect doesn't complete. */
    public void evaluate(){
        BoardQuestion q=currentQuestion();
        int total=q.requiredNoteIds.size();
        if(placed.size()<total)return;Set<String> chosen=new LinkedHashSet<>();int correctCount=0;for(Placement p:placed){chosen.add(p.noteId);if(q.requiredNoteIds.contains(p.noteId))correctCount++;}
        boolean isCorrect=chosen.size()==total&&chosen.containsAll(q.requiredNoteIds);
        // Every complete presentation counts as one attempt (and, when wrong, one wrong round).
        // The very first presentation still decides first-try accuracy for records and achievements;
        // later submissions never overwrite that first-attempt result.
        st.recordBoardSubmission(q.id,total,isCorrect);
        notifyHintProgress();
        if(isCorrect)correct(q);else incorrect(correctCount,total);
    }

    private void correct(BoardQuestion q){if(activeAnimation!=null)activeAnimation.stop();cancelFeedbackTimer();clearStatus();phase=Phase.STRING_ANIMATION;renderSlots();refreshAll();clearStrings();animateConnections(q,()->{if(phase!=Phase.STRING_ANIMATION)return;phase=Phase.CONNECTION;renderSlots();showConnection(q);});}

    private void showConnection(BoardQuestion q){showPanel(L("ဆက်စပ်ချက် ရှင်းလင်းချက်","CONNECTION EXPLANATION","接続の説明"),tx(q.connectionExplanation),L("ဆက်သွားရန်","Continue","続ける"),()->{phase=Phase.DEDUCTION;closePanels();showDeduction(q);});}
    private void showDeduction(BoardQuestion q){showPanel(L("စုံထောက်၏ အနှစ်ချုပ်","DETECTIVE'S DEDUCTION","刑事の推理"),tx(q.detectiveDeduction),L("ပြီးဆုံး","Finish","終了"),()->completeQuestion(q));}

    /** Reuses original `Screen.showModal` patterns? Keeps original board scene; separate readable panel. */
    /** Connection/Detective screen: header + left board + right readable panel. Original board artwork/notes retained. */
    private void showPanel(String heading,String body,String buttonText,Runnable next){
        closePanels();
        double W=App.W,H=App.H;
        // Hide notebook and question slip so the board stays visible on the left and the dossier panel sits on the right.
        hideNotebookSide(true);
        if(hintsButton!=null)hintsButton.setVisible(false);
        if(questionCard!=null)questionCard.setVisible(false);

        Pane container=new Pane();container.setPrefSize(W,H);container.setMinSize(W,H);container.setMaxSize(W,H);container.setUserData("detectiveBoardPanel");container.setStyle("-fx-background-color: transparent;");
        VBox panel=new VBox(12);panel.setAlignment(Pos.TOP_LEFT);panel.setPrefSize(PANEL_W,540);panel.setMinSize(PANEL_W,540);panel.setMaxSize(PANEL_W,540);panel.setPadding(new Insets(22,24,22,28));panel.setStyle(PAPER_CARD_STYLE);panel.setLayoutX(W-PANEL_W-16);panel.setLayoutY(78);
        Label h=new Label(heading);h.setFont(Font.font(Fx.text(lang(),26).getFamily(),FontWeight.BOLD,26));h.setTextFill(Color.web("#8e1b1b"));h.setWrapText(true);h.setPrefWidth(PANEL_W-60);h.setMaxWidth(PANEL_W-60);h.setMinHeight(Region.USE_PREF_SIZE);h.setLineSpacing(4);
        Label b=new Label(body);b.setFont(Fx.text(lang(),17));b.setTextFill(Color.web("#241c13"));b.setWrapText(true);b.setPrefWidth(PANEL_W-64);b.setMaxWidth(PANEL_W-64);b.setMinHeight(Region.USE_PREF_SIZE);b.setLineSpacing(5);
        ScrollPane scroll=new ScrollPane(b);scroll.getStyleClass().add("paper-scroll");scroll.setFitToWidth(true);scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);scroll.setMinHeight(80);scroll.setPrefHeight(360);VBox.setVgrow(scroll,Priority.ALWAYS);scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-padding: 0;");
        Button cont=new Button(buttonText);cont.getStyleClass().addAll("btn","btn-on");cont.setStyle(Fx.cssFont(lang())+"-fx-font-size: 18px; -fx-padding: 8 22 8 22;");cont.setFocusTraversable(false);Cursors.handButton(cont);cont.setOnAction(e->{App.sfx("click");next.run();});
        panel.getChildren().addAll(h,scroll,cont);container.getChildren().add(panel);getChildren().add(container);
    }

    private void hideNotebookSide(boolean hide){ if(notebookSide!=null)notebookSide.setVisible(!hide); }

    private void closePanels(){
        getChildren().removeIf(n->"detectiveBoardPanel".equals(n.getUserData()));
        if(hintsButton!=null)hintsButton.setVisible(true);
        if(questionCard!=null)questionCard.setVisible(true);
        hideNotebookSide(false);
    }

    private void completeQuestion(BoardQuestion q){
        st.flags.add(flagFor(q));st.clearBoardRuledOut(q.id);ruledOut.clear();pendingUnsupported.clear();
        if(allCompleted())st.flags.add(FLAG_ALL_DONE);
        closePanels();clearStrings();phase=Phase.PLAYING;
        if(allCompleted()){
            phase=Phase.WON;cancelFeedbackTimer();clearStatus();status.setText(UiText.of("YOU WIN!"));status.setStyle(STATUS_STYLE);rebuildSources();renderSlots();refreshAll();if(onSolved!=null)onSolved.run();return;
        }
        restoreQuestionIndex();resetQuestion();
    }
    public boolean allCompleted(){for(BoardQuestion q:questions)if(!st.flags.contains(flagFor(q)))return false;return true;}

    private void incorrect(int correctCount,int total){
        if(activeAnimation!=null){activeAnimation.stop();activeAnimation=null;}
        cancelFeedbackTimer();
        phase=Phase.LOSING;
        pendingUnsupported.clear();
        BoardQuestion q=currentQuestion();
        for(Placement p:placed)if(!q.requiredNoteIds.contains(p.noteId))pendingUnsupported.add(p.noteId);
        clearStrings();
        feedbackError=true;
        renderSlots();
        refreshAll();
        shakeIncorrect();
        App.sfx("error");
        showBoardFullPopup(correctCount,total);
    }

    /** Popup shown after each complete wrong presentation: tells how many notes fit and marks the unsupported ones.
     *  After dismissal the unsupported notes move to the per-question Ruled out section. */
    private void showBoardFullPopup(int correctCount,int total){
        removeBoardPopup();
        String my=("မှတ်စု "+total+" ခုအနက် "+correctCount+" ခု မှန်ပါသည်။");
        String en=(correctCount+" of "+total+" notes fit your theory.");
        String ja=(total+" 枚中 "+correctCount+" 枚が推論に合います。");
        String hintMy="အနီရောင်ဖြင့် မှတ်ထားသော မှတ်စုများသည် မကိုက်ညီပါ။ ဆက်လုပ်ပြီးပါက ၎င်းတို့ကို ဤမေးခွန်းအတွက် ဖယ်ထုတ်ထားသည့်စာရင်းသို့ ရွှေ့ပြီး ဤမေးခွန်းတွင် ထပ်မံအသုံးမပြုနိုင်ပါ။";
        String hintEn="Notes marked in red are unsupported. Continue to move them to Ruled out for this question; they cannot be used again for this question.";
        String hintJa="赤く表示されたメモは一致しません。続けると「この質問では除外」に移動し、この質問では使えなくなります。";
        List<String> names=new ArrayList<>();
        for(String id:pendingUnsupported){Story.Note n=story.notes.get(id);if(n!=null)names.add(displayText(n));}
        String joined=String.join(", ",names);
        Label text=new Label(L(my,en,ja));
        text.setFont(Fx.text(lang(),21));text.setTextFill(Color.web("#f1e8cc"));text.setWrapText(true);text.setMaxWidth(390);text.setAlignment(Pos.CENTER);
        Label wrong=new Label(L("မကိုက်ညီသော မှတ်စု - "+joined,"Unsupported: "+joined,"一致しないメモ: "+joined));
        wrong.setFont(Fx.text(lang(),16));wrong.setTextFill(Color.web("#ff9b9b"));wrong.setWrapText(true);wrong.setMaxWidth(390);wrong.setAlignment(Pos.CENTER);
        Label hint=new Label(L(hintMy,hintEn,hintJa));
        hint.setFont(Fx.text(lang(),15));hint.setTextFill(Color.web("#d9c9a3"));hint.setWrapText(true);hint.setMaxWidth(390);hint.setAlignment(Pos.CENTER);
        Button ok=Fx.button(L("ဆက်လုပ်ရန်","Continue","続ける"),()->{App.sfx("click");dismissBoardFeedback();});
        ok.getStyleClass().add("btn");ok.setStyle(Fx.cssFont(lang()));ok.setFocusTraversable(false);Cursors.handButton(ok);
        VBox box=new VBox(10,text,wrong,hint,ok);box.setAlignment(Pos.CENTER);box.setPadding(new Insets(20,26,20,26));box.setMaxWidth(440);box.setMaxHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        box.setStyle("-fx-background-color: rgba(30,23,17,0.98); -fx-border-color: #e05a5a; -fx-border-width: 2; -fx-background-radius: 10; -fx-border-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.65), 18, 0.25, 0, 6);");
        double boardW=App.W-SIDEBAR_W-16-SIDEBAR_GAP-AREA_X;
        StackPane layer=new StackPane(box);layer.setAlignment(Pos.CENTER);layer.setPrefSize(boardW,330);layer.setMinSize(boardW,330);layer.setMaxSize(boardW,330);layer.setLayoutX(AREA_X);layer.setLayoutY(App.H*0.5-180);layer.setStyle("-fx-background-color: transparent;");
        boardPopup=layer;pane.getChildren().add(layer);
        box.setOpacity(0);box.setScaleX(0.92);box.setScaleY(0.92);
        Timeline in=new Timeline(new KeyFrame(Duration.millis(180),new KeyValue(box.opacityProperty(),1,Interpolator.EASE_OUT),new KeyValue(box.scaleXProperty(),1,Interpolator.EASE_OUT),new KeyValue(box.scaleYProperty(),1,Interpolator.EASE_OUT)));
        in.play();
    }

    /** Closes the feedback popup, moves unsupported notes to the temporary ruled-out section, and resumes placing. */
    private void dismissBoardFeedback(){
        removeBoardPopup();
        boolean moved=false;
        if(phase==Phase.LOSING){
            BoardQuestion q=currentQuestion();
            if(!pendingUnsupported.isEmpty()){
                Set<String> unsupported=new LinkedHashSet<>(pendingUnsupported);
                placed.removeIf(p->unsupported.contains(p.noteId));
                for(Slot s:slots)if(s.noteId!=null&&unsupported.contains(s.noteId))s.noteId=null;
                ruledOut.addAll(unsupported);
                st.recordBoardRuledOut(q.id,unsupported);
                pendingUnsupported.clear();
                moved=true;
            }
            phase=Phase.PLAYING;
        }
        feedbackError=false;
        if(moved)rebuildSources();
        renderSlots();
        refreshAll();
    }

    private void removeBoardPopup(){if(boardPopup!=null){if(pane!=null)pane.getChildren().remove(boardPopup);boardPopup=null;}}
    private void shakeIncorrect(){for(Slot s:slots){if(s.noteId==null)continue;Timeline t=new Timeline(new KeyFrame(Duration.ZERO,new KeyValue(s.node.translateXProperty(),0)),new KeyFrame(Duration.millis(140),new KeyValue(s.node.translateXProperty(),-5)),new KeyFrame(Duration.millis(280),new KeyValue(s.node.translateXProperty(),5)),new KeyFrame(Duration.millis(420),new KeyValue(s.node.translateXProperty(),0)));t.play();}}

    private void cancelFeedbackTimer(){if(feedbackTimer!=null){feedbackTimer.stop();feedbackTimer=null;}}
    private void clearFeedbackIfShown(){cancelFeedbackTimer();if(phase==Phase.PLAYING&&feedbackError)clearStatus();}
    private void clearStatus(){status.setText("");status.setStyle(STATUS_EMPTY_STYLE);feedbackError=false;}

    public void resetQuestion(){resetQuestion(false);}
    private void resetQuestion(boolean keepMessage){
        if(activeAnimation!=null){activeAnimation.stop();activeAnimation=null;}
        cancelFeedbackTimer();removeBoardPopup();clearStrings();closePanels();
        placed.clear();pendingUnsupported.clear();ruledOut.clear();
        BoardQuestion q=currentQuestion();
        if(q!=null&&st.notes!=null)for(String id:st.boardRuledOut(q.id))if(st.notes.containsKey(id))ruledOut.add(id);
        phase=Phase.PLAYING;
        if(!keepMessage)clearStatus();
        rebuildSlots();renderSlots();rebuildSources();refreshAll();
        if(questionLabel!=null&&currentQuestion()!=null)questionLabel.setText(tx(currentQuestion().title));
    }
    private void renderSlots(){for(Slot s:slots)renderSlot(s);}
    private void renderSlot(Slot slot){
        slot.node.getChildren().clear();slot.node.setStyle("");
        double sw=slot.node.getPrefWidth(),sh=slot.node.getPrefHeight();
        if(slot.noteId==null){
            Cursors.arrow(slot.node);
            Rectangle hole=new Rectangle(sw-16,sh-16);hole.setArcWidth(14);hole.setArcHeight(14);hole.setFill(Color.rgb(241,232,204,0.06));hole.setStroke(Color.web("#c9a24a",0.55));hole.setStrokeWidth(1.5);hole.getStrokeDashArray().addAll(8.0,6.0);
            Label hint=new Label(L("မှတ်စုကို ဤနေရာတွင် ထည့်ပါ","Drop a note here","ここにメモを置く"));
            hint.setFont(Fx.text(lang(),15));hint.setTextFill(Color.web("#cdbd9a",0.78));hint.setMouseTransparent(true);
            StackPane empty=new StackPane(hole,hint);empty.setMouseTransparent(true);
            slot.node.getChildren().add(empty);return;
        }
        Story.Note n=story.notes.get(slot.noteId);ImageView sticky=stickyImage(0,slot.noteId);sticky.setFitWidth(sw);sticky.setFitHeight(sh);sticky.prefWidth(sw);sticky.prefHeight(sh);sticky.setMouseTransparent(true);
        // Prepared per-note sticky-note photos already contain their own readable text; don't overlay duplicate JavaFX text.
        slot.node.getChildren().add(sticky);
        if(phase==Phase.PLAYING)Cursors.hand(slot.node);else Cursors.arrow(slot.node);
        if(phase==Phase.STRING_ANIMATION||phase==Phase.CONNECTION||phase==Phase.DEDUCTION||phase==Phase.WON)slot.node.setStyle("-fx-effect: dropshadow(gaussian, rgba(255,209,102,0.85), 12, 0.35, 0, 0);");
        else if(phase==Phase.LOSING&&pendingUnsupported.contains(slot.noteId))slot.node.setStyle("-fx-effect: dropshadow(gaussian, rgba(224,70,70,0.95), 18, 0.5, 0, 0);");
        else slot.node.setStyle("");
    }

    private void animateConnections(BoardQuestion q,Runnable done){List<Slot> ordered=new ArrayList<>();for(String required:q.requiredNoteIds){for(Slot s:slots)if(required.equals(s.noteId)){ordered.add(s);break;}}clearStrings();if(ordered.isEmpty()){done.run();return;}runSegments(ordered,0,done);}
    private void runSegments(List<Slot> ordered,int index,Runnable done){if(index>=ordered.size()-1){done.run();return;}if(activeAnimation!=null)activeAnimation.stop();List<Slot> prefix=ordered.subList(0,index+1);Slot from=ordered.get(index);Slot to=ordered.get(index+1);javafx.beans.property.DoubleProperty anim=new javafx.beans.property.SimpleDoubleProperty(0);anim.addListener((o,a,b)->renderStringPrefix(prefix,from,to,b.doubleValue()));Timeline t=new Timeline(new KeyFrame(Duration.ZERO,new KeyValue(anim,0,javafx.animation.Interpolator.EASE_BOTH)),new KeyFrame(Duration.millis(420),new KeyValue(anim,1,javafx.animation.Interpolator.EASE_BOTH)));activeAnimation=t;t.setOnFinished(e->runSegments(ordered,index+1,done));t.play();}
    private void renderStringPrefix(List<Slot> prefix,Slot from,Slot to,double currentProgress){clearStrings();for(int i=0;i<prefix.size()-1;i++)drawCurve(prefix.get(i).node,prefix.get(i+1).node,1);drawCurve(from.node,to.node,currentProgress);}
    private void drawCurve(Node a,Node b,double t){if(t<=0)return;GraphicsContext gc=stringCanvas.getGraphicsContext2D();gc.setStroke(Color.web("#9b1c1c"));gc.setLineWidth(2.2);double ax=a.getLayoutX()+a.getLayoutBounds().getWidth()/2,ay=a.getLayoutY()+a.getLayoutBounds().getHeight()/2,bx=b.getLayoutX()+b.getLayoutBounds().getWidth()/2,by=b.getLayoutY()+b.getLayoutBounds().getHeight()/2;double cx=(ax+bx)/2,cy=(ay+by)/2+18;int steps=Math.max(1,(int)(24*t));double prevX=ax,prevY=ay;for(int i=1;i<=steps;i++){double k=t*(i/(double)steps),inv=1-k,x=inv*inv*ax+2*inv*k*cx+k*k*bx,y=inv*inv*ay+2*inv*k*cy+k*k*by;gc.strokeLine(prevX,prevY,x,y);prevX=x;prevY=y;}}
    private void clearStrings(){if(stringCanvas!=null)stringCanvas.getGraphicsContext2D().clearRect(0,0,stringCanvas.getWidth(),stringCanvas.getHeight());}

    public void undoLast(){if(phase!=Phase.PLAYING||placed.isEmpty())return;cancelFeedbackTimer();clearStatus();Placement last=placed.remove(placed.size()-1);Slot s=slotFor(last.slot);if(s!=null)s.noteId=null;renderSlots();refreshAll();}
    private void refreshAll(){
        boolean canUndo=phase==Phase.PLAYING&&!placed.isEmpty();undo.setDisable(!canUndo);
        BoardQuestion q=currentQuestion();
        boolean canPresent=phase==Phase.PLAYING&&q!=null&&placed.size()>=q.requiredNoteIds.size();
        if(presentButton!=null)presentButton.setDisable(!canPresent);
        if(hintsButton!=null)hintsButton.setDisable(phase!=Phase.PLAYING);
        if(questionKicker!=null&&q!=null)questionKicker.setText(L("မေးခွန်း "+(questionIndex+1)+" / "+questions.size(),"QUESTION "+(questionIndex+1)+" OF "+questions.size(),"質問 "+(questionIndex+1)+" / "+questions.size()));
        if(attemptLabel!=null&&q!=null){
            int completed=st.boardAttempts(q.id);
            boolean solved=st.flags.contains(flagFor(q))||phase==Phase.STRING_ANIMATION||phase==Phase.CONNECTION||phase==Phase.DEDUCTION||phase==Phase.WON;
            if(solved){
                int used=Math.max(1,completed);
                attemptLabel.setText(L("မေးခွန်း "+(questionIndex+1)+"/"+questions.size()+" • "+used+" ကြိမ်ဖြင့် ဖြေရှင်းပြီး","Question "+(questionIndex+1)+" of "+questions.size()+"  •  Solved in "+used+(used==1?" attempt":" attempts"),"質問 "+(questionIndex+1)+"/"+questions.size()+" ・ "+used+" 回で解決"));
            }else if(phase==Phase.LOSING){
                int failed=Math.max(1,completed);
                attemptLabel.setText(L("မေးခွန်း "+(questionIndex+1)+"/"+questions.size()+" • ကြိုးစားမှု "+failed+" မအောင်မြင်ပါ","Question "+(questionIndex+1)+" of "+questions.size()+"  •  Attempt "+failed+" failed","質問 "+(questionIndex+1)+"/"+questions.size()+" ・ 試行 "+failed+" は失敗"));
            }else{
                int next=completed+1;
                attemptLabel.setText(L("မေးခွန်း "+(questionIndex+1)+"/"+questions.size()+" • ကြိုးစားမှု "+next,"Question "+(questionIndex+1)+" of "+questions.size()+"  •  Attempt "+next,"質問 "+(questionIndex+1)+"/"+questions.size()+" ・ 試行 "+next));
            }
        }
        refreshSourceState();
    }
    private void refreshSourceState(){if(sourceRows==null)return;for(Node n:sourceRows.getChildren()){Object id=n.getUserData();if(id==null)continue;boolean used=isPlaced(id.toString()),blocked=phase!=Phase.PLAYING||used;Object cv=n.getProperties().get("usedCover");if(cv instanceof Node cover)cover.setVisible(used);n.setOpacity(phase!=Phase.PLAYING&&!used?0.45:1.0);if(blocked)Cursors.arrow(n);else Cursors.hand(n);}}
    public void dispose(){cancelFeedbackTimer();removeBoardPopup();if(activeAnimation!=null){activeAnimation.stop();activeAnimation=null;}closePanels();clearStrings();}
    public void enter(){resetQuestion();}
    @Override public void leave(){dispose();}

    private void goBack(){
        if(hasModal())closeModal();
        if(onBack!=null)onBack.run();
    }

    @Override public void key(KeyEvent e){
        super.key(e);
        if(e.isConsumed())return;
        if(boardPopup!=null&&(e.getCode()==KeyCode.ESCAPE||e.getCode()==KeyCode.ENTER||e.getCode()==KeyCode.SPACE)){e.consume();App.sfx("click");dismissBoardFeedback();return;}
        if(e.getCode()==KeyCode.ESCAPE){e.consume();goBack();}
    }

    // ------------------------------------------------------------ QUESTION DATA
    public static final class QuestionData {
        public static List<BoardQuestion> all() {
            List<BoardQuestion> qs = new ArrayList<>();
            qs.add(q1());
            qs.add(q2());
            qs.add(q3());
            qs.add(q4());
            return qs;
        }

        private static BoardQuestion q1() {
            return new BoardQuestion("q1_how_kaung_got_knife",
                    T("ကောင်းခန့်ကျော်က ဓားကို ဘယ်လိုရခဲ့သလဲ။",
                      "How did Kaung Khant Kyaw get the knife?",
                      "カウン・カン・チョーはどうやってナイフを手に入れたのか？"),
                    List.of("n_knife", "n_other"),
                    T("ဖြိုးရဲ့အလောင်းအနီးမှာတွေ့ရတဲ့ ဓားကို နန်းခင်က မူလကချေးထားတာပါ။ ဒါပေမဲ့ နန်းခင်ရဲ့ပြောချက်အရ ကောင်းခန့်ကျော်က ဓားကိုယူဖို့ အခွင့်အရေးရှိခဲ့ပါတယ်။\n\nဒါက ကောင်းခန့်ကျော်က သံသယကို သူ့ဆီကနေလွှဲဖို့အတွက် နန်းခင်ရဲ့ဓားကို တမင်အသုံးပြုခဲ့နိုင်တယ်ဆိုတာ ထောက်ပြပါတယ်။",
                      "The knife found near Phyo's body was originally borrowed by Nann Khin. However, according to Nann Khin, Kaung Khant Kyaw had an opportunity to take it.\n\nThis suggests that Kaung Khant Kyaw may have deliberately used Nann Khin's knife to divert suspicion away from himself.",
                      "フィーヨーの遺体の近くで見つかったナイフは、もともとナン・キンが借りていたものだ。しかしナン・キンの証言によれば、カウン・カン・チョーにはそれを手に入れる機会があった。\n\nこれはカウン・カン・チョーが疑いを自分から逸らすために、ナン・キンのナイフをわざと使った可能性を示している。"),
                    T("ကောင်းခန့်ကျော်က ဖြိုးရဲ့အလောင်းအနီးမှာတွေ့ရတဲ့ ဓားကို ရယူနိုင်ခဲ့တဲ့ အခွင့်အရေးရှိခဲ့တယ်။ သူယူခဲ့တယ်ဆိုတဲ့ ဖြစ်နိုင်ခြေကို လျစ်လျူရှုလို့မရပါဘူး။",
                      "K had an opportunity to obtain the knife that was found near Phyo's body. We cannot ignore the possibility that he took it.",
                      "カウン・カン・チョーには、フィーヨーの遺体の近くで見つかったナイフを入手する機会があった。彼が取った可能性を無視することはできない。"));
        }

        private static BoardQuestion q2() {
            return new BoardQuestion("q2_why_metal_rod_near_window",
                    T("လူသတ်သမားက တုတ်ချောင်းကို ပြတင်းပေါက်ပေါ်မှာ ဘာကြောင့်ထားခဲ့တာလဲ။",
                      "Why did murderer leave the rod on the window?",
                      "犯人はなぜ鉄の棒を窓の上に残していったのか？"),
                    List.of("storage_doubt", "h_wallet", "h_k_encounter"),
                    T("ပြတင်းပေါက်အနီးမှာတွေ့ရတဲ့ ကျိုးနေတဲ့ သံတုတ်ချောင်းဟာ သိုလှောင်ခန်းထဲက ပျက်စီးနေတဲ့ ကုလားထိုင်နဲ့ ဆက်စပ်နေပုံရပါတယ်။\n\nဟိန်းတေဇာရဲ့ ပိုက်ဆံအိတ်ကိုလည်း အဲဒီအခန်းထဲမှာ တွေ့ရပြီး သူ့ထွက်ဆိုချက်အရ ကောင်းခန့်ကျော်က သိုလှောင်ခန်းအနီးမှာ ရှိနေခဲ့ပါတယ်။\n\nဒီတွေ့ရှိချက်တွေက အဲဒီနေရာကို ဘယ်သူတွေ ဝင်ရောက်နိုင်ခဲ့သလဲ၊ သံတုတ်ချောင်းက ပြတင်းပေါက်အနီးကို ဘယ်လိုရောက်သွားသလဲဆိုတဲ့ မေးခွန်းတွေကို ပေါ်စေပါတယ်။",
                      "The broken metal rod found near the window appears to be connected to the damaged chair in the storage room.\n\nHein Tay Zar's wallet was also discovered in that room, while his statement places Kaung Khant Kyaw near the storage room.\n\nThese discoveries raise questions about who had access to the area and how the rod ended up near the window.",
                      "窓の近くで見つかった折れた鉄の棒は、倉庫の壊れた椅子と関係があるように見える。\n\n同じ部屋からヘイン・テーザーの財布も見つかっており、彼の証言はカウン・カン・チョーを倉庫の近くに置いていた。\n\nこれらの発見は、誰がその場所に出入りできたのか、そしてどうして棒が窓の近くにあったのかという疑問を呼び起こす。"),
                    T("ဟိန်းတေဇာက လူသတ်သမားဖြစ်ခဲ့ရင် သံတုတ်ချောင်းကို အခင်းဖြစ်နေရာမှာ ထားခဲ့မှာမဟုတ်ပါဘူး။",
                      "If Hein Tay Zar were the murderer, he wouldn't have left the metal rod behind at the crime scene.",
                      "もしヘイン・テーザーが犯人なら、鉄の棒を犯行現場に残していくことはなかっただろう。"));
        }

        private static BoardQuestion q3() {
            return new BoardQuestion("q3_why_k_lied_leaving_early",
                    T("ကောင်းခန့်ကျော်က ကျောင်းကစောထွက်ခဲ့တယ်လို့ ဘာကြောင့်လိမ်ပြောခဲ့တာလဲ။",
                      "Why did Kaung Khant Kyaw lie about leaving school early?",
                      "カウン・カン・チョーはなぜ学校を早退したと嘘をついたのか？"),
                    List.of("t_k_unsure", "k_not_home", "h_k_encounter"),
                    T("ကောင်းခန့်ကျော်က အစပိုင်းမှာ နေမကောင်းလို့ ကျောင်းကစောထွက်ခဲ့တယ်လို့ ဆိုခဲ့ပါတယ်။\n\nဒါပေမဲ့ သက်ပိုင်မင်းရဲ့ ထွက်ဆိုချက်အရ သူထွက်သွားတဲ့အချိန်က မသေချာဖြစ်နေပါတယ်။ ထို့အပြင် ဟိန်းတေဇာက ကောင်းခန့်ကျော်ကို သိုလှောင်ခန်းအနီးမှာ တွေ့ခဲ့ပါတယ်။\n\nဒီထွက်ဆိုချက်တွေက သူအိမ်ပြန်ရောက်ပြီးသားလို့ ဆိုတဲ့ ကောင်းခန့်ကျော်ရဲ့ပြောချက်နဲ့ ဆန့်ကျင်နေပါတယ်။ သူက ကျောင်းမှာပဲရှိနေခဲ့ပြီး သူ့ရဲ့အမှန်တကယ်လှုပ်ရှားမှုတွေကို ရှင်းပြထားခြင်းမရှိသေးပါဘူး။",
                      "Kaung Khant Kyaw initially claimed that he had left school early because he was feeling sick.\n\nHowever, Thet Paing Min's statement makes his departure time uncertain. Furthermore, Hein Tay Zar saw K near the storage room.\n\nThese statements contradict K's claim that he had already gone home. He was still at school, and his actual movements remain unexplained.",
                      "カウン・カン・チョーは最初、体調が悪いので学校を早退したと主張した。\n\nしかしテッ・パイン・ミンの証言は、彼の出発時刻を不確かにする。さらにヘイン・テーザーは倉庫の近くでカウン・カン・チョーを見かけている。\n\nこれらの証言は、すでに家に帰ったという彼の主張と矛盾する。彼はまだ学校にいて、実際の行動は説明されていないままだ。"),
                    T("ကောင်းခန့်ကျော်က ကျောင်းကစောထွက်ခဲ့တယ်လို့ လိမ်ပြောခဲ့ပါတယ်။ သူက ကျောင်းမှာမရှိတော့ဘူးလို့ ကျွန်တော်တို့ကို ယုံကြည်စေချင်ခဲ့ပေမဲ့ မျက်မြင်သက်သေတွေရဲ့ ထွက်ဆိုချက်တွေက ဆန့်ကျင်နေပါတယ်။\n\nသူအိမ်မှာမရှိခဲ့ရင် အခင်းဖြစ်ချိန်မှာ သူဘယ်မှာရှိနေခဲ့တာလဲ။",
                      "Kaung Khant Kyaw lied about leaving school early. He wanted us to believe that he was no longer at school, but the witness statements suggest otherwise.\n\nIf he wasn't home, where was he during the incident?",
                      "カウン・カン・チョーは学校を早退したと嘘をついた。彼はもう学校にいないと信じさせたかったが、目撃者の証言はそうではないことを示している。\n\n家にいなかったのなら、事件のとき彼はどこにいたのか？"));
        }

        private static BoardQuestion q4() {
            return new BoardQuestion("q4_who_is_panda",
                    T("ပန်ဒါက ဘယ်သူလဲ။",
                      "Who is Panda?",
                      "パンダとは誰なのか？"),
                    List.of("call_log", "unknown_phone", "j_threat", "j_k_conversation", "nickname", "translator"),
                    T("ဖုန်းမှတ်တမ်းတွေအရ ပန်ဒါဟာ ဖြိုးသေဆုံးမီ နောက်ဆုံးဆက်သွယ်ခဲ့တဲ့သူဖြစ်ပါတယ်။\n\nအဲဒီဖုန်းနံပါတ်ကိုပဲ ဂျူးကို ခြိမ်းခြောက်ဖို့လည်း အသုံးပြုခဲ့ပြီး ဂျူးကို အေးမြတ်ကြည်ဖြူကို မျှားခေါ်ဖို့ အတင်းအကြပ်ခိုင်းခဲ့ပါတယ်။\n\nထို့အပြင် ကောင်းခန့်ကျော်က ဂျူးနဒီလွင်နဲ့ စကားပြောနေတာကို တွေ့ခဲ့ရပြီး သူက ခြိမ်းခြောက်မှုဖြစ်ရပ်မှာပါဝင်တဲ့သူတစ်ဦးနဲ့ ဆက်စပ်နေပါတယ်။\n\nဒါပေမဲ့ နောက်ထပ်အရေးကြီးတဲ့ သဲလွန်စတစ်ခုရှိပါသေးတယ်။\n\nဖြိုးအေးဇင်က ကောင်းခန့်ကျော်ကို 'ပန်ဒါ' လို့ ခေါ်လေ့ရှိခဲ့ပါတယ်။",
                      "The phone records reveal that Panda was the last person to contact Phyo before her death.\n\nThe same phone number was also used to threaten Jue, who was forced to lure Aye Myat Kyi Phyu.\n\nFurthermore, Kaung Khant Kyaw was seen talking with Jue Nadi Lwin, connecting him to someone involved in the threatening incident.\n\nBut there is another important clue.\n\nPhyo Ei Zin used to call Kaung Khant Kyaw 'Panda'.",
                      "電話記録によれば、パンダはフィーヨーが死ぬ前に最後に連絡を取った相手だった。\n\n同じ電話番号はジュを脅すのにも使われ、ジュはエー・ミャッ・チーフューを連れ出すよう強要されていた。\n\nさらにカウン・カン・チョーがジュ・ナディ・ルウィンと話しているのが目撃されており、彼を脅迫事件の関係者と結びつけている。\n\nしかし、もう一つ重要な手がかりがある。\n\nフィーヨー・エー・ズィンは、カウン・カン・チョーを『パンダ』と呼んでいたのだ。"),
                    T("ပန်ဒါဟာ မသိသူတစ်ယောက်တင်မဟုတ်ခဲ့ပါဘူး။\n\nဖြိုးက ကောင်းခန့်ကျော်ကို အဲဒီအမည်ပြောင်နဲ့ တစ်ချိန်လုံးခေါ်ခဲ့တာပါ။\n\nဖုန်းမှတ်တမ်း၊ ခြိမ်းခြောက်စာတွေနဲ့ ဂျာမန်စာကြောင်းတို့က နောက်ဆုံးမှာ လူတစ်ယောက်တည်းကိုပဲ ညွှန်ပြနေပါတယ်။\n\nကောင်းခန့်ကျော်ဟာ ပန်ဒါပါပဲ။",
                      "Panda wasn't just an unknown person.\n\nPhyo had been calling Kaung Khant Kyaw by that nickname all along.\n\nThe phone records, the threats, and the German letter finally point to the same person.\n\nKaung Khant Kyaw was Panda.",
                      "パンダはただの正体不明の人物ではなかった。\n\nフィーヨーはずっとカウン・カン・チョーのことをそのあだ名で呼んでいた。\n\n電話記録、脅迫状、そしてドイツ語の手紙は、ついに同じ一人の人物を指し示す。\n\nカウン・カン・チョーこそがパンダだった。"));
        }
    }
}
