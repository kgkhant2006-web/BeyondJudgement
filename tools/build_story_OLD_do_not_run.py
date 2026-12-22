import json
def T(my,en=None,ja=None): return {"my":my,"en":en if en is not None else my,"ja":ja if ja is not None else (en if en is not None else my)}
def L(spk,my,en,ja,mood=None):
    if mood is None and spk=="detective":   # the detective's pose follows what he says
        e=en.strip()
        if e.endswith("?"): mood="confused"
        elif e.endswith("...") or e.endswith("…"): mood="think"
    return [spk,my,en,ja]+([mood] if mood else [])
def A(op,**k): d={"do":op}; d.update(k); return d
def dlg(i): return A("dialogue",id=i)
def give(i): return A("give",item=i)
def note(i): return A("note",id=i)
def setf(f): return A("flag",set=f)
def goto(s): return A("goto",scene=s)
def toast(en): return A("toast",text=T(en))
def scare(k): return A("scare",id=k)
def elev(scene,f,t): return A("elevator",scene=scene,**{"from":f,"to":t})
def EX(scene,label="Leave",edge=True): return {"scene":scene,"label":label,"edge":edge}
S={}
S["start"]="entrance"
S["chars"]={
 "detective":{"name":"Detective","sprite":"chars/detective.png"},"police":{"name":"Police","sprite":"chars/police.png"},
 "aye":{"name":"Aye Myat Kyi Phyu","sprite":"chars/aye.png"},"thet":{"name":"Thet Paing Min","sprite":"chars/thet.png"},
 "kaung":{"name":"Kaung Khant Kyaw","sprite":"chars/kaung.png"},"jue":{"name":"Jue Nadi Lwin","sprite":"chars/jue.png"},
 "hein":{"name":"Hein Tay Zar","sprite":"chars/hein.png"},"nang":{"name":"Nang Khin","sprite":"chars/nang.png"},
 "phyo":{"name":"Phyo Ei Zin","sprite":"chars/phyo.png"},"headmaster":{"name":"Zin Paing (Headmaster)","sprite":"chars/headmaster.png"},
 "student":{"name":"Student"},"others":{"name":"Other Students"}}
S["items"]={
 "medical_report":{"name":T("Medical Report"),"img":"items/medical_report.png","desc":T("ဆေးစစ်ချက် ရလဒ်ကို ရယူရန် သက်ဆိုင်ရာ အဖွဲ့အစည်းထံ တင်ပြပါ။","Hand the report to the right person to get the results.","結果を知るには、担当者に診断書を渡してください。"),
   "big":["items/medical_report_paper.png"],"bigWhen":"received_medical_results"},
 "phone":{"name":T("Phyo's Phone"),"img":"items/phone.png","desc":T("Phyo's phone. Try it on her body to get her call log.")},
 "call_log":{"name":T("Phyo's Call Log"),"img":"items/phone_calllog.png","desc":T("Last call and last message on Phyo's phone."),"big":["items/phone_calllog.png","items/phone_message.png"]},
 "locker_key":{"name":T("Locker Key"),"img":"items/key.png","desc":T("A key found in the bag. Use it on Phyo's locker.")},
 "photo":{"name":T("Photo"),"img":"items/photo.png","desc":T("A photo of Phyo with a boy. Show it to someone who knows her."),"big":["items/photo.png"]},
 "knife":{"name":T("Knife"),"img":"items/knife.png","desc":T("A bloody knife found near the body.")},
 "iron_stick":{"name":T("Broken Metal Rod"),"img":"items/iron_stick.png","desc":T("A broken metal rod from the window sill.")},
 "wallet":{"name":T("Wallet"),"img":"items/wallet.png","desc":T("A wallet found in the storage room. Whose is it?")}}
S["notes"]={
 "head_injury":{"text":T("Head Injury – Primary cause of death."),"src":"Medical Report"},
 "abdominal":{"text":T("Abdominal Wound – Secondary injury."),"src":"Medical Report"},
 "call_log":{"text":T("Phyo called 🐼 (09xxxxx) 30 minutes before her death and sent the text message \"I love you\" in a specific language."),"src":"Phyo's Phone"},
 "h_threatened":{"text":T("Hein threatened Phyo."),"src":"Aye Myat Kyi Phyu"},
 "j_called_a":{"text":T("Jue called Aye."),"src":"Aye Myat Kyi Phyu"},
 "t_k_unsure":{"text":T("Kaung's departure time is uncertain."),"src":"Thet Paing Min"},
 "k_not_home":{"text":T("Kaung did not go back home early."),"src":"Kaung Khant Kyaw"},
 "j_threat":{"text":T("09xxxxx threatened Jue and forced her to lure Aye."),"src":"Jue Nadi Lwin","phone":True},
 "n_knife":{"text":T("Nang borrowed the knife that was found near the dead body."),"src":"Zin Paing (Headmaster)"},
 "n_other":{"text":T("It is possible that another student took the knife."),"src":"Nang Khin"},
 "h_wallet":{"text":T("Hein's wallet was found in the storage room near the toilet."),"src":"Thet Paing Min"}}
S["reviewNeeds"]="has_note:head_injury & has_note:n_knife & has_note:n_other & has_note:h_threatened & has_note:k_not_home & has_note:h_wallet & has_note:j_threat"
S["review"]=[
 T("Nang borrowed the knife, and it was found near the body.","N ငှားခဲ့တဲ့ဓားက အလောင်းအနားမှာ ရှိနေခဲ့တယ်။","ナンが借りたナイフは遺体のそばにあった。"),
 T("Nang said another student took the knife.","N က ဓားကို တခြားသူတစ်ယောက်က ယူသွားသည်ဟု ထွက်ဆို။","ナンは別の生徒がナイフを持ち出したと話した。"),
 T("Kaung was seen near the booth before the knife went missing.","ဓားမပျောက်ခင် booth အနားမှာ K ကို မြင်ခဲ့။","ナイフがなくなる前、ブース付近でカウンが目撃された。"),
 T("On the day, Phyo argued with Hein and Nang.","အခင်းဖြစ်တဲ့နေ့ P သည် H နှင့် N တို့နှင့် စကားများခဲ့။","当日、フィョーはヘインとナンと口論した。"),
 T("Kaung said he went home early, but stayed until the event ended.","K သည် အစောပြန်သည်ဟုပြောပြီး ပွဲပြီးတဲ့အထိ ရှိနေခဲ့။","カウンは早退したと言ったが、イベントが終わるまで残っていた。"),
 T("Kaung was the first to notice Jue acting strangely.","J မူမမှန်တာကို ပထမဆုံးသတိထားမိသူသည် K ဖြစ်တယ်။","ジュエの様子がおかしいことに最初に気付いたのはカウン。"),
 T("Hein said he would kill Phyo.","H သည် P ကိုသတ်မည်ဟု ပြောဆိုခဲ့။","ヘインはフィョーを殺すと言った。"),
 T("Hein entered the storage room.","H သည် စတိုခန်းသို့ ဝင်ခဲ့သည်။","ヘインは倉庫に入った。"),
 T("Phyo's main cause of death was a head injury.","P သေဆုံးရသည့် အဓိကအကြောင်းရင်းမှာ ဦးခေါင်းတွင် ရှိသော ဒဏ်ရာဖြစ်တယ်။","フィョーの主な死因は頭部の傷。")]
