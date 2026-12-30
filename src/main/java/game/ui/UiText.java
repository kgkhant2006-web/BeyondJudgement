package game.ui;

import game.content.CaseDefinition;
import game.engine.career.Rank;
import game.engine.progression.CaseUnlockSystem;

import java.util.HashMap;
import java.util.Map;

/**
 * Player-facing interface strings. English is the key; Myanmar and Japanese translations live
 * here so every screen follows the language selected in Settings. Missing entries fall back
 * to English.
 */
public final class UiText {
    /** English -> { Myanmar, Japanese }. */
    private static final Map<String, String[]> T = new HashMap<>();

    private static void put(String en, String my, String ja) {
        T.put(en, new String[]{my, ja});
    }

    static {
        // ---------- office / case files ----------
        put("CASE FILES", "ケースファイル", "ケースファイル");
        put("Choose a file to open it.", "Choose a file to open it.", "ファイルを開く");
        put("Office", "Office", "オフィス");
        put("%d / %d cases closed", "%d / %d cases closed", "%d / %d 件解決");
        put("Locked", "Locked", "鍵付き");
        put("Coming Soon", "Coming Soon", "近日公開");
        put("A new case is on its way. Stay tuned!", "A new case is on its way.", "新しい事件が待っています。");
        put("CLOSED", "CLOSED", "CLOSED");
        put("OPEN", "OPEN", "OPEN");
        put("LOCKED", "LOCKED", "LOCKED");
        put("SOON", "SOON", "SOON");
        put("Continue", "Continue", "続ける");
        put("New game", "New game", "新規ゲーム");
        put("Play again", "Play again", "もう一度遊ぶ");
        put("Start", "Start", "スタート");
        put("Close", "Close", "閉じる");
        put("CASE FILE // %03d", "CASE FILE // %03d", "ケースファイル // %03d");
        put("ARCHIVE COPY // %03d", "ARCHIVE COPY // %03d", "アーカイブコピー // %03d");
        put("STATUS: %s", "STATUS: %s", "ステータス: %s");
        put("Cases closed: %d of %d", "Cases closed: %d of %d", "閉じた事件: %d / %d");
        put("Unknown case.", "Unknown case.", "不明な事件です。");
        put("Reach %s rank (%d more closed %s) to unlock this file.",
                "Reach %s rank (%d more closed %s) to unlock this file.",
                "%s ランクに到達してこのファイルをアンロックしよう（あと %d 件の事件を閉じる必要がある）。");
        put("A new case is on its way. Stay tuned!", "A new case is on its way.", "新しい事件が待っています。");

        // ---------- ending screen ----------
        put("BEYOND JUDGEMENT", "BEYOND JUDGEMENT", "Beyond Judgement");
        put("CASE CLOSED", "CASE CLOSED", "事件解決");
        put("CASE FILE", "CASE FILE", "ケースファイル");
        put("THE KILLER HAS BEEN IDENTIFIED", "THE KILLER HAS BEEN IDENTIFIED", "犯人が特定されました");
        put("BUREAU RECORDS  ·  CASE FILE CLOSED", "BUREAU RECORDS  ·  CASE FILE CLOSED", "Bureau Records · ケースファイル閉じた");
        put("SUBJECT MUGSHOT  ·  IN CUSTODY", "SUBJECT MUGSHOT  ·  IN CUSTODY", "被写体マグショット · 留置中");
        put("PERSON OF INTEREST", "PERSON OF INTEREST", "関係者");
        put("NO PHOTOGRAPH\nON FILE", "NO PHOTOGRAPH\nON FILE", "写真なし\nファイルなし");
        put("SUBJECT PHOTOGRAPH", "SUBJECT PHOTOGRAPH", "被写体写真");
        put("THE KILLER", "THE KILLER", "犯人");
        put("CASE SCORE", "CASE SCORE", "ケーススコア");
        put("GRADE %s", "GRADE %s", "GRADE %s");
        put("SCORE %d", "SCORE %d", "SCORE %d");
        put("Detective's Final Words", "Detective's Final Words", "探偵の最後の言葉");
        put("No final statement was recorded for this case.", "No final statement was recorded for this case.", "この事件について最終陳述は記録されていません。");
        put("CASE FILE ARCHIVED", "CASE FILE ARCHIVED", "ケースファイルアーカイブ済み");
        put("CAREER BEST: %d", "CAREER BEST: %d", "キャリアベスト: %d");
        put("RECORDED IN THE CAREER ARCHIVE", "RECORDED IN THE CAREER ARCHIVE", "キャリアアーカイブに記録済み");
        put("NEW BEST RECORD  ·  ARCHIVED", "NEW BEST RECORD  ·  ARCHIVED", "新記録 · アーカイブ済み");
        put("BUREAU VERIFIED", "BUREAU VERIFIED", "BUREAU VERIFIED");
        put("CASE\nCLOSED", "CASE\nCLOSED", "CASE\nCLOSED");
        put("Return to Office", "Return to Office", "オフィスに戻る");

        // ---------- settings ----------
        put("SETTINGS", "SETTINGS", "設定");
        put("Fullscreen  (F11)", "Fullscreen  (F11)", "フルスクリーン  (F11)");
        put("Off", "Off", "オフ");
        put("On", "On", "オン");
        put("Master volume", "Master volume", "マスターボリューム");
        put("Music volume", "Music volume", "音楽ボリューム");
        put("Effects volume", "Effects volume", "効果音ボリューム");
        put("Dialogue language", "Dialogue language", "セリフ言語");
        put("English", "English", "英語");
        put("Back", "Back", "戻る");
        put("How to play", "How to play", "遊び方");
        put("Delete progress", "Delete progress", "進行状況を削除");
        put("Start over", "Start over", "やり直す");
        put("DELETE CURRENT PROGRESS?", "DELETE CURRENT PROGRESS?", "現在の進行状況を削除しますか？");
        put("Export first", "Export first", "まず書き出す");
        put("Cancel", "Cancel", "キャンセル");
        put("Could not delete the save:\n", "Could not delete the save:\n", "セーブデータを削除できません:\n");
        put("Export", "Export", "書き出す");
        put("Import", "Import", "読み込む");
        put("Backup your save", "Backup your save", "セーブデータをバックアップ");
        put("Export backup", "Export backup", "バックアップを書き出す");
        put("Beyond Judgement backup (*.db)", "Beyond Judgement backup (*.db)", "Beyond Judgement バックアップ (*.db)");
        put("Backup saved:\n", "Backup saved:\n", "バックアップを保存しました:\n");
        put("Backup failed:\n", "Backup failed:\n", "バックアップに失敗しました:\n");
        put("Import backup", "Import backup", "バックアップを読み込む");
        put("Replace your current progress with this backup?\nYour current save is kept as backup/before_import.db.",
                "Replace your current progress with this backup?\nYour current save is kept as backup/before_import.db.",
                "現在の進行状況をこのバックアップに置き換えますか？\n現在のセーブは backup/before_import.db に保存されます。");
        put("Import failed:\n", "Import failed:\n", "読み込みに失敗しました:\n");
        put("This cannot be undone. Export a backup first if you might want your progress back.",
                "This cannot be undone. Export a backup first if you might want your progress back.",
                "元に戻せません。進行状況を戻す可能性がある場合は、まずバックアップを書き出してください。");
        put("Your detective, every solved case, your notebook, career records, ranks and badges will be deleted, and the game will start again from the beginning.\n\nAutomatic backups in the backup folder are kept. This cannot be undone. Export a backup first if you might want your progress back.",
                "Your detective, every solved case, your notebook, career records, ranks and badges will be deleted, and the game will start again from the beginning.\n\nAutomatic backups in the backup folder are kept. This cannot be undone. Export a backup first if you might want your progress back.",
                "あなたの探偵、解決したすべての事件、ノート、キャリア記録、ランク、バッジが削除され、ゲームは最初からやり直されます。\n\nbackup フォルダーの自動バックアップは保持されます。元に戻せません。進行状況を戻す可能性がある場合は、まずバックアップを書き出してください。");

        // ---------- app ----------
        put("Beyond Judgement - The Whisper Path", "Beyond Judgement - The Whisper Path", "Beyond Judgement - 囁きの小道");
        put("Beyond Judgement", "Beyond Judgement", "Beyond Judgement");
        put("The save file could not be opened.", "The save file could not be opened.", "セーブファイルを開けませんでした。");
        put("Retry", "Retry", "再試行");
        put("Exit", "Exit", "終了");

        // ---------- career / dashboard ----------
        put("CASE RECORDS", "CASE RECORDS", "ケース記録");
        put("BADGES & ACHIEVEMENTS", "BADGES & ACHIEVEMENTS", "バッジと実績");
        put("Rank is earned only by closing distinct case files. Hints and grades never change rank.",
                "Rank is earned only by closing distinct case files. Hints and grades never change rank.",
                "ランクは異なる事件ファイルを閉じることでのみ獲得されます。ヒントとグレードはランクを変えません。");
        put("CASES CLOSED", "CASES CLOSED", "閉じた事件");
        put("READING CAREER RECORD...", "READING CAREER RECORD...", "キャリア記録を読み込み中...");
        put("The career record could not be read right now. Your progress is safe in the save file.",
                "The career record could not be read right now. Your progress is safe in the save file.",
                "キャリア記録を今すぐ読めません。進行状況はセーブファイルに安全です。");
        put("PERSONNEL FILE", "PERSONNEL FILE", "人員ファイル");
        put("BUREAU COPY", "BUREAU COPY", "BUREAU COPY");
        put("CURRENT RANK", "CURRENT RANK", "現在のランク");
        put("RANK EMBLEM", "RANK EMBLEM", "ランクエンブレム");
        put("ACTIVE DUTY", "ACTIVE DUTY", "現役");
        put("RANK RANGE: ", "RANK RANGE: ", "ランク範囲: ");
        put("CAREER PROGRESS", "CAREER PROGRESS", "キャリア進捗");
        put("CASE LEDGER", "CASE LEDGER", "ケース台帳");
        put("COMPLETED CASES", "COMPLETED CASES", "完了した事件");
        put("CURRENT RANK: ", "CURRENT RANK: ", "現在のランク: ");
        put("NEXT RANK: ", "NEXT RANK: ", "次のランク: ");
        put("CASES REMAINING TO NEXT RANK: ", "CASES REMAINING TO NEXT RANK: ", "次のランクまで残り事件");
        put("CASE FILES REMAINING: ", "CASE FILES REMAINING: ", "残り事件ファイル");
        put("ALL 12 CASE FILES CLOSED", "ALL 12 CASE FILES CLOSED", "すべてのケースファイルが閉じました");
        put("FLAWLESS BOARDS: ", "FLAWLESS BOARDS: ", "完璧なボード数: ");
        put("S GRADES: ", "S GRADES: ", "Sグレード数: ");
        put("Only distinct completed cases count toward rank.",
                "Only distinct completed cases count toward rank.",
                "ランクには異なる完了済み事件のみがカウントされます。");
        put("RANK LADDER", "RANK LADDER", "ランク梯子");
        put("LEGACY COMPLETION", "LEGACY COMPLETION", "レガシー完了");
        put("N/A", "N/A", "該当なし");
        put("no board", "no board", "ボードなし");
        put("FIRST TRY ", "FIRST TRY ", "初挑戦 ");
        put("NO BOARD", "NO BOARD", "NO BOARD");
        put("CASE FILE NOT YET RELEASED", "CASE FILE NOT YET RELEASED", "まだ公開されていないケースファイル");
        put("LOCKED CASE FILE", "LOCKED CASE FILE", "鍵付きケースファイル");
        put("NO SCORE RECORDED", "NO SCORE RECORDED", "スコア未記録");
        put("Close earlier files to open this slot", "Close earlier files to open this slot", "このスロットを開くには、以前のファイルを閉じてください");
        put("Close this case to record a score", "Close this case to record a score", "この事件を閉じてスコアを記録してください");
        put("Unlocked badges stay unlocked forever", "Unlocked badges stay unlocked forever", "アンロックされたバッジは永遠にアンロックのままです");
        put("Badge recorded in your career archive", "Badge recorded in your career archive", "バッジがキャリアアーカイブに記録されました");
        put("Unlocked", "Unlocked", "アンロック済み");
        put("FINAL GRADE", "FINAL GRADE", "最終グレード");
        put("FINAL SCORE", "FINAL SCORE", "最終スコア");
        put("HINT SCORE", "HINT SCORE", "ヒントスコア");
        put("Hints used: ", "Hints used: ", "ヒント使用回数: ");
        put("No deduction board in this case", "No deduction board in this case", "この事件には推理ボードがありません");
        put("First-attempt accuracy: ", "First-attempt accuracy: ", "初回挑戦正解率: ");
        put(" required placements)", " required placements)", " 必要配置数)");
        put("Solved ", "Solved ", "解決済み ");
        put("DEDUCTION SCORE", "DEDUCTION SCORE", "推論スコア");
        put("Close report", "Close report", "レポートを閉じる");
        put("TOTAL 100 = HINT 60 + DEDUCTION 40", "TOTAL 100 = HINT 60 + DEDUCTION 40", "合計 100 = ヒント 60 + 推論 40");
        put("TOTAL 100 = HINT 50 + DEDUCTION 50", "TOTAL 100 = HINT 50 + DEDUCTION 50", "合計 100 = ヒント 50 + 推論 50");
        put("CASE FILE ", "CASE FILE ", "ケースファイル ");

        // ---------- pause ----------
        put("PAUSED", "PAUSED", "一時停止");
        put("RESUME", "RESUME", "再開");
        put("RESTART CASE", "RESTART CASE", "事件を再開");
        put("MAIN MENU", "MAIN MENU", "メインメニュー");
        put("QUIT GAME", "QUIT GAME", "ゲーム終了");
        put("Esc  resume", "Esc  resume", "Esc  再開");

        // ---------- name / avatar ----------
        put("Choose a profile photo", "Choose a profile photo", "プロフィール写真を選択してください");
        put("That image could not be used.", "That image could not be used.", "その画像は使用できません。");
        put("CROP PORTRAIT", "CROP PORTRAIT", "ポートレートをトリミング");
        put("USE THIS PHOTO", "USE THIS PHOTO", "この写真を使用する");
        put("Preparing photo...", "Preparing photo...", "写真を準備中...");
        put("FORM BJ-01", "FORM BJ-01", "フォーム BJ-01");
        put("WELCOME, DETECTIVE", "WELCOME, DETECTIVE", "ようこそ、探偵さん");
        put("AGE CHECK", "AGE CHECK", "年齢チェック");
        put("NEW RECRUIT", "NEW RECRUIT", "新規リクルート");
        put("Confirm you are 13 or older to continue. You can also update your name or portrait before entering the office.",
                "Confirm you are 13 or older to continue. You can also update your name or portrait before entering the office.",
                "続行するには、13歳以上であることを確認してください。オフィスに入る前に名前やポートレートを変更することもできます。");
        put("Register your name, confirm you are 13 or older and choose a portrait for your office ID. You can change both later.",
                "Register your name, confirm you are 13 or older and choose a portrait for your office ID. You can change both later.",
                "名前を登録し、13歳以上であることを確認し、オフィス ID の肖像画を選んでください。どちらも後から変更できます。");
        put("CHOOSE A PORTRAIT", "CHOOSE A PORTRAIT", "ポートレートを選択");
        put("Upload a photo or use your latest upload", "Upload a photo or use your latest upload", "写真をアップロードするか、最新のアップロード写真を使用してください");
        put("UPLOAD PHOTO", "UPLOAD PHOTO", "写真をアップロード");
        put("DETECTIVE NAME", "DETECTIVE NAME", "探偵の名前");
        put("Type your detective name", "Type your detective name", "探偵の名前を入力してください");
        put("Letters, numbers, spaces and . ' - only (up to ",
                "Letters, numbers, spaces and . ' - only (up to ",
                "文字、数字、スペース、. ' - のみ（最大 ");
        put("AGE & CONTENT CONFIRMATION", "AGE & CONTENT CONFIRMATION", "年齢＆コンテンツ確認");
        put("NO IDEA? TRY ONE OF THESE:", "NO IDEA? TRY ONE OF THESE:", "アイデアがありませんか？これらのいずれかを試してください:");
        put("CONFIRM & CONTINUE", "CONFIRM & CONTINUE", "確認して続行");
        put("START INVESTIGATION", "START INVESTIGATION", "捜査を開始");
        put("Stored only on this computer. You must be 13 or older to play.\n",
                "Stored only on this computer. You must be 13 or older to play.\n",
                "このコンピューターにのみ保存されます。プレイするには 13 歳以上である必要があります。\n");
        put("Change your name or portrait anytime from your office ID.",
                "Change your name or portrait anytime from your office ID.",
                "オフィス ID からいつでも名前や肖像画を変更できます。");
        put("Reach ", "Reach ", "に到達すると ");
        put(" to use this portrait.", " to use this portrait.", " この肖像画を使用できます。");

        // ---------- disclaimer / intro / howto ----------
        put("This game is a work of fiction.\n\nAll characters, names, places and events are imaginary. Any resemblance to real people, schools or incidents is purely coincidental. The story deals with a death and with violence, and it is meant for entertainment only.",
                "This game is a work of fiction...",
                "このゲームはフィクションです。\n\nすべてのキャラクター、名前、場所、事件は架空のものです。実際の人物、学校、出来事との類似はまったくの偶然です。物語は死亡と暴力を扱っており、娯楽のみを目的としています。");
        put("Continue", "Continue", "続ける");
        put("G R O U P - 4   P R O D U C T I O N", "G R O U P - 4   P R O D U C T I O N", "グループ 4 制作");
        put("BEYOND JUDGEMENT", "BEYOND JUDGEMENT", "Beyond Judgement");
        put("T H E   W H I S P E R   P A T H", "T H E   W H I S P E R   P A T H", "囁きの小道");
        put("C A S E   0 0 1", "C A S E   0 0 1", "ケース 001");
        put("THE WHISPER PATH", "THE WHISPER PATH", "囁きの小道");
        put("S c h o o l   T o i l e t   C A S E", "S c h o o l   T o i l e t   C A S E", "学校トイレ事件");
        put("Skip", "Skip", "スキップ");
        put("click to skip", "click to skip", "クリックでスキップ");
        put("HOW TO PLAY", "HOW TO PLAY", "遊び方");
        put("LOOK AROUND", "LOOK AROUND", "見回す");
        put("COLLECT & TALK", "COLLECT & TALK", "収集＆会話");
        put("NOTEBOOK", "NOTEBOOK", "ノート");
        put("DEDUCE", "DEDUCE", "推論する");
        put("Esc  pause      N  notebook      G  hints      H  show clickable spots",
                "Esc  pause      N  notebook      G  hints      H  show clickable spots",
                "Esc 一時停止      N ノート      G ヒント      H クリック可能箇所表示");

        // ---------- puzzles ----------
        put("Click the key to insert it into the lock.", "Click the key to insert it into the lock.", "鍵を鍵穴に挿入してください");
        put("LOCKER KEY", "LOCKER KEY", "ロッカーキー");
        put("Close", "Close", "閉じる");
        put("Inserting key...", "Inserting key...", "鍵を挿入中...");
        put("Drag to the RIGHT to turn the key.", "Drag to the RIGHT to turn the key.", "右にドラッグして鍵を回してください");
        put("Locker unlocked!", "Locker unlocked!", "ロッカーが開きました!");
        put("Which language is this?", "Which language is this?", "どの言語ですか？");
        put("Dutch", "Dutch", "オランダ語");
        put("German", "German", "ドイツ語");
        put("Swedish", "Swedish", "スウェーデン語");
        put("Danish", "Danish", "デンマーク語");
        put("Wrong choice", "Wrong choice", "間違った選択");
        put("Translate it: pick a German word, then its meaning",
                "Translate it: pick a German word, then its meaning",
                "翻訳しよう: ドイツ語の単語を選び、その意味を選んでください");
        put("Continue", "Continue", "続ける");
        put("BUSINESSMAN FREED", "BUSINESSMAN FREED", "ビジネスマン釈放");
        put("THE RANGOON MORNING POST", "THE RANGOON MORNING POST", "ラングーン・モーニング・ポスト");
        put("NEWSPAPER - COLLECT THE WORDS", "NEWSPAPER - COLLECT THE WORDS", "新聞 - 単語を収集");
        put("Tap the underlined words to collect them (your bank holds only ",
                "Tap the underlined words to collect them (your bank holds only ",
                "下線の単語をタップして収集しよう（単語銀行には最大 ");
        put("FACT FOR YOUR NOTEBOOK", "FACT FOR YOUR NOTEBOOK", "ノート用の事実");
        put("Check", "Check", "チェック");
        put("Clear blanks", "Clear blanks", "空欄をクリア");
        put("Close", "Close", "閉じる");
        put("WORD BANK", "WORD BANK", "ワードバンク");
        put("Correct! The fact is written into your notebook.",
                "Correct! The fact is written into your notebook.",
                "正解！事実がノートに書き込まれました。");
        put("No blank left. Tap a filled blank to take its word back.",
                "No blank left. Tap a filled blank to take its word back.",
                "空欄がありません。埋めた空欄をタップして単語を戻しましょう。");
        put("Fill every blank first.", "Fill every blank first.", "まずすべての空欄を埋めましょう。");
        put("Tap the underlined words that matter.", "Tap the underlined words that matter.", "大事な下線の単語をタップしよう。");
        put("Your word bank is full (", "Your word bank is full (", "単語バンクはいっぱいです（");
        put(" words). Throw one away first.", " words). Throw one away first.", " 単語）。まず一つ捨てましょう。");
        put("CASE FILE   ", "CASE FILE   ", "ケースファイル   ");

        // ---------- notebook ----------
        put("Medical Report", "Medical Report", "医療レポート");
        put("Board Deduction", "Board Deduction", "ボード推論");
        put("Body", "Body", "遺体");
        put("Burned Letter", "Burned Letter", "焼けた手紙");
        put("Corridor", "Corridor", "廊下");
        put("Deutsch Letter", "Deutsch Letter", "ドイツ語の手紙");
        put("Handkerchief", "Handkerchief", "ハンカチ");
        put("Luggage", "Luggage", "手荷物");
        put("Metal Rod", "Metal Rod", "金属製の棒");
        put("Pocket Watch", "Pocket Watch", "懐中時計");
        put("Phyo's Phone", "Phyo's Phone", "Phyo の電話");
        put("DETECTIVE NOTEBOOK", "DETECTIVE NOTEBOOK", "探偵ノート");
        put("CASE FILE", "CASE FILE", "ケースファイル");
        put("Notebook", "Notebook", "ノート");
        put("Evidence", "Evidence", "証拠");
        put("My Notes", "My Notes", "私のメモ");
        put("No clues yet. Talk to people and examine the scene.",
                "No clues yet. Talk to people and examine the scene.",
                "まだ手がかりはありません。人々と話し、現場を調べましょう。");
        put("Call 09xxxxx", "Call 09xxxxx", "09xxxxx に電話");
        put("Unlock Major Hint", "Unlock Major Hint", "主要ヒントをアンロック");
        put("You have enough clues. Review them to reach the conclusion.",
                "You have enough clues. Review them to reach the conclusion.",
                "十分な手がかりが見つかりました。見直して結論に達しましょう。");
        put("Collect every key clue to unlock the review.",
                "Collect every key clue to unlock the review.",
                "すべての重要な手がかりを集めてレビューをアンロックしましょう。");
        put("No evidence collected yet.", "No evidence collected yet.", "まだ証拠は集められていません。");
        put("Write your own thoughts here...", "Write your own thoughts here...", "ここに自分の考えを書こう…");

        // ---------- game screen ----------
        put("No case is registered in story/cases.json",
                "No case is registered in story/cases.json.",
                "story/cases.json に事件が登録されていません。");
        put("Case has no story file: ", "Case has no story file: ", "事件にストーリー ファイルがありません: ");
        put("Missing ", "Missing ", "不足しています: ");
        put("Cannot load ", "Cannot load ", "読み込めません: ");
        put("Hints (G)", "Hints (G)", "ヒント (G)");
        put("Notebook (N)", "Notebook (N)", "ノート (N)");
        put("Menu / Settings (Esc)", "Menu / Settings (Esc)", "メニュー / 設定 (Esc)");
        put("That doesn't work here.", "That doesn't work here.", "ここではそれが機能しません。");
        put("\u25BC Back", "\u25BC Back", "\u25BC 戻る");
        put("Goodbye", "Goodbye", "さようなら");
        put("click anywhere to close", "click anywhere to close", "どこかをクリックして閉じる");
        put("click anywhere to continue", "click anywhere to continue", "どこかをクリックして続ける");
        put("click the picture to flip it  \u00b7  click outside to close",
                "click the picture to flip it  \u00b7  click outside to close",
                "画像をクリックで裏返す  \u00b7  外側をクリックで閉じる");
        put("Could not open the Detective Board. Please try again.",
                "Could not open the Detective Board. Please try again.",
                "探偵ボードを開けませんでした。もう一度お試しください。");
        put("Hotspot hints ON", "Hotspot hints ON", "ホットスポットヒント ON");
        put("Hotspot hints OFF", "Hotspot hints OFF", "ホットスポットヒント OFF");
        put("Leave", "Leave", "出て行く");
        put("Going up to the ", "Going up to the ", "上へ行きます ");
        put("Going down to the ", "Going down to the ", "下へ行きます ");

        put("Undo", "Undo", "元に戻す");
        put("DETECTIVE BOARD", "DETECTIVE BOARD", "探偵ボード");
        put("YOU WIN!", "YOU WIN!", "あなたの勝ち！");
        put(" attempt", " attempt", " 回");
        put(" attempts", " attempts", " 回");
        put("QUESTION %d OF %d", "QUESTION %d OF %d", "質問 %d / %d");

        // ---------- hint panel ----------
        put("DETECTIVE'S HINTS", "DETECTIVE'S HINTS", "探偵のヒント");
        put("Hints", "Hints", "ヒント");
        put("HOW TO PLAY", "HOW TO PLAY", "遊び方");
        put("PROGRESSIVE HINTS", "PROGRESSIVE HINTS", "段階的ヒント");
        put("Show next hint", "Show next hint", "次のヒントを表示");
        put("Reveal next detail", "Reveal next detail", "次の詳細を明かす");
        put("This level isn't ready yet. Keep investigating.",
                "This level isn't ready yet. Keep investigating.",
                "このレベルはまだ準備ができていません。調査を続けよう。");
        put("Condition:", "Condition:", "条件: ");
        put("All available hints shown.", "All available hints shown.", "利用可能なヒントはすべて表示されました。");
        put("No hints are ready for this moment. Keep investigating.",
                "No hints are ready for this moment. Keep investigating.",
                "今は準備されたヒントはありません。調査を続けよう。");
        put("Level ", "Level ", "レベル ");

        // ---------- rankings ----------
        put("ROOKIE", "ROOKIE", "ROOKIE");
        put("DETECTIVE", "DETECTIVE", "DETECTIVE");
        put("SENIOR DETECTIVE", "SENIOR DETECTIVE", "SENIOR DETECTIVE");
        put("SERGEANT", "SERGEANT", "SERGEANT");
        put("Fresh badge, sharp eyes. Close cases to earn your place in the unit.",
                "Fresh badge, sharp eyes. Close cases to earn your place in the unit.",
                "新しいバッジ、鋭い目。事件を解決してユニットで地位を築こう。");
        put("A trusted investigator handling active case files with steady judgement.",
                "A trusted investigator handling active case files with steady judgement.",
                "安定した判断力で活動中の事件ファイルを扱う信頼できる捜査官。");
        put("A veteran of the unit, relied on for the hardest investigations.",
                "A veteran of the unit, relied on for the hardest investigations.",
                "ユニットのベテランで、最も難しい捜査に頼られる存在。");
        put("The highest career rank. Leading the unit with a closed-case record to match.",
                "The highest career rank. Leading the unit with a closed-case record to match.",
                "最高のキャリアランク。閉じた事件の実績を伴ってユニットを率いる。");
        put("FIRST CASE CLOSED", "FIRST CASE CLOSED", "最初の事件を閉じた");
        put("Complete your first case", "Complete your first case", "最初の事件を解決しよう");
        put("FLAWLESS LOGIC", "FLAWLESS LOGIC", "完璧な論理");
        put("Prove your deduction skills", "Prove your deduction skills", "推論力を証明しよう");
        put("NO HINT NEEDED", "NO HINT NEEDED", "ヒント不要");
        put("Trust your own investigation", "Trust your own investigation", "自分の捜査を信じよう");
        put("MASTER OF DEDUCTION", "MASTER OF DEDUCTION", "推論の達人");
        put("Become an expert at connecting evidence", "Become an expert at connecting evidence", "証拠をつなげる達人になろう");
        put("PERFECT INVESTIGATION", "PERFECT INVESTIGATION", "完璧な捜査");
        put("Leave no room for doubt", "Leave no room for doubt", "疑いの余地を残すな");
        put("UNBREAKABLE MIND", "UNBREAKABLE MIND", "不屈の精神");
        put("Maintain perfect investigative performance", "Maintain perfect investigative performance", "完璧な捜査パフォーマンスを維持しよう");
        put("LEGENDARY DETECTIVE", "LEGENDARY DETECTIVE", "伝説の探偵");
        put("Reach the highest level of investigative excellence", "Reach the highest level of investigative excellence", "最高水準の捜査力に到達しよう");
    }

