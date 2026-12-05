package eu.kanade.presentation.track

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.components.miuix.popupCardColors
import top.yukonga.miuix.kmp.basic.NumberPicker
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.text.NumberFormat
import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import java.time.temporal.ChronoField
import kotlin.math.roundToInt

@Composable
internal fun TrackDateWheels(
    date: LocalDate,
    range: ClosedRange<LocalDate>,
    onDateChange: (LocalDate) -> Unit,
) {
    val locale = LocalConfiguration.current.locales[0]
    val context = LocalContext.current
    val order = remember(context, locale) { DateFormat.getDateFormatOrder(context) }
    val numbers = remember(locale) { NumberFormat.getIntegerInstance(locale).apply { isGroupingUsed = false } }
    GlassCard(modifier = Modifier.fillMaxWidth(), colors = popupCardColors()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            for (part in order) {
                val field = when (part) {
                    'y' -> ChronoField.YEAR
                    'M' -> ChronoField.MONTH_OF_YEAR
                    else -> ChronoField.DAY_OF_MONTH
                }
                val value = date.get(field)
                val values = if (range.isEmpty()) value..value else range.valuesFor(field, date)
                val enabled = values.first != values.last
                val fieldName = field.getDisplayName(locale)
                val label: (Int) -> String = { number ->
                    if (field == ChronoField.MONTH_OF_YEAR) {
                        Month.of(number).getDisplayName(TextStyle.SHORT_STANDALONE, locale)
                    } else {
                        numbers.format(number)
                    }
                }
                val select: (Int) -> Unit = { number ->
                    onDateChange(date.with(field, number.toLong()).coerceIn(range))
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = fieldName,
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                    key(field, values) {
                        NumberPicker(
                            value = value,
                            range = values,
                            onValueChange = select,
                            enabled = enabled,
                            label = label,
                            visibleItemCount = 3,
                            textStyle = MiuixTheme.textStyles.headline1,
                            modifier = Modifier.clearAndSetSemantics {
                                contentDescription = fieldName
                                stateDescription = label(value)
                                if (enabled) {
                                    progressBarRangeInfo = ProgressBarRangeInfo(
                                        value.toFloat(),
                                        values.first.toFloat()..values.last.toFloat(),
                                        (values.last - values.first - 1).coerceAtLeast(0),
                                    )
                                    setProgress {
                                        if (!it.isFinite()) return@setProgress false
                                        select(it.roundToInt().coerceIn(values))
                                        true
                                    }
                                } else {
                                    disabled()
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}
