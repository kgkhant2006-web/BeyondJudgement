package game.engine;

import java.util.ArrayList;
import java.util.List;

/** Runs the story actions ("do": dialogue / give / note / goto ...) one after another. */
public final class Runner {
    public final Story story;
    public final GameState st;
    private final Ui ui;
    private boolean busy;

    public Runner(Story story, GameState st, Ui ui) { this.story = story; this.st = st; this.ui = ui; }

    /** Language chosen in Settings (toasts follow it too). */
    private static String lang() {
        game.ui.Settings s = game.ui.Session.settings;
        return s == null || s.lang == null ? "en" : s.lang;
    }
    private static String L(String my, String en, String ja) {
        String l = lang();
        return "my".equals(l) ? my : "ja".equals(l) ? ja : en;
    }

    public boolean busy() { return busy; }

    // ---------------------------------------------------------------- scenes
    public void startNewGame() { goScene(story.start, () -> { }); }

    /** Show the saved scene again without replaying its first-visit actions. */
    public void resume() {
        if (st.scene == null || !story.scenes.containsKey(st.scene)) { st.history.clear(); st.scene = null; startNewGame(); return; }
        Story.Scene sc = story.scenes.get(st.scene);
        ui.transition(() -> { returnUnfinishedEvidence(); retireFinishedEvidence(); ui.sceneChanged(sc); }, () -> { });
    }

    /** A save from an older version may have used up evidence that still has someone to be shown to. */
    private void returnUnfinishedEvidence() {
        st.used.removeIf(id -> {
            Story.Item it = story.items.get(id);
            return it != null && it.usedOn != null && !shownToAll(id, it);
        });
    }

    /** Once the story says the chapter's evidence is complete, file what is left out of the item bar. */
    private boolean retireFinishedEvidence() {
        String when = story.evidenceDoneWhen;
        return when != null && !when.isBlank() && st.eval(when) && st.used.addAll(st.inventory);
    }

    private boolean shownToAll(String item, Story.Item it) {
        for (String c : it.usedOn) if (!st.flags.contains("shown_" + item + "_" + c)) return false;
        return true;
    }

    /** The way out of the current room (a door or the left-edge strip). There is no Back button. */
    public boolean leave() {
        if (busy) return false;
        Story.Scene cur = story.scenes.get(st.scene);
        if (cur == null || cur.exit == null || cur.exit.scene == null) return false;
        ui.sfx("click");
        busy = true;
        goScene(cur.exit.scene, () -> { busy = false; ui.refresh(); });
        return true;
    }

    public boolean canLeave() {
        Story.Scene cur = story.scenes.get(st.scene);
        return cur != null && cur.exit != null && cur.exit.scene != null;
    }

    /** Picture of the scene right now: the first background rule that matches, else the normal one. */
    public String bgOf(Story.Scene sc) {
        if (sc.bgs != null) for (Story.BgRule r : sc.bgs) if (st.eval(r.when)) return r.bg;
        return sc.bg;
    }

    private void goScene(String id, Runnable done) {
        if (!story.scenes.containsKey(id)) { ui.toast(L("မတွေ့ရှိသော နေရာ: ", "Missing scene: ", "シーンが見つかりません: ") + id); done.run(); return; }
        final List<Story.Act>[] entry = new List[1];
        Runnable swap = () -> entry[0] = beginScene(id);
        Runnable after = () -> run(entry[0], null, done);
        if (id.equals(st.scene)) {
            // Same-room refresh (e.g. the picture changes after an item is taken): no blackout, no door sound.
            swap.run();
            after.run();
        } else if (story.scenes.get(id).instantFirstEnter && !st.visited.contains(id)) {
            ui.instantTransition(swap, after);   // cut straight in so a first-entry scare hits on the click
        } else {
            ui.transition(swap, after);     // fade out, load the room behind black, title + fade in, then entry actions
        }
    }

    /** Switches to the scene and returns its entry actions (not yet run). */
    private List<Story.Act> beginScene(String id) {
        Story.Scene sc = story.scenes.get(id);
        if (sc == null) return null;
        boolean first = st.visited.add(id);
        st.moveTo(id);
        ui.sceneChanged(sc);
        List<Story.Act> entry = new ArrayList<>();
        if (first && sc.onFirstEnter != null) entry.addAll(sc.onFirstEnter);
        if (sc.onEnter != null) entry.addAll(sc.onEnter);
        return entry;
    }

