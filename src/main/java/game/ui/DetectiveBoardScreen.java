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
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Beyond Judgement - original Detective Board, upgraded in place with four questions. No UI redesign. */
public final class DetectiveBoardScreen extends Screen {

    public static final Set<String> CORRECT_NOTES = Set.of("h_k_encounter", "n_other", "k_not_home"); // backwards compat
    public static final int REQUIRED_NOTES = 3;                                                         // backwards compat
    public static final String MAIN_QUESTION = "WHO REALLY ENTERED THE STORAGE ROOM?";                // backwards compat


    private static final String BOARD_IMAGE = "img/detective_board.png";
    private static final String STICKY_IMAGE = "img/sticky_note.png";
    private static final String STATUS_STYLE =
            "-fx-background-color: rgba(20,14,8,0.78); -fx-padding: 8 18 8 18; -fx-background-radius: 6;";
    private static final String STATUS_ERROR_STYLE =
            "-fx-background-color: rgba(78,16,16,0.94); -fx-border-color: #e05a5a; -fx-border-width: 2; -fx-padding: 8 18 8 18; -fx-background-radius: 6; -fx-border-radius: 6;";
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
        Slot(int index,double x,double y){ this.index=index; node.setPrefSize(248,204); node.setMinSize(248,204); node.setMaxSize(248,204); node.setLayoutX(x); node.setLayoutY(y); }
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
    private final Label status=new Label(); private final Button undo=new Button("Undo"); private VBox sourceRows; private VBox ruledOutRows; private Label ruledOutTitle; private ScrollPane ruledOutScroll;
    private Label questionLabel; private Label attemptLabel; private Pane pane; private VBox notebookSide; private Canvas stringCanvas;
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
    public static List<BoardQuestion> questionList(String caseId){ return "case2".equals(caseId) ? Case2Questions.all() : QuestionData.all(); }

    public static String flagFor(BoardQuestion q){return FLAG_PREFIX + q.id;}
    public BoardQuestion currentQuestion(){return questions.get(Math.min(questionIndex,questions.size()-1));}
    public int questionIndex(){return questionIndex;}
    public Phase phase(){return phase;}
    public List<Placement> placements(){return placed;}
    private void restoreQuestionIndex(){for(int i=0;i<questions.size();i++)if(!st.flags.contains(flagFor(questions.get(i)))){questionIndex=i;return;}questionIndex=questions.size()-1;}

