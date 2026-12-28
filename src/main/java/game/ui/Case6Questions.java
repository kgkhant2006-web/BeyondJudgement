package game.ui;

import game.engine.Text;

import java.util.ArrayList;
import java.util.List;

/** Deduction-board questions for Case 6: The Borrowed Promise. */
final class Case6Questions {
    private Case6Questions() {}

    private static Text T(String en, String my) {
        Text t = new Text();
        t.en = en;
        t.my = my;
        t.ja = "";
        return t;
    }

    static List<DetectiveBoardScreen.BoardQuestion> all() {
        List<DetectiveBoardScreen.BoardQuestion> qs = new ArrayList<>();
        qs.add(new DetectiveBoardScreen.BoardQuestion("c6_q1_accusation",
                T("What was misleading about the accusation?", "စွပ်စွဲချက်တွင် မည်သည်က လှည့်စားသနည်း။"),
                List.of("c6_private", "c6_reason"),
                T("Her own note books a meeting with a note-taker, and he came to check a property agreement.",
                        "သူမမှတ်စုတွင် မှတ်တမ်းယူသူပါ ချိန်းဆိုမှုဖြစ်ပြီး သူက အိမ်ခြံစာချုပ် စစ်ရန် လာသည်။"),
                T("A working meeting about the foundation's house was retold as a private affair.",
                        "ဖောင်ဒေးရှင်းအိမ်ဆိုင်ရာ အလုပ်တွေ့ဆုံမှုကို ကိုယ်ရေးကိစ္စအဖြစ် ပြောင်းပြောသည်။")));
        qs.add(new DetectiveBoardScreen.BoardQuestion("c6_q2_photo",
                T("What does the original photograph establish?", "မူရင်းဓာတ်ပုံက မည်သည်ကို သက်သေပြသနည်း။"),
                List.of("c6_log", "c6_crop"),
                T("The original holds three people at 19:41; the print cuts one away and says 22:15.",
                        "မူရင်းတွင် ၁၉:၄၁ ၌ လူ ၃ ဦး။ ဖြန့်ပုံက တစ်ဦးဖြတ်ပြီး ၂၂:၁၅ ဟု ပြ။"),
                T("A real photograph was made to lie by cutting a person out and changing its time.",
                        "အစစ်ဓာတ်ပုံကို လူဖြတ်၊ အချိန်ပြောင်း၍ လိမ်စေသည်။")));
        qs.add(new DetectiveBoardScreen.BoardQuestion("c6_q3_timeline",
                T("Which timeline contradiction matters most?", "မည်သည့်အချိန် ဆန့်ကျင်ချက်က အရေးကြီးဆုံးနည်း။"),
                List.of("c6_claim", "c6_out"),
                T("The letter keeps them together until after ten; he signed out at 9:10.",
                        "စာက ၁၀ နာရီကျော်အထိဟု ဆိုသော်လည်း သူက ၉:၁၀ တွင် ထွက်သည်။"),
                T("The letter describes an hour that never happened.",
                        "စာပါ အချိန်ကာလသည် မရှိခဲ့ပါ။")));
        qs.add(new DetectiveBoardScreen.BoardQuestion("c6_q4_property",
                T("Why was the property agreement important?", "အိမ်ခြံစာချုပ် ဘာကြောင့် အရေးကြီးသနည်း။"),
                List.of("c6_clause", "c6_corr"),
                T("A clause drafted on 2 March, and a letter of 14 March waiting for her signature.",
                        "မတ် ၂ ရေးသော အပိုဒ်နှင့် သူမလက်မှတ် စောင့်သော မတ် ၁၄ စာ။"),
                T("The accusation existed to move the house: resigning over conduct triggers the transfer.",
                        "အိမ်လွှဲရန် စွပ်စွဲချက် ရှိသည်။ အကျင့်ကြောင့် နုတ်ထွက်လျှင် လွှဲပြောင်းမည်။")));
        qs.add(new DetectiveBoardScreen.BoardQuestion("c6_q5_culprit",
                T("Who was responsible for manipulating the situation?", "အခြေအနေကို ကြိုးကိုင်သူ မည်သူနည်း။"),
                List.of("c6_draft", "c6_mz_hand", "c6_promise"),
                T("The draft is in Min Zaw's hand, and Thandar says he asked for the files on a promise of marriage.",
                        "မူကြမ်းမှာ မင်းဇော်လက်ရေးဖြစ်ပြီး လက်ထပ်မည့်ကတိဖြင့် ဖိုင်တောင်းသည်ဟု သန္တာ ဆိုသည်။"),
                T("Ko Min Zaw used a borrowed promise to get the records, wrote the story, and meant to gain the house.",
                        "ကိုမင်းဇော်သည် ကတိဖြင့် မှတ်တမ်းယူ၊ ဇာတ်လမ်းရေး၊ အိမ်ကို ရယူရန် ရည်ရွယ်သည်။")));
        return qs;
    }
}
