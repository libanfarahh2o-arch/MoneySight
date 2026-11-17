package com.moneysight.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneysight.app.model.Expense
import com.moneysight.app.ui.theme.ExpenseRose
import com.moneysight.app.ui.theme.ExpenseRoseContainer
import com.moneysight.app.ui.theme.LocalMoneySightColors
import com.moneysight.app.ui.theme.TextSecondaryOnDark
import com.moneysight.app.util.CurrencyUtils
import com.moneysight.app.util.ExpenseCategories
import com.moneysight.app.viewmodel.AppScreen
import com.moneysight.app.viewmodel.MoneySightViewModel

/**
 * Full-Screen "Annual Bills Calculator" Page.
 * Styled with light mode / dark mode adaptive colors matching the IF Teal theme.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnnualCalculatorScreen(
    viewModel: MoneySightViewModel,
    modifier: Modifier = Modifier
) {
    BackHandler {
        viewModel.navigateTo(AppScreen.IF_PROJECTION)
    }

    val liveExpenses by viewModel.liveExpenses.collectAsStateWithLifecycle()
    val isDark = LocalMoneySightColors.current.isDark

    // Light / Dark Adaptive Color Palette for Annual Screen
    val screenBg = if (isDark) Color(0xFF041D1A) else Color(0xFFF0FDFA)
    val cardBg = if (isDark) Color(0xFF0A2A26) else Color(0xFFFFFFFF)
    val cardBorder = if (isDark) Color(0xFF14534C) else Color(0xFFCCFBF1)
    val innerBoxBg = if (isDark) Color(0xFF06211E) else Color(0xFFF0FDFA)
    val primaryTeal = if (isDark) Color(0xFF2DD4BF) else Color(0xFF0D9488)
    val lightTealContainer = if (isDark) Color(0xFF114B44) else Color(0xFFCCFBF1)
    val textPrimary = if (isDark) Color(0xFFF0FDF4) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF99F6E4).copy(alpha = 0.8f) else Color(0xFF475569)

    var selectedBillForDetail by remember { mutableStateOf<Expense?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = screenBg,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(lightTealContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📅", fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Annual Bills Calculator",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Text(
                                text = "Select a bill to simulate multi-month cost progression",
                                style = MaterialTheme.typography.labelSmall,
                                color = textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.IF_PROJECTION) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to IF Projection",
                            tint = textPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = screenBg)
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = paddingValues.calculateTopPadding() + 8.dp,
                end = 16.dp,
                bottom = paddingValues.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "annual_header_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    border = BorderStroke(1.5.dp, cardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SELECT A LIVE BILL BELOW",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = primaryTeal,
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Tap any bill to view month-by-month cumulative cost growth.",
                                style = MaterialTheme.typography.bodySmall,
                                color = textSecondary,
                                fontSize = 12.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(lightTealContainer)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${liveExpenses.size} Live Bills",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = primaryTeal,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }
            }

            if (liveExpenses.isEmpty()) {
                item(key = "empty_live_bills") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        border = BorderStroke(1.5.dp, cardBorder)
                    ) {
                        Text(
                            text = "No live bills recorded yet. Add bills on the main page to simulate annual cost progression.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            } else {
                items(liveExpenses, key = { it.id }) { expense ->
                    val preset = ExpenseCategories.getPresetForCategory(expense.category)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedBillForDetail = expense },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        border = BorderStroke(1.dp, cardBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(preset.color),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = ExpenseCategories.getCategoryIcon(preset.iconName),
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = expense.description,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = textPrimary,
                                        fontSize = 15.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Group: ${expense.groupName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = textSecondary,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "-${CurrencyUtils.formatPounds(expense.amount)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ExpenseRose,
                                    fontSize = 15.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(lightTealContainer)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "Simulate →",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = primaryTeal,
                                        fontSize = 10.5.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Individual Bill Multi-Month Cost Simulator Pop-up Dialog
    selectedBillForDetail?.let { selectedExpense ->
        AnnualBillDetailDialog(
            expense = selectedExpense,
            onDismiss = { selectedBillForDetail = null }
        )
    }
}

/**
 * Individual Bill Multi-Month Cost Simulator Pop-up Dialog.
 * Adapts seamlessly to Light Mode and Dark Mode.
 */