S["ending"]=T("[Placeholder] Kaung Khant Kyaw was the one Phyo called last. She had nicknamed him \"Panda\" since childhood, and the German text she sent him was meant only for him.\n\nReplace this text with your base story: story/case1.json → \"ending\".")
D={}
D["d_entrance"]=[L("police","စုံထောက်ကြီး ရောက်လာပြီလားခင်ဗျာ။","Detective, you've arrived.","刑事さん、到着されたんですね。"),
 L("detective","ဟုတ်တယ်။ အခြေအနေ ဘယ်လိုရှိလဲ။","Yes. What's the situation?","ああ。状況はどうだ？"),
 L("police","အခင်းဖြစ်တဲ့နေရာကို အဆင်သင့်ပြင်ဆင်ထားပါတယ်။ ကျွန်တော် လိုက်ပြပေးပါမယ်။","The crime scene is ready. I'll show you the way.","現場は準備できています。ご案内します。"),
 L("detective","ကောင်းပြီ။ အရင်ဆုံး အခင်းဖြစ်တဲ့နေရာကို သွားကြည့်ရအောင်။","Good. Let's go and see the crime scene first.","よし。まず現場を見に行こう。")]
D["hm_detective"]=[L("detective","ဟမ်…","Hm…","ふむ…")]
D["police_inside"]=[L("police","အထဲကိုဝင်ပါ…","Please go inside…","中へどうぞ…")]
D["toilet_intro"]=[L("detective","ဒီနေရာမှာလား ငါစစ်ဆေးကြည့်လိုက်မယ်","Is it here? Let me take a look.","ここか。調べてみよう。")]
D["police_stalls"]=[L("police","toilet အခန်းတွေကို စစ်ဆေးကြည့်ပါ","Please check the toilet stalls.","トイレの個室を調べてください。")]
D["wrong_stall"]=[L("detective","ဟာ...အလောင်းမရှိတော့ဘူး။","Huh... there's no body.","あれ…遺体がない。"),
 L("police","စုံထောက်ကြီး အခန်းမှားဖွင့်နေတာ။","Detective, you've opened the wrong stall.","刑事さん、開ける個室が違いますよ。")]
D["right_stall"]=[L("detective","ဒီအခန်းထဲမှာပဲ...","It's in this stall...","この個室の中か…")]
D["body_exam"]=[L("detective","ဦးခေါင်းနဲ့ ဗိုက်မှာ ဒဏ်ရာတွေပါလား။ အသေးစိတ်သိရဖို့ ဆေးစစ်ချက် လိုမယ်...","Wounds on the head and the stomach... I need a medical report for the details...","頭と腹に傷がある…詳しく知るには診断書が必要だ…")]
D["report_result"]=[L("police","ဆေးစစ်ချက်အဖြေ ထွက်လာပါပြီ။","The medical results are out.","検査結果が出ました。")]
D["bag_found"]=[L("detective","အမှုနဲ့ ပတ်သက်တဲ့ သဲလွန်စ တစ်ခုခုများရှိမလား... ဒါ Locker သော့ပဲ။","Is there any clue related to the case...? This is a locker key.","事件に関する手がかりは…？これはロッカーの鍵だ。")]
D["photo_found"]=[L("detective","ဒါက P ပဲ... သူနဲ့အတူရှိနေတဲ့သူက ဘယ်သူလဲ။","That's P... who is the person with her?","これはフィョーだ…一緒に写っているのは誰だ？"),
 L("detective","သူတို့နှစ်ယောက်က ရင်းနှီးပုံရတယ်။","The two of them seem close.","二人は親しそうだ。"),
 L("detective","ဒီပုံကိုတော့ သိမ်းထားသင့်တယ်။","I should keep this photo.","この写真は保管しておくべきだ。")]
D["class_intro"]=[L("detective","မင်္ဂလာပါ။ ကျွန်တော်က ဒီအမှုကို စုံစမ်းနေတဲ့ စုံထောက်ပါ။ အဲ့နေ့က ဖြစ်ခဲ့တာလေးတွေကို မေးချင်လို့ပါ။","Hello. I'm the detective investigating this case. I'd like to ask about what happened that day.","こんにちは。この事件を調べている刑事です。あの日のことを伺いたいのです。")]
D["a_q1"]=[L("detective","P နဲ့ပတ်သက်ပြီး အဲ့နေ့မှာ ထူးခြားတာတစ်ခုခု ဖြစ်ခဲ့သေးလား။","Did anything unusual happen that day, involving P?","あの日、Pに関して何か変わったことはあった？"),
 L("aye","P က သူ့ကောင်လေး H နဲ့ စကားများထားလို့ စိတ်မကောင်းဖြစ်နေခဲ့တာပါ။","P had argued with her boyfriend H, so she was feeling down.","PはボーイフレンドのHとケンカして、落ち込んでいました。"),
 L("detective","H ဆိုတာ P ရဲ့ ရည်းစားလား။","H is P's boyfriend?","HってPの恋人？"),
 L("aye","ဟုတ်ပါတယ်။ P ကိုသတ်ချင်တယ်အထိပါပြောလို့ ကျွန်မတို့တောင် တော်တော်ဒေါသထွက်ခဲ့တာ။","Yes. He even said he wanted to kill P, so even we got really angry.","はい。Pを殺したいとまで言ったので、私たちもかなり怒りました。")]
D["a_q2"]=[L("aye","ကျွန်မဆီ unknown number နဲ့ အိမ်မှာ အရေးပေါ်ကိစ္စရှိလို့ အမြန်ပြန်ခဲ့ပါဆိုပြီး ကောင်မလေးတစ်ယောက် လှမ်းခေါ်တာ။","A girl called me from an unknown number, saying there was an emergency at home and to come back quickly.","知らない番号から女の子が電話してきて、家で緊急事態だからすぐ戻ってと言われたんです。"),
 L("detective","အဲ့ကောင်မလေးက ဘယ်သူလဲ။","Who was that girl?","その女の子は誰だ？"),
 L("aye","ကျွန်မတို့အခန်းထဲက Jue Nadi Lwin အသံနဲ့တော့ တော်တော်တူတယ်။","Her voice sounded a lot like Jue Nadi Lwin from our class.","同じクラスのジュエ・ナディ・ルインの声にかなり似ていました。")]
