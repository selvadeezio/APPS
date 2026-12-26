package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.MealLogEntity
import com.example.data.model.DailyCaloriePoint
import com.example.data.model.MealCategory
import com.example.ui.FormPulseUiState
import com.example.ui.theme.AmberCarbs
import com.example.ui.theme.BerryFat
import com.example.ui.theme.CoralBurn
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.SkyHydrate
import com.example.ui.theme.VoltLime
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Full-screen Daily Calorie Tracking & Macro Breakdown Dashboard built with Jetpack Compose Canvas charts.
 */
@Composable
fun CalorieMacroDashboardScreen(
    state: FormPulseUiState,
    onClose: () -> Unit,
    onAddMealClick: () -> Unit,
    onOpenAiDietGenerator: () -> Unit,
    onDeleteMealLog: (Int) -> Unit,
    onAdjustWater: (Int) -> Unit
) {
    BackHandler(onBack = onClose)

    var showTargetMacroSplit by remember { mutableStateOf(false) }

    val targets = state.macroTargets
    val goal = targets.calories.coerceAtLeast(1)
    val eaten = state.todayCaloriesIn
    val remaining = goal - eaten
    val isOverBudget = remaining < 0

    val ringProgress by animateFloatAsState(
        targetValue = (eaten.toFloat() / goal.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "dashboard_cal_ring"
    )

    val pKcal = state.todayProteinGrams * 4
    val cKcal = state.todayCarbsGrams * 4
    val fKcal = state.todayFatGrams * 9
    val loggedMacroKcal = pKcal + cKcal + fKcal

    val useTarget = showTargetMacroSplit || loggedMacroKcal == 0
    val pShare = if (useTarget) state.dietPersona.proteinPct / 100f else pKcal.toFloat() / loggedMacroKcal
    val cShare = if (useTarget) state.dietPersona.carbsPct / 100f else cKcal.toFloat() / loggedMacroKcal
    val fShare = if (useTarget) state.dietPersona.fatPct / 100f else fKcal.toFloat() / loggedMacroKcal

    val animPShare by animateFloatAsState(pShare, tween(550), label = "macro_share_p")
    val animCShare by animateFloatAsState(cShare, tween(550), label = "macro_share_c")
    val animFShare by animateFloatAsState(fShare, tween(550), label = "macro_share_f")

    val categoryCalories = remember(state.todayMealLogs) {
        MealCategory.entries.associateWith { cat ->
            state.todayMealLogs
                .filter { it.category.equals(cat.name, ignoreCase = true) }
                .sumOf { it.calories }
        }
    }

    val weeklyAvgIn = remember(state.weeklySeries) {
        val activeDays = state.weeklySeries.filter { it.caloriesIn > 0 }
        if (activeDays.isEmpty()) 0 else activeDays.sumOf { it.caloriesIn } / activeDays.size
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("calorie_dashboard_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Calorie & Macro Dashboard",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${state.dietPersona.title} • ${state.activeDemographicPlan.track.shortLabel} ${state.activeDemographicPlan.ageGroup.label} yrs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onAddMealClick,
                        modifier = Modifier.testTag("calorie_dashboard_add_meal_icon")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ObsidianInk,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Add meal",
                                    tint = VoltLime,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Hero Calorie Balance Ring & Equation Card
                item {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = ObsidianInk,
                        contentColor = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calorie_dashboard_hero_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF1A2229), ObsidianInk)
                                    )
                                )
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // Animated Ring Gauge
                                Box(
                                    modifier = Modifier.size(144.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.size(144.dp)) {
                                        val strokeWidth = 14.dp.toPx()
                                        val inset = 9.dp.toPx()
                                        val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                                        drawArc(
                                            color = Color.White.copy(alpha = 0.12f),
                                            startAngle = -90f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            topLeft = Offset(inset, inset),
                                            size = arcSize,
                                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                        )
                                        drawArc(
                                            color = if (isOverBudget) CoralBurn else VoltLime,
                                            startAngle = -90f,
                                            sweepAngle = ringProgress * 360f,
                                            useCenter = false,
                                            topLeft = Offset(inset, inset),
                                            size = arcSize,
                                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "${abs(remaining)}",
                                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                            color = if (isOverBudget) CoralBurn else Color.White
                                        )
                                        Text(
                                            text = if (isOverBudget) "KCAL OVER" else "KCAL LEFT",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isOverBudget) CoralBurn else VoltLime
                                        )
                                        Text(
                                            text = "${((eaten.toFloat() / goal) * 100f).roundToInt()}% of goal",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.68f)
                                        )
                                    }
                                }

                                // Right Equation Summary
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "DAILY ENERGY BUDGET",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VoltLime
                                    )
                                    EquationStatRow("Base Goal", "${targets.baseCalories} kcal", Color.White)
                                    EquationStatRow("Workout Burn", "+${targets.workoutBurnBonus} kcal", CoralBurn)
                                    EquationStatRow("Food Eaten", "−$eaten kcal", EmeraldAction)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(1.dp)
                                            .background(Color.White.copy(alpha = 0.14f))
                                    )
                                    EquationStatRow(
                                        label = "Adjusted Goal",
                                        value = "$goal kcal",
                                        valueColor = VoltLime,
                                        bold = true
                                    )
                                }
                            }

                            // Quick Action Buttons inside Hero
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onAddMealClick,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = VoltLime,
                                        contentColor = ObsidianInk
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("dashboard_log_meal_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Log Food", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                                }
                                OutlinedButton(
                                    onClick = onOpenAiDietGenerator,
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("dashboard_ai_meal_button")
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = VoltLime, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("AI Menu", color = Color.White, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }

                // 2. Macro Breakdown Donut Chart (Actual vs. Plan Target Toggle)
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dashboard_macro_breakdown_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Macro Breakdown", style = MaterialTheme.typography.titleLarge)
                                    Text(
                                        text = if (loggedMacroKcal == 0) {
                                            "Log meals to compare live vs. target"
                                        } else if (showTargetMacroSplit) {
                                            "Showing ${state.dietPersona.title} target split"
                                        } else {
                                            "Live calorie share from today's meals"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Row(modifier = Modifier.padding(3.dp)) {
                                        MiniTogglePill(
                                            label = "Actual",
                                            selected = !showTargetMacroSplit,
                                            onClick = { showTargetMacroSplit = false },
                                            testTag = "macro_toggle_actual"
                                        )
                                        MiniTogglePill(
                                            label = "Target",
                                            selected = showTargetMacroSplit,
                                            onClick = { showTargetMacroSplit = true },
                                            testTag = "macro_toggle_target"
                                        )
                                    }
                                }
                            }

                            // Donut Chart + Side Readouts
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(134.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.size(134.dp)) {
                                        val strokeWidth = 20.dp.toPx()
                                        val inset = 12.dp.toPx()
                                        val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                                        val pSweep = animPShare * 360f
                                        val cSweep = animCShare * 360f
                                        val fSweep = (360f - pSweep - cSweep).coerceAtLeast(0f)
                                        val gap = 2.5f

                                        drawArc(
                                            color = EmeraldAction,
                                            startAngle = -90f,
                                            sweepAngle = (pSweep - gap).coerceAtLeast(1f),
                                            useCenter = false,
                                            topLeft = Offset(inset, inset),
                                            size = arcSize,
                                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                        )
                                        drawArc(
                                            color = AmberCarbs,
                                            startAngle = -90f + pSweep,
                                            sweepAngle = (cSweep - gap).coerceAtLeast(1f),
                                            useCenter = false,
                                            topLeft = Offset(inset, inset),
                                            size = arcSize,
                                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                        )
                                        drawArc(
                                            color = BerryFat,
                                            startAngle = -90f + pSweep + cSweep,
                                            sweepAngle = (fSweep - gap).coerceAtLeast(1f),
                                            useCenter = false,
                                            topLeft = Offset(inset, inset),
                                            size = arcSize,
                                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = if (useTarget) "$goal" else "$loggedMacroKcal",
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            text = if (useTarget) "TARGET KCAL" else "MACRO KCAL",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    MacroDetailMeter(
                                        label = "Protein",
                                        gramsLogged = state.todayProteinGrams,
                                        gramsGoal = targets.proteinGrams,
                                        kcalValue = pKcal,
                                        pct = (pShare * 100f).roundToInt(),
                                        color = EmeraldAction
                                    )
                                    MacroDetailMeter(
                                        label = "Carbs",
                                        gramsLogged = state.todayCarbsGrams,
                                        gramsGoal = targets.carbsGrams,
                                        kcalValue = cKcal,
                                        pct = (cShare * 100f).roundToInt(),
                                        color = AmberCarbs
                                    )
                                    MacroDetailMeter(
                                        label = "Fat",
                                        gramsLogged = state.todayFatGrams,
                                        gramsGoal = targets.fatGrams,
                                        kcalValue = fKcal,
                                        pct = (fShare * 100f).roundToInt(),
                                        color = BerryFat
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. 7-Day Calorie Intake vs. Burn & Daily Goal Chart
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dashboard_weekly_chart_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("7-Day Calorie Trend", style = MaterialTheme.typography.titleLarge)
                                    Text(
                                        text = "Food intake vs. workout burn (dashed line = goal)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = EmeraldAction.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = if (weeklyAvgIn > 0) "Avg $weeklyAvgIn kcal" else "Start logging",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = EmeraldAction,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            WeeklyCalorieTrendChart(
                                points = state.weeklySeries,
                                goalCalories = goal
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LegendDot(EmeraldAction, "Calories In")
                                LegendDot(CoralBurn, "Workout Burn")
                                LegendDot(MaterialTheme.colorScheme.onSurfaceVariant, "Daily Goal")
                            }
                        }
                    }
                }

                // 4. Meal Category Calorie Distribution Bar Chart
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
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
                                Text("Meal Distribution", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    text = "${state.todayMealLogs.size} meal${if (state.todayMealLogs.size == 1) "" else "s"} logged",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            MealDistributionBars(
                                categoryCalories = categoryCalories,
                                totalCalories = eaten.coerceAtLeast(1)
                            )
                        }
                    }
                }

                // 5. Hydration Fuel Check
                item {
                    val waterGoal = targets.waterMl.coerceAtLeast(1)
                    val waterPct = (state.todayWaterMl.toFloat() / waterGoal).coerceIn(0f, 1f)
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = SkyHydrate.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, SkyHydrate.copy(alpha = 0.30f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = SkyHydrate.copy(alpha = 0.2f),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = SkyHydrate)
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Hydration • ${state.todayWaterMl} / ${targets.waterMl} ml",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                LinearProgressIndicator(
                                    progress = { waterPct },
                                    color = SkyHydrate,
                                    trackColor = SkyHydrate.copy(alpha = 0.18f),
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SkyHydrate,
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onAdjustWater(250) }
                                    .testTag("dashboard_add_water_250")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                    Text(
                                        text = "+250ml",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                // 6. Today's Logged Food Items
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Today's Food Log", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "$eaten kcal total",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldAction
                        )
                    }
                }

                if (state.todayMealLogs.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Restaurant,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(30.dp)
                                )
                                Text(
                                    text = "No meals logged yet today",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Add a meal to watch your live macro donut, bar charts, and remaining calorie budget update.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = onAddMealClick,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Log First Meal")
                                }
                            }
                        }
                    }
                } else {
                    items(state.todayMealLogs, key = { "dash_meal_${it.id}" }) { log ->
                        DashboardMealLogRow(
                            log = log,
                            onDelete = { onDeleteMealLog(log.id) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(18.dp)) }
            }
        }
    }
}

