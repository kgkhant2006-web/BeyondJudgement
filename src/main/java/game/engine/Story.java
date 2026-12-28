package game.engine;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** The whole story, loaded from story/case1.json. Nothing here depends on JavaFX. */
public final class Story {
    public String start;
    public Map<String, Chr> chars = new LinkedHashMap<>();
    public Map<String, Item> items = new LinkedHashMap<>();
    public Map<String, Note> notes = new LinkedHashMap<>();
    public String reviewNeeds = "";
    public List<Text> review = new ArrayList<>();
    public Text ending;
    public List<Step> guide = new ArrayList<>();   // step-by-step hints (shown when Hints are on)
    /** id -> lines; a line is [speaker, my, en, ja]. Speaker "@" = the character that was clicked. */
    public Map<String, List<List<String>>> dialogues = new LinkedHashMap<>();
    public Map<String, Menu> menus = new LinkedHashMap<>();
    public Map<String, Scene> scenes = new LinkedHashMap<>();
    public List<Act> reviewActs = new ArrayList<>();

    public static Story load(InputStream in) {
        Story s = new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), Story.class);
        for (Map.Entry<String, Scene> e : s.scenes.entrySet()) e.getValue().id = e.getKey();
        return s;
    }

    public static final class BgRule { public String when, bg; }
    /** edge=false means the way out is a visible door (an object), so no left-edge strip is drawn. */
    public static final class Exit { public String scene, label; public Boolean edge; }

    public static final class Step { public Text text; public String done; }
    public static final class Chr { public String name, sprite, face; }

    public static final class Item {
        public Text name, desc;
        public String img;
        public List<String> big;      // large images shown when the item is inspected
        public String bigWhen;        // condition for showing 'big' (otherwise only the description)
        public String inspectWhen;    // when true, inspecting the item runs onInspect instead of the viewer (e.g. a puzzle that unlocks its note)
        public List<Act> onInspect;
        /** Drag-to-use onto this item in inventory: dragged item id -> actions. */
        public Map<String, List<Act>> drops;
    }

    public static final class Note { public Text text; public String src; public boolean phone; }

    public static final class Choice { public Text label; public String when; public List<Act> acts; }

    public static final class Option { public Text label; public String when; public List<Act> acts; public transient boolean seen; }

    public static final class Menu { public Text title; public List<Option> options; public List<Act> bye; }

    public static final class Act {
        @SerializedName("do") public String op;
        public String id, scene, item, set, clear, cond;
        @SerializedName("char") public String charId;
        public List<Act> then;
        @SerializedName("else") public List<Act> otherwise;
        public Text text;
        public List<Choice> choices;
        public List<String> img;
        public String title;                 // elevator: arrival title
        public int from, to;                 // elevator: floors
        public String front, back;           // flip: optional front/back labels
    }

    public static final class Obj {
        public String id, img, when;
        public String unlock;              // visible from the start, but dark and not clickable until this condition is true
        public boolean hidden;             // no hover label / hand cursor: the player has to find it
        public boolean button;             // drawn as a visible clickable button inside its box
        public Text label;
        @SerializedName("char") public String charId;
        public Double x, y, w, h;          // box in % of the screen (hotspots)
        public Double cx, by, size;        // sprite: centre-x %, bottom-y %, height % of the screen
        public List<Act> click;
        public Map<String, List<Act>> drops;
    }

    public static final class Scene {
        public String id, bg, music, title;
        /** Optional localized location names (my/en/ja); falls back to title when absent. */
        public Text titles;
        public String[] banner;            // optional hint card shown at the top of the screen the whole time (title line, small line)
        public String fg;                  // optional picture drawn in front of the people (desk fronts, so seated students sit behind them)
        public boolean dim, noBack;
        /** First entry cuts straight to the room (no fade or title card) so entry actions can hit at once. */
        public boolean instantFirstEnter;
        public List<BgRule> bgs;           // first rule whose condition is true replaces bg
        public Exit exit;                  // door / left-edge way out (there is no Back button)
        public List<Act> onEnter, onFirstEnter;
        public List<Obj> objects = new ArrayList<>();

        /** Location name in the chosen language, falling back to the plain title. */
        public String titleFor(String lang) {
            if (titles != null) {
                String s = titles.get(lang);
                if (s != null && !s.isBlank()) return s;
            }
            return title == null ? "" : title;
        }
    }
}
