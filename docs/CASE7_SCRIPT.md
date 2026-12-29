# Case 07 - The Price of a Lie: full script (contains every solution)


## Places and objects


### Golden Quill Publishing (`c7_exterior`, img/C7_BG_01_Publishing_Company_Exterior.png)

**On first entry**
- Partner: Golden Quill Publishing, sir. Thursday, ten o'clock. A confidential manuscript is loose in the city and the director has already named the man. / Golden Quill စာအုပ်တိုက်ပါ ဆရာ။ ကြာသပတေး ၁၀ နာရီ။ လျှို့ဝှက်စာမူ အပြင်ရောက်နေပြီး ညွှန်ကြားရေးမှူးက တရားခံကို နာမည်တပ်ပြီးသား။
- Detective: Already? Then let us find out what he knows, and when he knew it. / ပြီးသား? ဒါဆို သူ ဘာသိပြီး ဘယ်တော့ သိခဲ့လဲ ရှာကြမယ်။
- Partner: The accused is waiting in reception. He came to collect his things. / စွပ်စွဲခံရသူက ဧည့်ခံခန်းမှာ စောင့်နေတယ်။ ပစ္စည်းလာယူတာ။

**Main Entrance**

**Company Sign**
- Partner: A golden quill, sir. Thirty years on this street. They have a reputation to lose. / ရွှေကလောင်ပုံပါ ဆရာ။ ဒီလမ်းမှာ နှစ် ၃၀။ ဆုံးရှုံးစရာ ဂုဏ်သတင်း ရှိတယ်။

**To Ko Aung Myint's Workshop** (shown when `c7_ch4`)

**To the Investigation Room** (shown when `c7_ch5`)

**Partner**
- Partner: The front door for the company, sir. Other places will open as we learn of them. / ကုမ္ပဏီအတွက် ရှေ့တံခါးပါ ဆရာ။ တခြားနေရာတွေ သိလာမှ ပွင့်မယ်။

### Company Reception (`c7_reception`, img/C7_BG_02_Company_Reception.png)


**Reception Desk**

**To the Main Office**

**To the Meeting Room**
- if `c7_ch2`:
- otherwise:
  - Partner: The meeting room is locked, sir. Let us hear the accusation first. / အစည်းအဝေးခန်း သော့ခတ်ထားတယ် ဆရာ။ စွပ်စွဲချက် အရင်နားထောင်ကြမယ်။

**Notice Board**
- Detective: Staff hours, a book launch, and a new card: 'Ko Nyan Lin is not to be admitted.' Pinned quickly, and crooked. / ရုံးချိန်၊ စာအုပ်ထွက်ပွဲ၊ ကတ်အသစ် - 'ကိုဉာဏ်လင်း မဝင်ရ'။ အလျင်စလို စောင်းစောင်း ကပ်ထားတယ်။

**Ko Nyan Lin**
- if `!c7_met_nl`:
  - Ko Nyan Lin: You are here because of me. I mean, because of what he says about me. Ask, and I will answer what I know. / ကျွန်တော့်ကြောင့် ရောက်လာတာ။ သူပြောတာကြောင့်ပေါ့။ မေးပါ၊ သိသလောက် ဖြေပါမယ်။

**Partner**
- Partner: The key book is on the desk, sir. Everything that goes into the records room is written there. / သော့စာအုပ် စားပွဲပေါ်မှာပါ ဆရာ။ မှတ်တမ်းခန်း ဝင်သမျှ ရေးရတယ်။

**Ma Thiri** (shown when `c7_ch2`)
- if `!c7_met_th`:
  - Ma Thiri: Ma Thiri, the secretary. I keep the diary and the files. I will help where I can. / အတွင်းရေးမှူး သီရိပါ။ ဒိုင်ယာရီနဲ့ ဖိုင် ထိန်းပါတယ်။ တတ်နိုင်သလောက် ကူပါ့မယ်။

### Main Office (`c7_office`, img/C7_BG_03_Main_Office.png)


**The Director's Desk**

**To the Records Room**
- if `c7_ch3`:
- otherwise:
  - U Kyaw Zin: The records room is for staff. You have the documents on my desk. / မှတ်တမ်းခန်းက ဝန်ထမ်းအတွက်ပါ။ စာရွက်တွေ ကျွန်တော့်စားပွဲပေါ်မှာ ရှိတယ်။

**Office Computer**
- Detective: It is switched off. Nothing in this accusation was sent by computer: it is all paper. / ပိတ်ထားတယ်။ ဒီစွပ်စွဲချက်မှာ ကွန်ပျူတာနဲ့ ပို့တာ မရှိဘူး။ စာရွက်တွေချည်း။

**Editorial Shelves**
- Detective: Proofs with Nyan Lin's initials, stopped on Tuesday. One slipcase reads 'Copy 1', and it is still here. / ဉာဏ်လင်း အတိုကောက်ပါ ပရုဖ်တွေ၊ အင်္ဂါမှာ ရပ်တယ်။ 'မိတ္တူ ၁' အိတ် ရှိနေသေးတယ်။

**U Kyaw Zin**
- if `!c7_met_kz`:
  - U Kyaw Zin: Kyaw Zin, director. Forgive the hurry. I want my company protected and the guilty man dealt with, and I have prepared what you need. / ညွှန်ကြားရေးမှူး ကျော်ဇင်ပါ။ အလျင်လိုတာ ခွင့်လွှတ်ပါ။ ကုမ္ပဏီကို ကာကွယ်ချင်တယ်၊ တရားခံကို အရေးယူချင်တယ်။ လိုတာ ပြင်ထားပြီးပါပြီ။
  - Detective: That was very quick. / အတော်မြန်ပါတယ်။
  - U Kyaw Zin: A director should be. / ညွှန်ကြားရေးမှူးဆိုတာ မြန်ရတယ်။

### Meeting Room (`c7_meeting`, img/C7_BG_04_Meeting_Room.png)


**Meeting Table**

**Lay the Records Side by Side**
- if `has_note:c7_mismatch`:
  - Detective: Ten o'clock, with a visitor. The sheet says otherwise. / ၁၀ နာရီ၊ ဧည့်သည်ပါ။ စာရွက်က တခြားဆိုတယ်။
- otherwise:
  - if `has:ev_attend & has:ev_corr`:
    - *puzzle:* c7_meet
      - *journal:* The correspondence sets the meeting at 10:00 with U Min Thant. The attendance record says 5:30 and leaves him out.
      - Detective: Ma Thiri took these minutes. I have a question for her now. / ဒီမှတ်တမ်း သီရိ ယူတာ။ သူ့ကို မေးစရာ ရှိပြီ။
      - if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
        - **Chapter 2 unlocked**
        - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
        - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
      - if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
        - **Chapter 3 unlocked**
        - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
        - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
      - if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
        - **Chapter 4 unlocked**
        - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
        - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
        - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
      - if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
        - **Chapter 5 unlocked**
        - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
        - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။
  - otherwise:
    - Detective: I need the attendance record and the messages about the meeting before I can compare anything. / ယှဉ်ဖို့ တက်ရောက်စာရင်းနဲ့ အစည်းအဝေးစာ လိုတယ်။

**U Min Thant**
- if `!c7_met_mn`:
  - U Min Thant: Min Thant, of Thant Media. I hear there is some difficulty. I hope it will not delay anything. / Thant Media က မင်းသန့်ပါ။ အခက်အခဲရှိတယ် ကြားတယ်။ ဘာမှ မနှောင့်နှေးဘူးလို့ မျှော်လင့်တယ်။
  - Detective: Delay what? / ဘာကို နှောင့်နှေးမှာလဲ။
  - U Min Thant: Business. / စီးပွားရေးပါ။

**Partner**
- Partner: The table has not been cleared since Tuesday, sir. / စားပွဲကို အင်္ဂါကတည်းက မရှင်းရသေးဘူး ဆရာ။

### Records Room (`c7_records`, img/C7_BG_05_Records_Room.png)


**Records Shelves**

**Filing Cabinet**

**Compare Under the Desk Lamp**
- if `has_note:c7_history`:
  - Detective: Date, approval, payee. Which one is real is the next question. / ရက်စွဲ၊ ခွင့်ပြုချက်၊ ငွေရသူ။ ဘယ်ဟာအစစ်လဲ နောက်မေးခွန်း။
- otherwise:
  - if `has:ev_original & has:ev_altered`:
    - *puzzle:* c7_history
      - *journal:* The file copy moves the date to 18 May, adds an approval and pays the company. The shelf version is unapproved and pays U Kyaw Zin. One of the two is false.
      - Detective: An agreement with no approval that pays the director, and a copy that cures both. That is the issue. / ခွင့်ပြုချက်မရှိဘဲ ညွှန်ကြားရေးမှူးကို ငွေပေးတဲ့ စာချုပ်နဲ့ အဲဒီနှစ်ချက်ကို ပြင်ထားတဲ့ မိတ္တူ။ ပြဿနာက ဒါပဲ။
      - if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
        - **Chapter 2 unlocked**
        - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
        - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
      - if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
        - **Chapter 3 unlocked**
        - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
        - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
      - if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
        - **Chapter 4 unlocked**
        - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
        - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
        - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
      - if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
        - **Chapter 5 unlocked**
        - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
        - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။
  - otherwise:
    - Detective: A good lamp for comparing, once I hold both versions of the agreement. / စာချုပ် ဗားရှင်းနှစ်ခု ရမှ ဒီမီးအောက်မှာ ယှဉ်လို့ကောင်းမယ်။

**Locked Cabinet**
- Partner: The director's own cupboard, sir. The key book says nobody else opens it. We will need better than a suspicion to ask. / ညွှန်ကြားရေးမှူးရဲ့ ကိုယ်ပိုင်ဗီရိုပါ ဆရာ။ သူပဲ ဖွင့်တယ်လို့ သော့စာအုပ်က ပြတယ်။ ဖွင့်ခိုင်းဖို့ သံသယထက် ပိုလိုမယ်။

**Partner**
- Partner: Shelves and cabinet, sir. Somebody had a reason to keep both. / စင်ရော ဗီရိုရော ရှိတယ် ဆရာ။ နှစ်နေရာ ထားရတဲ့ အကြောင်းရှိမယ်။

### Ko Aung Myint's Workshop (`c7_workplace`, img/C7_BG_06_Former_Employee_Workplace.png)

**On first entry**
- Partner: I took statements at the office this morning, sir. I have put them on his desk for you. / မနက်က ရုံးမှာ ထွက်ဆိုချက် ယူခဲ့တယ် ဆရာ။ သူ့စားပွဲပေါ် တင်ထားပေးတယ်။

**Work Desk**

**Pinned Slips**
- Detective: Delivery slips for proofreading, and the Pansodan bookseller's name on most of them. / စာပြင်ပို့ဆောင်မှု စာရွက်တွေ၊ အများစုမှာ ပန်းဆိုးတန်း စာအုပ်ဆိုင်ရှင် နာမည်။

**Ko Aung Myint**
- if `!c7_met_am`:
  - Ko Aung Myint: Golden Quill? I wondered when someone would ask. Sit, if you can find a chair without paper on it. / Golden Quill လား။ ဘယ်တော့ လာမေးမလဲ တွေးနေတာ။ စာရွက်မတင်တဲ့ ကုလားထိုင်ရှိရင် ထိုင်ပါ။

**Partner**
- Partner: His desk is more orderly than the director's records, sir. / သူ့စားပွဲက ညွှန်ကြားရေးမှူး မှတ်တမ်းထက် ပိုသပ်ရပ်တယ် ဆရာ။

### Investigation Room (`c7_station`, img/BG_05_Investigation_Room.png)

**On first entry**
- Detective: First the order of events. Then the board. Then him. / အရင် ဖြစ်စဉ်အစဉ်။ ပြီး သင်ပုန်း။ ပြီးမှ သူ။

**Evidence Board**
- if `c7_proved`:
  - Detective: Closed. All but one small thing. / ပြီးပြီ။ သေးသေးလေး တစ်ခုပဲ ကျန်တယ်။
