package com.moneysight.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.launch
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.res.painterResource
import com.moneysight.app.R
import com.moneysight.app.model.Expense
import com.moneysight.app.ui.components.BubbleFloatingActionButton
import com.moneysight.app.ui.theme.ExpenseBorder
import com.moneysight.app.ui.theme.ExpenseRose
import com.moneysight.app.ui.theme.ExpenseRoseContainer
import com.moneysight.app.ui.theme.ExpenseSurface
import com.moneysight.app.ui.theme.ForestSurface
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

    // Unique IF Page Deep Dimmed Emerald / Soft Sage Mint Palette (Harmonized Cards & Page Background)
    val tealBg = if (isDark) Color(0xFF06221D) else Color(0xFFDCECE7)
    val cardBg = if (isDark) Color(0xFF092E27) else Color(0xFFCDE2DC)
    val cardBorder = if (isDark) Color(0xFF14534C) else Color(0xFFB1D8CD)
    val innerBoxBg = if (isDark) Color(0xFF06211E) else Color(0xFFC1DDD5)
    val primaryTeal = if (isDark) Color(0xFF2DD4BF) else Color(0xFF0D9488)
    val lightTealContainer = if (isDark) Color(0xFF114B44) else Color(0xFF99F6E4)
    val textPrimary = if (isDark) Color(0xFFF0FDF4) else Color(0xFF022C22)
    val textSecondary = if (isDark) Color(0xFF99F6E4).copy(alpha = 0.8f) else Color(0xFF115E59)

    val unselectedBtnBg = if (isDark) Color(0xFF06211E) else Color(0xFFF1F5F9)
    val unselectedBtnBorder = if (isDark) Color(0xFF14534C) else Color(0xFFE2E8F0)
    val unselectedBtnText = if (isDark) textPrimary else Color(0xFF334155)
    val dividerColor = if (isDark) Color(0xFF14534C) else Color(0xFFE2E8F0)
    val subheadTextColor = if (isDark) textSecondary else Color(0xFF475569)

    var incomeInput by remember(totalIncome) {
        mutableStateOf(if (totalIncome > 0) totalIncome.toString() else "2500")
    }
    var multiplierInput by remember { mutableStateOf("1") }
    var isOutgoingsExpanded by remember { mutableStateOf(false) }
    var isProjectedResultsExpanded by remember { mutableStateOf(true) }
    var isCustomMultiplierVisible by remember { mutableStateOf(false) }
    var showIfInfoDialog by remember { mutableStateOf(false) }
    var showResetIfConfirmDialog by remember { mutableStateOf(false) }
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

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val projectedIncomeTotal = parsedIncome * multiplier
    val projectedOutgoingsTotal = selectedExpensesSum * multiplier
    val projectedNetBalance = projectedIncomeTotal - projectedOutgoingsTotal

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                })
            },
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
                    IconButton(onClick = { showIfInfoDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "How IF Projection Works Info",
                            tint = primaryTeal
                        )
                    }
                    IconButton(
                        onClick = { showResetIfConfirmDialog = true }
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
            BubbleFloatingActionButton(
                onClick = { viewModel.navigateTo(AppScreen.ANNUAL_CALCULATOR) },
                primaryColor = primaryTeal,
                textColor = primaryTeal,
                text = "SUM",
                iconVector = Icons.Default.CalendarToday,
                fontSize = 13f,
                modifier = Modifier
                    .navigationBarsPadding()
                    .offset(y = 20.dp)
                    .padding(bottom = 4.dp, end = 8.dp)
            )
        }
    ) { paddingValues ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = paddingValues.calculateTopPadding() + 8.dp,
                end = 16.dp,
                bottom = paddingValues.calculateBottomPadding() + 90.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 0. Top Integrated Card: Projected Results & Time Multiplier Controls (Lighter Cyan/Blue Card, Pure White Inner Remaining Balance Box)
            item(key = "projection_results_banner") {
                val isPositive = projectedNetBalance >= 0
                val resultColor = if (isPositive) IncomeGreen else ExpenseRose
                val resultBorderColor = if (isPositive) IncomeGreen.copy(alpha = 0.6f) else ExpenseRose.copy(alpha = 0.6f)
                val projectedResultCardBg = cardBg

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = projectedResultCardBg),
                    border = BorderStroke(1.5.dp, cardBorder)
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

                        Spacer(modifier = Modifier.height(10.dp))

                        val heroBoxBg = if (isDark) innerBoxBg else Color.White
                        val heroSubtextColor = if (isDark) textSecondary else Color(0xFF64748B)

                        // Net Projected Profit Hero Number Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(heroBoxBg)
                                .border(1.5.dp, resultBorderColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                .clickable { isProjectedResultsExpanded = !isProjectedResultsExpanded }
                                .padding(vertical = 14.dp, horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "REMAINING BALANCE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = heroSubtextColor,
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
                                            color = subheadTextColor,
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
                                            color = subheadTextColor,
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
                                        .background(dividerColor)
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                // Integrated Time Multiplier Duration Selector Section Header
                                Text(
                                    text = "TIME MULTIPLIER (DURATION)",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = subheadTextColor,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.5.sp,
                                    modifier = Modifier.align(Alignment.Start)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                // Row 1 (4 Equal-Sized Buttons): 1 Month, 3 Months, 6 Months, 9 Months
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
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
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (isSelected) primaryTeal else unselectedBtnBg)
                                                .border(
                                                    1.dp,
                                                    if (isSelected) primaryTeal else unselectedBtnBorder,
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .clickable { multiplierInput = multVal }
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else unselectedBtnText,
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // Row 2 (4 Equal-Sized Buttons): 1 Year, 2 Years, 3 Years, Manual ✏️
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        "12" to "1 Year",
                                        "24" to "2 Years",
                                        "36" to "3 Years"
                                    ).forEach { (multVal, label) ->
                                        val isSelected = multiplierInput == multVal
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (isSelected) primaryTeal else unselectedBtnBg)
                                                .border(
                                                    1.dp,
                                                    if (isSelected) primaryTeal else unselectedBtnBorder,
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .clickable { multiplierInput = multVal }
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else unselectedBtnText,
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }

                                    // 8th Button: Manual ✏️ (In line with Row 2, same size!)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isCustomMultiplierVisible) primaryTeal.copy(alpha = 0.15f) else unselectedBtnBg)
                                            .border(
                                                1.dp,
                                                if (isCustomMultiplierVisible) primaryTeal else unselectedBtnBorder,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable { isCustomMultiplierVisible = !isCustomMultiplierVisible }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (isCustomMultiplierVisible) "Hide ✏️" else "Manual ✏️",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = primaryTeal,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }

                                // Collapsible Custom Multiplier Input Field
                                AnimatedVisibility(
                                    visible = isCustomMultiplierVisible,
                                    enter = expandVertically(animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)),
                                    exit = shrinkVertically(animationSpec = tween(300)) + fadeOut(animationSpec = tween(300))
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Spacer(modifier = Modifier.height(10.dp))

                                        OutlinedTextField(
                                            value = multiplierInput,
                                            onValueChange = { input ->
                                                val clean = input.filter { it.isDigit() }
                                                if (clean.length <= 3) {
                                                    multiplierInput = clean
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            label = { Text("Custom Multiplier (Months)", color = subheadTextColor, fontSize = 12.sp) },
                                            placeholder = { Text("e.g. 5, 10, 18", color = subheadTextColor.copy(alpha = 0.6f)) },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedContainerColor = unselectedBtnBg,
                                                unfocusedContainerColor = unselectedBtnBg,
                                                focusedBorderColor = primaryTeal,
                                                unfocusedBorderColor = unselectedBtnBorder,
                                                focusedTextColor = textPrimary,
                                                unfocusedTextColor = textPrimary,
                                                cursorColor = primaryTeal
                                            )
                                        )
                                    }
                                }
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
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { focusState ->
                                    if (focusState.isFocused) {
                                        coroutineScope.launch {
                                            listState.animateScrollToItem(index = 1)
                                        }
                                    }
                                },
                            placeholder = { Text("0.00", fontWeight = FontWeight.Bold, color = primaryTeal.copy(alpha = 0.5f), fontSize = 18.sp) },
                            leadingIcon = {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_app_logo),
                                    contentDescription = "MoneySight Logo Emblem",
                                    modifier = Modifier
                                        .padding(start = 8.dp)
                                        .size(28.dp)
                                        .clip(CircleShape)
                                )
                            },
                            prefix = { Text("£ ", fontWeight = FontWeight.Bold, color = primaryTeal, fontSize = 18.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                }
                            ),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = innerBoxBg,
                                unfocusedContainerColor = innerBoxBg,
                                focusedBorderColor = primaryTeal,
                                unfocusedBorderColor = primaryTeal.copy(alpha = 0.4f),
                                focusedTextColor = textPrimary,
                                unfocusedTextColor = textPrimary,
                                cursorColor = primaryTeal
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

    // Pop-up dialog explaining How IF Projection Works
    if (showIfInfoDialog) {
        AlertDialog(
            onDismissRequest = { showIfInfoDialog = false },
            containerColor = if (isDark) Color(0xFF0A2A26) else Color(0xFFFFFFFF),
            shape = RoundedCornerShape(22.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(lightTealContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("⚡", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "How IF Projection Works ⚡",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        fontSize = 18.sp
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "IF Projection calculates your long-term financial growth by multiplying your payday income and live outgoings over any period of time.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = textSecondary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isDark) Color(0xFF06211E) else Color(0xFFF0FDFA))
                            .border(1.dp, if (isDark) Color(0xFF14534C) else Color(0xFFCCFBF1), RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.Top) {
                                Text("1️⃣ ", fontSize = 12.sp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Payday Income: Enter your period income as the base for your projection into the field marked:",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = textPrimary,
                                        fontSize = 12.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_app_logo),
                                            contentDescription = "MoneySight Logo Emblem",
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clip(CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "INCOME / PAYDAY",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = textPrimary,
                                            fontSize = 12.5.sp
                                        )
                                    }
                                }
                            }
                            Row(verticalAlignment = Alignment.Top) {
                                Text("2️⃣ ", fontSize = 12.sp)
                                Text(
                                    text = "Your Expenses: Tick or untick live bills to include or exclude them. Use Select All / Deselect All or Search to filter quickly.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = textPrimary,
                                    fontSize = 12.sp
                                )
                            }
                            Row(verticalAlignment = Alignment.Top) {
                                Text("3️⃣ ", fontSize = 12.sp)
                                Text(
                                    text = "Time Multiplier: Select a duration (1 Month to 4 Years) or tap Manual ✏️ to enter any custom number of months.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = textPrimary,
                                    fontSize = 12.sp
                                )
                            }
                            Row(verticalAlignment = Alignment.Top) {
                                Text("4️⃣ ", fontSize = 12.sp)
                                Text(
                                    text = "Net Projected Profit: The top white hero card calculates your total profit, money made, and money paid over your selected duration.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = textPrimary,
                                    fontSize = 12.sp
                                )
                            }
                            Row(verticalAlignment = Alignment.Top) {
                                Text("5️⃣ ", fontSize = 12.sp)
                                Text(
                                    text = "Projection Calculator: Tap Projection 📅 floating button to simulate multi-month cost progression for individual bills.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = textPrimary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showIfInfoDialog = false },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryTeal,
                        contentColor = Color.White
                    )
                ) {
                    Text("Got It!", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Reset IF Projection Calculator Confirmation Dialog
    if (showResetIfConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetIfConfirmDialog = false },
            containerColor = cardBg,
            shape = RoundedCornerShape(22.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(primaryTeal.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = primaryTeal,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Reset IF Calculator?",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        fontSize = 18.sp
                    )
                }
            },
            text = {
                Text(
                    text = "Are you sure you want to reset your IF Projection calculator? This will reset your income payday amount, time multiplier, and bill selections back to default.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = textSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        incomeInput = if (totalIncome > 0) totalIncome.toString() else "2500"
                        multiplierInput = "1"
                        outgoingsSearchQuery = ""
                        liveExpenses.forEach { includedExpensesMap[it.id] = true }
                        showResetIfConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryTeal,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Reset", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetIfConfirmDialog = false }
                ) {
                    Text("Cancel", color = textSecondary, fontWeight = FontWeight.Medium)
                }
            }
        )
    }
}