    // ---------------------------------------------------------------- player input
    public boolean visible(Story.Obj o) { return st.eval(o.when); }

    /** False while the player has not yet found out who this person is. */
    public boolean unlocked(Story.Obj o) { return o.unlock == null || st.eval(o.unlock); }

    public void click(Story.Obj o) {
        if (busy) return;
        if (!unlocked(o)) { ui.toast(L("ဒီလူကို အခုထိ မသိသေးပါ။", "You don't know who this is yet.", "まだこの人物の正体は分かっていない。")); return; }
        if (o.click == null) return;
        runTop(o.click, o.charId);
    }

    /** Returns true when the object accepts this item. */
    /** Run a list of actions from outside the runner (item inspect hooks). */
    public void runActs(List<Story.Act> acts) { runTop(acts, null); }

    public boolean drop(Story.Obj o, String item) {
        if (busy || !unlocked(o) || o.drops == null || !o.drops.containsKey(item)) return false;
        runTop(o.drops.get(item), o.charId);
        return true;
    }

    /** Returns true when an inventory item (target) accepts another item dragged onto it. */
    public boolean dropItem(String target, String item) {
        if (busy || target == null) return false;
        Story.Item t = story.items.get(target);
        if (t == null || t.drops == null || !t.drops.containsKey(item)) return false;
        runTop(t.drops.get(item), null);
        return true;
    }

    public boolean reviewReady() { return st.eval(story.reviewNeeds); }

    public void startReview() {
        if (!reviewReady()) return;
        runTop(story.reviewActs, null);
    }

    private void runTop(List<Story.Act> acts, String charId) {
        busy = true;
        run(acts, charId, () -> {
            busy = false;
            if (retireFinishedEvidence()) {
                ui.toast(L("ကျန်သက်သေခံပစ္စည်းများကို မှတ်စုစာအုပ်တွင် သိမ်းပြီးပါပြီ", "Remaining evidence filed in the notebook", "残りの証拠はノートに整理しました"));
            }
            ui.refresh();
        });
    }

    // ---------------------------------------------------------------- the interpreter
    private void run(List<Story.Act> acts, String ctx, Runnable done) {
        if (acts == null || acts.isEmpty()) { done.run(); return; }
        step(acts, 0, ctx, done);
    }