@Composable
private fun EquationStatRow(
    label: String,
    value: String,
    valueColor: Color,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = if (bold) 1f else 0.72f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold
            ),
            color = valueColor
        )
    }
}

@Composable
private fun MiniTogglePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = if (selected) ObsidianInk else Color.Transparent,
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (selected) VoltLime else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MacroDetailMeter(
    label: String,
    gramsLogged: Int,
    gramsGoal: Int,
    kcalValue: Int,
    pct: Int,
    color: Color
) {
    val safeGoal = gramsGoal.coerceAtLeast(1)
    val progress by animateFloatAsState(
        targetValue = (gramsLogged.toFloat() / safeGoal).coerceIn(0f, 1f),
        animationSpec = tween(600),
        label = "meter_$label"
    )
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
                Text(label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
            Text(
                text = "$pct% • ${kcalValue} kcal",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            color = color,
            trackColor = color.copy(alpha = 0.16f),
            strokeCap = StrokeCap.Round,
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(999.dp))
        )
        Text(
            text = "${gramsLogged}g / ${gramsGoal}g (${(gramsGoal - gramsLogged).coerceAtLeast(0)}g left)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun WeeklyCalorieTrendChart(
    points: List<DailyCaloriePoint>,
    goalCalories: Int
) {
    if (points.isEmpty()) return
    val maxVal = maxOf(
        goalCalories,
        points.maxOfOrNull { maxOf(it.caloriesIn, it.caloriesBurned) } ?: 1
    ).toFloat().coerceAtLeast(1f)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val goalLineColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val goalY = h - (goalCalories / maxVal) * (h - 14f) - 4f

                drawLine(
                    color = goalLineColor,
                    start = Offset(0f, goalY),
                    end = Offset(w, goalY),
                    strokeWidth = 2.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )

                val slotW = w / points.size
                val barW = (slotW * 0.28f).coerceAtLeast(8f)
                val gap = 4f
                val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())

                points.forEachIndexed { idx, pt ->
                    val centerX = slotW * idx + slotW / 2f
                    val inH = (pt.caloriesIn / maxVal) * (h - 14f)
                    val burnH = (pt.caloriesBurned / maxVal) * (h - 14f)

                    // Background slot
                    drawRoundRect(
                        color = trackColor.copy(alpha = 0.55f),
                        topLeft = Offset(centerX - barW - gap / 2f, 4f),
                        size = Size(barW, h - 8f),
                        cornerRadius = corner
                    )
                    if (pt.caloriesIn > 0) {
                        val barColor = if (pt.caloriesIn > goalCalories * 1.05f) CoralBurn else EmeraldAction
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(centerX - barW - gap / 2f, h - inH - 4f),
                            size = Size(barW, inH.coerceAtLeast(6f)),
                            cornerRadius = corner
                        )
                    }

                    // Burn bar
                    drawRoundRect(
                        color = trackColor.copy(alpha = 0.55f),
                        topLeft = Offset(centerX + gap / 2f, 4f),
                        size = Size(barW, h - 8f),
                        cornerRadius = corner
                    )
                    if (pt.caloriesBurned > 0) {
                        drawRoundRect(
                            color = CoralBurn,
                            topLeft = Offset(centerX + gap / 2f, h - burnH - 4f),
                            size = Size(barW, burnH.coerceAtLeast(6f)),
                            cornerRadius = corner
                        )
                    }
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEach { pt ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = pt.dayLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (pt.caloriesIn > 0) {
                        Text(
                            text = "${pt.caloriesIn}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MealDistributionBars(
    categoryCalories: Map<MealCategory, Int>,
    totalCalories: Int
) {
    val maxVal = maxOf(
        categoryCalories.values.maxOrNull() ?: 0,
        (totalCalories * 0.4f).toInt(),
        250
    ).coerceAtLeast(1)

    val colors = mapOf(
        MealCategory.BREAKFAST to AmberCarbs,
        MealCategory.LUNCH to EmeraldAction,
        MealCategory.SNACK to BerryFat,
        MealCategory.DINNER to CoralBurn
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MealCategory.entries.forEach { cat ->
            val kcal = categoryCalories[cat] ?: 0
            val sharePct = if (totalCalories > 0 && kcal > 0) ((kcal.toFloat() / totalCalories) * 100f).roundToInt() else 0
            val ratio by animateFloatAsState(
                targetValue = (kcal.toFloat() / maxVal).coerceIn(0f, 1f),
                animationSpec = tween(550),
                label = "dist_${cat.name}"
            )
            val color = colors[cat] ?: EmeraldAction

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(color))
                        Text(cat.label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                    }
                    Text(
                        text = if (kcal > 0) "$kcal kcal ($sharePct%)" else "0 kcal",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (kcal > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                ) {
                    val corner = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                    drawRoundRect(color = trackColor, cornerRadius = corner)
                    if (ratio > 0f) {
                        drawRoundRect(
                            color = color,
                            size = Size((size.width * ratio).coerceAtLeast(10f), size.height),
                            cornerRadius = corner
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DashboardMealLogRow(
    log: MealLogEntity,
    onDelete: () -> Unit
) {
    val catColor = when (log.category.uppercase()) {
        "BREAKFAST" -> AmberCarbs
        "LUNCH" -> EmeraldAction
        "SNACK" -> BerryFat
        else -> CoralBurn
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(catColor)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = log.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${log.category.lowercase().replaceFirstChar { it.uppercase() }} • ${log.proteinGrams}g P • ${log.carbsGrams}g C • ${log.fatGrams}g F",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = CoralBurn, modifier = Modifier.size(14.dp))
                Text(
                    text = "${log.calories}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = CoralBurn
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete meal",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