- otherwise:
  - if `c7_board_done`:
    - Detective: The board is finished. Now he has to see it: show him the proof. / သင်ပုန်း ပြီးပြီ။ သူ့ကို သက်သေပြရမယ်။
  - otherwise:
    - if `has_note:c7_early`:
      - Choice: **Work on the Detective Board**
        - *puzzle:* detective_board
          - Detective: Five answers. A board does not arrest anyone. He is here; I will put the proof in his hands. / အဖြေငါးခု။ သင်ပုန်းက ဘယ်သူ့မှ မဖမ်းဘူး။ သူရောက်နေပြီ၊ သက်သေ လက်ထဲ ထည့်ပေးမယ်။
      - Choice: **Close the case now**
        - Partner: If we close now, sir, what do we say? / အခုပိတ်ရင် ဘာပြောမလဲ ဆရာ။
        - Choice: **That Nyan Lin was falsely accused.**
          - Detective: The records cannot carry the accusation. What was being hidden, and by whom, I have not proved. / မှတ်တမ်းတွေက စွပ်စွဲချက်ကို မထောက်နိုင်ဘူး။ ဘာကို ဘယ်သူ ဖုံးသလဲ သက်သေမပြနိုင်သေးဘူး။
          - Partner: Nyan Lin can show his face again, sir. Whoever built this still has his chair. / ဉာဏ်လင်း မျက်နှာပြလို့ရပြီ ဆရာ။ ဖန်တီးသူကတော့ ကုလားထိုင်ပေါ် ရှိနေသေးတယ်။
          - *ending*
        - Choice: **Name someone anyway.**
          - Detective: Then who built it? / ဒါဆို ဘယ်သူ ဖန်တီးတာလဲ။
          - Choice: **Ma Thiri, who typed the records.**
            - Partner: She typed them, sir, but she had no share in the money and did not handle Copy 3. / သူ ရိုက်ပေမဲ့ ငွေမရဘူး၊ မိတ္တူ ၃ လည်း မကိုင်ဘူး ဆရာ။
            - Partner: The letter's copy number, the slip and the ledger are all still unanswered, sir. / စာထဲက မိတ္တူနံပါတ်၊ ပြန်ရိုက်စာရွက်၊ စာရင်း - အားလုံး မဖြေရှင်းရသေးဘူး ဆရာ။
            - *ending*
          - Choice: **U Min Thant, who wanted the rights.**
            - Partner: He wanted it signed quietly, sir. A scandal was the last thing he needed. / သူက တိတ်တိတ်လေး လက်မှတ်ထိုးချင်တာ ဆရာ။ အရှုပ်တော်ပုံ မလိုဘူး။
            - Partner: The letter's copy number, the slip and the ledger are all still unanswered, sir. / စာထဲက မိတ္တူနံပါတ်၊ ပြန်ရိုက်စာရွက်၊ စာရင်း - အားလုံး မဖြေရှင်းရသေးဘူး ဆရာ။
            - *ending*
          - Choice: **Ko Aung Myint, with an old grudge.**
            - Partner: He left a year ago, sir. He could not retype a thing in that office. / ထွက်တာ တစ်နှစ်ရှိပြီ ဆရာ။ အဲဒီရုံးမှာ ဘာမှ ပြန်မရိုက်နိုင်ဘူး။
            - Partner: The letter's copy number, the slip and the ledger are all still unanswered, sir. / စာထဲက မိတ္တူနံပါတ်၊ ပြန်ရိုက်စာရွက်၊ စာရင်း - အားလုံး မဖြေရှင်းရသေးဘူး ဆရာ။
            - *ending*
          - Choice: **Ko Nyan Lin after all.**
            - Partner: Sir, the room was locked and he was at the bus stop. / အခန်း သော့ခတ်ထားပြီး သူ ဘတ်စ်ကားမှတ်တိုင်မှာပါ ဆရာ။
            - Partner: The letter's copy number, the slip and the ledger are all still unanswered, sir. / စာထဲက မိတ္တူနံပါတ်၊ ပြန်ရိုက်စာရွက်၊ စာရင်း - အားလုံး မဖြေရှင်းရသေးဘူး ဆရာ။
            - *ending*
        - Choice: **Not yet. Keep working.**
          - Detective: Not yet. / မပိတ်သေးဘူး။
      - Choice: **Not yet**
    - otherwise:
      - *puzzle:* timeline
        - *journal:* The accusation was written with a fact nobody had yet discovered. Only someone who handled Copy 3 could know it.
        - Detective: Wednesday at four the letter knew a number that nobody could read until Thursday. / ဗုဒ္ဓဟူး ၄ နာရီက စာထဲမှာ ကြာသပတေးမှ ဖတ်ရတဲ့ နံပါတ် ပါနေတယ်။

**U Kyaw Zin** (shown when `c7_board_done & !c7_proved`)
- U Kyaw Zin: You asked me to attend. Show me what you think you have. / လာခိုင်းလို့ လာပါတယ်။ ရှိတယ်ထင်တာ ပြပါ။

**The Director's Document Case** (shown when `c7_proved`)
- if `has:ev_label`:
  - Detective: Empty now, apart from what I took. / ယူပြီးသားကလွဲလို့ ဗလာပဲ။
- otherwise:
  - Detective: Inside the lid, a printed archive label. Not this company's filing: five short strokes, and numbers. / အဖုံးအတွင်းမှာ ပုံနှိပ်မှတ်တမ်းတံဆိပ်။ ကုမ္ပဏီဖိုင်စနစ် မဟုတ်ဘူး။ မျဉ်းတို ငါးကြောင်းနဲ့ နံပါတ်တွေ။
  - *evidence:* Archive Label
  - *journal:* A printed archive label from the director's case: five short strokes, 'VII - C3', and below it 'IV - 09:25, V - 0418, VI - CL-9'.

**Partner**
- if `c7_proved`:
  - if `has:ev_label`:
    - Partner: This reference looks familiar. / ဒီရည်ညွှန်းချက်က မြင်ဖူးသလိုပဲ။
    - Detective: You're right. We've seen something similar before. / ဟုတ်တယ်။ ဒီလိုမျိုး အရင်က တွေ့ဖူးတယ်။
    - Partner: Are you saying these cases might be connected? / ဒီအမှုတွေ ဆက်စပ်နေနိုင်တယ်လို့ ဆိုလိုတာလား။
    - Detective: I don't know yet. But someone has been keeping records. / မသိသေးဘူး။ ဒါပေမဲ့ တစ်ယောက်ယောက် မှတ်တမ်းထိန်းနေတယ်။
    - Partner: Then the next case may be more important than we thought. / ဒါဆို နောက်အမှုက ထင်ထားတာထက် အရေးကြီးနိုင်တယ်။
    - *ending*
  - otherwise:
    - Partner: His document case, sir. We should look before it goes into storage. / သူ့စာရွက်အိတ်ပါ ဆရာ။ သိမ်းမခင် ကြည့်သင့်တယ်။
- otherwise:
  - Partner: Your notebook has all of it, sir, day by day. / မှတ်စုထဲမှာ နေ့အလိုက် အကုန်ရှိပါတယ် ဆရာ။

### Reception Desk (`c7_sub_reception`, img/C7_SUB_01_Reception_Desk.png)


**Records Room Key Book**
- if `has:ev_access`:
  - Detective: The heavy ink again. / မင်ထူထူပဲ။
- otherwise:
  - Detective: Nyan Lin, 5:40 to 6:15 on Tuesday. The ink there is heavier than anywhere else on the page. / ဉာဏ်လင်း၊ အင်္ဂါ ၅:၄၀ မှ ၆:၁၅။ အဲဒီနေရာက မင် တခြားထက် ထူနေတယ်။
  - *evidence:* Key Book
  - if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
    - **Chapter 2 unlocked**
    - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
    - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
  - if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
    - **Chapter 3 unlocked**
    - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
    - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
  - if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
    - **Chapter 4 unlocked**
    - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
    - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
    - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
  - if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
    - **Chapter 5 unlocked**
    - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
    - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**The Heavy Figures** (shown when `has_note:c7_mismatch`)
- if `has_note:c7_access`:
  - Detective: Nothing more there. / ဒီမှာ ထပ်မရှိတော့ဘူး။
- otherwise:
  - Detective: Held to the light there are older figures underneath: 9:40 and 9:55. Morning, not evening. / အလင်းထိုးကြည့်ရင် အောက်မှာ ဂဏန်းဟောင်း - ၉:၄၀ နဲ့ ၉:၅၅။ ညနေ မဟုတ်၊ မနက်။
  - *journal:* Under the written-over times in the key book, the first entry reads 9:40 to 9:55. Nyan Lin was in the records room in the morning, not the evening.
  - if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
    - **Chapter 2 unlocked**
    - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
    - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
  - if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
    - **Chapter 3 unlocked**
    - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
    - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
  - if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
    - **Chapter 4 unlocked**
    - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
    - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
    - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
  - if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
    - **Chapter 5 unlocked**
    - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
    - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Visitor Register**
- Detective: Tuesday: 'Thant Media - in 9:50, out 11:05'. No visitor after three in the afternoon. / အင်္ဂါ - 'Thant Media - ဝင် ၉:၅၀၊ ထွက် ၁၁:၀၅'။ ၃ နာရီနောက် ဧည့်သည်မရှိ။

**Message Pad**
- Detective: 'Wed 2:15 - bookseller: typed pages of our novel seen. Which copy, not known.' / 'ဗုဒ္ဓဟူး ၂:၁၅ - စာအုပ်ဆိုင်ရှင်: ဝတ္ထုစာမျက်နှာများ တွေ့။ ဘယ်မိတ္တူ မသိ'။

### The Director's Desk (`c7_sub_director`, img/C7_SUB_02_Director_Desk.png)


**The Accusation Letter**
- if `has:ev_letter`:
  - Detective: Copy No. 3. Exactly that. / မိတ္တူ ၃။ တိတိကျကျ။
- otherwise:
  - Detective: To all staff, Wednesday four o'clock. 'Copy No. 3 was taken by Ko Nyan Lin.' A very exact accusation. / ဝန်ထမ်းအားလုံးသို့၊ ဗုဒ္ဓဟူး ၄ နာရီ။ 'မိတ္တူ ၃ ကို ဉာဏ်လင်း ယူသည်'။ အလွန်တိကျတဲ့ စွပ်စွဲချက်။
  - *evidence:* Accusation Letter
  - if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
    - **Chapter 2 unlocked**
    - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
    - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
  - if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
    - **Chapter 3 unlocked**
    - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
    - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
  - if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
    - **Chapter 4 unlocked**
    - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
    - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
    - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
  - if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
    - **Chapter 5 unlocked**
    - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
    - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Notes From Nyan Lin's Drawer**
- if `has:ev_notes`:
  - Detective: They look worse alone than they may be. / တစ်ခုတည်းဆို တကယ်ထက် ဆိုးသလို ထင်ရတယ်။
- otherwise:
  - Detective: Laid here by the director. 'Do NOT speak yet. Copy the ledger page first.' / ညွှန်ကြားရေးမှူး တင်ထားတာ။ 'မပြောသေးနဲ့။ စာရင်းစာမျက်နှာ အရင်ကူး'။
  - *evidence:* Handwritten Notes
  - *journal:* Nyan Lin's notes speak of copying a ledger page in secret. Read alone, they look like someone preparing something.
  - if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
    - **Chapter 2 unlocked**
    - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
    - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
  - if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
    - **Chapter 3 unlocked**
    - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
    - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
  - if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
    - **Chapter 4 unlocked**
    - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
    - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
    - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
  - if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
    - **Chapter 5 unlocked**
    - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
    - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Letter Tray** (shown when `c7_ch2`)
- if `has:ev_corr`:
  - Detective: Ten o'clock, in his own words. / သူ့စကားနဲ့သူ ၁၀ နာရီ။
