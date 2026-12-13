package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.engine.ChessGame
import com.example.chess.engine.GameStatus
import com.example.chess.engine.PieceColor
import com.example.data.model.DifficultyLevel
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedSoft
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft

@Composable
fun DifficultyBadge(
    level: DifficultyLevel,
    isPersian: Boolean,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (level) {
        DifficultyLevel.BEGINNER -> SuccessGreenSoft to SuccessGreen
        DifficultyLevel.INTERMEDIATE -> GoldContainer to Color(0xFF8C6200)
        DifficultyLevel.ADVANCED -> AlertRedSoft to AlertRed
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Text(
            text = if (isPersian) level.titleFa else level.titleEn,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun EcoBadge(
    eco: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Text(
            text = eco,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun GameStatusChip(
    sideToMove: PieceColor,
    status: GameStatus,
    moveNumber: Int,
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    val (text, bg, fg) = when (status) {
        GameStatus.CHECKMATE -> Triple(
            strings.checkmateLabel,
            AlertRed,
            Color.White
        )
        GameStatus.STALEMATE -> Triple(
            strings.stalemateLabel,
            GoldContainer,
            Color(0xFF704D00)
        )
        GameStatus.DRAW_INSUFFICIENT_MATERIAL,
        GameStatus.DRAW_THREEFOLD_REPETITION,
        GameStatus.DRAW_FIFTY_MOVE_RULE -> Triple(
            strings.drawLabel,
            GoldContainer,
            Color(0xFF704D00)
        )
        GameStatus.CHECK -> Triple(
            "${strings.checkLabel} • ${if (sideToMove == PieceColor.WHITE) strings.whiteToMove else strings.blackToMove}",
            AlertRedSoft,
            AlertRed
        )
        GameStatus.IN_PROGRESS -> Triple(
            "${strings.moveNumberLabel} $moveNumber • ${if (sideToMove == PieceColor.WHITE) strings.whiteToMove else strings.blackToMove}",
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(if (sideToMove == PieceColor.WHITE) Color.White else Color(0xFF222220))
                    .border(1.dp, Color(0x66000000), RoundedCornerShape(5.dp))
            )
            Text(
                text = text,
                color = fg,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
fun SanMoveStrip(
    movesSan: List<String>,
    currentPly: Int,
    onSelectPly: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            movesSan.forEachIndexed { idx, san ->
                val ply = idx + 1
                val isSelected = ply == currentPly
                val prefix = if (idx % 2 == 0) "${idx / 2 + 1}." else ""
                Surface(
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelectPly(ply) }
                ) {
                    Text(
                        text = if (prefix.isNotEmpty()) "$prefix$san" else san,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

fun buildBoardStateAtMoves(movesSan: List<String>, ply: Int, startFen: String? = null): ChessGame {
    val game = if (startFen != null) ChessGame(startFen) else ChessGame()
    val count = ply.coerceIn(0, movesSan.size)
    for (i in 0 until count) {
        game.makeSanMove(movesSan[i])
    }
    return game
}
