package com.example.data.seed

import com.example.chess.engine.ChessGame
import com.example.data.model.DifficultyLevel
import com.example.data.model.QuizQuestionEntity
import com.example.data.model.QuizType

object QuizzesCatalog {

    private fun fenAfter(moves: List<String>): String {
        val game = ChessGame()
        for (san in moves) {
            game.makeSanMove(san)
                ?: throw IllegalArgumentException("Quiz seed illegal move '$san' in $moves")
        }
        return game.exportFen()
    }

    private fun boardQuiz(
        id: String,
        type: QuizType,
        diff: DifficultyLevel,
        movesBefore: List<String>,
        expectedSan: String,
        qEn: String,
        qFa: String,
        expEn: String,
        expFa: String,
        relatedId: String? = null,
        order: Int
    ): QuizQuestionEntity = QuizQuestionEntity(
        id = id,
        quizType = type.name,
        difficulty = diff.name,
        fen = fenAfter(movesBefore),
        questionEn = qEn,
        questionFa = qFa,
        expectedMoveSan = expectedSan,
        optionsEnPipe = null,
        optionsFaPipe = null,
        correctOptionIndex = null,
        explanationEn = expEn,
        explanationFa = expFa,
        relatedId = relatedId,
        sortOrder = order
    )

    private fun mcq(
        id: String,
        type: QuizType,
        diff: DifficultyLevel,
        movesBefore: List<String>,
        qEn: String,
        qFa: String,
        optionsEn: List<String>,
        optionsFa: List<String>,
        correctIdx: Int,
        expEn: String,
        expFa: String,
        relatedId: String? = null,
        order: Int
    ): QuizQuestionEntity = QuizQuestionEntity(
        id = id,
        quizType = type.name,
        difficulty = diff.name,
        fen = fenAfter(movesBefore),
        questionEn = qEn,
        questionFa = qFa,
        expectedMoveSan = null,
        optionsEnPipe = optionsEn.joinToString("|"),
        optionsFaPipe = optionsFa.joinToString("|"),
        correctOptionIndex = correctIdx,
        explanationEn = expEn,
        explanationFa = expFa,
        relatedId = relatedId,
        sortOrder = order
    )

