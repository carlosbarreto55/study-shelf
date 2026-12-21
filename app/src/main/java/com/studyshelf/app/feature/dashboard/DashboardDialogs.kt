package com.studyshelf.app.feature.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.studyshelf.app.core.designsystem.DefaultSubjectPalette
import com.studyshelf.app.core.designsystem.StudyShelfPalette
import com.studyshelf.app.core.util.formatDurationShort
import com.studyshelf.app.core.util.formatShortPtBr
import com.studyshelf.app.core.util.formatStopwatch
import com.studyshelf.app.domain.model.Subject
import com.studyshelf.app.feature.onboarding.StudyShelfDatePickerDialog
import java.time.LocalDate

@Composable
fun FinishSessionDialog(
    dialogState: FinishSessionDialogState,
    onIntent: (DashboardIntent) -> Unit,
) {
    Dialog(
        onDismissRequest = { onIntent(DashboardIntent.DismissFinishDialog) },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(horizontal = 16.dp),
            color = StudyShelfPalette.SurfaceWhite,
            shape = RoundedCornerShape(26.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(26.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Finalizar sessão",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = "${dialogState.goalWithSubject.subject.name} · ${dialogState.goalWithSubject.goal.title}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                Surface(
                    color = StudyShelfPalette.TimerCardPink,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Tempo desta sessão",
                            style = MaterialTheme.typography.labelLarge,
                            color = StudyShelfPalette.BerryPrimary,
                        )
                        Text(
                            text = "${formatStopwatch(dialogState.durationSeconds)} (${formatDurationShort(dialogState.durationSeconds)})",
                            style = MaterialTheme.typography.titleSmall,
                            color = StudyShelfPalette.InkPrimary,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }

                Text(
                    text = "Como foi essa meta?",
                    style = MaterialTheme.typography.titleSmall,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutcomeChoiceCard(
                        title = "Concluí tudo",
                        subtitle = "Marca a meta como finalizada",
                        selected = dialogState.outcome == FinishSessionOutcome.COMPLETED_ALL,
                        accentColor = StudyShelfPalette.SuccessGreen,
                        selectedBg = StudyShelfPalette.SuccessBg,
                        onClick = {
                            onIntent(DashboardIntent.SelectFinishOutcome(FinishSessionOutcome.COMPLETED_ALL))
                        },
                        modifier = Modifier.weight(1f),
                    )
                    OutcomeChoiceCard(
                        title = "Faltou algo",
                        subtitle = "Move para \"Ficou faltando\"",
                        selected = dialogState.outcome == FinishSessionOutcome.PARTIAL_LEFT_SOMETHING,
                        accentColor = StudyShelfPalette.BerryPrimary,
                        selectedBg = StudyShelfPalette.ErrorBg,
                        onClick = {
                            onIntent(DashboardIntent.SelectFinishOutcome(FinishSessionOutcome.PARTIAL_LEFT_SOMETHING))
                        },
                        modifier = Modifier.weight(1f),
                    )
                }

                if (dialogState.outcome == FinishSessionOutcome.PARTIAL_LEFT_SOMETHING) {
                    OutlinedTextField(
                        value = dialogState.pendingNote,
                        onValueChange = { onIntent(DashboardIntent.UpdateFinishPendingNote(it)) },
                        label = { Text("O que ficou faltando? (opcional)") },
                        placeholder = { Text("Ex.: Revisar resumo e fazer 15 exercícios") },
                        singleLine = false,
                        maxLines = 3,
                        shape = RoundedCornerShape(16.dp),
                        colors = dashboardTextFieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Registrar questões desta sessão",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = "Atualiza automaticamente o gráfico de Questões",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            Switch(
                                checked = dialogState.includeQuestions,
                                onCheckedChange = {
                                    onIntent(DashboardIntent.ToggleIncludeQuestionsOnFinish(it))
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = StudyShelfPalette.SurfaceWhite,
                                    checkedTrackColor = StudyShelfPalette.BerryPrimary,
                                    uncheckedTrackColor = StudyShelfPalette.BorderSoft,
                                ),
                            )
                        }

                        if (dialogState.includeQuestions) {
                            val correct = dialogState.correctQuestionsInput.toIntOrNull() ?: 0
                            val wrong = dialogState.wrongQuestionsInput.toIntOrNull() ?: 0
                            val total = correct + wrong

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedTextField(
                                    value = dialogState.correctQuestionsInput,
                                    onValueChange = {
                                        onIntent(DashboardIntent.UpdateFinishCorrectQuestions(it))
                                    },
                                    label = { Text("Acertos") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = dashboardTextFieldColors(),
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedTextField(
                                    value = dialogState.wrongQuestionsInput,
                                    onValueChange = {
                                        onIntent(DashboardIntent.UpdateFinishWrongQuestions(it))
                                    },
                                    label = { Text("Erros") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = dashboardTextFieldColors(),
                                    modifier = Modifier.weight(1f),
                                )
                            }

                            Text(
                                text = "Total calculado: $total questões feitas",
                                style = MaterialTheme.typography.labelMedium,
                                color = StudyShelfPalette.BerryPrimary,
                            )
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
                    TextButton(onClick = { onIntent(DashboardIntent.DismissFinishDialog) }) {
                        Text("Voltar ao timer", color = StudyShelfPalette.InkSecondary)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onIntent(DashboardIntent.ConfirmFinishSession) },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudyShelfPalette.BerryPrimary,
                            contentColor = StudyShelfPalette.SurfaceWhite,
                        ),
                    ) {
                        Text("Salvar sessão")
                    }
                }
            }
        }
    }
}

