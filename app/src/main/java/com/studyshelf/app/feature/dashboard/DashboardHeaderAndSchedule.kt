package com.studyshelf.app.feature.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.studyshelf.app.core.designsystem.StudyShelfCard
import com.studyshelf.app.core.designsystem.StudyShelfPalette
import com.studyshelf.app.core.util.formatDayMonthPtBr
import com.studyshelf.app.core.util.formatFullPtBr
import com.studyshelf.app.core.util.formatStopwatch
import com.studyshelf.app.core.util.fullPtBr
import com.studyshelf.app.core.util.shortPtBr
import com.studyshelf.app.domain.model.GoalStatus
import com.studyshelf.app.domain.model.StudyGoalWithSubject
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardHeader(
    state: DashboardState,
    isWideTablet: Boolean,
    onOpenPlansClick: () -> Unit,
    onOpenPlanSettings: () -> Unit,
) {
    val plan = state.plan
    val title = plan?.title?.ifBlank { "StudyShelf" } ?: "StudyShelf"
    val subtitle = buildString {
        val sub = plan?.subtitle?.trim().orEmpty()
        if (sub.isNotEmpty()) append(sub)
        plan?.examDate?.let { exam ->
            if (isNotEmpty()) append(" · ")
            append("prova em ${exam.formatFullPtBr()}")
        }
    }

    val daysToExam = plan?.examDate?.let { exam ->
        ChronoUnit.DAYS.between(state.today, exam).coerceAtLeast(0L)
    }

    val goalsProgress = if (state.totalGoalsCount > 0) {
        state.completedGoalsCount.toFloat() / state.totalGoalsCount.toFloat()
    } else {
        0f
    }

    val planCountLabel = if (state.plans.size > 1) {
        "Planos (${state.plans.size})"
    } else {
        "Planos"
    }

    if (isWideTablet) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenPlansClick)
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.displaySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Trocar plano de estudos",
                            tint = StudyShelfPalette.BerryPrimary,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    IconButton(
                        onClick = onOpenPlanSettings,
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Personalizar plano",
                            tint = StudyShelfPalette.InkSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
            }

            Spacer(Modifier.width(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PlanSwitcherPill(
                    label = planCountLabel,
                    onClick = onOpenPlansClick,
                )
                if (daysToExam != null) {
                    CountdownKpiPill(daysToExam = daysToExam)
                }
                GoalsProgressKpiPill(
                    completed = state.completedGoalsCount,
                    total = state.totalGoalsCount,
                    progress = goalsProgress,
                )
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenPlansClick)
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.displaySmall,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Trocar plano de estudos",
                            tint = StudyShelfPalette.BerryPrimary,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    IconButton(
                        onClick = onOpenPlanSettings,
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Personalizar plano",
                            tint = StudyShelfPalette.InkSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PlanSwitcherPill(
                    label = planCountLabel,
                    onClick = onOpenPlansClick,
                )
                if (daysToExam != null) {
                    CountdownKpiPill(daysToExam = daysToExam)
                }
                GoalsProgressKpiPill(
                    completed = state.completedGoalsCount,
                    total = state.totalGoalsCount,
                    progress = goalsProgress,
                )
            }
        }
    }
}

@Composable
private fun PlanSwitcherPill(
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        color = StudyShelfPalette.SurfaceWhite,
        border = BorderStroke(1.dp, StudyShelfPalette.BorderSoft),
        shape = RoundedCornerShape(50),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = StudyShelfPalette.BerryPrimary,
                fontWeight = FontWeight.Bold,
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = StudyShelfPalette.BerryPrimary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun CountdownKpiPill(daysToExam: Long) {
    Surface(
        color = StudyShelfPalette.SurfaceWhite,
        shape = RoundedCornerShape(50),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "$daysToExam",
                style = MaterialTheme.typography.titleMedium,
                color = StudyShelfPalette.BerryPrimary,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = if (daysToExam == 1L) "dia para a prova" else "dias para a prova",
                style = MaterialTheme.typography.labelLarge,
                color = StudyShelfPalette.InkPrimary,
            )
        }
    }
}