    private void step(List<Story.Act> acts, int i, String ctx, Runnable done) {
        if (i >= acts.size()) { done.run(); return; }
        Story.Act a = acts.get(i);
        Runnable next = () -> step(acts, i + 1, ctx, done);
        String who = a.charId != null ? a.charId : ctx;
        switch (a.op) {
            case "dialogue" -> {
                List<List<String>> raw = story.dialogues.get(a.id);
                if (raw == null) { ui.toast(L("မတွေ့ရှိသော စကားပြောမှု: ", "Missing dialogue: ", "会話が見つかりません: ") + a.id); next.run(); return; }
                List<Ui.Line> lines = new ArrayList<>();
                for (List<String> r : raw) {
                    String spk = "@".equals(r.get(0)) ? (who == null ? "detective" : who) : r.get(0);
                    Text t = new Text(); t.my = r.get(1); t.en = r.get(2); t.ja = r.get(3);
                    lines.add(new Ui.Line(spk, t, r.size() > 4 && !r.get(4).isEmpty() ? r.get(4) : null));
                }
                ui.dialogue(a.id, lines, next);
            }
            case "menu" -> runMenu(a.id, who, next);
            case "choice" -> {
                List<Story.Choice> vis = new ArrayList<>();
                for (Story.Choice c : a.choices) if (st.eval(c.when)) vis.add(c);
                ui.choice(vis, idx -> run(vis.get(idx).acts, who, next));
            }
            case "goto" -> goScene(a.scene, next);
            case "scare" -> ui.scare(a.id, next);
            case "elevator" -> {
                Story.Scene target = story.scenes.get(a.scene);
                @SuppressWarnings("unchecked") List<Story.Act>[] entry = new List[1];
                ui.elevator(a.from, a.to, target == null ? "" : target.titleFor(lang()), () -> entry[0] = beginScene(a.scene), () -> run(entry[0], null, next));
            }
            case "use" -> { st.used.add(a.item); next.run(); }
            case "shown" -> {
                st.flags.add("shown_" + a.item + "_" + who);
                Story.Item it = story.items.get(a.item);
                if (it != null && it.usedOn != null && shownToAll(a.item, it) && st.used.add(a.item)) {
                    String name = it.name != null ? it.name.get(lang()) : a.item;
                    ui.toast(L("သက်သေခံပစ္စည်း အသုံးပြုပြီးပါပြီ: ", "Evidence used up: ", "証拠を使い切った: ") + name);
                }
                ui.refresh();
                next.run();
            }
            case "give" -> {
                if (st.inventory.add(a.item)) {
                    Story.Item it = story.items.get(a.item);
                    ui.toast(L("လက်ခံရရှိသည်: ", "Received: ", "入手: ")
                            + (it != null && it.name != null ? it.name.get(lang()) : a.item));
                    ui.sfx("evidence");
                }
                ui.refresh();
                next.run();
            }
            case "remove" -> { st.inventory.remove(a.item); ui.refresh(); next.run(); }
            case "note" -> {
                String noteId = a.id != null ? a.id : a.item;
                if (noteId != null && !st.notes.containsKey(noteId)) {
                    st.notes.put(noteId, false);
                    ui.toast(L("မှတ်စုစာအုပ် အပ်ဒိတ်ဖြစ်ပြီ", "Notebook updated", "ノートを更新しました"));
                    ui.sfx("page");
                }
                ui.refresh();
                next.run();
            }
            case "flag" -> {
                if (a.set != null) st.flags.add(a.set);
                if (a.clear != null) st.flags.remove(a.clear);
                next.run();
            }
            case "toast" -> { ui.toast(a.text == null ? "" : a.text.get(lang())); next.run(); }
            case "popup" -> ui.popup(a.heading == null ? "" : a.heading.get(lang()), a.text == null ? "" : a.text.get(lang()), next);
            case "show" -> ui.show(a.img, a.text, next);
            case "flip" -> ui.flip(a.img == null || a.img.isEmpty() ? null : a.img.get(0), a.text, next);
            case "if" -> run(st.eval(a.cond) ? a.then : a.otherwise, who, next);
            case "sfx" -> { ui.sfx(a.id); next.run(); }
            case "puzzle" -> ui.puzzle(a.id, ok -> {
                if (ok) run(a.then, who, next); else done.run();
            });
            case "ending" -> { st.flags.add("case_done"); ui.ending(); }
            default -> { ui.toast(L("မသိသော လုပ်ဆောင်ချက်: ", "Unknown action: ", "不明なアクション: ") + a.op); next.run(); }
        }
    }

    private void runMenu(String id, String ctx, Runnable done) {
        Story.Menu m = story.menus.get(id);
        if (m == null) { ui.toast(L("မတွေ့ရှိသော ရွေးချယ်စရာ: ", "Missing menu: ", "メニューが見つかりません: ") + id); done.run(); return; }
        List<Story.Option> vis = new ArrayList<>();
        for (int i = 0; i < m.options.size(); i++) {
            Story.Option o = m.options.get(i);
            o.seen = st.asked.contains(id + ":" + i);
            if (st.eval(o.when)) vis.add(o);
        }
        ui.menu(m, vis, idx -> {
            if (idx < 0) { run(m.bye, ctx, done); return; }
            st.asked.add(id + ":" + m.options.indexOf(vis.get(idx)));
            run(vis.get(idx).acts, ctx, () -> runMenu(id, ctx, done));
        });
    }

    /** True when every option this person can offer right now was already asked (used to darken the character). */
    public boolean menuDone(String id) {
        Story.Menu m = story.menus.get(id);
        if (m == null || m.options == null) return false;
        int shown = 0;
        for (int i = 0; i < m.options.size(); i++) {
            if (!st.eval(m.options.get(i).when)) continue;
            shown++;
            if (!st.asked.contains(id + ":" + i)) return false;
        }
        return shown > 0;
    }
}