    fun buildList(): List<QuizQuestionEntity> = listOf(
        boardQuiz(
            "qz_legal_1", QuizType.BEST_MOVE, DifficultyLevel.BEGINNER,
            listOf("e4", "e5", "Nf3", "d6", "Bc4", "Bg4", "Nc3", "g6"),
            "Nxe5",
            "Black just played 4...g6? Find White's winning tactical sacrifice!",
            "سیاه به تازگی ۴...g6؟ بازی کرده است. قربانی برنده سفید را پیدا کنید!",
            "5.Nxe5! sacrifices the queen to unleash Bxf7+ and Nd5# (Légal's Mate).",
            "حرکت ۵.Nxe5! وزیر را قربانی کرده و راه مات زیبای Bxf7+ و Nd5# را می‌گشاید.",
            "tr_legal_mate", 1
        ),
        boardQuiz(
            "qz_caro_smother", QuizType.BEST_MOVE, DifficultyLevel.BEGINNER,
            listOf("e4", "c6", "d4", "d5", "Nc3", "dxe4", "Nxe4", "Nd7", "Qe2", "Ngf6"),
            "Nd6#",
            "Black blundered with 5...Ngf6?? Find White's checkmate in 1 move!",
            "سیاه اشتباه ۵...Ngf6?? را انجام داد. مات در یک حرکت را بیابید!",
            "6.Nd6# is a smothered checkmate because the e7-pawn is pinned by Qe2!",
            "حرکت ۶.Nd6# یک مات خفه است، چون پیاده e7 مقابل وزیر e2 آچمز است!",
            "tr_caro_kann_smothered", 2
        ),
        boardQuiz(
            "qz_elephant_1", QuizType.BEST_MOVE, DifficultyLevel.BEGINNER,
            listOf("d4", "d5", "c4", "e6", "Nc3", "Nf6", "Bg5", "Nbd7", "cxd5", "exd5", "Nxd5"),
            "Nxd5",
            "White fell into the Elephant Trap with 6.Nxd5? How does Black win a piece?",
            "سفید با ۶.Nxd5؟ وارد تله فیل شد. سیاه چگونه یک سوار جلو می‌افتد؟",
            "6...Nxd5! After 7.Bxd8 Bb4+, Black wins the queen back and stays up a full knight.",
            "۶...Nxd5! پس از زدن وزیر، کیش ۷...Bb4+ وزیر را پس گرفته و یک اسب اضافه می‌ماند.",
            "tr_elephant_trap", 3
        ),
        boardQuiz(
            "qz_fried_liver_def", QuizType.DEFEND_TRAP, DifficultyLevel.INTERMEDIATE,
            listOf("e4", "e5", "Nf3", "Nc6", "Bc4", "Nf6", "Ng5", "d5", "exd5"),
            "Na5",
            "Avoid the Fried Liver Attack! Do NOT play 5...Nxd5? — find Black's sound defense.",
            "از حمله جگر سرخ دوری کنید! ۵...Nxd5؟ نزنید — دفاع صحیح سیاه را بازی کنید.",
            "5...Na5! attacks White's c4-bishop with tempo and avoids Nxf7 tricks.",
            "۵...Na5! با تمپو به فیل c4 حمله کرده و از قربانی Nxf7 جلوگیری می‌کند.",
            "tr_fried_liver", 4
        ),
        boardQuiz(
            "qz_milner_barry", QuizType.BEST_MOVE, DifficultyLevel.BEGINNER,
            listOf("e4", "e6", "d4", "d5", "e5", "c5", "c3", "Nc6", "Nf3", "Qb6", "Bd3", "cxd4", "cxd4", "Nxd4", "Nxd4", "Qxd4"),
            "Bb5+",
            "Black greedily captured 8...Qxd4?? Find the move that wins the Black queen!",
            "سیاه با طمع ۸...Qxd4?? زد. حرکتی را بیابید که وزیر سیاه را شکار می‌کند!",
            "9.Bb5+! delivers check and uncovers the d1-queen's attack on Black's queen on d4.",
            "۹.Bb5+! کیش داده و حمله وزیر d1 به وزیر بی‌دفاع سیاه در d4 را برملا می‌کند.",
            "tr_french_milner_barry", 5
        ),
        boardQuiz(
            "qz_budapest_mate", QuizType.BEST_MOVE, DifficultyLevel.INTERMEDIATE,
            listOf("d4", "Nf6", "c4", "e5", "dxe5", "Ng4", "Bf4", "Nc6", "Nf3", "Bb4+", "Nbd2", "Qe7", "a3", "Ngxe5", "axb4"),
            "Nd3#",
            "White took the bishop on b4. Deliver the famous Kieninger Trap checkmate!",
            "سفید فیل b4 را زد. مات خفه معروف کینینگر را اجرا کنید!",
            "8...Nd3# is checkmate because the e2-pawn is pinned by the e7-queen!",
            "حرکت ۸...Nd3# مات است؛ زیرا پیاده e2 مقابل وزیر e7 آچمز است!",
            "tr_budapest_kieninger", 6
        ),
        boardQuiz(
            "qz_lasker_under", QuizType.BEST_MOVE, DifficultyLevel.ADVANCED,
            listOf("d4", "d5", "c4", "e5", "dxe5", "d4", "e3", "Bb4+", "Bd2", "dxe3", "Bxb4", "exf2+", "Ke2"),
            "fxg1=N+",
            "Finish the Lasker Trap with the famous underpromotion!",
            "تله لاسکر را با ترفیع معروف و هوشمندانه پیاده به پایان برسانید!",
            "7...fxg1=N+! promotes to a knight with check, avoiding queen trades and winning decisively.",
            "۷...fxg1=N+! با کیش اسب جلوی تعویض وزیرها را گرفته و برتری قطعی می‌سازد.",
            "tr_lasker_trap", 7
        ),
        boardQuiz(
            "qz_siberian_mate", QuizType.BEST_MOVE, DifficultyLevel.INTERMEDIATE,
            listOf("e4", "c5", "d4", "cxd4", "c3", "dxc3", "Nxc3", "Nc6", "Nf3", "e6", "Bc4", "Qc7", "O-O", "Nf6", "Qe2", "Ng4", "h3"),
            "Nd4",
            "White played 9.h3?? Find Black's crushing tactical blow in the Siberian Trap!",
            "سفید ۹.h3?? بازی کرد. ضربه کوبنده سیاه در تله سیبری را پیدا کنید!",
            "9...Nd4! deflects the f3-knight and threatens both Nxf3+ and ...Qh2#.",
            "۹...Nd4! اسب f3 را از دفاع خانه h2 منحرف کرده و مات وزیر را تهدید می‌کند.",
            "tr_sicilian_legals", 8
        ),
        boardQuiz(
            "qz_open_italian", QuizType.OPENING_COMPLETION, DifficultyLevel.BEGINNER,
            listOf("e4", "e5", "Nf3", "Nc6"),
            "Bc4",
            "Complete the Italian Game opening by developing the bishop toward f7.",
            "گشایش بازی ایتالیایی را با گسترش فیل به سمت خانه f7 کامل کنید.",
            "3.Bc4 defines the Italian Game, targeting the weak f7 square immediately.",
            "۳.Bc4 حرکت مشخصه بازی ایتالیایی است و مستقیماً خانه f7 را نشانه می‌رود.",
            "op_italian", 9
        ),
        boardQuiz(
            "qz_open_ruy", QuizType.OPENING_COMPLETION, DifficultyLevel.BEGINNER,
            listOf("e4", "e5", "Nf3", "Nc6"),
            "Bb5",
            "Play the defining move of the Ruy Lopez (Spanish Opening).",
            "حرکت مشخصه گشایش روی لوپز (اسپانیایی) را انجام دهید.",
            "3.Bb5 enters the Ruy Lopez, pressuring the defender of e5.",
            "۳.Bb5 وارد روی لوپز شده و بر مدافع پیاده e5 فشار می‌آورد.",
            "op_ruy_lopez", 10
        ),
        boardQuiz(
            "qz_open_qgd", QuizType.OPENING_COMPLETION, DifficultyLevel.BEGINNER,
            listOf("d4", "d5"),
            "c4",
            "Challenge Black's d5 pawn with the Queen's Gambit!",
            "با گامبی وزیر پیاده d5 سیاه را به چالش بکشید!",
            "2.c4 initiates the Queen's Gambit, fighting for central dominance.",
            "۲.c4 گامبی وزیر را آغاز کرده و برای تسلط بر مرکز می‌جنگد.",
            "op_queens_gambit", 11
        ),
        boardQuiz(
            "qz_def_petroff", QuizType.DEFEND_TRAP, DifficultyLevel.BEGINNER,
            listOf("e4", "e5", "Nf3", "Nf6", "Nxe5"),
            "d6",
            "Avoid 3...Nxe4? (which loses to 4.Qe2!). What is Black's accurate 3rd move?",
            "از ۳...Nxe4؟ (که با ۴.Qe2 می‌بازد) پرهیز کنید. حرکت دقیق سیاه چیست؟",
            "3...d6! kicks the white knight away first, so Black can safely recapture e4 next move.",
            "۳...d6! ابتدا اسب سفید را عقب می‌راند تا سیاه با خیال راحت پیاده e4 را پس بگیرد.",
            "tr_petroff_qe2", 12
        ),
        boardQuiz(
            "qz_def_scholar", QuizType.DEFEND_TRAP, DifficultyLevel.BEGINNER,
            listOf("e4", "e5", "Bc4", "Nc6", "Qh5"),
            "g6",
            "White threatens Qxf7#. Defend f7 and attack White's queen at the same time!",
            "سفید تهدید مات Qxf7# دارد. هم‌زمان از f7 دفاع کنید و به وزیر حمله کنید!",
            "3...g6! blocks the queen's attack on f7 and forces the white queen to retreat.",
            "۳...g6! مسیر وزیر به f7 را بسته و وزیر سفید را وادار به عقب‌نشینی می‌کند.",
            "tr_scholars_mate", 13
        ),
        boardQuiz(
            "qz_def_froms", QuizType.DEFEND_TRAP, DifficultyLevel.BEGINNER,
            listOf("f4", "e5", "fxe5", "d6", "exd6", "Bxd6"),
            "Nf3",
            "Prevent Black's ...Qh4+ mate pattern in From's Gambit!",
            "از الگوی مات ...Qh4+ در گامبی فروم جلوگیری کنید!",
            "4.Nf3! guards the critical h4 square and develops toward the center.",
            "۴.Nf3! از خانه حیاتی h4 محافظت کرده و اسب را به مرکز گسترش می‌دهد.",
            "tr_froms_gambit_mate", 14
        ),
        mcq(
            "qz_mcq_tactic_1", QuizType.TACTICAL_IDEA, DifficultyLevel.BEGINNER,
            listOf("e4", "e5", "Nf3", "d6", "Bc4", "Bg4", "Nc3", "g6", "Nxe5", "Bxd1", "Bxf7+", "Ke7", "Nd5#"),
            "What primary tactical theme makes Légal's Mate work?",
            "ایده تاکتیکی اصلی که مات لگال را ممکن می‌سازد چیست؟",
            listOf(
                "Queen sacrifice to remove the defender of f7 and unmask Nd5#",
                "Pawn promotion on the 8th rank",
                "Back-rank rook mate",
                "En passant capture"
            ),
            listOf(
                "قربانی وزیر برای حذف مدافع و اجرای حمله هماهنگ به f7 و d5",
                "ترفیع پیاده در عرض هشتم",
                "مات عرض آخر با رخ",
                "زدن پیاده با آن‌پاسان"
            ),
            0,
            "Légal's Mate sacrifices the queen on d1 because the c4-bishop and knights weave a forced mate on f7 and d5.",
            "مات لگال وزیر را قربانی می‌کند تا فیل c4 و دو اسب یک مات اجباری در خانه‌های f7 و d5 بسازند.",
            "tr_legal_mate", 15
        ),
        mcq(
            "qz_mcq_mistake_1", QuizType.OPPONENT_MISTAKE, DifficultyLevel.BEGINNER,
            listOf("e4", "e5", "Nf3", "Nc6", "Bc4", "Nd4"),
            "Why is 4.Nxe5? a mistake against 3...Nd4 in the Blackburne Shilling Gambit?",
            "چرا حرکت ۴.Nxe5؟ در برابر ۳...Nd4 (گامبی بلک‌برن) اشتباه است؟",
            listOf(
                "Black plays 4...Qg5 attacking both e5 and g2, leading to ...Qxe4+ tactics",
                "It allows Black to castle immediately",
                "White loses a rook on a1 right away",
                "The move is illegal"
            ),
            listOf(
                "سیاه ۴...Qg5 بازی کرده و هم‌زمان به e5 و g2 حمله می‌کند",
                "به سیاه اجازه قلعه فوری می‌دهد",
                "سفید بلافاصله رخ a1 را از دست می‌دهد",
                "این حرکت غیرقانونی است"
            ),
            0,
            "4...Qg5! double-attacks the e5 knight and g2 pawn; grabbing f7 leads to ...Qxg2 and ...Nf3#!",
            "وزیر در g5 هم اسب e5 و هم پیاده g2 را می‌زند و اگر سفید f7 را بگیرد با ...Qxg2 و ...Nf3# مات می‌شود.",
            "tr_blackburne_shilling", 16
        ),
        mcq(
            "qz_mcq_noah", QuizType.OPPONENT_MISTAKE, DifficultyLevel.INTERMEDIATE,
            listOf("e4", "e5", "Nf3", "Nc6", "Bb5", "a6", "Ba4", "d6", "d4", "b5", "Bb3", "Nxd4", "Nxd4", "exd4", "Qxd4"),
            "What happens after White blunders 8.Qxd4? in the Noah's Ark Trap?",
            "پس از اشتباه ۸.Qxd4؟ سفید در تله کشتی نوح چه اتفاقی می‌افتد؟",
            listOf(
                "8...c5 forces the queen away, then ...c4 traps the b3-bishop",
                "Black loses the rook on a8",
                "White delivers immediate checkmate",
                "Both queens are traded cleanly"
            ),
            listOf(
                "۸...c5 وزیر را می‌راند و سپس ...c4 فیل b3 را به دام می‌اندازد",
                "سیاه رخ a8 را می‌بازد",
                "سفید بلافاصله مات می‌کند",
                "وزیرها بدون مشکل تعویض می‌شوند"
            ),
            0,
            "After 8...c5 9.Qd5 Be6 10.Qc6+ Bd7 11.Qd5 c4, the white bishop on b3 has zero escape squares!",
            "پس از ۸...c5 و سپس ...Be6 و ...c4 فیل سفید در خانه b3 هیچ خانه فراری ندارد و شکار می‌شود!",
            "tr_noahs_ark", 17
        ),
        mcq(
            "qz_mcq_theory_1", QuizType.MULTIPLE_CHOICE, DifficultyLevel.BEGINNER,
            listOf(),
            "Which square is ALWAYS a light square on a properly oriented chessboard?",
            "کدام خانه در یک صفحه شطرنج با چیدمان صحیح همیشه روشن (سفید) است؟",
            listOf("h1 (bottom-right)", "a1 (bottom-left)", "d1 (White queen)", "e8 (Black king)"),
            listOf("h1 (پایین راست)", "a1 (پایین چپ)", "d1 (وزیر سفید)", "e8 (شاه سیاه)"),
            0,
            "\"White on right\": h1 is always light, and a1 is always dark. Both queens start on their own color (d1 light, d8 dark).",
            "قانون طلایی: خانه h1 (پایین راست) همیشه روشن است و وزیر سفید روی d1 (روشن) و وزیر سیاه روی d8 (تیره) قرار می‌گیرند.",
            null, 18
        ),
        mcq(
            "qz_mcq_theory_2", QuizType.MULTIPLE_CHOICE, DifficultyLevel.INTERMEDIATE,
            listOf("e4", "c5", "Nf3", "d6", "d4", "cxd4", "Nxd4", "Nf6", "Nc3", "a6"),
            "What is the main purpose of 5...a6 in the Sicilian Najdorf?",
            "هدف اصلی حرکت ۵...a6 در واریانت سیسیلی نایدورف چیست؟",
            listOf(
                "Stops Bb5+ and Nb5 while preparing ...e5 or ...b5 expansion",
                "Prepares ...Ra7 immediately",
                "Attacks White's f2 pawn",
                "Prevents White from castling kingside"
            ),
            listOf(
                "جلوگیری از Bb5+ و Nb5 و آماده‌سازی ...e5 یا ...b5",
                "آماده‌سازی حرکت فوری ...Ra7",
                "حمله به پیاده f2 سفید",
                "جلوگیری از قلعه کوچک سفید"
            ),
            0,
            "5...a6 controls the vital b5 square so White's pieces cannot jump there, freeing Black to play ...e5 or ...b5.",
            "حرکت ۵...a6 خانه حساس b5 را از سوارهای سفید گرفته و راه را برای ...e5 یا گسترش ...b5 باز می‌کند.",
            "op_sicilian_najdorf", 19
        ),
        mcq(
            "qz_mcq_theory_3", QuizType.MULTIPLE_CHOICE, DifficultyLevel.INTERMEDIATE,
            listOf("d4", "Nf6", "c4", "e6", "Nc3", "Bb4"),
            "Why does Black play 3...Bb4 in the Nimzo-Indian Defense?",
            "چرا سیاه در دفاع نیمزوهندی حرکت ۳...Bb4 را بازی می‌کند؟",
            listOf(
                "Pins the c3-knight to indirectly prevent e4 and fight for central control",
                "Threatens immediate checkmate on c2",
                "Prepares ...b5 gambit on the next move",
                "Avoids developing the kingside pieces"
            ),
            listOf(
                "آچمز کردن اسب c3 برای جلوگیری غیرمستقیم از e4 و کنترل مرکز",
                "تهدید مات فوری در خانه c2",
                "آماده‌سازی گامبی ...b5",
                "پرهیز از گسترش جناح شاه"
            ),
            0,
            "Pinning the c3-knight stops White from effortlessly playing e4 while preparing rapid castling.",
            "آچمز کردن اسب c3 مانع از پیشروی راحت e4 شده و سیاه به سرعت قلعه می‌رود.",
            "op_nimzo_indian", 20
        )
    )
}