D["a_q3"]=[L("detective","ဒီဖုန်းနံပါတ်ကိုသိလား။","Do you know this phone number?","この電話番号を知っているか？"),L("aye","မသိပါဘူး။","I don't know it.","知りません。")]
D["a_photo"]=[L("detective","ဒီဓာတ်ပုံထဲကသူက P နဲ့ ဘယ်လိုပတ်သက်လဲ။","How is the person in this photo related to P?","この写真の人はPとどういう関係だ？"),
 L("aye","အဲ့တာ K ပါ။ P ရဲ့ ငယ်သူငယ်ချင်း။","That's K. P's childhood friend.","それはKです。Pの幼なじみ。"),
 L("detective","အဲ့နေ့ကရော သူပွဲမှာရှိလား။","Was he at the event that day?","あの日、彼はイベントにいたか？"),
 L("aye","နေမကောင်းဘူးဆိုပြီး အစောပြန်သွားတာ။","He said he wasn't feeling well and went home early.","具合が悪いと言って早退しました。")]
D["t_q1"]=[L("detective","အဲ့နေ့က ထူးဆန်းတာတွေ ဘာဖြစ်ခဲ့သေးလဲ။","Did anything strange happen that day?","あの日、何か変わったことはあったか？"),L("thet","ကျွန်တော်က ကျွန်တော့်သူငယ်ချင်းတွေနဲ့ရှိနေတာပါ။","I was with my friends.","僕は友達と一緒にいました。")]
D["t_q2"]=[L("detective","Jue Nadi Lwin ကိုတွေ့မိသေးလား။","Did you see Jue Nadi Lwin?","ジュエ・ナディ・ルインを見かけたか？"),
 L("thet","တွေ့မိပါတယ်။ ပွဲမပြီးခင် K နဲ့စကားပြောနေတာ။","Yes. Before the event ended she was talking with K.","見かけました。イベントが終わる前にKと話していました。"),
 L("detective","K က အစောပြန်သွားတာမဟုတ်လား။","Didn't K go home early?","Kは早退したんじゃないのか？"),
 L("thet","မဟုတ်ပါဘူး။ ကျွန်တော် သေချာတွေ့ခဲ့တာပါ။","No. I clearly saw him.","違います。僕ははっきり見ました。")]
D["k_q1"]=[L("detective","အဲ့နေ့က အိမ်ကို အစောပြန်ခဲ့တယ်ဆိုတာ အမှန်လား။","Is it true you went home early that day?","あの日、早退したというのは本当か？"),
 L("kaung","ဟုတ်ပါတယ်။ ကျွန်တော် နေမကောင်းလို့ပါ။","Yes. I wasn't feeling well.","はい。体調が悪かったので。"),
 L("detective","မင်းကို ကောင်လေးတစ်ယောက်က ပွဲမပြီးခင်တွေ့ခဲ့တယ်လို့ပြောတယ်။","A boy said he saw you before the event ended.","ある男の子が、イベント前に君を見たと言っている。"),
 L("kaung","အာ...ဟုတ်ပါတယ်။ ကျွန်တော် အဲ့အချိန်တုန်းက P ကိုရှောင်ချင်လို့ပါ။","Ah... yes. At that time I wanted to avoid P.","あ…はい。あの時はPを避けたかったんです。"),
 L("detective","ဘာလို့ ရှောင်ချင်ခဲ့တာလဲ။","Why did you want to avoid her?","なぜ避けたかったんだ？"),
 L("kaung","ကျွန်တော့်ကို ငြင်းသွားလို့။","Because she turned me down.","僕を振ったからです。"),
 L("detective","ဟာ...သူ့မှာရည်းစားရှိတာကို အဟမ်း...ထားပါ။ အဲ့ဆို မင်းလည်း ပွဲပြီးတဲ့အထိ ရှိနေတာပေါ့။","Ah... she had a boyfriend... ahem, never mind. So you stayed until the event ended.","ああ…彼女には恋人がいたからな…ゴホン、まあいい。つまり君はイベントが終わるまでいたんだな。")]
D["k_q2"]=[L("detective","အဲ့နေ့က J နဲ့စကားပြောခဲ့သေးလား။","Did you talk to J that day?","あの日、Jと話したか？"),
 L("kaung","ပြောခဲ့ပါတယ်။ သူပုံစံကြည့်ရတာ မူမမှန်နေလို့ မေးကြည့်ရုံပါ။","Yes. She looked off, so I just asked her about it.","話しました。様子がおかしかったので聞いただけです。")]
D["j_q1"]=[L("detective","A ဆီကို အမည်မသိနံပါတ်တစ်ခုကနေ ဖုန်းဝင်ခဲ့တယ်။ ဖုန်းထဲကအသံဟာ မင်းအသံနဲ့ ဆင်တူတယ်လို့ သက်သေတစ်ယောက်က ပြောထားတယ်။","Aye got a call from an unknown number. A witness says the voice sounded like yours.","アイエに知らない番号から電話があった。声が君に似ていたと証人が言っている。"),
 L("detective","အမှန်အတိုင်း ပြောပြပါ။ အဲ့ဒီဖုန်းနဲ့ ပတ်သက်ပြီး မင်းသိထားတာရှိလား။","Tell me the truth. Do you know anything about that call?","正直に話してくれ。その電話について何か知っているか？"),
 L("jue","ဟုတ်ပါတယ်။ ကျွန်မ ဖုန်းဆက်ခဲ့တာပါ။ ဒါပေမဲ့ ကျွန်မဆန္ဒနဲ့ လုပ်ခဲ့တာ မဟုတ်ပါဘူး။","Yes. I made the call. But I didn't do it of my own will.","はい。私が電話しました。でも自分の意思でやったのではありません。"),
 L("jue","ကျွန်မဆီကို Anonymous Message တွေ ပို့ပြီး ခြိမ်းခြောက်ခဲ့တာပါ။","I was threatened with anonymous messages.","匿名のメッセージで脅されたんです。"),
 L("detective","အဲ့ဆို မင်းဆီစာပို့တဲ့ သူရဲ့ဖုန်းနံပါတ်ပြနိုင်မလား။","Then can you show me the number of the person who sent them?","では、そのメッセージを送った相手の番号を見せてくれるか？"),
 L("jue","ဟုတ်ကဲ့ ရပါတယ်။","Yes, I can.","はい、できます。")]
