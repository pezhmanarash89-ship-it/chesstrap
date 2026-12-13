package com.example.ui.board

import androidx.compose.ui.graphics.Color

enum class BoardColorTheme(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    val lightSquare: Color,
    val darkSquare: Color,
    val selectedSquare: Color,
    val lastMoveLight: Color,
    val lastMoveDark: Color,
    val checkHighlight: Color,
    val legalMoveDot: Color
) {
    CHESS_GREEN(
        id = "chess_green",
        titleEn = "Classic Green",
        titleFa = "سبز کلاسیک",
        lightSquare = Color(0xFFEEEED2),
        darkSquare = Color(0xFF769656),
        selectedSquare = Color(0xFFBACA44),
        lastMoveLight = Color(0xFFF6F669),
        lastMoveDark = Color(0xFFBACA2B),
        checkHighlight = Color(0xFFE04848),
        legalMoveDot = Color(0x38000000)
    ),
    TOURNAMENT_WALNUT(
        id = "tournament_walnut",
        titleEn = "Tournament Wood",
        titleFa = "چوب تورنمنت",
        lightSquare = Color(0xFFF0D9B5),
        darkSquare = Color(0xFFB58863),
        selectedSquare = Color(0xFFCDD26A),
        lastMoveLight = Color(0xFFFAE68C),
        lastMoveDark = Color(0xFFCDA750),
        checkHighlight = Color(0xFFD93B3B),
        legalMoveDot = Color(0x38000000)
    ),
    EMERALD_MUTED(
        id = "emerald_muted",
        titleEn = "Muted Sage",
        titleFa = "سبز مریم‌گلی",
        lightSquare = Color(0xFFE8EAE0),
        darkSquare = Color(0xFF6B8568),
        selectedSquare = Color(0xFFBBC95C),
        lastMoveLight = Color(0xFFEAE57D),
        lastMoveDark = Color(0xFFA7B14A),
        checkHighlight = Color(0xFFD94141),
        legalMoveDot = Color(0x38000000)
    ),
    OCEAN_SLATE(
        id = "ocean_slate",
        titleEn = "Slate Blue",
        titleFa = "آبی سنگی",
        lightSquare = Color(0xFFDEE3E6),
        darkSquare = Color(0xFF8CA2AD),
        selectedSquare = Color(0xFFAAD27B),
        lastMoveLight = Color(0xFFEAE88E),
        lastMoveDark = Color(0xFFA7BD73),
        checkHighlight = Color(0xFFE04848),
        legalMoveDot = Color(0x38000000)
    );

    companion object {
        fun fromId(id: String): BoardColorTheme =
            entries.firstOrNull { it.id == id } ?: CHESS_GREEN
    }
}

enum class PieceStyle(
    val id: String,
    val titleEn: String,
    val titleFa: String
) {
    CLASSIC_STAUNTON(
        id = "classic_staunton",
        titleEn = "Classic Staunton",
        titleFa = "استاونتون کلاسیک"
    ),
    BOXWOOD_IVORY(
        id = "boxwood_ivory",
        titleEn = "Warm Boxwood",
        titleFa = "چوب شمشاد گرم"
    ),
    HIGH_CONTRAST(
        id = "high_contrast",
        titleEn = "Crisp Tournament",
        titleFa = "تورنمنت با کنتراست بالا"
    );

    companion object {
        fun fromId(id: String): PieceStyle =
            entries.firstOrNull { it.id == id } ?: CLASSIC_STAUNTON
    }
}
