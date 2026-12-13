package com.example.ui.board

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.chess.engine.BoardState
import com.example.chess.engine.ChessMove
import com.example.chess.engine.ChessPiece
import com.example.chess.engine.ChessRules
import com.example.chess.engine.PieceColor
import com.example.chess.engine.PieceType
import com.example.chess.engine.Square
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun ChessBoardView(
    boardState: BoardState,
    modifier: Modifier = Modifier,
    lastMove: ChessMove? = null,
    boardTheme: BoardColorTheme = BoardColorTheme.CHESS_GREEN,
    pieceStyle: PieceStyle = PieceStyle.CLASSIC_STAUNTON,
    interactive: Boolean = true,
    animationsEnabled: Boolean = true,
    flipped: Boolean = false,
    hintMove: ChessMove? = null,
    promotionTitle: String = "Choose promotion piece",
    cancelLabel: String = "Cancel",
    onMoveSelected: (ChessMove) -> Unit = {}
) {
    var selectedSquare by remember(boardState) { mutableStateOf<Square?>(null) }
    var pendingPromotionMoves by remember(boardState) { mutableStateOf<List<ChessMove>?>(null) }

    val legalFromSelected = remember(boardState, selectedSquare) {
        val sel = selectedSquare ?: return@remember emptyList()
        ChessRules.legalMoves(boardState, sel)
    }

    val checkedKingSquare = remember(boardState) {
        if (ChessRules.isInCheck(boardState, boardState.sideToMove)) {
            ChessRules.findKing(boardState, boardState.sideToMove)
        } else null
    }

    val legalTargetsMap = remember(legalFromSelected) {
        legalFromSelected.groupBy { it.to }
    }

    val pieceColorFilter = remember(pieceStyle) {
        when (pieceStyle) {
            PieceStyle.CLASSIC_STAUNTON -> null
            PieceStyle.BOXWOOD_IVORY -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        1.04f, 0f, 0f, 0f, 10f,
                        0f, 0.98f, 0f, 0f, 4f,
                        0f, 0f, 0.88f, 0f, -6f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            PieceStyle.HIGH_CONTRAST -> ColorFilter.colorMatrix(
                ColorMatrix().apply { setToSaturation(0.15f) }
            )
        }
    }

    // Chessboard coordinates are ALWAYS left-to-right (a..h, 1..8) regardless of app RTL.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .shadow(4.dp, RoundedCornerShape(10.dp))
                .clip(RoundedCornerShape(10.dp))
                .border(1.5.dp, Color(0x33000000), RoundedCornerShape(10.dp))
                .testTag("chess_board")
        ) {
            val squareSize = maxWidth / 8f
            val coordFontSize = (squareSize.value * 0.24f).coerceIn(8f, 13f).sp

            Column(modifier = Modifier.fillMaxSize()) {
                val ranks = if (flipped) (0..7) else (7 downTo 0)
                val files = if (flipped) (7 downTo 0) else (0..7)

                for (rank in ranks) {
                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        for (file in files) {
                            val square = Square(file, rank)
                            val piece = boardState.pieceAt(square)
                            val isLight = square.isLight
                            val isSelected = selectedSquare == square
                            val isLastMove = lastMove?.from == square || lastMove?.to == square
                            val isKingInCheck = checkedKingSquare == square
                            val isHint = hintMove?.from == square || hintMove?.to == square
                            val movesToThisSquare = legalTargetsMap[square].orEmpty()
                            val isLegalDest = movesToThisSquare.isNotEmpty()

                            val baseColor = when {
                                isSelected -> boardTheme.selectedSquare
                                isLastMove -> if (isLight) boardTheme.lastMoveLight else boardTheme.lastMoveDark
                                isLight -> boardTheme.lightSquare
                                else -> boardTheme.darkSquare
                            }

                            val animatedBg by animateColorAsState(
                                targetValue = baseColor,
                                animationSpec = tween(durationMillis = if (animationsEnabled) 140 else 0),
                                label = "sq_${square.algebraic}"
                            )

                            val showRankCoord = file == (if (flipped) 7 else 0)
                            val showFileCoord = rank == (if (flipped) 7 else 0)
                            val coordColor = if (isLight) boardTheme.darkSquare else boardTheme.lightSquare

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .background(animatedBg)
                                    .testTag("square_${square.algebraic}")
                                    .semantics {
                                        contentDescription = buildString {
                                            append(square.algebraic)
                                            if (piece != null) {
                                                append(" ${piece.color.name.lowercase()} ${piece.type.name.lowercase()}")
                                            }
                                        }
                                    }
                                    .clickable(
                                        enabled = interactive,
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        if (isLegalDest) {
                                            if (movesToThisSquare.size == 1) {
                                                selectedSquare = null
                                                onMoveSelected(movesToThisSquare.first())
                                            } else {
                                                // Pawn promotion choices
                                                pendingPromotionMoves = movesToThisSquare
                                            }
                                        } else if (piece != null && piece.color == boardState.sideToMove) {
                                            selectedSquare = if (selectedSquare == square) null else square
                                        } else {
                                            selectedSquare = null
                                        }
                                    }
                            ) {
                                if (isKingInCheck) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                colors = listOf(
                                                    boardTheme.checkHighlight.copy(alpha = 0.92f),
                                                    boardTheme.checkHighlight.copy(alpha = 0.0f)
                                                )
                                            ),
                                            radius = size.minDimension * 0.52f
                                        )
                                    }
                                }

                                if (isHint && !isSelected) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawRect(
                                            color = Color(0xFF2196F3).copy(alpha = 0.38f),
                                            style = Stroke(width = size.minDimension * 0.1f)
                                        )
                                    }
                                }

                                if (showRankCoord) {
                                    Text(
                                        text = "${rank + 1}",
                                        color = coordColor,
                                        fontSize = coordFontSize,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(start = 2.dp, top = 1.dp)
                                    )
                                }

                                if (showFileCoord) {
                                    Text(
                                        text = "${'a' + file}",
                                        color = coordColor,
                                        fontSize = coordFontSize,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(end = 2.dp, bottom = 1.dp)
                                    )
                                }

                                if (piece != null) {
                                    ChessPieceImage(
                                        piece = piece,
                                        colorFilter = pieceColorFilter,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(2.dp)
                                            .align(Alignment.Center)
                                    )
                                }

                                if (isLegalDest) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        if (piece == null) {
                                            drawCircle(
                                                color = boardTheme.legalMoveDot,
                                                radius = size.minDimension * 0.17f
                                            )
                                        } else {
                                            drawCircle(
                                                color = boardTheme.legalMoveDot,
                                                radius = size.minDimension * 0.43f,
                                                style = Stroke(width = size.minDimension * 0.09f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val promoChoices = pendingPromotionMoves
    if (promoChoices != null) {
        val promotingColor = boardState.sideToMove
        AlertDialog(
            onDismissRequest = { pendingPromotionMoves = null },
            title = { Text(promotionTitle, style = MaterialTheme.typography.titleMedium) },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val ordered = listOf(
                        PieceType.QUEEN,
                        PieceType.ROOK,
                        PieceType.BISHOP,
                        PieceType.KNIGHT
                    )
                    ordered.forEach { pType ->
                        val move = promoChoices.firstOrNull { it.promotion == pType }
                        if (move != null) {
                            Surface(
                                shape = CircleShape,
                                tonalElevation = 4.dp,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .testTag("promo_${pType.name.lowercase()}")
                                    .clickable {
                                        pendingPromotionMoves = null
                                        selectedSquare = null
                                        onMoveSelected(move)
                                    }
                            ) {
                                ChessPieceImage(
                                    piece = ChessPiece(promotingColor, pType),
                                    colorFilter = pieceColorFilter,
                                    modifier = Modifier.padding(6.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pendingPromotionMoves = null }) {
                    Text(cancelLabel)
                }
            }
        )
    }
}

@Composable
fun ChessPieceImage(
    piece: ChessPiece,
    modifier: Modifier = Modifier,
    colorFilter: ColorFilter? = null
) {
    Image(
        painter = painterResource(id = pieceDrawableRes(piece)),
        contentDescription = "${piece.color.name.lowercase()} ${piece.type.name.lowercase()}",
        colorFilter = colorFilter,
        modifier = modifier
    )
}

@DrawableRes
fun pieceDrawableRes(piece: ChessPiece): Int = when (piece.color) {
    PieceColor.WHITE -> when (piece.type) {
        PieceType.KING -> R.drawable.ic_piece_wk
        PieceType.QUEEN -> R.drawable.ic_piece_wq
        PieceType.ROOK -> R.drawable.ic_piece_wr
        PieceType.BISHOP -> R.drawable.ic_piece_wb
        PieceType.KNIGHT -> R.drawable.ic_piece_wn
        PieceType.PAWN -> R.drawable.ic_piece_wp
    }
    PieceColor.BLACK -> when (piece.type) {
        PieceType.KING -> R.drawable.ic_piece_bk
        PieceType.QUEEN -> R.drawable.ic_piece_bq
        PieceType.ROOK -> R.drawable.ic_piece_br
        PieceType.BISHOP -> R.drawable.ic_piece_bb
        PieceType.KNIGHT -> R.drawable.ic_piece_bn
        PieceType.PAWN -> R.drawable.ic_piece_bp
    }
}
