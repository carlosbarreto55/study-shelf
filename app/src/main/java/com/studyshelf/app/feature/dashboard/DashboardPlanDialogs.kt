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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.studyshelf.app.core.designsystem.StudyShelfPalette
import com.studyshelf.app.core.util.WeekDaysSundayFirst
import com.studyshelf.app.core.util.formatFullPtBr
import com.studyshelf.app.core.util.formatMinutesLabel
import com.studyshelf.app.core.util.shortPtBr
import com.studyshelf.app.domain.model.StudyPlan
import com.studyshelf.app.feature.onboarding.StudyShelfDatePickerDialog
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun StudyPlansDialog(
    plans: List<StudyPlan>,
    activePlanId: Long?,
    today: LocalDate,
    onIntent: (DashboardIntent) -> Unit,
    onCreateNewPlan: () -> Unit,
) {
    var confirmingDeletePlanId by remember { mutableStateOf<Long?>(null) }

    Dialog(
        onDismissRequest = { onIntent(DashboardIntent.DismissPlansDialog) },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(horizontal = 16.dp),
            color = StudyShelfPalette.SurfaceWhite,
            shape = RoundedCornerShape(26.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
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
                            text = "Planos de estudo",
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Text(
                            text = "Alterne entre seus planos ou crie um novo com matérias e metas próprias.",
                            style = MaterialTheme.typography.bodySmall,
                            color = StudyShelfPalette.InkSecondary,
                        )
                    }
                    IconButton(onClick = { onIntent(DashboardIntent.DismissPlansDialog) }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Fechar",
                            tint = StudyShelfPalette.InkSecondary,
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    plans.forEach { plan ->
                        val isActive = plan.id == activePlanId
                        val isConfirmingDelete = confirmingDeletePlanId == plan.id
                        val daysToExam = plan.examDate?.let { exam ->
                            ChronoUnit.DAYS.between(today, exam).coerceAtLeast(0L)
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    confirmingDeletePlanId = null
                                    onIntent(DashboardIntent.SelectPlan(plan.id))
                                },
                            color = if (isActive) StudyShelfPalette.BlushBackground else StudyShelfPalette.SurfaceSoft,
                            border = BorderStroke(
                                width = if (isActive) 2.dp else 1.dp,
                                color = if (isActive) StudyShelfPalette.BerryPrimary else StudyShelfPalette.BorderSoft,
                            ),
                            shape = RoundedCornerShape(18.dp),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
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
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text(
                                                text = plan.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false),
                                            )
                                            if (isActive) {
                                                Surface(
                                                    color = StudyShelfPalette.BerryPrimary,
                                                    shape = RoundedCornerShape(50),
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Check,
                                                            contentDescription = null,
                                                            tint = StudyShelfPalette.SurfaceWhite,
                                                            modifier = Modifier.size(11.dp),
                                                        )
                                                        Text(
                                                            text = "Ativo",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = StudyShelfPalette.SurfaceWhite,
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        val metaLine = buildString {
                                            if (plan.subtitle.isNotBlank()) {
                                                append(plan.subtitle.trim())
                                                append(" · ")
                                            }
                                            append("Meta ${formatMinutesLabel(plan.defaultDailyTargetMinutes)}/dia")
                                            if (daysToExam != null) {
                                                append(" · ")
                                                append(if (daysToExam == 1L) "1 dia" else "$daysToExam dias")
                                            }
                                        }
                                        Text(
                                            text = metaLine,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = StudyShelfPalette.InkSecondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                confirmingDeletePlanId = null
                                                onIntent(DashboardIntent.OpenEditPlanDialog(plan))
                                            },
                                            modifier = Modifier.size(34.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "Editar plano",
                                                tint = StudyShelfPalette.InkSecondary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        if (plans.size > 1) {
                                            IconButton(
                                                onClick = {
                                                    confirmingDeletePlanId = if (isConfirmingDelete) null else plan.id
                                                },
                                                modifier = Modifier.size(34.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Delete,
                                                    contentDescription = "Excluir plano",
                                                    tint = StudyShelfPalette.ErrorRose,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                    }
                                }

                                if (isConfirmingDelete) {
                                    Surface(
                                        color = StudyShelfPalette.ErrorBg,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "Excluir plano e seus registros?",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = StudyShelfPalette.ErrorRose,
                                                modifier = Modifier.weight(1f),
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                TextButton(onClick = { confirmingDeletePlanId = null }) {
                                                    Text("Não", color = StudyShelfPalette.InkSecondary)
                                                }
                                                TextButton(
                                                    onClick = {
                                                        confirmingDeletePlanId = null
                                                        onIntent(DashboardIntent.DeletePlan(plan.id))
                                                    },
                                                ) {
                                                    Text(
                                                        text = "Excluir",
                                                        color = StudyShelfPalette.ErrorRose,
                                                        fontWeight = FontWeight.Bold,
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

                Button(
                    onClick = onCreateNewPlan,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudyShelfPalette.BerryPrimary,
                        contentColor = StudyShelfPalette.SurfaceWhite,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Novo plano de estudos",
                        style = MaterialTheme.typography.titleSmall,
                        color = StudyShelfPalette.SurfaceWhite,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlanEditorDialog(
    dialogState: PlanEditorDialogState,
    today: LocalDate,
    onIntent: (DashboardIntent) -> Unit,
) {
    var showDatePicker by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { onIntent(DashboardIntent.DismissPlanEditor) },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(horizontal = 16.dp),
            color = StudyShelfPalette.SurfaceWhite,
            shape = RoundedCornerShape(26.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = "Editar plano",
                    style = MaterialTheme.typography.headlineSmall,
                )

                OutlinedTextField(
                    value = dialogState.title,
                    onValueChange = { onIntent(DashboardIntent.UpdatePlanEditorTitle(it)) },
                    label = { Text("Nome do plano *") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = planDialogTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = dialogState.subtitle,
                    onValueChange = { onIntent(DashboardIntent.UpdatePlanEditorSubtitle(it)) },
                    label = { Text("Descrição ou fase (opcional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = planDialogTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )

                Surface(
                    color = StudyShelfPalette.BlushBackground,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Data da prova / prazo final",
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.weight(1f),
                            )
                            Switch(
                                checked = dialogState.hasExamDate,
                                onCheckedChange = { onIntent(DashboardIntent.TogglePlanEditorHasExamDate(it)) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = StudyShelfPalette.SurfaceWhite,
                                    checkedTrackColor = StudyShelfPalette.BerryPrimary,
                                    uncheckedTrackColor = StudyShelfPalette.BorderSoft,
                                ),
                            )
                        }

                        if (dialogState.hasExamDate) {
                            OutlinedButton(
                                onClick = { showDatePicker = true },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, StudyShelfPalette.BorderSoft),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = StudyShelfPalette.SurfaceWhite,
                                    contentColor = StudyShelfPalette.InkPrimary,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DateRange,
                                    contentDescription = null,
                                    tint = StudyShelfPalette.BerryPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = dialogState.examDate.formatFullPtBr(),
                                    style = MaterialTheme.typography.titleSmall,
                                )
                            }
                        }
                    }
                }

                // Default daily target stepper
                Surface(
                    color = StudyShelfPalette.TimerCardPink,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Meta diária padrão",
                            style = MaterialTheme.typography.labelLarge,
                            color = StudyShelfPalette.BerryPrimary,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            PlanTargetStepCircle(
                                symbol = "−",
                                enabled = dialogState.defaultDailyTargetMinutes > 30,
                                onClick = { onIntent(DashboardIntent.AdjustPlanEditorDailyTarget(-30)) },
                            )
                            Text(
                                text = formatMinutesLabel(dialogState.defaultDailyTargetMinutes),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            PlanTargetStepCircle(
                                symbol = "+",
                                enabled = dialogState.defaultDailyTargetMinutes < 16 * 60,
                                onClick = { onIntent(DashboardIntent.AdjustPlanEditorDailyTarget(30)) },
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Dias de estudo",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        WeekDaysSundayFirst.forEach { day ->
                            val selected = day in dialogState.selectedDaysOfWeek
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onIntent(DashboardIntent.TogglePlanEditorDayOfWeek(day)) },
                                color = if (selected) StudyShelfPalette.BerryPrimary else StudyShelfPalette.BlushBackground,
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Text(
                                    text = day.shortPtBr(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) StudyShelfPalette.SurfaceWhite else StudyShelfPalette.InkPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }

                if (dialogState.error != null) {
                    Text(
                        text = dialogState.error,
                        style = MaterialTheme.typography.labelMedium,
                        color = StudyShelfPalette.ErrorRose,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = { onIntent(DashboardIntent.DismissPlanEditor) }) {
                        Text("Cancelar", color = StudyShelfPalette.InkSecondary)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onIntent(DashboardIntent.SavePlanEditor) },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudyShelfPalette.BerryPrimary,
                            contentColor = StudyShelfPalette.SurfaceWhite,
                        ),
                    ) {
                        Text("Salvar plano")
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        StudyShelfDatePickerDialog(
            initialDate = dialogState.examDate.takeIf { dialogState.hasExamDate } ?: today.plusDays(60),
            onDismiss = { showDatePicker = false },
            onConfirm = { date ->
                onIntent(DashboardIntent.SelectPlanEditorExamDate(date))
                showDatePicker = false
            },
        )
    }
}

@Composable
private fun PlanTargetStepCircle(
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
private fun planDialogTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = StudyShelfPalette.BerryPrimary,
    unfocusedBorderColor = StudyShelfPalette.BorderSoft,
    focusedLabelColor = StudyShelfPalette.BerryPrimary,
    cursorColor = StudyShelfPalette.BerryPrimary,
    focusedContainerColor = StudyShelfPalette.SurfaceSoft,
    unfocusedContainerColor = StudyShelfPalette.SurfaceSoft,
)