    private void build(){
        double W=App.W,H=App.H,margin=46,slotW=248,slotH=204;
        Rectangle back=new Rectangle(W,H,Color.BLACK);back.setOpacity(0.85);back.setMouseTransparent(true);
        ImageView board=new ImageView(Fx.exists(BOARD_IMAGE)?Fx.img(BOARD_IMAGE):null);board.setFitWidth(W);board.setFitHeight(H);board.setPreserveRatio(true);board.setMouseTransparent(true);
        Rectangle shade=new Rectangle(W,H,Color.rgb(0,0,0,0.28));shade.setMouseTransparent(true);

        questionLabel=new Label();questionLabel.setFont(Fx.text(lang(),30));questionLabel.setTextFill(Color.web("#f1e8cc"));questionLabel.setStyle("-fx-background-color: rgba(20,14,8,0.72); -fx-padding: 10 18 10 18; -fx-background-radius: 6; -fx-border-radius: 6;");questionLabel.setWrapText(true);questionLabel.setMaxWidth(460);questionLabel.setAlignment(Pos.CENTER);questionLabel.setMouseTransparent(true);questionLabel.setLayoutX(W/2-230-90);questionLabel.setLayoutY(H/2-30);

        attemptLabel=new Label();attemptLabel.setFont(Fx.text(lang(),15));attemptLabel.setTextFill(Color.web("#d9c9a3"));attemptLabel.setWrapText(true);attemptLabel.setMaxWidth(260);
        sourceRows=new VBox(8);sourceRows.setPadding(new Insets(4));sourceRows.setStyle("-fx-background-color: transparent;");
        ScrollPane sourceScroll=new ScrollPane(sourceRows);sourceScroll.setFitToWidth(true);sourceScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);sourceScroll.setMinHeight(160);sourceScroll.setPrefHeight(H-180);javafx.scene.layout.VBox.setVgrow(sourceScroll,javafx.scene.layout.Priority.ALWAYS);sourceScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        ruledOutTitle=new Label(L("ဤမေးခွန်းအတွက် ဖယ်ထုတ်ထားသည်","RULED OUT FOR THIS QUESTION","この質問では除外"));ruledOutTitle.setFont(Fx.text(lang(),14));ruledOutTitle.setTextFill(Color.web("#e0a0a0"));ruledOutTitle.setWrapText(true);ruledOutTitle.setMaxWidth(260);
        ruledOutRows=new VBox(6);ruledOutRows.setPadding(new Insets(2,4,2,4));ruledOutRows.setStyle("-fx-background-color: transparent;");
        ruledOutScroll=new ScrollPane(ruledOutRows);ruledOutScroll.setFitToWidth(true);ruledOutScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);ruledOutScroll.setPrefHeight(150);ruledOutScroll.setMinHeight(0);ruledOutScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");ruledOutTitle.setVisible(false);ruledOutTitle.setManaged(false);ruledOutScroll.setVisible(false);ruledOutScroll.setManaged(false);
        rebuildSources();
        Label notesTitle=new Label(L("မှတ်စုစာအုပ်","NOTEBOOK","ノート"));notesTitle.setFont(Fx.text(lang(),22));notesTitle.setTextFill(Color.web("#f1e8cc"));
        VBox right=new VBox(10,attemptLabel,notesTitle,sourceScroll,ruledOutTitle,ruledOutScroll);right.setAlignment(Pos.TOP_LEFT);right.setPadding(new Insets(18,12,18,12));right.setStyle("-fx-background-color: rgba(30,23,17,0.90); -fx-border-color: #4a3d2c; -fx-border-width: 1; -fx-background-radius: 10; -fx-border-radius: 10;");right.setPrefWidth(300);right.setMinWidth(300);right.setMaxWidth(300);right.setLayoutX(W-300-16);right.setLayoutY(16);right.setPrefHeight(H-32);right.setMinHeight(H-32);right.setMaxHeight(H-32);notebookSide=right;

        undo.getStyleClass().add("btn");undo.setFocusTraversable(false);Cursors.handButton(undo);undo.setLayoutX(margin);undo.setLayoutY(H-58);undo.setOnAction(e->{App.sfx("click");undoLast();});
        status.setFont(Fx.text(lang(),20));status.setTextFill(Color.web("#ffd166"));status.setStyle(STATUS_STYLE);status.setWrapText(true);status.setMinWidth(480);status.setPrefWidth(480);status.setMaxWidth(480);status.setAlignment(Pos.CENTER);status.setMouseTransparent(true);
        StackPane statusBox=new StackPane(status);statusBox.setAlignment(Pos.CENTER);statusBox.setLayoutX(((W-316)-480)/2);statusBox.setLayoutY(H-90);statusBox.setPrefWidth(480);
        Label title=new Label("DETECTIVE BOARD");title.setFont(Fx.serif(24));title.setTextFill(Color.web("#f1e8cc"));title.setLayoutX(margin+124);title.setLayoutY(16);
        backButton=Fx.button(L("ပြန်သွားရန်","Back","戻る"),this::goBack);
        backButton.setStyle(Fx.cssFont(lang()));
        backButton.setFocusTraversable(false);
        hintsButton=Fx.button(L("အရိပ်အမြွက်","Hints","ヒント"),this::openQuestionHints);
        hintsButton.setStyle(Fx.cssFont(lang()));
        hintsButton.setFocusTraversable(false);
        // Myanmar labels are longer: give the two header buttons enough room (no "..." truncation).
        double backW="my".equals(lang())?160:108, hintW="my".equals(lang())?160:130;
        backButton.setPrefWidth(backW);backButton.setPrefHeight(38);backButton.setLayoutX(margin);backButton.setLayoutY(12);
        hintsButton.setPrefWidth(hintW);hintsButton.setPrefHeight(38);hintsButton.setLayoutX(W-316-16-hintW);hintsButton.setLayoutY(12);
        presentButton=Fx.button(L("အနှစ်ချုပ် တင်ပြရန်","Present Deduction","推理を提示"),this::submitPresentation);
        presentButton.getStyleClass().add("btn-red");
        presentButton.setStyle(Fx.cssFont(lang())+"-fx-font-size: 18px; -fx-padding: 8 12 8 12;");
        presentButton.setFocusTraversable(false);
        presentButton.setPrefWidth(214);presentButton.setMinWidth(214);presentButton.setMaxWidth(214);presentButton.setPrefHeight(44);
        presentButton.setLayoutX(W-316-16-214);presentButton.setLayoutY(654);
        presentButton.setDisable(true);

        stringCanvas=new Canvas(W,H);stringCanvas.setMouseTransparent(true);stringCanvas.setLayoutX(0);stringCanvas.setLayoutY(0);
        pane=new Pane(back,board,shade,backButton,title,questionLabel,undo,statusBox,hintsButton,presentButton);pane.setPrefSize(W,H);pane.setMinSize(W,H);pane.setMaxSize(W,H);
        title.setLayoutX(margin+backW+16);
        // canvas is inserted BEFORE slots: strings appear behind notes, not covering text
        pane.getChildren().add(stringCanvas);
        getChildren().addAll(pane,right);
        // `margin`,`slotW`,`slotH` retained; slots are rebuilt per question
        rebuildSlots(margin,slotW,slotH);renderSlots();refreshAll();
    }

    private void openQuestionHints(){
        if(phase!=Phase.PLAYING||currentQuestion()==null||hasModal())return;
        st.recordHintOpen();notifyHintProgress();App.sfx("page");
        String scope=flagFor(currentQuestion());
        showModal(HintPanel.createScoped(caseId,story,st,scope,this::closeModal,this::notifyHintProgress),true,this::notifyHintProgress);
    }
    private void notifyHintProgress(){try{onHintProgress.run();}catch(RuntimeException ignored){}}

    private void rebuildSlots(double margin,double slotW,double slotH){ rebuildSlots(); }
    private void rebuildSlots(){
        if(pane==null)return;
        for(Slot s:slots) pane.getChildren().remove(s.node);
        slots.clear();

        int need=currentQuestion().requiredNoteIds.size();
        double W=App.W,H=App.H;
        double slotW=220,slotH=190,gapX=22,gapY=20;
        int cols=Math.min(3,Math.max(1,need));
        int rows=(int)Math.ceil(need/(double)cols);

        // Keep notes out of the central question. Two 3-note questions + Q1 use top/bottom around it;
        // six-note Q4 uses a tidy two-row grid in the clear upper band + lower band, never overlapping centre.
        if(need==3){
            // three notes around centre, with explicit clear spacing; no note sits on main question
            Slot s0=new Slot(0, W*0.25 - slotW/2, H*0.50 - slotH - 58);       // upper-left of centre
            Slot s1=new Slot(1, W*0.50 + 72,      H*0.50 - slotH - 42);       // upper-right of centre
            Slot s2=new Slot(2, W*0.38 - slotW/2, H*0.50 + 74);               // lower, clear of centre
            s0.node.setPrefWidth(slotW);s0.node.setMinWidth(slotW);s0.node.setMaxWidth(slotW);s0.node.setPrefHeight(slotH);s0.node.setMinHeight(slotH);s0.node.setMaxHeight(slotH);
            s1.node.setPrefWidth(slotW);s1.node.setMinWidth(slotW);s1.node.setMaxWidth(slotW);s1.node.setPrefHeight(slotH);s1.node.setMinHeight(slotH);s1.node.setMaxHeight(slotH);
            s2.node.setPrefWidth(slotW);s2.node.setMinWidth(slotW);s2.node.setMaxWidth(slotW);s2.node.setPrefHeight(slotH);s2.node.setMinHeight(slotH);s2.node.setMaxHeight(slotH);
            for(Slot s:List.of(s0,s1,s2)){slots.add(s);installDrop(s);pane.getChildren().add(s.node);}
        }else{
            // e.g. six notes: grid in safe outer margins; central question remains readable
            double totalW=cols*slotW+(cols-1)*gapX;
            double totalH=rows*slotH+(rows-1)*gapY;
            double startX=Math.max(36,(W*0.58-totalW)/2);   // left-centre available area
            double startY=112;                               // below header; content flows down, not over question
            // For six notes, split rows above + below centre if needed
            if(need==6){ startY=54; } 
            for(int i=0;i<need;i++){
                int r=i/cols,c=i%cols;
                double x=startX+c*(slotW+gapX);
                double y=startY+r*(slotH+gapY);
                // push lower rows below central question band when needed
                if(need==6 && r>=1) y += 108;
                Slot s=new Slot(i,x,y);
                s.node.setPrefWidth(slotW);s.node.setMinWidth(slotW);s.node.setMaxWidth(slotW);s.node.setPrefHeight(slotH);s.node.setMinHeight(slotH);s.node.setMaxHeight(slotH);
                slots.add(s);installDrop(s);pane.getChildren().add(s.node);
            }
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
        name.setFont(Fx.text(lang(),14));name.setFill(Color.web("#8f826c"));name.setWrappingWidth(170);name.setStrikethrough(true);
        StackPane textPane=new StackPane(name);textPane.setAlignment(Pos.CENTER_LEFT);textPane.setMaxWidth(Double.MAX_VALUE);
        HBox row=new HBox(8,sticky,textPane);row.setAlignment(Pos.CENTER_LEFT);row.setPadding(new Insets(6,8,6,8));
        double rowH=Math.max(46,name.getLayoutBounds().getHeight()+18);
        row.setMinHeight(rowH);row.setPrefHeight(rowH);row.setMaxWidth(Double.MAX_VALUE);row.setOpacity(0.72);
        row.setStyle("-fx-background-color: rgba(45,37,28,0.85); -fx-border-color: #4a3d2c; -fx-border-width: 1; -fx-background-radius: 6; -fx-border-radius: 6;");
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
    private Node sourceRow(String id,Story.Note n){ImageView sticky=stickyImage(42,id);Label name=new Label(displayText(n));name.setWrapText(true);name.setMaxWidth(178);name.setPrefWidth(178);name.setFont(Fx.text(lang(),15));name.setTextFill(Color.web("#1d1a14"));
        // Noto/System Myanmar can wrap to 3 lines in this narrow sidebar; size the row for the real wrapped text.
        javafx.scene.text.Text measure=new javafx.scene.text.Text(name.getText());measure.setFont(name.getFont());measure.setWrappingWidth(178);
        double rowH=Math.max(54,measure.getLayoutBounds().getHeight()+30);
        HBox row=new HBox(8,sticky,name);row.setAlignment(Pos.CENTER_LEFT);row.setPadding(new Insets(6,8,6,8));row.setMaxWidth(Double.MAX_VALUE);row.setMinHeight(rowH);row.setPrefHeight(rowH);
        // black cover with a white X: shown while this note is already used on the board (see refreshSourceState)
        StackPane cover=new StackPane();cover.setStyle("-fx-background-color: rgba(0,0,0,0.85); -fx-background-radius: 6;");cover.setMouseTransparent(true);cover.setVisible(false);
        Line x1=new Line(0,0,24,24),x2=new Line(24,0,0,24);for(Line ln:new Line[]{x1,x2}){ln.setStroke(Color.WHITE);ln.setStrokeWidth(5);ln.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);}cover.getChildren().addAll(x1,x2);
        StackPane wrap=new StackPane(row,cover);wrap.setMaxWidth(Double.MAX_VALUE);wrap.setMinHeight(rowH);wrap.setPrefHeight(rowH);wrap.setUserData(id);wrap.getProperties().put("usedCover",cover);installSourceDrag(wrap,id);return wrap;}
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
        // Every complete presentation counts as an attempt, while the very first presentation still
        // decides first-attempt deduction accuracy; later submissions never overwrite that record.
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
        // three-part layout: header + left detective board + right explanation/deduction panel
        // Hide notebook side so board can use left; restored in closePanels().
        hideNotebookSide(true);

        Pane container=new Pane();container.setPrefSize(W,H);container.setMinSize(W,H);container.setMaxSize(W,H);container.setUserData("detectiveBoardPanel");container.setStyle("-fx-background-color: rgba(10,10,12,0.35);");
        // don't blanket-shade; keep board readable
        container.setStyle("-fx-background-color: transparent;");

        // The board background must not move or resize when an explanation opens.
        // Only the right-hand explanation panel is placed on top of it.
        if(hintsButton!=null)hintsButton.setVisible(false);

        // right panel (heading included inside it, so no top banner pushes the screen down)
        VBox panel=new VBox(14);panel.setAlignment(Pos.TOP_LEFT);panel.setPrefSize(500,H-150);panel.setPadding(new Insets(24));panel.setStyle("-fx-background-color: rgba(30,23,17,0.98); -fx-border-color: #c9a24a; -fx-border-width: 2; -fx-background-radius: 10; -fx-border-radius: 10;");panel.setLayoutX(W/2+12);panel.setLayoutY(96);
        Label h=new Label(heading);h.setFont(Fx.text(lang(),30));h.setTextFill(Color.web("#ffd166"));h.setWrapText(true);h.setMaxWidth(430);h.setLineSpacing(4);
        Label b=new Label(body);b.setFont(Fx.text(lang(),18));b.setTextFill(Color.web("#f1e8cc"));b.setWrapText(true);b.setMaxWidth(430);b.setLineSpacing(4);ScrollPane scroll=new ScrollPane(b);scroll.setFitToWidth(true);scroll.setPrefHeight(H-320);scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        Button cont=new Button(buttonText);cont.getStyleClass().add("btn");cont.setStyle(Fx.cssFont(lang()));cont.setFocusTraversable(false);Cursors.handButton(cont);cont.setOnAction(e->{App.sfx("click");next.run();});panel.getChildren().addAll(h,scroll,cont);container.getChildren().add(panel);getChildren().add(container);
    }

    private void hideNotebookSide(boolean hide){ if(notebookSide!=null)notebookSide.setVisible(!hide); }

    private void closePanels(){
        getChildren().removeIf(n->"detectiveBoardPanel".equals(n.getUserData()));
        if(hintsButton!=null)hintsButton.setVisible(true);
        hideNotebookSide(false);
    }

    private void completeQuestion(BoardQuestion q){
        st.flags.add(flagFor(q));st.clearBoardRuledOut(q.id);ruledOut.clear();pendingUnsupported.clear();
        if(allCompleted())st.flags.add(FLAG_ALL_DONE);
        closePanels();clearStrings();phase=Phase.PLAYING;
        if(allCompleted()){
            phase=Phase.WON;cancelFeedbackTimer();clearStatus();status.setText("YOU WIN!");rebuildSources();renderSlots();refreshAll();if(onSolved!=null)onSolved.run();return;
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
        double boardW=App.W-316;
        StackPane layer=new StackPane(box);layer.setAlignment(Pos.CENTER);layer.setPrefSize(boardW,330);layer.setMinSize(boardW,330);layer.setMaxSize(boardW,330);layer.setLayoutX(0);layer.setLayoutY(App.H*0.42-165);layer.setStyle("-fx-background-color: transparent;");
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
    private void clearStatus(){status.setText("");status.setStyle(STATUS_STYLE);feedbackError=false;}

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
        if(questionLabel!=null)questionLabel.setText(tx(currentQuestion().title));
    }
    private void renderSlots(){for(Slot s:slots)renderSlot(s);}
    private void renderSlot(Slot slot){
        slot.node.getChildren().clear();slot.node.setStyle("");
        if(slot.noteId==null){Cursors.arrow(slot.node);Rectangle hole=new Rectangle(slot.node.getPrefWidth()-18,slot.node.getPrefHeight()-18);hole.setArcWidth(12);hole.setArcHeight(12);hole.setFill(Color.TRANSPARENT);hole.setStroke(Color.rgb(255,255,255,0.45));hole.setStrokeWidth(1.5);hole.getStrokeDashArray().addAll(6.0,5.0);slot.node.getChildren().add(hole);return;}
        Story.Note n=story.notes.get(slot.noteId);ImageView sticky=stickyImage(0,slot.noteId);sticky.setFitWidth(slot.node.getPrefWidth());sticky.setFitHeight(slot.node.getPrefHeight());sticky.prefWidth(slot.node.getPrefWidth());sticky.prefHeight(slot.node.getPrefHeight());sticky.setMouseTransparent(true);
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
    private void refreshSourceState(){if(sourceRows==null)return;for(Node n:sourceRows.getChildren()){Object id=n.getUserData();if(id==null)continue;boolean used=isPlaced(id.toString()),blocked=phase!=Phase.PLAYING||used;Object cv=n.getProperties().get("usedCover");if(cv instanceof Node cover)cover.setVisible(used);n.setOpacity(phase!=Phase.PLAYING&&!used?0.45:1.0);n.setStyle("-fx-background-color: #f1e8cc; -fx-border-color: #c9bb93; -fx-border-width: 1; -fx-background-radius: 6; -fx-border-radius: 6;");if(blocked)Cursors.arrow(n);else Cursors.hand(n);}}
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
        public static List<BoardQuestion> all(){List<BoardQuestion> qs=new ArrayList<>();qs.add(q1());qs.add(q2());qs.add(q3());qs.add(q4());return qs;}
        private static BoardQuestion q1(){return new BoardQuestion("q1_how_kaung_got_knife",T("How did Kaung Khant Kyaw get the knife?","How did Kaung Khant Kyaw get the knife?","How did Kaung Khant Kyaw get the knife?"),List.of("n_knife","n_other"),T("The knife found near Phyo's body was originally borrowed by Nang Khin. However, according to Nang Khin, Kaung Khant Kyaw had an opportunity to take it.\\n\\nThis suggests that.Kaung Khant Kyaw may have deliberately used Nang Khin’s knife to divert suspicion away from himself.","The knife found near Phyo's body was originally borrowed by Nang Khin. However, according to Nang Khin, Kaung Khant Kyaw had an opportunity to take it.\n\nThis suggests that.Kaung Khant Kyaw may have deliberately used Nang Khin’s knife to divert suspicion away from himself.","The knife found near Phyo's body was originally borrowed by Nang Khin. However, according to Nang Khin, Kaung Khant Kyaw had an opportunity to take it.\\n\\nThis suggests that.Kaung Khant Kyaw may have deliberately used Nang Khin’s knife to divert suspicion away from himself."),T("K had an opportunity to obtain the knife that was found near Phyo's body. We cannot ignore the possibility that he took it.","K had an opportunity to obtain the knife that was found near Phyo's body. We cannot ignore the possibility that he took it.","K had an opportunity to obtain the knife that was found near Phyo's body. We cannot ignore the possibility that he took it."));}
        private static BoardQuestion q2(){return new BoardQuestion("q2_why_metal_rod_near_window",T("Why did murderer leave the rod on the window?","Why did murderer leave the rod on the window?","Why did murderer leave the rod on the window?"),List.of("storage_doubt","h_wallet","h_k_encounter"),T("\\\"The broken metal rod found near the window appears to be connected to the damaged chair in the storage room.\\n\" + \"\\n\" + \"Hein Tay Zar's wallet was also discovered in that room, while his statement places Kaung Khant Kyaw near the storage room.\\n\" + \"\\n\" + \"These discoveries raise questions about who had access to the area and how the rod ended up near the window.\\\" \"","\"The broken metal rod found near the window appears to be connected to the damaged chair in the storage room.\n" + "\n" + "Hein Tay Zar's wallet was also discovered in that room, while his statement places Kaung Khant Kyaw near the storage room.\n" + "\n" + "These discoveries raise questions about who had access to the area and how the rod ended up near the window.\" ","\\\"The broken metal rod found near the window appears to be connected to the damaged chair in the storage room.\\n\" + \"\\n\" + \"Hein Tay Zar's wallet was also discovered in that room, while his statement places Kaung Khant Kyaw near the storage room.\\n\" + \"\\n\" + \"These discoveries raise questions about who had access to the area and how the rod ended up near the window.\\\" "),T("If Hein Tay Zar were the murderer, he wouldn’t have left the metal rod behind at the crime scene.","If Hein Tay Zar were the murderer, he wouldn’t have left the metal rod behind at the crime scene.","If Hein Tay Zar were the murderer, he wouldn’t have left the metal rod behind at the crime scene."));}
        private static BoardQuestion q3(){return new BoardQuestion("q3_why_k_lied_leaving_early",T("Why did Kaung Khant Kyaw lie about leaving school early?","Why did Kaung Khant Kyaw lie about leaving school early?","Why did Kaung Khant Kyaw lie about leaving school early?"),List.of("t_k_unsure","k_not_home","h_k_encounter"),T("Kaung Khant Kyaw initially claimed that he had left school early because he was feeling sick.\n\nHowever, Thet Paing Min's statement makes his departure time uncertain. Furthermore, Hein Tay Zar saw K near the storage room.\n\nThese statements contradict K's claim that he had already gone home. He was still at school, and his actual movements remain unexplained.","Kaung Khant Kyaw initially claimed that he had left school early because he was feeling sick.\n\nHowever, Thet Paing Min's statement makes his departure time uncertain. Furthermore, Hein Tay Zar saw K near the storage room.\n\nThese statements contradict K's claim that he had already gone home. He was still at school, and his actual movements remain unexplained.","Kaung Khant Kyaw initially claimed that he had left school early because he was feeling sick.\n\nHowever, Thet Paing Min's statement makes his departure time uncertain. Furthermore, Hein Tay Zar saw K near the storage room.\n\nThese statements contradict K's claim that he had already gone home. He was still at school, and his actual movements remain unexplained."),T("Kaung Khant Kyaw lied about leaving school early. He wanted us to believe that he was no longer at school, but the witness statements suggest otherwise.\n\nIf he wasn't home, where was he during the incident?","Kaung Khant Kyaw lied about leaving school early. He wanted us to believe that he was no longer at school, but the witness statements suggest otherwise.\n\nIf he wasn't home, where was he during the incident?","Kaung Khant Kyaw lied about leaving school early. He wanted us to believe that he was no longer at school, but the witness statements suggest otherwise.\n\nIf he wasn't home, where was he during the incident?"));}
        private static BoardQuestion q4(){return new BoardQuestion("q4_who_is_panda",T("Who is Panda?","Who is Panda?","Who is Panda?"),List.of("call_log","unknown_phone","j_threat","j_k_conversation","nickname","translator"),T("The phone records reveal that Panda was the last person to contact Phyo before her death.\n\nThe same phone number was also used to threaten Jue, who was forced to lure Aye Myat Kyi Phyu.\n\nFurthermore, Kaung Khant Kyaw was seen talking with Jue Nadi Lwin, connecting him to someone involved in the threatening incident.\n\nBut there is another important clue.\n\nPhyo Ei Zin used to call Kaung Khant Kyaw 'Panda'.","The phone records reveal that Panda was the last person to contact Phyo before her death.\n\nThe same phone number was also used to threaten Jue, who was forced to lure Aye Myat Kyi Phyu.\n\nFurthermore, Kaung Khant Kyaw was seen talking with Jue Nadi Lwin, connecting him to someone involved in the threatening incident.\n\nBut there is another important clue.\n\nPhyo Ei Zin used to call Kaung Khant Kyaw 'Panda'.","The phone records reveal that Panda was the last person to contact Phyo before her death.\n\nThe same phone number was also used to threaten Jue, who was forced to lure Aye Myat Kyi Phyu.\n\nFurthermore, Kaung Khant Kyaw was seen talking with Jue Nadi Lwin, connecting him to someone involved in the threatening incident.\n\nBut there is another important clue.\n\nPhyo Ei Zin used to call Kaung Khant Kyaw 'Panda'."),T("Panda wasn't just an unknown person.\n\nPhyo had been calling Kaung Khant Kyaw by that nickname all along.\n\nThe phone records, the threats, and the German letter finally point to the same person.\n\nKaung Khant Kyaw was Panda.","Panda wasn't just an unknown person.\n\nPhyo had been calling Kaung Khant Kyaw by that nickname all along.\n\nThe phone records, the threats, and the German letter finally point to the same person.\n\nKaung Khant Kyaw was Panda.","Panda wasn't just an unknown person.\n\nPhyo had been calling Kaung Khant Kyaw by that nickname all along.\n\nThe phone records, the threats, and the German letter finally point to the same person.\n\nKaung Khant Kyaw was Panda."));}
    }
}
