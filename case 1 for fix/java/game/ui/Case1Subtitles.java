package game.ui;

/**
 * Subtitle cues for {@code video/Case 1 final intro [3DA95E2].mp4} (the 52.8 s final cut).
 *
 * <p>All start times are on the ORIGINAL video timeline, in seconds. They are compared
 * directly with {@code MediaPlayer.currentTimeProperty()}, which reports media time and is
 * therefore unaffected by the playback rate ({@code setRate}) — timestamps are never
 * scaled by the rate.</p>
 *
 * <p>Text is reproduced exactly as supplied; do not translate or shorten it here.</p>
 */
final class Case1Subtitles {
    private Case1Subtitles() { }

    /** Cue start times (seconds), ascending. A cue runs until the next one starts. */
    static final double[] START = {7.8, 12.1, 15.2, 18.0, 22.2, 25.3, 28.3, 31.5, 35.5};
    static final double[] END = {11.9, 15.0, 17.8, 22.0, 25.1, 28.1, 31.3, 35.3, 44.2};
    /** Lines[cue][0 = Myanmar, 1 = English, 2 = Japanese]. */
    static final String[][] LINES = {
        {
            "ကျောင်းပွဲတော်နေ့တစ်နေ့မှာ... လူတိုင်းဟာ ပျော်ရွှင်စရာအချိန်တွေကို ဖြတ်သန်းနေခဲ့ကြတယ်။",
            "On the day of the school festival, everyone was enjoying a moment of happiness.",
            "学園祭の日、誰もが楽しいひとときを過ごしていた。"
        },
        {
            "ဒါပေမဲ့... အဲဒီပျော်ရွှင်မှုတွေအောက်မှာ မမြင်ရတဲ့ ပဋိပက္ခတစ်ခု ရှိနေခဲ့တယ်။",
            "But beneath all that happiness, a hidden conflict was unfolding.",
            "しかし、その幸せの裏では、ある争いが起きていた。"
        },
        {
            "စိတ်မကောင်းဖြစ်နေတဲ့ သူမဟာ သူငယ်ချင်းတွေဆီမှာ ရင်ဖွင့်ခဲ့တယ်။",
            "Heartbroken, she turned to her friends for comfort.",
            "悲しみに暮れた彼女は、友人たちに悩みを打ち明けた。"
        },
        {
            "သူမသူငယ်ချင်းနဲ့ အပြင်သွားဖို့ တိုင်ပင်နေတုန်း သူငယ်ချင်းက “ကျောင်းမှာစောင့်နေ၊ ငါလာခေါ်မယ်” လို့ ပြောခဲ့တယ်။",
            "While planning to go out together, her friend said, “Wait for me at school. I’ll come and get you.”",
            "一緒に出かける相談中、友達は「学校で待っていて。迎えに来るから」と言った。"
        },
        {
            "တစ်ယောက်ပြီးတစ်ယောက် ပြန်သွားကြပြီးနောက်... ကျောင်းဝင်းဟာ တဖြည်းဖြည်း တိတ်ဆိတ်လာခဲ့တယ်။",
            "As everyone began to leave, the school grounds slowly fell silent.",
            "人々が一人、また一人と帰り、校内は次第に静まり返っていった。"
        },
        {
            "နောက်ဆုံးမှာတော့... သူမဟာ အိမ်သာဘက်ကို တစ်ယောက်တည်း ထွက်လာခဲ့တယ်။",
            "Eventually, she made her way to the restroom alone.",
            "やがて彼女は、一人でトイレへと向かった。"
        },
        {
            "ဒါပေမဲ့... အဲဒီနေရာမှာ သူမကို စောင့်ကြိုနေသူတစ်ယောက် ရှိနေခဲ့တယ်။",
            "But someone was waiting for her in the shadows.",
            "しかし、そこには彼女を待ち受ける何者かがいた。"
        },
        {
            "အဲဒီအချိန်မှာ... သူမရဲ့ သူငယ်ချင်းတစ်ယောက်ကတော့ ဘာမှမသိဘဲ ရှိနေခဲ့တယ်။",
            "Meanwhile, one of her friends remained unaware of what had happened.",
            "その頃、彼女の友人の一人は、何も知らずにいた。"
        },
        {
            "တကယ်တော့... ဒီပွဲတော်ဟာ ဘယ်သူမှ မမျှော်လင့်ထားတဲ့ အဖြစ်ဆိုးတစ်ခုရဲ့ အစဖြစ်လာခဲ့တယ်။",
            "In fact, the festival became the beginning of a tragedy no one had expected.",
            "実は、その学園祭は誰も予想していなかった悲劇の始まりとなった。"
        }
    };


    /** Column index for a Settings.lang value: my -> 0, ja -> 2, anything else -> English. */
    static int langIndex(String lang) {
        if ("my".equals(lang)) return 0;
        if ("ja".equals(lang)) return 2;
        return 1;
    }

    /** Index of the cue visible at the given video time (seconds), or -1 before the first cue. */
    static int indexAt(double seconds) {

        for (int i = 0; i < START.length; i++) {
            if (seconds >= START[i] && seconds < END[i]){
            return i;
            }
        }
        return -1;
    }
}
