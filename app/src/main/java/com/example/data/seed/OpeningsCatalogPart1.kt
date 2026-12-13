package com.example.data.seed

import com.example.data.model.DifficultyLevel
import com.example.data.model.OpeningCategory
import com.example.data.model.OpeningEntity
import com.example.data.model.OpeningMoveExplanation
import com.example.data.model.OpeningVariation

object OpeningsCatalogPart1 {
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
        // --- OPEN GAMES (1..12) ---
        opening(
            "op_italian", "C50", OpeningCategory.OPEN_GAMES, DifficultyLevel.BEGINNER,
            "Italian Game", "بازی ایتالیایی",
            listOf(
                mv("e4", "Claims central space and opens lines for Queen and Bishop.", "تسخیر مرکز و باز کردن مسیر وزیر و فیل."),
                mv("e5", "Mirrors central control and challenges d4.", "مقابله در مرکز و کنترل خانه d4."),
                mv("Nf3", "Develops a knight with tempo against e5.", "گسترش اسب همراه با حمله به پیاده e5."),
                mv("Nc6", "Defends e5 and controls d4.", "دفاع از e5 و کنترل خانه d4."),
                mv("Bc4", "Targets the vulnerable f7 square directly.", "هدف قرار دادن نقطه ضعیف f7 با فیل."),
                mv("Bc5", "Develops actively toward the center and f2.", "گسترش فعال فیل به سمت مرکز و خانه f2.")
            ),
            "Rapid piece development, castling safety, and pressure on f7 and the center.",
            "گسترش سریع سوارها، امنیت قلعه و فشار بر خانه حساس f7 و مرکز صفحه.",
            "Build a strong pawn center with c3 and d4, or play d3 for slow maneuvering.",
            "ایجاد مرکز قوی با c3 و d4 یا بازی آرام‌تر با d3 و مانور سوارها.",
            "Equalize centrally with ...Nf6, ...d6, and timely ...d5 counterstrikes.",
            "توسعه سریع با ...Nf6 و ...d6 و ضربه متقابل ...d5 در زمان مناسب.",
            listOf(
                v("Giuoco Piano (c3)", "جوکو پیانو (c3)", listOf("e4", "e5", "Nf3", "Nc6", "Bc4", "Bc5", "c3", "Nf6", "d4"),
                    "White strikes in the center immediately with d4.", "سفید بلافاصله با d4 به مرکز حمله می‌کند."),
                v("Two Knights Defense", "دفاع دو اسب", listOf("e4", "e5", "Nf3", "Nc6", "Bc4", "Nf6"),
                    "Black counterattacks e4 instead of mirroring Bc5.", "سیاه به‌جای Bc5 مستقیماً به پیاده e4 حمله می‌کند.")
            ),
            "Advancing d4 prematurely without support or neglecting f7/f2 tactics.",
            "پیشروی شتاب‌زده d4 بدون پشتیبانی یا غفلت از تاکتیک‌های روی f7.",
            listOf("tr_legal_mate", "tr_blackburne_shilling", "tr_fried_liver"),
            featured = true, order = 1
        ),
        opening(
            "op_ruy_lopez", "C60", OpeningCategory.OPEN_GAMES, DifficultyLevel.INTERMEDIATE,
            "Ruy Lopez (Spanish Opening)", "روی لوپز (گشایش اسپانیایی)",
            listOf(
                mv("e4", "Takes central control.", "کنترل مرکز صفحه."),
                mv("e5", "Contests the center symmetrically.", "پاسخ متقارن در مرکز."),
                mv("Nf3", "Attacks e5 and prepares kingside castling.", "حمله به e5 و آماده‌سازی قلعه کوچک."),
                mv("Nc6", "Supports e5 naturally.", "پشتیبانی از پیاده e5."),
                mv("Bb5", "Pressures the defender of e5 and fights for long-term space.", "فشار بر مدافع e5 و کسب برتری فضایی بلندمدت."),
                mv("a6", "Morphy Defense: questions the bishop immediately.", "دفاع مورفی: سوال فوری از فیل سفید و کسب تمپو."),
                mv("Ba4", "Maintains the pin threat while keeping flexibility.", "حفظ فشار روی قطر a4-e8 و انعطاف‌پذیری."),
                mv("Nf6", "Develops and attacks e4.", "گسترش اسب و حمله به e4."),
                mv("O-O", "Secures the king and prepares Re1.", "امن کردن شاه و آماده‌سازی Re1.")
            ),
            "Deep strategic battle for central control, e5 tension, and queenside space.",
            "نبرد استراتژیک عمیق بر سر مرکز، تنش در e5 و فضای جناح وزیر.",
            "Castle early, play c3 and d4, and maneuver the knight via Nbd2-f1-g3.",
            "قلعه زودهنگام، بازی c3 و d4 و مانور اسب از مسیر Nbd2-f1-g3.",
            "Play ...Be7, ...b5, ...d6, and hold the strongpoint on e5.",
            "بازی ...Be7، ...b5، ...d6 و حفظ خانه کلیدی e5.",
            listOf(
                v("Berlin Defense", "دفاع برلین", listOf("e4", "e5", "Nf3", "Nc6", "Bb5", "Nf6", "O-O", "Nxe4"),
                    "Solid counterattack leading to deep endgame structures.", "ضدحمله مستحکم که به آخر بازی‌های فنی می‌انجامد."),
                v("Exchange Variation", "واریانت تعویض", listOf("e4", "e5", "Nf3", "Nc6", "Bb5", "a6", "Bxc6", "dxc6"),
                    "White doubles Black's c-pawns aiming for a better pawn endgame.", "سفید پیاده‌های جناح وزیر سیاه را دوبل می‌کند.")
            ),
            "Trying to win the e5 pawn too early on move 6 without developing.",
            "تلاش زودهنگام برای گرفتن پیاده e5 در حرکت ششم پیش از قلعه.",
            listOf("tr_noahs_ark", "tr_mortimer", "tr_fishing_pole"),
            featured = true, order = 2
        ),
        opening(
            "op_scotch", "C44", OpeningCategory.OPEN_GAMES, DifficultyLevel.BEGINNER,
            "Scotch Game", "بازی اسکاتلندی",
            listOf(
                mv("e4", "Opens central files and diagonals.", "باز کردن مرکز."),
                mv("e5", "Matches central claim.", "کنترل متقابل مرکز."),
                mv("Nf3", "Develops and threatens e5.", "گسترش اسب با حمله به e5."),
                mv("Nc6", "Defends e5.", "دفاع از پیاده e5."),
                mv("d4", "Immediately challenges Black's center.", "چالش فوری مرکز سیاه برای باز کردن خطوط."),
                mv("exd4", "Virtually forced to avoid falling behind centrally.", "تعویض اجباری برای جلوگیری از برتری مرکزی سفید."),
                mv("Nxd4", "Recaptures actively in the center.", "بازپس‌گیری فعال در مرکز صفحه.")
            ),
            "Open tactical play where White trades a central pawn early for piece activity.",
            "بازی باز و تاکتیکی که سفید برای فعالیت سوارها مرکز را زود باز می‌کند.",
            "Gain space with e5 or Be3/Qd2 and attack kingside.",
            "کسب فضا با پیشروی e5 یا گسترش Be3 و Qd2 و حمله به جناح شاه.",
            "Active piece play with ...Bc5 or ...Nf6 putting pressure on e4.",
            "بازی فعال سوارها با ...Bc5 یا ...Nf6 و فشار بر e4.",
            listOf(
                v("Classical Variation", "واریانت کلاسیک", listOf("e4", "e5", "Nf3", "Nc6", "d4", "exd4", "Nxd4", "Bc5"),
                    "Black immediately pressures d4 with the bishop.", "سیاه بلافاصله با فیل به اسب d4 فشار می‌آورد."),
                v("Schmidt Variation", "واریانت اشمیت", listOf("e4", "e5", "Nf3", "Nc6", "d4", "exd4", "Nxd4", "Nf6"),
                    "Black counterattacks e4 right away.", "سیاه مستقیماً پیاده e4 را هدف می‌گیرد.")
            ),
            "Letting Black play ...Qh4+ or ...Bb4+ without preparation.",
            "اجازه دادن به کیش‌های ...Qh4+ یا ...Bb4+ بدون پوشش مناسب.",
            listOf("tr_scotch_schmidt", "tr_scotch_gambit"), order = 3
        ),
        opening(
            "op_four_knights", "C47", OpeningCategory.OPEN_GAMES, DifficultyLevel.BEGINNER,
            "Four Knights Game", "بازی چهار اسب",
            listOf(
                mv("e4", "Central pawn push.", "کنترل مرکز با پیاده شاه."),
                mv("e5", "Symmetric response.", "پاسخ متقارن."),
                mv("Nf3", "Develops knight.", "گسترش اسب شاه."),
                mv("Nc6", "Develops knight.", "گسترش اسب وزیر."),
                mv("Nc3", "Protects e4 and develops.", "دفاع از e4 و گسترش."),
                mv("Nf6", "Completes the four knights setup.", "تکمیل ساختار چهار اسب.")
            ),
            "Classical, symmetrical development focused on piece harmony and central control.",
            "گسترش کلاسیک و متقارن با تمرکز بر هماهنگی سوارها و کنترل مرکز.",
            "Play Bb5 (Spanish Four Knights) or d4 (Scotch Four Knights) to break symmetry.",
            "بازی Bb5 یا d4 برای شکستن تقارن و ایجاد برتری.",
            "Maintain symmetry safely with ...Bb4 or counter centrally with ...d5.",
            "حفظ تقارن مطمئن با ...Bb4 یا ضدحمله با ...d5.",
            listOf(
                v("Spanish Four Knights", "چهار اسب اسپانیایی", listOf("e4", "e5", "Nf3", "Nc6", "Nc3", "Nf6", "Bb5", "Bb4"),
                    "Solid, strategic tension.", "فشار استراتژیک متعادل."),
                v("Scotch Four Knights", "چهار اسب اسکاتلندی", listOf("e4", "e5", "Nf3", "Nc6", "Nc3", "Nf6", "d4", "exd4", "Nxd4"),
                    "Opens lines early for sharp play.", "باز کردن سریع خطوط برای بازی پویا.")
            ),
            "Blindly copying White's moves too long (e.g., Halloween/pin tactics).",
            "تقلید کورکورانه از حرکات سفید برای مدت طولانی و افتادن در دام آچمز.",
            listOf("tr_four_knights_rubinstein", "tr_halloween_gambit"), order = 4
        ),
        opening(
            "op_kings_gambit", "C30", OpeningCategory.OPEN_GAMES, DifficultyLevel.ADVANCED,
            "King's Gambit", "گامبی شاه",
            listOf(
                mv("e4", "Claims center.", "تسخیر مرکز."),
                mv("e5", "Symmetric center.", "پاسخ متقارن."),
                mv("f4", "Sacrifices a pawn to deflect e5 and open the f-file.", "قربانی پیاده برای انحراف e5 و باز کردن ستون f."),
                mv("exf4", "Accepts the gambit pawn.", "پذیرش پیاده گامبی."),
                mv("Nf3", "Prevents ...Qh4+ and develops toward the center.", "جلوگیری از کیش ...Qh4+ و گسترش اسب.")
            ),
            "Romantic attacking opening aiming for rapid development and a roaring f-file attack.",
            "گشایش تهاجمی و رمانتیک با هدف گسترش سریع و حمله روی ستون باز f.",
            "Build d4, Bc4, O-O and target f7.",
            "ایجاد مرکز با d4، فیل در c4، قلعه و حمله به f7.",
            "Play ...g5 or ...d5 to counter in the center and neutralize White's initiative.",
            "دفاع با ...g5 یا ضدحمله مرکزی با ...d5 برای خنثی کردن ابتکار عمل سفید.",
            listOf(
                v("King's Gambit Accepted", "گامبی شاه پذیرفته‌شده", listOf("e4", "e5", "f4", "exf4", "Nf3", "g5"),
                    "Black defends f4 aggressively with ...g5.", "سیاه پیاده f4 را با ...g5 حفظ می‌کند."),
                v("Falkbeer Countergambit", "ضدگامبی فالکبیر", listOf("e4", "e5", "f4", "d5"),
                    "Black counter-sacrifices in the center.", "ضدحمله فوری سیاه در مرکز با ...d5.")
            ),
            "Forgetting ...Qh4+ after 3.Bc4 instead of 3.Nf3.",
            "غفلت از کیش ...Qh4+ در صورت بازی Bc4 پیش از Nf3.",
            listOf("tr_kings_gambit_qh4", "tr_kieseritzky_trap"), order = 5
        ),
        opening(
            "op_vienna", "C25", OpeningCategory.OPEN_GAMES, DifficultyLevel.INTERMEDIATE,
            "Vienna Game", "بازی وین",
            listOf(
                mv("e4", "Central control.", "کنترل مرکز."),
                mv("e5", "Central symmetry.", "پاسخ در مرکز."),
                mv("Nc3", "Develops a knight before f4, guarding e4.", "گسترش اسب وزیر پیش از f4 و محافظت از e4."),
                mv("Nf6", "Develops and eyes e4.", "گسترش اسب و فشار بر e4."),
                mv("Bc4", "Targets f7 and keeps f4 in reserve.", "هدف‌گیری f7 و نگه داشتن ایده f4.")
            ),
            "Flexible alternative to the King's Gambit that controls d5 and prepares f4 safely.",
            "جایگزین منعطف گامبی شاه با کنترل خانه d5 و آماده‌سازی ایمن f4.",
            "Prepare f4 with solid central control via Bc4 or g3.",
            "آماده‌سازی پیشروی f4 با پشتیبانی کامل مرکز.",
            "Neutralize the center with ...Nc6 or ...Nxe4 (Copycat Fork Trick).",
            "خنثی‌سازی مرکز با ...Nc6 یا ترفند چنگال مرکز ...Nxe4.",
            listOf(
                v("Vienna Gambit", "گامبی وین", listOf("e4", "e5", "Nc3", "Nf6", "f4", "d5"),
                    "Sharp central clash; Black must meet f4 with ...d5!", "نبرد تند مرکزی که پاسخ صحیح آن ...d5 است."),
                v("Max Lange Defense", "دفاع مکس لانگه", listOf("e4", "e5", "Nc3", "Nc6", "Bc4", "Nf6"),
                    "Solid classical development.", "گسترش کلاسیک و مستحکم.")
            ),
            "Accepting the Vienna Gambit with ...exf4 allowing e5.",
            "پذیرش گامبی وین با ...exf4 که به سفید اجازه پیشروی کوبنده e5 می‌دهد.",
            listOf("tr_vienna_copycat", "tr_vienna_gambit_trap"), order = 6
        ),
        opening(
            "op_petroff", "C42", OpeningCategory.OPEN_GAMES, DifficultyLevel.INTERMEDIATE,
            "Petroff Defense (Russian Game)", "دفاع پتروف (بازی روسی)",
            listOf(
                mv("e4", "Central advance.", "پیشروی پیاده شاه."),
                mv("e5", "Matches center.", "مقابله در مرکز."),
                mv("Nf3", "Attacks e5.", "حمله به e5."),
                mv("Nf6", "Counterattacks e4 instead of defending e5.", "ضدحمله به e4 به‌جای دفاع مستقیم از e5."),
                mv("Nxe5", "Captures the pawn.", "زدن پیاده e5."),
                mv("d6", "Drives the knight back before recapturing e4.", "عقب راندن اسب سفید پیش از گرفتن پیاده e4."),
                mv("Nf3", "Retreats safely.", "عقب‌نشینی امن اسب."),
                mv("Nxe4", "Restores material equality.", "بازگرداندن تعادل مهره‌ها.")
            ),
            "Rock-solid counterattacking defense favored by world champions for equality.",
            "دفاعی بسیار مستحکم با ایده ضدحمله که قهرمانان جهان برای تساوی مطمئن به کار می‌برند.",
            "Play d4, Bd3, O-O and fight for slight central initiative.",
            "بازی d4، Bd3 و O-O برای حفظ ابتکار عمل جزئی.",
            "Maintain central symmetry, play ...d5, and trade pieces cleanly.",
            "حفظ استحکام مرکز با ...d5 و تعویض سوارهای فعال.",
            listOf(
                v("Stafford Gambit", "گامبی استافورد", listOf("e4", "e5", "Nf3", "Nf6", "Nxe5", "Nc6"),
                    "Speculative gambit rich in traps.", "گامبی پرریسک اما سرشار از تله‌های تاکتیکی."),
                v("Cochrane Gambit", "گامبی کاکرین", listOf("e4", "e5", "Nf3", "Nf6", "Nxe5", "d6", "Nxf7"),
                    "Wild knight sacrifice on f7.", "قربانی جسورانه اسب روی خانه f7.")
            ),
            "Playing 5...Nxe4 immediately instead of 5...d6 — loses the queen to Qe2!",
            "زدن فوری 5...Nxe4 پیش از 5...d6 که باعث باختن وزیر با حرکت Qe2 می‌شود!",
            listOf("tr_petroff_qe2", "tr_stafford_oh_no"), order = 7
        ),
        opening(
            "op_philidor", "C41", OpeningCategory.OPEN_GAMES, DifficultyLevel.BEGINNER,
            "Philidor Defense", "دفاع فیلیدور",
            listOf(
                mv("e4", "Takes center.", "گرفتن مرکز."),
                mv("e5", "Answers e4.", "پاسخ مرکزی."),
                mv("Nf3", "Develops and attacks e5.", "گسترش و حمله به e5."),
                mv("d6", "Solidly defends e5 but temporarily hems in the f8-bishop.", "دفاع محکم از e5 با کمی محدودیت برای فیل f8."),
                mv("d4", "Claims more central space.", "کسب فضای بیشتر در مرکز."),
                mv("Nf6", "Counterattacks e4.", "ضدحمله روی پیاده e4.")
            ),
            "Sturdy classical defense prioritizing pawn structure over early space.",
            "دفاع کلاسیک و استوار با اولویت ساختار پیاده‌ای منسجم.",
            "Put pressure on d6 and e5 with Bc4, Nc3, and O-O.",
            "فشار بر d6 و e5 با گسترش Bc4 و Nc3 و قلعه.",
            "Achieve solid ...Be7, ...O-O, and ...c6/...Nbd7 setups.",
            "تکمیل گسترش با ...Be7، ...O-O و ساختار ...Nbd7 و ...c6.",
            listOf(
                v("Hanham Variation", "واریانت هانهام", listOf("e4", "e5", "Nf3", "d6", "d4", "Nd7"),
                    "Maintains the e5 stronghold firmly.", "حفظ کامل پایگاه پیاده‌ای e5.")
            ),
            "Allowing Legal's Mate tactics if Black pins Nf3 carelessly.",
            "آچمز کردن بی‌احتیاط اسب f3 و باز کردن راه تله مات لگال.",
            listOf("tr_legal_mate", "tr_philidor_f7"), order = 8
        ),
        opening(
            "op_bishops", "C23", OpeningCategory.OPEN_GAMES, DifficultyLevel.BEGINNER,
            "Bishop's Opening", "گشایش فیل",
            listOf(
                mv("e4", "Controls d5 and f5.", "کنترل مرکز."),
                mv("e5", "Symmetric claim.", "پاسخ متقارن."),
                mv("Bc4", "Develops the bishop directly at f7 before committing the knights.", "گسترش مستقیم فیل به خانه f7 پیش از تعهد اسب‌ها."),
                mv("Nf6", "Develops and attacks e4.", "گسترش اسب و حمله به e4."),
                mv("d3", "Solidly supports e4.", "پشتیبانی محکم از e4.")
            ),
            "Flexible, tricky system avoiding Petroff lines while keeping f4 or c3/d4 open.",
            "سیستمی انعطاف‌پذیر که از خطوط پتروف پرهیز کرده و ایده‌های f4 یا d4 را زنده نگه می‌دارد.",
            "Transpose into Italian/Vienna structures or push f4 later.",
            "انتقال به ساختار ایتالیایی یا وین و یا پیشروی f4 در زمان مناسب.",
            "Play ...c6 and ...d5 cleanly to challenge White's bishop.",
            "بازی ...c6 و ...d5 برای به چالش کشیدن فیل سفید.",
            listOf(
                v("Berlin Defense vs Bishop's", "پاسخ برلین مقابل فیل", listOf("e4", "e5", "Bc4", "Nf6", "d3", "c6", "Nf3", "d5"),
                    "Black strikes the center with ...d5.", "سیاه با ...d5 به مرکز ضربه می‌زند.")
            ),
            "Falling for ...Nxe4 / ...d5 fork tricks or Scholar's Mate illusions.",
            "ساده‌انگاری در برابر تاکتیک چنگال مرکز یا دام‌های مات زودرس.",
            listOf("tr_scholars_mate", "tr_bishops_d5_trick"), order = 9
        ),
        opening(
            "op_evans_gambit", "C51", OpeningCategory.OPEN_GAMES, DifficultyLevel.INTERMEDIATE,
            "Evans Gambit", "گامبی ایوانز",
            listOf(
                mv("e4", "Central claim.", "تسخیر مرکز."),
                mv("e5", "Central reply.", "پاسخ مرکزی."),
                mv("Nf3", "Develops knight.", "گسترش اسب."),
                mv("Nc6", "Defends e5.", "دفاع از e5."),
                mv("Bc4", "Targets f7.", "نشانه رفتن f7."),
                mv("Bc5", "Develops bishop.", "گسترش فیل."),
                mv("b4", "Sacrifices the b-pawn to gain time for c3 and d4.", "قربانی پیاده b برای گرفتن زمان و ایجاد مرکز c3 و d4."),
                mv("Bxb4", "Accepts the pawn.", "پذیرش پیاده قربانی."),
                mv("c3", "Hits the bishop with tempo to build a massive center.", "حمله به فیل همراه با آماده‌سازی d4.")
            ),
            "Dynamic gambit trading a wing pawn for rapid central dominance and open diagonals.",
            "گامبی پویا با قربانی پیاده جناحی برای تسلط سریع بر مرکز و قطرهای باز.",
            "Strike with d4, Qb3, Ba3 and prevent Black from castling.",
            "ضربه سریع با d4 و Qb3 و جلوگیری از قلعه سیاه.",
            "Return the pawn at the right moment with ...d6 or ...Ba5 and castle.",
            "پس دادن به‌موقع پیاده برای تکمیل گسترش و قلعه رفتن.",
            listOf(
                v("Declined Variation", "رد گامبی ایوانز", listOf("e4", "e5", "Nf3", "Nc6", "Bc4", "Bc5", "b4", "Bb6"),
                    "Black declines to avoid rapid central collapse.", "سیاه از پذیرش پیاده خودداری می‌کند.")
            ),
            "Retreating the bishop to c5 or e7 passively and letting White steamroll.",
            "عقب‌نشینی منفعلانه فیل و واگذاری کامل ابتکار عمل به سفید.",
            listOf("tr_evans_ba5_trap", "tr_evans_f7_crush"), order = 10
        ),
        opening(
            "op_two_knights", "C55", OpeningCategory.OPEN_GAMES, DifficultyLevel.INTERMEDIATE,
            "Two Knights Defense", "دفاع دو اسب",
            listOf(
                mv("e4", "Claims center.", "تسخیر مرکز."),
                mv("e5", "Symmetric.", "متقارن."),
                mv("Nf3", "Develops.", "گسترش."),
                mv("Nc6", "Defends e5.", "دفاع از e5."),
                mv("Bc4", "Targets f7.", "فشار بر f7."),
                mv("Nf6", "Counterattacks e4 boldly.", "ضدحمله جسورانه به پیاده e4."),
                mv("Ng5", "Attacks f7 twice.", "حمله دوگانه به خانه f7."),
                mv("d5", "Blocks the c4-f7 diagonal and opens the center.", "بستن قطر فیل و باز کردن مرکز.")
            ),
            "Tactical battleground featuring the Fried Liver Attack and Polerio counterplay.",
            "میدان نبرد تاکتیکی شامل حمله جگر سرخ و ضدحمله‌های پولریو.",
            "Either attack f7 with Ng5 or develop steadily with d3.",
            "حمله به f7 با Ng5 یا بازی آرام‌تر و محکم d3.",
            "Meet Ng5 with ...d5 and after exd5 play ...Na5! (not ...Nxd5?).",
            "پاسخ به Ng5 با ...d5 و پس از exd5 حرکت دقیق ...Na5! (نه ...Nxd5؟).",
            listOf(
                v("Polerio Defense", "دفاع پولریو", listOf("e4", "e5", "Nf3", "Nc6", "Bc4", "Nf6", "Ng5", "d5", "exd5", "Na5"),
                    "Sound main line sacrificing a pawn for great activity.", "خط اصلی و مطمئن با فعالیت عالی سوارها.")
            ),
            "Recapturing 5...Nxd5?? allowing the Fried Liver Attack (6.Nxf7!).",
            "بازپس‌گیری اشتباه 5...Nxd5?? که راه حمله جگر سرخ (6.Nxf7!) را باز می‌کند.",
            listOf("tr_fried_liver", "tr_traxler_counter"), order = 11
        ),
        opening(
            "op_danish", "C21", OpeningCategory.OPEN_GAMES, DifficultyLevel.BEGINNER,
            "Danish Gambit", "گامبی دانمارکی",
            listOf(
                mv("e4", "Claims center.", "کنترل مرکز."),
                mv("e5", "Answers e4.", "پاسخ متقارن."),
                mv("d4", "Center Game.", "بازی مرکز."),
                mv("exd4", "Captures.", "گرفتن پیاده."),
                mv("c3", "Offers a pawn for rapid diagonal development.", "قربانی پیاده برای گسترش سریع فیل‌ها."),
                mv("dxc3", "Takes the second pawn.", "پذیرش پیاده دوم."),
                mv("Bc4", "Even offers b2 for twin monster bishops.", "حتی پیاده b2 را برای دو فیل قدرتمند قربانی می‌کند.")
            ),
            "Ultra-aggressive gambit sacrificing two pawns for blazing bishop diagonals.",
            "گامبی فوق‌تهاجمی با قربانی دو پیاده برای فعال‌سازی برق‌آسای فیل‌ها.",
            "Aim both bishops at f7 and g7 and attack before Black develops.",
            "نشانه رفتن f7 و g7 با دو فیل و حمله پیش از تکمیل گسترش سیاه.",
            "Give back one pawn with ...d5 (Schlechter Defense) to neutralize the attack.",
            "پس دادن یک پیاده با ...d5 برای خنثی کردن فشار سفید.",
            listOf(
                v("Schlechter Defense", "دفاع شلشتر", listOf("e4", "e5", "d4", "exd4", "c3", "dxc3", "Bc4", "cxb2", "Bxb2", "d5"),
                    "Cleanest practical defense for Black.", "تمیزترین و عملی‌ترین دفاع برای سیاه.")
            ),
            "Greedily holding all extra pawns instead of developing with ...d5.",
            "طمع برای نگه داشتن هر دو پیاده به‌جای بازگرداندن یکی با ...d5.",
            listOf("tr_danish_bxf7"), order = 12
        ),