- otherwise:
  - Detective: Messages between the director and U Min Thant: a meeting set for ten on Tuesday, and an 'arrangement' kept between them. / ညွှန်ကြားရေးမှူးနဲ့ မင်းသန့် စာများ - အင်္ဂါ ၁၀ နာရီ ချိန်း၊ နှစ်ဦးကြား 'စီစဉ်မှု'။
  - *evidence:* Internal Correspondence
  - if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
    - **Chapter 2 unlocked**
    - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
    - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
  - if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
    - **Chapter 3 unlocked**
    - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
    - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
  - if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
    - **Chapter 4 unlocked**
    - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
    - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
    - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
  - if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
    - **Chapter 5 unlocked**
    - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
    - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Desk Calendar Folder** (shown when `c7_ch3`)
- if `has_note:c7_handover`:
  - Detective: Nothing more there. / ဒီမှာ ထပ်မရှိတော့ဘူး။
- otherwise:
  - Detective: Tuesday, two o'clock, in his hand: 'M.T. - reading copy.' / အင်္ဂါ ၂ နာရီ၊ သူ့လက်ရေး - 'M.T. - ဖတ်ရန်မိတ္တူ'။
  - *journal:* His desk calendar reads: 'Tue 2 p.m. - M.T. - reading copy'.
  - if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
    - **Chapter 2 unlocked**
    - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
    - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
  - if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
    - **Chapter 3 unlocked**
    - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
    - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
  - if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
    - **Chapter 4 unlocked**
    - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
    - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
    - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
  - if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
    - **Chapter 5 unlocked**
    - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
    - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

### Filing Cabinet (`c7_sub_cabinet`, img/C7_SUB_03_Filing_Cabinet.png)


**Filed Agreement Copy**
- if `has:ev_altered`:
  - Detective: The slip is still on the back. / စာရွက်တို နောက်ကျောမှာ ရှိနေဆဲ။
- otherwise:
  - Detective: Dated 18 May and approved. On the back, a slip: retyped Tuesday 4:20 by M.T., on instruction K.Z. / မေ ၁၈ ရက်စွဲ၊ ခွင့်ပြုပြီး။ နောက်ကျောစာရွက် - အင်္ဂါ ၄:၂၀ M.T. ပြန်ရိုက်၊ K.Z. ညွှန်ကြားချက်။
  - *evidence:* Altered Copy
  - *journal:* The file copy was retyped on Tuesday at 4:20 PM, a day before the accusation. The slip reads 'on instruction: K.Z.'
  - if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
    - **Chapter 2 unlocked**
    - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
    - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
  - if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
    - **Chapter 3 unlocked**
    - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
    - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
  - if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
    - **Chapter 4 unlocked**
    - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
    - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
    - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
  - if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
    - **Chapter 5 unlocked**
    - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
    - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Company Procedure Folder**
- if `has_note:c7_rule`:
  - Detective: Nothing more there. / ဒီမှာ ထပ်မရှိတော့ဘူး။
- otherwise:
  - Detective: Procedure: any sale of rights needs the director and the board treasurer. Two signatures, no exceptions. / လုပ်ထုံး - အခွင့်အရေးရောင်းရင် ညွှန်ကြားရေးမှူးနဲ့ ဘဏ္ဍာရေးမှူး လက်မှတ်နှစ်ခု။ ခြွင်းချက်မရှိ။
  - *journal:* Company rule: a rights agreement needs the director and the board treasurer to sign.
  - if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
    - **Chapter 2 unlocked**
    - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
    - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
  - if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
    - **Chapter 3 unlocked**
    - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
    - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
  - if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
    - **Chapter 4 unlocked**
    - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
    - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
    - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
  - if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
    - **Chapter 5 unlocked**
    - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
    - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Board Minutes, May**
- Detective: The May board met once, on the 18th. Printing costs and a new roof. Not one word about rights. / မေလ ဘုတ် ၁၈ ရက် တစ်ကြိမ်သာ။ ပုံနှိပ်စရိတ်နဲ့ ခေါင်မိုးအသစ်။ အခွင့်အရေးအကြောင်း တစ်လုံးမှ မပါ။

### Meeting Table (`c7_sub_table`, img/C7_SUB_04_Meeting_Table.png)


**Attendance Record**
- if `has:ev_attend`:
  - Detective: 5:30, three names. / ၅:၃၀၊ နာမည် ၃ ခု။
- otherwise:
  - Detective: A clean typed sheet: Tuesday 5:30, the director, Nyan Lin, and Thiri. Too clean for a sheet that sat among coffee cups. / သန့်ရှင်းတဲ့ စာရိုက်စာရွက် - အင်္ဂါ ၅:၃၀၊ ညွှန်ကြားရေးမှူး၊ ဉာဏ်လင်း၊ သီရိ။ ကော်ဖီခွက်ကြားက စာရွက်အတွက် သန့်လွန်းတယ်။
  - *evidence:* Attendance Record
  - if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
    - **Chapter 2 unlocked**
    - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
    - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
  - if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
    - **Chapter 3 unlocked**
    - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
    - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
  - if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
    - **Chapter 4 unlocked**
    - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
    - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
    - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
  - if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
    - **Chapter 5 unlocked**
    - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
    - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Name Card**
- if `has_note:c7_cups`:
  - Detective: Nothing more there. / ဒီမှာ ထပ်မရှိတော့ဘူး။
- otherwise:
  - Detective: 'U Min Thant.' Somebody sat here whom the record does not know. / 'ဦးမင်းသန့်'။ စာရင်းမသိတဲ့သူ ဒီမှာ ထိုင်ခဲ့တယ်။
  - *journal:* A name card for U Min Thant was still at the meeting table. The attendance record does not name him.
  - if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
    - **Chapter 2 unlocked**
    - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
    - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
  - if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
    - **Chapter 3 unlocked**
    - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
    - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
  - if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
    - **Chapter 4 unlocked**
    - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
    - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
    - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
  - if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
    - **Chapter 5 unlocked**
    - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
    - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Coffee Cups**
- Detective: Dried to a brown ring. A morning's coffee: the cleaner comes at four and has not touched this room since. / အညိုကွင်း ခြောက်နေပြီ။ မနက်ကော်ဖီ။ သန့်ရှင်းရေးက ၄ နာရီလာပြီး ဒီခန်း မထိရသေး။

**Projector**
- Detective: The last slide is still loaded: 'The Lantern Years - screen and radio'. A sales pitch, not an editors' meeting. / နောက်ဆုံးစလိုက် - 'The Lantern Years - ရုပ်ရှင်နဲ့ ရေဒီယို'။ တည်းဖြတ်အစည်းအဝေး မဟုတ်၊ အရောင်းတင်ပြချက်။

### Records Shelf (`c7_sub_shelf`, img/C7_SUB_05_Records_Shelf.png)


**Blue Registry Box**
- if `has:ev_original`:
  - Detective: R-118, in red. / R-118၊ အနီနဲ့။
- otherwise:
  - Detective: The same agreement, but dated 6 June, unapproved, paying the director himself. A red stamp: GQ R-118. / စာချုပ်တူ၊ ဒါပေမဲ့ ဇွန် ၆၊ ခွင့်ပြုချက်မရှိ၊ ညွှန်ကြားရေးမှူးကိုယ်တိုင် ငွေရ။ အနီတံဆိပ် GQ R-118။
  - *evidence:* Original Agreement
  - if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
    - **Chapter 2 unlocked**
    - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
    - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
  - if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
    - **Chapter 3 unlocked**
    - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
    - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
  - if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
    - **Chapter 4 unlocked**
    - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
    - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
    - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
  - if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
    - **Chapter 5 unlocked**
    - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
    - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Manuscript Copy Ledger**
- if `has_note:c7_copy3`:
  - Detective: Copy 3 is still not back. / မိတ္တူ ၃ ပြန်မရောက်သေး။
- otherwise:
  - Detective: Copy 1, editorial. Copy 2, director. Copy 3, reserve - signed out Tuesday 2 p.m. by 'K.Z.' / မိတ္တူ ၁ တည်းဖြတ်၊ ၂ ညွှန်ကြားရေးမှူး၊ ၃ အရန် - အင်္ဂါ ၂ နာရီ 'K.Z.' ထုတ်သွား။
  - *journal:* The copy ledger: Copy 1 editorial, Copy 2 director, Copy 3 reserve. Copy 3 was signed out on Tuesday at 2 PM by K.Z.
  - if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
    - **Chapter 2 unlocked**
    - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
    - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
  - if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
    - **Chapter 3 unlocked**
    - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
    - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
  - if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
    - **Chapter 4 unlocked**
    - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
    - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
    - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
  - if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
    - **Chapter 5 unlocked**
    - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
    - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Older Ledgers**
- Detective: Years of registry numbers in order. R-117 is a printing contract from 3 June. R-118 is next. / နှစ်ချီ မှတ်ပုံနံပါတ် အစဉ်လိုက်။ R-117 က ဇွန် ၃ ပုံနှိပ်စာချုပ်။ နောက်က R-118။

### Work Desk (`c7_sub_work`, img/C7_SUB_06_Work_Desk.png)


**Communication Log**
- if `has:ev_timeline`:
  - Detective: Thursday, 8:30. 'Copy 3.' / ကြာသပတေး ၈:၃၀။ 'မိတ္တူ ၃'။
- otherwise:
  - Detective: Messages from Nyan Lin and the bookseller, with times. The copy number was first read this morning at half past eight. / ဉာဏ်လင်းနဲ့ စာအုပ်ဆိုင်ရှင် စာများ၊ အချိန်ပါ။ မိတ္တူနံပါတ်ကို ဒီမနက် ၈ နာရီခွဲမှ ဖတ်ရတယ်။
  - *evidence:* Communication Log
  - *journal:* A price slip hid the copy stamp. The number was first read on Thursday at 8:30. The director's letter named it on Wednesday at 4:00.
  - if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
    - **Chapter 2 unlocked**
    - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
    - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
  - if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
    - **Chapter 3 unlocked**
    - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
    - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
  - if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
    - **Chapter 4 unlocked**
    - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
    - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
    - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
  - if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
    - **Chapter 5 unlocked**
    - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
    - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Statements Folder**
- if `has:ev_statements`:
  - Detective: Two against one, and a locked door. / နှစ်ယောက်နဲ့ တစ်ယောက်၊ တံခါးလည်း ပိတ်ထား။
- otherwise:
  - Detective: Thiri locked the room at five. Daw Hla left with Nyan Lin at 4:50. Only the director puts him there at 6:15. / သီရိ ၅ နာရီ သော့ခတ်။ ဒေါ်လှနဲ့ ဉာဏ်လင်း ၄:၅၀ ထွက်။ ၆:၁၅ ဟု ညွှန်ကြားရေးမှူးတစ်ဦးတည်း ဆိုတယ်။
  - *evidence:* Staff Statements
  - *journal:* Thiri locked the records room at 5:00. Daw Hla left with Nyan Lin at 4:50. The director's 6:15 cannot be true.
  - if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
    - **Chapter 2 unlocked**
    - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
    - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
  - if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
    - **Chapter 3 unlocked**
    - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
    - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
  - if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
    - **Chapter 4 unlocked**
    - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
    - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
    - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
  - if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
    - **Chapter 5 unlocked**
    - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
    - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Aung Myint's Old Notes**
- if `has_note:c7_oldnotes`:
  - Detective: Nothing more there. / ဒီမှာ ထပ်မရှိတော့ဘူး။
- otherwise:
  - Detective: Dated last year: 'R-numbers on shelf. Cabinet copy of R-94 differs. Asked U K.Z. No answer.' / မနှစ်က - 'စင်ပေါ် R နံပါတ်။ ဗီရိုထဲက R-94 မိတ္တူ ကွဲနေ။ ဦး K.Z. ကို မေး။ အဖြေမရ'။
  - *journal:* A year ago Aung Myint noted that a cabinet copy differed from its shelf original, and got no answer.
  - if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
    - **Chapter 2 unlocked**
    - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
    - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
  - if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
    - **Chapter 3 unlocked**
    - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
    - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
  - if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
    - **Chapter 4 unlocked**
    - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
    - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
    - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
  - if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
    - **Chapter 5 unlocked**
    - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
    - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Old Computer**
- Detective: A proof of someone else's poetry. Nothing of Golden Quill's is on it, he says, and the disk agrees. / တခြားသူ ကဗျာပရုဖ်။ Golden Quill ဟာ ဘာမှမရှိဘူးဆိုတာ မှန်တယ်။

