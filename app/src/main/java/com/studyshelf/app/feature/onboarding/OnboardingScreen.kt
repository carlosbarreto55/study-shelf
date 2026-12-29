package com.studyshelf.app.feature.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studyshelf.app.core.designsystem.StudyShelfCard
import com.studyshelf.app.core.designsystem.StudyShelfPalette

@Composable
fun OnboardingRoute(
    onFinished: () -> Unit,
    isAdditionalPlan: Boolean = false,
    onCancel: (() -> Unit)? = null,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                OnboardingEffect.NavigateToDashboard -> onFinished()
            }
        }
    }

    OnboardingScreen(
        state = state,
        isAdditionalPlan = isAdditionalPlan,
        onCancel = onCancel,
        onIntent = viewModel::onIntent,
    )
}

@Composable
fun OnboardingScreen(
    state: OnboardingState,
    onIntent: (OnboardingIntent) -> Unit,
    isAdditionalPlan: Boolean = false,
    onCancel: (() -> Unit)? = null,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(StudyShelfPalette.BlushBackground)
            .safeDrawingPadding(),
    ) {
        val isWideTablet = maxWidth >= 840.dp
        val horizontalPadding = if (isWideTablet) 40.dp else 20.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontalPadding, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            OnboardingHeader(
                state = state,
                isAdditionalPlan = isAdditionalPlan,
                onCancel = onCancel,
            )

            if (isWideTablet) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    OnboardingFormCard(
                        state = state,
                        onIntent = onIntent,
                        modifier = Modifier.weight(0.58f),
                    )
                    OnboardingLivePreviewPane(
                        state = state,
                        modifier = Modifier.weight(0.42f),
                    )
                }
            } else {
                OnboardingFormCard(
                    state = state,
                    onIntent = onIntent,
                    modifier = Modifier.fillMaxWidth(),
                )
                OnboardingLivePreviewPane(
                    state = state,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun OnboardingHeader(
    state: OnboardingState,
    isAdditionalPlan: Boolean,
    onCancel: (() -> Unit)?,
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
                text = if (isAdditionalPlan) "Novo plano de estudos" else "StudyShelf",
                style = MaterialTheme.typography.displaySmall,
            )
            Text(
                text = if (isAdditionalPlan) {
                    "Crie mais um plano com suas próprias matérias e metas"
                } else {
                    "Configure seu plano de estudos sob medida"
                },
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isAdditionalPlan && onCancel != null) {
                TextButton(onClick = onCancel) {
                    Text(
                        text = "Cancelar",
                        style = MaterialTheme.typography.labelLarge,
                        color = StudyShelfPalette.InkSecondary,
                    )
                }
            }

            Surface(
                color = StudyShelfPalette.SurfaceWhite,
                shape = RoundedCornerShape(50),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${state.currentStep.stepNumber}",
                            style = MaterialTheme.typography.titleSmall,
                            color = StudyShelfPalette.BerryPrimary,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "de ${OnboardingStep.totalSteps} · ${state.currentStep.label}",
                            style = MaterialTheme.typography.labelLarge,
                            color = StudyShelfPalette.InkPrimary,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { state.progressFraction },
                        modifier = Modifier
                            .width(72.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = StudyShelfPalette.BerryPrimary,
                        trackColor = StudyShelfPalette.DonutTrackEmpty,
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingFormCard(
    state: OnboardingState,
    onIntent: (OnboardingIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    StudyShelfCard(
        modifier = modifier,
        containerColor = StudyShelfPalette.SurfaceWhite,
        cornerRadius = 24.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            AnimatedContent(
                targetState = state.currentStep,
                label = "onboarding_step_content",
            ) { step ->
                when (step) {
                    OnboardingStep.GOAL_INFO -> GoalInfoStepContent(state, onIntent)
                    OnboardingStep.DAILY_ROUTINE -> DailyRoutineStepContent(state, onIntent)
                    OnboardingStep.SUBJECTS -> SubjectsStepContent(state, onIntent)
                    OnboardingStep.INITIAL_GOALS -> InitialGoalsStepContent(state, onIntent)
                }
            }

            if (state.validationError != null) {
                Surface(
                    color = StudyShelfPalette.ErrorBg,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = state.validationError,
                        style = MaterialTheme.typography.labelLarge,
                        color = StudyShelfPalette.ErrorRose,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (state.currentStep.index > 0) {
                    TextButton(
                        onClick = { onIntent(OnboardingIntent.PreviousStep) },
                        enabled = !state.isSaving,
                    ) {
                        Text(
                            text = "Voltar",
                            style = MaterialTheme.typography.titleSmall,
                            color = StudyShelfPalette.InkSecondary,
                        )
                    }
                } else {
                    Box(modifier = Modifier.width(1.dp))
                }

                val isLastStep = state.currentStep == OnboardingStep.INITIAL_GOALS
                Button(
                    onClick = {
                        if (isLastStep) {
                            onIntent(OnboardingIntent.FinishOnboarding)
                        } else {
                            onIntent(OnboardingIntent.NextStep)
                        }
                    },
                    enabled = !state.isSaving,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudyShelfPalette.BerryPrimary,
                        contentColor = StudyShelfPalette.SurfaceWhite,
                    ),
                    modifier = Modifier.height(50.dp),
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = StudyShelfPalette.SurfaceWhite,
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Salvando...")
                    } else {
                        Text(
                            text = if (isLastStep) "Começar a estudar" else "Continuar",
                            style = MaterialTheme.typography.titleSmall,
                            color = StudyShelfPalette.SurfaceWhite,
                            modifier = Modifier.padding(horizontal = 12.dp),
                        )
                    }
                }
            }
        }
    }
}
