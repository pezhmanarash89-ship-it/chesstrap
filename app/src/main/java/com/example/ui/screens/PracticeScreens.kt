package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.chess.engine.ChessGame
import com.example.chess.engine.ChessMove
import com.example.chess.engine.ChessRules
import com.example.chess.engine.GameStatus
import com.example.data.model.AppLanguage
import com.example.data.model.DifficultyLevel
import com.example.data.model.QuizQuestionEntity
import com.example.data.model.QuizType
import com.example.ui.AcademyUiState
import com.example.ui.board.ChessBoardView
import com.example.ui.board.ChessSoundManager
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.GameStatusChip
import com.example.ui.components.SanMoveStrip
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedSoft
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft

enum class PracticeSection {
    QUIZZES,
    TRAP_TRAINER,
    OPENING_DRILL,
    SANDBOX
}

@Composable
fun PracticeHubScreen(
    state: AcademyUiState,
    strings: AppStrings,
    onOpenTrapPractice: (String, TrapPracticeMode) -> Unit,
    onOpenOpening: (String) -> Unit,
    onRecordQuizAnswer: (QuizQuestionEntity, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var section by remember { mutableStateOf(PracticeSection.QUIZZES) }

    Column(modifier = modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            val tabs = listOf(
                PracticeSection.QUIZZES to strings.practiceQuizzes,
                PracticeSection.TRAP_TRAINER to strings.navTraps,
                PracticeSection.OPENING_DRILL to strings.navOpenings,
                PracticeSection.SANDBOX to "FEN/PGN"
            )
            tabs.forEachIndexed { idx, (sec, label) ->
                SegmentedButton(
                    selected = section == sec,
                    onClick = { section = sec },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
                    modifier = Modifier.testTag("practice_tab_${sec.name.lowercase()}")
                ) {
                    Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        when (section) {
            PracticeSection.QUIZZES -> QuizTrainerPane(state, strings, onRecordQuizAnswer)
            PracticeSection.TRAP_TRAINER -> TrapTrainerLauncherPane(state, strings, onOpenTrapPractice)
            PracticeSection.OPENING_DRILL -> OpeningDrillLauncherPane(state, strings, onOpenOpening)
            PracticeSection.SANDBOX -> SandboxBoardPane(state, strings)
        }
    }
}

@Composable
private fun QuizTrainerPane(
    state: AcademyUiState,
    strings: AppStrings,
    onRecordQuizAnswer: (QuizQuestionEntity, Boolean) -> Unit
) {
    val isPersian = state.settings.language == AppLanguage.PERSIAN
    var difficultyFilter by remember { mutableStateOf<DifficultyLevel?>(null) }
    var typeFilter by remember { mutableStateOf<QuizType?>(null) }
    var questionIdx by remember { mutableIntStateOf(0) }
    var answeredCorrect by remember { mutableStateOf<Boolean?>(null) }
    var selectedOptionIdx by remember { mutableIntStateOf(-1) }
    var hintMove by remember { mutableStateOf<ChessMove?>(null) }
    var sessionScore by remember { mutableIntStateOf(0) }
    var sessionTotal by remember { mutableIntStateOf(0) }

    val filteredQuizzes = remember(state.quizzes, difficultyFilter, typeFilter) {
        state.quizzes.filter { q ->
            val matchD = difficultyFilter == null || q.difficulty == difficultyFilter!!.name
            val matchT = typeFilter == null || q.quizType == typeFilter!!.name
            matchD && matchT
        }
    }

    val currentQuiz = filteredQuizzes.getOrNull(questionIdx % maxOf(1, filteredQuizzes.size))

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = difficultyFilter == null,
                    onClick = { difficultyFilter = null; questionIdx = 0; answeredCorrect = null; selectedOptionIdx = -1; hintMove = null },
                    label = { Text(strings.allDifficulties) }
                )
                DifficultyLevel.entries.forEach { d ->
                    FilterChip(
                        selected = difficultyFilter == d,
                        onClick = { difficultyFilter = if (difficultyFilter == d) null else d; questionIdx = 0; answeredCorrect = null; selectedOptionIdx = -1; hintMove = null },
                        label = { Text(if (isPersian) d.titleFa else d.titleEn) }
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = typeFilter == null,
                    onClick = { typeFilter = null; questionIdx = 0; answeredCorrect = null; selectedOptionIdx = -1; hintMove = null },
                    label = { Text(strings.allCategories) }
                )
                QuizType.entries.forEach { qt ->
                    FilterChip(
                        selected = typeFilter == qt,
                        onClick = { typeFilter = if (typeFilter == qt) null else qt; questionIdx = 0; answeredCorrect = null; selectedOptionIdx = -1; hintMove = null },
                        label = { Text(if (isPersian) qt.titleFa else qt.titleEn) }
                    )
                }
            }
        }

        if (currentQuiz != null) {
            item {
                val initialSide = remember(currentQuiz.id) { ChessGame(currentQuiz.fen).state.sideToMove }
                val quizBoard = remember(currentQuiz.id, answeredCorrect) {
                    val g = ChessGame(currentQuiz.fen)
                    if (answeredCorrect == true && currentQuiz.expectedMoveSan != null) {
                        g.makeSanMove(currentQuiz.expectedMoveSan)
                    }
                    g
                }
                val qType = QuizType.valueOf(currentQuiz.quizType)
                val qDiff = DifficultyLevel.valueOf(currentQuiz.difficulty)

                ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                DifficultyBadge(qDiff, isPersian)
                                Text(
                                    text = if (isPersian) qType.titleFa else qType.titleEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "${strings.quizScoreLabel}: $sessionScore/$sessionTotal",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = if (isPersian) currentQuiz.questionFa else currentQuiz.questionEn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth()
                        )

                        ChessBoardView(
                            boardState = quizBoard.state,
                            lastMove = quizBoard.lastMove,
                            boardTheme = state.settings.boardTheme,
                            pieceStyle = state.settings.pieceStyle,
                            interactive = currentQuiz.expectedMoveSan != null && answeredCorrect != true,
                            animationsEnabled = state.settings.animationsEnabled,
                            flipped = initialSide == com.example.chess.engine.PieceColor.BLACK,
                            hintMove = hintMove,
                            promotionTitle = strings.choosePromotion,
                            cancelLabel = strings.cancel,
                            modifier = Modifier.widthIn(max = 440.dp),
                            onMoveSelected = { move ->
                                val expected = currentQuiz.expectedMoveSan ?: return@ChessBoardView
                                val played = ChessRules.toSan(quizBoard.state, move)
                                val ok = played.trimEnd('+', '#') == expected.trimEnd('+', '#')
                                if (answeredCorrect == null) {
                                    sessionTotal++
                                    if (ok) sessionScore++
                                    onRecordQuizAnswer(currentQuiz, ok)
                                }
                                answeredCorrect = ok
                                if (ok) ChessSoundManager.playSuccess(state.settings.soundEnabled)
                                else ChessSoundManager.playError(state.settings.soundEnabled)
                            }
                        )

                        // Multiple choice buttons if MCQ
                        val options = if (isPersian) {
                            currentQuiz.optionsFaPipe?.split("|").orEmpty()
                        } else {
                            currentQuiz.optionsEnPipe?.split("|").orEmpty()
                        }

                        if (options.isNotEmpty()) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                options.forEachIndexed { idx, opt ->
                                    val isChosen = selectedOptionIdx == idx
                                    val isRight = currentQuiz.correctOptionIndex == idx
                                    val containerColor = when {
                                        answeredCorrect == null -> MaterialTheme.colorScheme.surfaceVariant
                                        isRight -> SuccessGreenSoft
                                        isChosen -> AlertRedSoft
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = containerColor),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = answeredCorrect == null) {
                                                selectedOptionIdx = idx
                                                val ok = idx == currentQuiz.correctOptionIndex
                                                answeredCorrect = ok
                                                sessionTotal++
                                                if (ok) sessionScore++
                                                onRecordQuizAnswer(currentQuiz, ok)
                                                if (ok) ChessSoundManager.playSuccess(state.settings.soundEnabled)
                                                else ChessSoundManager.playError(state.settings.soundEnabled)
                                            }
                                            .testTag("quiz_option_$idx")
                                    ) {
                                        Text(
                                            text = opt,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (answeredCorrect != null) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (answeredCorrect == true) SuccessGreenSoft else AlertRedSoft
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = if (answeredCorrect == true) strings.quizCorrect else strings.quizIncorrect,
                                        color = if (answeredCorrect == true) SuccessGreen else AlertRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isPersian) currentQuiz.explanationFa else currentQuiz.explanationEn,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            if (currentQuiz.expectedMoveSan != null && answeredCorrect != true) {
                                OutlinedButton(onClick = {
                                    hintMove = ChessRules.parseSan(quizBoard.state, currentQuiz.expectedMoveSan)
                                }) {
                                    Icon(Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(strings.showHint)
                                }
                            } else {
                                Spacer(modifier = Modifier.width(4.dp))
                            }

                            Button(
                                onClick = {
                                    questionIdx++
                                    answeredCorrect = null
                                    selectedOptionIdx = -1
                                    hintMove = null
                                },
                                modifier = Modifier.testTag("quiz_next_button")
                            ) {
                                Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.quizNextQuestion)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrapTrainerLauncherPane(
    state: AcademyUiState,
    strings: AppStrings,
    onOpenTrapPractice: (String, TrapPracticeMode) -> Unit
) {
    val isPersian = state.settings.language == AppLanguage.PERSIAN
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(state.traps.size, key = { state.traps[it].entity.id }) { idx ->
            val trap = state.traps[idx]
            ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isPersian) trap.entity.nameFa else trap.entity.nameEn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        DifficultyBadge(trap.difficultyEnum, isPersian)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onOpenTrapPractice(trap.entity.id, TrapPracticeMode.ATTACK) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.trapModeAttack, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { onOpenTrapPractice(trap.entity.id, TrapPracticeMode.DEFEND) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.trapModeDefend, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OpeningDrillLauncherPane(
    state: AcademyUiState,
    strings: AppStrings,
    onOpenOpening: (String) -> Unit
) {
    val isPersian = state.settings.language == AppLanguage.PERSIAN
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(state.openings.size, key = { state.openings[it].entity.id }) { idx ->
            val op = state.openings[idx]
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenOpening(op.entity.id) }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isPersian) op.entity.nameFa else op.entity.nameEn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = op.mainLineMoves.take(6).joinToString(" "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    DifficultyBadge(op.difficultyEnum, isPersian)
                }
            }
        }
    }
}

@Composable
private fun SandboxBoardPane(
    state: AcademyUiState,
    strings: AppStrings
) {
    val context = LocalContext.current
    val game = remember { ChessGame() }
    var boardVersion by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }

    val curState = remember(boardVersion) { game.state }
    val curLastMove = remember(boardVersion) { game.lastMove }
    val curStatus = remember(boardVersion) { game.status }
    val curHistory = remember(boardVersion) { game.history.map { it.san } }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("sandbox_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            GameStatusChip(
                sideToMove = curState.sideToMove,
                status = curStatus,
                moveNumber = curState.fullmoveNumber,
                strings = strings
            )
        }

        item {
            ChessBoardView(
                boardState = curState,
                lastMove = curLastMove,
                boardTheme = state.settings.boardTheme,
                pieceStyle = state.settings.pieceStyle,
                interactive = !curStatus.isGameOver,
                animationsEnabled = state.settings.animationsEnabled,
                flipped = flipped,
                promotionTitle = strings.choosePromotion,
                cancelLabel = strings.cancel,
                modifier = Modifier.widthIn(max = 480.dp),
                onMoveSelected = { move ->
                    val played = game.makeMove(move)
                    if (played != null) {
                        boardVersion++
                        when {
                            game.status == GameStatus.CHECK || game.status == GameStatus.CHECKMATE ->
                                ChessSoundManager.playCheck(state.settings.soundEnabled)
                            played.move.capturedPiece != null ->
                                ChessSoundManager.playCapture(state.settings.soundEnabled)
                            else ->
                                ChessSoundManager.playMove(state.settings.soundEnabled)
                        }
                    }
                }
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                OutlinedButton(
                    onClick = { if (game.undo()) boardVersion++ },
                    enabled = game.canUndo,
                    modifier = Modifier.testTag("sandbox_undo")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = strings.undo, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.undo)
                }
                OutlinedButton(
                    onClick = { if (game.redo()) boardVersion++ },
                    enabled = game.canRedo,
                    modifier = Modifier.testTag("sandbox_redo")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = strings.redo, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.redo)
                }
                OutlinedButton(
                    onClick = {
                        game.restart()
                        boardVersion++
                    },
                    modifier = Modifier.testTag("sandbox_restart")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = strings.restart, modifier = Modifier.size(18.dp))
                }
                OutlinedButton(onClick = { flipped = !flipped }) {
                    Icon(Icons.Default.FlipCameraAndroid, contentDescription = strings.flipBoard, modifier = Modifier.size(18.dp))
                }
            }
        }

        if (curHistory.isNotEmpty()) {
            item {
                SanMoveStrip(
                    movesSan = curHistory,
                    currentPly = curHistory.size,
                    onSelectPly = {}
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        copyText(context, "FEN", game.exportFen())
                        Toast.makeText(context, strings.copiedMessage, Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.exportFen, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = {
                        copyText(context, "PGN", game.exportPgn())
                        Toast.makeText(context, strings.copiedMessage, Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.exportPgn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Button(
                    onClick = { showImportDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.load, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text(strings.importFenPgn) },
            text = {
                OutlinedTextField(
                    value = importText,
                    onValueChange = { importText = it },
                    placeholder = { Text(strings.pasteFenOrPgn) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val trimmed = importText.trim()
                    val res = if (trimmed.contains("/") && !trimmed.contains("[Event")) {
                        game.loadFen(trimmed)
                    } else {
                        game.importPgn(trimmed)
                    }
                    if (res.isSuccess) {
                        boardVersion++
                        showImportDialog = false
                        importText = ""
                    } else {
                        Toast.makeText(context, strings.invalidInputMessage, Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Text(strings.load)
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

private fun copyText(context: Context, label: String, text: String) {
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cb.setPrimaryClip(ClipData.newPlainText(label, text))
}
