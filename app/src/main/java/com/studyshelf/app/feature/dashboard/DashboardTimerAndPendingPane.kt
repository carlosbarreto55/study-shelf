package com.studyshelf.app.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.studyshelf.app.core.designsystem.StudyShelfCard
import com.studyshelf.app.core.designsystem.StudyShelfPalette
import com.studyshelf.app.core.designsystem.StudyShelfProgressRing
import com.studyshelf.app.core.util.formatDurationShort
import com.studyshelf.app.core.util.formatMinutesLabel
import com.studyshelf.app.core.util.formatStopwatch
import com.studyshelf.app.domain.model.StudyGoalWithSubject

@Composable
fun DailyGoalTimerCard(
    state: DashboardState,
    onAdjustDailyTarget: (Int) -> Unit,
    onTogglePause: () -> Unit,
    onRequestFinish: () -> Unit,
    onDiscardSession: () -> Unit,
) {
    val studiedLabel = formatDurationShort(state.effectiveStudiedSecondsForSelectedDate)
    val targetLabel = formatMinutesLabel(state.dailyTargetMinutes)
    val remainingSeconds = state.remainingSecondsForDailyTarget
    val remainingLabel = formatDurationShort(remainingSeconds)
    val isToday = state.selectedDate == state.today

    StudyShelfCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = StudyShelfPalette.TimerCardPink,
        cornerRadius = 24.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            StudyShelfProgressRing(
                progress = state.dailyProgressFraction,
                size = 180.dp,
                strokeWidth = 14.dp,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isToday) "Estudado hoje" else "Estudado no dia",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudyShelfPalette.BerryPrimary,
                    )
                    Text(
                        text = studiedLabel,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "de $targetLabel",
                        style = MaterialTheme.typography.labelMedium,
                        color = StudyShelfPalette.InkSecondary,
                    )
                }
            }

            if (remainingSeconds > 0L) {
                val remainingText = buildAnnotatedString {
                    append("Faltam ")
                    withStyle(
                        SpanStyle(
                            color = StudyShelfPalette.BerryPrimary,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    ) {
                        append(remainingLabel)
                    }
                    append(if (isToday) " para sua meta de hoje" else " para a meta deste dia")
                }
                Text(
                    text = remainingText,
                    style = MaterialTheme.typography.titleSmall,
                    color = StudyShelfPalette.InkPrimary,
                    textAlign = TextAlign.Center,
                )
            } else {
                Text(
                    text = if (isToday) "Meta de hoje alcançada!" else "Meta deste dia alcançada!",
                    style = MaterialTheme.typography.titleSmall,
                    color = StudyShelfPalette.SuccessGreen,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Meta diária",
                    style = MaterialTheme.typography.labelLarge,
                    color = StudyShelfPalette.BerryPrimary,
                )
                TargetStepperCircle(
                    symbol = "−",
                    enabled = state.dailyTargetMinutes > 30,
                    onClick = { onAdjustDailyTarget(-30) },
                )
                Text(
                    text = targetLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = StudyShelfPalette.InkPrimary,
                )
                TargetStepperCircle(
                    symbol = "+",
                    enabled = state.dailyTargetMinutes < 16 * 60,
                    onClick = { onAdjustDailyTarget(30) },
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = StudyShelfPalette.SurfaceWhite,
                shape = RoundedCornerShape(18.dp),
            ) {
                val active = state.activeSession
                if (active == null) {
                    Text(
                        text = "Toque numa meta para começar a contar o tempo da sessão.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StudyShelfPalette.InkSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                    )
                } else {
                    ActiveSessionControlContent(
                        active = active,
                        onTogglePause = onTogglePause,
                        onRequestFinish = onRequestFinish,
                        onDiscardSession = onDiscardSession,
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveSessionControlContent(
    active: ActiveStudySession,
    onTogglePause: () -> Unit,
    onRequestFinish: () -> Unit,
    onDiscardSession: () -> Unit,
) {
    val subject = active.goalWithSubject.subject
    val goal = active.goalWithSubject.goal

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color(subject.accentColorHex)),
            )
            Text(
                text = subject.name,
                style = MaterialTheme.typography.labelMedium,
                color = StudyShelfPalette.InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (active.isPaused) {
                Surface(
                    color = StudyShelfPalette.BlushBackground,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = "Pausada",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudyShelfPalette.BerryPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
        }

        Text(
            text = goal.title,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Text(
            text = formatStopwatch(active.displayedElapsedSeconds),
            style = MaterialTheme.typography.displaySmall.copy(
                fontFeatureSettings = "tnum",
                letterSpacing = 1.sp,
            ),
            color = StudyShelfPalette.BerryPrimary,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onTogglePause,
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = if (active.isPaused) "Retomar" else "Pausar",
                    style = MaterialTheme.typography.labelLarge,
                    color = StudyShelfPalette.InkPrimary,
                )
            }
            Button(
                onClick = onRequestFinish,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StudyShelfPalette.BerryPrimary,
                    contentColor = StudyShelfPalette.SurfaceWhite,
                ),
                modifier = Modifier.weight(1.2f),
            ) {
                Text(
                    text = "Finalizar sessão",
                    style = MaterialTheme.typography.labelLarge,
                    color = StudyShelfPalette.SurfaceWhite,
                )
            }
        }

        TextButton(
            onClick = onDiscardSession,
            modifier = Modifier.height(32.dp),
        ) {
            Text(
                text = "Descartar sessão",
                style = MaterialTheme.typography.labelSmall,
                color = StudyShelfPalette.InkMuted,
            )
        }
    }
}

@Composable
private fun TargetStepperCircle(
    symbol: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        color = if (enabled) StudyShelfPalette.SurfaceWhite else StudyShelfPalette.SurfaceWhite.copy(alpha = 0.5f),
        shape = CircleShape,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = symbol,
                style = MaterialTheme.typography.titleMedium,
                color = if (enabled) StudyShelfPalette.BerryPrimary else StudyShelfPalette.InkMuted,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun PendingCarryOverCard(
    pendingGoals: List<StudyGoalWithSubject>,
    activeGoalId: Long?,
    onResumeGoal: (StudyGoalWithSubject) -> Unit,
) {
    StudyShelfCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = StudyShelfPalette.SurfaceWhite,
        cornerRadius = 22.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Ficou faltando",
                    style = MaterialTheme.typography.titleLarge,
                )
                if (pendingGoals.isNotEmpty()) {
                    Surface(
                        color = StudyShelfPalette.ErrorBg,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = "${pendingGoals.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = StudyShelfPalette.BerryPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            if (pendingGoals.isEmpty()) {
                Text(
                    text = "Nada pendente por enquanto. Quando você marcar \"Faltou algo\" numa meta, ela aparece aqui.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StudyShelfPalette.InkSecondary,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    pendingGoals.forEach { item ->
                        val isRunning = activeGoalId == item.goal.id
                        Surface(
                            color = Color(item.subject.cardColorHex),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(Color(item.subject.accentColorHex)),
                                        )
                                        Text(
                                            text = "${item.subject.name} · meta ${item.goal.goalNumber}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StudyShelfPalette.InkSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Text(
                                        text = item.goal.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (!item.goal.pendingNote.isNullOrBlank()) {
                                        Text(
                                            text = item.goal.pendingNote,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = StudyShelfPalette.BerryPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }

                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { onResumeGoal(item) },
                                    color = if (isRunning) StudyShelfPalette.BerryPrimary else StudyShelfPalette.SurfaceWhite,
                                    shape = RoundedCornerShape(50),
                                ) {
                                    Text(
                                        text = if (isRunning) "Ativa" else "Retomar",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isRunning) StudyShelfPalette.SurfaceWhite else StudyShelfPalette.BerryPrimary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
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
