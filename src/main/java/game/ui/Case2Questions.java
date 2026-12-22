package game.ui;

import game.engine.Text;
import game.ui.DetectiveBoardScreen.BoardQuestion;

import java.util.ArrayList;
import java.util.List;

/** Detective Board questions of case 2 (Night Express). Same board and rules as case 1; only the data differs. */
final class Case2Questions {
    private Case2Questions() {}

    private static Text T(String my, String en, String ja) { Text t = new Text(); t.my = my; t.en = en; t.ja = ja; return t; }

    static List<BoardQuestion> all() {
        List<BoardQuestion> qs = new ArrayList<>();

        qs.add(new BoardQuestion("q1_watch_1_15",
                T("နာရီက ၁ နာရီ ၁၅ မိနစ်မှာ ဘာကြောင့် ရပ်နေတာလဲ။", "Why did the watch stop at 1:15?", "なぜ時計は一時十五分で止まっているのか？"),
                List.of("watch_time", "doctor_time"),
                T("နာရီက မနက် ၁ နာရီ ၁၅ မိနစ်ကို ပြတယ်။ ဒါပေမဲ့ ဆရာဝန်က နာရီကိုမြင်တော့ သွေးခြောက်ပြီး ကိုယ်ခန္ဓာအေးနေပြီဖြစ်ကြောင်း၊ သေသူ သန်းခေါင်မတိုင်ခင် သေတာဖြစ်ကြောင်း ဝန်ခံတယ်။",
                  "The watch says 1:15 a.m. But once he saw it, the doctor admitted that the blood had already dried and the body was cold. The victim died before midnight.",
                  "時計は午前一時十五分を指している。しかし医者は、血がすでに乾き体も冷えていたこと、被害者が真夜中前に死んだことを認めた。"),
                T("နာရီကို သေပြီးနောက်မှ ၁ နာရီ ၁၅ မှာ ပြင်ထားတာ။ အချိန်လိမ်ထားတာကြောင့် လူတိုင်းရဲ့ 'ညတစ်နာရီ' အလီဘိုင်တွေက ဘာအဓိပ္ပါယ်မှမရှိဘူး။",
                  "The watch was set to 1:15 after he was already dead. The time was faked, so everyone's 'one o'clock' alibi means nothing.",
                  "時計は死後に一時十五分へ合わされた。時刻は偽装されたのだから、皆の『一時のアリバイ』は何の意味も持たない。")));

        qs.add(new BoardQuestion("q2_no_intruder",
                T("အပြင်ကလူက လူသတ်သွားတာလား။", "Did an intruder murder U Kyaw Zin?", "侵入者がウー・チョーズィンを殺したのか？"),
                List.of("footprints", "outside_untouched", "st_aungmyo"),
                T("ရွှံ့ဘွတ်ဖိနပ်ရာတွေက နောက်တံခါးကနေ စားသောက်ခန်းတွဲကို ဝင်သွားတယ်။ ဒါပေမဲ့ တံခါးအောက်က မြေပြင်မှာ ခြေရာမရှိဘူး။ ရထားမှူးက ညဆယ်နာရီမှာ တံခါးအားလုံးကို သော့ခတ်ခဲ့ပြီး တံခါးက အတွင်းကနေ ဖွင့်ထားတာ။",
                  "Muddy boot prints lead from the rear door into the dining car. But the ground below the door has no prints at all. The conductor locked every door at ten, and the bolt was drawn back from the inside.",
                  "泥のブーツの跡は後部ドアから食堂車へ続く。だがドアの下の地面には足跡がない。車掌は十時にすべての扉に鍵をかけ、かんぬきは内側から外されていた。"),
                T("အပြင်ကလူ မရှိခဲ့ဘူး။ ခြေရာတွေကို ရထားထဲမှာတင် တမင်လုပ်ထားတာ။ လူသတ်သမားက ရထားထဲက ခရီးသည်တစ်ယောက်ယောက်ပဲ။",
                  "There was no intruder. The boot prints were made inside the train on purpose. The killer is one of the passengers.",
                  "侵入者はいなかった。ブーツの跡は列車の中でわざと付けられた。犯人は乗客の中にいる。")));

        qs.add(new BoardQuestion("q3_woman_in_red",
                T("အနီရောင်ကီမိုနိုနဲ့ မိန်းမက ဘယ်သူလဲ။", "Who was the woman in the red kimono?", "赤い着物の女は誰だったのか？"),
                List.of("st_hla", "kimono_note", "hla_handkerchief"),
                T("ဒေါ်ခင်လှက အနီရောင်ကီမိုနိုနဲ့ မိန်းမကို မြင်တယ်လို့ ပြောတယ်။ ကီမိုနိုက အိပ်ရာအောက်မှာ ဝှက်ထားပြီး အနားစွန်းစိုပေမဲ့ ရွှံ့မပေဘူး။ H လက်ကိုင်ပဝါကလည်း သူ့ဟာ၊ သူက သေသူ့အခန်းထဲ ညဆယ်နာရီမှာ ရောက်ခဲ့တယ်။",
                  "Daw Khin Hla claims she saw a woman in a red kimono. The kimono was hidden under the bed: wet at the hem, but without any mud. The H handkerchief is hers, and she had been in the victim's room at ten.",
                  "ダウ・キンフラは赤い着物の女を見たと言う。着物はベッドの下に隠され、裾は濡れているが泥はない。Hのハンカチは彼女のもので、彼女は十時に被害者の部屋にいた。"),
                T("အနီရောင်ကီမိုနိုနဲ့ မိန်းမဆိုတာ မရှိခဲ့ဘူး။ ဒေါ်ခင်လှ တီထွင်လိုက်တာ၊ ကီမိုနိုကို တမင်ထားခဲ့တာ။ မိန်းမတစ်ယောက်ကို လူသတ်သမားလို့ ထင်စေချင်တာပါ။",
                  "There was no woman in red. Daw Khin Hla invented her, and the kimono was planted so that we would hunt a woman who never existed.",
                  "赤い着物の女など存在しなかった。ダウ・キンフラが作り出し、着物は仕込まれた。存在しない女を追わせるために。")));

        qs.add(new BoardQuestion("q4_who_killed",
                T("ဦးကျော်ဇင်ကို ဘယ်သူ သတ်တာလဲ။", "Who killed U Kyaw Zin?", "ウー・チョーズィンを殺したのは誰か？"),
                List.of("many_hands", "clipping_note", "hla_grandmother", "thiri_nanny", "minthant_father", "nilar_godmother"),
                T("ဒဏ်ရာ ၁၂ ခုက လက်တစ်ဖက်တည်းနဲ့ မဟုတ်ဘူး။ ဦးကျော်ဇင်က ကလေးမလေး မြမြကို သတ်ခဲ့ပြီး တရားရုံးက လွှတ်လိုက်တယ်။ ဒေါ်ခင်လှက အဘွား၊ မသီရိဝင်းက ကလေးထိန်း၊ ဒေါ်နီလာအေးက godmother၊ ကိုမင်းသန့်ရဲ့အဖေက ရှုံးခဲ့တဲ့ ရှေ့နေ။",
                  "Twelve wounds, and not from one hand. U Kyaw Zin caused little Mya Mya's death and the court let him go. Daw Khin Hla is her grandmother, Ma Thiri her nanny, Daw Nilar her godmother, and Ko Min Thant's father was the prosecutor who lost.",
                  "十二の傷は一人の手によるものではない。ウー・チョーズィンは少女ミャミャを死なせ、法廷は彼を放免した。ダウ・キンフラは祖母、ティリは子守、ニラは名付け親、ミンタンの父は敗れた検事。"),
                T("လူသတ်သမားက တစ်ယောက်မဟုတ်ဘူး။ ကလေးမလေးကို ချစ်ခဲ့သူတွေ အားလုံးပါ။ ဆရာဝန်နဲ့ ရထားမှူးလည်း ဒီလူတွေနဲ့ ပူးပေါင်းခဲ့တယ်။ တရားရုံးမပေးတဲ့ စီရင်ချက်ကို သူတို့ကိုယ်တိုင် ချလိုက်တာ။",
                  "There is not one killer. Everyone who loved the little girl struck together, and the doctor and the conductor helped them. They delivered the verdict the court refused to give.",
                  "犯人は一人ではない。少女を愛した者たち全員が共に刺した。医者と車掌も加担している。法廷が下さなかった評決を、彼ら自身が下したのだ。")));
        return qs;
    }
}
