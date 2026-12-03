package com.moneysight.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.painterResource
import com.moneysight.app.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.zIndex
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moneysight.app.ui.theme.ForestCardBorder
import com.moneysight.app.ui.theme.ForestSurface
import com.moneysight.app.ui.theme.ForestSurfaceVariant
import com.moneysight.app.ui.theme.IncomeBorder
import com.moneysight.app.ui.theme.IncomeGreen
import com.moneysight.app.ui.theme.IncomeGreenContainer
import com.moneysight.app.ui.theme.IncomeSurface
import com.moneysight.app.ui.theme.MintGreenPrimary
import com.moneysight.app.ui.theme.TextMutedOnDark
import com.moneysight.app.ui.theme.TextPrimaryOnDark
import com.moneysight.app.ui.theme.TextSecondaryOnDark
import com.moneysight.app.ui.theme.ThemeMode
import com.moneysight.app.ui.theme.WarningAmber
import com.moneysight.app.ui.theme.WarningRed
import com.moneysight.app.util.CurrencyUtils
import com.moneysight.app.viewmodel.BudgetFrequency

@Composable
fun BalanceHeader(
    remainingBalance: Double,
    totalIncome: Double,
    incomeSourcesCount: Int,
    isIncomeExpanded: Boolean,
    currentThemeMode: ThemeMode = ThemeMode.DARK,
    isSecondaryMode: Boolean = false,
    secondaryListName: String = "Next Month",
    budgetFrequency: BudgetFrequency = BudgetFrequency.MONTHLY,
    onSelectBudgetFrequency: ((BudgetFrequency) -> Unit)? = null,
    onToggleIncomeExpand: () -> Unit,
    onManageIncomeClicked: () -> Unit,
    onToggleThemeClicked: (() -> Unit)? = null,
    onOpenInfoClicked: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ForestSurface),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(ForestCardBorder))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Far Top-Left: Compact Theme Mode Switcher (if present)
            if (onToggleThemeClicked != null) {
                val isSystemDark = isSystemInDarkTheme()
                val (themeIcon, themeLabel) = when (currentThemeMode) {
                    ThemeMode.DARK -> Icons.Default.DarkMode to "Dark"
                    ThemeMode.LIGHT -> Icons.Default.WbSunny to "Light"
                    ThemeMode.SYSTEM -> Icons.Default.SettingsBrightness to if (isSystemDark) "Auto (Dark)" else "Auto (Light)"
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .height(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ForestSurfaceVariant)
                        .clickable { onToggleThemeClicked() }
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = themeIcon,
                        contentDescription = "Switch Theme Mode",
                        tint = MintGreenPrimary,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = themeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryOnDark,
                        fontSize = 11.sp
                    )
                }
            }

            // Far Top-Right: Info & Collapse/Expand Toggle Buttons
            Row(
                modifier = Modifier
                    .zIndex(2f)
                    .align(Alignment.TopEnd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (onOpenInfoClicked != null) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MintGreenPrimary)
                            .clickable { onOpenInfoClicked() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "i",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontSize = 15.sp
                        )
                    }
                }

                IconButton(
                    onClick = onToggleIncomeExpand,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = if (isIncomeExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isIncomeExpanded) "Collapse Income" else "Expand Income",
                        tint = MintGreenPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // CENTRAL HERO COLUMN: MoneySight Title & Segmented Switcher & Balance
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleIncomeExpand() },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(18.dp))

                // Centralized App Title: MoneySight
                Text(
                    text = "MoneySight",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MintGreenPrimary,
                    fontSize = 20.sp,
                    letterSpacing = 0.5.sp
                )

                    // Monthly vs Weekly Budget Frequency Switcher
                    if (onSelectBudgetFrequency != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(ForestSurfaceVariant)
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Monthly Tab
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (budgetFrequency == BudgetFrequency.MONTHLY) MintGreenPrimary else Color.Transparent)
                                    .clickable { onSelectBudgetFrequency(BudgetFrequency.MONTHLY) }
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Monthly 📅",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (budgetFrequency == BudgetFrequency.MONTHLY) Color.White else TextSecondaryOnDark,
                                    fontSize = 12.sp
                                )
                            }

                            // Weekly Tab
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (budgetFrequency == BudgetFrequency.WEEKLY) MintGreenPrimary else Color.Transparent)
                                    .clickable { onSelectBudgetFrequency(BudgetFrequency.WEEKLY) }
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Weekly 🗓️",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (budgetFrequency == BudgetFrequency.WEEKLY) Color.White else TextSecondaryOnDark,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (budgetFrequency == BudgetFrequency.WEEKLY) "WEEKLY REMAINING BALANCE" else "REMAINING BALANCE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextMutedOnDark,
                        letterSpacing = 0.8.sp,
                        fontSize = 10.sp
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    val isNegative = remainingBalance < 0
                    val isZero = remainingBalance == 0.0 && totalIncome == 0.0

                    val balanceColor = when {
                        isNegative -> WarningRed
                        isZero -> WarningAmber
                        else -> MintGreenPrimary
                    }

                    Text(
                        text = "${CurrencyUtils.formatPounds(remainingBalance)}${if (budgetFrequency == BudgetFrequency.WEEKLY) " / wk" else ""}",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 30.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = balanceColor
                    )

                // Income Sources Banner (FULLY COLLAPSIBLE)
                AnimatedVisibility(
                    visible = isIncomeExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier.padding(top = 14.dp)
                    ) {
                        Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(IncomeSurface)
                            .border(1.dp, IncomeBorder, RoundedCornerShape(12.dp))
                            .clickable { onManageIncomeClicked() }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                val subtitleText = when (incomeSourcesCount) {
                                    0 -> "Tap to add income sources"
                                    1 -> "1 Income Source"
                                    else -> "$incomeSourcesCount Income Sources"
                                }
                                Text(
                                    text = subtitleText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IncomeGreen.copy(alpha = 0.85f),
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "+${CurrencyUtils.formatPounds(totalIncome)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = IncomeGreen
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(IncomeGreenContainer)
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = if (incomeSourcesCount == 0) Icons.Default.Add else Icons.Default.Edit,
                                    contentDescription = "Manage Income",
                                    tint = IncomeGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (incomeSourcesCount == 0) "Add Income" else "Manage Income",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = IncomeGreen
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

