package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlaylistAddCheck
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.AiDietRequest
import com.example.ai.AiDietUiState
import com.example.ai.AiGeneratedMeal
import com.example.ai.AiModelMode
import com.example.ai.CuisinePreference
import com.example.ai.DietPlanScope
import com.example.ai.PrepSpeedOption
import com.example.data.model.BiologicalSex
import com.example.data.model.DietPersona
import com.example.data.model.FitnessGoal
import com.example.data.model.MacroTargets
import com.example.ui.components.AiModelCreditsBar
import com.example.ui.theme.AmberCarbs
import com.example.ui.theme.BerryFat
import com.example.ui.theme.CoralBurn
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.VoltLime

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiDietGeneratorScreen(
    fitnessGoal: FitnessGoal,
    dietPersona: DietPersona,
    targets: MacroTargets,
    caloriesRemaining: Int,
    userSex: BiologicalSex = BiologicalSex.MALE,
    userAge: Int = 29,
    loggedPlanMealIds: Set<String>,
    aiEnabled: Boolean,
    modelMode: AiModelMode,
    isProMember: Boolean,
    ownsLegacyAi: Boolean,
    remainingFreeCredits: Int,
    bonusCredits: Int,
    uiState: AiDietUiState,
    onSelectModelMode: (AiModelMode) -> Unit,
    onOpenPaywall: () -> Unit,
    onWatchRewardedAd: () -> Unit,
    onGenerate: (AiDietRequest) -> Unit,
    onLogMeal: (AiGeneratedMeal) -> Unit,
    onLogAllMeals: (List<AiGeneratedMeal>) -> Unit,
    onResetGenerator: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    var scope by remember { mutableStateOf(DietPlanScope.FULL_DAY) }
    var prepSpeed by remember { mutableStateOf(PrepSpeedOption.BALANCED) }
    var cuisine by remember { mutableStateOf(CuisinePreference.ANY) }
    var exclusions by remember { mutableStateOf("") }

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
                        modifier = Modifier.testTag("ai_diet_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Close diet plan generator"
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tailored Diet Plan Generator",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${fitnessGoal.label} • ${dietPersona.title}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    if (uiState is AiDietUiState.Success || uiState is AiDietUiState.Error) {
                        TextButton(
                            onClick = onResetGenerator,
                            modifier = Modifier.testTag("ai_diet_new_button")
                        ) {
                            Text("New")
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
                // Synced Goal Summary Banner
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = ObsidianInk,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(ObsidianInk, Color(0xFF143528))
                                    )
                                )
                                .padding(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(shape = CircleShape, color = VoltLime, modifier = Modifier.size(26.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(15.dp))
                                        }
                                    }
                                    Text(
                                        text = "SYNCED TO YOUR DAILY TARGETS",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = VoltLime
                                    )
                                }
                                Text(
                                    text = "${targets.calories} kcal/day • ${targets.proteinGrams}g P • ${targets.carbsGrams}g C • ${targets.fatGrams}g F",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = if (targets.workoutBurnBonus > 0) {
                                        "Includes +${targets.workoutBurnBonus} kcal workout burn • ${caloriesRemaining.coerceAtLeast(0)} kcal left today"
                                    } else {
                                        "${caloriesRemaining.coerceAtLeast(0)} kcal left today • Complete a workout to boost your budget"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                            }
                        }
                    }
                }

                item {
                    AiModelCreditsBar(
                        aiEnabled = aiEnabled,
                        modelMode = modelMode,
                        isProMember = isProMember,
                        ownsLegacyAi = ownsLegacyAi,
                        remainingFreeCredits = remainingFreeCredits,
                        bonusCredits = bonusCredits,
                        onSelectModelMode = onSelectModelMode,
                        onOpenPaywall = onOpenPaywall,
                        onWatchRewardedAd = onWatchRewardedAd
                    )
                }

                when (uiState) {
                    is AiDietUiState.Idle -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    // Plan Scope
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("What should we generate?", style = MaterialTheme.typography.titleMedium)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            DietPlanScope.entries.forEach { option ->
                                                val selected = scope == option
                                                Surface(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .clickable { scope = option }
                                                        .testTag("diet_scope_${option.name.lowercase()}"),
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                                    border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(12.dp),
                                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                                    ) {
                                                        Text(
                                                            text = option.label,
                                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                                        )
                                                        Text(
                                                            text = option.detail,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 2
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // Prep Time
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("Prep Time", style = MaterialTheme.typography.titleMedium)
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            PrepSpeedOption.entries.forEach { opt ->
                                                FilterChip(
                                                    selected = prepSpeed == opt,
                                                    onClick = { prepSpeed = opt },
                                                    label = { Text(opt.label) },
                                                    modifier = Modifier.testTag("prep_speed_${opt.name.lowercase()}")
                                                )
                                            }
                                        }
                                    }

                                    // Cuisine Style
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("Flavor & Cuisine", style = MaterialTheme.typography.titleMedium)
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            CuisinePreference.entries.forEach { opt ->
                                                FilterChip(
                                                    selected = cuisine == opt,
                                                    onClick = { cuisine = opt },
                                                    label = { Text(opt.label) },
                                                    modifier = Modifier.testTag("cuisine_${opt.name.lowercase()}")
                                                )
                                            }
                                        }
                                    }

                                    // Allergies / Exclusions
                                    OutlinedTextField(
                                        value = exclusions,
                                        onValueChange = { exclusions = it },
                                        label = { Text("Allergies or foods to avoid (optional)") },
                                        placeholder = { Text("e.g., peanuts, shellfish, dairy") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("diet_exclusions_input")
                                    )

                                    Button(
                                        onClick = {
                                            onGenerate(
                                                AiDietRequest(
                                                    fitnessGoal = fitnessGoal,
                                                    dietPersona = dietPersona,
                                                    targetCalories = targets.calories,
                                                    targetProteinGrams = targets.proteinGrams,
                                                    targetCarbsGrams = targets.carbsGrams,
                                                    targetFatGrams = targets.fatGrams,
                                                    caloriesRemaining = caloriesRemaining,
                                                    workoutBurnToday = targets.workoutBurnBonus,
                                                    scope = scope,
                                                    prepSpeed = prepSpeed,
                                                    cuisine = cuisine,
                                                    exclusions = exclusions,
                                                    userSex = userSex,
                                                    userAge = userAge
                                                )
                                            )
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(54.dp)
                                            .testTag("generate_ai_diet_button")
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(19.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Generate Tailored Meal Plan",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    is AiDietUiState.Loading -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp, vertical = 36.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.tertiary,
                                        strokeWidth = 3.5.dp
                                    )
                                    Text(
                                        text = uiState.statusMessage,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Tailoring healthy meals to your ${dietPersona.title} macro targets",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    is AiDietUiState.Error -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = CoralBurn.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, CoralBurn.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = CoralBurn)
                                        Text("Could not generate meal plan", style = MaterialTheme.typography.titleMedium, color = CoralBurn)
                                    }
                                    Text(
                                        text = uiState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = {
                                                onGenerate(
                                                    AiDietRequest(
                                                        fitnessGoal = fitnessGoal,
                                                        dietPersona = dietPersona,
                                                        targetCalories = targets.calories,
                                                        targetProteinGrams = targets.proteinGrams,
                                                        targetCarbsGrams = targets.carbsGrams,
                                                        targetFatGrams = targets.fatGrams,
                                                        caloriesRemaining = caloriesRemaining,
                                                        workoutBurnToday = targets.workoutBurnBonus,
                                                        scope = scope,
                                                        prepSpeed = prepSpeed,
                                                        cuisine = cuisine,
                                                        exclusions = exclusions,
                                                        userSex = userSex,
                                                        userAge = userAge
                                                    )
                                                )
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = CoralBurn),
                                            modifier = Modifier.height(48.dp).testTag("retry_ai_diet_button")
                                        ) {
                                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Retry")
                                        }
                                        OutlinedButton(
                                            onClick = onResetGenerator,
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text("Edit Options")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is AiDietUiState.Success -> {
                        val result = uiState.result
                        item {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, EmeraldAction.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = result.planTitle,
                                        style = MaterialTheme.typography.headlineSmall
                                    )
                                    Text(
                                        text = result.strategySummary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        MacroChip("${result.dailyCaloriesEstimate} kcal", CoralBurn)
                                        MacroChip("${result.totalProteinGrams}g P", EmeraldAction)
                                        MacroChip("${result.totalCarbsGrams}g C", AmberCarbs)
                                        MacroChip("${result.totalFatGrams}g F", BerryFat)
                                    }
                                    val unloggedCount = result.meals.count { it.id !in loggedPlanMealIds }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Button(
                                            onClick = { onLogAllMeals(result.meals) },
                                            enabled = unloggedCount > 0,
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("log_all_ai_meals_button")
                                        ) {
                                            Icon(Icons.Rounded.PlaylistAddCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(if (unloggedCount > 0) "Log All ($unloggedCount)" else "All Logged")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                onGenerate(
                                                    AiDietRequest(
                                                        fitnessGoal = fitnessGoal,
                                                        dietPersona = dietPersona,
                                                        targetCalories = targets.calories,
                                                        targetProteinGrams = targets.proteinGrams,
                                                        targetCarbsGrams = targets.carbsGrams,
                                                        targetFatGrams = targets.fatGrams,
                                                        caloriesRemaining = caloriesRemaining,
                                                        workoutBurnToday = targets.workoutBurnBonus,
                                                        scope = scope,
                                                        prepSpeed = prepSpeed,
                                                        cuisine = cuisine,
                                                        exclusions = exclusions,
                                                        userSex = userSex,
                                                        userAge = userAge
                                                    )
                                                )
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Regenerate")
                                        }
                                    }
                                }
                            }
                        }

                        items(result.meals, key = { it.id }) { meal ->
                            val isLogged = meal.id in loggedPlanMealIds
                            AiGeneratedMealCard(
                                meal = meal,
                                isLogged = isLogged,
                                onToggleLog = { onLogMeal(meal) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiGeneratedMealCard(
    meal: AiGeneratedMeal,
    isLogged: Boolean,
    onToggleLog: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isLogged) 1.5.dp else 1.dp,
            color = if (isLogged) EmeraldAction else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Restaurant,
                        contentDescription = null,
                        tint = EmeraldAction,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = meal.category.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = EmeraldAction
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = meal.benefitTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "${meal.prepMinutes}m",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = meal.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = meal.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MacroChip("${meal.calories} kcal", CoralBurn)
                MacroChip("${meal.proteinGrams}g P", EmeraldAction)
                MacroChip("${meal.carbsGrams}g C", AmberCarbs)
                MacroChip("${meal.fatGrams}g F", BerryFat)
            }

            Text(
                text = "Ingredients: ${meal.ingredients.joinToString(" • ")}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = CoralBurn, modifier = Modifier.size(15.dp))
                    Text(
                        text = "${meal.fiberGrams}g fiber",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onToggleLog,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isLogged) EmeraldAction else MaterialTheme.colorScheme.primary,
                        contentColor = if (isLogged) Color.White else MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    if (isLogged) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Logged")
                    } else {
                        Text("Log Meal")
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroChip(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.13f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
