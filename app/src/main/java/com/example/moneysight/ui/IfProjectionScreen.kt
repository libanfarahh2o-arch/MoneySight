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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneysight.app.model.Expense
import com.moneysight.app.ui.theme.ExpenseBorder
import com.moneysight.app.ui.theme.ExpenseRose
import com.moneysight.app.ui.theme.ExpenseRoseContainer
import com.moneysight.app.ui.theme.ExpenseSurface
import com.moneysight.app.ui.theme.IncomeGreen
import com.moneysight.app.ui.theme.IncomeGreenContainer
import com.moneysight.app.ui.theme.LocalMoneySightColors
import com.moneysight.app.ui.theme.TextPrimaryOnDark
import com.moneysight.app.ui.theme.TextSecondaryOnDark
import com.moneysight.app.util.CurrencyUtils
import com.moneysight.app.util.ExpenseCategories
import com.moneysight.app.viewmodel.AppScreen
import com.moneysight.app.viewmodel.MoneySightViewModel

/**
 * Full-Screen "IF Projection Calculator" Page.
 * Styled with a distinct Teal/Emerald color theme matching the IF button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IfProjectionScreen(
    viewModel: MoneySightViewModel,
    modifier: Modifier = Modifier
) {
    BackHandler {
        viewModel.navigateTo(AppScreen.MAIN)
    }

    val liveExpenses by viewModel.liveExpenses.collectAsStateWithLifecycle()
    val totalIncome by viewModel.totalIncome.collectAsStateWithLifecycle()

    val isDark = LocalMoneySightColors.current.isDark

    // Unique IF Page Deep Obsidian Cyan / Electric Turquoise Color Palette
    val tealBg = if (isDark) Color(0xFF041D1A) else Color(0xFFE6FFFA)
    val cardBg = if (isDark) Color(0xFF0A2A26) else Color(0xFFFFFFFF)
    val cardBorder = if (isDark) Color(0xFF14534C) else Color(0xFF99F6E4)
    val innerBoxBg = if (isDark) Color(0xFF06211E) else Color(0xFFCCFBF1)
    val primaryTeal = if (isDark) Color(0xFF2DD4BF) else Color(0xFF0D9488)
    val lightTealContainer = if (isDark) Color(0xFF114B44) else Color(0xFF99F6E4)
    val textPrimary = if (isDark) Color(0xFFF0FDF4) else Color(0xFF022C22)
    val textSecondary = if (isDark) Color(0xFF99F6E4).copy(alpha = 0.8f) else Color(0xFF115E59)

    var incomeInput by remember(totalIncome) {
        mutableStateOf(if (totalIncome > 0) totalIncome.toString() else "2500")
    }
    var multiplierInput by remember { mutableStateOf("1") }
    var isOutgoingsExpanded by remember { mutableStateOf(false) }
    var isProjectedResultsExpanded by remember { mutableStateOf(true) }
    var outgoingsSearchQuery by remember { mutableStateOf("") }
    var showAnnualBillsDialog by remember { mutableStateOf(false) }
    var selectedBillForAnnualDetail by remember { mutableStateOf<Expense?>(null) }

    val includedExpensesMap = remember(liveExpenses) {
        mutableStateMapOf<String, Boolean>().apply {
            liveExpenses.forEach { this[it.id] = true }
        }
    }

    val multiplier = multiplierInput.toIntOrNull()?.coerceAtLeast(1) ?: 1
    val parsedIncome = CurrencyUtils.parseAmount(incomeInput) ?: 0.0

    val selectedExpensesSum = remember(liveExpenses, includedExpensesMap.toMap()) {
        liveExpenses.filter { includedExpensesMap[it.id] != false }.sumOf { it.amount }
    }

    val projectedIncomeTotal = parsedIncome * multiplier
    val projectedOutgoingsTotal = selectedExpensesSum * multiplier
    val projectedNetBalance = projectedIncomeTotal - projectedOutgoingsTotal

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = tealBg,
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
                            Text("⚡", fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "IF Projection Calculator",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Text(
                                text = "Multiply income & outgoings over time",
                                style = MaterialTheme.typography.labelSmall,
                                color = textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.MAIN) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Main",
                            tint = textPrimary
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            incomeInput = if (totalIncome > 0) totalIncome.toString() else "2500"
                            multiplierInput = "1"
                            outgoingsSearchQuery = ""
                            liveExpenses.forEach { includedExpensesMap[it.id] = true }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset IF Calculator",
                            tint = primaryTeal
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = tealBg)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAnnualBillsDialog = true },
                containerColor = primaryTeal,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(end = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(lightTealContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📅",
                        fontSize = 15.sp
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Annual",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 0. Top Integrated Card: Projected Results & Time Multiplier Controls (White Background like Remaining Balance)
            item(key = "projection_results_banner") {
                val isPositive = projectedNetBalance >= 0
                val resultColor = if (isPositive) IncomeGreen else ExpenseRose
                val resultBorderColor = if (isPositive) IncomeGreen.copy(alpha = 0.6f) else ExpenseRose.copy(alpha = 0.6f)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.5.dp, resultBorderColor)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isProjectedResultsExpanded = !isProjectedResultsExpanded },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "PROJECTED RESULT ($multiplier MONTHS)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = resultColor,
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(primaryTeal.copy(alpha = 0.15f))
                                        .clickable { showAnnualBillsDialog = true }
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "Annual 📅",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = primaryTeal,
                                        fontSize = 10.5.sp
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isPositive) IncomeGreenContainer else ExpenseRoseContainer)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "${multiplier}x Duration",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = resultColor,
                                        fontSize = 10.5.sp
                                    )
                                }

                                IconButton(
                                    onClick = { isProjectedResultsExpanded = !isProjectedResultsExpanded },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isProjectedResultsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = if (isProjectedResultsExpanded) "Collapse Projected Results" else "Expand Projected Results",
                                        tint = resultColor
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Net Projected Profit Hero Number (ALWAYS VISIBLE whether collapsed or expanded!)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isProjectedResultsExpanded = !isProjectedResultsExpanded },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "NET PROJECTED PROFIT",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B),
                                fontSize = 11.sp,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${if (isPositive) "+" else ""}${CurrencyUtils.formatPounds(projectedNetBalance)}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = resultColor,
                                fontSize = 28.sp
                            )
                        }

                        // Collapsible Sub-totals & Multiplier Controls
                        AnimatedVisibility(
                            visible = isProjectedResultsExpanded,
                            enter = expandVertically(animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)),
                            exit = shrinkVertically(animationSpec = tween(300)) + fadeOut(animationSpec = tween(300))
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Spacer(modifier = Modifier.height(14.dp))

                                // Sub-totals: Money Made vs Money Paid
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Money Made (Income)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF64748B),
                                            fontSize = 11.sp
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "+${CurrencyUtils.formatPounds(projectedIncomeTotal)}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = IncomeGreen,
                                            fontSize = 15.sp
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "Money Paid (Outgoings)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF64748B),
                                            fontSize = 11.sp
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "-${CurrencyUtils.formatPounds(projectedOutgoingsTotal)}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = ExpenseRose,
                                            fontSize = 15.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Divider Line
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(Color(0xFFE2E8F0))
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                // Integrated Time Multiplier Duration Selector Section
                                Text(
                                    text = "TIME MULTIPLIER (DURATION)",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF475569),
                                    fontSize = 11.sp,
                                    letterSpacing = 0.5.sp,
                                    modifier = Modifier.align(Alignment.Start)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                // Row 1 Duration Chips: 1 Month, 3 Months, 6 Months, 9 Months
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        "1" to "1 Month",
                                        "3" to "3 Months",
                                        "6" to "6 Months",
                                        "9" to "9 Months"
                                    ).forEach { (multVal, label) ->
                                        val isSelected = multiplierInput == multVal
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (isSelected) primaryTeal else Color(0xFFF1F5F9))
                                                .border(
                                                    1.dp,
                                                    if (isSelected) primaryTeal else Color(0xFFE2E8F0),
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .clickable { multiplierInput = multVal }
                                                .padding(horizontal = 10.dp, vertical = 7.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else Color(0xFF334155),
                                                fontSize = 11.5.sp
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // Row 2 Duration Chips: 1 Year, 2 Years, 3 Years, 4 Years
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        "12" to "1 Year",
                                        "24" to "2 Years",
                                        "36" to "3 Years",
                                        "48" to "4 Years"
                                    ).forEach { (multVal, label) ->
                                        val isSelected = multiplierInput == multVal
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (isSelected) primaryTeal else Color(0xFFF1F5F9))
                                                .border(
                                                    1.dp,
                                                    if (isSelected) primaryTeal else Color(0xFFE2E8F0),
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .clickable { multiplierInput = multVal }
                                                .padding(horizontal = 10.dp, vertical = 7.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else Color(0xFF334155),
                                                fontSize = 11.5.sp
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Custom Multiplier Input Field
                                OutlinedTextField(
                                    value = multiplierInput,
                                    onValueChange = { input ->
                                        val clean = input.filter { it.isDigit() }
                                        if (clean.length <= 3) {
                                            multiplierInput = clean
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Custom Multiplier (Months)", color = Color(0xFF64748B), fontSize = 12.sp) },
                                    placeholder = { Text("e.g. 5, 10, 18", color = Color(0xFF94A3B8)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color(0xFFF8FAFC),
                                        unfocusedContainerColor = Color(0xFFF8FAFC),
                                        focusedBorderColor = primaryTeal,
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedTextColor = Color(0xFF0F172A),
                                        unfocusedTextColor = Color(0xFF0F172A),
                                        cursorColor = primaryTeal
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // 1. Income Box Banner
            item(key = "income_banner") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    border = BorderStroke(1.5.dp, cardBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "INCOME / PAYDAY (£)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = IncomeGreen,
                                fontSize = 11.sp,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Period Income",
                                style = MaterialTheme.typography.labelSmall,
                                color = textSecondary,
                                fontSize = 11.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = incomeInput,
                            onValueChange = { input ->
                                val clean = input.replace(",", ".")
                                if (clean.isEmpty() || clean.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                                    incomeInput = clean
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("0.00", color = textSecondary.copy(alpha = 0.5f)) },
                            prefix = { Text("£", fontWeight = FontWeight.Bold, color = IncomeGreen, fontSize = 18.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = innerBoxBg,
                                unfocusedContainerColor = innerBoxBg,
                                focusedBorderColor = IncomeGreen,
                                unfocusedBorderColor = Color.Transparent,
                                focusedTextColor = textPrimary,
                                unfocusedTextColor = textPrimary,
                                cursorColor = IncomeGreen
                            )
                        )
                    }
                }
            }

            // 2. "Your Expenses" Section (Collapsible with Checkboxes, matching Main Page style!)
            item(key = "outgoings_section") {
                val includedCount = liveExpenses.count { includedExpensesMap[it.id] != false }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ExpenseSurface),
                    border = BorderStroke(1.dp, ExpenseBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isOutgoingsExpanded = !isOutgoingsExpanded },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(ExpenseRoseContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ListAlt,
                                        contentDescription = null,
                                        tint = ExpenseRose,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Your Expenses",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryOnDark
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ExpenseRoseContainer)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "$includedCount of ${liveExpenses.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ExpenseRose,
                                        fontSize = 10.sp
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isOutgoingsExpanded) "Hide" else "Show Bills",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ExpenseRose,
                                    fontSize = 11.sp
                                )
                                IconButton(
                                    onClick = { isOutgoingsExpanded = !isOutgoingsExpanded },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isOutgoingsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = if (isOutgoingsExpanded) "Collapse Outgoings" else "Expand Outgoings",
                                        tint = ExpenseRose
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = isOutgoingsExpanded,
                            enter = expandVertically(animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)),
                            exit = shrinkVertically(animationSpec = tween(300)) + fadeOut(animationSpec = tween(300))
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Spacer(modifier = Modifier.height(10.dp))

                                if (liveExpenses.isEmpty()) {
                                    Text(
                                        text = "No live bills recorded yet.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = textSecondary,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                } else {
                                    val filteredOutgoings = remember(liveExpenses, outgoingsSearchQuery) {
                                        if (outgoingsSearchQuery.isBlank()) {
                                            liveExpenses
                                        } else {
                                            val query = outgoingsSearchQuery.trim()
                                            liveExpenses.filter { expense ->
                                                expense.description.contains(query, ignoreCase = true) ||
                                                expense.groupName.contains(query, ignoreCase = true) ||
                                                expense.category.contains(query, ignoreCase = true)
                                            }
                                        }
                                    }

                                    val allSelected = filteredOutgoings.isNotEmpty() && filteredOutgoings.all { includedExpensesMap[it.id] != false }

                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Outgoings Search Input Bar (Soft Rose Styling matching Your Expenses Card)
                                        OutlinedTextField(
                                            value = outgoingsSearchQuery,
                                            onValueChange = { outgoingsSearchQuery = it },
                                            modifier = Modifier.fillMaxWidth(),
                                            placeholder = {
                                                Text(
                                                    "Search outgoings by name or group...",
                                                    color = TextSecondaryOnDark.copy(alpha = 0.6f),
                                                    fontSize = 12.5.sp
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.Search,
                                                    contentDescription = "Search Outgoings",
                                                    tint = ExpenseRose,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            },
                                            trailingIcon = {
                                                if (outgoingsSearchQuery.isNotEmpty()) {
                                                    IconButton(onClick = { outgoingsSearchQuery = "" }) {
                                                        Icon(
                                                            imageVector = Icons.Default.Close,
                                                            contentDescription = "Clear Search",
                                                            tint = TextSecondaryOnDark,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedContainerColor = ExpenseRoseContainer.copy(alpha = 0.45f),
                                                unfocusedContainerColor = ExpenseRoseContainer.copy(alpha = 0.35f),
                                                focusedBorderColor = ExpenseRose,
                                                unfocusedBorderColor = ExpenseBorder,
                                                focusedTextColor = TextPrimaryOnDark,
                                                unfocusedTextColor = TextPrimaryOnDark,
                                                cursorColor = ExpenseRose
                                            )
                                        )

                                        // Select All / Deselect All Sub-Header Action Row
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Tick box to include bill:",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondaryOnDark,
                                                fontSize = 11.sp
                                            )

                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(ExpenseRoseContainer.copy(alpha = 0.45f))
                                                    .border(1.dp, ExpenseBorder, RoundedCornerShape(8.dp))
                                                    .clickable {
                                                        val target = !allSelected
                                                        filteredOutgoings.forEach { includedExpensesMap[it.id] = target }
                                                    }
                                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = if (allSelected) "Deselect All" else "Select All",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ExpenseRose,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }

                                        if (filteredOutgoings.isEmpty()) {
                                            Text(
                                                text = "No outgoings match '$outgoingsSearchQuery'",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondaryOnDark,
                                                modifier = Modifier.padding(vertical = 8.dp)
                                            )
                                        } else {
                                            filteredOutgoings.forEach { expense ->
                                                val isIncluded = includedExpensesMap[expense.id] ?: true
                                                val boxBg = if (isIncluded) ExpenseRoseContainer.copy(alpha = 0.45f) else ExpenseRoseContainer.copy(alpha = 0.2f)
                                                val boxBorderColor = if (isIncluded) ExpenseBorder else ExpenseBorder.copy(alpha = 0.5f)

                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(boxBg)
                                                        .border(1.dp, boxBorderColor, RoundedCornerShape(12.dp))
                                                        .clickable {
                                                            includedExpensesMap[expense.id] = !isIncluded
                                                        }
                                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Checkbox(
                                                            checked = isIncluded,
                                                            onCheckedChange = { checked ->
                                                                includedExpensesMap[expense.id] = checked
                                                            },
                                                            colors = CheckboxDefaults.colors(
                                                                checkedColor = ExpenseRose,
                                                                uncheckedColor = TextSecondaryOnDark
                                                            )
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Column {
                                                            Text(
                                                                text = expense.description,
                                                                style = MaterialTheme.typography.titleMedium,
                                                                fontWeight = FontWeight.Bold,
                                                                color = if (isIncluded) TextPrimaryOnDark else TextSecondaryOnDark.copy(alpha = 0.5f),
                                                                fontSize = 14.sp,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                text = "Group: ${expense.groupName}",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = TextSecondaryOnDark,
                                                                fontSize = 11.sp
                                                            )
                                                        }
                                                    }

                                                    Text(
                                                        text = "-${CurrencyUtils.formatPounds(expense.amount)}",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isIncluded) ExpenseRose else textSecondary.copy(alpha = 0.5f),
                                                        fontSize = 14.sp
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
            }
        }
    }

    // Annual Bills List Modal Dialog
    if (showAnnualBillsDialog) {
        AnnualBillsDialog(
            liveExpenses = liveExpenses,
            onSelectExpense = { selectedBillForAnnualDetail = it },
            onDismiss = { showAnnualBillsDialog = false }
        )
    }

    // Individual Bill Multi-Month Cost Simulator Pop-up Dialog
    selectedBillForAnnualDetail?.let { selectedExpense ->
        AnnualBillDetailDialog(
            expense = selectedExpense,
            onDismiss = { selectedBillForAnnualDetail = null }
        )
    }
}

/**
 * Annual Bills List Selection Dialog.
 */