D["j_thought"]=[L("detective","P ကိုသတ်ခဲ့တဲ့ သူက P နဲ့ရင်းနှီးတဲ့သူထဲကပဲ ဖြစ်မယ်။","Whoever killed P must be someone close to P.","Pを殺したのはPと親しい人間の中にいるはずだ。")]
D["j_q2"]=[L("detective","အဲ့နေ့က K နဲ့စကားပြောခဲ့သေးလား။","Did you talk to K that day?","あの日、Kと話したか？"),L("jue","ဟုတ် ပြောခဲ့ပါတယ်။","Yes, I did.","はい、話しました。"),
 L("detective","ဘာတွေပြောခဲ့လဲ ပြောပြပေးပါ။","Tell me what you talked about.","何を話したのか教えてくれ。"),L("jue","ဘာမှထွေထွေထူးထူးမဟုတ်ပါဘူး။","Nothing special.","特に何でもありません。")]
D["j_bye"]=[L("detective","အခုလိုဖြေပေးတာ ကျေးဇူးတင်ပါတယ်။","Thank you for answering.","答えてくれてありがとう。")]
D["hm_help"]=[L("headmaster","ကျွန်တော်ဘာများကူညီပေးရမလဲ","How may I help you?","何かお手伝いできますか？")]
D["hm_knife"]=[L("detective","ဒီဓားက ကျောင်းပိုင်ဓားလားမသိဘူး။","I wonder if this knife belongs to the school.","このナイフは学校のものだろうか。"),
 L("detective","အဲ့ဒီနေ့မှာ ကျောင်းပစ္စည်းတွေ ငှားယူထားတဲ့ စာရင်းကို ကြည့်လို့ရမလားခင်ဗျာ။","May I see the list of school items borrowed that day?","その日に貸し出された備品の記録を見せてもらえますか？"),
 L("headmaster","ရပါတယ်။ ဘာပစ္စည်းကို ရှာနေတာလဲ။","Of course. What are you looking for?","いいですよ。何をお探しですか？"),
 L("detective","အဲ့ဒီနေ့က ဓားတစ်ချောင်း ငှားယူထားတာ ရှိမရှိ စစ်ချင်လို့ပါ။","I want to check whether a knife was borrowed that day.","その日にナイフが貸し出されたか確認したいのです。"),
 L("headmaster","ခဏလေးပါ။ စာရင်းကို ရှာပေးပါမယ်။","One moment. I'll find the record.","少々お待ちを。記録を探します。"),
 L("headmaster","ရှိတယ်။ ဒီဓားက နန်းခင်ငှားခဲ့တာပဲ။ ပြန်တောင်မအပ်ရသေးဘူး။","Here it is. Nang Khin borrowed this knife. It hasn't even been returned yet.","ありました。このナイフはナン・キンが借りています。まだ返却されていません。")]
D["hm_q1"]=[L("detective","P အကြောင်း ပြောပြပေးလို့ရမလားဗျ။","Could you tell me about P?","Pについて教えていただけますか？"),L("headmaster","P က ကျောင်းမှာ စာအရမ်းတော်တဲ့ ကလေးပါ။","P was a very bright student at this school.","Pはこの学校でとても成績の良い子でした。")]
D["hm_q2"]=[L("detective","P နဲ့ N က ဘယ်လိုပတ်သက်တာလဲ။","How are P and N connected?","PとNはどういう関係ですか？"),
 L("headmaster","ကလေးနှစ်ယောက်က မတည့်ကြဘူး။ ခဏတိုင်းရန်ဖြစ်လို့ တစ်ခါတစ်လေကျ ကျောင်းက ဆရာမတွေပါတားယူရတယ်။","Those two didn't get along. They fought so often that teachers sometimes had to step in.","二人は仲が悪く、よくケンカして、時には先生が止めに入るほどでした。")]
D["n_q1"]=[L("detective","ဒီဓားကို ကြည့်ပါဦး။ မင်းငှားခဲ့တဲ့ ဓားလား။","Take a look at this knife. Is it the one you borrowed?","このナイフを見てくれ。君が借りたものか？"),L("nang","ဟုတ်ပါတယ်။","Yes.","はい。"),
 L("detective","ဒါဆို ဓားကို ပြန်အပ်ဖို့ ဘာလို့ မလုပ်ခဲ့တာလဲ။","Then why didn't you return it?","ではなぜ返さなかった？"),
 L("nang","ကျွန်မပြန်လာတော့ ဓားမရှိတော့တာနဲ့ တစ်ယောက်ယောက်သုံးဖို့ ယူသွားတယ်ထင်ပြီး လိုက်မမေးမိတာ။","When I came back the knife was gone, and I figured someone had taken it to use, so I didn't ask.","戻るとナイフがなくなっていて、誰かが使うために持って行ったと思い、聞きませんでした。"),
 L("detective","ဘယ်ကနေပြန်လာတာ။","Where did you come back from?","どこから戻ってきたんだ？"),L("nang","...P နဲ့ရန်ဖြစ်ပြီး။","...After fighting with P.","…Pとケンカした後です。"),
 L("detective","ဒီဓားကို အခင်းဖြစ်တဲ့နေရာနားက အမှိုက်ပုံးထဲမှာ တွေ့ထားတာ။","This knife was found in the trash can near the scene.","このナイフは現場近くのゴミ箱で見つかった。"),
 L("nang","ဘာ...? ကျွန်မကိုပဲ သက်သက်ချောက်ချနေတာပဲ ဖြစ်မှာပါ။","What...? Someone must be trying to frame me.","え…？きっと誰かが私をはめようとしているんです。")]
D["n_q2"]=[L("detective","အဲ့နေ့က ထူးဆန်းတာဘာဖြစ်ခဲ့သေးလဲ။","Did anything strange happen that day?","あの日、何か変わったことは？"),
 L("nang","ဘာမှ မဖြစ်ပါဘူး။ ခဏ...","Nothing. Wait...","何もありません。待って…"),
 L("nang","ကျွန်မ ပြန်လာတော့ booth နားကနေ K ကုတ်ချောင်း ကုတ်ချောင်းနဲ့ ထွက်သွားတာတော့တွေ့လိုက်တယ်။","When I came back, I saw K sneaking away from near the booth.","戻ってくると、ブースの近くからKがこそこそ出て行くのを見ました。"),
 L("detective","မင်းတကယ်ပြောတာလား။","Are you telling the truth?","本当のことを言っているのか？"),L("nang","ဟုတ် ပါတယ် မလိမ်ပါဘူး။","Yes, I'm not lying.","はい、嘘ではありません。")]
