package game.ui;

import game.engine.Text;

import java.util.ArrayList;
import java.util.List;

/** Deduction-board questions for Case 5: The Second Precept. */
final class Case5Questions {
    private Case5Questions() {}

    private static Text T(String en, String my) {
        Text t = new Text();
        t.en = en;
        t.my = my;
        t.ja = "";
        return t;
    }

    static List<DetectiveBoardScreen.BoardQuestion> all() {
        List<DetectiveBoardScreen.BoardQuestion> qs = new ArrayList<>();
        qs.add(new DetectiveBoardScreen.BoardQuestion("c5_q1_who",
                T("Who moved the painting?", "ပန်းချီကားကို ဘယ်သူ ရွှေ့ခဲ့သလဲ။"),
                List.of("c5_record7", "c5_handles"),
                T("Only the curator lists the pictures, and a new line for a covered frame is in his writing.",
                        "စာရင်းကို ပြခန်းမှူးသာ ရေးသည်။ အဖုံးအုပ်ဘောင်အကြောင်း စာကြောင်းသစ်မှာ သူ့လက်ရေးဖြစ်သည်။"),
                T("Ko Thura is the one who put the covered frame, and what was inside it, on Monday's list.",
                        "အဖုံးအုပ်ဘောင်နှင့် အထဲကအရာကို တနင်္လာစာရင်းတွင် ထည့်သူမှာ ကိုသူရ ဖြစ်သည်။")));
        qs.add(new DetectiveBoardScreen.BoardQuestion("c5_q2_how",
                T("How did it disappear?", "ဘယ်လို ပျောက်သွားသလဲ။"),
                List.of("c5_seal_cut", "c5_turnbuttons", "c5_found"),
                T("The seal was slit, eight buttons turned, and the canvas found under a sheet in storage.",
                        "တံဆိပ်ခွဲ၊ ကလစ် ၈ ခုလှည့်ပြီး ကင်ဗတ်ကို သိုလှောင်ခန်း အဖုံးအောက်တွင် တွေ့သည်။"),
                T("It was lifted out on its stretcher and carried next door. It never left the building.",
                        "ဘောင်ခံနှင့်တကွ မ၍ ဘေးခန်းသို့ ရွှေ့ခြင်းသာ။ အဆောက်အအုံက မထွက်ခဲ့။")));
        qs.add(new DetectiveBoardScreen.BoardQuestion("c5_q3_chance",
                T("What gave the opportunity?", "အခွင့်အရေး ဘယ်က ရသလဲ။"),
                List.of("c5_guard_absent", "c5_cctv_all"),
                T("The guard was away from 8:10 to 8:40, and the camera shows only the curator left to go afterwards.",
                        "အစောင့် ၈:၁၀ မှ ၈:၄၀ မရှိ။ ထို့နောက် ထွက်သူမှာ ပြခန်းမှူးသာ ဖြစ်ကြောင်း ကင်မရာ ပြသည်။"),
                T("For half an hour Ko Thura was alone inside with the painting.",
                        "နာရီဝက်ကြာ ကိုသူရသည် ကားနှင့် တစ်ယောက်တည်း ရှိခဲ့သည်။")));
        qs.add(new DetectiveBoardScreen.BoardQuestion("c5_q4_when",
                T("When did it disappear?", "ဘယ်အချိန်တွင် ပျောက်သလဲ။"),
                List.of("c5_round8", "c5_timeline"),
                T("It was on the wall at 8:00; by 8:25 a covered frame was already being listed.",
                        "၈:၀၀ တွင် နံရံပေါ် ရှိသေးပြီး ၈:၂၅ တွင် အဖုံးအုပ်ဘောင် စာရင်းဝင်နေပြီ။"),
                T("It came off the wall after the eight o'clock round, while the guard was out, before 8:25.",
                        "၈ နာရီ လှည့်ကင်းပြီးနောက်၊ အစောင့်မရှိချိန်၊ ၈:၂၅ မတိုင်မီ ဖြုတ်ခဲ့သည်။")));
        qs.add(new DetectiveBoardScreen.BoardQuestion("c5_q5_why",
                T("Why was it taken?", "ဘာကြောင့် ယူခဲ့သလဲ။"),
                List.of("c5_letter", "c5_thura_offer"),
                T("A buyer offers 450 lakhs, and Thura had already tried to sell the picture to pay debts.",
                        "ဝယ်သူက သိန်း ၄၅၀ ကမ်းလှမ်းပြီး သူရက အကြွေးဆပ်ရန် အရင်ကပင် ရောင်းဖို့ ကြိုးစားဖူးသည်။"),
                T("He took it for money, meaning the gallery to believe it was gone until it left in Monday's van.",
                        "ငွေအတွက် ယူသည်။ တနင်္လာကားနှင့် ထွက်သည်အထိ ပျောက်ပြီဟု ထင်စေရန် ရည်ရွယ်သည်။")));
        qs.add(new DetectiveBoardScreen.BoardQuestion("c5_q6_lie",
                T("What proves his story false?", "သူ့စကား မမှန်ကြောင်း ဘာက ပြသလဲ။"),
                List.of("c5_statement", "c5_register_blank", "c5_cctv_all"),
                T("He says he left at eight. At 8:10 his 'out' line was empty, and the camera shows him leaving at 8:42.",
                        "၈ နာရီ ပြန်သည်ဟု ဆိုသည်။ ၈:၁၀ တွင် ထွက်ကွက် ဗလာဖြစ်ပြီး ကင်မရာက ၈:၄၂ တွင် ထွက်သည်ကို ပြသည်။"),
                T("He wrote a false time to stand outside the half hour in which the painting moved.",
                        "ကားရွေ့သည့် နာရီဝက် ပြင်ပတွင် ရှိဟန်ဆောင်ရန် အချိန်မှား ရေးခဲ့သည်။")));
        return qs;
    }
}
