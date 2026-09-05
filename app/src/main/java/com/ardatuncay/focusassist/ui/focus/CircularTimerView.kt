package com.ardatuncay.focusassist.ui.focus

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.ardatuncay.focusassist.domain.timer.TimerPhase
import com.ardatuncay.focusassist.domain.timer.TimerState

/**
 * Sade, güvenilir dairesel zamanlayıcı (Tiimo'nun stabil versiyonu — bkz. research-report.md).
 * Kasıtlı olarak KARMAŞIK DEĞİL: tek bir statik Canvas çizimi, her saniye yeniden çiziliyor
 * (state değişince recomposition ile), animasyon API'si (animateFloatAsState vb.) kullanılmıyor —
 * bu, "buggy olmayan" hedefiyle uyumlu, öngörülebilir bir davranış.
 */
/**
 * [secondaryLabel]: halkanın merkezindeki geri sayımın altında gösterilen ikinci satır. GÖREV 7
 * (design-mockup karşılaştırma turu) öncesinde GEÇERLİ fazı tekrarlıyordu (rozetle aynı metin,
 * gereksiz) — artık çağıran taraf (FocusScreen) buraya SIRADAKİ fazı ("Sıradaki: Mola" gibi)
 * geçiyor. Bu composable'ın kendisi hangi metnin geçtiğini bilmiyor/bilmesi gerekmiyor.
 */
@Composable
fun CircularTimerView(state: TimerState, secondaryLabel: String, modifier: Modifier = Modifier) {
    val remainingSeconds = (state.remainingMillis / 1000).coerceAtLeast(0)
    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val timeLabel = "%d:%02d".format(minutes, seconds)

    val ringColor = if (state.phase == TimerPhase.FOCUS) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.tertiary
    }
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(16.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(220.dp)) {
            Canvas(modifier = Modifier.size(220.dp)) {
                val strokeWidth = 16.dp.toPx()
                val diameter = size.minDimension - strokeWidth
                val topLeft = androidx.compose.ui.geometry.Offset(
                    (size.width - diameter) / 2f,
                    (size.height - diameter) / 2f
                )
                val arcSize = androidx.compose.ui.geometry.Size(diameter, diameter)

                // Arka plan halkası (tam daire, dolmamış kısmı temsil eder).
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                // İlerleme halkası: geçen süreyi gösteriyor (dolan daire).
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * state.progressFraction,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = timeLabel, style = MaterialTheme.typography.displaySmall)
                Text(text = secondaryLabel, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
