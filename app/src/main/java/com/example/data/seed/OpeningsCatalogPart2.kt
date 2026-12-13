package com.example.data.seed

import com.example.data.model.DifficultyLevel
import com.example.data.model.OpeningCategory
import com.example.data.model.OpeningEntity
import com.example.data.model.OpeningMoveExplanation
import com.example.data.model.OpeningVariation

object OpeningsCatalogPart2 {
    private fun mv(san: String, en: String, fa: String) = OpeningMoveExplanation(san, en, fa)
    private fun v(en: String, fa: String, moves: List<String>, ideaEn: String, ideaFa: String) =
        OpeningVariation(en, fa, moves, ideaEn, ideaFa)

    private fun opening(
        id: String, eco: String, cat: OpeningCategory, diff: DifficultyLevel,
        nameEn: String, nameFa: String,
        moves: List<OpeningMoveExplanation>,
        ideasEn: String, ideasFa: String,
        wPlanEn: String, wPlanFa: String,
        bPlanEn: String, bPlanFa: String,
        vars: List<OpeningVariation>,
        errEn: String, errFa: String,
        traps: List<String>,
        featured: Boolean = false,
        order: Int
    ) = SeedCodec.openingEntity(
        id, eco, cat, diff, nameEn, nameFa, moves, ideasEn, ideasFa,
        wPlanEn, wPlanFa, bPlanEn, bPlanFa, vars, errEn, errFa, traps, featured, order
    )