        // --- SEMI-OPEN GAMES (13..22) ---
        opening(
            "op_sicilian", "B20", OpeningCategory.SEMI_OPEN, DifficultyLevel.INTERMEDIATE,
            "Sicilian Defense (Open)", "دفاع سیسیلی (سیستم باز)",
            listOf(
                mv("e4", "Claims the center.", "تسخیر مرکز."),
                mv("c5", "Fights asymmetrically for d4 and avoids symmetry.", "مبارزه نامتقارن برای خانه d4 و ایجاد بازی پیچیده."),
                mv("Nf3", "Prepares d4.", "آماده‌سازی پیشروی d4."),
                mv("d6", "Controls e5 and prepares ...Nf6.", "کنترل خانه e5 و آماده‌سازی ...Nf6."),
                mv("d4", "Opens the center.", "باز کردن مرکز."),
                mv("cxd4", "Trades a flank pawn for a center pawn.", "تعویض پیاده جناحی با پیاده مرکزی سفید."),
                mv("Nxd4", "Centralizes the knight.", "متمرکز کردن اسب در مرکز.")
            ),
            "The sharpest and highest-scoring response to 1.e4, creating imbalanced battles.",
            "تیزترین و پرامتیازترین دفاع در برابر 1.e4 که نبردی نامتقارن و پویا می‌سازد.",
            "Play Nc3, Be3/Bg5, Qd2, O-O-O and launch a kingside pawn storm.",
            "گسترش Nc3 و حمله به جناح شاه یا ایجاد فشار در مرکز.",
            "Use the half-open c-file (...Rc8, ...a6, ...b5) for queenside counterplay.",
            "استفاده از ستون نیمه‌باز c و حمله در جناح وزیر.",
            listOf(
                v("Closed Sicilian", "سیسیلی بسته", listOf("e4", "c5", "Nc3", "Nc6", "g3", "g6", "Bg2"),
                    "Slower positional buildup avoiding Open Sicilian theory.", "رشد آرام‌تر و پوزیشنی با فینچتوی فیل.")
            ),
            "Playing ...e5 prematurely without covering the d5 hole or f7.",
            "پیشروی شتاب‌زده ...e5 و ایجاد حفره دایمی در خانه d5.",
            listOf("tr_sicilian_legals", "tr_sicilian_smith_morra"),
            featured = true, order = 13
        ),
        opening(
            "op_sicilian_najdorf", "B90", OpeningCategory.SEMI_OPEN, DifficultyLevel.ADVANCED,
            "Sicilian Najdorf", "سیسیلی نایدورف",
            listOf(
                mv("e4", "Center control.", "کنترل مرکز."),
                mv("c5", "Asymmetrical fight for d4.", "نبرد نامتقارن روی d4."),
                mv("Nf3", "Develops.", "گسترش."),
                mv("d6", "Guards e5.", "حفظ e5."),
                mv("d4", "Opens center.", "باز کردن مرکز."),
                mv("cxd4", "Captures.", "تعویض."),
                mv("Nxd4", "Recaptures.", "بازپس‌گیری."),
                mv("Nf6", "Attacks e4.", "حمله به e4."),
                mv("Nc3", "Defends e4.", "دفاع از e4."),
                mv("a6", "Prevents Bb5+ and prepares ...b5 or ...e5.", "جلوگیری از نشستن سوارها در b5 و آماده‌سازی ...b5 و ...e5.")
            ),
            "The Cadillac of chess openings: ultra-dynamic, flexible, and rich in counterplay.",
            "محبوب‌ترین و عمیق‌ترین شاخه سیسیلی با انعطاف و ضدحمله‌های فراوان.",
            "Choose between 6.Bg5, 6.Be3 (English Attack), 6.Be2, or 6.Bc4.",
            "انتخاب میان حمله‌های تیز 6.Bg5 یا حمله انگلیسی 6.Be3.",
            "Counterattack on the c-file and center with ...e5 or ...e6.",
            "ضدحمله در ستون c و مرکز با ...e5 یا ...e6.",
            listOf(
                v("English Attack", "حمله انگلیسی", listOf("e4", "c5", "Nf3", "d6", "d4", "cxd4", "Nxd4", "Nf6", "Nc3", "a6", "Be3", "e5"),
                    "White castles queenside and storms g4-h4.", "قلعه بزرگ سفید و حمله پیاده‌ای g4-h4.")
            ),
            "Falling for the Poisoned Pawn traps or Bc4/Bxe6 sacrifices.",
            "غفلت از قربانی‌های فدایی روی e6 یا خطرات پیاده مسموم b2.",
            listOf("tr_najdorf_bxe6", "tr_najdorf_poisoned"), order = 14
        ),
        opening(
            "op_sicilian_dragon", "B70", OpeningCategory.SEMI_OPEN, DifficultyLevel.INTERMEDIATE,
            "Sicilian Dragon", "سیسیلی اژدها",
            listOf(
                mv("e4", "Center push.", "پیشروی مرکز."),
                mv("c5", "Sicilian counter.", "پاسخ سیسیلی."),
                mv("Nf3", "Develops.", "گسترش."),
                mv("d6", "Covers e5.", "کنترل e5."),
                mv("d4", "Opens center.", "باز کردن مرکز."),
                mv("cxd4", "Captures.", "تعویض."),
                mv("Nxd4", "Recaptures.", "بازپس‌گیری."),
                mv("Nf6", "Attacks e4.", "حمله به e4."),
                mv("Nc3", "Defends e4.", "دفاع از e4."),
                mv("g6", "Fianchettoes the dark-squared bishop along the long diagonal.", "آماده‌سازی فینچتوی فیل در g7 برای تسلط بر قطر بزرگ.")
            ),
            "Opposite-side castling fireworks where both sides race to checkmate.",
            "نبرد آتشین قلعه‌های مخالف و مسابقه سرعت برای مات کردن شاه حریف.",
            "Yugoslav Attack: Be3, f3, Qd2, O-O-O, Bh6, and h4-h5.",
            "حمله یوگسلاو با Be3، f3، Qd2، قلعه بزرگ و هجوم پیاده‌های h4-h5.",
            "Exchange sacrifice ...Rxc3! and attack down the c-file.",
            "قربانی کیفیت کلاسیک ...Rxc3 و حمله سریع روی ستون c.",
            listOf(
                v("Yugoslav Attack", "حمله یوگسلاو", listOf("e4", "c5", "Nf3", "d6", "d4", "cxd4", "Nxd4", "Nf6", "Nc3", "g6", "Be3", "Bg7", "f3"),
                    "White's sharpest try against the Dragon.", "تیزترین روش حمله سفید علیه اژدها.")
            ),
            "Allowing h5 and Bh6 to trade off Black's prized g7-bishop easily.",
            "اجازه دادن به تعویض ساده فیل ارزشمند g7 در جریان حمله حریف.",
            listOf("tr_dragon_rxc3", "tr_sicilian_b5_trap"), order = 15
        ),
        opening(
            "op_french", "C00", OpeningCategory.SEMI_OPEN, DifficultyLevel.BEGINNER,
            "French Defense", "دفاع فرانسوی",
            listOf(
                mv("e4", "Claims center.", "تسخیر مرکز."),
                mv("e6", "Prepares to challenge e4 with ...d5 solidly.", "آماده‌سازی برای حمله محکم به مرکز با ...d5."),
                mv("d4", "Builds a broad pawn center.", "ساخت مرکز دوپیاده‌ای."),
                mv("d5", "Strikes e4 immediately.", "ضربه فوری به مرکز سفید.")
            ),
            "Counterattacking structural opening centered around the d4-e5 vs c5-f6 pawn battle.",
            "دفاعی استوار با تمرکز بر شکستن مرکز سفید با حرکات ...c5 و ...f6.",
            "Gain space with e5 (Advance) or develop Nc3/Nd2 and attack the kingside.",
            "کسب فضا با e5 یا گسترش Nc3/Nd2 و حمله به جناح شاه.",
            "Undermine White's d4-e5 chain with ...c5 and ...Nc6/...Qb6.",
            "تخریب زنجیره پیاده‌ای سفید با ...c5 و فشار روی d4.",
            listOf(
                v("Advance Variation", "واریانت پیشروی", listOf("e4", "e6", "d4", "d5", "e5", "c5"),
                    "Fixed center; Black attacks the base at d4.", "مرکز قفل شده و سیاه به پایه زنجیره در d4 می‌کوبد."),
                v("Winawer Variation", "واریانت ویناور", listOf("e4", "e6", "d4", "d5", "Nc3", "Bb4"),
                    "Complex tactical struggle pinning Nc3.", "نبرد پیچیده با آچمز کردن اسب c3.")
            ),
            "Forgetting the d4 pawn in the Advance Variation or falling for Bxh7+.",
            "رها کردن دفاع خانه d4 یا غفلت از قربانی معروف فیل روی h7.",
            listOf("tr_french_greek_gift", "tr_french_milner_barry"), order = 16
        ),
        opening(
            "op_caro_kann", "B10", OpeningCategory.SEMI_OPEN, DifficultyLevel.BEGINNER,
            "Caro-Kann Defense", "دفاع کاروکان",
            listOf(
                mv("e4", "Claims center.", "گرفتن مرکز."),
                mv("c6", "Prepares ...d5 while keeping the c8-bishop's diagonal open.", "آماده‌سازی ...d5 بدون بستن مسیر فیل c8."),
                mv("d4", "Takes full center.", "گسترش مرکز."),
                mv("d5", "Challenges e4 cleanly.", "چالش مستقیم پیاده e4.")
            ),
            "Solid, endgame-friendly defense that avoids locking in Black's light-squared bishop.",
            "دفاعی بسیار منسجم و مطمئن برای آخر بازی که مسیر فیل c8 را باز نگه می‌دارد.",
            "Advance with e5, trade with exd5, or play Nc3 for dynamic space.",
            "پیشروی e5، تعویض یا ادامه Nc3 برای حفظ ابتکار عمل.",
            "Develop ...Bf5 or ...Bg4 before playing ...e6.",
            "خارج کردن فیل c8 به f5 یا g4 پیش از بستن قطر با ...e6.",
            listOf(
                v("Classical Variation", "واریانت کلاسیک", listOf("e4", "c6", "d4", "d5", "Nc3", "dxe4", "Nxe4", "Bf5"),
                    "Clean classical development of the light-squared bishop.", "گسترش کلاسیک فیل سفیدرو."),
                v("Advance Variation", "واریانت پیشروی", listOf("e4", "c6", "d4", "d5", "e5", "Bf5"),
                    "White grabs space; Black targets c5/e6 breaks.", "سفید فضا می‌گیرد و سیاه برای شکستن زنجیره آماده می‌شود.")
            ),
            "Playing 4...Nd7 followed by 5...Ngf6?? allowing the famous Nd6# smothered mate!",
            "بازی اشتباه 4...Nd7 و 5...Ngf6?? که منجر به مات معروف Nd6# می‌شود!",
            listOf("tr_caro_kann_smothered", "tr_caro_kann_tal"), order = 17
        ),
        opening(
            "op_scandinavian", "B01", OpeningCategory.SEMI_OPEN, DifficultyLevel.BEGINNER,
            "Scandinavian Defense", "دفاع اسکاندیناوی",
            listOf(
                mv("e4", "Claims center.", "تسخیر مرکز."),
                mv("d5", "Immediately challenges e4 on move 1.", "به چالش کشیدن فوری e4 در حرکت اول."),
                mv("exd5", "White captures to gain a tempo later.", "تعویض برای گرفتن تمپو روی وزیر یا اسب."),
                mv("Qxd5", "Recaptures actively with the queen.", "بازپس‌گیری با وزیر."),
                mv("Nc3", "Develops while attacking the queen.", "گسترش اسب همراه با حمله به وزیر.")
            ),
            "Direct and practical defense leading to clear, easy-to-learn pawn structures.",
            "دفاعی مستقیم و کاربردی با ساختارهای پیاده‌ای روشن و قابل فهم.",
            "Gain development tempi against Black's queen and control d4/e5.",
            "کسب زمان برای گسترش سوارها با تعقیب وزیر و کنترل مرکز.",
            "Retreat safely to ...Qa5 or ...Qd6 and follow with ...c6, ...Nf6, ...Bf5.",
            "عقب‌نشینی امن وزیر به a5 یا d6 و گسترش منظم ...c6 و ...Bf5.",
            listOf(
                v("Modern 2...Nf6", "مدرن 2...Nf6", listOf("e4", "d5", "exd5", "Nf6", "d4", "Nxd5"),
                    "Avoids exposing the queen early.", "پرهیز از بیرون آوردن زودهنگام وزیر.")
            ),
            "Leaving the queen exposed on d5/e5 or falling for Bb5+ discovered attacks.",
            "بی‌دفاع گذاشتن وزیر در مرکز و افتادن در دام حمله برملا.",
            listOf("tr_scandi_bb5_trap", "tr_tennison_icbm"), order = 18
        ),
        opening(
            "op_pirc", "B07", OpeningCategory.SEMI_OPEN, DifficultyLevel.INTERMEDIATE,
            "Pirc Defense", "دفاع پیرتس",
            listOf(
                mv("e4", "Takes center.", "کنترل مرکز."),
                mv("d6", "Hypermodern setup; prepares ...Nf6 and ...g6.", "شروع هایپرمودرن برای ...Nf6 و ...g6."),
                mv("d4", "Claims the classical pawn center.", "ساخت مرکز کلاسیک."),
                mv("Nf6", "Attacks e4.", "حمله به e4."),
                mv("Nc3", "Defends e4.", "دفاع از e4."),
                mv("g6", "Fianchettoes the bishop to attack White's center from afar.", "فینچتوی فیل برای حمله از دور به مرکز سفید.")
            ),
            "Hypermodern counterattacking system inviting White to overextend centrally.",
            "سیستم هایپرمودرن که سفید را به گسترش مرکز دعوت کرده و سپس به آن ضربه می‌زند.",
            "Play f4 (Austrian Attack) or Be3/Qd2 or Be2 for classical control.",
            "حمله اتریشی با f4 یا گسترش کلاسیک Be3 و Qd2.",
            "Castle kingside and strike the center with ...c5 or ...e5.",
            "قلعه کوچک و ضربه به مرکز سفید با ...c5 یا ...e5.",
            listOf(
                v("Austrian Attack", "حمله اتریشی", listOf("e4", "d6", "d4", "Nf6", "Nc3", "g6", "f4", "Bg7", "Nf3"),
                    "Sharpest aggressive setup for White.", "تهاجمی‌ترین آرایش سفید علیه پیرتس.")
            ),
            "Forgetting ...O-O or allowing early e5/Bh6 attacks on the dark squares.",
            "تأخیر در قلعه و اجازه پیشروی زودهنگام e5 به سفید.",
            listOf("tr_pirc_e5_trap"), order = 19
        ),
        opening(
            "op_modern", "B06", OpeningCategory.SEMI_OPEN, DifficultyLevel.INTERMEDIATE,
            "Modern Defense", "دفاع مدرن",
            listOf(
                mv("e4", "Claims center.", "تسخیر مرکز."),
                mv("g6", "Immediately prepares ...Bg7 without committing Nf6.", "فینچتوی فوری فیل بدون تعهد زودهنگام اسب f6."),
                mv("d4", "Takes center space.", "کنترل مرکز."),
                mv("Bg7", "Pressures d4 and the long diagonal.", "فشار بر d4 و قطر بزرگ.")
            ),
            "Ultra-flexible hypermodern defense aiming to strike White's center at the ideal moment.",
            "دفاع هایپرمودرن بسیار منعطف برای ضربه به مرکز در لحظه مناسب.",
            "Occupy the center solidly with c3/Nf3 or push aggressively with f4.",
            "اشغال استوار مرکز با c3 و Nf3 یا حمله با f4.",
            "Combine ...d6, ...c6, ...a6, and ...b5 or ...e5 counterbreaks.",
            "ترکیب ...d6، ...c6 و ضدحمله‌های جناح وزیر یا ...e5.",
            listOf(
                v("Gurgenidze System", "سیستم گورگنیدزه", listOf("e4", "g6", "d4", "Bg7", "Nc3", "c6", "f4", "d5"),
                    "Black locks or challenges d4 immediately.", "سیاه بلافاصله خانه d4 را به چالش می‌کشد.")
            ),
            "Falling behind in development while White attacks f7.",
            "عقب ماندن در گسترش سوارها و آسیب‌پذیر شدن خانه f7.",
            listOf("tr_modern_f7_tactic"), order = 20
        ),
        opening(
            "op_alekhine", "B02", OpeningCategory.SEMI_OPEN, DifficultyLevel.INTERMEDIATE,
            "Alekhine's Defense", "دفاع آلخین",
            listOf(
                mv("e4", "Claims center.", "کنترل مرکز."),
                mv("Nf6", "Provokes White's pawns forward to become overextended targets.", "تحریک پیاده‌های سفید به پیشروی بیش از حد تا هدف حمله شوند."),
                mv("e5", "Chases the knight.", "تعقیب اسب سیاه."),
                mv("Nd5", "Repositions centrally.", "جابه‌جایی اسب به مرکز."),
                mv("d4", "Gains space.", "کسب فضا در مرکز."),
                mv("d6", "Begins undermining White's advanced pawns.", "شروع تخریب مرکز پیش‌روی سفید.")
            ),
            "Provocative hypermodern defense luring White's pawns forward to attack them later.",
            "دفاع تحریک‌آمیز هایپرمودرن برای پیش کشیدن پیاده‌های حریف و حمله به آن‌ها.",
            "Maintain central space calmly with Nf3 and Be2 rather than overreaching.",
            "حفظ خونسردانه مرکز با Nf3 و Be2 بدون پیشروی شتاب‌زده.",
            "Chip away at e5/d4 with ...d6, ...dxe5, ...c5, and ...Nc6.",
            "حمله مداوم به e5 و d4 با ...d6 و ...c5.",
            listOf(
                v("Four Pawns Attack", "حمله چهار پیاده", listOf("e4", "Nf6", "e5", "Nd5", "d4", "d6", "c4", "Nb6", "f4"),
                    "Maximum aggression by White.", "حداکثر تهاجم پیاده‌ای از سوی سفید.")
            ),
            "Getting the knight trapped on b6/a5 by advancing carelessly.",
            "به دام انداختن اسب خودی در کنار صفحه بر اثر مانورهای نادرست.",
            listOf("tr_alekhine_knight_trap"), order = 21
        ),
        opening(
            "op_nimzowitsch_def", "B00", OpeningCategory.SEMI_OPEN, DifficultyLevel.INTERMEDIATE,
            "Nimzowitsch Defense", "دفاع نیمزوویچ",
            listOf(
                mv("e4", "Central claim.", "تسخیر مرکز."),
                mv("Nc6", "Unusual move inviting White to build a center that Black attacks.", "حرکتی غیرمتعارف برای حمله به مرکز سفید با ...d5 یا ...e5."),
                mv("d4", "Takes space.", "کسب فضای مرکزی."),
                mv("d5", "Directly strikes e4.", "ضربه مستقیم به پیاده e4.")
            ),
            "Offbeat hypermodern defense aiming for quick piece pressure against d4 and e4.",
            "دفاعی نامتعارف با فشار سریع سوارها به خانه‌های مرکزی d4 و e4.",
            "Keep the center intact with e5 or Nc3.",
            "حفظ مرکز با e5 یا Nc3.",
            "Challenge d4 immediately with ...Bg4 and ...e6/...f6.",
            "فشار بر d4 با ...Bg4 و پیاده‌های حمایتی.",
            listOf(
                v("Scandinavian Variation", "واریانت اسکاندیناوی نیمزوویچ", listOf("e4", "Nc6", "d4", "d5", "exd5", "Qxd5"),
                    "Similar to Scandinavian with ...Nc6 already played.", "مشابه دفاع اسکاندیناوی با برتری گسترش اسب.")
            ),
            "Letting White gain massive unchallenged space with d4-d5.",
            "اجازه دادن به پیشروی d5 سفید بدون ضدحمله.",
            listOf("tr_nimzo_def_trap"), order = 22
        ),