## Questions asked of each person


### U Kyaw Zin


**Tell me what was taken.**
- U Kyaw Zin: Our most important manuscript, weeks before signing. A copy is loose in the city. You understand what that does to a house like ours. / အရေးကြီးဆုံး စာမူ၊ လက်မှတ်ထိုးခါနီးမှာ။ မိတ္တူတစ်စောင် အပြင်ရောက်နေတယ်။ ကျွန်တော်တို့လို တိုက်အတွက် ဘာဖြစ်မလဲ သိမှာပါ။
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Why Ko Nyan Lin?**
- U Kyaw Zin: He had access. We met at half past five on Tuesday, and afterwards he was in the records room until a quarter past six. I saw him leave it. / သူ ဝင်ခွင့်ရှိတယ်။ အင်္ဂါနေ့ ၅ နာရီခွဲ အစည်းအဝေးပြီး ၆:၁၅ အထိ မှတ်တမ်းခန်းထဲ။ ထွက်လာတာ ကျွန်တော် မြင်တယ်။
- Detective: You saw him yourself? / ကိုယ်တိုင် မြင်တာလား။
- U Kyaw Zin: I choose my words carefully, Inspector. I saw him. / စကားကို သတိထားပြောပါတယ် စုံထောက်ကြီး။ မြင်ပါတယ်။
- *journal:* U Kyaw Zin says Ko Nyan Lin leaked the manuscript: a late meeting on Tuesday, then the records room until 6:15.
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Why did he leave the company?**
- U Kyaw Zin: He had become difficult. Suspicious of everyone. We let him go on Tuesday. / ခက်ထန်လာတယ်။ လူတိုင်းကို သံသယဝင်တယ်။ အင်္ဂါနေ့ ထွက်ခိုင်းလိုက်တယ်။
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**May I see the original records?** (needs `has_note:c7_deny`)
- U Kyaw Zin: You have what matters on my desk. Old shelves only confuse people. / အရေးကြီးတာ ကျွန်တော့်စားပွဲပေါ်မှာ ရှိပြီးသား။ စင်ဟောင်းတွေက လူကို ရှုပ်စေတာပဲ။
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**The meeting was at ten, not half past five.** (needs `has_note:c7_mismatch`)
- U Kyaw Zin: There may have been a coffee in the morning. A publisher has many coffees. / မနက်က ကော်ဖီသောက်တာ ရှိချင်ရှိမယ်။ ထုတ်ဝေသူမှာ ကော်ဖီဝိုင်း များပါတယ်။
- Detective: With minutes taken? / မှတ်တမ်းယူတဲ့ ကော်ဖီဝိုင်းလား။
- U Kyaw Zin: I would have to check. / စစ်ကြည့်ရမယ်။
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Who is paid under the Thant agreement?** (needs `has_note:c7_talks`)
- U Kyaw Zin: The company. It was approved in May. It is in the file. / ကုမ္ပဏီပါ။ မေလကတည်းက ခွင့်ပြုပြီး။ ဖိုင်ထဲမှာ ရှိတယ်။
- Detective: In the file. I see. / ဖိုင်ထဲမှာ။ ဟုတ်ပါပြီ။
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

### Ko Nyan Lin


**Did you take the manuscript?**
- Ko Nyan Lin: No. Please look at the original records, not the copies he hands you. / မယူဘူး။ သူပေးတဲ့ မိတ္တူမဟုတ်ဘဲ မူရင်းမှတ်တမ်းကို ကြည့်ပေးပါ။
- *journal:* Ko Nyan Lin denies it and asks me to look at the original records, not at copies.
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**How was your work with the director?**
- Ko Nyan Lin: Six years. I edited what he signed. Until this week I thought that was a good arrangement. / ၆ နှစ်ရှိပြီ။ သူလက်မှတ်ထိုးတဲ့စာအုပ်တွေ ကျွန်တော် တည်းဖြတ်တယ်။ ဒီအပတ်အထိတော့ ကောင်းတယ် ထင်ခဲ့တာ။
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Is there anything in these records you doubt?** (needs `has:ev_letter & has:ev_access`)
- Ko Nyan Lin: He speaks of a meeting at half past five. Our meeting was at ten in the morning. There was a visitor. I was not in the building at half past five. / ၅ နာရီခွဲ အစည်းအဝေးလို့ သူပြောတယ်။ ကျွန်တော်တို့ အစည်းအဝေးက မနက် ၁၀ နာရီ။ ဧည့်သည် ပါတယ်။ ၅ နာရီခွဲမှာ ကျွန်တော် အဆောက်အအုံထဲ မရှိဘူး။
- *journal:* Nyan Lin remembers the meeting at ten on Tuesday morning, with a visitor present. He was not at any meeting at half past five.
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Your notes say 'do not speak yet'. Why?** (needs `has:ev_notes`)
- Ko Nyan Lin: Because an editor who accuses his director with no proof is only an unhappy editor. I wanted the ledger page first. That was my mistake. / သက်သေမရှိဘဲ ညွှန်ကြားရေးမှူးကို စွပ်စွဲရင် မကျေနပ်တဲ့ တည်းဖြတ်သူပဲ ဖြစ်မယ်။ စာရင်းစာမျက်နှာ အရင်လိုချင်တာ။ အဲဒါ ကျွန်တော့်အမှား။
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**What did you say at the ten o'clock meeting?** (needs `c7_ch2`)
- Ko Nyan Lin: That I would not prepare the text for an agreement the board had not seen. He smiled and thanked me. By four I was told to clear my desk. / ဘုတ်အဖွဲ့ မမြင်ရသေးတဲ့ စာချုပ်အတွက် စာမူ မပြင်ပေးဘူးလို့။ သူ ပြုံးပြီး ကျေးဇူးတင်တယ်။ ၄ နာရီမှာ စားပွဲရှင်းခိုင်းတယ်။
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Read your notes against the real agreement with me.** (needs `c7_ch4 & has:ev_notes & has:ev_original & !has_note:c7_concern`)
- Ko Nyan Lin: Money to him, not the house. No treasurer's signature. Every right sold at once. That is what I saw on the printer on Monday. / ငွေက တိုက်ဆီ မဟုတ်ဘဲ သူ့ဆီ။ ဘဏ္ဍာရေးမှူး လက်မှတ်မပါ။ အခွင့်အရေး အကုန်ရောင်း။ တနင်္လာက ပရင်တာပေါ် မြင်ခဲ့တာ အဲဒါပဲ။
- Detective: Then your notes are not a plan to steal. They are a plan to prove. / ဒါဆို မှတ်စုက ခိုးဖို့အစီအစဉ် မဟုတ်ဘူး။ သက်သေပြဖို့ အစီအစဉ်။
- *journal:* Every point in Nyan Lin's notes is in the stamped original: money to the director, no board signature, all rights sold. He was gathering proof, not stealing.
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

### Ma Thiri


**How are records kept here?**
- Ma Thiri: Minutes are typed, filed in the cabinet, and the key book stays at reception. I lock the records room at five. / အစည်းအဝေးမှတ်တမ်း ရိုက်ပြီး ဗီရိုထဲထည့်တယ်။ သော့စာအုပ်က ဧည့်ခံမှာ။ မှတ်တမ်းခန်းကို ၅ နာရီ သော့ခတ်တယ်။
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Were you at Tuesday's meeting?**
- Ma Thiri: I took the minutes. I... would rather you read what is filed. / မှတ်တမ်းယူခဲ့ပါတယ်။ ဖိုင်ထဲကဟာပဲ ဖတ်စေချင်ပါတယ်။
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**The record says 5:30. The messages say ten.** (needs `has_note:c7_mismatch`)
- Ma Thiri: ...It was ten. The sheet you have is a clean copy. Some records were typed again afterwards. I was told they had mistakes. / ...၁၀ နာရီပါ။ ခင်ဗျားဆီကဟာက ပြန်ရိုက်မိတ္တူ။ နောက်ပိုင်း မှတ်တမ်းတချို့ ပြန်ရိုက်ခဲ့တယ်။ အမှားရှိလို့ဆိုပြီး ပြောတယ်။
- Detective: Told by whom? / ဘယ်သူ ပြောလဲ။
- Ma Thiri: Please. I have this job for my mother. / ကျေးဇူးပြုပြီး။ အမေ့အတွက် ဒီအလုပ် လုပ်ရတာပါ။
- *journal:* Ma Thiri says administrative records were retyped after the meeting. She will not yet say who asked.
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Did you hear the director accuse him?** (needs `has_note:c7_retype`)
- Ma Thiri: Wednesday, half past six. He read the letter to all of us. I had typed some of those times the day before. / ဗုဒ္ဓဟူး ၆ နာရီခွဲ။ စာကို အားလုံးရှေ့ ဖတ်ပြတယ်။ အဲဒီအချိန်တချို့ကို တစ်ရက်ကြိုပြီး ကျွန်မ ရိုက်ခဲ့တာ။
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Who told you to retype them?** (needs `has:ev_altered & has_note:c7_retype & !has_note:c7_instructed`)
- Ma Thiri: U Kyaw Zin. Tuesday, after lunch. The agreement, the attendance sheet, and two times in the key book. He said the old ones were careless. / ဦးကျော်ဇင်ပါ။ အင်္ဂါ ထမင်းစားပြီး။ စာချုပ်၊ တက်ရောက်စာရင်း၊ သော့စာအုပ်က အချိန်နှစ်ခု။ အရင်ဟာတွေ ပေါ့ဆလို့တဲ့။
- Partner: The sheet was typed at 4:20, sir, and it describes a meeting at 5:30. It had not happened yet. / စာရင်းကို ၄:၂၀ မှာ ရိုက်ပြီး ၅:၃၀ အစည်းအဝေးကို ရေးထားတယ် ဆရာ။ မဖြစ်သေးဘူး။
- Ma Thiri: I did not know what it was for until he read that letter. / အဲဒီစာ ဖတ်ပြတဲ့အထိ ဘာအတွက်လဲ မသိခဲ့ဘူး။
- *journal:* Ma Thiri says U Kyaw Zin told her to retype the agreement copy, the attendance sheet and two key-book times. She thought she was correcting paperwork.
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

### U Min Thant


**What is your business with the company?**
- U Min Thant: Thant Media buys what can become film or radio. A good manuscript is a good investment. / Thant Media က ရုပ်ရှင်၊ ရေဒီယို ဖြစ်နိုင်တာ ဝယ်တယ်။ စာမူကောင်းက ရင်းနှီးမြှုပ်နှံမှုကောင်း။
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Were you discussing this manuscript?**
- U Min Thant: Yes, its commercial rights. I expected your director to take it to his board. How he does that is his house, not mine. / ဟုတ်တယ်၊ စီးပွားရေးအခွင့်အရေး။ ညွှန်ကြားရေးမှူးက ဘုတ်ဆီ တင်မယ်လို့ ယုံခဲ့တယ်။ ဘယ်လိုတင်မလဲ သူ့အိမ်တွင်းရေး။
- Detective: And the terms? / စည်းကမ်းချက်က။
- U Min Thant: Terms are private until signature. I am sure you respect that. / လက်မှတ်မထိုးခင် စည်းကမ်းချက်က လျှို့ဝှက်ပါတယ်။ နားလည်မယ် ထင်ပါတယ်။
- *journal:* U Min Thant admits talks about the commercial rights, and says he expected the director to get approval.
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Where is your copy of the manuscript?** (needs `has_note:c7_copy3`)
- U Min Thant: My office reads many things. I would not wish to guess. / ကျွန်တော့်ရုံးက စာတွေ အများကြီး ဖတ်တယ်။ ခန့်မှန်းမပြောချင်ဘူး။
- Partner: He did not say he had none, sir. / မရှိဘူးလို့ မပြောပါဘူး ဆရာ။
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Would you gain if Nyan Lin were silenced?** (needs `has_note:c7_mismatch`)
- U Min Thant: A signed agreement profits me. A scandal does the opposite. I had no hand in that letter. / လက်မှတ်ထိုးပြီးတဲ့စာချုပ်က အကျိုးရတယ်။ အရှုပ်တော်ပုံက ဆန့်ကျင်ဘက်။ အဲဒီစာမှာ ကျွန်တော် မပါဘူး။
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