    val list: List<OpeningEntity> = listOf(
        // --- INDIAN DEFENSES (33..42) ---
        opening(
            "op_kings_indian", "E60", OpeningCategory.INDIAN_DEFENSES, DifficultyLevel.INTERMEDIATE,
            "King's Indian Defense", "دفاع هندی شاه",
            listOf(
                mv("d4", "Claims center.", "تسخیر مرکز."),
                mv("Nf6", "Prevents immediate e4.", "جلوگیری از پیشروی فوری e4."),
                mv("c4", "Gains queenside space.", "کسب فضای جناح وزیر."),
                mv("g6", "Prepares to fianchetto the dark-squared bishop.", "آماده‌سازی فینچتوی فیل سیاه‌رو."),
                mv("Nc3", "Prepares e4.", "آماده‌سازی پیشروی e4."),
                mv("Bg7", "Controls the long dark diagonal.", "تسلط بر قطر بزرگ سیاه."),
                mv("e4", "Establishes a massive classical center.", "ساخت مرکز عظیم کلاسیک."),
                mv("d6", "Supports ...e5 and stops e5.", "پشتیبانی از ...e5 و مهار پیشروی سفید.")
            ),
            "Dynamic counterattacking defense: White attacks on the queenside while Black storms the king.",
            "دفاعی پرهیجان با حمله سفید در جناح وزیر و طوفان پیاده‌ای سیاه در جناح شاه.",
            "Break on c5 with b4-c5, Be2, Nf3, O-O, and dominate the queenside.",
            "حمله در جناح وزیر با b4-c5 و فشار بر ستون c.",
            "Lock the center with ...e5 and launch ...f5-f4 and ...g5-g4 against White's king.",
            "قفل کردن مرکز با ...e5 و حمله کوبنده ...f5-f4 به شاه سفید.",
            listOf(
                v("Classical Mar del Plata", "کلاسیک مار دل پلاتا", listOf("d4", "Nf6", "c4", "g6", "Nc3", "Bg7", "e4", "d6", "Nf3", "O-O", "Be2", "e5"),
                    "Mutual opposite-wing pawn storms.", "طوفان متقابل پیاده‌ها در دو جناح."),
                v("Sämisch Variation", "واریانت زمیش", listOf("d4", "Nf6", "c4", "g6", "Nc3", "Bg7", "e4", "d6", "f3"),
                    "White fortifies e4 and prepares Be3/Qd2.", "سفید خانه e4 را مستحکم کرده و به جناح شاه حمله می‌کند.")
            ),
            "Playing ...e5 before castling and losing the d8-queen after dxe5.",
            "پیشروی ...e5 پیش از قلعه و ایجاد آسیب‌پذیری در ستون d.",
            listOf("tr_kid_saemisch_trap", "tr_kid_f5_sac"), featured = true, order = 33
        ),
        opening(
            "op_nimzo_indian", "E20", OpeningCategory.INDIAN_DEFENSES, DifficultyLevel.INTERMEDIATE,
            "Nimzo-Indian Defense", "دفاع نیمزوهندی",
            listOf(
                mv("d4", "Center control.", "کنترل مرکز."),
                mv("Nf6", "Controls e4.", "کنترل e4."),
                mv("c4", "Gains space.", "کسب فضا."),
                mv("e6", "Opens f8-bishop.", "باز کردن فیل سیاه."),
                mv("Nc3", "Threatens e4.", "تهدید e4."),
                mv("Bb4", "Pins the c3-knight to fight for e4 without occupying the center.", "آچمز کردن اسب c3 برای کنترل غیرمستقیم خانه e4.")
            ),
            "One of the most respected defenses in chess, fighting for e4 via piece pressure and doubled pawns.",
            "یکی از معتبرترین دفاع‌های شطرنج با تمرکز بر کنترل خانه e4 و ساختار پیاده‌ای.",
            "Gain the bishop pair and expand with e3, Bd3, Ne2, f3, e4.",
            "کسب جفت فیل و گسترش مرکز با e3، Bd3 و e4.",
            "Control e4, blockade doubled c-pawns, and attack c4 with ...c5 and ...Nc6.",
            "مهار پیاده‌های دوبل‌شده c و حمله به پیاده c4 با ...c5.",
            listOf(
                v("Rubinstein System", "سیستم روبینشتاین", listOf("d4", "Nf6", "c4", "e6", "Nc3", "Bb4", "e3", "O-O", "Bd3", "d5"),
                    "Solid classical development.", "گسترش کلاسیک و منظم.")
            ),
            "Trading Bxc3 without a clear plan for the weakened dark squares.",
            "تعویض زودهنگام Bxc3 بدون برنامه مشخص برای خانه‌های سیاه.",
            listOf("tr_nimzo_c4_trap"), order = 34
        ),
        opening(
            "op_queens_indian", "E12", OpeningCategory.INDIAN_DEFENSES, DifficultyLevel.INTERMEDIATE,
            "Queen's Indian Defense", "دفاع هندی وزیر",
            listOf(
                mv("d4", "Center.", "مرکز."),
                mv("Nf6", "Controls e4.", "کنترل e4."),
                mv("c4", "Gains space.", "کسب فضا."),
                mv("e6", "Flexibility.", "انعطاف."),
                mv("Nf3", "Sidesteps the Nimzo-Indian.", "پرهیز از آچمز نیمزوهندی."),
                mv("b6", "Fianchettoes the bishop to b7 to fight for e4.", "فینچتوی فیل در b7 برای کنترل خانه e4.")
            ),
            "Harmonious positional defense battling for the e4 and d5 central squares.",
            "دفاعی پوزیشنی و متعادل با نبرد ظریف بر سر خانه‌های e4 و d5.",
            "Fianchetto with g3, Bg2, O-O and challenge the long diagonal.",
            "فینچتو با g3 و Bg2 و مقابله روی قطر بزرگ.",
            "Control e4 with ...Bb7, ...Be7, ...Ne4 and ...f5 or ...d5.",
            "کنترل e4 با ...Bb7 و استقرار اسب در e4.",
            listOf(
                v("Fianchetto Main Line", "خط اصلی فینچتو", listOf("d4", "Nf6", "c4", "e6", "Nf3", "b6", "g3", "Bb7", "Bg2", "Be7"),
                    "Balanced strategic struggle.", "مبارزه استراتژیک متوازن.")
            ),
            "Allowing White to play d5 or e4 unchallenged.",
            "اجازه دادن به پیشروی بی‌مانع d5 یا e4 سفید.",
            listOf("tr_qid_bb4_trap"), order = 35
        ),
        opening(
            "op_grunfeld", "D80", OpeningCategory.INDIAN_DEFENSES, DifficultyLevel.ADVANCED,
            "Grünfeld Defense", "دفاع گرونفلد",
            listOf(
                mv("d4", "Center.", "مرکز."),
                mv("Nf6", "Develops.", "گسترش."),
                mv("c4", "Space.", "فضا."),
                mv("g6", "Fianchetto plan.", "طرح فینچتو."),
                mv("Nc3", "Prepares e4.", "آماده‌سازی e4."),
                mv("d5", "Strikes the center immediately, inviting White to build a target.", "ضربه فوری به مرکز با دعوت سفید به ساخت مرکز پیاده‌ای.")
            ),
            "Hypermodern favorite of world champions: attack White's broad pawn center with pieces.",
            "دفاع محبوب قهرمانان جهان برای تخریب مرکز بزرگ سفید با فشار سوارها.",
            "Build e4 after cxd5 and push d5 or advance kingside pawns.",
            "ساخت مرکز قوی با e4 و حمایت از پیاده d4.",
            "Pressure d4 with ...Bg7, ...c5, ...Nc6, and ...Bg4.",
            "فشار مداوم بر d4 با ...Bg7، ...c5 و ...Nc6.",
            listOf(
                v("Exchange Variation", "واریانت تعویض", listOf("d4", "Nf6", "c4", "g6", "Nc3", "d5", "cxd5", "Nxd5", "e4", "Nxc3", "bxc3", "Bg7"),
                    "The defining battle over White's d4-c3-e4 center.", "نبرد اصلی بر سر مرکز عظیم سفید.")
            ),
            "Misplacing the dark-squared bishop or neglecting queenside a-pawn counterplay.",
            "غفلت از ضدحمله در جناح وزیر و باقی ماندن پیاده ضعیف.",
            listOf("tr_grunfeld_qa4_trap"), order = 36
        ),
        opening(
            "op_benoni", "A60", OpeningCategory.INDIAN_DEFENSES, DifficultyLevel.INTERMEDIATE,
            "Modern Benoni", "بنونی مدرن",
            listOf(
                mv("d4", "Center.", "مرکز."),
                mv("Nf6", "Develops.", "گسترش."),
                mv("c4", "Space.", "فضا."),
                mv("c5", "Asymmetric challenge to d4.", "چالش نامتقارن پیاده d4."),
                mv("d5", "Claims space and fixes the pawn wedge.", "کسب فضای بیشتر و ایجاد ساختار نامتقارن."),
                mv("e6", "Challenges d5.", "چالش پیاده d5."),
                mv("Nc3", "Supports d5.", "پشتیبانی از d5."),
                mv("exd5", "Opens the e-file and gives Black a queenside majority.", "باز کردن ستون e و کسب اکثریت پیاده‌ای جناح وزیر.")
            ),
            "Sharp, imbalanced struggle: White has a central majority, Black a 3-vs-2 queenside majority.",
            "نبردی نامتقارن بین اکثریت مرکزی سفید و اکثریت جناح وزیر سیاه.",
            "Push e4-e5 and attack in the center before Black expands with ...b5.",
            "پیشروی e4-e5 و حمله مرکزی پیش از گسترش ...b5 سیاه.",
            "Use the g7-bishop, ...Re8, ...a6 and ...b5 queenside expansion.",
            "استفاده از فیل g7، ستون e و پیشروی ...b5.",
            listOf(
                v("Classical Benoni", "بنونی کلاسیک", listOf("d4", "Nf6", "c4", "c5", "d5", "e6", "Nc3", "exd5", "cxd5", "d6", "e4", "g6"),
                    "White aims for e5; Black prepares ...Bg7 and ...b5.", "سفید به دنبال e5 و سیاه در پی ...b5 است.")
            ),
            "Allowing White's e5 break without control over the f6/d6 squares.",
            "اجازه دادن به پیشروی کوبنده e5 بدون مهار کافی.",
            listOf("tr_benoni_e5_trap"), order = 37
        ),
        opening(
            "op_benko", "A57", OpeningCategory.INDIAN_DEFENSES, DifficultyLevel.INTERMEDIATE,
            "Benko Gambit", "گامبی بنکو",
            listOf(
                mv("d4", "Center.", "مرکز."),
                mv("Nf6", "Develops.", "گسترش."),
                mv("c4", "Space.", "فضا."),
                mv("c5", "Challenges d4.", "چالش d4."),
                mv("d5", "Advances.", "پیشروی."),
                mv("b5", "Sacrifices a pawn for permanent pressure down the a- and b-files.", "قربانی پیاده برای فشار بلندمدت در ستون‌های باز a و b.")
            ),
            "Positional gambit where Black sacrifices a pawn for long-term queenside pressure.",
            "گامبی پوزیشنی که سیاه با قربانی یک پیاده، فشار دائمی در جناح وزیر می‌سازد.",
            "Keep the extra pawn safely or return it cleanly for central activity.",
            "حفظ پیاده اضافی یا پس دادن آن برای ابتکار عمل مرکزی.",
            "Double rooks on the a- and b-files with ...Ba6, ...Qa5, and ...g6-Bg7.",
            "جفت کردن رخ‌ها در ستون‌های a و b با کمک فیل g7 و a6.",
            listOf(
                v("Accepted Main Line", "خط اصلی پذیرفته‌شده", listOf("d4", "Nf6", "c4", "c5", "d5", "b5", "cxb5", "a6", "bxa6", "Bxa6"),
                    "Black gains open files and diagonal pressure.", "سیاه ستون‌های باز و قطر فعال به دست می‌آورد.")
            ),
            "Castling queenside or ignoring the a6-f1 diagonal.",
            "غفلت از فشار فیل سیاه در خانه a6 روی قطر a6-f1.",
            listOf("tr_benko_bxf1_trap"), order = 38
        ),
        opening(
            "op_bogo_indian", "E11", OpeningCategory.INDIAN_DEFENSES, DifficultyLevel.INTERMEDIATE,
            "Bogo-Indian Defense", "دفاع بوگوهندی",
            listOf(
                mv("d4", "Center.", "مرکز."),
                mv("Nf6", "Develops.", "گسترش."),
                mv("c4", "Space.", "فضا."),
                mv("e6", "Opens bishop.", "باز کردن فیل."),
                mv("Nf3", "Avoids Nimzo-Indian.", "پرهیز از نیمزوهندی."),
                mv("Bb4+", "Checks immediately to trade off or disrupt White's coordination.", "کیش فوری با فیل برای برهم زدن هماهنگی سوارهای سفید.")
            ),
            "Practical, solid setup fighting for the dark squares and smooth kingside castling.",
            "دفاعی کاربردی و مستحکم برای کنترل خانه‌های سیاه و قلعه سریع.",
            "Block with Nbd2 or Bd2 and fight for the bishop pair or e4.",
            "پاسخ با Nbd2 یا Bd2 و تلاش برای کسب برتری فضایی.",
            "Play ...O-O, ...d6/...e5 or ...d5 setups cleanly.",
            "قلعه کوچک و انتخاب ساختار منعطف ...d6 یا ...d5.",
            listOf(
                v("4.Bd2 Variation", "واریانت 4.Bd2", listOf("d4", "Nf6", "c4", "e6", "Nf3", "Bb4+", "Bd2", "Qe7"),
                    "Solid queen support for the bishop.", "پشتیبانی از فیل با وزیر در e7.")
            ),
            "Getting the bishop trapped after ...Bxd2 without dark-square coverage.",
            "از دست دادن کنترل خانه‌های سیاه پس از تعویض بی‌هدف فیل.",
            listOf("tr_bogo_c5_trap"), order = 39
        ),
        opening(
            "op_budapest", "A51", OpeningCategory.INDIAN_DEFENSES, DifficultyLevel.INTERMEDIATE,
            "Budapest Gambit", "گامبی بوداپست",
            listOf(
                mv("d4", "Center.", "مرکز."),
                mv("Nf6", "Develops.", "گسترش."),
                mv("c4", "Space.", "فضا."),
                mv("e5", "Immediate tactical countergambit against d4.", "ضدگامبی فوری برای حمله به ساختار سفید و بازی تیز."),
                mv("dxe5", "Captures.", "گرفتن پیاده."),
                mv("Ng4", "Targets the e5 pawn with active piece play.", "حمله فوری به پیاده e5 با اسب.")
            ),
            "Surprise tactical weapon with deadly smothered-mate and f2 traps.",
            "سلاح تاکتیکی غافلگیرکننده سرشار از تله‌های مات خفه و حمله به f2.",
            "Develop calmly with Bf4/Nf3 and return the pawn only on good terms.",
            "گسترش آرام با Bf4 و Nf3 بدون طمع برای حفظ پیاده.",
            "Target e5 with ...Nc6, ...Bc5, ...Qe7 and pressure f2.",
            "حمله هماهنگ به e5 و خانه f2 با ...Bc5 و ...Qe7.",
            listOf(
                v("Kieninger Trap Line", "شاخه تله کینینگر", listOf("d4", "Nf6", "c4", "e5", "dxe5", "Ng4", "Bf4", "Nc6", "Nf3", "Bb4+", "Nbd2", "Qe7"),
                    "Prepares the classic ...Nd3# trap!", "آماده‌سازی تله کلاسیک ...Nd3#!")
            ),
            "Playing a3? in the Kieninger line allowing ...Ngxe5 and ...Nd3#!",
            "حرکت اشتباه a3؟ که منجر به مات خفه ...Nd3# می‌شود!",
            listOf("tr_budapest_kieninger", "tr_budapest_f2"), order = 40
        ),
        opening(
            "op_old_indian", "A53", OpeningCategory.INDIAN_DEFENSES, DifficultyLevel.BEGINNER,
            "Old Indian Defense", "دفاع هندی قدیم",
            listOf(
                mv("d4", "Center.", "مرکز."),
                mv("Nf6", "Develops.", "گسترش."),
                mv("c4", "Space.", "فضا."),
                mv("d6", "Solidly prepares ...e5 without fianchettoing.", "آماده‌سازی ساده ...e5 بدون فینچتو."),
                mv("Nc3", "Controls e4.", "کنترل e4."),
                mv("Nbd7", "Supports ...e5 cleanly.", "پشتیبانی از ...e5.")
            ),
            "Classical, sturdy alternative to the King's Indian with ...e5 central counterplay.",
            "جایگزین ساده و مستحکم برای هندی شاه با ایده ...e5 در مرکز.",
            "Expand with e4, Be2, Nf3 and gain space.",
            "گسترش با e4، Be2 و کسب فضای مرکزی.",
            "Play ...e5, ...Be7, ...O-O and maneuver toward c5 or f5.",
            "بازی ...e5، ...Be7 و مانور در جناح وزیر یا شاه.",
            listOf(
                v("Janowski Setup", "آرایش یانوفسکی", listOf("d4", "Nf6", "c4", "d6", "Nc3", "e5", "Nf3", "Nbd7"),
                    "Flexible central stance.", "ساختار انعطاف‌پذیر در مرکز.")
            ),
            "Trading ...exd4 prematurely without freeing pieces.",
            "تعویض زودهنگام ...exd4 و واگذاری مرکز به سفید.",
            listOf("tr_old_indian_trap"), order = 41
        ),
        opening(
            "op_catalan", "E00", OpeningCategory.INDIAN_DEFENSES, DifficultyLevel.ADVANCED,
            "Catalan Opening", "گشایش کاتالان",
            listOf(
                mv("d4", "Center.", "مرکز."),
                mv("Nf6", "Develops.", "گسترش."),
                mv("c4", "Space.", "فضا."),
                mv("e6", "Solid.", "مستحکم."),
                mv("g3", "Prepares Bg2 to exert immense pressure on the h1-a8 diagonal.", "آماده‌سازی فیل در g2 برای فشار مداوم بر قطر h1-a8."),
                mv("d5", "Claims center.", "کنترل مرکز."),
                mv("Bg2", "The Catalan sniper takes aim.", "استقرار فیل تک‌تیرانداز کاتالان.")
            ),
            "Positional masterpiece combining Queen's Gambit structure with a fianchettoed light bishop.",
            "شاهکار پوزیشنی با ترکیب ساختار گامبی وزیر و فیل فینچتوشده قدرتمند.",
            "Pressure Black's queenside with Qa4+, Ne5, and the g2-bishop.",
            "فشار بلندمدت بر جناح وزیر سیاه با کمک فیل g2.",
            "Choose between Closed (...Be7, ...c6) or Open (...dxc4) Catalan.",
            "انتخاب بین کاتالان بسته یا باز و حل مشکل فیل c8.",
            listOf(
                v("Open Catalan", "کاتالان باز", listOf("d4", "Nf6", "c4", "e6", "g3", "d5", "Bg2", "dxc4", "Nf3"),
                    "Black grabs c4 temporarily for queenside counterplay.", "سیاه موقتاً پیاده c4 را گرفته و در جناح وزیر بازی می‌کند.")
            ),
            "Hanging the b7 pawn or ignoring the g2-bishop's x-ray down the diagonal.",
            "غفلت از اشعه ایکس فیل g2 به سمت خانه b7 و رخ a8.",
            listOf("tr_catalan_b7_trap"), featured = true, order = 42
        ),

        // --- FLANK OPENINGS (43..48) ---
        opening(
            "op_english", "A10", OpeningCategory.FLANK_OPENINGS, DifficultyLevel.INTERMEDIATE,
            "English Opening", "گشایش انگلیسی",
            listOf(
                mv("c4", "Controls d5 from the flank and preserves maximum flexibility.", "کنترل خانه d5 از جناح و حفظ حداکثر انعطاف‌پذیری."),
                mv("e5", "Reversed Sicilian: Black claims central space.", "سیسیلی معکوس: سیاه مرکز را می‌گیرد."),
                mv("Nc3", "Reinforces d5 control.", "تقویت کنترل خانه d5."),
                mv("Nf6", "Develops cleanly.", "گسترش روان.")
            ),
            "Strategic flank opening full of transpositions into Sicilian-in-reverse and d4 systems.",
            "گشایشی استراتژیک با قابلیت انتقال به ساختارهای متنوع و سیسیلی معکوس.",
            "Fianchetto g3-Bg2, control d5, and expand on the queenside with Rb1-b4.",
            "فینچتوی g3-Bg2، کنترل d5 و پیشروی در جناح وزیر.",
            "Challenge d4/e4 directly with ...e5, ...Bb4, or ...c6/...d5.",
            "مبارزه مستقیم برای مرکز با ...e5 یا ...d5.",
            listOf(
                v("Symmetrical English", "انگلیسی متقارن", listOf("c4", "c5", "Nc3", "Nc6", "g3", "g6", "Bg2", "Bg7"),
                    "Balanced positional maneuvering.", "مانورهای پوزیشنی متعادل.")
            ),
            "Neglecting king safety while expanding only on the queenside.",
            "غفلت از امنیت شاه در جریان پیشروی‌های جناح وزیر.",
            listOf("tr_english_nd4_trap"), featured = true, order = 43
        ),
        opening(
            "op_reti", "A04", OpeningCategory.FLANK_OPENINGS, DifficultyLevel.INTERMEDIATE,
            "Réti Opening", "گشایش رتی",
            listOf(
                mv("Nf3", "Develops flexibly, controlling e5 and d4 without committing pawns.", "گسترش انعطاف‌پذیر اسب با کنترل e5 و d4 بدون تعهد پیاده‌ای."),
                mv("d5", "Takes central space.", "اشغال مرکز."),
                mv("c4", "Attacks d5 from the flank in hypermodern style.", "حمله به مرکز d5 از جناح به سبک هایپرمودرن."),
                mv("e6", "Supports d5.", "حمایت از d5.")
            ),
            "Hypermodern classic controlling the center with pieces and flank breaks.",
            "گشایش هایپرمودرن کلاسیک با کنترل مرکز توسط سوارها و ضربات جناحی.",
            "Fianchetto with g3, Bg2, b3, Bb2 and pressure Black's center.",
            "فینچتوی دوگانه و فشار بر پیاده‌های مرکزی سیاه.",
            "Keep d5 firm with ...c6 or gain space with ...d4.",
            "حفظ مرکز با ...c6 یا پیشروی جسورانه ...d4.",
            listOf(
                v("Réti Gambit Accepted", "گامبی رتی پذیرفته‌شده", listOf("Nf3", "d5", "c4", "dxc4", "e3"),
                    "White easily regains c4 with a great position.", "سفید به‌راحتی پیاده را پس می‌گیرد.")
            ),
            "Allowing Black to play ...d4 and support it cleanly.",
            "اجازه پیشروی ...d4 بدون آماده داشتن پاسخ c4/e3.",
            listOf("tr_reti_trap"), order = 44
        ),
        opening(
            "op_birds", "A02", OpeningCategory.FLANK_OPENINGS, DifficultyLevel.INTERMEDIATE,
            "Bird's Opening", "گشایش برد",
            listOf(
                mv("f4", "Controls e5 directly and mirrors the Dutch Defense a tempo up.", "کنترل مستقیم خانه e5، مانند دفاع هلندی با یک تمپو بیشتر."),
                mv("d5", "Stakes a central claim.", "گرفتن مرکز."),
                mv("Nf3", "Reinforces e5 control.", "تقویت کنترل e5."),
                mv("Nf6", "Develops harmoniously.", "گسترش هماهنگ.")
            ),
            "Combative flank opening aiming for e5 control and kingside attacking play.",
            "گشایش جناحی تهاجمی با هدف کنترل e5 و حمله در جناح شاه.",
            "Fianchetto b3-Bb2, plant a knight on e5, and swing Qe1-h4.",
            "فینچتو b3-Bb2، استقرار اسب در e5 و انتقال وزیر به جناح شاه.",
            "Meet 1.f4 with ...d5, ...g6, or the sharp From's Gambit (1...e5!).",
            "پاسخ محکم ...d5 یا گامبی تند فروم (1...e5!).",
            listOf(
                v("From's Gambit", "گامبی فروم", listOf("f4", "e5", "fxe5", "d6"),
                    "Black attacks the weakened e1-h4 diagonal.", "سیاه به قطر ضعیف‌شده e1-h4 حمله می‌کند.")
            ),
            "Playing g3 after From's Gambit ...d6 and walking into ...Qh4 mate patterns.",
            "غفلت از قطر ضعیف e1-h4 و دریافت مات سریع!",
            listOf("tr_froms_gambit_mate"), order = 45
        ),
        opening(
            "op_nimzo_larsen", "A01", OpeningCategory.FLANK_OPENINGS, DifficultyLevel.BEGINNER,
            "Nimzo-Larsen Attack", "حمله نیمزو-لارسن",
            listOf(
                mv("b3", "Prepares Bb2 to fire down the long light diagonal at e5 and g7.", "آماده‌سازی فیل b2 برای کنترل قطر بزرگ سفید."),
                mv("e5", "Claims the center.", "تسخیر مرکز."),
                mv("Bb2", "Pressures e5 immediately.", "فشار فوری بر پیاده e5."),
                mv("Nc6", "Defends e5.", "دفاع از e5."),
                mv("e3", "Flexible central support.", "پشتیبانی منعطف مرکزی.")
            ),
            "Creative flank opening bypassing heavy theory and focusing on long-diagonal pressure.",
            "گشایش خلاقانه جناحی با فشار مداوم روی قطر بزرگ a1-h8.",
            "Target e5 and build c4/Bb5/Nf3 pressure.",
            "فشار بر e5 و آچمز اسب c6 با Bb5.",
            "Support e5 cleanly with ...Nc6, ...d6, and ...Bd6.",
            "حمایت منظم از e5 با ...Nc6 و ...Bd6.",
            listOf(
                v("Modern Variation", "واریانت مدرن", listOf("b3", "e5", "Bb2", "Nc6", "e3", "Nf6", "Bb5"),
                    "White pressures e5 indirectly.", "سفید به‌طور غیرمستقیم روی e5 فشار می‌آورد.")
            ),
            "Leaving the f1-a6 or e1-h4 diagonals exposed after early g3/f4.",
            "باز گذاشتن قطرهای خطرناک پیرامون شاه.",
            listOf("tr_larsen_trap"), order = 46
        ),
        opening(
            "op_kia", "A07", OpeningCategory.FLANK_OPENINGS, DifficultyLevel.BEGINNER,
            "King's Indian Attack", "حمله هندی شاه",
            listOf(
                mv("Nf3", "Flexible development.", "گسترش منعطف."),
                mv("d5", "Central claim.", "کنترل مرکز."),
                mv("g3", "Prepares Bg2.", "آماده‌سازی فینچتو."),
                mv("Nf6", "Develops.", "گسترش."),
                mv("Bg2", "Long diagonal control.", "کنترل قطر بزرگ."),
                mv("c6", "Solid center.", "مرکز مستحکم."),
                mv("O-O", "King safety.", "امنیت شاه."),
                mv("Bg4", "Active bishop.", "فیل فعال."),
                mv("d3", "Prepares Nbd2 and e4.", "آماده‌سازی Nbd2 و e4.")
            ),
            "Universal attacking setup against many Black defenses, culminating in e4-e5 and kingside attack.",
            "سیستم همه‌کاره و تهاجمی که به پیشروی e4-e5 و حمله جناح شاه می‌انجامد.",
            "Play Nbd2, e4, Re1, e5, and Nf1-h2-g4.",
            "بازی Nbd2، e4، Re1 و پیشروی e5 برای حمله به شاه سیاه.",
            "Develop smoothly and contest e4/d5 with ...Nbd7 and ...e5.",
            "گسترش هماهنگ و مقابله با طرح e4 سفید.",
            listOf(
                v("vs French Setup", "مقابل ساختار فرانسوی", listOf("e4", "e6", "d3", "d5", "Nd2", "Nf6", "Ngf3"),
                    "Bobby Fischer's signature KIA weapon.", "سلاح معروف بابی فیشر در حمله هندی شاه.")
            ),
            "Pushing e4 without defending d4/e5 properly.",
            "پیشروی e4 پیش از تکمیل آماده‌سازی‌های دفاعی.",
            listOf("tr_kia_e5_trap"), order = 47
        ),
        opening(
            "op_sokolsky", "A00", OpeningCategory.FLANK_OPENINGS, DifficultyLevel.BEGINNER,
            "Sokolsky Opening (Orangutan)", "گشایش سوکولسکی (اورانگوتان)",
            listOf(
                mv("b4", "Grabs queenside space immediately and prepares Bb2.", "کسب فوری فضا در جناح وزیر و آماده‌سازی Bb2."),
                mv("e5", "Strikes the center and attacks b4.", "اشغال مرکز و حمله به پیاده b4."),
                mv("Bb2", "Sacrifices or defends b4 by hitting e5!", "دفاع غیرمستقیم از b4 با حمله به e5!"),
                mv("Bxb4", "Takes b4 (or ...f6).", "گرفتن پیاده b4."),
                mv("Bxe5", "Wins e5 and eyes g7.", "زدن پیاده e5 و تهدید خانه g7.")
            ),
            "Offbeat flank opening aiming for lively tactical play on the a1-h8 diagonal.",
            "گشایشی غیرمتعارف و سرگرم‌کننده با تمرکز بر قطر بزرگ a1-h8.",
            "Target g7 and c7 with Bb2 and c4.",
            "فشار بر g7 و c7 با فیل b2 و پیشروی c4.",
            "Defend e5 with ...f6 or ...d6 and enjoy the extra center.",
            "دفاع از e5 و بهره‌برداری از برتری در مرکز.",
            listOf(
                v("Main Line ...f6", "خط اصلی ...f6", listOf("b4", "e5", "Bb2", "f6", "b5", "d5"),
                    "Black keeps a strong pawn center.", "سیاه مرکز پیاده‌ای قدرتمندی می‌سازد.")
            ),
            "Taking b4 and forgetting g7 is undefended!",
            "گرفتن b4 و رها کردن پیاده g7 بدون دفاع!",
            listOf("tr_orangutan_g7_trap"), order = 48
        ),

        // --- OTHER SYSTEMS & DEFENSES (49..54) ---
        opening(
            "op_dutch", "A80", OpeningCategory.OTHER_SYSTEMS, DifficultyLevel.INTERMEDIATE,
            "Dutch Defense", "دفاع هلندی",
            listOf(
                mv("d4", "Claims center.", "کنترل مرکز."),
                mv("f5", "Fights immediately for the e4 square with kingside ambitions.", "مبارزه فوری برای خانه e4 و آماده شدن برای حمله در جناح شاه."),
                mv("g3", "Fianchettoes to fight over e4 and the h1-a8 diagonal.", "فینچتوی فیل برای کنترل e4 و قطر بزرگ."),
                mv("Nf6", "Develops.", "گسترش."),
                mv("Bg2", "Completes fianchetto.", "تکمیل فینچتو.")
            ),
            "Fighting response to 1.d4 creating sharp asymmetrical battles (Leningrad & Stonewall).",
            "دفاعی جنگنده در برابر 1.d4 با شاخه‌های معروف لنینگراد و دیوار سنگی.",
            "Target the weakened e1-h4/a2-g8 diagonals and control e5.",
            "بهره‌برداری از ضعف قطرهای شاه سیاه و کنترل خانه e5.",
            "Choose Leningrad (...g6, ...Bg7) or Stonewall (...e6, ...d5, ...c6).",
            "انتخاب سیستم لنینگراد یا دیوار سنگی با تسلط بر خانه e4.",
            listOf(
                v("Leningrad Dutch", "هلندی لنینگراد", listOf("d4", "f5", "g3", "Nf6", "Bg2", "g6", "Nf3", "Bg7"),
                    "Dynamic fianchetto setup.", "ساختار پویای فینچتو."),
                v("Stonewall Dutch", "هلندی دیوار سنگی", listOf("d4", "f5", "c4", "Nf6", "g3", "e6", "Bg2", "d5"),
                    "Iron grip on e4.", "تسلط آهنین بر خانه e4.")
            ),
            "Falling for early 2.Bg5 or 2.e4 (Staunton Gambit) traps on h5.",
            "افتادن در تله‌های زودهنگام گامبی استانتون یا Bg5.",
            listOf("tr_dutch_staunton_trap", "tr_dutch_bg5_trap"), order = 49
        ),
        opening(
            "op_trompowsky", "A45", OpeningCategory.OTHER_SYSTEMS, DifficultyLevel.INTERMEDIATE,
            "Trompowsky Attack", "حمله تروپوفسکی",
            listOf(
                mv("d4", "Center.", "مرکز."),
                mv("Nf6", "Develops.", "گسترش."),
                mv("Bg5", "Immediately threatens Bxf6 to damage Black's pawn structure.", "تهدید فوری Bxf6 برای آسیب زدن به ساختار پیاده‌ای سیاه."),
                mv("Ne4", "Counterattacks the bishop actively.", "ضدحمله فعال به فیل سفید.")
            ),
            "Practical sidestep of heavy Indian theory, leading to fresh tactical positions.",
            "روشی کارآمد برای پرهیز از تئوری سنگین دفاع‌های هندی.",
            "Retreat Bf4 or Bh4 and fight for central control.",
            "عقب‌نشینی فیل به f4 یا h4 و کنترل مرکز.",
            "Play ...Ne4, ...d5, or ...e6/...c5 cleanly.",
            "ضدحمله با ...Ne4 یا ساختار منظم ...c5.",
            listOf(
                v("2...e6 Line", "شاخه 2...e6", listOf("d4", "Nf6", "Bg5", "e6", "e4", "h6", "Bxf6", "Qxf6"),
                    "Sharp tactical struggle.", "نبرد تاکتیکی تند.")
            ),
            "Getting the bishop trapped after ...Ne4 and ...g5/...h5.",
            "به دام افتادن فیل سفید در جناح شاه.",
            listOf("tr_trompowsky_trap"), order = 50
        ),
        opening(
            "op_torre", "A46", OpeningCategory.OTHER_SYSTEMS, DifficultyLevel.BEGINNER,
            "Torre Attack", "حمله توره",
            listOf(
                mv("d4", "Center.", "مرکز."),
                mv("Nf6", "Develops.", "گسترش."),
                mv("Nf3", "Develops.", "گسترش."),
                mv("e6", "Solid.", "مستحکم."),
                mv("Bg5", "Pins the f6-knight harmoniously.", "آچمز کردن اسب f6 با هماهنگی کامل.")
            ),
            "Dependable system combining Colle-like solidity with an active Bg5 pin.",
            "سیستمی مطمئن که استحکام کول را با آچمز فعال Bg5 ترکیب می‌کند.",
            "Follow with e3, Nbd2, c3, Bd3, and Ne5.",
            "ادامه با e3، Nbd2، Bd3 و استقرار اسب در e5.",
            "Break the pin with ...Be7, ...h6, and ...c5.",
            "شکستن آچمز با ...Be7 و ...c5.",
            listOf(
                v("Classical Setup", "ساختار کلاسیک", listOf("d4", "Nf6", "Nf3", "e6", "Bg5", "Be7", "e3", "O-O"),
                    "Steady positional buildup.", "رشد آرام پوزیشنی.")
            ),
            "Leaving b2 undefended against ...Qb6.",
            "رها کردن پیاده b2 در برابر ...Qb6.",
            listOf("tr_torre_b2_trap"), order = 51
        ),
        opening(
            "op_veresov", "D01", OpeningCategory.OTHER_SYSTEMS, DifficultyLevel.INTERMEDIATE,
            "Richter-Veresov Attack", "حمله ریشتر-ورزوف",
            listOf(
                mv("d4", "Center.", "مرکز."),
                mv("d5", "Center.", "مرکز."),
                mv("Nc3", "Develops aiming for e4.", "گسترش با هدف آماده‌سازی e4."),
                mv("Nf6", "Controls e4.", "کنترل e4."),
                mv("Bg5", "Pressures f6 to support e4.", "فشار بر f6 برای تسهیل پیشروی e4.")
            ),
            "Direct attacking system striving for quick e4 and kingside castling attacks.",
            "سیستمی مستقیم برای پیشروی سریع e4 و حمله به قلعه کوچک.",
            "Push e4 or f3-e4 and castle queenside.",
            "پیشروی e4 و قلعه بزرگ برای حمله.",
            "Challenge with ...Bf5, ...Nbd7, and ...c6/...e5.",
            "مقابله با ...Bf5 و ...Nbd7 و ...c5.",
            listOf(
                v("Main Line", "خط اصلی", listOf("d4", "d5", "Nc3", "Nf6", "Bg5", "Bf5", "f3"),
                    "White insists on playing e4.", "اصرار سفید بر پیشروی e4.")
            ),
            "Blocking the c-pawn without active piece compensation.",
            "بستن مسیر پیاده c بدون ایجاد فعالیت کافی سوارها.",
            listOf("tr_veresov_trap"), order = 52
        ),
        opening(
            "op_stonewall_attack", "D00", OpeningCategory.OTHER_SYSTEMS, DifficultyLevel.BEGINNER,
            "Stonewall Attack", "حمله دیوار سنگی",
            listOf(
                mv("d4", "Center.", "مرکز."),
                mv("d5", "Center.", "مرکز."),
                mv("e3", "Supports d4.", "حمایت از d4."),
                mv("Nf6", "Develops.", "گسترش."),
                mv("Bd3", "Aims at h7.", "نشانه رفتن h7."),
                mv("e6", "Solid.", "مستحکم."),
                mv("f4", "Locks down e5 with the Stonewall triangle.", "ایجاد مثلث دیوار سنگی برای تسلط کامل بر خانه e5.")
            ),
            "Structured attacking plan focused on planting a knight on e5 and swinging Rf3-h3.",
            "طرح هجومی ساختاریافته با کاشتن اسب در e5 و انتقال رخ از f3 به h3.",
            "Play c3, Nf3, O-O, Ne5, Rf3-h3.",
            "استقرار اسب در e5 و حمله به جناح شاه با Rf3 و Qh5.",
            "Exploit the e4 outpost and trade off White's d3-bishop.",
            "استفاده از خانه e4 و تعویض فیل خطرناک d3.",
            listOf(
                v("Standard Formation", "آرایش استاندارد", listOf("d4", "d5", "e3", "Nf6", "Bd3", "e6", "f4", "c5", "c3"),
                    "Classic Stonewall setup.", "ساختار کلاسیک دیوار سنگی.")
            ),
            "Letting the c1-bishop remain trapped behind e3-d4-c3.",
            "محبوس شدن فیل c1 در پشت زنجیره پیاده‌ای.",
            listOf("tr_stonewall_h7_trap"), order = 53
        ),
        opening(
            "op_owens", "B00", OpeningCategory.OTHER_SYSTEMS, DifficultyLevel.BEGINNER,
            "Owen's Defense", "دفاع اوون",
            listOf(
                mv("e4", "Center.", "مرکز."),
                mv("b6", "Prepares ...Bb7 to attack e4 and the g2 square.", "آماده‌سازی ...Bb7 برای حمله به e4 و خانه g2."),
                mv("d4", "Takes full center.", "تسخیر مرکز."),
                mv("Bb7", "Pressures e4 immediately.", "فشار فوری به پیاده e4."),
                mv("Bd3", "Defends e4 cleanly.", "دفاع تمیز از پیاده e4.")
            ),
            "Hypermodern flank defense targeting White's central pawns with the b7-bishop.",
            "دفاعی هایپرمودرن با هدف‌گیری پیاده‌های مرکزی سفید توسط فیل b7.",
            "Defend e4 with Bd3 or Nc3 and keep strong central space.",
            "دفاع از e4 با Bd3 و حفظ برتری مرکزی.",
            "Combine ...Bb7 with ...e6, ...Bb4, and ...f5.",
            "ترکیب فیل b7 با آچمز ...Bb4 و پیشروی ...f5.",
            listOf(
                v("Matovinsky Gambit", "گامبی ماتووینسکی", listOf("e4", "b6", "d4", "Bb7", "Bd3", "f5"),
                    "Sharp counterattack targeting g2!", "ضدحمله تند برای هدف قرار دادن g2!")
            ),
            "Playing 6.exf5?? after 5...f5 allowing 6...Bxg2! winning the h1 rook.",
            "زدن پیاده 6.exf5?? و از دست دادن رخ h1 پس از 6...Bxg2!",
            listOf("tr_owens_g2_trap"), order = 54
        )
    )
}