D["h_q1"]=[L("detective","မင်း P ကိုသတ်မယ်လို့ ပြောခဲ့တယ်ဆို။","You said you'd kill P, didn't you?","君はPを殺すと言ったそうだな。"),L("hein","အဲ့တာ စိတ်တိုတုန်း ပြောခဲ့ မိတာပါ။","I only said that in anger.","あれは腹が立って言ってしまっただけです。")]
D["h_q2"]=[L("detective","ဒီအိတ်က မင်းအိတ်လား။","Is this wallet yours?","この財布は君のか？"),L("hein","ဟုတ် ဟုတ်ပါတယ် စုံထောက်ကြီးဘယ်လိုတွေ့တာလဲ။","Yes, it is. Detective, how did you find it?","はい、そうです。刑事さん、どこで見つけたんですか？"),
 L("detective","စတိုခန်းထဲမှာ တွေ့ခဲ့တာ။ အဲ့ထဲ မင်းဘာသွားလုပ်တာလဲ။","In the storage room. What were you doing in there?","倉庫で見つけた。そこで何をしていた？"),
 L("hein","အက အဖွဲ့ကခုံလိုလို့ သွားယူတာပါ။","I went to get chairs for the dance group.","ダンス部の椅子が必要で取りに行きました。"),
 L("hein","အဲ့နောက်ပိုင်း အဲ့အခန်းထဲ ထပ်မဝင်ခဲ့ပါဘူး။","I never went into that room again after that.","その後、あの部屋には入っていません。")]
D["wallet_look"]=[L("detective","ဒီအိတ်ကို မြင်ဖူးလား။","Have you seen this wallet?","この財布を見たことがあるか？")]
D["wallet_t"]=[L("detective","ဒီအိတ်ကို မြင်ဖူးလား။","Have you seen this wallet?","この財布を見たことがあるか？"),L("thet","ဟုတ် အဲ့တာ ကျွန်တော့်သူငယ်ချင်း H ရဲ့အိတ်ပဲ။","Yes, that's my friend H's wallet.","はい、それは友達のHの財布です。"),
 L("detective","H ဆိုတာ...","H is...","Hというのは…"),L("thet","P ရဲ့ကောင်လေး H လေ။","P's boyfriend, H.","Pの恋人のHです。")]
D["wallet_other"]=[L("@","မမြင်ဖူးပါဘူး။","I've never seen it.","見たことがありません。")]
D["window_open"]=[L("detective","ဟင်... ဒီတံခါးက ဘာလို့ပွင့်နေတာလဲ။","Huh... why is this window open?","おや…なぜこの窓が開いているんだ？")]
D["window_zoom"]=[L("detective","သံချောင်း အကျိုးတစ်ခုက ဘာလို့ဒီနားရောက်နေတာလဲ။","Why is a broken piece of metal rod here?","なぜこんなところに壊れた鉄の棒があるんだ？")]
D["chair_rod"]=[L("detective","နေပါဦး။ ဒီခုံရဲ့အပိုင်းအစက ဘာလို့ အပြင်ရောက်နေတာလဲ။","Wait. Why did a piece of this chair end up outside?","待てよ。この椅子の破片はなぜ外にあるんだ？"),
 L("detective","ဒီအခန်းထဲ ဘယ်သူဝင်ခဲ့တာလဲ။","Who came into this room?","この部屋に誰が入ったんだ？")]
D["final_other"]=[L("detective","အမှုနဲ့တော့ မဆိုင်ဘူး။ ဒါပေမဲ့ ဦးလေးကို တစ်ခုကူညီပါလား။","This has nothing to do with the case, but could you help me with something?","事件とは関係ないんだが、一つ手伝ってくれないか。"),
 L("@","ဟုတ်ကဲ့ ပြောပါ။","Sure, go ahead.","はい、どうぞ。"),
 L("detective","ဒါလေး ဦးကို ဘာသာပြန်ပေးပါလား။","Could you translate this for me?","これを訳してくれないか。"),
 L("others","ကူညီပေးချင်ပေမဲ့ နားမလည်ဘူးဗျ။","We'd like to help, but we don't understand it.","手伝いたいけど、意味がわかりません。")]
D["final_k"]=[L("detective","အမှုနဲ့တော့ မဆိုင်ဘူး။ ဒါပေမဲ့ ဦးလေးကို တစ်ခုကူညီပါလား။","This has nothing to do with the case, but could you help me with something?","事件とは関係ないんだが、一つ手伝ってくれないか。"),
 L("kaung","ဟုတ်ကဲ့ ပြောပါ။","Sure, go ahead.","はい、どうぞ。"),
 L("detective","ဒါလေး ဦးကို ဘာသာပြန်ပေးပါလား။","Could you translate this for me?","これを訳してくれないか。"),
 L("others","ကူညီပေးချင်ပေမဲ့ နားမလည်ဘူးဗျ။","We'd like to help, but we don't understand it.","手伝いたいけど、意味がわかりません。"),
 L("kaung","ဘာသာပြန်ပေးတယ်။","I'll translate it.","僕が訳します。"),
 L("detective","အော် မင်းဖတ်တတ်တာပဲ။ ဒါဦးလေး ကြိုက်နေတဲ့မိန်းကလေးက လက်ဆောင်ပေးထားတာလေ။ သူကဦးလေးကို ဦးထိပ်ပြောင်လို့ခေါ်တာ။ ဒါနဲ့ မင်းကိုရော P ခေါ်ခဲ့တဲ့နာမည်ပြောင်ရှိလား။","Oh, you can read it. A girl I like gave it to me, and she calls me 'baldy'. By the way, did P have a nickname she called you?","おお、読めるのか。これは俺が好きな子がくれたものでな、彼女は俺を『ハゲ頭』と呼ぶんだ。ところで、Pは君にあだ名をつけていたか？"),
 L("kaung","ရှိတယ်လေ။ ကျွန်တော်က မျက်ကွင်းညိုလို့တဲ့။ ပန်ဒါလို့ခေါ်တာ ငယ်ငယ်တည်းကပဲ။","Yes. I have dark circles, so she's called me Panda since we were little.","ありますよ。僕は目の下にクマがあるから、小さい頃からパンダと呼ばれていました。")]