### Ko Aung Myint


**Why did you leave Golden Quill?**
- Ko Aung Myint: I found a contract in the cabinet that did not match its entry on the shelf. I asked twice. The second time I was asked whether I was tired. / ဗီရိုထဲက စာချုပ်တစ်ခု စင်ပေါ်စာရင်းနဲ့ မကိုက်ဘူး။ နှစ်ခါ မေးတယ်။ ဒုတိယအခါ 'ပင်ပန်းနေလား' လို့ ပြန်မေးခံရတယ်။
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**How were originals kept?**
- Ko Aung Myint: Apart from copies. Every original took a red registry stamp with an R number and went to the shelf with its carbon. The cabinet held working copies. A retyped page never gets the stamp. / မိတ္တူနဲ့ ခွဲထားတယ်။ မူရင်းတိုင်း အနီတံဆိပ် R နံပါတ်ရပြီး ကာဗွန်နဲ့အတူ စင်ပေါ်တင်တယ်။ ဗီရိုထဲက အလုပ်သုံးမိတ္တူ။ ပြန်ရိုက်စာရွက် တံဆိပ်မရဘူး။
- *journal:* Every original got a red registry stamp with an R number and went to the shelf. A retyped copy never gets one. R-118 is the real agreement.
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Did Nyan Lin ever speak of the agreement?**
- Ko Aung Myint: Monday night. He had seen a draft and asked how to prove a thing without being called a thief. I told him to copy the ledger page. / တနင်္လာည။ မူကြမ်းမြင်ပြီး သူခိုးအခေါ်မခံရဘဲ ဘယ်လိုသက်သေပြမလဲ မေးတယ်။ စာရင်းစာမျက်နှာ ကူးထားလို့ ပြောလိုက်တယ်။
- *journal:* Ko Aung Myint confirms Nyan Lin spoke to him of the agreement on Monday night, before anyone accused him.
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**How do you know about the bookseller?** (needs `has:ev_timeline`)
- Ko Aung Myint: I proofread for him now. On Wednesday he showed me the pages. A price slip was glued over the copy stamp. On Thursday morning we steamed it off. / အခု သူ့အတွက် စာပြင်ပေးနေတယ်။ ဗုဒ္ဓဟူးနေ့ စာမျက်နှာတွေ ပြတယ်။ မိတ္တူတံဆိပ်ပေါ် စျေးစာရွက် ကပ်ထားတယ်။ ကြာသပတေးမနက်မှ ရေနွေးငွေ့နဲ့ ခွာတယ်။
- Detective: Did anyone read the number on Wednesday? / ဗုဒ္ဓဟူးနေ့ နံပါတ်ကို ဘယ်သူ ဖတ်လဲ။
- Ko Aung Myint: No one. You could not. / ဘယ်သူမှ။ ဖတ်လို့မရဘူး။
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

### U Kyaw Zin


**How will you explain it?**
- U Kyaw Zin: A leak happened, I acted, and clerks made errors. Unless one paper says otherwise. / ပေါက်ကြားတယ်၊ ကျွန်တော် အရေးယူတယ်၊ စာရေးတွေ မှားတယ်။ စာရွက်တစ်ရွက်က တခြားမဆိုရင်ပေါ့။

**Close the report with his denial standing.**
- Partner: He has not been broken, sir. Close it like this? / သူ မကျသေးဘူး ဆရာ။ ဒီတိုင်း ပိတ်မလား။
- Choice: **Close it.**
  - Detective: Nyan Lin did not do this. The arrangement and its author are not proved to the end. / ဉာဏ်လင်း မလုပ်ဘူး။ စီစဉ်မှုနဲ့ ဖန်တီးသူကို အဆုံးထိ သက်သေမပြနိုင်။
  - Partner: Nyan Lin can show his face again, sir. Whoever built this still has his chair. / ဉာဏ်လင်း မျက်နှာပြလို့ရပြီ ဆရာ။ ဖန်တီးသူကတော့ ကုလားထိုင်ပေါ် ရှိနေသေးတယ်။
  - *ending*
- Choice: **No. Go back to the evidence.**
  - Detective: No. / မဟုတ်သေးဘူး။

**Perhaps it was someone else.**
- Detective: Then who built it? / ဒါဆို ဘယ်သူ ဖန်တီးတာလဲ။
- Choice: **Ma Thiri, who typed the records.**
  - Partner: She typed them, sir, but she had no share in the money and did not handle Copy 3. / သူ ရိုက်ပေမဲ့ ငွေမရဘူး၊ မိတ္တူ ၃ လည်း မကိုင်ဘူး ဆရာ။
  - Partner: The letter's copy number, the slip and the ledger are all still unanswered, sir. / စာထဲက မိတ္တူနံပါတ်၊ ပြန်ရိုက်စာရွက်၊ စာရင်း - အားလုံး မဖြေရှင်းရသေးဘူး ဆရာ။
  - *ending*
- Choice: **U Min Thant, who wanted the rights.**
  - Partner: He wanted it signed quietly, sir. A scandal was the last thing he needed. / သူက တိတ်တိတ်လေး လက်မှတ်ထိုးချင်တာ ဆရာ။ အရှုပ်တော်ပုံ မလိုဘူး။
  - Partner: The letter's copy number, the slip and the ledger are all still unanswered, sir. / စာထဲက မိတ္တူနံပါတ်၊ ပြန်ရိုက်စာရွက်၊ စာရင်း - အားလုံး မဖြေရှင်းရသေးဘူး ဆရာ။
  - *ending*
- Choice: **Ko Aung Myint, with an old grudge.**
  - Partner: He left a year ago, sir. He could not retype a thing in that office. / ထွက်တာ တစ်နှစ်ရှိပြီ ဆရာ။ အဲဒီရုံးမှာ ဘာမှ ပြန်မရိုက်နိုင်ဘူး။
  - Partner: The letter's copy number, the slip and the ledger are all still unanswered, sir. / စာထဲက မိတ္တူနံပါတ်၊ ပြန်ရိုက်စာရွက်၊ စာရင်း - အားလုံး မဖြေရှင်းရသေးဘူး ဆရာ။
  - *ending*
- Choice: **Ko Nyan Lin after all.**
  - Partner: Sir, the room was locked and he was at the bus stop. / အခန်း သော့ခတ်ထားပြီး သူ ဘတ်စ်ကားမှတ်တိုင်မှာပါ ဆရာ။
  - Partner: The letter's copy number, the slip and the ledger are all still unanswered, sir. / စာထဲက မိတ္တူနံပါတ်၊ ပြန်ရိုက်စာရွက်၊ စာရင်း - အားလုံး မဖြေရှင်းရသေးဘူး ဆရာ။
  - *ending*

## Showing evidence
Every person answers all ten items.


### Ko Nyan Lin


**Attendance Record**
- Ko Nyan Lin: I have not handled that one. Ask whoever filed it. / အဲဒါ ကျွန်တော် မကိုင်ဖူးဘူး။ သိမ်းသူကို မေးပါ။

**Internal Correspondence**
- Ko Nyan Lin: I have not handled that one. Ask whoever filed it. / အဲဒါ ကျွန်တော် မကိုင်ဖူးဘူး။ သိမ်းသူကို မေးပါ။

**Altered Copy**
- Ko Nyan Lin: I have not handled that one. Ask whoever filed it. / အဲဒါ ကျွန်တော် မကိုင်ဖူးဘူး။ သိမ်းသူကို မေးပါ။

**Staff Statements**
- Ko Nyan Lin: I have not handled that one. Ask whoever filed it. / အဲဒါ ကျွန်တော် မကိုင်ဖူးဘူး။ သိမ်းသူကို မေးပါ။

**Communication Log**
- Ko Nyan Lin: I have not handled that one. Ask whoever filed it. / အဲဒါ ကျွန်တော် မကိုင်ဖူးဘူး။ သိမ်းသူကို မေးပါ။

**Archive Label**
- Ko Nyan Lin: I have not handled that one. Ask whoever filed it. / အဲဒါ ကျွန်တော် မကိုင်ဖူးဘူး။ သိမ်းသူကို မေးပါ။

**Accusation Letter**
- Ko Nyan Lin: Copy 3? I never had Copy 3. Mine was Copy 1, and I left it on the desk. / မိတ္တူ ၃? ကျွန်တော် မရဖူးဘူး။ ကျွန်တော့်ဟာ မိတ္တူ ၁၊ စားပွဲပေါ် ထားခဲ့တယ်။

**Handwritten Notes**
- Ko Nyan Lin: Yes, mine. Read them beside the agreement, not beside his letter. / ဟုတ်တယ်၊ ကျွန်တော့်ဟာ။ သူ့စာနဲ့ မဟုတ်ဘဲ စာချုပ်နဲ့ ယှဉ်ဖတ်ပါ။

**Key Book**
- Ko Nyan Lin: I signed that book in the morning. Look closely at the ink. / အဲဒီစာအုပ် မနက်က လက်မှတ်ထိုးတာ။ မင်ကို သေချာကြည့်ပါ။

**Original Agreement**
- Ko Nyan Lin: That is it. That is what I would not edit for. / အဲဒါပဲ။ ကျွန်တော် တည်းဖြတ်မပေးနိုင်ဘူး ဆိုတာ။

### Ma Thiri


**Accusation Letter**
- Ma Thiri: I file it. I do not decide what it means. / ကျွန်မက သိမ်းပေးရုံပါ။ အဓိပ္ပာယ်ကို မဆုံးဖြတ်ဘူး။

**Internal Correspondence**
- Ma Thiri: I file it. I do not decide what it means. / ကျွန်မက သိမ်းပေးရုံပါ။ အဓိပ္ပာယ်ကို မဆုံးဖြတ်ဘူး။

**Original Agreement**
- Ma Thiri: I file it. I do not decide what it means. / ကျွန်မက သိမ်းပေးရုံပါ။ အဓိပ္ပာယ်ကို မဆုံးဖြတ်ဘူး။

**Handwritten Notes**
- Ma Thiri: I file it. I do not decide what it means. / ကျွန်မက သိမ်းပေးရုံပါ။ အဓိပ္ပာယ်ကို မဆုံးဖြတ်ဘူး။

**Communication Log**
- Ma Thiri: I file it. I do not decide what it means. / ကျွန်မက သိမ်းပေးရုံပါ။ အဓိပ္ပာယ်ကို မဆုံးဖြတ်ဘူး။

**Archive Label**
- Ma Thiri: I file it. I do not decide what it means. / ကျွန်မက သိမ်းပေးရုံပါ။ အဓိပ္ပာယ်ကို မဆုံးဖြတ်ဘူး။

**Attendance Record**
- Ma Thiri: I typed that sheet. Please do not ask me about it standing here. / အဲဒီစာရွက် ကျွန်မ ရိုက်တာ။ ဒီမှာ ရပ်ပြီး မမေးပါနဲ့။

**Key Book**
- Ma Thiri: That is the reception book... those two times are in my writing. / ဧည့်ခံစာအုပ်ပါ... အဲဒီအချိန်နှစ်ခုက ကျွန်မ လက်ရေး။

**Altered Copy**
- Ma Thiri: My initials are on the back. I will not deny them. / နောက်ကျောက ကျွန်မ အတိုကောက်ပါ။ မငြင်းပါဘူး။

**Staff Statements**
- Ma Thiri: I locked at five. That part I will say to anyone. / ၅ နာရီ သော့ခတ်တယ်။ အဲဒါ ဘယ်သူ့ရှေ့မဆို ပြောရဲတယ်။

### U Kyaw Zin


**Attendance Record**
- U Kyaw Zin: That is a company paper. I do not see what you want me to add. / ဒါ ကုမ္ပဏီစာရွက်ပါ။ ဘာထပ်ပြောစေချင်လဲ မသိဘူး။

