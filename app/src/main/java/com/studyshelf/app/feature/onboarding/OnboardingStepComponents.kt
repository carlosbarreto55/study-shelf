package com.studyshelf.app.feature.onboarding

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.studyshelf.app.core.designsystem.DefaultSubjectPalette
import com.studyshelf.app.core.designsystem.StudyShelfPalette
import com.studyshelf.app.core.util.WeekDaysSundayFirst
import com.studyshelf.app.core.util.formatFullPtBr
import com.studyshelf.app.core.util.formatMinutesLabel
import com.studyshelf.app.core.util.formatShortPtBr
import com.studyshelf.app.core.util.shortPtBr
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoalInfoStepContent(
    state: OnboardingState,
    onIntent: (OnboardingIntent) -> Unit,
) {
    var showDatePicker by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Qual é o seu objetivo de estudo?",
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = "Personalize o nome do seu plano e, se tiver, defina a data da prova para acompanhar a contagem regressiva.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        OutlinedTextField(
            value = state.planTitle,
            onValueChange = { onIntent(OnboardingIntent.UpdatePlanTitle(it)) },
            label = { Text("Nome do plano *") },
            placeholder = { Text("Ex.: Concurso TRT, Residência, Certificação, OAB...") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = studyShelfTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = state.planSubtitle,
            onValueChange = { onIntent(OnboardingIntent.UpdatePlanSubtitle(it)) },
            label = { Text("Descrição ou fase (opcional)") },
            placeholder = { Text("Ex.: 1ª fase · Foco em teoria e revisão") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = studyShelfTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )

        Surface(
            color = StudyShelfPalette.BlushBackground,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Data da prova / prazo final",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "Mostra quantos dias faltam no topo do painel",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Switch(
                        checked = state.hasExamDate,
                        onCheckedChange = { onIntent(OnboardingIntent.ToggleHasExamDate(it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = StudyShelfPalette.SurfaceWhite,
                            checkedTrackColor = StudyShelfPalette.BerryPrimary,
                            uncheckedTrackColor = StudyShelfPalette.BorderSoft,
                        ),
                    )
                }

                if (state.hasExamDate) {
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
                            text = state.examDate.formatFullPtBr(),
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(30L to "+30 dias", 60L to "+60 dias", 90L to "+90 dias", 180L to "+6 meses").forEach { (days, label) ->
                            val candidate = state.today.plusDays(days)
                            val isSelected = state.examDate == candidate
                            SelectableChipPill(
                                label = label,
                                selected = isSelected,
                                onClick = { onIntent(OnboardingIntent.SelectExamDate(candidate)) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        StudyShelfDatePickerDialog(
            initialDate = state.examDate,
            onDismiss = { showDatePicker = false },
            onConfirm = { date ->
                onIntent(OnboardingIntent.SelectExamDate(date))
                showDatePicker = false
            },
        )
    }
}

@Composable
fun DailyRoutineStepContent(
    state: OnboardingState,
    onIntent: (OnboardingIntent) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Defina sua meta diária",
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = "Você poderá ajustar rapidamente a meta de qualquer dia direto no painel principal.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        // Daily goal stepper styled like the Dashboard pink card
        Surface(
            color = StudyShelfPalette.TimerCardPink,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp, horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Meta diária de estudos",
                    style = MaterialTheme.typography.labelLarge,
                    color = StudyShelfPalette.BerryPrimary,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    StepperCircleButton(
                        symbol = "−",
                        enabled = state.dailyTargetMinutes > 30,
                        onClick = { onIntent(OnboardingIntent.AdjustDailyTarget(-30)) },
                    )
                    Text(
                        text = formatMinutesLabel(state.dailyTargetMinutes),
                        style = MaterialTheme.typography.displaySmall,
                        color = StudyShelfPalette.InkPrimary,
                    )
                    StepperCircleButton(
                        symbol = "+",
                        enabled = state.dailyTargetMinutes < 12 * 60,
                        onClick = { onIntent(OnboardingIntent.AdjustDailyTarget(30)) },
                    )
                }
                Text(
                    text = "Ajuste em intervalos de 30 minutos",
                    style = MaterialTheme.typography.bodySmall,
                    color = StudyShelfPalette.InkSecondary,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Quais dias da semana você costuma estudar?",
                style = MaterialTheme.typography.titleSmall,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                WeekDaysSundayFirst.forEach { day ->
                    val selected = day in state.selectedDaysOfWeek
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onIntent(OnboardingIntent.ToggleDayOfWeek(day)) },
                        color = if (selected) StudyShelfPalette.BerryPrimary else StudyShelfPalette.BlushBackground,
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = day.shortPtBr(),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) StudyShelfPalette.SurfaceWhite else StudyShelfPalette.InkPrimary,
                            )
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) {
                                            StudyShelfPalette.SurfaceWhite.copy(alpha = 0.85f)
                                        } else {
                                            StudyShelfPalette.BorderSoft
                                        }
                                    ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubjectsStepContent(
    state: OnboardingState,
    onIntent: (OnboardingIntent) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Adicione suas matérias",
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = "Crie as disciplinas do seu plano e escolha uma cor pastel para identificá-las nos cards e gráficos.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = state.subjectNameInput,
                onValueChange = { onIntent(OnboardingIntent.UpdateSubjectNameInput(it)) },
                label = { Text("Nome da matéria") },
                placeholder = { Text("Ex.: Direito Civil, Matemática, Inglês...") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = { onIntent(OnboardingIntent.AddDraftSubject) },
                ),
                shape = RoundedCornerShape(16.dp),
                colors = studyShelfTextFieldColors(),
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = { onIntent(OnboardingIntent.AddDraftSubject) },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StudyShelfPalette.BerryPrimary,
                    contentColor = StudyShelfPalette.SurfaceWhite,
                ),
                modifier = Modifier.height(54.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Adicionar matéria",
                )
                Spacer(Modifier.width(4.dp))
                Text("Adicionar")
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Cor do cartão",
                style = MaterialTheme.typography.labelMedium,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DefaultSubjectPalette.forEach { option ->
                    val isSelected = option.id == state.selectedPalette.id
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(option.cardColor)
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) StudyShelfPalette.BerryPrimary else StudyShelfPalette.BorderSoft,
                                shape = CircleShape,
                            )
                            .clickable { onIntent(OnboardingIntent.SelectSubjectPalette(option)) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = option.label,
                                tint = StudyShelfPalette.BerryPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(option.accentColor),
                            )
                        }
                    }
                }
            }
        }

        if (state.draftSubjects.isEmpty()) {
            Surface(
                color = StudyShelfPalette.BlushBackground,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Nenhuma matéria adicionada ainda. Adicione pelo menos uma para montar seu cronograma.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(16.dp),
                )
            }
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                state.draftSubjects.forEach { subject ->
                    Surface(
                        color = subject.palette.cardColor,
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(subject.palette.accentColor),
                            )
                            Text(
                                text = subject.name,
                                style = MaterialTheme.typography.titleSmall,
                            )
                            IconButton(
                                onClick = { onIntent(OnboardingIntent.RemoveDraftSubject(subject.tempId)) },
                                modifier = Modifier.size(28.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Remover ${subject.name}",
                                    tint = StudyShelfPalette.InkSecondary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InitialGoalsStepContent(
    state: OnboardingState,
    onIntent: (OnboardingIntent) -> Unit,
) {
    var showDatePicker by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Adicione suas primeiras metas",
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = "Opcional: já deixe algumas metas agendadas para começar hoje mesmo. Você pode criar e editar metas a qualquer momento no painel.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Matéria",
                style = MaterialTheme.typography.labelMedium,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.draftSubjects.forEach { subject ->
                    val selected = state.selectedSubjectTempId == subject.tempId
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onIntent(OnboardingIntent.SelectGoalSubject(subject.tempId)) },
                        color = if (selected) StudyShelfPalette.BerryPrimary else subject.palette.cardColor,
                        shape = RoundedCornerShape(50),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) StudyShelfPalette.SurfaceWhite else subject.palette.accentColor),
                            )
                            Text(
                                text = subject.name,
                                style = MaterialTheme.typography.labelLarge,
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
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = state.goalTitleInput,
                onValueChange = { onIntent(OnboardingIntent.UpdateGoalTitleInput(it)) },
                label = { Text("Tópico ou meta de estudo") },
                placeholder = { Text("Ex.: Capítulo 1 · Revisão e exercícios") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = { onIntent(OnboardingIntent.AddDraftGoal) },
                ),
                shape = RoundedCornerShape(16.dp),
                colors = studyShelfTextFieldColors(),
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = { onIntent(OnboardingIntent.AddDraftGoal) },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StudyShelfPalette.BerryPrimary,
                    contentColor = StudyShelfPalette.SurfaceWhite,
                ),
                modifier = Modifier.height(54.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Adicionar meta",
                )
                Spacer(Modifier.width(4.dp))
                Text("Incluir")
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Data planejada",
                style = MaterialTheme.typography.labelMedium,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val today = state.today
                val tomorrow = today.plusDays(1)
                val inTwoDays = today.plusDays(2)

                SelectableChipPill(
                    label = "Hoje (${today.formatShortPtBr()})",
                    selected = state.goalDate == today,
                    onClick = { onIntent(OnboardingIntent.SelectGoalDate(today)) },
                )
                SelectableChipPill(
                    label = "Amanhã (${tomorrow.formatShortPtBr()})",
                    selected = state.goalDate == tomorrow,
                    onClick = { onIntent(OnboardingIntent.SelectGoalDate(tomorrow)) },
                )
                SelectableChipPill(
                    label = "+2 dias (${inTwoDays.formatShortPtBr()})",
                    selected = state.goalDate == inTwoDays,
                    onClick = { onIntent(OnboardingIntent.SelectGoalDate(inTwoDays)) },
                )
                SelectableChipPill(
                    label = if (state.goalDate !in listOf(today, tomorrow, inTwoDays)) {
                        "Data: ${state.goalDate.formatShortPtBr()}"
                    } else {
                        "Outra data"
                    },
                    selected = state.goalDate !in listOf(today, tomorrow, inTwoDays),
                    onClick = { showDatePicker = true },
                )
            }
        }

        if (state.draftGoals.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.draftGoals.forEachIndexed { idx, goal ->
                    val subject = state.draftSubjects.find { it.tempId == goal.subjectTempId }
                    if (subject != null) {
                        Surface(
                            color = subject.palette.cardColor,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = "${subject.name} · Meta ${idx + 1} · ${goal.scheduledDate.formatShortPtBr()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StudyShelfPalette.InkSecondary,
                                    )
                                    Text(
                                        text = goal.title,
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                }
                                IconButton(
                                    onClick = { onIntent(OnboardingIntent.RemoveDraftGoal(goal.tempId)) },
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remover meta",
                                        tint = StudyShelfPalette.InkSecondary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        StudyShelfDatePickerDialog(
            initialDate = state.goalDate,
            onDismiss = { showDatePicker = false },
            onConfirm = { date ->
                onIntent(OnboardingIntent.SelectGoalDate(date))
                showDatePicker = false
            },
        )
    }
}

@Composable
private fun StepperCircleButton(
    symbol: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        color = if (enabled) StudyShelfPalette.SurfaceWhite else StudyShelfPalette.SurfaceWhite.copy(alpha = 0.5f),
        shape = CircleShape,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = symbol,
                style = MaterialTheme.typography.headlineSmall,
                color = if (enabled) StudyShelfPalette.BerryPrimary else StudyShelfPalette.InkMuted,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun SelectableChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        color = if (selected) StudyShelfPalette.BerryPrimary else StudyShelfPalette.SurfaceWhite,
        border = if (selected) null else BorderStroke(1.dp, StudyShelfPalette.BorderSoft),
        shape = RoundedCornerShape(50),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) StudyShelfPalette.SurfaceWhite else StudyShelfPalette.InkPrimary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun studyShelfTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = StudyShelfPalette.BerryPrimary,
    unfocusedBorderColor = StudyShelfPalette.BorderSoft,
    focusedLabelColor = StudyShelfPalette.BerryPrimary,
    cursorColor = StudyShelfPalette.BerryPrimary,
    focusedContainerColor = StudyShelfPalette.SurfaceSoft,
    unfocusedContainerColor = StudyShelfPalette.SurfaceSoft,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyShelfDatePickerDialog(
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit,
) {
    val initialMillis = remember(initialDate) {
        initialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }
    val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = pickerState.selectedDateMillis
                    if (millis != null) {
                        val chosen = Instant.ofEpochMilli(millis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                        onConfirm(chosen)
                    } else {
                        onDismiss()
                    }
                },
            ) {
                Text("Confirmar", color = StudyShelfPalette.BerryPrimary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = StudyShelfPalette.InkSecondary)
            }
        },
    ) {
        DatePicker(state = pickerState)
    }
}