S["dialogues"]=D
Bye=A("bye")
S["menus"]={
 "aye":{"title":T("Aye Myat Kyi Phyu"),"options":[
  {"label":T("အဲ့နေ့က ဘာတွေဖြစ်ခဲ့လဲ။","What happened that day?","あの日、何があった？"),"acts":[dlg("a_q1"),note("h_threatened"),setf("interviewed_a")]},
  {"label":T("ဘာလို့ ပွဲပြီးနေတာကို ကျောင်းကိုပြန်လာတာလဲ။","Why did you come back to school after the event?","イベントが終わったのに、なぜ学校に戻ったの？"),"acts":[dlg("a_q2"),note("j_called_a"),setf("interviewed_a")]},
  {"label":T("🐼 အကြောင်းမေးမယ်။","Ask about 🐼","🐼について聞く"),"when":"received_call_log","acts":[A("use",item="call_log"),dlg("a_q3"),setf("interviewed_a")]}]},
 "thet":{"title":T("Thet Paing Min"),"options":[
  {"label":T("အဲ့နေ့က ဘာတွေဖြစ်ခဲ့သေးလဲ။","What happened that day?","あの日、何があった？"),"acts":[dlg("t_q1")]},
  {"label":T("Jue Nadi Lwin ကိုတွေ့မိသေးလား။","Did you see Jue Nadi Lwin?","ジュエ・ナディ・ルインを見かけた？"),"acts":[dlg("t_q2"),note("t_k_unsure"),setf("unlocked_kj")]}]},
 "kaung":{"title":T("Kaung Khant Kyaw"),"options":[
  {"label":T("အိမ်ကို အစောပြန်ခဲ့တယ်ဆိုတာ အမှန်လား။","Did you really go home early?","早退したのは本当？"),"acts":[dlg("k_q1"),note("k_not_home")]},
  {"label":T("အဲ့နေ့က J နဲ့စကားပြောခဲ့သေးလား။","Did you talk to J that day?","あの日、Jと話した？"),"acts":[dlg("k_q2")]}]},
 "jue":{"title":T("Jue Nadi Lwin"),"bye":[dlg("j_bye")],"options":[
  {"label":T("A ကိုဘယ်လိုဖုန်းဆက်တာလဲ။","How did you call A?","Aにどうやって電話した？"),"acts":[dlg("j_q1"),note("j_threat"),A("if",cond="received_call_log",then=[dlg("j_thought")])]},
  {"label":T("အဲ့နေ့က K နဲ့စကားပြောခဲ့သေးလား။","Did you talk to K that day?","あの日、Kと話した？"),"acts":[dlg("j_q2")]}]},
 "hein":{"title":T("Hein Tay Zar"),"options":[
  {"label":T("P ကိုသတ်မယ်လို့ ပြောခဲ့တယ်ဆို။","You said you'd kill P?","Pを殺すと言ったそうだな？"),"acts":[dlg("h_q1")]},
  {"label":T("စတိုခန်းထဲဘာဝင်လုပ်ခဲ့တာလဲ။","What were you doing in the storage room?","倉庫で何をしていた？"),"acts":[dlg("h_q2")]}]},
 "nang":{"title":T("Nang Khin"),"options":[
  {"label":T("ငှားခဲ့တဲ့ ဓားအကြောင်း","About the borrowed knife","借りたナイフについて"),"acts":[dlg("n_q1")]},
  {"label":T("အဲ့နေ့က ထူးဆန်းတာဘာဖြစ်ခဲ့သေးလဲ။","Did anything strange happen that day?","あの日、変わったことは？"),"acts":[dlg("n_q2"),note("n_other")]}]},
 "headmaster":{"title":T("Zin Paing (Headmaster)"),"options":[
  {"label":T("P အကြောင်းပြောပြပါ။","Tell me about P.","Pについて教えてください。"),"acts":[dlg("hm_q1")]},
  {"label":T("P နဲ့ N က ဘယ်လိုပတ်သက်မှုရှိလဲ။","How are P and N connected?","PとNはどういう関係？"),"acts":[dlg("hm_q2")]}]}}
def obj(id,**k): d={"id":id}; d.update(k); return d
def dropwallet(c): return {"wallet":[A("dialogue",id="wallet_other",char=c)]}
sc={}
sc["entrance"]={"bg":"img/entrance.jpg","onFirstEnter":[dlg("d_entrance")],"objects":[
 obj("go_inside",label=T("Go Inside"),x=18,y=14,w=64,h=30,click=[A("choice",choices=[
   {"label":T("Toilet သို့ သွားမည်","Go to the toilet","トイレへ行く"),"acts":[goto("toilet_in"),dlg("toilet_intro")]},
   {"label":T("ကျောင်းကို ကြည့်ရှုမည်","Look around the school first","まず学校を見て回る"),"acts":[goto("hall1")]}])]),
 obj("police",label=T("Police"),x=53.9,y=34,w=8.8,h=50,char="police",click=[dlg("police_inside")]),      # both people are painted into the picture: click areas on top of them
 obj("detective",label=T("Detective"),x=34.4,y=33.5,w=9.2,h=50,char="detective",click=[dlg("hm_detective")])]}
sc["hall1"]={"bg":"img/hall1.jpg","exit":EX("entrance","Leave the school"),"objects":[
 obj("storage",label=T("Storage Room"),x=5,y=36,w=12,h=38,click=[goto("storeroom")]),
 obj("toilet",label=T("Toilet"),x=31,y=30,w=17,h=44,click=[goto("toilet_hall")]),
 obj("elevator",label=T("Elevator"),x=64,y=36,w=14,h=38,click=[elev("hall2",1,2)])]}
sc["toilet_hall"]={"bg":"img/toilet_hall.jpg","exit":EX("hall1"),"objects":[
 obj("male",label=T("Male Toilet"),x=20,y=18,w=10,h=74,click=[toast("The male toilet is locked."),A("sfx",id="error")]),
 obj("female",label=T("Female Toilet"),x=70,y=18,w=11,h=80,click=[goto("toilet_in")]),
 obj("window",label=T("Window View"),x=46,y=34,w=8,h=19,click=[A("if",cond="!seen_window",then=[setf("seen_window"),dlg("window_open")]),goto("window")])]}
sc["toilet_in"]={"bg":"img/toilet_in.jpg","exit":EX("toilet_hall","Exit",False),"objects":[
 obj("bag",label=T("Bag"),x=3,y=43,w=9.5,h=17,click=[goto("bag_view")]),
 obj("exit_door",label=T("Exit"),x=35.5,y=28.5,w=11.8,h=40,click=[goto("toilet_hall")]),
 obj("stalls",label=T("Stalls"),x=66,y=5.5,w=34,h=89,click=[goto("toilet_stalls")]),
 obj("detective",label=T("Detective"),x=60.4,y=30,w=11,h=60.5,char="detective",click=[dlg("toilet_intro")]),
 obj("police",label=T("Police"),x=48,y=31.5,w=10.6,h=59.5,char="police",click=[dlg("police_stalls")],drops={"medical_report":[A("use",item="medical_report"),A("dialogue",id="report_result"),setf("received_medical_results"),note("head_injury"),note("abdominal")]})]}
sc["bag_view"]={"bg":"img/bag_full.jpg","bgs":[{"when":"took_key & took_phone","bg":"img/bag_empty.jpg"},{"when":"took_key","bg":"img/bag_nokey.jpg"},{"when":"took_phone","bg":"img/bag_nophone.jpg"}],
 "exit":EX("toilet_in"),"onFirstEnter":[dlg("bag_found")],"objects":[
 obj("key",label=T("Key"),x=40,y=60.4,w=9.7,h=16.4,when="!took_key",click=[setf("took_key"),give("locker_key")]),
 obj("phone",label=T("Phone"),x=48.8,y=53.6,w=12.4,h=19.8,when="!took_phone",click=[setf("took_phone"),give("phone")]),
 obj("empty_bag",x=25,y=15,w=50,h=75,when="took_key & took_phone",click=[toast("The bag is empty.")])]}