@Composable
fun AnnualBillsDialog(
    liveExpenses: List<Expense>,
    onSelectExpense: (Expense) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0A2A26),
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF114B44)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("📅", fontSize = 18.sp)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Annual Bills Calculator",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF0FDF4),
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Select a bill to simulate multi-month cost progression",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF99F6E4),
                        fontSize = 11.sp
                    )
                }
            }
        },
        text = {
            if (liveExpenses.isEmpty()) {
                Text(
                    text = "No live bills recorded yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF99F6E4),
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(liveExpenses, key = { it.id }) { expense ->
                        val preset = ExpenseCategories.getPresetForCategory(expense.category)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onDismiss()
                                    onSelectExpense(expense)
                                },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF06211E)),
                            border = BorderStroke(1.dp, Color(0xFF14534C))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(preset.color),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = ExpenseCategories.getCategoryIcon(preset.iconName),
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = expense.description,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFF0FDF4),
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = "Group: ${expense.groupName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF99F6E4),
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "-${CurrencyUtils.formatPounds(expense.amount)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ExpenseRose,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "Tap to simulate →",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF2DD4BF),
                                        fontSize = 10.5.sp
                                    )
                                }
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
                    containerColor = Color(0xFF2DD4BF),
                    contentColor = Color.White
                )
            ) {
                Text("Close List", fontWeight = FontWeight.Bold)
            }
        }
    )
}

