package com.ardatuncay.focusassist.ui.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ardatuncay.focusassist.R
import com.ardatuncay.focusassist.domain.breakdown.MicroStep
import com.ardatuncay.focusassist.ui.theme.mascotDrawable

/**
 * 3 ekranlı, kısa bir onboarding (roadmap.md Faz 5): karmaşık bir pager kütüphanesi/animasyon
 * yerine basit bir index-state geçişi — Faz 4'teki zamanlayıcı widget'ında olduğu gibi "sade ve
 * güvenilir" tercih edildi.
 */
@Composable
fun OnboardingScreen(viewModel: OnboardingViewModel, onFinished: () -> Unit, onExplorePremium: () -> Unit) {
    var step by remember { mutableIntStateOf(0) }

    Scaffold { padding ->
        Column(modifier = Modifier.padding(padding)) {
            when (step) {
                0 -> WelcomeStep(onContinue = { step = 1 })
                1 -> DemoStep(viewModel = viewModel, onContinue = { step = 2 })
                else -> FinalStep(
                    onExplorePremium = {
                        viewModel.completeOnboarding()
                        onExplorePremium()
                    },
                    onFinish = {
                        viewModel.completeOnboarding()
                        onFinished()
                    }
                )
            }
        }
    }
}

/**
 * Uygulamanın TEK büyük görsel imza anı (design-reference/claude-design-prompt.md "Ekran Bazlı
 * Yönlendirme" — "Alarm değil, şafak" metaforu): amber (odak) ve toz mavisi (mola) tonlarının
 * yumuşak, bulanık iki radial gradient olarak birleştiği bir arka plan + maskot "Kütük".
 * Diğer onboarding adımları (DemoStep/FinalStep) KASITLI OLARAK sade/statik kalıyor.
 */
@Composable
private fun WelcomeStep(onContinue: () -> Unit) {
    val focusGlow = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
    val breakGlow = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)
    val backgroundColor = MaterialTheme.colorScheme.background

    Column(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(backgroundColor)
                val focusCenter = Offset(size.width * 0.28f, size.height * 0.22f)
                val breakCenter = Offset(size.width * 0.76f, size.height * 0.72f)
                val radius = size.minDimension * 0.6f
                drawCircle(
                    brush = Brush.radialGradient(listOf(focusGlow, Color.Transparent), focusCenter, radius),
                    radius = radius,
                    center = focusCenter
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(breakGlow, Color.Transparent), breakCenter, radius),
                    radius = radius,
                    center = breakCenter
                )
            }
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(
                mascotDrawable(light = R.drawable.ic_mascot_onboarding, dark = R.drawable.ic_mascot_onboarding_dark)
            ),
            contentDescription = null,
            modifier = Modifier.size(84.dp)
        )
        Text(
            text = stringResource(R.string.onboarding_welcome_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(top = 22.dp)
        )
        Text(
            text = stringResource(R.string.onboarding_welcome_body),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 10.dp, bottom = 32.dp)
        )
        Button(onClick = onContinue, shape = MaterialTheme.shapes.extraLarge) {
            Text(stringResource(R.string.onboarding_continue))
        }
    }
}

@Composable
private fun DemoStep(viewModel: OnboardingViewModel, onContinue: () -> Unit) {
    val demoState by viewModel.demoState.collectAsState()
    var taskTitle by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(stringResource(R.string.onboarding_demo_title), style = MaterialTheme.typography.headlineSmall)

        when (val current = demoState) {
            is OnboardingDemoState.Idle -> {
                OutlinedTextField(
                    value = taskTitle,
                    onValueChange = { taskTitle = it },
                    placeholder = { Text(stringResource(R.string.onboarding_demo_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { viewModel.runDemo(taskTitle) },
                    enabled = taskTitle.isNotBlank(),
                    shape = MaterialTheme.shapes.extraLarge
                ) {
                    Text(stringResource(R.string.onboarding_demo_button))
                }
                TextButton(onClick = onContinue) { Text(stringResource(R.string.onboarding_skip)) }
            }
            is OnboardingDemoState.Loading -> {
                CircularProgressIndicator()
            }
            is OnboardingDemoState.Loaded -> {
                LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
                    items(current.result.steps, key = { it.order }) { step -> DemoStepRow(step) }
                }
                Text(
                    text = stringResource(R.string.onboarding_demo_result_hint),
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(onClick = onContinue, shape = MaterialTheme.shapes.extraLarge) {
                    Text(stringResource(R.string.onboarding_continue))
                }
            }
        }
    }
}

@Composable
private fun DemoStepRow(step: MicroStep) {
    Text("${step.order}. ${step.text}", style = MaterialTheme.typography.bodyLarge)
}

@Composable
private fun FinalStep(onExplorePremium: () -> Unit, onFinish: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(stringResource(R.string.onboarding_final_title), style = MaterialTheme.typography.headlineSmall)
        Text(
            text = stringResource(R.string.onboarding_final_body),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 16.dp, bottom = 32.dp)
        )
        Button(onClick = onExplorePremium, shape = MaterialTheme.shapes.extraLarge) {
            Text(stringResource(R.string.onboarding_explore_premium))
        }
        TextButton(onClick = onFinish) { Text(stringResource(R.string.onboarding_finish)) }
    }
}