sc["toilet_stalls"]={"bg":"img/toilet_stalls.jpg","exit":EX("toilet_in"),"objects":[
 obj("stall1",label=T("Stall"),x=8,y=12,w=27,h=84,click=[goto("toilet_empty")]),
 obj("stall2",label=T("Stall"),x=37,y=12,w=27,h=84,click=[goto("toilet_empty")]),
 obj("stall3",label=T("Stall"),x=66,y=12,w=27,h=84,click=[goto("toilet_body")])]}
sc["toilet_empty"]={"bg":"img/toilet_empty.jpg","exit":EX("toilet_stalls"),"onEnter":[dlg("wrong_stall")],"objects":[]}
sc["toilet_body"]={"bg":"img/toilet_body.jpg","exit":EX("toilet_stalls"),"onFirstEnter":[scare("flash"),dlg("right_stall")],"objects":[
 obj("body",label=T("Body"),x=36,y=28,w=28,h=66,click=[A("if",cond="!got_report",then=[dlg("body_exam"),setf("got_report"),give("medical_report")],**{"else":[toast("There is nothing more to find on the body.")]})],
   drops={"phone":[A("use",item="phone"),give("call_log"),note("call_log"),setf("received_call_log"),A("show",img=["items/phone_calllog.png","items/phone_message.png"])]}),
 obj("trash_can",hidden=True,x=63,y=68,w=8,h=28,click=[A("if",cond="!taken_knife",then=[setf("taken_knife"),give("knife")],**{"else":[toast("The trash can is empty now.")]})])]}
CHAIR_DROP={"iron_stick":[A("use",item="iron_stick"),dlg("chair_rod"),setf("chair_checked")]}
sc["storeroom"]={"bg":"img/storeroom.jpg","bgs":[{"when":"taken_wallet","bg":"img/storeroom_empty.jpg"}],"exit":EX("hall1","Leave",False),"objects":[
 obj("door",label=T("Door"),x=35,y=27,w=13,h=42,click=[goto("hall1")]),
 obj("chair",label=T("Look closer"),x=26,y=72,w=20,h=23,click=[goto("storeroom_zoom")],drops=CHAIR_DROP)]}
sc["storeroom_zoom"]={"bg":"img/storeroom_zoom.jpg","bgs":[{"when":"taken_wallet","bg":"img/storeroom_zoom_empty.jpg"}],"exit":EX("storeroom"),"objects":[
 obj("chair",label=T("Broken chair"),x=38,y=48,w=28,h=40,click=[toast("A broken chair. Something is missing from it.")],drops=CHAIR_DROP),
 obj("wallet",label=T("Wallet"),x=46,y=58,w=11,h=13,when="!taken_wallet",click=[setf("taken_wallet"),give("wallet"),dlg("wallet_look")])]}
sc["window"]={"bg":"img/window.jpg","bgs":[{"when":"taken_rod","bg":"img/window_empty.jpg"}],"exit":EX("toilet_hall"),"onFirstEnter":[scare("whisper"),dlg("window_zoom")],"objects":[
 obj("rod",label=T("Metal rod"),x=42,y=62,w=22,h=12,when="!taken_rod",click=[setf("taken_rod"),give("iron_stick")])]}
sc["hall2"]={"bg":"img/hall2.jpg","onFirstEnter":[scare("flicker")],"objects":[
 obj("lockers",label=T("Locker Room"),x=4,y=36,w=12,h=38,click=[goto("locker_room")]),
 obj("classroom",label=T("Classroom"),x=33,y=36,w=12,h=38,click=[goto("classroom")]),
 obj("elevator",label=T("Elevator"),x=64,y=36,w=14,h=38,click=[elev("hall1",2,1)]),
 obj("office",label=T("School Office"),x=90,y=32,w=10,h=44,click=[goto("office")])]}
sc["locker_room"]={"bg":"img/locker_room.jpg","exit":EX("hall2","Leave",False),"objects":[
 obj("door",label=T("Door"),x=65,y=32,w=12,h=43,click=[goto("hall2")]),
 obj("left",label=T("Lockers"),x=0,y=5,w=28,h=80,click=[goto("locker_row")]),
 obj("right",label=T("Lockers"),x=80,y=5,w=20,h=80,click=[toast("These lockers are locked. Try the lockers on the left.")])]}
sc["locker_row"]={"bg":"img/locker_row.jpg","exit":EX("locker_room"),"objects":[
 obj("p_locker",label=T("Phyo's locker"),x=43,y=8,w=13,h=78,click=[A("if",cond="unlocked_locker",then=[goto("locker_open")],**{"else":[toast("It's locked. You need the right key.")]})],
   drops={"locker_key":[A("puzzle",id="key",then=[A("use",item="locker_key"),setf("unlocked_locker"),setf("used_key"),goto("locker_open")])]})]}
sc["locker_open"]={"bg":"img/locker_open.jpg","exit":EX("locker_row"),"objects":[
 obj("photo",label=T("Photo"),x=38,y=36,w=17,h=32,when="!has:photo & !taken_photo",click=[setf("taken_photo"),dlg("photo_found"),give("photo")]),
 obj("pencil",label=T("Pencil case"),x=38,y=12,w=14,h=10,click=[toast("Just a pencil case.")]),
 obj("books",label=T("Books"),x=38,y=82,w=13,h=12,click=[toast("Some school books. Nothing useful.")])]}
sc["office"]={"bg":"img/office.jpg","exit":EX("hall2"),"objects":[
 obj("headmaster",label=T("Zin Paing (Headmaster)"),x=39,y=33,w=9,h=24,char="headmaster",
   click=[A("if",cond="knife_shown",then=[A("menu",id="headmaster")],**{"else":[dlg("hm_help")]})],
   drops={"knife":[A("if",cond="!knife_shown",then=[A("use",item="knife"),dlg("hm_knife"),note("n_knife"),setf("knife_shown"),setf("unlocked_n")]),A("menu",id="headmaster")]})]}
def student(cid,name,box,unlock=None):
    x,y,w,h=box
    d=obj(cid,label=T(name),x=x,y=y,w=w,h=h,char=cid,click=[A("menu",id=cid)],drops={})
    if unlock: d["unlock"]=unlock   # always in the room; dark and unclickable until the player knows who they are
    return d
