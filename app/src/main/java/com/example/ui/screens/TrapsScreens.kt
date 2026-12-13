package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.chess.engine.ChessMove
import com.example.chess.engine.ChessRules
import com.example.chess.engine.PieceColor
import com.example.data.model.AppLanguage
import com.example.data.model.DifficultyLevel
import com.example.data.model.TacticalTheme
import com.example.data.model.TrapDetail
import com.example.ui.AcademyUiState
import com.example.ui.board.ChessBoardView
import com.example.ui.board.ChessSoundManager
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.GameStatusChip
import com.example.ui.components.SanMoveStrip
import com.example.ui.components.buildBoardStateAtMoves
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft

enum class TrapPracticeMode {
    STUDY,
    ATTACK,
    DEFEND
}

@Composable
fun TrapsListScreen(
    state: AcademyUiState,
    strings: AppStrings,
    onSelectTrap: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPersian = state.settings.language == AppLanguage.PERSIAN
    var query by remember { mutableStateOf("") }
    var selectedSide by remember { mutableStateOf<PieceColor?>(null) }
    var selectedDifficulty by remember { mutableStateOf<DifficultyLevel?>(null) }
    var selectedTheme by remember { mutableStateOf<TacticalTheme?>(null) }
    var classicalOnly by remember { mutableStateOf(false) }

    val filtered = remember(
        state.traps, query, selectedSide, selectedDifficulty, selectedTheme, classicalOnly
    ) {
        state.traps.filter { tr ->
            val matchSide = selectedSide == null || tr.attackingColor == selectedSide
            val matchDiff = selectedDifficulty == null || tr.difficultyEnum == selectedDifficulty
            val matchTheme = selectedTheme == null || tr.themeEnum == selectedTheme
            val matchClassic = !classicalOnly || tr.entity.isClassical
            val q = query.trim().lowercase()
            val matchQ = q.isEmpty() ||
                tr.entity.nameEn.lowercase().contains(q) ||
                tr.entity.nameFa.contains(q) ||
                tr.entity.relatedOpeningEn.lowercase().contains(q) ||
                tr.entity.relatedOpeningFa.contains(q)
            matchSide && matchDiff && matchTheme && matchClassic && matchQ
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.searchTraps) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("search_traps_input")
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedSide == null,
                    onClick = { selectedSide = null },
                    label = { Text(strings.bothSides) }
                )
                FilterChip(
                    selected = selectedSide == PieceColor.WHITE,
                    onClick = { selectedSide = if (selectedSide == PieceColor.WHITE) null else PieceColor.WHITE },
                    label = { Text(strings.whiteSide) }
                )
                FilterChip(
                    selected = selectedSide == PieceColor.BLACK,
                    onClick = { selectedSide = if (selectedSide == PieceColor.BLACK) null else PieceColor.BLACK },
                    label = { Text(strings.blackSide) }
                )
                FilterChip(
                    selected = classicalOnly,
                    onClick = { classicalOnly = !classicalOnly },
                    label = { Text(strings.classicalOnly) }
                )
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedDifficulty == null,
                    onClick = { selectedDifficulty = null },
                    label = { Text(strings.allDifficulties) }
                )
                DifficultyLevel.entries.forEach { diff ->
                    FilterChip(
                        selected = selectedDifficulty == diff,
                        onClick = { selectedDifficulty = if (selectedDifficulty == diff) null else diff },
                        label = { Text(if (isPersian) diff.titleFa else diff.titleEn) }
                    )
                }
                TacticalTheme.entries.forEach { theme ->
                    FilterChip(
                        selected = selectedTheme == theme,
                        onClick = { selectedTheme = if (selectedTheme == theme) null else theme },
                        label = { Text(if (isPersian) theme.titleFa else theme.titleEn) }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.entity.id }) { trap ->
                val isFav = trap.entity.id in state.favoriteTrapIds
                val isStudied = state.progressMap["TRAP:${trap.entity.id}"]?.completed == true
                ElevatedCard(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectTrap(trap.entity.id) }
                        .testTag("trap_card_${trap.entity.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (trap.attackingColor == PieceColor.WHITE) strings.whiteSide else strings.blackSide,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                                DifficultyBadge(trap.difficultyEnum, isPersian)
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (isPersian) trap.themeEnum.titleFa else trap.themeEnum.titleEn,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                                if (isStudied) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = strings.lessonCompleted,
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (isPersian) trap.entity.nameFa else trap.entity.nameEn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPersian) trap.entity.relatedOpeningFa else trap.entity.relatedOpeningEn,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (isPersian) trap.entity.tacticalIdeaFa else trap.entity.tacticalIdeaEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onToggleFavorite(trap.entity.id) }) {
                            Icon(
                                if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = strings.navFavorites,
                                tint = if (isFav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrapDetailScreen(
    trap: TrapDetail,
    state: AcademyUiState,
    strings: AppStrings,
    initialMode: TrapPracticeMode = TrapPracticeMode.STUDY,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRecordTrapSolved: (Boolean, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val isPersian = state.settings.language == AppLanguage.PERSIAN
    val isFav = trap.entity.id in state.favoriteTrapIds

    var mode by remember(trap.entity.id) { mutableStateOf(initialMode) }
    var studyDefenseBranch by remember(trap.entity.id) { mutableStateOf(false) }

    val attackSequence = remember(trap) {
        trap.setupMoves + trap.entity.mistakeMoveSan + trap.winningLine
    }
    val defenseSequence = remember(trap) {
        trap.setupMoves + trap.defensiveLine
    }
    val activeSequence = remember(mode, studyDefenseBranch, attackSequence, defenseSequence) {
        when (mode) {
            TrapPracticeMode.STUDY -> if (studyDefenseBranch) defenseSequence else attackSequence
            TrapPracticeMode.ATTACK -> attackSequence
            TrapPracticeMode.DEFEND -> defenseSequence
        }
    }

    val initialPlyForMode = remember(mode, trap.entity.id) {
        when (mode) {
            TrapPracticeMode.STUDY -> (trap.setupMoves.size + 1).coerceAtMost(activeSequence.size)
            TrapPracticeMode.ATTACK -> trap.setupMoves.size + 1 // right after opponent's mistake
            TrapPracticeMode.DEFEND -> trap.setupMoves.size     // right before defender chooses
        }
    }

    var currentPly by remember(trap.entity.id, mode, studyDefenseBranch) {
        mutableIntStateOf(initialPlyForMode)
    }
    var flipped by remember(trap.entity.id, mode) {
        mutableStateOf(
            when (mode) {
                TrapPracticeMode.DEFEND -> trap.attackingColor == PieceColor.WHITE
                else -> trap.attackingColor == PieceColor.BLACK
            }
        )
    }
    var hintMove by remember(trap.entity.id, mode, currentPly) { mutableStateOf<ChessMove?>(null) }
    var feedback by remember(trap.entity.id, mode) { mutableStateOf<Pair<Boolean, String>?>(null) }

    val game = remember(activeSequence, currentPly) {
        buildBoardStateAtMoves(activeSequence, currentPly, trap.entity.startFen)
    }

    LaunchedEffect(mode, currentPly) {
        if (mode == TrapPracticeMode.STUDY && currentPly >= activeSequence.size) {
            onRecordTrapSolved(true, currentPly)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("trap_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.stepPrev)
                    }
                    Column {
                        Text(
                            text = if (isPersian) trap.entity.nameFa else trap.entity.nameEn,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) trap.entity.relatedOpeningFa else trap.entity.relatedOpeningEn,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                IconButton(onClick = onToggleFavorite, modifier = Modifier.testTag("trap_fav_button")) {
                    Icon(
                        if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = strings.navFavorites,
                        tint = if (isFav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Mode Switcher: Study / Attack / Defend
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val options = listOf(
                    TrapPracticeMode.STUDY to strings.trapModeStudy,
                    TrapPracticeMode.ATTACK to strings.trapModeAttack,
                    TrapPracticeMode.DEFEND to strings.trapModeDefend
                )
                options.forEachIndexed { idx, (m, label) ->
                    SegmentedButton(
                        selected = mode == m,
                        onClick = {
                            mode = m
                            feedback = null
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = options.size)
                    ) {
                        Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Board
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GameStatusChip(
                    sideToMove = game.state.sideToMove,
                    status = game.status,
                    moveNumber = game.state.fullmoveNumber,
                    strings = strings
                )

                ChessBoardView(
                    boardState = game.state,
                    lastMove = game.lastMove,
                    boardTheme = state.settings.boardTheme,
                    pieceStyle = state.settings.pieceStyle,
                    interactive = mode != TrapPracticeMode.STUDY,
                    animationsEnabled = state.settings.animationsEnabled,
                    flipped = flipped,
                    hintMove = hintMove,
                    promotionTitle = strings.choosePromotion,
                    cancelLabel = strings.cancel,
                    modifier = Modifier.widthIn(max = 480.dp),
                    onMoveSelected = { move ->
                        val expectedSan = activeSequence.getOrNull(currentPly) ?: return@ChessBoardView
                        val playedSan = ChessRules.toSan(game.state, move)
                        if (playedSan.trimEnd('+', '#') == expectedSan.trimEnd('+', '#')) {
                            ChessSoundManager.playMove(state.settings.soundEnabled)
                            var nextPly = currentPly + 1
                            // In Attack/Defend trainer, auto-play the opponent's forced reply if there is another player move after it
                            if (mode == TrapPracticeMode.ATTACK && nextPly < activeSequence.size) {
                                // Only advance opponent move if there is a winning follow-up after it
                                if (nextPly + 1 < activeSequence.size) {
                                    nextPly++
                                }
                            }
                            currentPly = nextPly
                            hintMove = null
                            val finished = (mode == TrapPracticeMode.DEFEND) || (currentPly >= activeSequence.size)
                            if (finished) {
                                ChessSoundManager.playSuccess(state.settings.soundEnabled)
                                feedback = true to (if (mode == TrapPracticeMode.DEFEND) strings.defenseFoundMessage else strings.trapSolvedMessage)
                                onRecordTrapSolved(true, currentPly)
                            } else {
                                feedback = true to strings.correctMoveFeedback
                            }
                        } else {
                            ChessSoundManager.playError(state.settings.soundEnabled)
                            feedback = false to strings.tryAgainFeedback
                        }
                    }
                )

                // Feedback banner
                if (feedback != null) {
                    val (ok, msg) = feedback!!
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (ok) SuccessGreenSoft else MaterialTheme.colorScheme.errorContainer
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            color = if (ok) SuccessGreen else MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Controls
                if (mode == TrapPracticeMode.STUDY) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !studyDefenseBranch,
                            onClick = { studyDefenseBranch = false },
                            leadingIcon = { Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text(strings.winningContinuation) }
                        )
                        FilterChip(
                            selected = studyDefenseBranch,
                            onClick = { studyDefenseBranch = true },
                            leadingIcon = { Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text(strings.soundDefense) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (mode == TrapPracticeMode.STUDY) {
                        OutlinedButton(
                            onClick = { if (currentPly > 0) currentPly-- },
                            enabled = currentPly > 0
                        ) {
                            Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = null)
                            Text(strings.stepPrev)
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                val nextSan = activeSequence.getOrNull(currentPly)
                                if (nextSan != null) {
                                    hintMove = ChessRules.parseSan(game.state, nextSan)
                                }
                            },
                            enabled = currentPly < activeSequence.size
                        ) {
                            Icon(Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.showHint)
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            currentPly = initialPlyForMode
                            hintMove = null
                            feedback = null
                        }
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = strings.restart, modifier = Modifier.size(18.dp))
                    }

                    OutlinedButton(onClick = { flipped = !flipped }) {
                        Icon(Icons.Default.FlipCameraAndroid, contentDescription = strings.flipBoard, modifier = Modifier.size(18.dp))
                    }

                    if (mode == TrapPracticeMode.STUDY) {
                        Button(
                            onClick = {
                                if (currentPly < activeSequence.size) {
                                    ChessSoundManager.playMove(state.settings.soundEnabled)
                                    currentPly++
                                }
                            },
                            enabled = currentPly < activeSequence.size
                        ) {
                            Text(strings.stepNext)
                            Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = null)
                        }
                    } else {
                        Button(
                            onClick = {
                                mode = TrapPracticeMode.STUDY
                                currentPly = activeSequence.size
                            }
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.showSolution)
                        }
                    }
                }

                SanMoveStrip(
                    movesSan = activeSequence,
                    currentPly = currentPly,
                    onSelectPly = { ply ->
                        if (mode == TrapPracticeMode.STUDY) currentPly = ply
                    }
                )
            }
        }

        // Explanations
        item {
            TrapDetailCard(
                title = "${strings.opponentsMistake} (${trap.entity.mistakeMoveSan})",
                body = if (isPersian) trap.entity.mistakeExplanationFa else trap.entity.mistakeExplanationEn
            )
        }
        item {
            TrapDetailCard(
                title = strings.tacticalIdea,
                body = if (isPersian) trap.entity.tacticalIdeaFa else trap.entity.tacticalIdeaEn,
                highlightMoves = trap.winningLine.joinToString(" ")
            )
        }
        item {
            TrapDetailCard(
                title = strings.soundDefense,
                body = if (isPersian) trap.entity.defensiveExplanationFa else trap.entity.defensiveExplanationEn,
                highlightMoves = trap.defensiveLine.joinToString(" ")
            )
        }
    }
}

@Composable
private fun TrapDetailCard(
    title: String,
    body: String,
    highlightMoves: String? = null
) {
    ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            if (highlightMoves != null) {
                Text(
                    text = highlightMoves,
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
