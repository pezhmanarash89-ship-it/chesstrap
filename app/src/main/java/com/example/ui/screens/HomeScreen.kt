package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.ui.AcademyUiState
import com.example.ui.board.ChessBoardView
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.EcoBadge
import com.example.ui.components.buildBoardStateAtMoves
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.ForestGreenPrimary
import java.time.LocalDate

@Composable
fun HomeScreen(
    state: AcademyUiState,
    strings: AppStrings,
    onOpenOpening: (String) -> Unit,
    onOpenTrap: (String) -> Unit,
    onNavigateOpenings: () -> Unit,
    onNavigateTraps: () -> Unit,
    onNavigatePractice: () -> Unit,
    onNavigateProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPersian = state.settings.language == AppLanguage.PERSIAN
    val openings = state.openings
    val traps = state.traps

    val dailyOpening = remember(openings) {
        if (openings.isEmpty()) null
        else openings[LocalDate.now().dayOfYear % openings.size]
    }
    val featuredOpening = remember(openings) {
        openings.firstOrNull { it.entity.isFeatured } ?: openings.firstOrNull()
    }
    val featuredTrap = remember(traps) {
        traps.firstOrNull { it.entity.isClassical } ?: traps.firstOrNull()
    }
    val lastRecent = state.recentHistory.firstOrNull()

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("home_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = ForestGreenPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box {
                    Image(
                        painter = painterResource(id = R.drawable.img_academy_hero_1797198219024),
                        contentDescription = strings.appTitle,
                        contentScale = ContentScale.Crop,
                        alpha = 0.25f,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        ForestGreenPrimary.copy(alpha = 0.78f),
                                        ForestGreenDark.copy(alpha = 0.94f)
                                    )
                                )
                            )
                    )
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_app_icon_fg_1797198218678),
                                contentDescription = strings.appTitle,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Column {
                                Text(
                                    text = strings.appTitle,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.offlineBadge,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFD7ECD1)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = strings.welcomeTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.welcomeBody,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFE7EFE2)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                when {
                                    lastRecent?.itemType == "OPENING" -> onOpenOpening(lastRecent.itemId)
                                    lastRecent?.itemType == "TRAP" -> onOpenTrap(lastRecent.itemId)
                                    featuredOpening != null -> onOpenOpening(featuredOpening.entity.id)
                                    else -> onNavigateOpenings()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFEDEED1),
                                contentColor = ForestGreenDark
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("continue_learning_button")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (lastRecent != null) {
                                    val title = if (isPersian) lastRecent.titleFa else lastRecent.titleEn
                                    "${strings.continueLearning}: $title"
                                } else {
                                    strings.continueLearning
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Quick Access Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.quickAccess,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickAccessTile(
                        title = strings.navOpenings,
                        subtitle = "${state.openings.size} ${strings.openingsCountLabel}",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        onClick = onNavigateOpenings,
                        modifier = Modifier.weight(1f).testTag("quick_openings")
                    )
                    QuickAccessTile(
                        title = strings.navTraps,
                        subtitle = "${state.traps.size} ${strings.trapsCountLabel}",
                        icon = Icons.Default.Bolt,
                        onClick = onNavigateTraps,
                        modifier = Modifier.weight(1f).testTag("quick_traps")
                    )
                    QuickAccessTile(
                        title = strings.navPractice,
                        subtitle = strings.practiceNow,
                        icon = Icons.Default.School,
                        onClick = onNavigatePractice,
                        modifier = Modifier.weight(1f).testTag("quick_practice")
                    )
                }
            }
        }

        // Progress Summary Card
        item {
            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onNavigateProgress)
                    .testTag("home_progress_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.progressSummary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${state.stats.streakDays} ${strings.daysUnit}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { state.stats.overallProgressPercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${strings.completedOpenings}: ${state.stats.completedOpenings}/${state.stats.totalOpenings}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${strings.studiedTraps}: ${state.stats.studiedTraps}/${state.stats.totalTraps}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Daily Chess Lesson
        if (dailyOpening != null) {
            item {
                val boardPreview = remember(dailyOpening.entity.id) {
                    buildBoardStateAtMoves(dailyOpening.mainLineMoves, dailyOpening.mainLineMoves.size)
                }
                ElevatedCard(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenOpening(dailyOpening.entity.id) }
                        .testTag("daily_lesson_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ChessBoardView(
                            boardState = boardPreview.state,
                            lastMove = boardPreview.lastMove,
                            boardTheme = state.settings.boardTheme,
                            pieceStyle = state.settings.pieceStyle,
                            interactive = false,
                            animationsEnabled = false,
                            modifier = Modifier.size(104.dp)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = strings.dailyLesson,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = if (isPersian) dailyOpening.entity.nameFa else dailyOpening.entity.nameEn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPersian) dailyOpening.entity.strategicIdeasFa else dailyOpening.entity.strategicIdeasEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                EcoBadge(dailyOpening.entity.eco)
                                DifficultyBadge(dailyOpening.difficultyEnum, isPersian)
                            }
                        }
                    }
                }
            }
        }

        // Featured Opening + Featured Trap
        if (featuredOpening != null) {
            item {
                FeaturedOpeningCard(
                    label = strings.featuredOpening,
                    title = if (isPersian) featuredOpening.entity.nameFa else featuredOpening.entity.nameEn,
                    subtitle = if (isPersian) featuredOpening.entity.strategicIdeasFa else featuredOpening.entity.strategicIdeasEn,
                    eco = featuredOpening.entity.eco,
                    actionLabel = strings.startLesson,
                    onClick = { onOpenOpening(featuredOpening.entity.id) }
                )
            }
        }

        if (featuredTrap != null) {
            item {
                FeaturedOpeningCard(
                    label = strings.featuredTrap,
                    title = if (isPersian) featuredTrap.entity.nameFa else featuredTrap.entity.nameEn,
                    subtitle = if (isPersian) featuredTrap.entity.tacticalIdeaFa else featuredTrap.entity.tacticalIdeaEn,
                    eco = if (isPersian) featuredTrap.entity.relatedOpeningFa else featuredTrap.entity.relatedOpeningEn,
                    actionLabel = strings.studyTrap,
                    onClick = { onOpenTrap(featuredTrap.entity.id) }
                )
            }
        }
    }
}

@Composable
private fun QuickAccessTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(8.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FeaturedOpeningCard(
    label: String,
    title: String,
    subtitle: String,
    eco: String,
    actionLabel: String,
    onClick: () -> Unit
) {
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                EcoBadge(eco)
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