@Composable
private fun OutcomeChoiceCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    accentColor: Color,
    selectedBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        color = if (selected) selectedBg else StudyShelfPalette.SurfaceSoft,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) accentColor else StudyShelfPalette.BorderSoft,
        ),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) accentColor else StudyShelfPalette.InkPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = StudyShelfPalette.InkSecondary,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoalEditorDialog(
    dialogState: GoalEditorDialogState,
    subjects: List<Subject>,
    today: LocalDate,
    onIntent: (DashboardIntent) -> Unit,
) {
    var showDatePicker by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { onIntent(DashboardIntent.DismissGoalEditor) },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(horizontal = 16.dp),
            color = StudyShelfPalette.SurfaceWhite,
            shape = RoundedCornerShape(26.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(26.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (dialogState.editingGoalId == null) "Nova meta de estudo" else "Editar meta",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    if (dialogState.editingGoalId != null) {
                        TextButton(
                            onClick = { onIntent(DashboardIntent.DeleteGoal(dialogState.editingGoalId)) },
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Excluir meta",
                                tint = StudyShelfPalette.ErrorRose,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Excluir", color = StudyShelfPalette.ErrorRose)
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Matéria",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        TextButton(
                            onClick = {
                                onIntent(DashboardIntent.ToggleInlineNewSubject(!dialogState.showNewSubjectInline))
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = StudyShelfPalette.BerryPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (dialogState.showNewSubjectInline) "Fechar nova matéria" else "Nova matéria",
                                color = StudyShelfPalette.BerryPrimary,
                            )
                        }
                    }

                    if (subjects.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            subjects.forEach { subject ->
                                val selected = dialogState.selectedSubjectId == subject.id
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            onIntent(DashboardIntent.SelectGoalEditorSubject(subject.id))
                                        },
                                    color = if (selected) StudyShelfPalette.BerryPrimary else Color(subject.cardColorHex),
                                    shape = RoundedCornerShape(50),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (selected) StudyShelfPalette.SurfaceWhite else Color(subject.accentColorHex)
                                                ),
                                        )
                                        Text(
                                            text = subject.name,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) StudyShelfPalette.SurfaceWhite else StudyShelfPalette.InkPrimary,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (dialogState.showNewSubjectInline) {
                        Surface(
                            color = StudyShelfPalette.BlushBackground,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedTextField(
                                    value = dialogState.newSubjectName,
                                    onValueChange = { onIntent(DashboardIntent.UpdateInlineSubjectName(it)) },
                                    label = { Text("Nome da nova matéria") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = dashboardTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    DefaultSubjectPalette.forEach { option ->
                                        val isPicked = option.id == dialogState.newSubjectPalette.id
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(option.cardColor)
                                                .border(
                                                    width = if (isPicked) 2.dp else 1.dp,
                                                    color = if (isPicked) StudyShelfPalette.BerryPrimary else StudyShelfPalette.BorderSoft,
                                                    shape = CircleShape,
                                                )
                                                .clickable {
                                                    onIntent(DashboardIntent.SelectInlineSubjectPalette(option))
                                                },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (isPicked) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = StudyShelfPalette.BerryPrimary,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .size(10.dp)
                                                        .clip(CircleShape)
                                                        .background(option.accentColor),
                                                )
                                            }
                                        }
                                    }
                                }
                                OutlinedButton(
                                    onClick = { onIntent(DashboardIntent.CreateInlineSubject) },
                                    shape = RoundedCornerShape(50),
                                ) {
                                    Text("Criar matéria", color = StudyShelfPalette.BerryPrimary)
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = dialogState.title,
                    onValueChange = { onIntent(DashboardIntent.UpdateGoalEditorTitle(it)) },
                    label = { Text("Tópico ou meta *") },
                    placeholder = { Text("Ex.: Hermenêutica, Agentes Públicos, Capítulo 4...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = dashboardTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Data no cronograma",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val tomorrow = today.plusDays(1)
                        val isCustom = dialogState.scheduledDate != today && dialogState.scheduledDate != tomorrow

                        DatePresetPill(
                            label = "Hoje (${today.formatShortPtBr()})",
                            selected = dialogState.scheduledDate == today,
                            onClick = { onIntent(DashboardIntent.SelectGoalEditorDate(today)) },
                        )
                        DatePresetPill(
                            label = "Amanhã (${tomorrow.formatShortPtBr()})",
                            selected = dialogState.scheduledDate == tomorrow,
                            onClick = { onIntent(DashboardIntent.SelectGoalEditorDate(tomorrow)) },
                        )
                        DatePresetPill(
                            label = if (isCustom) "Data: ${dialogState.scheduledDate.formatShortPtBr()}" else "Escolher data",
                            selected = isCustom,
                            onClick = { showDatePicker = true },
                        )
                    }
                }

                if (dialogState.error != null) {
                    Text(
                        text = dialogState.error,
                        style = MaterialTheme.typography.labelMedium,
                        color = StudyShelfPalette.ErrorRose,
                    )
                }

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = { onIntent(DashboardIntent.DismissGoalEditor) }) {
                        Text("Cancelar", color = StudyShelfPalette.InkSecondary)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onIntent(DashboardIntent.SaveGoalEditor) },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudyShelfPalette.BerryPrimary,
                            contentColor = StudyShelfPalette.SurfaceWhite,
                        ),
                    ) {
                        Text(if (dialogState.editingGoalId == null) "Adicionar meta" else "Salvar alterações")
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        StudyShelfDatePickerDialog(
            initialDate = dialogState.scheduledDate,
            onDismiss = { showDatePicker = false },
            onConfirm = { date ->
                onIntent(DashboardIntent.SelectGoalEditorDate(date))
                showDatePicker = false
            },
        )
    }
}

@Composable
private fun DatePresetPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        color = if (selected) StudyShelfPalette.BerryPrimary else StudyShelfPalette.SurfaceSoft,
        border = if (selected) null else BorderStroke(1.dp, StudyShelfPalette.BorderSoft),
        shape = RoundedCornerShape(50),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) StudyShelfPalette.SurfaceWhite else StudyShelfPalette.InkPrimary,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun dashboardTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = StudyShelfPalette.BerryPrimary,
    unfocusedBorderColor = StudyShelfPalette.BorderSoft,
    focusedLabelColor = StudyShelfPalette.BerryPrimary,
    cursorColor = StudyShelfPalette.BerryPrimary,
    focusedContainerColor = StudyShelfPalette.SurfaceSoft,
    unfocusedContainerColor = StudyShelfPalette.SurfaceSoft,
)
