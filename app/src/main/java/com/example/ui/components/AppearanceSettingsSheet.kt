package com.example.ui.components

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.AccentTheme
import com.example.ui.theme.BackgroundPreset
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Full-bleed background layer rendered behind the Scaffold when the user picks
 * a gradient, studio photo, or custom gallery image. Applies a theme-aware scrim
 * so foreground cards and text remain crisp and legible.
 */
@Composable
fun AppBackgroundLayer(
    preset: BackgroundPreset,
    customImagePath: String?,
    dimAlpha: Float,
    modifier: Modifier = Modifier
) {
    val baseBg = MaterialTheme.colorScheme.background
    val clampedDim = dimAlpha.coerceIn(0.45f, 0.95f)

    Box(modifier = modifier.fillMaxSize().background(baseBg)) {
        when (preset) {
            BackgroundPreset.NONE -> Unit
            BackgroundPreset.GRADIENT_MINT -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF0E7A4B).copy(alpha = 0.28f),
                                    Color(0xFFC6F432).copy(alpha = 0.20f),
                                    Color(0xFF1E78C8).copy(alpha = 0.18f)
                                )
                            )
                        )
                )
            }
            BackgroundPreset.GRADIENT_SUNSET -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFFFF5D3A).copy(alpha = 0.30f),
                                    Color(0xFFE08B1B).copy(alpha = 0.22f),
                                    Color(0xFF8B5CF6).copy(alpha = 0.24f)
                                )
                            )
                        )
                )
            }
            BackgroundPreset.GRADIENT_MIDNIGHT -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF0F2027).copy(alpha = 0.65f),
                                    Color(0xFF203A43).copy(alpha = 0.55f),
                                    Color(0xFF2C5364).copy(alpha = 0.50f)
                                )
                            )
                        )
                )
            }
            BackgroundPreset.WORKOUT -> BackgroundImageRes(R.drawable.img_hero_workout_1798186823768)
            BackgroundPreset.HOME -> BackgroundImageRes(R.drawable.img_no_equipment_1798186823163)
            BackgroundPreset.GYM -> BackgroundImageRes(R.drawable.img_with_equipment_1798186823414)
            BackgroundPreset.DIET -> BackgroundImageRes(R.drawable.img_diet_hero_1798186825014)
            BackgroundPreset.CUSTOM -> {
                val file = customImagePath?.let { File(it) }?.takeIf { it.exists() }
                if (file != null) {
                    AsyncImage(
                        model = file,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        if (preset != BackgroundPreset.NONE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(baseBg.copy(alpha = clampedDim))
            )
        }
    }
}

@Composable
private fun BackgroundImageRes(resId: Int) {
    Image(
        painter = painterResource(id = resId),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
    )
}