@Composable
fun AnnualBillDetailDialog(
    expense: Expense,
    onDismiss: () -> Unit
) {
    val isDark = LocalMoneySightColors.current.isDark

    val dialogBg = if (isDark) Color(0xFF0A2A26) else Color(0xFFFFFFFF)
    val cardBoxBg = if (isDark) Color(0xFF06211E) else Color(0xFFF0FDFA)
    val boxBorder = if (isDark) Color(0xFF14534C) else Color(0xFFCCFBF1)
    val primaryTeal = if (isDark) Color(0xFF2DD4BF) else Color(0xFF0D9488)
    val textPrimary = if (isDark) Color(0xFFF0FDF4) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF99F6E4) else Color(0xFF475569)

    var selectedMonths by remember { mutableStateOf(12) }

    val totalCost = expense.amount * selectedMonths
    val categoryPreset = ExpenseCategories.getPresetForCategory(expense.category)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = dialogBg,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(categoryPreset.color),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = ExpenseCategories.getCategoryIcon(categoryPreset.iconName),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = expense.description,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Group: ${expense.groupName} • -${CurrencyUtils.formatPounds(expense.amount)}/month",
                            style = MaterialTheme.typography.labelSmall,
                            color = textSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Total Projected Cost Banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ExpenseRoseContainer),
                    border = BorderStroke(1.5.dp, ExpenseRose)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "TOTAL COST OVER $selectedMonths MONTHS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = ExpenseRose,
                            fontSize = 10.5.sp,
                            letterSpacing = 0.8.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "-${CurrencyUtils.formatPounds(totalCost)}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = ExpenseRose,
                            fontSize = 26.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Monthly Rate: -${CurrencyUtils.formatPounds(expense.amount)} x $selectedMonths",
                            style = MaterialTheme.typography.labelSmall,
                            color = textSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                // 2. Horizontal Scrollable Month Duration Selector Chips
                Text(
                    text = "SELECT DURATION (MONTHS)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = primaryTeal,
                    fontSize = 11.sp,
                    letterSpacing = 0.5.sp
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        1 to "1 Month",
                        2 to "2 Months",
                        3 to "3 Months",
                        6 to "6 Months",
                        12 to "1 Year",
                        18 to "1.5 Years",
                        24 to "2 Years",
                        36 to "3 Years",
                        60 to "5 Years"
                    ).forEach { (mVal, label) ->
                        val isSelected = selectedMonths == mVal
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) primaryTeal else cardBoxBg)
                                .border(
                                    1.dp,
                                    if (isSelected) primaryTeal else boxBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedMonths = mVal }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // 3. Month Stepper Controls (- / + Buttons)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(cardBoxBg)
                        .border(1.dp, boxBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Adjust Months:",
                        style = MaterialTheme.typography.labelSmall,
                        color = textSecondary,
                        fontSize = 12.sp
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (selectedMonths > 1) selectedMonths-- },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Text("-", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = primaryTeal)
                        }

                        Text(
                            text = "$selectedMonths Mos",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = textPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )

                        IconButton(
                            onClick = { if (selectedMonths < 120) selectedMonths++ },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Text("+", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = primaryTeal)
                        }
                    }
                }

                // 4. Horizontal Scrollable Month-by-Month Cost Progression Cards (Swipe Left / Right)
                Text(
                    text = "MONTH-BY-MONTH COST PROGRESSION (SWIPE LEFT/RIGHT)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = primaryTeal,
                    fontSize = 10.5.sp,
                    letterSpacing = 0.5.sp
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (1..selectedMonths).forEach { month ->
                        val cumulativeCost = expense.amount * month

                        Card(
                            modifier = Modifier
                                .width(110.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = cardBoxBg),
                            border = BorderStroke(
                                if (month == selectedMonths) 1.5.dp else 1.dp,
                                if (month == selectedMonths) ExpenseRose else boxBorder
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Month $month",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = textSecondary,
                                    fontSize = 11.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "-${CurrencyUtils.formatPounds(cumulativeCost)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ExpenseRose,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryTeal,
                    contentColor = Color.White
                )
            ) {
                Text("Close Simulator", fontWeight = FontWeight.Bold)
            }
        }
    )
}