cl=[obj("detective",label=T("Detective"),x=44.4,y=25,w=13.6,h=74,char="detective",click=[dlg("class_intro")]),
 student("aye","Aye Myat Kyi Phyu",(7,47,12.5,33)),
 student("hein","Hein Tay Zar",(20,42.5,11,26.5),"wallet_shown & interviewed_a"),
 student("jue","Jue Nadi Lwin",(33.5,43.5,9.5,17),"unlocked_kj"),
 student("nang","Nang Khin",(61.5,44,10.5,18.5),"unlocked_n"),
 student("kaung","Kaung Khant Kyaw",(71.5,54,14,26),"unlocked_kj"),
 student("thet","Thet Paing Min",(85.5,42.5,12,26),"asked_a_about_k")]
for o in cl:
    if o["id"] in ("aye","jue","kaung","hein","nang"): o["drops"]=dropwallet(o["id"])
for o in cl:
    if o["id"]=="aye": o["drops"]["photo"]=[A("use",item="photo"),dlg("a_photo"),setf("asked_a_about_k")]
    if o["id"]=="thet": o["drops"]={"wallet":[A("use",item="wallet"),dlg("wallet_t"),note("h_wallet"),setf("wallet_shown")]}
    if o["id"]=="hein": o["drops"]={}
sc["classroom"]={"bg":"img/classroom_full.jpg","exit":EX("hall2"),"onFirstEnter":[],"objects":cl}
fin=[]
FB={"aye":(7,47,12.5,33),"hein":(20,42.5,11,26.5),"jue":(33.5,43.5,9.5,17),"nang":(61.5,44,10.5,18.5),"kaung":(71.5,54,14,26),"thet":(85.5,42.5,12,26)}
for cid,(x,y,w,h) in FB.items():
    fin.append(obj(cid,x=x,y=y,w=w,h=h,char=cid,hidden=False,click=[dlg("final_k") if cid=="kaung" else dlg("final_other")]+([scare("ghost"),A("ending")] if cid=="kaung" else [])))
sc["final"]={"bg":"img/classroom_final.jpg","noBack":True,"banner":["FIND THE KILLER","Ask each of them for help. Only the killer knows."],"objects":fin}
S["scenes"]=sc
S["guide"]=[
 {"text":T("Go inside the school and open the toilet. In the 3rd stall, examine the body and take the medical report."),"done":"got_report"},
 {"text":T("Search the stall carefully. Something is hidden near the trash can (it has no hover label)."),"done":"taken_knife"},
 {"text":T("Go back to the toilet room and open the bag. Take the phone and the locker key."),"done":"took_phone & took_key"},
 {"text":T("Drag the phone from your inventory onto the body to read the call log."),"done":"received_call_log"},
 {"text":T("Drag the medical report onto the police officer to learn the cause of death."),"done":"received_medical_results"},
 {"text":T("Go back to the hall. In the storage room click the fallen chair (look closer) and take the wallet. In the toilet hallway click the window at the end and take the metal rod."),"done":"taken_wallet & taken_rod"},
 {"text":T("Drag the metal rod onto the broken chair in the storage room."),"done":"chair_checked"},
 {"text":T("Take the elevator up to the 2nd floor, then the locker room. Drag the locker key onto Phyo's locker and open it. Take the photo."),"done":"taken_photo"},
 {"text":T("Go to the school office. Drag the knife onto Zin Paing (Headmaster)."),"done":"knife_shown"},
 {"text":T("Go to the classroom. Drag the photo onto Aye, then talk to everyone."),"done":"asked_a_about_k"},
 {"text":T("Drag the wallet onto Thet, then interview every student. Ask all questions until the Notebook Review unlocks."),"done":S["reviewNeeds"]},
 {"text":T("Open the Notebook and press Notebook Review. Solve the language puzzle."),"done":"completed_final_puzzle"},
 {"text":T("In the final scene, click the person you believe is the culprit."),"done":"case_done"}]
S["reviewActs"]=[setf("completed_notebook_review"),A("puzzle",id="language",then=[setf("completed_final_puzzle"),goto("final")])]

FACES=["aye","detective","hein","jue","kaung","nang","phyo","police","thet","headmaster"]
for k in FACES:
    if k in S["chars"]: S["chars"][k]["face"]="chars/face_%s.png"%k
TITLES={"entrance":"School Entrance","hall1":"School 1F - Hall","toilet_hall":"School 1F - Toilet Hallway","toilet_in":"School 1F - Female Toilet",
 "bag_view":"Bag","toilet_stalls":"School 1F - Stalls","toilet_empty":"School 1F - Empty Stall","toilet_body":"School 1F - Stall 3","storeroom":"School 1F - Storage Room",
 "window":"School 1F - Window","hall2":"School 2F - Hall","locker_room":"School 2F - Locker Room","locker_row":"School 2F - Lockers","locker_open":"School 2F - Phyo's Locker",
 "office":"School 2F - Office","storeroom_zoom":"School 1F - Storage Room","classroom":"School 2F - Classroom","final":"School 2F - Classroom"}
for k,v in TITLES.items():
    if k in sc: sc[k]["title"]=v
for t in S["review"]:   # these were written as (English, Burmese, Japanese): put them in the right language slots
    t["my"],t["en"]=t["en"],t["my"]
import re
FULL={"P":"Phyo Ei Zin","H":"Hein Tay Zar","K":"Kaung Khant Kyaw","J":"Jue Nadi Lwin","N":"Nang Khin","A":"Aye Myat Kyi Phyu","T":"Thet Paing Min"}
def fn(t,lang):
    def r(m):
        l=m.group(1)
        if l=="A" and lang=="en" and re.match(r" [a-z]",t[m.end():m.end()+2]): return m.group(0)
        return FULL[l]
    return re.sub(r"(?<![A-Za-z0-9_'])([PHKJNAT])(?![A-Za-z0-9_])",r,t)
CHANGED=[]
def walk(o):
    if isinstance(o,dict):
        if "en" in o and "my" in o and "ja" in o:
            for lg in ("my","en","ja"):
                n=fn(o[lg],lg)
                if n!=o[lg]: CHANGED.append((lg,o[lg],n)); o[lg]=n
        for v in o.values(): walk(v)
    elif isinstance(o,list):
        for v in o: walk(v)
walk(S["scenes"]); walk(S["menus"]) if "menus" in S else None
for k,v in S.items():
    if k not in ("scenes","dialogues"): walk(v)
for key,lines in S["dialogues"].items():
    for ln in lines:
        for i,lg in ((1,"my"),(2,"en"),(3,"ja")):
            n=fn(ln[i],lg)
            if n!=ln[i]: CHANGED.append((lg,ln[i],n)); ln[i]=n
print("full-name replacements:",len(CHANGED))
json.dump(S,open('src/main/resources/story/case1.json','w',encoding='utf-8'),ensure_ascii=False,indent=1)
print('ok',len(D),'dialogues',len(sc),'scenes')
