package game.ui;

import game.engine.Text;
import game.ui.DetectiveBoardScreen.BoardQuestion;

import java.util.ArrayList;
import java.util.List;

/** Detective Board questions of case 7 (The Price of a Lie). Same board and rules as case 1; only the data differs. */
final class Case7Questions {
    private Case7Questions() {}

    private static Text T(String en, String my) { Text t = new Text(); t.en = en; t.my = my; t.ja = ""; return t; }

    static List<BoardQuestion> all() {
        List<BoardQuestion> qs = new ArrayList<>();

        qs.add(new BoardQuestion("c7_q1_accused",
                T("Who was falsely accused?", "မည်သူ မဟုတ်မမှန် စွပ်စွဲခံရသနည်း။"),
                List.of("c7_deny", "c7_statements"),
                T("Ko Nyan Lin: he denies it, and he had left before the hour he is accused of.", "ကိုဉာဏ်လင်း - သူငြင်းဆိုပြီး စွပ်စွဲသောအချိန်မတိုင်မီ ထွက်သွားပြီ။"),
                T("Ko Nyan Lin was falsely accused of leaking the manuscript.", "ကိုဉာဏ်လင်း စာမူပေါက်ကြားမှုဖြင့် မဟုတ်မမှန် စွပ်စွဲခံရသည်။")));

        qs.add(new BoardQuestion("c7_q2_manipulated",
                T("What was manipulated?", "မည်သည်ကို ကိုင်တွယ်ပြောင်းလဲခဲ့သနည်း။"),
                List.of("c7_mismatch", "c7_history"),
                T("The meeting record and the agreement copy both differ from what really happened.", "အစည်းအဝေးစာရင်းနှင့် စာချုပ်မိတ္တူ နှစ်ခုလုံး အမှန်နှင့် ကွဲလွဲသည်။"),
                T("Company records and the documents that support them were manipulated.", "ကုမ္ပဏီမှတ်တမ်းနှင့် ထောက်ခံစာရွက်များ ပြောင်းလဲခံရသည်။")));

        qs.add(new BoardQuestion("c7_q3_convincing",
                T("Why did the accusation appear convincing?", "စွပ်စွဲချက်က ဘာကြောင့် ယုံစရာဖြစ်သနည်း။"),
                List.of("c7_access", "c7_revised"),
                T("The book and the papers were real; times were written over and copies retyped.", "စာအုပ်နှင့်စာရွက်များ အစစ်ဖြစ်ပြီး အချိန်ထပ်ရေး၊ မိတ္တူပြန်ရိုက်ထားသည်။"),
                T("Real records were selectively altered and shown in a misleading context.", "အစစ်မှတ်တမ်းများကို ရွေးပြင်ပြီး လှည့်စားသော အခြေအနေဖြင့် ပြသည်။")));

        qs.add(new BoardQuestion("c7_q4_concealed",
                T("What was being concealed?", "မည်သည်ကို ဖုံးကွယ်ထားသနည်း။"),
                List.of("c7_concern", "c7_practice"),
                T("His notes match the stamped original: money to the director, no board signature.", "သူ့မှတ်စုသည် တံဆိပ်ပါမူရင်းနှင့် ကိုက်သည် - ငွေက ညွှန်ကြားရေးမှူးဆီ၊ ဘုတ်လက်မှတ်မပါ။"),
                T("An unauthorized commercial agreement over the confidential manuscript.", "လျှို့ဝှက်စာမူအပေါ် ခွင့်ပြုချက်မရှိသော စီးပွားရေးစာချုပ်။")));

        qs.add(new BoardQuestion("c7_q5_culprit",
                T("Who orchestrated the false accusation?", "မဟုတ်မမှန် စွပ်စွဲချက်ကို မည်သူ စီစဉ်သနည်း။"),
                List.of("c7_instructed", "c7_copy3", "c7_early"),
                T("He ordered the retyping, took Copy 3 himself, and named it before anyone could know.", "ပြန်ရိုက်ခိုင်း၊ မိတ္တူ ၃ ကိုယ်တိုင်ယူ၊ ဘယ်သူမှမသိခင် နံပါတ်ရေးသည်။"),
                T("U Kyaw Zin orchestrated the accusation to hide his own agreement.", "ဦးကျော်ဇင် သူ့စာချုပ်ကို ဖုံးရန် စွပ်စွဲချက်ကို စီစဉ်သည်။")));
        return qs;
    }
}
