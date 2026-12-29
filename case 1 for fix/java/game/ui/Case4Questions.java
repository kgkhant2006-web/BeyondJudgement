package game.ui;

import game.engine.Text;

import java.util.ArrayList;
import java.util.List;

/** Deduction-board questions for Case 4: The First Death. */
final class Case4Questions {
    private Case4Questions() {}

    private static Text T(String en, String my) {
        Text t = new Text();
        t.en = en;
        t.my = my;
        t.ja = "";
        return t;
    }

    static List<DetectiveBoardScreen.BoardQuestion> all() {
        List<DetectiveBoardScreen.BoardQuestion> qs = new ArrayList<>();
        qs.add(new DetectiveBoardScreen.BoardQuestion("c4_q1_visitor",
                T("Who visited the victim?", "သေသူ့ဆီ ဘယ်သူ လာခဲ့သလဲ။"),
                List.of("c4_cctv", "c4_photo_id"),
                T("The entrance camera shows a man coming in at 9:12. Ko Min Htet names the man in the old photograph: Ko Zaw Lin. It is the same man.",
                        "အဝင်ဝကင်မရာမှာ ၉:၁၂ တွင် လူတစ်ယောက်ဝင်လာသည်။ ဓာတ်ပုံဟောင်းထဲကလူကို ကိုမင်းထက်က ကိုဇော်လင်းဟု ဖော်ထုတ်သည်။ တစ်ယောက်တည်းပင်။"),
                T("Ko Zaw Lin came to the building that night, minutes before the meeting.",
                        "ကိုဇော်လင်းသည် အဲဒီညက တွေ့ဆုံချိန် မိနစ်အနည်းငယ်အလိုတွင် တိုက်သို့ လာခဲ့သည်။")));
        qs.add(new DetectiveBoardScreen.BoardQuestion("c4_q2_meeting",
                T("Why did the victim arrange the meeting?", "သေသူက တွေ့ဆုံမှုကို ဘာကြောင့် စီစဉ်ခဲ့သလဲ။"),
                List.of("c4_letter", "c4_torn"),
                T("The letter says 38 lakhs are missing from the shop. The torn note asks for the original ledger at 9:15, alone.",
                        "စာထဲတွင် ဆိုင်ငွေ သိန်း ၃၈ ပျောက်ကြောင်း ပါသည်။ စုတ်ပြဲစာက ၉:၁၅ တွင် မူရင်းစာအုပ်ယူ၍ တစ်ယောက်တည်းလာရန် ဆိုသည်။"),
                T("He wanted to check the accounts face to face, and give his old friend one chance to explain before going to the police.",
                        "စာရင်းကို မျက်နှာချင်းဆိုင် စစ်ချင်ပြီး ရဲမတိုင်မီ သူငယ်ချင်းဟောင်းကို ရှင်းပြခွင့် ပေးချင်ခဲ့သည်။")));
        qs.add(new DetectiveBoardScreen.BoardQuestion("c4_q3_time",
                T("When did the incident happen?", "ဖြစ်ရပ်က ဘယ်အချိန်မှာ ဖြစ်ခဲ့သလဲ။"),
                List.of("c4_medical", "c4_watch", "c4_timeline"),
                T("The doctor places death between 9:20 and 9:40. The watch broke at 9:25. The night in order shows the quarrel starting about 9:20.",
                        "ဆရာဝန်က သေချိန်ကို ၉:၂၀ မှ ၉:၄၀ ကြားဟု ဆိုသည်။ နာရီက ၉:၂၅ တွင် ကွဲသည်။ အချိန်စဉ်အရ ရန်ပွဲက ၉:၂၀ ခန့် စသည်။"),
                T("He fell at 9:25, during the quarrel, and died within the quarter hour that followed.",
                        "ရန်ဖြစ်နေစဉ် ၉:၂၅ တွင် လဲကျပြီး နောက်ဆယ့်ငါးမိနစ်အတွင်း သေဆုံးခဲ့သည်။")));
        qs.add(new DetectiveBoardScreen.BoardQuestion("c4_q4_heard",
                T("Who heard the argument?", "ရန်ဖြစ်သံကို ဘယ်သူ ကြားခဲ့သလဲ။"),
                List.of("c4_than", "c4_heard"),
                T("Daw Than Than's wall touches his flat, and she heard two men quarrel over money and a book.",
                        "ဒေါ်သန်းသန်းရဲ့ နံရံက သူ့အခန်းနဲ့ ကပ်နေပြီး ယောက်ျားနှစ်ယောက် ငွေနဲ့ စာအုပ်အတွက် ရန်ဖြစ်တာ ကြားခဲ့သည်။"),
                T("She is an honest witness: she tells what she heard and will not name a face she did not see.",
                        "သူက ရိုးသားသော သက်သေဖြစ်သည် - ကြားတာကိုသာ ပြောပြီး မမြင်သော မျက်နှာကို နာမည်မတပ်ပါ။")));
        qs.add(new DetectiveBoardScreen.BoardQuestion("c4_q5_hidden",
                T("Why was the visit concealed?", "လာရောက်ခဲ့တာကို ဘာကြောင့် ဖုံးကွယ်ခဲ့သလဲ။"),
                List.of("c4_photo_id", "c4_paid", "c4_deleted"),
                T("The manager knew Zaw Lin as the old partner, took money to leave him off the book, and after the death erased the footage of him leaving.",
                        "မန်နေဂျာက ဇော်လင်းကို အစုစပ်ဟောင်းအဖြစ် သိပြီး စာရင်းမသွင်းရန် ငွေယူခဲ့သည်။ သေဆုံးပြီးနောက် ထွက်သွားသည့် မှတ်တမ်းကို ဖျက်ခဲ့သည်။"),
                T("U Ba Soe hid the visit out of fear for his job and his bribe. That is concealment. It is not what caused the death.",
                        "ဦးဘစိုးသည် အလုပ်နှင့် ယူထားသောငွေအတွက် ကြောက်၍ ဖုံးခဲ့သည်။ ဒါက ဖုံးကွယ်မှုဖြစ်ပြီး သေဆုံးစေသည့်အကြောင်း မဟုတ်ပါ။")));
        qs.add(new DetectiveBoardScreen.BoardQuestion("c4_q6_responsible",
                T("Who is responsible for the death?", "သေဆုံးမှုအတွက် ဘယ်သူ တာဝန်ရှိသလဲ။"),
                List.of("c4_confession", "c4_cctv", "c4_timeline"),
                T("The camera puts Zaw Lin in the building, the night in order leaves no other visitor, and he has admitted the push.",
                        "ကင်မရာက ဇော်လင်း တိုက်ထဲရောက်ကြောင်း ပြသည်။ အချိန်စဉ်တွင် အခြားဧည့်သည် မရှိ။ တွန်းခဲ့ကြောင်း သူ ဝန်ခံသည်။"),
                T("Ko Zaw Lin is responsible for Ko Aung Kyaw's death. He took the ledger and left without calling for help.",
                        "ကိုအောင်ကျော် သေဆုံးမှုအတွက် ကိုဇော်လင်း တာဝန်ရှိသည်။ စာအုပ်ယူပြီး အကူအညီမခေါ်ဘဲ ထွက်သွားခဲ့သည်။")));
        return qs;
    }
}
