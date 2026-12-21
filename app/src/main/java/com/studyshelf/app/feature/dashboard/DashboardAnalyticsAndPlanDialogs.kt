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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.studyshelf.app.core.designsystem.DefaultSubjectPalette
import com.studyshelf.app.core.designsystem.StudyShelfPalette
import com.studyshelf.app.core.util.formatFullPtBr
import com.studyshelf.app.core.util.formatMinutesLabel
import com.studyshelf.app.domain.model.Subject
import com.studyshelf.app.feature.onboarding.StudyShelfDatePickerDialog

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuestionLogDialog(
    dialogState: QuestionLogDialogState,
    subjects: List<Subject>,
    onIntent: (DashboardIntent) -> Unit,
) {
    Dialog(
        onDismissRequest = { onIntent(DashboardIntent.DismissQuestionLogDialog) },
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
                        text = "Registrar questões",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = "Data: ${dialogState.date.formatFullPtBr()}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Matéria (opcional)",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val isGeneral = dialogState.selectedSubjectId == null
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onIntent(DashboardIntent.SelectQuestionLogSubject(null)) },
                            color = if (isGeneral) StudyShelfPalette.BerryPrimary else StudyShelfPalette.BlushBackground,
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = "Geral",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isGeneral) StudyShelfPalette.SurfaceWhite else StudyShelfPalette.InkPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
                        subjects.forEach { subject ->
                            val selected = dialogState.selectedSubjectId == subject.id
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onIntent(DashboardIntent.SelectQuestionLogSubject(subject.id)) },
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = dialogState.totalInput,
                        onValueChange = { onIntent(DashboardIntent.UpdateQuestionLogTotal(it)) },
                        label = { Text("Feitas") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        colors = analyticsTextFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = dialogState.correctInput,
                        onValueChange = { onIntent(DashboardIntent.UpdateQuestionLogCorrect(it)) },
                        label = { Text("Acertos") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        colors = analyticsTextFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = dialogState.wrongInput,
                        onValueChange = { onIntent(DashboardIntent.UpdateQuestionLogWrong(it)) },
                        label = { Text("Erros") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        colors = analyticsTextFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                }

                dialogState.previewAccuracyPercent?.let { accuracy ->
                    Surface(
                        color = StudyShelfPalette.SuccessBg,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Aproveitamento: $accuracy% (${dialogState.parsedCorrect} acertos · ${dialogState.parsedWrong} erros)",
                            style = MaterialTheme.typography.labelLarge,
                            color = StudyShelfPalette.SuccessGreen,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = { onIntent(DashboardIntent.DismissQuestionLogDialog) }) {
                        Text("Cancelar", color = StudyShelfPalette.InkSecondary)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onIntent(DashboardIntent.SaveQuestionLog) },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudyShelfPalette.BerryPrimary,
                            contentColor = StudyShelfPalette.SurfaceWhite,
                        ),
                    ) {
                        Text("Salvar questões")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlanSettingsDialog(
    dialogState: PlanSettingsDialogState,
    subjects: List<Subject>,
    onIntent: (DashboardIntent) -> Unit,
) {
    var showDatePicker by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { onIntent(DashboardIntent.DismissPlanSettingsDialog) },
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
                    .padding(26.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = "Personalizar plano",
                    style = MaterialTheme.typography.headlineSmall,
                )

                OutlinedTextField(
                    value = dialogState.title,
                    onValueChange = { onIntent(DashboardIntent.UpdatePlanSettingsTitle(it)) },
                    label = { Text("Nome do plano *") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = analyticsTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = dialogState.subtitle,
                    onValueChange = { onIntent(DashboardIntent.UpdatePlanSettingsSubtitle(it)) },
                    label = { Text("Subtítulo / fase") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = analyticsTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )

                // Exam date toggle + picker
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
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Data da prova", style = MaterialTheme.typography.titleSmall)
                            Switch(
                                checked = dialogState.hasExamDate,
                                onCheckedChange = { onIntent(DashboardIntent.TogglePlanSettingsExamDate(it)) },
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
                                Text(dialogState.examDate.formatFullPtBr())
                            }
                        }
                    }
                }

                // Default daily target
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
                            style = MaterialTheme.typography.titleSmall,
                            color = StudyShelfPalette.BerryPrimary,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            MiniCircleButton(
                                symbol = "−",
                                onClick = { onIntent(DashboardIntent.AdjustPlanSettingsDefaultTarget(-30)) },
                            )
                            Text(
                                text = formatMinutesLabel(dialogState.defaultDailyTargetMinutes),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            MiniCircleButton(
                                symbol = "+",
                                onClick = { onIntent(DashboardIntent.AdjustPlanSettingsDefaultTarget(30)) },
                            )
                        }
                    }
                }

                HorizontalDivider(color = StudyShelfPalette.BorderSoft)

                // Subjects management
                Text(
                    text = "Matérias do plano (${subjects.size})",
                    style = MaterialTheme.typography.titleSmall,
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    subjects.forEach { subject ->
                        Surface(
                            color = Color(subject.cardColorHex),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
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
                                )
                                IconButton(
                                    onClick = { onIntent(DashboardIntent.DeleteSubjectFromPlanSettings(subject.id)) },
                                    modifier = Modifier.size(26.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remover matéria",
                                        tint = StudyShelfPalette.InkSecondary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = dialogState.newSubjectName,
                        onValueChange = { onIntent(DashboardIntent.UpdatePlanSettingsNewSubjectName(it)) },
                        label = { Text("Nova matéria") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = analyticsTextFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = { onIntent(DashboardIntent.AddSubjectFromPlanSettings) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudyShelfPalette.BerryPrimary,
                            contentColor = StudyShelfPalette.SurfaceWhite,
                        ),
                        modifier = Modifier.height(52.dp),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Adicionar")
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DefaultSubjectPalette.forEach { option ->
                        val picked = option.id == dialogState.newSubjectPalette.id
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(option.cardColor)
                                .border(
                                    width = if (picked) 2.dp else 1.dp,
                                    color = if (picked) StudyShelfPalette.BerryPrimary else StudyShelfPalette.BorderSoft,
                                    shape = CircleShape,
                                )
                                .clickable {
                                    onIntent(DashboardIntent.SelectPlanSettingsNewSubjectPalette(option))
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (picked) {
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
                    TextButton(onClick = { onIntent(DashboardIntent.DismissPlanSettingsDialog) }) {
                        Text("Cancelar", color = StudyShelfPalette.InkSecondary)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onIntent(DashboardIntent.SavePlanSettings) },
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
            initialDate = dialogState.examDate,
            onDismiss = { showDatePicker = false },
            onConfirm = { date ->
                onIntent(DashboardIntent.SelectPlanSettingsExamDate(date))
                showDatePicker = false
            },
        )
    }
}

@Composable
private fun MiniCircleButton(
    symbol: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        color = StudyShelfPalette.SurfaceWhite,
        shape = CircleShape,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = symbol,
                style = MaterialTheme.typography.titleSmall,
                color = StudyShelfPalette.BerryPrimary,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun analyticsTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = StudyShelfPalette.BerryPrimary,
    unfocusedBorderColor = StudyShelfPalette.BorderSoft,
    focusedLabelColor = StudyShelfPalette.BerryPrimary,
    cursorColor = StudyShelfPalette.BerryPrimary,
    focusedContainerColor = StudyShelfPalette.SurfaceSoft,
    unfocusedContainerColor = StudyShelfPalette.SurfaceSoft,
)
