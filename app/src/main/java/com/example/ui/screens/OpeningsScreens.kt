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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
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
import com.example.chess.engine.ChessGame
import com.example.chess.engine.ChessMove
import com.example.chess.engine.ChessRules
import com.example.data.model.AppLanguage
import com.example.data.model.DifficultyLevel
import com.example.data.model.OpeningCategory
import com.example.data.model.OpeningDetail
import com.example.data.model.TrapDetail
import com.example.ui.AcademyUiState
import com.example.ui.board.ChessBoardView
import com.example.ui.board.ChessSoundManager
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.EcoBadge
import com.example.ui.components.GameStatusChip
import com.example.ui.components.SanMoveStrip
import com.example.ui.components.buildBoardStateAtMoves
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SuccessGreen

@Composable
fun OpeningsListScreen(
    state: AcademyUiState,
    strings: AppStrings,
    onSelectOpening: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPersian = state.settings.language == AppLanguage.PERSIAN
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<OpeningCategory?>(null) }
    var selectedDifficulty by remember { mutableStateOf<DifficultyLevel?>(null) }

    val filtered = remember(state.openings, query, selectedCategory, selectedDifficulty) {
        state.openings.filter { op ->
            val matchCat = selectedCategory == null || op.categoryEnum == selectedCategory
            val matchDiff = selectedDifficulty == null || op.difficultyEnum == selectedDifficulty
            val q = query.trim().lowercase()
            val matchQ = q.isEmpty() ||
                op.entity.nameEn.lowercase().contains(q) ||
                op.entity.nameFa.contains(q) ||
                op.entity.eco.lowercase().contains(q)
            matchCat && matchDiff && matchQ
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
                placeholder = { Text(strings.searchOpenings) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("search_openings_input")
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text(strings.allCategories) }
                )
                OpeningCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(if (isPersian) cat.titleFa else cat.titleEn) }
                    )
                }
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
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.entity.id }) { opening ->
                val isFav = opening.entity.id in state.favoriteOpeningIds
                val isCompleted = state.progressMap["OPENING:${opening.entity.id}"]?.completed == true
                ElevatedCard(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectOpening(opening.entity.id) }
                        .testTag("opening_card_${opening.entity.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                EcoBadge(opening.entity.eco)
                                DifficultyBadge(opening.difficultyEnum, isPersian)
                                if (isCompleted) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = strings.lessonCompleted,
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (isPersian) opening.entity.nameFa else opening.entity.nameEn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = opening.mainLineMoves.take(6).joinToString(" "),
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (isPersian) opening.entity.strategicIdeasFa else opening.entity.strategicIdeasEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onToggleFavorite(opening.entity.id) }) {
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
fun OpeningDetailScreen(
    opening: OpeningDetail,
    allTraps: List<TrapDetail>,
    state: AcademyUiState,
    strings: AppStrings,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRecordStep: (Int, Boolean) -> Unit,
    onOpenTrap: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val isPersian = state.settings.language == AppLanguage.PERSIAN
    val isFav = opening.entity.id in state.favoriteOpeningIds
    val initialSavedStep = state.progressMap["OPENING:${opening.entity.id}"]?.lastStepIndex ?: 0

    var activeVariationIndex by remember(opening.entity.id) { mutableIntStateOf(-1) } // -1 = main line
    val currentScript = remember(opening, activeVariationIndex) {
        if (activeVariationIndex >= 0 && activeVariationIndex < opening.variations.size) {
            opening.variations[activeVariationIndex].movesSan
        } else {
            opening.mainLineMoves
        }
    }

    var currentPly by remember(opening.entity.id, activeVariationIndex) {
        mutableIntStateOf(
            if (activeVariationIndex == -1) initialSavedStep.coerceIn(0, currentScript.size)
            else currentScript.size
        )
    }

    // Free variation exploration state (never mutates the lesson script)
    var exploringGame by remember(opening.entity.id) { mutableStateOf<ChessGame?>(null) }
    var exploringMoves by remember(opening.entity.id) { mutableStateOf<List<String>>(emptyList()) }

    // Interactive practice drill mode
    var practiceDrillMode by remember(opening.entity.id) { mutableStateOf(false) }
    var drillFeedback by remember(opening.entity.id) { mutableStateOf<String?>(null) }

    var flipped by remember { mutableStateOf(false) }

    val activeGame = remember(currentScript, currentPly, exploringGame, exploringMoves.size) {
        exploringGame ?: buildBoardStateAtMoves(currentScript, currentPly, opening.entity.startFen)
    }

    LaunchedEffect(currentPly, activeVariationIndex, practiceDrillMode) {
        if (activeVariationIndex == -1 && !practiceDrillMode && exploringGame == null) {
            val done = currentPly >= opening.mainLineMoves.size
            onRecordStep(currentPly, done)
        }
    }

    val relatedTraps = remember(opening.relatedTrapIds, allTraps) {
        allTraps.filter { it.entity.id in opening.relatedTrapIds }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("opening_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.stepPrev)
                    }
                    Column {
                        Text(
                            text = if (isPersian) opening.entity.nameFa else opening.entity.nameEn,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            EcoBadge(opening.entity.eco)
                            DifficultyBadge(opening.difficultyEnum, isPersian)
                        }
                    }
                }
                IconButton(onClick = onToggleFavorite, modifier = Modifier.testTag("opening_fav_button")) {
                    Icon(
                        if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = strings.navFavorites,
                        tint = if (isFav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Interactive Board
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GameStatusChip(
                    sideToMove = activeGame.state.sideToMove,
                    status = activeGame.status,
                    moveNumber = activeGame.state.fullmoveNumber,
                    strings = strings
                )

                ChessBoardView(
                    boardState = activeGame.state,
                    lastMove = activeGame.lastMove,
                    boardTheme = state.settings.boardTheme,
                    pieceStyle = state.settings.pieceStyle,
                    animationsEnabled = state.settings.animationsEnabled,
                    flipped = flipped,
                    promotionTitle = strings.choosePromotion,
                    cancelLabel = strings.cancel,
                    modifier = Modifier.widthIn(max = 480.dp),
                    onMoveSelected = { move: ChessMove ->
                        if (practiceDrillMode) {
                            val expectedSan = currentScript.getOrNull(currentPly)
                            val playedSan = ChessRules.toSan(activeGame.state, move)
                            if (expectedSan != null &&
                                playedSan.trimEnd('+', '#') == expectedSan.trimEnd('+', '#')
                            ) {
                                ChessSoundManager.playMove(state.settings.soundEnabled)
                                currentPly++
                                drillFeedback = strings.correctMoveFeedback
                                if (currentPly >= currentScript.size) {
                                    ChessSoundManager.playSuccess(state.settings.soundEnabled)
                                    onRecordStep(currentPly, true)
                                }
                            } else {
                                ChessSoundManager.playError(state.settings.soundEnabled)
                                drillFeedback = strings.tryAgainFeedback
                            }
                        } else {
                            val nextExpected = if (exploringGame == null) currentScript.getOrNull(currentPly) else null
                            val playedSan = ChessRules.toSan(activeGame.state, move)
                            if (nextExpected != null &&
                                playedSan.trimEnd('+', '#') == nextExpected.trimEnd('+', '#')
                            ) {
                                ChessSoundManager.playMove(state.settings.soundEnabled)
                                currentPly++
                            } else {
                                val clone = ChessGame(opening.entity.startFen)
                                if (exploringGame == null) {
                                    for (i in 0 until currentPly) clone.makeSanMove(currentScript[i])
                                } else {
                                    for (m in exploringMoves) clone.makeSanMove(m)
                                }
                                val res = clone.makeMove(move)
                                if (res != null) {
                                    if (res.move.capturedPiece != null) ChessSoundManager.playCapture(state.settings.soundEnabled)
                                    else ChessSoundManager.playMove(state.settings.soundEnabled)
                                    exploringGame = clone
                                    exploringMoves = clone.history.map { it.san }
                                }
                            }
                        }
                    }
                )

                // Exploration banner + Return to Main Line button
                if (exploringGame != null || activeVariationIndex != -1) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = strings.variationModeBanner,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedButton(
                                onClick = {
                                    exploringGame = null
                                    exploringMoves = emptyList()
                                    activeVariationIndex = -1
                                    currentPly = 0
                                },
                                modifier = Modifier.testTag("return_main_line_button")
                            ) {
                                Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.returnToMainLine)
                            }
                        }
                    }
                }

                // Controls Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            if (exploringGame != null) {
                                val g = exploringGame!!
                                if (g.undo()) exploringMoves = g.history.map { it.san }
                                else exploringGame = null
                            } else if (currentPly > 0) {
                                currentPly--
                            }
                        },
                        enabled = exploringGame != null || currentPly > 0,
                        modifier = Modifier.testTag("opening_prev_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = null)
                        Text(strings.stepPrev)
                    }

                    OutlinedButton(
                        onClick = {
                            exploringGame = null
                            exploringMoves = emptyList()
                            currentPly = 0
                            drillFeedback = null
                        },
                        modifier = Modifier.testTag("opening_restart_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    }

                    OutlinedButton(onClick = { flipped = !flipped }) {
                        Icon(Icons.Default.FlipCameraAndroid, contentDescription = strings.flipBoard, modifier = Modifier.size(18.dp))
                    }

                    Button(
                        onClick = {
                            exploringGame = null
                            exploringMoves = emptyList()
                            if (currentPly < currentScript.size) {
                                ChessSoundManager.playMove(state.settings.soundEnabled)
                                currentPly++
                            }
                        },
                        enabled = !practiceDrillMode && currentPly < currentScript.size,
                        modifier = Modifier.testTag("opening_next_button")
                    ) {
                        Text(strings.stepNext)
                        Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = null)
                    }
                }

                // SAN move strip
                if (exploringGame == null) {
                    SanMoveStrip(
                        movesSan = currentScript,
                        currentPly = currentPly,
                        onSelectPly = { ply ->
                            practiceDrillMode = false
                            currentPly = ply
                        }
                    )
                }
            }
        }

        // Move-by-move explanation card
        item {
            val activeStep = if (activeVariationIndex == -1 && currentPly in 1..opening.moveExplanations.size) {
                opening.moveExplanations[currentPly - 1]
            } else null

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (practiceDrillMode) strings.interactivePractice else strings.moveByMove,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Button(
                            onClick = {
                                exploringGame = null
                                exploringMoves = emptyList()
                                practiceDrillMode = !practiceDrillMode
                                drillFeedback = null
                                if (practiceDrillMode) currentPly = 0
                            },
                            modifier = Modifier.testTag("opening_practice_toggle")
                        ) {
                            Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (practiceDrillMode) strings.mainLine else strings.interactivePractice)
                        }
                    }

                    if (practiceDrillMode) {
                        Text(
                            text = drillFeedback ?: strings.tapBoardToExplore,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else if (activeStep != null) {
                        Text(
                            text = "${(currentPly + 1) / 2}${if (currentPly % 2 == 1) "." else "..."} ${activeStep.san}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (isPersian) activeStep.explanationFa else activeStep.explanationEn,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else if (activeVariationIndex >= 0) {
                        val v = opening.variations[activeVariationIndex]
                        Text(
                            text = if (isPersian) v.nameFa else v.nameEn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) v.ideaFa else v.ideaEn,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        Text(
                            text = strings.tapBoardToExplore,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // Variations
        if (opening.variations.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.variations,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    opening.variations.forEachIndexed { idx, v ->
                        ElevatedCard(
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    exploringGame = null
                                    exploringMoves = emptyList()
                                    practiceDrillMode = false
                                    activeVariationIndex = idx
                                    currentPly = v.movesSan.size
                                }
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (isPersian) v.nameFa else v.nameEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = v.movesSan.joinToString(" "),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (isPersian) v.ideaFa else v.ideaEn,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }

        // Strategic Ideas & Plans
        item {
            InfoSectionCard(strings.strategicIdeas, if (isPersian) opening.entity.strategicIdeasFa else opening.entity.strategicIdeasEn)
        }
        item {
            InfoSectionCard(strings.whitePlans, if (isPersian) opening.entity.whitePlansFa else opening.entity.whitePlansEn)
        }
        item {
            InfoSectionCard(strings.blackPlans, if (isPersian) opening.entity.blackPlansFa else opening.entity.blackPlansEn)
        }
        item {
            InfoSectionCard(strings.commonMistakes, if (isPersian) opening.entity.commonMistakesFa else opening.entity.commonMistakesEn)
        }

        // Related Traps
        if (relatedTraps.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.relatedTraps,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    relatedTraps.forEach { tr ->
                        ElevatedCard(
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenTrap(tr.entity.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isPersian) tr.entity.nameFa else tr.entity.nameEn,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isPersian) tr.entity.tacticalIdeaFa else tr.entity.tacticalIdeaEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                DifficultyBadge(tr.difficultyEnum, isPersian)
                            }
                        }
                    }
                }
            }
        }

        // Mark Complete Button
        item {
            val isCompleted = state.progressMap["OPENING:${opening.entity.id}"]?.completed == true
            Button(
                onClick = { onRecordStep(opening.mainLineMoves.size, true) },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isCompleted) strings.lessonCompleted else strings.markCompleted)
            }
        }
    }
}

@Composable
private fun InfoSectionCard(title: String, body: String) {
    ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
