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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import com.studyshelf.app.core.designsystem.DonutSlice
import com.studyshelf.app.core.designsystem.StudyShelfCard
import com.studyshelf.app.core.designsystem.StudyShelfDonutChart
import com.studyshelf.app.core.designsystem.StudyShelfPalette
import com.studyshelf.app.core.util.formatDurationShort
import com.studyshelf.app.domain.model.SummaryPeriod

@Composable
fun DashboardSummarySection(
    state: DashboardState,
    isWideTablet: Boolean,
    onSelectPeriod: (SummaryPeriod) -> Unit,
    onOpenQuestionLog: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Resumo",
                style = MaterialTheme.typography.headlineMedium,
            )

            Surface(
                color = StudyShelfPalette.SurfaceWhite,
                shape = RoundedCornerShape(50),
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    listOf(
                        SummaryPeriod.DAY to "Dia",
                        SummaryPeriod.WEEK to "Semana",
                        SummaryPeriod.ALL_PLAN to "Plano todo",
                    ).forEach { (period, label) ->
                        val selected = state.summaryPeriod == period
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onSelectPeriod(period) },
                            color = if (selected) StudyShelfPalette.BerryPrimary else Color.Transparent,
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) StudyShelfPalette.SurfaceWhite else StudyShelfPalette.InkSecondary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }
        }

        if (isWideTablet) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.Top,
            ) {
                StudyTimeBySubjectCard(
                    state = state,
                    modifier = Modifier.weight(1f),
                )
                QuestionsSummaryCard(
                    state = state,
                    onOpenQuestionLog = onOpenQuestionLog,
                    modifier = Modifier.weight(1f),
                )
            }
        } else {
            StudyTimeBySubjectCard(
                state = state,
                modifier = Modifier.fillMaxWidth(),
            )
            QuestionsSummaryCard(
                state = state,
                onOpenQuestionLog = onOpenQuestionLog,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudyTimeBySubjectCard(
    state: DashboardState,
    modifier: Modifier = Modifier,
) {
    val totalSeconds = state.summaryTotalStudySeconds
    val periodLabel = when (state.summaryPeriod) {
        SummaryPeriod.DAY -> "neste dia"
        SummaryPeriod.WEEK -> "nesta semana"
        SummaryPeriod.ALL_PLAN -> "no plano"
    }
    val timeDonutSlices = state.subjectTimeSlices
        .filter { it.durationSeconds > 0L }
        .map {
            DonutSlice(
                value = it.durationSeconds.toFloat(),
                color = Color(it.subject.accentColorHex),
            )
        }

    StudyShelfCard(
        modifier = modifier,
        containerColor = StudyShelfPalette.SurfaceWhite,
        cornerRadius = 22.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text(
                text = "Tempo e questões por matéria",
                style = MaterialTheme.typography.titleLarge,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(22.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StudyShelfDonutChart(
                    slices = timeDonutSlices,
                    size = 144.dp,
                    strokeWidth = 22.dp,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = formatDurationShort(totalSeconds),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        if (totalSeconds > 0L) {
                            Text(
                                text = "total",
                                style = MaterialTheme.typography.labelSmall,
                                color = StudyShelfPalette.InkSecondary,
                            )
                        }
                    }
                }

                if (state.subjectTimeSlices.isEmpty()) {
                    Text(
                        text = "Nenhuma sessão registrada $periodLabel ainda. O gráfico enche conforme você estuda.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StudyShelfPalette.InkSecondary,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        state.subjectTimeSlices.forEach { slice ->
                            val fraction = if (totalSeconds > 0L) {
                                slice.durationSeconds.toFloat() / totalSeconds.toFloat()
                            } else {
                                0f
                            }
                            val pct = (fraction * 100f).toInt()
                            val accentColor = Color(slice.subject.accentColorHex)
                            val q = slice.questionSummary

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(accentColor),
                                        )
                                        Text(
                                            text = slice.subject.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Text(
                                        text = "${formatDurationShort(slice.durationSeconds)} · $pct%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = StudyShelfPalette.InkSecondary,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { fraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = accentColor,
                                    trackColor = Color(slice.subject.cardColorHex),
                                )
                                if (q.totalCount > 0) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            text = if (q.totalCount == 1) "1 questão" else "${q.totalCount} questões",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StudyShelfPalette.InkPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = "·",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StudyShelfPalette.InkMuted,
                                        )
                                        Text(
                                            text = "${q.correctCount}✓",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StudyShelfPalette.SuccessGreen,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = "${q.wrongCount}✕",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StudyShelfPalette.ErrorRose,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        q.accuracyPercent?.let { accuracy ->
                                            Text(
                                                text = "($accuracy%)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = StudyShelfPalette.InkSecondary,
                                            )
                                        }
                                    }
                                } else {
                                    Text(
                                        text = "0 questões feitas",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StudyShelfPalette.InkMuted,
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

@Composable
private fun QuestionsSummaryCard(
    state: DashboardState,
    onOpenQuestionLog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val summary = state.questionSummary

    StudyShelfCard(
        modifier = modifier,
        containerColor = StudyShelfPalette.SurfaceWhite,
        cornerRadius = 22.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Questões",
                    style = MaterialTheme.typography.titleLarge,
                )
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onOpenQuestionLog),
                    color = StudyShelfPalette.BlushBackground,
                    border = BorderStroke(1.dp, StudyShelfPalette.BorderSoft),
                    shape = RoundedCornerShape(50),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Registrar questões",
                            tint = StudyShelfPalette.BerryPrimary,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "Registrar",
                            style = MaterialTheme.typography.labelMedium,
                            color = StudyShelfPalette.BerryPrimary,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(22.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StudyShelfDonutChart(
                    slices = if (summary.totalCount > 0) {
                        listOf(
                            DonutSlice(summary.correctCount.toFloat(), StudyShelfPalette.SuccessGreen),
                            DonutSlice(summary.wrongCount.toFloat(), StudyShelfPalette.ErrorRose),
                        )
                    } else {
                        emptyList()
                    },
                    size = 144.dp,
                    strokeWidth = 22.dp,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = summary.accuracyPercent?.let { "$it%" } ?: "—",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        if (summary.accuracyPercent != null) {
                            Text(
                                text = "acertos",
                                style = MaterialTheme.typography.labelSmall,
                                color = StudyShelfPalette.InkSecondary,
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        QuestionCounterColumn(
                            value = "${summary.totalCount}",
                            label = "feitas",
                            color = StudyShelfPalette.InkPrimary,
                        )
                        QuestionCounterColumn(
                            value = "${summary.correctCount}",
                            label = "acertos",
                            color = StudyShelfPalette.SuccessGreen,
                        )
                        QuestionCounterColumn(
                            value = "${summary.wrongCount}",
                            label = "erros",
                            color = StudyShelfPalette.ErrorRose,
                        )
                    }

                    Text(
                        text = if (summary.totalCount == 0) {
                            "Registre questões ao finalizar uma sessão ou toque em + Registrar."
                        } else {
                            "Aproveitamento de ${summary.accuracyPercent ?: 0}% neste período."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = StudyShelfPalette.InkSecondary,
                    )
                }
            }

            if (state.questionBreakdownBySubject.isNotEmpty()) {
                HorizontalDivider(color = StudyShelfPalette.BorderSoft)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.questionBreakdownBySubject.take(4).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(row.accentColorHex)),
                                )
                                Text(
                                    text = row.subjectName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = StudyShelfPalette.InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = "${row.totalCount} feitas · ${row.correctCount}✓ · ${row.wrongCount}✕",
                                style = MaterialTheme.typography.labelSmall,
                                color = StudyShelfPalette.InkSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestionCounterColumn(
    value: String,
    label: String,
    color: Color,
) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = color,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(Modifier.height(1.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = StudyShelfPalette.InkSecondary,
        )
    }
}