    private UiText() {}

    /** Resolve an interface string for the current language. */
    public static String of(String en) {
        if (en == null) return "";
        String lang = Fx.lang();
        if ("en".equals(lang)) return en;
        String[] tr = T.get(en);
        if (tr == null) return en;
        String s = "my".equals(lang) ? tr[0] : tr[1];
        return s == null || s.isEmpty() ? en : s;
    }

    /** Resolve a printf-style template for the current language. */
    public static String fmt(String en, Object... args) {
        return String.format(of(en), args);
    }

    /** Localized rank display name. */
    public static String rank(Rank r) {
        return r == null ? "" : of(r.displayName);
    }

    /** Localized reason a case file is LOCKED, or "" when the file is open. */
    public static String unlockReason(CaseDefinition def, int closedCases) {
        if (def == null) return of("Unknown case.");
        int caseTier = CaseUnlockSystem.rankTier(def);
        int playerTier = Math.min(Rank.values().length - 1, Math.max(0, closedCases) / CaseUnlockSystem.CASES_PER_RANK);
        if (caseTier > playerTier) {
            Rank required = Rank.values()[Math.min(caseTier, Rank.values().length - 1)];
            int needed = Math.max(1, required.minCompleted - Math.max(0, closedCases));
            return fmt("Reach %s rank (%d more closed %s) to unlock this file.",
                    rank(required), needed, of(needed == 1 ? "case" : "cases"));
        }
        if (!def.available) return of("A new case is on its way. Stay tuned!");
        return "";
    }

    /** Localize a "CASE %03d" style label where number is supplied. */
    public static String caseLabel(int number) {
        return of(String.format("CASE %03d", number));
    }
}