**Internal Correspondence**
- U Kyaw Zin: That is a company paper. I do not see what you want me to add. / ဒါ ကုမ္ပဏီစာရွက်ပါ။ ဘာထပ်ပြောစေချင်လဲ မသိဘူး။

**Staff Statements**
- U Kyaw Zin: That is a company paper. I do not see what you want me to add. / ဒါ ကုမ္ပဏီစာရွက်ပါ။ ဘာထပ်ပြောစေချင်လဲ မသိဘူး။

**Communication Log**
- U Kyaw Zin: That is a company paper. I do not see what you want me to add. / ဒါ ကုမ္ပဏီစာရွက်ပါ။ ဘာထပ်ပြောစေချင်လဲ မသိဘူး။

**Archive Label**
- U Kyaw Zin: That is a company paper. I do not see what you want me to add. / ဒါ ကုမ္ပဏီစာရွက်ပါ။ ဘာထပ်ပြောစေချင်လဲ မသိဘူး။

**Accusation Letter**
- U Kyaw Zin: My letter. A director must protect his house quickly. / ကျွန်တော့်စာပါ။ ညွှန်ကြားရေးမှူးက တိုက်ကို အမြန်ကာကွယ်ရတယ်။

**Key Book**
- U Kyaw Zin: There. Five-forty to six-fifteen, in ink. / ဟော။ ၅:၄၀ မှ ၆:၁၅၊ မင်နဲ့။
- Detective: A great deal of ink. / မင်တွေ အတော်များနေတယ်။

**Handwritten Notes**
- U Kyaw Zin: His own hand. 'Do not speak yet.' Is that an innocent man? / သူ့လက်ရေး။ 'မပြောသေးနဲ့' တဲ့။ အပြစ်မဲ့သူ ရေးမလား။

**Original Agreement**
- U Kyaw Zin: An early draft. Drafts lie around every publisher. / အစောပိုင်း မူကြမ်း။ ထုတ်ဝေတိုက်တိုင်း မူကြမ်းတွေ ပြန့်နေတာပဲ။
- Detective: A draft with a registry stamp? / မှတ်ပုံတံဆိပ်ပါတဲ့ မူကြမ်းလား။

**Altered Copy**
- U Kyaw Zin: The approved version. Please file it back. / ခွင့်ပြုပြီး ဗားရှင်း။ ပြန်သိမ်းပေးပါ။

### U Min Thant


**Attendance Record**
- U Min Thant: An internal matter of the company. Not for me to comment on. / ကုမ္ပဏီ အတွင်းရေးပါ။ ကျွန်တော် ဝင်မပြောသင့်ဘူး။

**Staff Statements**
- U Min Thant: An internal matter of the company. Not for me to comment on. / ကုမ္ပဏီ အတွင်းရေးပါ။ ကျွန်တော် ဝင်မပြောသင့်ဘူး။

**Key Book**
- U Min Thant: An internal matter of the company. Not for me to comment on. / ကုမ္ပဏီ အတွင်းရေးပါ။ ကျွန်တော် ဝင်မပြောသင့်ဘူး။

**Handwritten Notes**
- U Min Thant: An internal matter of the company. Not for me to comment on. / ကုမ္ပဏီ အတွင်းရေးပါ။ ကျွန်တော် ဝင်မပြောသင့်ဘူး။

**Communication Log**
- U Min Thant: An internal matter of the company. Not for me to comment on. / ကုမ္ပဏီ အတွင်းရေးပါ။ ကျွန်တော် ဝင်မပြောသင့်ဘူး။

**Archive Label**
- U Min Thant: An internal matter of the company. Not for me to comment on. / ကုမ္ပဏီ အတွင်းရေးပါ။ ကျွန်တော် ဝင်မပြောသင့်ဘူး။

**Internal Correspondence**
- U Min Thant: My own words. Very well: there were talks, and I wrote 'between us' because signings are delicate. / ကျွန်တော့်စကားပါ။ ကောင်းပြီ - ဆွေးနွေးခဲ့တယ်။ လက်မှတ်ရေးထိုးကိစ္စ နူးညံ့လို့ 'နှစ်ယောက်ကြား' လို့ ရေးတာ။
- *journal:* U Min Thant admits talks about the commercial rights, and says he expected the director to get approval.
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Original Agreement**
- U Min Thant: That is what he showed me. He said the board signature was a formality to follow. / သူ ပြခဲ့တာ အဲဒါပဲ။ ဘုတ်လက်မှတ်က နောက်မှ ပုံစံသက်သက် ထိုးမယ်တဲ့။

**Altered Copy**
- U Min Thant: Eighteenth of May? I had not met him on the eighteenth of May. / မေ ၁၈? မေ ၁၈ က သူနဲ့ မတွေ့ရသေးဘူး။

**Accusation Letter**
- U Min Thant: Unfortunate. I did not write it and I was not asked about it. / ကံမကောင်းစရာ။ ကျွန်တော် မရေးဘူး၊ မတိုင်ပင်ဘူး။

### Ko Aung Myint


**Accusation Letter**
- Ko Aung Myint: After my time. I cannot speak for that one. / ကျွန်တော် ထွက်ပြီးမှဟာ။ အဲဒါအတွက် မပြောနိုင်ဘူး။

**Attendance Record**
- Ko Aung Myint: After my time. I cannot speak for that one. / ကျွန်တော် ထွက်ပြီးမှဟာ။ အဲဒါအတွက် မပြောနိုင်ဘူး။

**Internal Correspondence**
- Ko Aung Myint: After my time. I cannot speak for that one. / ကျွန်တော် ထွက်ပြီးမှဟာ။ အဲဒါအတွက် မပြောနိုင်ဘူး။

**Staff Statements**
- Ko Aung Myint: After my time. I cannot speak for that one. / ကျွန်တော် ထွက်ပြီးမှဟာ။ အဲဒါအတွက် မပြောနိုင်ဘူး။

**Communication Log**
- Ko Aung Myint: After my time. I cannot speak for that one. / ကျွန်တော် ထွက်ပြီးမှဟာ။ အဲဒါအတွက် မပြောနိုင်ဘူး။

**Archive Label**
- Ko Aung Myint: After my time. I cannot speak for that one. / ကျွန်တော် ထွက်ပြီးမှဟာ။ အဲဒါအတွက် မပြောနိုင်ဘူး။

**Original Agreement**
- Ko Aung Myint: Red stamp, R-118. That is a registry original. I would know that stamp in the dark. / အနီတံဆိပ် R-118။ မှတ်ပုံတင် မူရင်းပါ။ ဒီတံဆိပ် မှောင်ထဲမှာတောင် သိတယ်။
- *journal:* Every original got a red registry stamp with an R number and went to the shelf. A retyped copy never gets one. R-118 is the real agreement.
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Altered Copy**
- Ko Aung Myint: No stamp. Whatever it says, it was never an original. We never stamped a retype. / တံဆိပ်မပါ။ ဘာရေးထားထား မူရင်း မဟုတ်ဘူး။ ပြန်ရိုက်စာ ဘယ်တော့မှ တံဆိပ်မထုဘူး။
- *journal:* Every original got a red registry stamp with an R number and went to the shelf. A retyped copy never gets one. R-118 is the real agreement.
- if `!c7_ch2 & has:ev_letter & has:ev_access & has:ev_notes & has_note:c7_claim & has_note:c7_deny & has_note:c7_meeting`:
  - **Chapter 2 unlocked**
  - Partner: Sir, the director has a meeting at half past five. Nyan Lin says ten in the morning. / ညွှန်ကြားရေးမှူးက ၅ နာရီခွဲ အစည်းအဝေးလို့ ဆိုတယ်။ ဉာဏ်လင်းက မနက် ၁၀ နာရီတဲ့ ဆရာ။
  - Detective: One of those is a memory and one is a record. Records can be wrong too. Let us see the meeting room. / တစ်ခုက မှတ်ဉာဏ်၊ တစ်ခုက မှတ်တမ်း။ မှတ်တမ်းလည်း မှားနိုင်တယ်။ အစည်းအဝေးခန်း ကြည့်ကြမယ်။
- if `c7_ch2 & !c7_ch3 & has:ev_attend & has:ev_corr & has_note:c7_mismatch & has_note:c7_revised & has_note:c7_talks`:
  - **Chapter 3 unlocked**
  - Detective: A real meeting, a real list of names, and neither says what happened. This accusation stands on records somebody has handled. / အစည်းအဝေးက အစစ်၊ စာရင်းကလည်း အစစ်။ ဒါပေမဲ့ ဖြစ်ခဲ့တာ မပြဘူး။ ဒီစွပ်စွဲချက်က တစ်ယောက်ယောက် ကိုင်ထားတဲ့ မှတ်တမ်းပေါ် ရပ်နေတယ်။
  - Partner: Then the records room, sir. Ma Thiri has left the door open for us. / ဒါဆို မှတ်တမ်းခန်းပါ ဆရာ။ မသီရိ တံခါးဖွင့်ထားပေးတယ်။
- if `c7_ch3 & !c7_ch4 & has:ev_original & has:ev_altered & has_note:c7_history & has_note:c7_retype & has_note:c7_copy3`:
  - **Chapter 4 unlocked**
  - Detective: Retyped on Tuesday afternoon. The accusation was not made until Wednesday. Someone was preparing before anything was said. / အင်္ဂါနေ့လယ်မှာ ပြန်ရိုက်တယ်။ စွပ်စွဲချက်က ဗုဒ္ဓဟူးမှ။ ဘာမှမပြောခင် တစ်ယောက်ယောက် ပြင်ဆင်နေပြီ။
  - Partner: We have two agreements and no way to say which is real, sir. Nyan Lin names a man who used to keep these shelves: Ko Aung Myint. / စာချုပ်နှစ်မျိုးရှိပြီး ဘယ်ဟာအစစ်လဲ မပြောနိုင်သေးဘူး ဆရာ။ ဒီစင်တွေ ထိန်းခဲ့သူ ကိုအောင်မြင့်ကို ဉာဏ်လင်း ညွှန်းတယ်။
  - Detective: Then we visit him. The street will take us there. / ဒါဆို သူ့ဆီ သွားမယ်။ လမ်းကနေ သွားရမယ်။
- if `c7_ch4 & !c7_ch5 & has:ev_timeline & has:ev_statements & has_note:c7_practice & has_note:c7_raised & has_note:c7_report & has_note:c7_statements & has_note:c7_concern & has_note:c7_instructed & has_note:c7_access`:
  - **Chapter 5 unlocked**
  - Detective: I think I can tell it from beginning to end. Thinking is not proving. / အစကနေ အဆုံး ပြောနိုင်ပြီ ထင်တယ်။ ထင်တာနဲ့ သက်သေပြတာ မတူဘူး။
  - Partner: The investigation room, sir. I will ask U Kyaw Zin to attend. The station is at the end of the street. / စုံစမ်းရေးခန်းပါ ဆရာ။ ဦးကျော်ဇင်ကို လာခိုင်းလိုက်မယ်။ စခန်းက လမ်းထိပ်မှာ။

**Handwritten Notes**
- Ko Aung Myint: He took my advice: copy the ledger first. He was slower than the other man. / ကျွန်တော့်အကြံ လိုက်တယ် - စာရင်း အရင်ကူး။ တခြားလူက ပိုမြန်သွားတယ်။

**Key Book**
- Ko Aung Myint: In my day nobody wrote over that book. You drew one line and signed. / ကျွန်တော်ရှိတုန်းက အဲဒီစာအုပ် ဘယ်သူမှ ထပ်မရေးဘူး။ မျဉ်းတစ်ကြောင်းဆွဲပြီး လက်မှတ်ထိုးရတယ်။

### U Kyaw Zin (investigation room)


**Attendance Record**
- U Kyaw Zin: That is a company paper. I do not see what you want me to add. / ဒါ ကုမ္ပဏီစာရွက်ပါ။ ဘာထပ်ပြောစေချင်လဲ မသိဘူး။

**Internal Correspondence**
- U Kyaw Zin: Businessmen write 'between us' every day. / လုပ်ငန်းရှင်တွေ 'နှစ်ယောက်ကြား' လို့ နေ့တိုင်းရေးတယ်။

