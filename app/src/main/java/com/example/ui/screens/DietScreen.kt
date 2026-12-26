package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.MealLogEntity
import com.example.data.model.DietPersona
import com.example.data.model.MealPlanItem
import com.example.ui.FormPulseUiState
import com.example.ui.components.ActiveGenderAgePlanBanner
import com.example.ui.components.CalorieMacroDashboardCard
import com.example.ui.components.HydrationTrackerWidget
import com.example.ui.components.LocalCoilImage
import com.example.ui.theme.AmberCarbs
import com.example.ui.theme.BerryFat
import com.example.ui.theme.CoralBurn
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.SkyHydrate
import com.example.ui.theme.VoltLime

@Composable
fun DietScreen(
    state: FormPulseUiState,
    onSelectPersona: (DietPersona) -> Unit,
    onToggleLogPlanMeal: (MealPlanItem) -> Unit,
    onPreviewMeal: (MealPlanItem) -> Unit,
    onAddCustomMealClick: () -> Unit,
    onOpenGroceryList: () -> Unit,
    onOpenAiDietGenerator: () -> Unit,
    onDeleteMealLog: (Int) -> Unit,
    onAdjustWater: (Int) -> Unit,
    onOpenGenderAgePlans: () -> Unit,
    onOpenCalorieDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Editorial Diet Hero Banner
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ObsidianInk,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 8.5f)
                ) {
                    LocalCoilImage(
                        drawableRes = R.drawable.img_diet_hero_1798186825014,
                        contentDescription = "Balanced meal prep bowls",
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.22f),
                                        Color.Black.copy(alpha = 0.85f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = VoltLime
                        ) {
                            Text(
                                text = state.dietPersona.badge.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ObsidianInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${state.dietPersona.title} Plan",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White
                        )
                        Text(
                            text = "${state.dietPersona.proteinPct}% Protein • ${state.dietPersona.carbsPct}% Carbs • ${state.dietPersona.fatPct}% Fat",
                            style = MaterialTheme.typography.labelMedium,
                            color = VoltLime
                        )
                    }
                }
            }
        }

        // Active Men/Women Age Group Nutrition & Training Track
        item {
            ActiveGenderAgePlanBanner(
                plan = state.activeDemographicPlan,
                onExplorePlans = onOpenGenderAgePlans
            )
        }

        // Daily Calorie Tracking & Macro Breakdown Dashboard (Compose Canvas Charts)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CalorieMacroDashboardCard(
                    persona = state.dietPersona,
                    targets = state.macroTargets,
                    caloriesIn = state.todayCaloriesIn,
                    proteinIn = state.todayProteinGrams,
                    carbsIn = state.todayCarbsGrams,
                    fatIn = state.todayFatGrams,
                    todayMealLogs = state.todayMealLogs,
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(onClick = onOpenCalorieDashboard)
                        .testTag("diet_open_calorie_dashboard_card")
                )
                Button(
                    onClick = onOpenCalorieDashboard,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("open_full_calorie_dashboard_button")
                ) {
                    Text(
                        text = "Open Full Calorie & Macro Dashboard",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // Tailored AI Diet Plan Generator Banner
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ObsidianInk,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onOpenAiDietGenerator)
                    .testTag("open_ai_diet_generator_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(ObsidianInk, Color(0xFF15382A))
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = VoltLime,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = ObsidianInk,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tailored Diet Plan Generator",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "Generate healthy meals for ${state.fitnessGoal.label} & ${state.macroTargets.calories} kcal",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = VoltLime
                    ) {
                        Text(
                            text = "Create",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianInk,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Diet Persona / Body-Type Selector (9 distinct diets)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select Dietary Type", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Plans automatically adapt macros & meal recommendations for your lifestyle",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(DietPersona.entries) { persona ->
                        val selected = persona == state.dietPersona
                        Surface(
                            modifier = Modifier
                                .width(168.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onSelectPersona(persona) }
                                .testTag("diet_persona_${persona.name.lowercase()}"),
                            shape = RoundedCornerShape(18.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = persona.badge.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) VoltLime else EmeraldAction
                                )
                                Text(
                                    text = persona.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = persona.targetAudience,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Personalized Meal Recommendation Banner based on remaining post-workout calories
        if (state.recommendedNextMeals.isNotEmpty()) {
            item {
                val pick = state.recommendedNextMeals.first()
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = EmeraldAction.copy(alpha = 0.11f),
                    border = BorderStroke(1.dp, EmeraldAction.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onPreviewMeal(pick) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = EmeraldAction,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "BEST MATCH FOR ${state.caloriesRemaining.coerceAtLeast(0)} KCAL LEFT",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldAction
                            )
                            Text(text = pick.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${pick.calories} kcal • ${pick.proteinGrams}g P • ${pick.prepMinutes}m prep",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "View",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldAction
                        )
                    }
                }
            }
        }

        // Daily Recommended Meals header with Prep List & Custom Meal actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recommended Meals",
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenGroceryList)
                            .testTag("open_grocery_list_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.ShoppingBasket, contentDescription = "Open grocery prep list", modifier = Modifier.size(16.dp))
                            Text("Prep", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    Button(
                        onClick = onAddCustomMealClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("add_custom_meal_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Custom", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        items(state.personaMeals, key = { it.id }) { meal ->
            val isLogged = meal.id in state.loggedPlanMealIds
            MealPlanCard(
                meal = meal,
                isLogged = isLogged,
                onCardClick = { onPreviewMeal(meal) },
                onToggleLog = { onToggleLogPlanMeal(meal) }
            )
        }

        // Daily Water Intake Tracker Widget
        item {
            HydrationTrackerWidget(
                currentMl = state.todayWaterMl,
                targetMl = state.macroTargets.waterMl,
                workoutBurnBonusKcal = state.macroTargets.workoutBurnBonus,
                onAdjustWater = onAdjustWater,
                testTagPrefix = "diet_hydration"
            )
        }

        // Logged food history for today
        item {
            Text(
                text = "Today's Food Log (${state.todayMealLogs.size})",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (state.todayMealLogs.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("No meals logged yet today", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Tap Log on any recommended meal above or add a custom food item.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(state.todayMealLogs, key = { "log_${it.id}" }) { log ->
                LoggedMealRow(log = log, onDelete = { onDeleteMealLog(log.id) })
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun MealPlanCard(
    meal: MealPlanItem,
    isLogged: Boolean,
    onCardClick: () -> Unit,
    onToggleLog: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onCardClick)
            .testTag("meal_plan_card_${meal.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isLogged) EmeraldAction.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = meal.category.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldAction
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${meal.prepMinutes}m", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = meal.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = meal.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onToggleLog,
                    modifier = Modifier.testTag("meal_log_button_${meal.id}")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isLogged) EmeraldAction else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isLogged) Icons.Rounded.CheckCircle else Icons.Rounded.Add,
                                contentDescription = if (isLogged) "Remove meal from log" else "Log meal",
                                tint = if (isLogged) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                MacroBadge("${meal.calories} kcal", CoralBurn)
                MacroBadge("${meal.proteinGrams}g P", EmeraldAction)
                MacroBadge("${meal.carbsGrams}g C", AmberCarbs)
                MacroBadge("${meal.fatGrams}g F", BerryFat)
            }
        }
    }
}

@Composable
private fun MacroBadge(text: String, color: Color) {
    Surface(shape = RoundedCornerShape(999.dp), color = color.copy(alpha = 0.12f)) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun LoggedMealRow(
    log: MealLogEntity,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(log.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = CoralBurn, modifier = Modifier.size(13.dp))
                    Text(
                        text = "${log.calories} kcal • P:${log.proteinGrams}g C:${log.carbsGrams}g F:${log.fatGrams}g",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_meal_${log.id}")) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete meal", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
