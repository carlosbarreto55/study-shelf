package com.studyshelf.app.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.studyshelf.app.core.designsystem.StudyShelfCard
import com.studyshelf.app.core.designsystem.StudyShelfPalette
import com.studyshelf.app.core.designsystem.StudyShelfProgressRing
import com.studyshelf.app.core.util.formatFullPtBr
import com.studyshelf.app.core.util.formatMinutesLabel
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun OnboardingLivePreviewPane(
    state: OnboardingState,
    modifier: Modifier = Modifier,
) {
    val displayTitle = state.planTitle.trim().ifEmpty { "Seu Plano de Estudos" }
    val displaySubtitle = buildString {
        val sub = state.planSubtitle.trim()
        if (sub.isNotEmpty()) append(sub)
        if (state.hasExamDate) {
            if (isNotEmpty()) append(" · ")
            append("prova em ${state.examDate.formatFullPtBr()}")
        }
    }.ifEmpty { "100% personalizável no seu ritmo" }

    val daysRemaining = if (state.hasExamDate) {
        ChronoUnit.DAYS.between(state.today, state.examDate).coerceAtLeast(0L)
    } else {
        null
    }

    val dailyLabel = formatMinutesLabel(state.dailyTargetMinutes)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Mini header preview
        StudyShelfCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = StudyShelfPalette.SurfaceWhite,
            cornerRadius = 22.dp,
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "PRÉVIA DO SEU PAINEL",
                    style = MaterialTheme.typography.labelSmall,
                    color = StudyShelfPalette.RoseAccent,
                    letterSpacing = 1.sp,
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = displayTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = displaySubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (daysRemaining != null) {
                        PreviewKpiPill(
                            highlight = "$daysRemaining",
                            label = if (daysRemaining == 1L) "dia para a prova" else "dias para a prova",
                        )
                    }
                    PreviewKpiPill(
                        highlight = "${state.draftGoals.size}",
                        label = if (state.draftGoals.size == 1) "meta inicial" else "metas iniciais",
                    )
                }
            }
        }

        // Pink daily target ring preview matching main screen right panel
        StudyShelfCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = StudyShelfPalette.TimerCardPink,
            cornerRadius = 24.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StudyShelfProgressRing(
                    progress = 0f,
                    size = 152.dp,
                    strokeWidth = 13.dp,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Estudado hoje",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudyShelfPalette.InkSecondary,
                        )
                        Text(
                            text = "0min",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "de $dailyLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudyShelfPalette.InkSecondary,
                        )
                    }
                }

                Text(
                    text = "Faltam $dailyLabel para sua meta de hoje",
                    style = MaterialTheme.typography.titleSmall,
                    color = StudyShelfPalette.BerryPrimary,
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = StudyShelfPalette.SurfaceWhite,
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(
                        text = if (state.selectedDaysOfWeek.isEmpty()) {
                            "Selecione seus dias de estudo"
                        } else {
                            "Rotina configurada para ${state.selectedDaysOfWeek.size} dias por semana"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    )
                }
            }
        }

        // Preview of subjects / goals pastel cards
        StudyShelfCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = StudyShelfPalette.SurfaceWhite,
            cornerRadius = 22.dp,
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = if (state.draftGoals.isNotEmpty()) {
                        "Suas metas iniciais"
                    } else {
                        "Suas matérias (${state.draftSubjects.size})"
                    },
                    style = MaterialTheme.typography.titleSmall,
                )

                if (state.draftGoals.isNotEmpty()) {
                    state.draftGoals.take(3).forEachIndexed { idx, goal ->
                        val subject = state.draftSubjects.find { it.tempId == goal.subjectTempId }
                        if (subject != null) {
                            MiniPastelPreviewCard(
                                subjectName = subject.name,
                                title = goal.title,
                                badge = "Meta ${idx + 1}",
                                cardColor = subject.palette.cardColor,
                                accentColor = subject.palette.accentColor,
                            )
                        }
                    }
                    if (state.draftGoals.size > 3) {
                        Text(
                            text = "+${state.draftGoals.size - 3} metas cadastradas",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudyShelfPalette.InkSecondary,
                        )
                    }
                } else if (state.draftSubjects.isNotEmpty()) {
                    state.draftSubjects.take(3).forEach { subject ->
                        MiniPastelPreviewCard(
                            subjectName = subject.name,
                            title = "Pronta para receber metas",
                            badge = null,
                            cardColor = subject.palette.cardColor,
                            accentColor = subject.palette.accentColor,
                        )
                    }
                    if (state.draftSubjects.size > 3) {
                        Text(
                            text = "+${state.draftSubjects.size - 3} matérias",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudyShelfPalette.InkSecondary,
                        )
                    }
                } else {
                    Text(
                        text = "Conforme você adicionar matérias e metas, seus cartões coloridos aparecerão aqui.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StudyShelfPalette.InkSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewKpiPill(
    highlight: String,
    label: String,
) {
    Surface(
        color = StudyShelfPalette.BlushBackground,
        shape = RoundedCornerShape(50),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = highlight,
                style = MaterialTheme.typography.labelLarge,
                color = StudyShelfPalette.BerryPrimary,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = StudyShelfPalette.InkPrimary,
            )
        }
    }
}

@Composable
private fun MiniPastelPreviewCard(
    subjectName: String,
    title: String,
    badge: String?,
    cardColor: androidx.compose.ui.graphics.Color,
    accentColor: androidx.compose.ui.graphics.Color,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = cardColor,
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                )
                Text(
                    text = subjectName,
                    style = MaterialTheme.typography.labelMedium,
                    color = StudyShelfPalette.InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (badge != null) {
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = StudyShelfPalette.BerryPrimary,
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