**Staff Statements**
- U Kyaw Zin: That is a company paper. I do not see what you want me to add. / ဒါ ကုမ္ပဏီစာရွက်ပါ။ ဘာထပ်ပြောစေချင်လဲ မသိဘူး။

**Communication Log**
- if `c7_p_time`:
  - U Kyaw Zin: You have made your point about Thursday. / ကြာသပတေး ကိစ္စ ပြောပြီးပြီ။
- otherwise:
  - Detective: Read the last line. The number was under a price slip until half past eight this morning. You wrote it yesterday. / နောက်ဆုံးစာကြောင်း ဖတ်ပါ။ နံပါတ်က ဒီမနက်အထိ စျေးစာရွက်အောက်မှာ။ ခင်ဗျားက မနေ့က ရေးပြီးသား။
  - U Kyaw Zin: The bookseller telephoned me on Wednesday. He must have said it. / ဗုဒ္ဓဟူး စာအုပ်ဆိုင်ရှင် ဖုန်းဆက်တယ်။ သူပြောလို့ ဖြစ်မယ်။
  - Detective: Your own message pad says, 'which copy, not known'. / ခင်ဗျားရဲ့ မှာစာစာအုပ်မှာ 'ဘယ်မိတ္တူ မသိ' တဲ့။
  - U Kyaw Zin: Then it was a fair guess. A director may guess who would harm him. / ဒါဆို ခန့်မှန်းတာပေါ့။ ဘယ်သူ ထိခိုက်မလဲ ခန့်မှန်းခွင့်ရှိတယ်။
  - if `!c7_p_agree`:
    - Partner: He says guess, sir. Show him why he needed it to be Nyan Lin. / ခန့်မှန်းတယ်တဲ့ ဆရာ။ ဉာဏ်လင်း ဖြစ်ဖို့ ဘာကြောင့်လိုလဲ ပြလိုက်ပါ။
  - if `has_note:c7_early & c7_p_time & c7_p_agree`:
    - Detective: Your letter named Copy 3 a day before anyone could read it. You signed Copy 3 out yourself, at two o'clock, for him. / ခင်ဗျားစာက ဘယ်သူမှ မဖတ်နိုင်ခင် တစ်ရက်ကြိုပြီး မိတ္တူ ၃ ဟု ရေးတယ်။ မိတ္တူ ၃ ကို ၂ နာရီမှာ သူ့အတွက် ကိုယ်တိုင်ထုတ်တယ်။
    - Detective: And the agreement in the registry pays you, with no board behind it. Nyan Lin saw it, so he had to become a thief. / မှတ်ပုံတင်ထဲက စာချုပ်က ဘုတ်မပါဘဲ ခင်ဗျားကို ငွေပေးတယ်။ ဉာဏ်လင်း မြင်သွားလို့ သူ့ကို သူခိုးဖြစ်စေရတယ်။
    - U Kyaw Zin: ...Every paper I showed you was real. / ...ပြခဲ့သမျှ စာရွက်တိုင်း အစစ်ပါ။
    - Detective: Real paper. You chose the hours, the date and the name. / စာရွက်က အစစ်။ အချိန်၊ ရက်စွဲ၊ နာမည်ကို ခင်ဗျား ရွေးတာ။
    - Ma Thiri: I typed them. I will sign a statement saying who asked me, and what I did not ask. / ကျွန်မ ရိုက်ခဲ့တာပါ။ ဘယ်သူခိုင်းပြီး ကျွန်မ ဘာမမေးခဲ့လဲ လက်မှတ်ထိုး ထွက်ဆိုပါ့မယ်။
    - U Min Thant: He gave me Copy 3 as surety on Tuesday. My assistant lent pages to a distributor. I stayed quiet to save the signing. / အင်္ဂါနေ့ အာမခံအဖြစ် မိတ္တူ ၃ ပေးတယ်။ ကျွန်တော့်လက်ထောက်က ဖြန့်ချိသူဆီ စာမျက်နှာ ငှားမိတယ်။ လက်မှတ်ပွဲ မပျက်အောင် တိတ်နေခဲ့တာ။
    - Ko Nyan Lin: Will the staff be told? They were told the other thing. / ဝန်ထမ်းတွေကို ပြောပြမှာလား။ အရင်ဟာကို ပြောခဲ့ပြီးပြီ။
    - Detective: In writing, today. U Kyaw Zin will answer to the Criminal Investigation Department, with the board's treasurer beside us. / ဒီနေ့ပဲ စာနဲ့ ပြောမယ်။ ဦးကျော်ဇင် ရာဇဝတ်မှု စုံစမ်းရေးဌာနမှာ ဖြေရှင်းရမယ်။ ဘဏ္ဍာရေးမှူးလည်း ပါမယ်။
    - Partner: Two officers are at the door, sir. He has left his document case behind. / အရာရှိနှစ်ဦး တံခါးဝမှာပါ ဆရာ။ သူ့စာရွက်အိတ် ကျန်ခဲ့တယ်။

**Archive Label**
- U Kyaw Zin: That is a company paper. I do not see what you want me to add. / ဒါ ကုမ္ပဏီစာရွက်ပါ။ ဘာထပ်ပြောစေချင်လဲ မသိဘူး။

**Accusation Letter**
- U Kyaw Zin: I stand by every line. / စာကြောင်းတိုင်း ရပ်တည်ပါတယ်။
- Detective: Then remember the number in it. / ဒါဆို အထဲက နံပါတ်ကို မှတ်ထားပါ။

**Key Book**
- U Kyaw Zin: A secretary's untidy pen is not my crime. / အတွင်းရေးမှူး ဘောပင်မသပ်ရပ်တာ ကျွန်တော့်ပြစ်မှု မဟုတ်ဘူး။
- Detective: It clears him. It does not yet hold you. / သူ့ကို ရှင်းပေးပေမဲ့ ခင်ဗျားကို မချုပ်နိုင်သေး။

**Handwritten Notes**
- U Kyaw Zin: A man making secret copies. Thank you for reminding everyone. / လျှို့ဝှက်ကူးနေတဲ့သူ။ သတိပေးတဲ့အတွက် ကျေးဇူး။

**Original Agreement**
- if `c7_p_agree`:
  - U Kyaw Zin: A draft. I have said so. / မူကြမ်းပါ။ ပြောပြီးပြီ။
- otherwise:
  - Detective: Registry number R-118, your signature, no treasurer, and the advance to you. / မှတ်ပုံနံပါတ် R-118၊ ခင်ဗျားလက်မှတ်၊ ဘဏ္ဍာရေးမှူး မပါ၊ ကြိုတင်ငွေ ခင်ဗျားဆီ။
  - U Kyaw Zin: A draft, later corrected and approved. / မူကြမ်းပါ၊ နောက်မှ ပြင်ပြီး ခွင့်ပြုတာ။
  - Detective: Approved on 18 May, two weeks before it was written? / မရေးရသေးခင် နှစ်ပတ်အလို မေ ၁၈ မှာ ခွင့်ပြုတာလား။
  - U Kyaw Zin: ...Clerical matters. / ...စာရေးအမှားပါ။
  - if `!c7_p_time`:
    - Partner: That shows what he hid, sir. Now show that he invented the thief before there was one to find. / ဖုံးထားတာ ပြပြီ ဆရာ။ သူခိုးကို ကြိုဖန်တီးတာ ပြပါဦး။
  - if `has_note:c7_early & c7_p_time & c7_p_agree`:
    - Detective: Your letter named Copy 3 a day before anyone could read it. You signed Copy 3 out yourself, at two o'clock, for him. / ခင်ဗျားစာက ဘယ်သူမှ မဖတ်နိုင်ခင် တစ်ရက်ကြိုပြီး မိတ္တူ ၃ ဟု ရေးတယ်။ မိတ္တူ ၃ ကို ၂ နာရီမှာ သူ့အတွက် ကိုယ်တိုင်ထုတ်တယ်။
    - Detective: And the agreement in the registry pays you, with no board behind it. Nyan Lin saw it, so he had to become a thief. / မှတ်ပုံတင်ထဲက စာချုပ်က ဘုတ်မပါဘဲ ခင်ဗျားကို ငွေပေးတယ်။ ဉာဏ်လင်း မြင်သွားလို့ သူ့ကို သူခိုးဖြစ်စေရတယ်။
    - U Kyaw Zin: ...Every paper I showed you was real. / ...ပြခဲ့သမျှ စာရွက်တိုင်း အစစ်ပါ။
    - Detective: Real paper. You chose the hours, the date and the name. / စာရွက်က အစစ်။ အချိန်၊ ရက်စွဲ၊ နာမည်ကို ခင်ဗျား ရွေးတာ။
    - Ma Thiri: I typed them. I will sign a statement saying who asked me, and what I did not ask. / ကျွန်မ ရိုက်ခဲ့တာပါ။ ဘယ်သူခိုင်းပြီး ကျွန်မ ဘာမမေးခဲ့လဲ လက်မှတ်ထိုး ထွက်ဆိုပါ့မယ်။
    - U Min Thant: He gave me Copy 3 as surety on Tuesday. My assistant lent pages to a distributor. I stayed quiet to save the signing. / အင်္ဂါနေ့ အာမခံအဖြစ် မိတ္တူ ၃ ပေးတယ်။ ကျွန်တော့်လက်ထောက်က ဖြန့်ချိသူဆီ စာမျက်နှာ ငှားမိတယ်။ လက်မှတ်ပွဲ မပျက်အောင် တိတ်နေခဲ့တာ။
    - Ko Nyan Lin: Will the staff be told? They were told the other thing. / ဝန်ထမ်းတွေကို ပြောပြမှာလား။ အရင်ဟာကို ပြောခဲ့ပြီးပြီ။
    - Detective: In writing, today. U Kyaw Zin will answer to the Criminal Investigation Department, with the board's treasurer beside us. / ဒီနေ့ပဲ စာနဲ့ ပြောမယ်။ ဦးကျော်ဇင် ရာဇဝတ်မှု စုံစမ်းရေးဌာနမှာ ဖြေရှင်းရမယ်။ ဘဏ္ဍာရေးမှူးလည်း ပါမယ်။
    - Partner: Two officers are at the door, sir. He has left his document case behind. / အရာရှိနှစ်ဦး တံခါးဝမှာပါ ဆရာ။ သူ့စာရွက်အိတ် ကျန်ခဲ့တယ်။

**Altered Copy**
- U Kyaw Zin: Initials M.T. and 'instruction K.Z.' Anyone can type two letters. / M.T. နဲ့ 'K.Z. ညွှန်ကြားချက်'။ အက္ခရာနှစ်လုံး ဘယ်သူမဆို ရိုက်နိုင်တယ်။

## Journal entries

- Ch.1 · The director's account: U Kyaw Zin says Ko Nyan Lin leaked the manuscript: a late meeting on Tuesday, then the records room until 6:15.  
  ဦးကျော်ဇင်က ကိုဉာဏ်လင်း စာမူပေါက်ကြားစေသည်ဟု ဆိုသည်။ အင်္ဂါနေ့ နောက်ကျအစည်းအဝေးပြီး မှတ်တမ်းခန်းတွင် ၆:၁၅ အထိ။
- Ch.1 · The denial (Ko Nyan Lin): Ko Nyan Lin denies it and asks me to look at the original records, not at copies.  
  ကိုဉာဏ်လင်း ငြင်းဆိုပြီး မိတ္တူမဟုတ်ဘဲ မူရင်းမှတ်တမ်းများကို စစ်ရန် တောင်းဆိုသည်။
- Ch.1 · His notes (first reading): Nyan Lin's notes speak of copying a ledger page in secret. Read alone, they look like someone preparing something.  
  ဉာဏ်လင်း၏မှတ်စုတွင် စာရင်းစာမျက်နှာ တိတ်တဆိတ် ကူးရန် ပါသည်။ ဒီအတိုင်းဖတ်လျှင် တစ်ခုခု ကြံနေသလို ဖြစ်သည်။