        // --- CLOSED GAMES (23..32) ---
        opening(
            "op_queens_gambit", "D06", OpeningCategory.CLOSED_GAMES, DifficultyLevel.BEGINNER,
            "Queen's Gambit", "گامبی وزیر",
            listOf(
                mv("d4", "Claims central space and opens the queen's bishop.", "تسخیر مرکز و باز کردن مسیر فیل c1."),
                mv("d5", "Stakes an equal claim in the center.", "مقابله مستقیم در مرکز."),
                mv("c4", "Offers a wing pawn to deflect Black's d5 central pawn.", "پیشنهاد پیاده جناحی برای منحرف کردن پیاده مرکزی d5.")
            ),
            "Classical strategic cornerstone aiming for central dominance and c-file pressure.",
            "سنگ‌بنای کلاسیک شطرنج با هدف تسلط بر مرکز و فشار روی ستون c.",
            "Press on the c-file, develop Nc3/Nf3, and apply the minority attack.",
            "فشار در ستون c، گسترش سوارها و حمله اقلیت در جناح وزیر.",
            "Hold d5 firmly with ...e6 or ...c6, or accept briefly and strike with ...c5.",
            "نگهداری d5 با ...e6 یا ...c6 یا پس دادن پیاده با ضربه ...c5.",
            listOf(
                v("Queen's Gambit Declined", "گامبی وزیر ردشده", listOf("d4", "d5", "c4", "e6"),
                    "Solid classical defense supporting d5.", "دفاع مستحکم و کلاسیک با ...e6."),
                v("Slav Defense", "دفاع اسلاو", listOf("d4", "d5", "c4", "c6"),
                    "Supports d5 without blocking c8-bishop.", "پشتیبانی از d5 با باز نگه داشتن مسیر فیل c8.")
            ),
            "Trying to cling onto the c4 pawn with ...b5?!",
            "تلاش طمع‌کارانه برای نگه داشتن پیاده c4 با ...b5؟!",
            listOf("tr_elephant_trap", "tr_qga_b5_trap", "tr_lasker_trap"),
            featured = true, order = 23
        ),
        opening(
            "op_qgd", "D30", OpeningCategory.CLOSED_GAMES, DifficultyLevel.BEGINNER,
            "Queen's Gambit Declined", "گامبی وزیر ردشده",
            listOf(
                mv("d4", "Central control.", "کنترل مرکز."),
                mv("d5", "Central reply.", "پاسخ مرکزی."),
                mv("c4", "Challenges d5.", "به چالش کشیدن d5."),
                mv("e6", "Reinforces d5 solidly.", "تقویت محکم پیاده d5."),
                mv("Nc3", "Increases pressure on d5.", "افزایش فشار روی d5."),
                mv("Nf6", "Develops and guards d5.", "گسترش اسب و حفاظت از d5."),
                mv("Bg5", "Pins the f6-knight to pressure d5 indirectly.", "آچمز کردن اسب f6 برای فشار غیرمستقیم به مرکز.")
            ),
            "Rich strategic battle revolving around Black's c8-bishop and central pawn breaks.",
            "نبرد استراتژیک غنی پیرامون آزادسازی فیل c8 و شکست‌های مرکزی.",
            "Play cxd5, e3, Bd3, Nf3 and either minority attack (b4-b5) or e4 break.",
            "حمله اقلیت با b4-b5 یا شکست مرکزی e4.",
            "Break free with ...c5 or ...e5 after ...Be7 and ...O-O.",
            "آزادی بازی با پیشروی ...c5 یا ...e5 پس از قلعه.",
            listOf(
                v("Orthodox Defense", "دفاع ارتدوکس", listOf("d4", "d5", "c4", "e6", "Nc3", "Nf6", "Bg5", "Be7", "e3", "O-O"),
                    "The timeless classical main line.", "خط کلاسیک و جاودانه."),
                v("Cambridge Springs", "کمبریج اسپرینگز", listOf("d4", "d5", "c4", "e6", "Nc3", "Nf6", "Bg5", "Nbd7", "e3", "c6", "Nf3", "Qa5"),
                    "Tactical counter-pin on c3 and a5.", "ضدحمله تاکتیکی با وزیر در خانه a5.")
            ),
            "Walking into the Elephant Trap by taking twice on d5 carelessly.",
            "افتادن در تله فیل با گرفتن بی‌احتیاط پیاده d5.",
            listOf("tr_elephant_trap", "tr_cambridge_springs_trap"), order = 24
        ),
        opening(
            "op_qga", "D20", OpeningCategory.CLOSED_GAMES, DifficultyLevel.INTERMEDIATE,
            "Queen's Gambit Accepted", "گامبی وزیر پذیرفته‌شده",
            listOf(
                mv("d4", "Central push.", "پیشروی مرکز."),
                mv("d5", "Symmetric.", "متقارن."),
                mv("c4", "Attacks d5.", "حمله به d5."),
                mv("dxc4", "Surrenders the center temporarily to gain active piece play.", "رها کردن موقت مرکز برای فعال کردن سوارها."),
                mv("Nf3", "Prevents ...e5 and develops.", "جلوگیری از ...e5 و گسترش."),
                mv("Nf6", "Develops smoothly.", "گسترش روان."),
                mv("e3", "Prepares Bxc4.", "آماده‌سازی بازپس‌گیری با Bxc4.")
            ),
            "Dynamic open-piece defense where Black accepts c4 to strike back with ...c5 and ...a6.",
            "دفاعی پویا که سیاه پیاده را گرفته و با ...c5 و ...a6 ضدحمله می‌کند.",
            "Control the center with e4 and play against isolated d-pawn structures.",
            "کنترل مرکز با e4 و فشار بر پیاده منفرد احتمالی.",
            "Play ...e6, ...c5, ...a6 and ...b5 for rapid piece activity.",
            "بازی ...e6، ...c5 و ...a6 برای آزادی کامل سوارها.",
            listOf(
                v("Central e4 Line", "شاخه مرکزی e4", listOf("d4", "d5", "c4", "dxc4", "e4"),
                    "White grabs the full center immediately.", "سفید بلافاصله مرکز کامل را تصاحب می‌کند.")
            ),
            "Trying to defend c4 with ...b5 after e3, losing a rook on a8!",
            "تلاش برای حفظ پیاده c4 با ...b5 پس از e3 که به از دست رفتن رخ a8 می‌انجامد!",
            listOf("tr_qga_b5_trap"), order = 25
        ),
        opening(
            "op_slav", "D10", OpeningCategory.CLOSED_GAMES, DifficultyLevel.INTERMEDIATE,
            "Slav Defense", "دفاع اسلاو",
            listOf(
                mv("d4", "Claims center.", "کنترل مرکز."),
                mv("d5", "Matches center.", "مقابله در مرکز."),
                mv("c4", "Attacks d5.", "فشار بر d5."),
                mv("c6", "Supports d5 while keeping the light-squared bishop free.", "حمایت از d5 همراه با آزاد نگه داشتن فیل c8."),
                mv("Nf3", "Develops.", "گسترش."),
                mv("Nf6", "Develops.", "گسترش."),
                mv("Nc3", "Increases central pressure.", "افزایش فشار مرکزی.")
            ),
            "Resilient defense combining solid d5 control with free development of the c8-bishop.",
            "دفاعی مستحکم که هم از d5 دفاع می‌کند و هم فیل c8 را آزاد می‌گذارد.",
            "Play e3, Qc2, or cxd5 followed by Bf4.",
            "بازی e3 و Qc2 یا تعویض cxd5 و گسترش Bf4.",
            "Take on c4 and develop ...Bf5 before playing ...e6.",
            "گرفتن پیاده در c4 و بیرون آوردن فیل به f5 پیش از ...e6.",
            listOf(
                v("Main Line 4...dxc4", "خط اصلی 4...dxc4", listOf("d4", "d5", "c4", "c6", "Nf3", "Nf6", "Nc3", "dxc4", "a4", "Bf5"),
                    "Classical Slav fighting for e4.", "اسلاو کلاسیک با نبرد بر سر خانه e4.")
            ),
            "Playing ...Bf5 before ...dxc4 without watching Qb3 attacking b7 and d5.",
            "آوردن فیل به f5 پیش از تعویض و آسیب‌پذیری پیاده b7 در برابر Qb3.",
            listOf("tr_slav_qb3_trap"), order = 26
        ),
        opening(
            "op_semi_slav", "D43", OpeningCategory.CLOSED_GAMES, DifficultyLevel.ADVANCED,
            "Semi-Slav Defense", "دفاع نیمه‌اسلاو",
            listOf(
                mv("d4", "Center.", "مرکز."),
                mv("d5", "Center.", "مرکز."),
                mv("c4", "Queen's Gambit.", "گامبی وزیر."),
                mv("c6", "Slav structure.", "ساختار اسلاو."),
                mv("Nf3", "Develops.", "گسترش."),
                mv("Nf6", "Develops.", "گسترش."),
                mv("Nc3", "Pressures d5.", "فشار بر d5."),
                mv("e6", "Forms the rock-solid Semi-Slav triangle.", "تکمیل مثلث بسیار مستحکم نیمه‌اسلاو.")
            ),
            "Tactical powerhouse leading to the sharp Meran and Botvinnik battles.",
            "دفاعی پرقدرت و تاکتیکی که به شاخه‌های تیز مران و بوتوینیک می‌انجامد.",
            "Choose between sharp 5.Bg5 (Botvinnik/Moscow) or 5.e3 (Meran).",
            "انتخاب میان 5.Bg5 بسیار تیز یا 5.e3 پوزیشنی.",
            "Take on c4 and expand with ...b5 and ...Bb7 (Meran counterplay).",
            "گرفتن پیاده c4 و پیشروی ...b5 و ...Bb7 برای ضدحمله.",
            listOf(
                v("Meran Variation", "واریانت مران", listOf("d4", "d5", "c4", "c6", "Nf3", "Nf6", "Nc3", "e6", "e3", "Nbd7", "Bd3", "dxc4", "Bxc4", "b5"),
                    "Black grabs queenside space with tempo.", "سیاه با تمپو در جناح وزیر فضا می‌گیرد.")
            ),
            "Neglecting the c8-bishop or miscalculating the Botvinnik complications.",
            "محبوس ماندن فیل c8 یا محاسبه نادرست پیچیدگی‌های بوتوینیک.",
            listOf("tr_semislav_marshall"), order = 27
        ),
        opening(
            "op_tarrasch", "D32", OpeningCategory.CLOSED_GAMES, DifficultyLevel.INTERMEDIATE,
            "Tarrasch Defense", "دفاع تاراش",
            listOf(
                mv("d4", "Center.", "مرکز."),
                mv("d5", "Center.", "مرکز."),
                mv("c4", "Pressures d5.", "فشار بر d5."),
                mv("e6", "Supports d5.", "پشتیبانی d5."),
                mv("Nc3", "Develops.", "گسترش."),
                mv("c5", "Immediately challenges White's center for active piece play.", "چالش فوری مرکز سفید برای آزادی سوارها.")
            ),
            "Active defense accepting an isolated queen's pawn in exchange for open piece lines.",
            "دفاعی فعال که سیاه در ازای پذیرش پیاده منفرد، آزادی کامل سوارها را به دست می‌آورد.",
            "Blockade d5 with Nf3, g3, Bg2 and target the isolated d5 pawn.",
            "محاصره خانه d5 با g3 و Bg2 و فشار بر پیاده منفرد.",
            "Keep pieces dynamic with ...Nc6, ...Nf6, and ...cxd4 breaks.",
            "فعال نگه داشتن سوارها و جلوگیری از بلوکه شدن d5.",
            listOf(
                v("Rubinstein System", "سیستم روبینشتاین", listOf("d4", "d5", "c4", "e6", "Nc3", "c5", "cxd5", "exd5", "Nf3", "Nc6", "g3"),
                    "White targets the isolated d5 pawn with Bg2.", "سفید با فینچتوی فیل به پیاده d5 فشار می‌آورد.")
            ),
            "Playing ...cxd4 prematurely before developing and losing the d5 pawn.",
            "تعویض زودهنگام پیاده‌ها پیش از گسترش کافی.",
            listOf("tr_tarrasch_von_hennig"), order = 28
        ),
        opening(
            "op_chigorin", "D07", OpeningCategory.CLOSED_GAMES, DifficultyLevel.INTERMEDIATE,
            "Chigorin Defense", "دفاع چیگورین",
            listOf(
                mv("d4", "Center.", "مرکز."),
                mv("d5", "Center.", "مرکز."),
                mv("c4", "Queen's Gambit.", "گامبی وزیر."),
                mv("Nc6", "Develops actively, pressuring d4 and preparing ...e5 or ...Bg4.", "گسترش فعال اسب برای فشار بر d4 و آماده‌سازی ...e5.")
            ),
            "Unorthodox, piece-active defense prioritizing quick development over pawn symmetry.",
            "دفاعی غیرمتعارف با اولویت فعالیت سریع سوارها بر ساختار پیاده‌ای.",
            "Play Nc3, Nf3, cxd5 and challenge Black's lack of a c-pawn break.",
            "بازی Nc3 و Nf3 و استفاده از ضعف جناح وزیر سیاه.",
            "Use pins on Nf3 with ...Bg4 and attack d4 dynamically.",
            "استفاده از آچمز ...Bg4 و فشار مستقیم بر d4.",
            listOf(
                v("Main Line 3.Nc3", "خط اصلی 3.Nc3", listOf("d4", "d5", "c4", "Nc6", "Nc3", "Nf6", "Bg5"),
                    "Sharp central tension.", "تنش تاکتیکی در مرکز.")
            ),
            "Losing control of the dark squares after ...e5 without preparation.",
            "از دست دادن کنترل خانه‌های سیاه بر اثر پیشروی نسنجیده.",
            listOf("tr_chigorin_trap"), order = 29
        ),
        opening(
            "op_albin", "D08", OpeningCategory.CLOSED_GAMES, DifficultyLevel.INTERMEDIATE,
            "Albin Countergambit", "ضدگامبی آلبین",
            listOf(
                mv("d4", "Center.", "مرکز."),
                mv("d5", "Center.", "مرکز."),
                mv("c4", "Queen's Gambit.", "گامبی وزیر."),
                mv("e5", "Sharp countergambit aiming to plant a wedge on d4.", "ضدگامبی تیز برای ایجاد پیاده مزاحم در d4."),
                mv("dxe5", "Accepts the pawn.", "پذیرش پیاده."),
                mv("d4", "Cramps White's queenside and sets tactical traps.", "محدود کردن جناح وزیر سفید و ایجاد تله‌های تاکتیکی.")
            ),
            "Fearless countergambit famous for the Lasker Trap.",
            "ضدگامبی جسورانه که تله تاریخی لاسکر از دل آن بیرون آمده است.",
            "Play Nf3, g3, Bg2 and undermine the d4 pawn safely.",
            "بازی Nf3، g3 و Bg2 برای تضعیف پیاده d4.",
            "Attack e5 and White's king with ...Nc6, ...Bg4, ...Qe7, and ...O-O-O.",
            "حمله به e5 و شاه سفید با ...Nc6، ...Bg4 و قلعه بزرگ.",
            listOf(
                v("Lasker Trap Line", "شاخه تله لاسکر", listOf("d4", "d5", "c4", "e5", "dxe5", "d4", "e3", "Bb4+"),
                    "Tests White immediately on the a5-e1 diagonal.", "آزمون فوری سفید روی قطر a5-e1.")
            ),
            "Playing 4.e3? allowing 4...Bb4+ 5.Bd2 dxe3! (Lasker Trap).",
            "بازی 4.e3؟ که راه تله معروف لاسکر با 4...Bb4+ و 5...dxe3! را باز می‌کند.",
            listOf("tr_lasker_trap"), order = 30
        ),
        opening(
            "op_colle", "D05", OpeningCategory.CLOSED_GAMES, DifficultyLevel.BEGINNER,
            "Colle System", "سیستم کول",
            listOf(
                mv("d4", "Center.", "مرکز."),
                mv("d5", "Center.", "مرکز."),
                mv("Nf3", "Controls e5.", "کنترل e5."),
                mv("Nf6", "Develops.", "گسترش."),
                mv("e3", "Solidly supports d4 and opens the f1-bishop.", "حمایت از d4 و باز کردن فیل سفیدرو."),
                mv("e6", "Solid reply.", "پاسخ مستحکم."),
                mv("Bd3", "Aims at h7.", "نشانه رفتن h7."),
                mv("c5", "Challenges d4.", "چالش پیاده d4."),
                mv("c3", "Builds a fortress supporting d4.", "ایجاد دژ پیاده‌ای برای پشتیبانی d4.")
            ),
            "Easy-to-learn attacking system preparing the e4 central break and kingside attack.",
            "سیستمی ساده و کارآمد با هدف آماده‌سازی پیشروی e4 و حمله به جناح شاه.",
            "Play Nbd2, O-O, Re1 and push e4 to open lines toward Black's king.",
            "بازی Nbd2، قلعه، Re1 و پیشروی e4 برای حمله.",
            "Develop ...Nc6, ...Bd6, ...O-O and meet e4 squarely.",
            "گسترش ...Nc6 و ...Bd6 و مقابله متعادل در مرکز.",
            listOf(
                v("Colle-Zukertort", "کول-زوکرتورت", listOf("d4", "d5", "Nf3", "Nf6", "e3", "e6", "Bd3", "c5", "b3"),
                    "Fianchettoes the c1-bishop to b2.", "فینچتوی فیل c1 در b2.")
            ),
            "Pushing e4 before castling or supporting d4.",
            "پیشروی شتاب‌زده e4 پیش از قلعه و پشتیبانی کافی.",
            listOf("tr_colle_h7_sac"), order = 31
        ),
        opening(
            "op_london", "D02", OpeningCategory.CLOSED_GAMES, DifficultyLevel.BEGINNER,
            "London System", "سیستم لندن",
            listOf(
                mv("d4", "Claims center.", "کنترل مرکز."),
                mv("d5", "Central reply.", "پاسخ مرکزی."),
                mv("Bf4", "Develops the dark-squared bishop outside the pawn chain.", "گسترش فیل سیاه‌رو بیرون از زنجیره پیاده‌ای."),
                mv("Nf6", "Develops.", "گسترش."),
                mv("e3", "Builds a rock-solid pawn pyramid.", "ایجاد هرم پیاده‌ای بسیار مستحکم."),
                mv("c5", "Challenges d4.", "به چالش کشیدن d4."),
                mv("c3", "Reinforces d4 symmetrically.", "تقویت پیاده d4.")
            ),
            "Ultra-reliable, low-theory system for White based on solid structure and e5 control.",
            "سیستمی بسیار مطمئن با تئوری کم، ساختار مستحکم و کنترل خانه e5.",
            "Plant a knight on e5, support with f4/Nd2, and attack the kingside.",
            "کاشتن اسب در e5 و حمله به جناح شاه.",
            "Challenge the f4-bishop early with ...Qb6, ...Bd6, and ...c5.",
            "به چالش کشیدن فیل f4 با ...Qb6 و ...Bd6.",
            listOf(
                v("Jobava London", "لندن جوباوا", listOf("d4", "d5", "Nc3", "Nf6", "Bf4"),
                    "Aggressive twist aiming for Nb5 and e4.", "نسخه تهاجمی‌تر با ایده Nb5 و e4.")
            ),
            "Ignoring ...Qb6 attacking b2 once Bf4 leaves the queenside.",
            "غفلت از حمله ...Qb6 به پیاده بی‌دفاع b2.",
            listOf("tr_london_qb6_trap", "tr_london_greek_gift"),
            featured = true, order = 32
        )
    )
}