/**
 * Individual Bill Multi-Month Cost Simulator Pop-up Dialog.
 * Allows users to scroll left and right through different months to see how price changes over time.
 */
@Composable
fun AnnualBillDetailDialog(
    expense: Expense,
    onDismiss: () -> Unit
) {
    var selectedMonths by remember { mutableStateOf(12) }

    val totalCost = expense.amount * selectedMonths
    val categoryPreset = ExpenseCategories.getPresetForCategory(expense.category)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0A2A26),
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
                            color = Color(0xFFF0FDF4),
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Group: ${expense.groupName} • -${CurrencyUtils.formatPounds(expense.amount)}/month",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF99F6E4),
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
                            color = TextSecondaryOnDark,
                            fontSize = 11.sp
                        )
                    }
                }

                // 2. Horizontal Scrollable Month Duration Selector Chips
                Text(
                    text = "SELECT DURATION (MONTHS)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2DD4BF),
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
                                .background(if (isSelected) Color(0xFF2DD4BF) else Color(0xFF06211E))
                                .border(
                                    1.dp,
                                    if (isSelected) Color(0xFF2DD4BF) else Color(0xFF14534C),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedMonths = mVal }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else Color(0xFF99F6E4),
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
                        .background(Color(0xFF06211E))
                        .border(1.dp, Color(0xFF14534C), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Adjust Months:",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF99F6E4),
                        fontSize = 12.sp
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (selectedMonths > 1) selectedMonths-- },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Text("-", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2DD4BF))
                        }

                        Text(
                            text = "$selectedMonths Mos",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFF0FDF4),
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )

                        IconButton(
                            onClick = { if (selectedMonths < 120) selectedMonths++ },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Text("+", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2DD4BF))
                        }
                    }
                }

                // 4. Horizontal Scrollable Month-by-Month Cost Progression Cards (Swipe Left / Right)
                Text(
                    text = "MONTH-BY-MONTH COST PROGRESSION (SWIPE LEFT/RIGHT)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2DD4BF),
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
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF06211E)),
                            border = BorderStroke(
                                if (month == selectedMonths) 1.5.dp else 1.dp,
                                if (month == selectedMonths) ExpenseRose else Color(0xFF14534C)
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
                                    color = Color(0xFF99F6E4),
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
                    containerColor = Color(0xFF2DD4BF),
                    contentColor = Color.White
                )
            ) {
                Text("Close Simulator", fontWeight = FontWeight.Bold)
            }
        }
    )
}
