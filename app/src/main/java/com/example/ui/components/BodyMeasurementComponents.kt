package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BodyMeasurementEntity
import com.example.data.local.FormPulseRepository
import com.example.data.model.BiologicalSex
import com.example.ui.theme.AmberCarbs
import com.example.ui.theme.BerryFat
import com.example.ui.theme.CoralBurn
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.SkyHydrate
import com.example.ui.theme.VoltLimeDeep
import java.util.Locale

enum class MeasurementMetric(
    val label: String,
    val unit: String,
    val accent: Color,
    val preferLower: Boolean,
    val extract: (BodyMeasurementEntity) -> Float?
) {
    WEIGHT("Weight", "kg", SkyHydrate, preferLower = true, extract = { it.weightKg }),
    BODY_FAT("Body Fat", "%", CoralBurn, preferLower = true, extract = { it.bodyFatPct }),
    WAIST("Waist", "cm", AmberCarbs, preferLower = true, extract = { it.waistCm }),
    CHEST("Chest", "cm", EmeraldAction, preferLower = false, extract = { it.chestCm }),
    ARMS("Arms", "cm", VoltLimeDeep, preferLower = false, extract = { it.armsCm }),
    HIPS("Hips", "cm", BerryFat, preferLower = true, extract = { it.hipsCm }),
    THIGHS("Thighs", "cm", SkyHydrate, preferLower = false, extract = { it.thighsCm }),
    CALVES("Calves", "cm", CoralBurn, preferLower = false, extract = { it.calvesCm }),
    NECK("Neck", "cm", AmberCarbs, preferLower = true, extract = { it.neckCm })
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BodyMeasurementTrackerCard(
    measurements: List<BodyMeasurementEntity>,
    fallbackWeightKg: Float,
    onLogMeasurementClick: () -> Unit,
    onDeleteMeasurement: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMetric by remember { mutableStateOf(MeasurementMetric.WEIGHT) }
    val latest = measurements.lastOrNull()
    val series = remember(measurements, selectedMetric) {
        measurements.mapNotNull { entry ->
            selectedMetric.extract(entry)?.let { value -> entry.dateKey to value }
        }
    }

    val latestWeight = latest?.weightKg ?: fallbackWeightKg
    val leanMassKg = latest?.bodyFatPct?.let { bf ->
        (latestWeight * (1f - (bf / 100f))).coerceAtLeast(0f)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .fillMaxWidth()
            .testTag("body_measurement_tracker_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = BerryFat.copy(alpha = 0.14f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Straighten,
                                contentDescription = null,
                                tint = BerryFat,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Body Measurements",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (latest != null) "Last check-in: ${latest.dateKey}" else "Track weight, body fat & circumferences",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onLogMeasurementClick,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("open_body_measurement_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Log", style = MaterialTheme.typography.labelLarge)
                }
            }

            // Key snapshot tiles (Weight, Body Fat %, Lean Mass, Waist)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SnapshotMiniTile(
                    label = "Weight",
                    value = String.format(Locale.US, "%.1f", latestWeight),
                    unit = "kg",
                    delta = computeDelta(measurements, MeasurementMetric.WEIGHT),
                    preferLower = true,
                    accent = SkyHydrate,
                    modifier = Modifier.weight(1f)
                )
                SnapshotMiniTile(
                    label = "Body Fat",
                    value = latest?.bodyFatPct?.let { String.format(Locale.US, "%.1f", it) } ?: "—",
                    unit = if (latest?.bodyFatPct != null) "%" else "",
                    delta = computeDelta(measurements, MeasurementMetric.BODY_FAT),
                    preferLower = true,
                    accent = CoralBurn,
                    modifier = Modifier.weight(1f)
                )
                SnapshotMiniTile(
                    label = if (leanMassKg != null) "Lean Mass" else "Waist",
                    value = if (leanMassKg != null) {
                        String.format(Locale.US, "%.1f", leanMassKg)
                    } else {
                        latest?.waistCm?.let { String.format(Locale.US, "%.1f", it) } ?: "—"
                    },
                    unit = when {
                        leanMassKg != null -> "kg"
                        latest?.waistCm != null -> "cm"
                        else -> ""
                    },
                    delta = if (leanMassKg == null) computeDelta(measurements, MeasurementMetric.WAIST) else null,
                    preferLower = leanMassKg == null,
                    accent = if (leanMassKg != null) EmeraldAction else AmberCarbs,
                    modifier = Modifier.weight(1f)
                )
            }

            // Metric selector chips for progress chart
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(MeasurementMetric.entries) { metric ->
                    val count = measurements.count { metric.extract(it) != null }
                    FilterChip(
                        selected = selectedMetric == metric,
                        onClick = { selectedMetric = metric },
                        label = {
                            Text(
                                text = if (count > 0) "${metric.label} ($count)" else metric.label,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        modifier = Modifier.testTag("measurement_chip_${metric.name.lowercase()}")
                    )
                }
            }

            // Progress chart for selected metric
            MeasurementTrendChart(
                metric = selectedMetric,
                points = series
            )

            // Secondary muscle circumferences summary grid
            if (latest != null) {
                val circumferences = listOf(
                    MeasurementMetric.CHEST,
                    MeasurementMetric.WAIST,
                    MeasurementMetric.HIPS,
                    MeasurementMetric.ARMS,
                    MeasurementMetric.THIGHS,
                    MeasurementMetric.CALVES,
                    MeasurementMetric.NECK
                ).mapNotNull { m ->
                    m.extract(latest)?.let { v -> Triple(m, v, computeDelta(measurements, m)) }
                }

                if (circumferences.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        circumferences.forEach { (m, value, delta) ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedMetric = m }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(m.accent)
                                    )
                                    Text(
                                        text = "${m.label} ${String.format(Locale.US, "%.1f", value)}${m.unit}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                    if (delta != null && kotlin.math.abs(delta) >= 0.05f) {
                                        val sign = if (delta > 0f) "+" else ""
                                        Text(
                                            text = "$sign${String.format(Locale.US, "%.1f", delta)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if ((m.preferLower && delta <= 0f) || (!m.preferLower && delta >= 0f)) {
                                                EmeraldAction
                                            } else CoralBurn
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Recent history rows (last 5 entries)
            if (measurements.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Recent Check-Ins",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    measurements.takeLast(4).reversed().forEach { entry ->
                        val summaryParts = buildList {
                            entry.weightKg?.let { add("${String.format(Locale.US, "%.1f", it)} kg") }
                            entry.bodyFatPct?.let { add("${String.format(Locale.US, "%.1f", it)}% BF") }
                            entry.waistCm?.let { add("Waist ${String.format(Locale.US, "%.1f", it)}") }
                            entry.chestCm?.let { add("Chest ${String.format(Locale.US, "%.1f", it)}") }
                            entry.armsCm?.let { add("Arms ${String.format(Locale.US, "%.1f", it)}") }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 12.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.dateKey,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                    Text(
                                        text = summaryParts.joinToString(" • ").ifEmpty { "Entry logged" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteMeasurement(entry.dateKey) },
                                    modifier = Modifier.testTag("delete_measurement_${entry.dateKey}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete measurement for ${entry.dateKey}",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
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

private fun computeDelta(entries: List<BodyMeasurementEntity>, metric: MeasurementMetric): Float? {
    val values = entries.mapNotNull(metric.extract)
    return if (values.size >= 2) values.last() - values.first() else null
}

@Composable
private fun SnapshotMiniTile(
    label: String,
    value: String,
    unit: String,
    delta: Float?,
    preferLower: Boolean,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.09f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                    maxLines = 1
                )
                if (unit.isNotEmpty()) {
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent.copy(alpha = 0.85f),
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }
            if (delta != null && kotlin.math.abs(delta) >= 0.05f) {
                val positiveChange = (preferLower && delta <= 0f) || (!preferLower && delta >= 0f)
                val sign = if (delta > 0f) "+" else ""
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Icon(
                        imageVector = if (delta <= 0f) Icons.Rounded.TrendingDown else Icons.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = if (positiveChange) EmeraldAction else CoralBurn,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "$sign${String.format(Locale.US, "%.1f", delta)}$unit",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (positiveChange) EmeraldAction else CoralBurn
                    )
                }
            }
        }
    }
}

@Composable
fun MeasurementTrendChart(
    metric: MeasurementMetric,
    points: List<Pair<String, Float>>,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = modifier.fillMaxWidth()
        ) {
            Text(
                text = "No ${metric.label.lowercase()} entries yet. Tap Log to record your first ${metric.label.lowercase()} (${metric.unit}) reading.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(14.dp)
            )
        }
        return
    }

    val recent = points.takeLast(12)
    val rawMin = recent.minOf { it.second }
    val rawMax = recent.maxOf { it.second }
    val paddingRange = ((rawMax - rawMin) * 0.25f).coerceAtLeast(0.8f)
    val minV = rawMin - paddingRange
    val maxV = rawMax + paddingRange
    val range = (maxV - minV).coerceAtLeast(1f)
    val guideColor = MaterialTheme.colorScheme.outline
    val accent = metric.accent
    val delta = if (recent.size >= 2) recent.last().second - recent.first().second else null

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${metric.label} • Latest ${String.format(Locale.US, "%.1f", recent.last().second)} ${metric.unit}",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
            if (delta != null) {
                val sign = if (delta > 0f) "+" else ""
                val good = (metric.preferLower && delta <= 0f) || (!metric.preferLower && delta >= 0f)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = (if (good) EmeraldAction else CoralBurn).copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "$sign${String.format(Locale.US, "%.1f", delta)} ${metric.unit}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (good) EmeraldAction else CoralBurn,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
        ) {
            val w = size.width
            val h = size.height
            val padH = 18f
            val padV = 18f

            drawLine(guideColor, Offset(0f, padV), Offset(w, padV), strokeWidth = 1.5f)
            drawLine(guideColor, Offset(0f, h / 2f), Offset(w, h / 2f), strokeWidth = 1f)
            drawLine(guideColor, Offset(0f, h - padV), Offset(w, h - padV), strokeWidth = 1.5f)

            val coords = recent.mapIndexed { idx, (_, value) ->
                val x = if (recent.size == 1) w / 2f else padH + (idx.toFloat() / (recent.size - 1)) * (w - padH * 2f)
                val y = (h - padV) - ((value - minV) / range) * (h - padV * 2f)
                Offset(x, y)
            }

            if (coords.size >= 2) {
                val linePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) {
                        val prev = coords[i - 1]
                        val curr = coords[i]
                        val cx = (prev.x + curr.x) / 2f
                        cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
                    }
                }
                val areaPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, h - padV)
                    lineTo(coords.first().x, h - padV)
                    close()
                }
                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(accent.copy(alpha = 0.28f), Color.Transparent),
                        startY = padV,
                        endY = h - padV
                    )
                )
                drawPath(
                    path = linePath,
                    color = accent,
                    style = Stroke(width = 6f, cap = StrokeCap.Round)
                )
            }

            coords.forEachIndexed { idx, pt ->
                drawCircle(color = Color.White, radius = 9f, center = pt)
                drawCircle(
                    color = if (idx == coords.lastIndex) EmeraldAction else accent,
                    radius = 6f,
                    center = pt
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = "${recent.first().first.takeLast(5)} (${String.format(Locale.US, "%.1f", recent.first().second)})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Min ${String.format(Locale.US, "%.1f", rawMin)} / Max ${String.format(Locale.US, "%.1f", rawMax)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = recent.last().first.takeLast(5),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogBodyMeasurementSheet(
    latest: BodyMeasurementEntity?,
    fallbackWeightKg: Float,
    heightCm: Int,
    sex: BiologicalSex,
    onDismiss: () -> Unit,
    onSave: (BodyMeasurementEntity) -> Unit
) {
    fun fmt(v: Float?): String = v?.let { String.format(Locale.US, "%.1f", it) } ?: ""

    var weightText by remember { mutableStateOf(fmt(latest?.weightKg ?: fallbackWeightKg)) }
    var bodyFatText by remember { mutableStateOf(fmt(latest?.bodyFatPct)) }
    var neckText by remember { mutableStateOf(fmt(latest?.neckCm)) }
    var chestText by remember { mutableStateOf(fmt(latest?.chestCm)) }
    var waistText by remember { mutableStateOf(fmt(latest?.waistCm)) }
    var hipsText by remember { mutableStateOf(fmt(latest?.hipsCm)) }
    var armsText by remember { mutableStateOf(fmt(latest?.armsCm)) }
    var thighsText by remember { mutableStateOf(fmt(latest?.thighsCm)) }
    var calvesText by remember { mutableStateOf(fmt(latest?.calvesCm)) }
    var notesText by remember { mutableStateOf(latest?.notes ?: "") }
    var helperHint by remember { mutableStateOf<String?>(null) }

    val parsedWeight = weightText.toFloatOrNull()?.takeIf { it in 25f..300f }
    val parsedBodyFat = bodyFatText.toFloatOrNull()?.takeIf { it in 3f..65f }
    val parsedNeck = neckText.toFloatOrNull()?.takeIf { it in 20f..70f }
    val parsedChest = chestText.toFloatOrNull()?.takeIf { it in 50f..190f }
    val parsedWaist = waistText.toFloatOrNull()?.takeIf { it in 40f..190f }
    val parsedHips = hipsText.toFloatOrNull()?.takeIf { it in 50f..200f }
    val parsedArms = armsText.toFloatOrNull()?.takeIf { it in 15f..80f }
    val parsedThighs = thighsText.toFloatOrNull()?.takeIf { it in 25f..120f }
    val parsedCalves = calvesText.toFloatOrNull()?.takeIf { it in 18f..80f }

    val hasAnyValue = listOf(
        parsedWeight, parsedBodyFat, parsedNeck, parsedChest,
        parsedWaist, parsedHips, parsedArms, parsedThighs, parsedCalves
    ).any { it != null }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Straighten, contentDescription = null, tint = BerryFat)
                    Text("Log Measurements", style = MaterialTheme.typography.headlineMedium)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close body measurements sheet")
                }
            }

            Text(
                text = "Record any combination of metrics for today (${FormPulseRepository.todayDateKey()}). Weight syncs automatically with your calorie and hydration targets.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text("Body Composition", style = MaterialTheme.typography.titleSmall, color = SkyHydrate)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DecimalMetricField(weightText, { weightText = it }, "Weight (kg)", Modifier.weight(1f), "bm_weight_input")
                DecimalMetricField(bodyFatText, { bodyFatText = it }, "Body Fat (%)", Modifier.weight(1f), "bm_bf_input")
            }

            OutlinedButton(
                onClick = {
                    val est = FormPulseRepository.estimateBodyFatNavy(
                        sex = sex,
                        heightCm = heightCm,
                        neckCm = parsedNeck,
                        waistCm = parsedWaist,
                        hipsCm = parsedHips
                    )
                    if (est != null) {
                        bodyFatText = String.format(Locale.US, "%.1f", est)
                        helperHint = "Estimated using U.S. Navy method (${heightCm} cm height)"
                    } else {
                        helperHint = if (sex == BiologicalSex.FEMALE) {
                            "Enter Neck, Waist, and Hips (cm) to estimate body fat %."
                        } else {
                            "Enter Neck and Waist (cm) to estimate body fat %."
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("estimate_body_fat_button")
            ) {
                Icon(Icons.Rounded.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Estimate Body Fat % from Tape Measures")
            }

            helperHint?.let { hint ->
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldAction
                )
            }

            Text("Upper Body (cm)", style = MaterialTheme.typography.titleSmall, color = EmeraldAction)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DecimalMetricField(neckText, { neckText = it }, "Neck (cm)", Modifier.weight(1f), "bm_neck_input")
                DecimalMetricField(chestText, { chestText = it }, "Chest (cm)", Modifier.weight(1f), "bm_chest_input")
                DecimalMetricField(armsText, { armsText = it }, "Arms (cm)", Modifier.weight(1f), "bm_arms_input")
            }

            Text("Core & Lower Body (cm)", style = MaterialTheme.typography.titleSmall, color = AmberCarbs)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DecimalMetricField(waistText, { waistText = it }, "Waist (cm)", Modifier.weight(1f), "bm_waist_input")
                DecimalMetricField(hipsText, { hipsText = it }, "Hips (cm)", Modifier.weight(1f), "bm_hips_input")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DecimalMetricField(thighsText, { thighsText = it }, "Thighs (cm)", Modifier.weight(1f), "bm_thighs_input")
                DecimalMetricField(calvesText, { calvesText = it }, "Calves (cm)", Modifier.weight(1f), "bm_calves_input")
            }

            OutlinedTextField(
                value = notesText,
                onValueChange = { notesText = it },
                label = { Text("Notes (optional)") },
                placeholder = { Text("e.g., morning fasted check-in") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))
            Button(
                enabled = hasAnyValue,
                onClick = {
                    onSave(
                        BodyMeasurementEntity(
                            dateKey = FormPulseRepository.todayDateKey(),
                            weightKg = parsedWeight,
                            bodyFatPct = parsedBodyFat,
                            neckCm = parsedNeck,
                            chestCm = parsedChest,
                            waistCm = parsedWaist,
                            hipsCm = parsedHips,
                            armsCm = parsedArms,
                            thighsCm = parsedThighs,
                            calvesCm = parsedCalves,
                            notes = notesText.trim()
                        )
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_body_measurements_button")
            ) {
                Text("Save Measurements", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
private fun DecimalMetricField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    testTag: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            val filtered = raw.filter { it.isDigit() || it == '.' }
            if (filtered.count { it == '.' } <= 1) {
                onValueChange(filtered)
            }
        },
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier.testTag(testTag)
    )
}