private suspend fun copyPickedImageToPrivateStorage(
    context: Context,
    uri: Uri,
    previousPath: String?
): String? = withContext(Dispatchers.IO) {
    runCatching {
        val dir = File(context.filesDir, "backgrounds").apply { mkdirs() }
        val target = File(dir, "custom_bg_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            target.outputStream().use { output ->
                input.copyTo(output)
            }
        } ?: return@withContext null

        // Clean up older custom image to keep storage tidy
        previousPath?.let { old ->
            val oldFile = File(old)
            if (oldFile.exists() && oldFile.absolutePath != target.absolutePath) {
                oldFile.delete()
            }
        }
        target.absolutePath
    }.getOrNull()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceSettingsSheet(
    themeMode: ThemeMode,
    accentTheme: AccentTheme,
    backgroundPreset: BackgroundPreset,
    customBackgroundPath: String?,
    backgroundDimAlpha: Float,
    onUpdateAppearance: (
        themeMode: ThemeMode,
        accentTheme: AccentTheme,
        backgroundPreset: BackgroundPreset,
        customBackgroundPath: String?,
        backgroundDimAlpha: Float
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Zero-permission Android Photo Picker (Play Policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val savedPath = copyPickedImageToPrivateStorage(context, uri, customBackgroundPath)
                if (savedPath != null) {
                    onUpdateAppearance(
                        themeMode,
                        accentTheme,
                        BackgroundPreset.CUSTOM,
                        savedPath,
                        backgroundDimAlpha
                    )
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                    Column {
                        Text("Theme & Background", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "Customize colors, dark mode & wallpaper",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                TextButton(
                    onClick = {
                        onUpdateAppearance(
                            ThemeMode.SYSTEM,
                            AccentTheme.VOLT,
                            BackgroundPreset.NONE,
                            customBackgroundPath,
                            0.80f
                        )
                    },
                    modifier = Modifier.testTag("appearance_reset_button")
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset")
                }
            }

            // 1. Theme Mode Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Display Theme", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = mode == themeMode
                        val icon = when (mode) {
                            ThemeMode.SYSTEM -> Icons.Rounded.PhoneAndroid
                            ThemeMode.LIGHT -> Icons.Rounded.LightMode
                            ThemeMode.DARK -> Icons.Rounded.DarkMode
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onUpdateAppearance(mode, accentTheme, backgroundPreset, customBackgroundPath, backgroundDimAlpha)
                                }
                                .testTag("theme_mode_${mode.name.lowercase()}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = mode.label,
                                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // 2. Accent Palette Swatches
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Accent Color", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AccentTheme.entries.forEach { accent ->
                        val selected = accent == accentTheme
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onUpdateAppearance(themeMode, accent, backgroundPreset, customBackgroundPath, backgroundDimAlpha)
                                }
                                .padding(4.dp)
                                .testTag("accent_swatch_${accent.name.lowercase()}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(accent.swatchColor)
                                    .then(
                                        if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                        else Modifier.border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "${accent.label} selected",
                                        tint = Color(0xFF111418),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Text(
                                text = accent.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 3. Background Preset & Photo Gallery
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("App Background", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("pick_custom_background_button")
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("My Photo")
                    }
                }

                val presetsToShow = BackgroundPreset.entries.filter {
                    it != BackgroundPreset.CUSTOM || !customBackgroundPath.isNullOrBlank()
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(presetsToShow) { preset ->
                        val selected = preset == backgroundPreset
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .width(78.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onUpdateAppearance(themeMode, accentTheme, preset, customBackgroundPath, backgroundDimAlpha)
                                }
                                .testTag("bg_preset_${preset.name.lowercase()}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 78.dp, height = 94.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                            ) {
                                PresetThumbnailContent(preset = preset, customImagePath = customBackgroundPath)
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(5.dp)
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.tertiary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = "Selected",
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 4. Scrim / Overlay Opacity Slider (when a background is active)
            if (backgroundPreset != BackgroundPreset.NONE) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Background Softness", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${(backgroundDimAlpha * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    Text(
                        text = "Higher softness keeps workout cards and text easier to read.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = backgroundDimAlpha,
                        onValueChange = {
                            onUpdateAppearance(themeMode, accentTheme, backgroundPreset, customBackgroundPath, it)
                        },
                        valueRange = 0.50f..0.95f,
                        modifier = Modifier.testTag("background_dim_slider")
                    )
                }
            }

            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("appearance_done_button")
            ) {
                Text("Done", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
private fun PresetThumbnailContent(preset: BackgroundPreset, customImagePath: String?) {
    when (preset) {
        BackgroundPreset.NONE -> Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Aa",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        BackgroundPreset.GRADIENT_MINT -> Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF0E7A4B), Color(0xFFC6F432), Color(0xFF1E78C8))
                    )
                )
        )
        BackgroundPreset.GRADIENT_SUNSET -> Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFFFF5D3A), Color(0xFFE08B1B), Color(0xFF8B5CF6))
                    )
                )
        )
        BackgroundPreset.GRADIENT_MIDNIGHT -> Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364))
                    )
                )
        )
        BackgroundPreset.WORKOUT -> Image(
            painter = painterResource(R.drawable.img_hero_workout_1798186823768),
            contentDescription = preset.label,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        BackgroundPreset.HOME -> Image(
            painter = painterResource(R.drawable.img_no_equipment_1798186823163),
            contentDescription = preset.label,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        BackgroundPreset.GYM -> Image(
            painter = painterResource(R.drawable.img_with_equipment_1798186823414),
            contentDescription = preset.label,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        BackgroundPreset.DIET -> Image(
            painter = painterResource(R.drawable.img_diet_hero_1798186825014),
            contentDescription = preset.label,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        BackgroundPreset.CUSTOM -> {
            val file = customImagePath?.let { File(it) }?.takeIf { it.exists() }
            if (file != null) {
                AsyncImage(
                    model = file,
                    contentDescription = "Custom photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                }
            }
        }
    }
}