@Composable
private fun GoalsProgressKpiPill(
    completed: Int,
    total: Int,
    progress: Float,
) {
    Surface(
        color = StudyShelfPalette.SurfaceWhite,
        shape = RoundedCornerShape(50),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "$completed",
                    style = MaterialTheme.typography.titleMedium,
                    color = StudyShelfPalette.BerryPrimary,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "de $total metas",
                    style = MaterialTheme.typography.labelLarge,
                    color = StudyShelfPalette.InkPrimary,
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .width(64.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = StudyShelfPalette.BerryPrimary,
                trackColor = StudyShelfPalette.DonutTrackEmpty,
            )
        }
    }
}

@Composable
fun WeeklyCalendarStrip(
    weekStartDate: LocalDate,
    today: LocalDate,
    selectedDate: LocalDate,
    datesWithGoals: Set<LocalDate>,
    onSelectDate: (LocalDate) -> Unit,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .clickable(onClick = onPreviousWeek),
            color = StudyShelfPalette.SurfaceWhite,
            shape = CircleShape,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Semana anterior",
                    tint = StudyShelfPalette.BerryPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        (0L..6L).forEach { offset ->
            val date = weekStartDate.plusDays(offset)
            val isSelected = date == selectedDate
            val isToday = date == today
            val hasGoals = date in datesWithGoals

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelectDate(date) },
                color = if (isSelected) StudyShelfPalette.BerryPrimary else StudyShelfPalette.SurfaceWhite,
                border = if (isToday && !isSelected) {
                    BorderStroke(1.5.dp, StudyShelfPalette.BerryPrimary.copy(alpha = 0.6f))
                } else {
                    null
                },
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = date.dayOfWeek.shortPtBr(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) {
                            StudyShelfPalette.SurfaceWhite.copy(alpha = 0.85f)
                        } else {
                            StudyShelfPalette.InkSecondary
                        },
                    )
                    Text(
                        text = "${date.dayOfMonth}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isSelected) StudyShelfPalette.SurfaceWhite else StudyShelfPalette.InkPrimary,
                    )
                    Spacer(Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                when {
                                    isSelected -> StudyShelfPalette.SurfaceWhite.copy(alpha = 0.65f)
                                    hasGoals -> StudyShelfPalette.RoseAccent.copy(alpha = 0.5f)
                                    else -> Color.Transparent
                                }
                            ),
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .clickable(onClick = onNextWeek),
            color = StudyShelfPalette.SurfaceWhite,
            shape = CircleShape,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Próxima semana",
                    tint = StudyShelfPalette.BerryPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
fun SelectedDaySectionHeader(
    state: DashboardState,
    onJumpToTodayClick: () -> Unit,
    onAddGoalClick: () -> Unit,
) {
    val prefix = when (state.selectedDate) {
        state.today -> "Hoje, "
        state.today.plusDays(1) -> "Amanhã, "
        state.today.minusDays(1) -> "Ontem, "
        else -> ""
    }
    val heading = "$prefix${state.selectedDate.dayOfWeek.fullPtBr()}, ${state.selectedDate.formatDayMonthPtBr()}"

    val scheduledCount = state.scheduledGoalsForSelectedDate.size
    val carriedPendingCount = state.carriedOverPendingCount
    val firstGoalNum = state.scheduledGoalsForSelectedDate.firstOrNull()?.goal?.goalNumber

    val subtext = buildString {
        if (firstGoalNum != null) {
            append("Meta $firstGoalNum · ")
        }
        append(
            when (scheduledCount) {
                0 -> "Nenhuma meta no cronograma"
                1 -> "1 meta do cronograma"
                else -> "$scheduledCount metas do cronograma"
            }
        )
        if (carriedPendingCount > 0) {
            append(if (carriedPendingCount == 1) " + 1 pendente" else " + $carriedPendingCount pendentes")
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = heading,
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = subtext,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        Spacer(Modifier.width(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (state.selectedDate != state.today) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onJumpToTodayClick),
                    color = StudyShelfPalette.BlushBackground,
                    border = BorderStroke(1.dp, StudyShelfPalette.BerryPrimary.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = "Hoje",
                        style = MaterialTheme.typography.labelLarge,
                        color = StudyShelfPalette.BerryPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onAddGoalClick),
                color = StudyShelfPalette.SurfaceWhite,
                border = BorderStroke(1.dp, StudyShelfPalette.BorderSoft),
                shape = RoundedCornerShape(50),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Nova meta",
                        tint = StudyShelfPalette.BerryPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Nova meta",
                        style = MaterialTheme.typography.labelLarge,
                        color = StudyShelfPalette.BerryPrimary,
                    )
                }
            }
        }
    }
}