- Ch.1 · The meeting he remembers: Nyan Lin remembers the meeting at ten on Tuesday morning, with a visitor present. He was not at any meeting at half past five.  
  အစည်းအဝေးမှာ အင်္ဂါနေ့ မနက် ၁၀ နာရီ၊ ဧည့်သည်တစ်ဦး ပါသည်ဟု ဉာဏ်လင်း ဆိုသည်။ ၅:၃၀ အစည်းအဝေး မတက်ဘူး။
- Ch.2 · The meeting table: A name card for U Min Thant was still at the meeting table. The attendance record does not name him.  
  အစည်းအဝေးစားပွဲတွင် ဦးမင်းသန့် နာမည်ကတ် ကျန်နေသည်။ တက်ရောက်စာရင်းတွင် သူ့နာမည် မပါ။
- Ch.2 · Meeting record compared: The correspondence sets the meeting at 10:00 with U Min Thant. The attendance record says 5:30 and leaves him out.  
  စာအရ အစည်းအဝေးမှာ ၁၀:၀၀၊ ဦးမင်းသန့်ပါ။ တက်ရောက်စာရင်းက ၅:၃၀ ဟုဆိုပြီး သူ့ကို ချန်ထားသည်။
- Ch.2 · Records were retyped (Ma Thiri): Ma Thiri says administrative records were retyped after the meeting. She will not yet say who asked.  
  အစည်းအဝေးပြီးနောက် မှတ်တမ်းများ ပြန်ရိုက်ခဲ့သည်ဟု မသီရိ ဆိုသည်။ ဘယ်သူခိုင်းသည် မပြောသေး။
- Ch.2 · Commercial talks (U Min Thant): U Min Thant admits talks about the commercial rights, and says he expected the director to get approval.  
  စီးပွားရေးအခွင့်အရေး ဆွေးနွေးခဲ့ကြောင်း ဦးမင်းသန့် ဝန်ခံပြီး ညွှန်ကြားရေးမှူး ခွင့်ပြုချက်ယူမည်ဟု ယုံခဲ့သည်ဆိုသည်။
- Ch.3 · The company rule: Company rule: a rights agreement needs the director and the board treasurer to sign.  
  အခွင့်အရေးစာချုပ်တွင် ညွှန်ကြားရေးမှူးနှင့် ဘဏ္ဍာရေးမှူး နှစ်ဦး လက်မှတ်လိုသည်။
- Ch.3 · Two versions of one agreement: The file copy moves the date to 18 May, adds an approval and pays the company. The shelf version is unapproved and pays U Kyaw Zin. One of the two is false.  
  ဖိုင်မိတ္တူက ရက်စွဲကို မေ ၁၈ ပြောင်း၊ ခွင့်ပြုချက်ထည့်၊ ကုမ္ပဏီကို ငွေပေးသည်ဟု ပြ။ စင်ပေါ်ဗားရှင်းက ခွင့်ပြုချက်မရှိ၊ ဦးကျော်ဇင်ကို ပေးသည်။ တစ်ခုက အတု။
- Ch.3 · The slip on the back: The file copy was retyped on Tuesday at 4:20 PM, a day before the accusation. The slip reads 'on instruction: K.Z.'  
  ဖိုင်မိတ္တူကို အင်္ဂါနေ့ ၄:၂၀ တွင် ပြန်ရိုက်သည် - စွပ်စွဲချက်မတိုင်မီ တစ်ရက်။ စာရွက်တွင် 'K.Z. ညွှန်ကြားချက်'။
- Ch.3 · The copy ledger: The copy ledger: Copy 1 editorial, Copy 2 director, Copy 3 reserve. Copy 3 was signed out on Tuesday at 2 PM by K.Z.  
  စာမူစာရင်း - မိတ္တူ ၁ တည်းဖြတ်ဌာန၊ ၂ ညွှန်ကြားရေးမှူး၊ ၃ အရန်။ မိတ္တူ ၃ ကို အင်္ဂါနေ့ ၂ နာရီတွင် K.Z. ထုတ်သွားသည်။
- Ch.3 · The director's calendar: His desk calendar reads: 'Tue 2 p.m. - M.T. - reading copy'.  
  သူ့ပြက္ခဒိန်တွင် 'အင်္ဂါ ၂ နာရီ - M.T. - ဖတ်ရန်မိတ္တူ' ဟု ပါသည်။
- Ch.3 · The key book (second reading): Under the written-over times in the key book, the first entry reads 9:40 to 9:55. Nyan Lin was in the records room in the morning, not the evening.  
  သော့စာအုပ်တွင် ပြင်ရေးထားသောအချိန်အောက်က ၉:၄၀ မှ ၉:၅၅ ဖြစ်သည်။ ဉာဏ်လင်း မနက်ပိုင်းသာ ဝင်ခဲ့သည်။
- Ch.3 · Ma Thiri's statement: Ma Thiri says U Kyaw Zin told her to retype the agreement copy, the attendance sheet and two key-book times. She thought she was correcting paperwork.  
  စာချုပ်မိတ္တူ၊ တက်ရောက်စာရင်း၊ သော့စာအုပ်အချိန်တို့ကို ဦးကျော်ဇင် ပြန်ရိုက်ခိုင်းသည်ဟု သီရိ ဆိုသည်။ စာရွက်စာတမ်းပြင်သည်ဟု ထင်ခဲ့။
- Ch.4 · He had raised it (Aung Myint): Ko Aung Myint confirms Nyan Lin spoke to him of the agreement on Monday night, before anyone accused him.  
  ဉာဏ်လင်း တနင်္လာညကပင် စာချုပ်ကိစ္စ ပြောခဲ့ကြောင်း ကိုအောင်မြင့် အတည်ပြုသည်။ စွပ်စွဲချက်မတိုင်မီ။
- Ch.4 · The record-keeping practice: Every original got a red registry stamp with an R number and went to the shelf. A retyped copy never gets one. R-118 is the real agreement.  
  မူရင်းတိုင်း အနီရောင် မှတ်ပုံတံဆိပ် R နံပါတ်ရပြီး စင်ပေါ်တင်သည်။ ပြန်ရိုက်မိတ္တူ တံဆိပ်မရ။ R-118 က စာချုပ်အစစ်။
- Ch.4 · His notes (second reading): Every point in Nyan Lin's notes is in the stamped original: money to the director, no board signature, all rights sold. He was gathering proof, not stealing.  
  ဉာဏ်လင်း၏မှတ်စုပါ အချက်တိုင်း မူရင်းတွင် ရှိသည်။ သူ သက်သေစုနေခြင်းဖြစ်ပြီး ခိုးခြင်းမဟုတ်။
- Ch.4 · Statements compared: Thiri locked the records room at 5:00. Daw Hla left with Nyan Lin at 4:50. The director's 6:15 cannot be true.  
  သီရိက ၅:၀၀ တွင် သော့ခတ်သည်။ ဒေါ်လှနှင့် ဉာဏ်လင်း ၄:၅၀ ထွက်သည်။ ညွှန်ကြားရေးမှူး၏ ၆:၁၅ မမှန်နိုင်။
- Ch.4 · The communication log: A price slip hid the copy stamp. The number was first read on Thursday at 8:30. The director's letter named it on Wednesday at 4:00.  
  စျေးနှုန်းစာရွက်က မိတ္တူနံပါတ်ကို ဖုံးထားသည်။ ကြာသပတေး ၈:၃၀ မှ ဖတ်ရသည်။ ညွှန်ကြားရေးမှူး၏စာက ဗုဒ္ဓဟူး ၄:၀၀ တွင် နံပါတ်ပါနေသည်။
- Ch.5 · What the letter knew: The accusation was written with a fact nobody had yet discovered. Only someone who handled Copy 3 could know it.  
  စွပ်စွဲစာတွင် ဘယ်သူမှ မသိသေးသော အချက်ပါသည်။ မိတ္တူ ၃ ကို ကိုင်ဖူးသူသာ သိနိုင်သည်။
- Ch.5 · An archive label: A printed archive label from the director's case: five short strokes, 'VII - C3', and below it 'IV - 09:25, V - 0418, VI - CL-9'.  
  ညွှန်ကြားရေးမှူး၏ အိတ်မှ မှတ်တမ်းတံဆိပ် - မျဉ်းတို ၅ ကြောင်း၊ 'VII - C3'၊ အောက်တွင် 'IV - 09:25, V - 0418, VI - CL-9'။
- Ch.4 · A year-old doubt: A year ago Aung Myint noted that a cabinet copy differed from its shelf original, and got no answer.  
  မနှစ်က ဗီရိုမိတ္တူနှင့် စင်မူရင်း ကွဲကြောင်း အောင်မြင့် မှတ်ခဲ့ပြီး အဖြေမရ။

## Puzzles


### THE MEETING, TWICE TOLD (`c7_meet`)
Compare the attendance record with the correspondence. One answer in each column.

- When was the meeting set? -> **Tue, 10:00 AM**
- Who is missing from the sheet? -> **U Min Thant**
- What does the changed sheet suggest? -> **Nyan Lin was here after hours**

### ONE AGREEMENT, TWO STORIES (`c7_history`)
Click, on the shelf version, everything the filed copy changed.

- The date was moved before the dispute
- An approval was added
- The money changed hands on paper

### FOUR DAYS IN ORDER (`timeline`)
Click a clue, then click its time. Click a placed clue to take it back.

- Mon 3 PM: Message: the buyer is invited
- Tue 10 AM: Nyan Lin refuses at the meeting
- Tue 4:20 PM: The records are retyped
- Wed 4 PM: Letter names Copy 3
- Wed 6:30 PM: Staff are told he did it
- Thu 8:30 AM: The stamp is first read

## Detective Board

- **Who was falsely accused?** clues: "c7_deny", "c7_statements". Ko Nyan Lin: he denies it, and he had left before the hour he is accused of. -> Ko Nyan Lin was falsely accused of leaking the manuscript.
- **What was manipulated?** clues: "c7_mismatch", "c7_history". The meeting record and the agreement copy both differ from what really happened. -> Company records and the documents that support them were manipulated.
- **Why did the accusation appear convincing?** clues: "c7_access", "c7_revised". The book and the papers were real; times were written over and copies retyped. -> Real records were selectively altered and shown in a misleading context.
- **What was being concealed?** clues: "c7_concern", "c7_practice". His notes match the stamped original: money to the director, no board signature. -> An unauthorized commercial agreement over the confidential manuscript.
- **Who orchestrated the false accusation?** clues: "c7_instructed", "c7_copy3", "c7_early". He ordered the retyping, took Copy 3 himself, and named it before anyone could know. -> U Kyaw Zin orchestrated the accusation to hide his own agreement.

## Hints

- The street: Go in by the front door. | Chapter 4: the workshop is bottom right. Chapter 5: the station is bottom left.
- Reception: Talk to Nyan Lin and open the desk for the key book. | Later: ask Ma Thiri, and ask Nyan Lin again.
- Office: The director, then his desk. | The desk changes as the chapters go on.
- Meeting room: Table first, then Min Thant, then lay the records side by side on the screen.
- Records room: Cabinet for the filed copy, shelf for the other, then the desk lamp. | Do not leave before reading the copy ledger on the shelf.
- Workshop: Ask him everything, then search the desk. | Still stuck: Ma Thiri (who told her), Nyan Lin (notes), key book (heavy figures).
- Investigation room: Click the board: events first, then the five questions. | Drag onto the director: the proof of what he knew too early, and the proof of what he hid. | The communication log and the original agreement.
- Looking closer: Read the key book, then the heavy figures on it.
- Looking closer: The log and the statements both matter.
- Two accounts: Read the Monday message for the time. | Who wrote back on Tuesday, and is he on the sheet?
- The agreement: Compare line by line. | Three lines differ: date, approval, payee.
- Four days: Use the messages, the slip, the letter and the log. Their times are written on them. | The meeting was at ten; the retyping came after it; the stamp was read last.
- Accused: What he says, and what the statements show.
- Manipulated: The meeting and the agreement.
- Convincing: A real book written over, a real copy retyped.
- Concealed: His notes, and how to tell an original.
- Who: Who gave the instruction, who took Copy 3, and who knew too early.
