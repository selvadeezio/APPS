package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ai.AiModelMode
import com.example.ai.FREE_DAILY_AI_CREDITS
import com.example.ai.SubscriptionPlan
import com.example.billing.PlayBillingState
import com.example.ui.theme.AmberCarbs
import com.example.ui.theme.CoralBurn
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.VoltLime
import kotlinx.coroutines.delay

/**
 * Compact AI model & Hybrid Freemium credit indicator displayed inside AI Workout
 * and AI Diet generators so users can toggle Balanced / Fast Mobile / Offline modes
 * and see remaining free daily credits at a glance.
 */
@Composable
fun AiModelCreditsBar(
    aiEnabled: Boolean,
    modelMode: AiModelMode,
    isProMember: Boolean,
    ownsLegacyAi: Boolean,
    remainingFreeCredits: Int,
    bonusCredits: Int,
    onSelectModelMode: (AiModelMode) -> Unit,
    onOpenPaywall: () -> Unit,
    onWatchRewardedAd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasUnlimited = isProMember || ownsLegacyAi
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (hasUnlimited) Icons.Rounded.WorkspacePremium else Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = if (hasUnlimited) AmberCarbs else MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = when {
                            isProMember -> "PRO • Unlimited AI"
                            ownsLegacyAi -> "OWNED AI • Unlimited"
                            !aiEnabled -> "AI Turned Off"
                            !modelMode.usesCloud -> "Offline Mode • No Credits Used"
                            else -> "Free AI: $remainingFreeCredits left" + (if (bonusCredits > 0) " (+$bonusCredits bonus)" else "")
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (!hasUnlimited) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "+1 Ad",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldAction,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmeraldAction.copy(alpha = 0.14f))
                                .clickable(onClick = onWatchRewardedAd)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                        Text(
                            text = "Go Pro",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianInk,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(VoltLime)
                                .clickable(onClick = onOpenPaywall)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Mobile / Cloud Model Selector Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AiModelMode.entries.forEach { mode ->
                    val selected = mode == modelMode
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectModelMode(mode) }
                            .testTag("ai_bar_mode_${mode.name.lowercase()}"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = mode.shortLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full AI & Mobile Model + Hybrid Freemium Preferences card shown in ProgressScreen settings.
 */
@Composable
fun AiPreferencesCard(
    aiEnabled: Boolean,
    modelMode: AiModelMode,
    isProMember: Boolean,
    ownsLegacyAi: Boolean,
    billingPlan: SubscriptionPlan,
    remainingFreeCredits: Int,
    bonusCredits: Int,
    onToggleAiEnabled: (Boolean) -> Unit,
    onToggleOwnsLegacyAi: (Boolean) -> Unit,
    onSelectModelMode: (AiModelMode) -> Unit,
    onOpenPaywall: () -> Unit,
    onWatchRewardedAd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasUnlimited = isProMember || ownsLegacyAi
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header with Plan Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                    Text("AI & Mobile Models", style = MaterialTheme.typography.titleLarge)
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (hasUnlimited) VoltLime else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = when {
                            isProMember -> "PRO • ${billingPlan.label}"
                            ownsLegacyAi -> "OWNED AI"
                            else -> "FREE TIER"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (hasUnlimited) ObsidianInk else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Master AI Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Enable AI Coach & Diet Generator", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Turn off anytime to train strictly with curated offline plans",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = aiEnabled,
                    onCheckedChange = onToggleAiEnabled,
                    modifier = Modifier.testTag("ai_master_toggle")
                )
            }

            // Previously Owned AI Features Toggle (Legacy / Lifetime Unlock)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (ownsLegacyAi) EmeraldAction.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(
                    1.dp,
                    if (ownsLegacyAi) EmeraldAction.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Previously Owned AI Features",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = if (ownsLegacyAi) {
                                "Legacy AI restored — unlimited access with no credits or ads"
                            } else {
                                "Already bought AI before? Toggle on to keep unlimited AI free"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = ownsLegacyAi,
                        onCheckedChange = onToggleOwnsLegacyAi,
                        modifier = Modifier.testTag("legacy_ai_owner_toggle")
                    )
                }
            }

            // Model Selector Cards (Balanced Cloud, Fast Mobile Cloud, On-Device Offline)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Preferred AI Engine", style = MaterialTheme.typography.titleSmall)
                AiModelMode.entries.forEach { mode ->
                    val selected = mode == modelMode
                    val icon = when (mode) {
                        AiModelMode.CLOUD_BALANCED -> Icons.Rounded.CloudDone
                        AiModelMode.CLOUD_FAST -> Icons.Rounded.Bolt
                        AiModelMode.MOBILE_OFFLINE -> Icons.Rounded.OfflinePin
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = aiEnabled) { onSelectModelMode(mode) }
                            .testTag("pref_ai_mode_${mode.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = mode.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.tertiary
                                    )
                                }
                                Text(
                                    text = mode.description,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Hybrid Freemium Quota + Rewarded Ad Bonus + Upgrade Buttons
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ObsidianInk,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    isProMember -> "FormPulse Pro Active"
                                    ownsLegacyAi -> "Previously Owned AI Restored"
                                    else -> "Hybrid Freemium Plan"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = when {
                                    isProMember -> "Unlimited Cloud AI, no ads, full slow-mo demos"
                                    ownsLegacyAi -> "Unlimited AI unlocked permanently — no daily credit cap"
                                    else -> "$remainingFreeCredits / $FREE_DAILY_AI_CREDITS free cloud AI credits left today" +
                                        (if (bonusCredits > 0) " • +$bonusCredits bonus" else "")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = VoltLime,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!hasUnlimited) {
                            OutlinedButton(
                                onClick = onWatchRewardedAd,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, VoltLime.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = VoltLime),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("earn_bonus_credit_button")
                            ) {
                                Icon(Icons.Rounded.PlayCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("+1 Bonus Ad", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Button(
                            onClick = onOpenPaywall,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VoltLime,
                                contentColor = ObsidianInk
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_pro_paywall_button")
                        ) {
                            Text(
                                text = if (isProMember) "Manage Plan" else "Upgrade Pro",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Hybrid Freemium Paywall Modal Bottom Sheet comparing Free vs FormPulse Pro.
 * Transparently toggles local Pro entitlement in preview mode before connecting Play Billing.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProMembershipSheet(
    isProMember: Boolean,
    ownsLegacyAi: Boolean,
    currentPlan: SubscriptionPlan,
    billingState: PlayBillingState,
    remainingFreeCredits: Int,
    bonusCredits: Int,
    onPurchaseWithPlay: (SubscriptionPlan) -> Unit,
    onRestorePlayPurchases: () -> Unit,
    onSelectPreviewPlan: (SubscriptionPlan) -> Unit,
    onRestoreLegacyAiPreview: () -> Unit,
    onWatchRewardedAd: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedPlan by remember {
        mutableStateOf(if (currentPlan == SubscriptionPlan.MONTHLY) SubscriptionPlan.MONTHLY else SubscriptionPlan.ANNUAL)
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Banner
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ObsidianInk,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(ObsidianInk, Color(0xFF1A3A24))))
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = RoundedCornerShape(999.dp), color = VoltLime) {
                                Text(
                                    text = "HYBRID FREEMIUM",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ObsidianInk,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                            }
                        }
                        Text(
                            text = "FormPulse Pro",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Zero intrusive ads during workouts. Stay free with $FREE_DAILY_AI_CREDITS daily AI credits + rewarded bonus unlocks, or go Pro for unlimited coaching.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.80f)
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (billingState.isConnected) EmeraldAction.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = if (billingState.isConnected) {
                                    "Google Play Billing Connected"
                                } else {
                                    "Play Billing Ready • Add Play Console IDs"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (billingState.isConnected) VoltLime else Color.White.copy(alpha = 0.86f),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Benefits Checklist
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Included with FormPulse Pro", style = MaterialTheme.typography.titleMedium)
                val perks = listOf(
                    "Unlimited Cloud AI Workout & Tailored Diet Plans",
                    "Switch freely between Balanced, Fast Mobile & Offline models",
                    "Full slow-mo animated form guides & joint posture cues",
                    "All custom themes, accent palettes & gallery backgrounds",
                    "Zero ads anywhere in the app"
                )
                perks.forEach { perk ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldAction, modifier = Modifier.size(18.dp))
                        Text(perk, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // Plan Selector Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(SubscriptionPlan.ANNUAL, SubscriptionPlan.MONTHLY).forEach { plan ->
                    val selected = selectedPlan == plan
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { selectedPlan = plan }
                            .testTag("plan_card_${plan.name.lowercase()}"),
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) VoltLime else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (plan.savingsBadge != null) {
                                Surface(shape = RoundedCornerShape(999.dp), color = CoralBurn) {
                                    Text(
                                        text = plan.savingsBadge,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.height(18.dp))
                            }
                            Text(
                                text = plan.label,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                            val livePrice = when (plan) {
                                SubscriptionPlan.MONTHLY -> billingState.monthlyPriceLabel ?: plan.priceText
                                SubscriptionPlan.ANNUAL -> billingState.annualPriceLabel ?: plan.priceText
                                SubscriptionPlan.FREE -> plan.priceText
                            }
                            Text(
                                text = livePrice,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = plan.billingNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Primary Action: Launch Real Google Play Checkout
            Button(
                onClick = { onPurchaseWithPlay(selectedPlan) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("activate_pro_button")
            ) {
                Text(
                    text = if (isProMember && currentPlan == selectedPlan) {
                        "Active: ${selectedPlan.label}"
                    } else {
                        "Subscribe with Google Play"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }

            // Restore real purchases from Google Play (subscriptions + previously owned AI packs)
            OutlinedButton(
                onClick = onRestorePlayPurchases,
                enabled = !billingState.isQuerying,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("restore_play_purchases_button")
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldAction, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    if (billingState.isQuerying) "Checking Google Play..." else "Restore Google Play Purchases"
                )
            }

            // Optional Free Rewarded Ad Credit Path
            if (!isProMember && !ownsLegacyAi) {
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onWatchRewardedAd()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.PlayCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Stay Free • Watch Ad Preview (+1 AI Credit)")
                }
                Text(
                    text = "Current free balance: $remainingFreeCredits daily + $bonusCredits bonus credits.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (ownsLegacyAi && !isProMember) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldAction.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldAction)
                        Text(
                            text = "Previously owned AI features are active — you already have unlimited AI access.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Local developer preview controls (shown only in debug builds, hidden in release)
            if (BuildConfig.DEBUG) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        onClick = {
                            onSelectPreviewPlan(if (isProMember) SubscriptionPlan.FREE else selectedPlan)
                            onDismiss()
                        },
                        modifier = Modifier.testTag("preview_toggle_pro_button")
                    ) {
                        Text(if (isProMember) "Preview: Free Tier" else "Preview: Unlock Pro")
                    }
                    if (!ownsLegacyAi) {
                        TextButton(
                            onClick = {
                                onRestoreLegacyAiPreview()
                                onDismiss()
                            },
                            modifier = Modifier.testTag("restore_legacy_ai_button")
                        ) {
                            Text("Preview: Owned AI")
                        }
                    }
                }
            }

            val status = billingState.statusMessage
            if (!status.isNullOrBlank()) {
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelSmall,
                    color = CoralBurn
                )
            }
            Text(
                text = "Subscriptions renew automatically unless canceled at least 24 hours before the end of the current billing period. Manage or cancel anytime in Google Play → Payments & subscriptions.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Transparent 5-second simulated rewarded ad dialog used in preview mode to grant +1 bonus AI credit.
 */
@Composable
fun RewardedAdPreviewDialog(
    onRewardEarned: () -> Unit,
    onDismiss: () -> Unit
) {
    var secondsLeft by remember { mutableIntStateOf(5) }
    val completed = secondsLeft <= 0

    LaunchedEffect(Unit) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = if (completed) Icons.Rounded.CheckCircle else Icons.Rounded.PlayCircleOutline,
                contentDescription = null,
                tint = if (completed) EmeraldAction else MaterialTheme.colorScheme.tertiary
            )
        },
        title = {
            Text(if (completed) "Bonus Credit Unlocked!" else "Rewarded Ad Preview")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (completed) {
                        "Thanks for watching! You earned +1 extra Cloud AI credit for today's workout or meal plan."
                    } else {
                        "Simulated rewarded ad slot (connect AdMob Unit ID for live ads). Reward unlocks in ${secondsLeft}s."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                LinearProgressIndicator(
                    progress = { ((5 - secondsLeft) / 5f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = EmeraldAction,
                    trackColor = EmeraldAction.copy(alpha = 0.2f),
                    strokeCap = StrokeCap.Round
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onRewardEarned,
                enabled = completed,
                modifier = Modifier.testTag("claim_ad_reward_button")
            ) {
                Text("Claim +1 Credit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