@Composable
fun StudyGoalCard(
    item: StudyGoalWithSubject,
    isActiveSession: Boolean,
    activeElapsedSeconds: Long,
    onStartClick: () -> Unit,
    onEditClick: () -> Unit,
) {
    val goal = item.goal
    val subject = item.subject
    val cardColor = Color(subject.cardColorHex)
    val accentColor = Color(subject.accentColorHex)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onStartClick),
        color = cardColor,
        border = if (isActiveSession) BorderStroke(2.dp, StudyShelfPalette.BerryPrimary) else null,
        shape = RoundedCornerShape(22.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(accentColor),
                    )
                    Text(
                        text = subject.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = StudyShelfPalette.InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    if (goal.status == GoalStatus.PARTIAL) {
                        Surface(
                            color = StudyShelfPalette.PendingBadge,
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = "Pendente · meta ${goal.goalNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = StudyShelfPalette.SurfaceWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            )
                        }
                    } else if (goal.status == GoalStatus.COMPLETED) {
                        Surface(
                            color = StudyShelfPalette.SuccessBg,
                            shape = RoundedCornerShape(50),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = StudyShelfPalette.SuccessGreen,
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = "Concluída",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StudyShelfPalette.SuccessGreen,
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier.size(30.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Editar meta",
                        tint = StudyShelfPalette.InkSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Text(
                text = goal.title,
                style = MaterialTheme.typography.titleLarge,
                color = StudyShelfPalette.InkPrimary,
            )

            if (!goal.pendingNote.isNullOrBlank()) {
                Text(
                    text = "Faltou: ${goal.pendingNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = StudyShelfPalette.BerryPrimary,
                )
            }

            Spacer(Modifier.height(2.dp))

            val pillBg = when {
                isActiveSession -> StudyShelfPalette.BerryPrimary
                goal.status == GoalStatus.COMPLETED -> StudyShelfPalette.SurfaceWhite.copy(alpha = 0.85f)
                else -> StudyShelfPalette.SurfaceWhite
            }
            val pillTextColor = when {
                isActiveSession -> StudyShelfPalette.SurfaceWhite
                goal.status == GoalStatus.COMPLETED -> StudyShelfPalette.SuccessGreen
                else -> StudyShelfPalette.InkPrimary
            }
            val pillText = when {
                isActiveSession -> "Em andamento · ${formatStopwatch(activeElapsedSeconds)}"
                goal.status == GoalStatus.COMPLETED -> "Revisar novamente"
                else -> "Toque para começar"
            }

            Surface(
                color = pillBg,
                shape = RoundedCornerShape(50),
            ) {
                Text(
                    text = pillText,
                    style = MaterialTheme.typography.labelMedium,
                    color = pillTextColor,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                )
            }
        }
    }
}

@Composable
fun EmptyDayGoalsCard(
    onAddGoalClick: () -> Unit,
) {
    StudyShelfCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = StudyShelfPalette.SurfaceWhite,
        cornerRadius = 22.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Dia livre por enquanto",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "Nenhuma meta agendada para esta data. Adicione um tópico de estudo para começar a cronometrar.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(2.dp))
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onAddGoalClick),
                color = StudyShelfPalette.BerryPrimary,
                shape = RoundedCornerShape(50),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = StudyShelfPalette.SurfaceWhite,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Adicionar meta para este dia",
                        style = MaterialTheme.typography.labelLarge,
                        color = StudyShelfPalette.SurfaceWhite,
                    )
                }
            }
        }
    }
}
