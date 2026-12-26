package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.FormPulseRepository
import com.example.ui.theme.AmberCarbs
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoralBurn
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.SkyHydrate
import com.example.ui.theme.VoltLime
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DayActivitySummary(
    val dateKey: String,
    val workoutCount: Int = 0,
    val workoutMinutes: Int = 0,
    val caloriesBurned: Int = 0,
    val caloriesIn: Int = 0,
    val proteinGrams: Int = 0,
    val waterMl: Int = 0,
    val workoutGoalHit: Boolean = false,
    val hydrationGoalHit: Boolean = false,
    val nutritionGoalHit: Boolean = false
) {
    val goalsHitCount: Int
        get() = listOf(workoutGoalHit, hydrationGoalHit, nutritionGoalHit).count { it }

    val isPerfectDay: Boolean
        get() = goalsHitCount == 3
}

data class AchievementBadge(
    val id: String,
    val title: String,
    val subtitle: String,
    val progressLabel: String,
    val unlocked: Boolean,
    val accent: Color,
    val icon: ImageVector
)

@Composable
fun DailyGoalAchievementCard(
    workoutDoneToday: Boolean,
    todayWorkoutCount: Int,
    todayWaterMl: Int,
    targetWaterMl: Int,
    todayProteinGrams: Int,
    targetProteinGrams: Int,
    todayCaloriesIn: Int,
    targetCalories: Int,
    workoutsThisWeek: Int,
    weeklyWorkoutGoal: Int,
    streakDays: Int,
    onWorkoutClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val workoutProgress = if (workoutDoneToday) 1f else 0f
    val waterProgress = (todayWaterMl.toFloat() / targetWaterMl.coerceAtLeast(1)).coerceIn(0f, 1f)
    val proteinProgress = (todayProteinGrams.toFloat() / targetProteinGrams.coerceAtLeast(1)).coerceIn(0f, 1f)

    val nutritionGoalHit = proteinProgress >= 0.85f || (todayCaloriesIn in (targetCalories * 0.7f).toInt()..(targetCalories * 1.15f).toInt())
    val waterGoalHit = waterProgress >= 1f
    val goalsHit = listOf(workoutDoneToday, waterGoalHit, nutritionGoalHit).count { it }

    val animWorkout by animateFloatAsState(workoutProgress, tween(650), label = "ring_workout")
    val animWater by animateFloatAsState(waterProgress, tween(650), label = "ring_water")
    val animProtein by animateFloatAsState(proteinProgress, tween(650), label = "ring_protein")
    val weekProgress = (workoutsThisWeek.toFloat() / weeklyWorkoutGoal.coerceAtLeast(1)).coerceIn(0f, 1f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_goal_achievement_card"),
        shape = RoundedCornerShape(24.dp),
        color = ObsidianInk,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DAILY GOALS",
                        style = MaterialTheme.typography.labelSmall,
                        color = VoltLime
                    )
                    Text(
                        text = when (goalsHit) {
                            3 -> "Perfect Day Unlocked!"
                            2 -> "1 goal left today"
                            1 -> "Great start — keep going"
                            else -> "Lock in today's 3 rings"
                        },
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (streakDays > 0) CoralBurn.copy(alpha = 0.2f) else CharcoalElevated
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = if (streakDays > 0) CoralBurn else Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${streakDays}d streak",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (streakDays > 0) CoralBurn else Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            // Concentric 3-Ring Gauge + Goal Rows
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(modifier = Modifier.size(116.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 9.dp.toPx()
                        val gap = 12.dp.toPx()
                        val rings = listOf(
                            Triple(0f, VoltLime, animWorkout),
                            Triple(gap, SkyHydrate, animWater),
                            Triple(gap * 2f, CoralBurn, animProtein)
                        )
                        rings.forEach { (inset, color, progress) ->
                            val topLeft = androidx.compose.ui.geometry.Offset(inset + stroke / 2f, inset + stroke / 2f)
                            val arcSize = androidx.compose.ui.geometry.Size(
                                (size.width - (inset + stroke / 2f) * 2f).coerceAtLeast(1f),
                                (size.height - (inset + stroke / 2f) * 2f).coerceAtLeast(1f)
                            )
                            drawArc(
                                color = CharcoalElevated,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                            if (progress > 0.01f) {
                                drawArc(
                                    color = color,
                                    startAngle = -90f,
                                    sweepAngle = 360f * progress,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$goalsHit/3",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "DONE",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GoalRingRow(
                        icon = Icons.Rounded.FitnessCenter,
                        label = "Workout",
                        valueText = if (workoutDoneToday) "$todayWorkoutCount done" else "0 / 1 session",
                        achieved = workoutDoneToday,
                        accent = VoltLime,
                        onClick = onWorkoutClick
                    )
                    GoalRingRow(
                        icon = Icons.Rounded.WaterDrop,
                        label = "Hydration",
                        valueText = "$todayWaterMl / $targetWaterMl ml",
                        achieved = waterGoalHit,
                        accent = SkyHydrate
                    )
                    GoalRingRow(
                        icon = Icons.Rounded.Restaurant,
                        label = "Fuel & Protein",
                        valueText = "${todayProteinGrams}g / ${targetProteinGrams}g P",
                        achieved = nutritionGoalHit,
                        accent = CoralBurn
                    )
                }
            }

            // Weekly Consistency Bar
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CharcoalSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Weekly Training Target",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = "$workoutsThisWeek / $weeklyWorkoutGoal days",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (workoutsThisWeek >= weeklyWorkoutGoal) VoltLime else Color.White
                        )
                    }
                    LinearProgressIndicator(
                        progress = { weekProgress },
                        color = VoltLime,
                        trackColor = CharcoalElevated,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(99.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun GoalRingRow(
    icon: ImageVector,
    label: String,
    valueText: String,
    achieved: Boolean,
    accent: Color,
    onClick: (() -> Unit)? = null
) {
    val rowModifier = if (onClick != null) {
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
    } else {
        Modifier.fillMaxWidth()
    }
    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (achieved) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "$label goal achieved",
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun WorkoutStreakCalendarCard(
    activityByDate: Map<String, DayActivitySummary>,
    currentStreakDays: Int,
    longestStreakDays: Int,
    totalActiveDays: Int,
    modifier: Modifier = Modifier
) {
    var monthOffset by remember { mutableIntStateOf(0) } // 0 = current month, -1 = last month, etc.
    val todayKey = remember { FormPulseRepository.todayDateKey() }
    var selectedDateKey by remember { mutableStateOf(todayKey) }

    val monthCal = remember(monthOffset) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }
    val monthTitle = remember(monthOffset) {
        SimpleDateFormat("MMMM yyyy", Locale.US).format(monthCal.time)
    }
    val daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    // Monday = 0 .. Sunday = 6
    val leadingBlanks = remember(monthOffset) {
        when (monthCal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
    }

    val monthDateKeys = remember(monthOffset) {
        val c = (monthCal.clone() as Calendar)
        (1..daysInMonth).map { day ->
            c.set(Calendar.DAY_OF_MONTH, day)
            day to FormPulseRepository.formatDateKey(c.time)
        }
    }
    val trainedThisMonth = remember(monthDateKeys, activityByDate) {
        monthDateKeys.count { (_, key) -> (activityByDate[key]?.workoutCount ?: 0) > 0 }
    }
    val perfectDaysThisMonth = remember(monthDateKeys, activityByDate) {
        monthDateKeys.count { (_, key) -> activityByDate[key]?.isPerfectDay == true }
    }

    val selectedSummary = activityByDate[selectedDateKey] ?: DayActivitySummary(dateKey = selectedDateKey)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("workout_streak_calendar_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = CoralBurn.copy(alpha = 0.14f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = CoralBurn, modifier = Modifier.size(20.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Workout Streak Calendar", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "$trainedThisMonth active day${if (trainedThisMonth == 1) "" else "s"} • $perfectDaysThisMonth perfect day${if (perfectDaysThisMonth == 1) "" else "s"} in ${monthTitle.substringBefore(" ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 3 Streak KPI Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StreakMiniStat("Current", "${currentStreakDays}d", CoralBurn, Modifier.weight(1f))
                StreakMiniStat("Best Streak", "${longestStreakDays}d", AmberCarbs, Modifier.weight(1f))
                StreakMiniStat("Active Days", "$totalActiveDays", EmeraldAction, Modifier.weight(1f))
            }

            // Month navigation row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { monthOffset-- },
                    modifier = Modifier.testTag("calendar_prev_month")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous month")
                }
                Text(
                    text = monthTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                IconButton(
                    onClick = { if (monthOffset < 0) monthOffset++ },
                    enabled = monthOffset < 0,
                    modifier = Modifier.testTag("calendar_next_month")
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Next month",
                        tint = if (monthOffset < 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
                    )
                }
            }

            // Weekday labels
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                    Text(
                        text = d,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Monthly calendar grid
            val cells: List<Pair<Int, String>?> = List(leadingBlanks) { null } + monthDateKeys
            val rows = cells.chunked(7)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                rows.forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (i in 0..6) {
                            val cell = week.getOrNull(i)
                            if (cell == null) {
                                Spacer(modifier = Modifier.weight(1f).height(48.dp))
                            } else {
                                val (dayNum, dateKey) = cell
                                val summary = activityByDate[dateKey]
                                val isToday = dateKey == todayKey
                                val isSelected = dateKey == selectedDateKey
                                val bgColor = when {
                                    summary?.isPerfectDay == true -> ObsidianInk
                                    (summary?.workoutCount ?: 0) > 0 -> EmeraldAction.copy(alpha = 0.22f)
                                    summary != null && (summary.hydrationGoalHit || summary.nutritionGoalHit) -> SkyHydrate.copy(alpha = 0.16f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                }
                                val textColor = when {
                                    summary?.isPerfectDay == true -> VoltLime
                                    (summary?.workoutCount ?: 0) > 0 -> EmeraldAction
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                                val borderColor = when {
                                    isSelected -> CoralBurn
                                    isToday -> ObsidianInk
                                    else -> Color.Transparent
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = bgColor,
                                    border = if (borderColor != Color.Transparent) BorderStroke(1.5.dp, borderColor) else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { selectedDateKey = dateKey }
                                        .testTag("calendar_day_$dateKey")
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "$dayNum",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (isToday || (summary?.workoutCount ?: 0) > 0) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = textColor
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                            if ((summary?.workoutCount ?: 0) > 0) {
                                                Box(Modifier.size(4.dp).clip(CircleShape).background(if (summary?.isPerfectDay == true) VoltLime else EmeraldAction))
                                            }
                                            if (summary?.hydrationGoalHit == true) {
                                                Box(Modifier.size(4.dp).clip(CircleShape).background(SkyHydrate))
                                            }
                                            if (summary?.nutritionGoalHit == true) {
                                                Box(Modifier.size(4.dp).clip(CircleShape).background(CoralBurn))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendChip(EmeraldAction, "Workout")
                LegendChip(SkyHydrate, "Water")
                LegendChip(CoralBurn, "Fuel")
                LegendChip(ObsidianInk, "Perfect", dotInner = VoltLime)
            }

            // Selected Day Breakdown Panel
            AnimatedContent(targetState = selectedSummary, label = "selected_day_summary") { day ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (day.dateKey == todayKey) "Today (${day.dateKey})" else day.dateKey,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (day.isPerfectDay) ObsidianInk else EmeraldAction.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = if (day.isPerfectDay) "3/3 Perfect Day" else "${day.goalsHitCount}/3 Goals Hit",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (day.isPerfectDay) VoltLime else EmeraldAction,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            DayDetailMetric(
                                label = "Workout",
                                value = if (day.workoutCount > 0) "${day.workoutCount} (${day.caloriesBurned} kcal)" else "Rest day",
                                active = day.workoutGoalHit
                            )
                            DayDetailMetric(
                                label = "Water",
                                value = "${day.waterMl} ml",
                                active = day.hydrationGoalHit
                            )
                            DayDetailMetric(
                                label = "Fuel",
                                value = if (day.caloriesIn > 0) "${day.caloriesIn} kcal" else "Not logged",
                                active = day.nutritionGoalHit
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StreakMiniStat(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.22f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = color)
        }
    }
}

@Composable
private fun LegendChip(color: Color, label: String, dotInner: Color? = null) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color),
            contentAlignment = Alignment.Center
        ) {
            if (dotInner != null) {
                Box(Modifier.size(4.dp).clip(CircleShape).background(dotInner))
            }
        }
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DayDetailMetric(label: String, value: String, active: Boolean) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (active) EmeraldAction else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun AchievementBadgesCard(
    badges: List<AchievementBadge>,
    modifier: Modifier = Modifier
) {
    val unlockedCount = badges.count { it.unlocked }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("achievement_badges_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = CircleShape, color = AmberCarbs.copy(alpha = 0.14f), modifier = Modifier.size(40.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = AmberCarbs, modifier = Modifier.size(20.dp))
                        }
                    }
                    Column {
                        Text("Milestone Badges", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "$unlockedCount of ${badges.size} achievements unlocked",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(badges, key = { it.id }) { badge ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (badge.unlocked) badge.accent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(
                            1.dp,
                            if (badge.unlocked) badge.accent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.width(136.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(if (badge.unlocked) badge.accent else MaterialTheme.colorScheme.outline),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (badge.unlocked) badge.icon else Icons.Rounded.Lock,
                                        contentDescription = if (badge.unlocked) "${badge.title} unlocked" else "${badge.title} locked",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (badge.unlocked) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = badge.accent, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text(
                                text = badge.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = badge.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (badge.unlocked) "Unlocked" else badge.progressLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (badge.unlocked) badge.accent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
