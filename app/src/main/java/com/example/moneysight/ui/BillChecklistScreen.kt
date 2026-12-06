package com.moneysight.app.ui

import androidx.activity.compose.BackHandler
import com.moneysight.app.ui.components.BubbleFloatingActionButton
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.res.painterResource
import com.moneysight.app.R
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Refresh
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
import com.moneysight.app.ui.components.SimulateGraphDialog
import com.moneysight.app.ui.theme.LocalMoneySightColors
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneysight.app.model.Expense
import androidx.compose.ui.graphics.Color
import com.moneysight.app.ui.theme.ChecklistBorder
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.material.icons.automirrored.filled.StickyNote2
import androidx.compose.material.icons.filled.FactCheck
import com.moneysight.app.ui.components.CalendarDayIcon
import com.moneysight.app.ui.components.RealisticCirclePaidStamp
import com.moneysight.app.ui.components.SimulateGraphDialog
import com.moneysight.app.ui.theme.ChecklistBorder
import com.moneysight.app.ui.theme.ChecklistDarkBackground
import com.moneysight.app.ui.theme.ChecklistPurpleContainer
import com.moneysight.app.ui.theme.ChecklistPurpleLight
import com.moneysight.app.ui.theme.ChecklistPurplePrimary
import com.moneysight.app.ui.theme.ChecklistSurface
import com.moneysight.app.ui.theme.EntryTeal
import com.moneysight.app.ui.theme.ExpenseBorder
import com.moneysight.app.ui.theme.ExpenseRose
import com.moneysight.app.ui.theme.ExpenseRoseContainer
import com.moneysight.app.ui.theme.ExpenseSurface
import com.moneysight.app.ui.theme.IncomeBorder
import com.moneysight.app.ui.theme.IncomeGreen
import com.moneysight.app.ui.theme.IncomeGreenContainer
import com.moneysight.app.ui.theme.IncomeSurface
import com.moneysight.app.ui.theme.OnChecklistPurple
import com.moneysight.app.ui.theme.ChecklistSurfaceVariant
import com.moneysight.app.ui.theme.TextMutedOnDark
import com.moneysight.app.ui.theme.TextPrimaryOnDark
import com.moneysight.app.ui.theme.TextSecondaryOnDark
import com.moneysight.app.ui.theme.WarningAmber
import com.moneysight.app.ui.theme.WarningRed
import com.moneysight.app.util.CurrencyUtils
import com.moneysight.app.util.DateUtils
import com.moneysight.app.util.DueDateStatus
import com.moneysight.app.util.ExpenseCategories
import com.moneysight.app.viewmodel.AppScreen
import com.moneysight.app.viewmodel.ChecklistFilter
import com.moneysight.app.viewmodel.MoneySightViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillChecklistScreen(
    viewModel: MoneySightViewModel,
    modifier: Modifier = Modifier
) {
    BackHandler {
        viewModel.navigateTo(AppScreen.MAIN)
    }

    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val paidExpensesTotal by viewModel.paidExpensesTotal.collectAsStateWithLifecycle()
    val unpaidExpensesTotal by viewModel.unpaidExpensesTotal.collectAsStateWithLifecycle()
    val totalExpenses by viewModel.totalExpenses.collectAsStateWithLifecycle()
    val paidExpensesCount by viewModel.paidExpensesCount.collectAsStateWithLifecycle()
    val unpaidExpensesCount by viewModel.unpaidExpensesCount.collectAsStateWithLifecycle()
    val stampedExpensesCount by viewModel.stampedExpensesCount.collectAsStateWithLifecycle()
    val unstampedExpensesCount by viewModel.unstampedExpensesCount.collectAsStateWithLifecycle()
    val totalExpensesCount by viewModel.totalExpensesCount.collectAsStateWithLifecycle()

    val manualChecklistIncomeInput by viewModel.manualChecklistIncomeInput.collectAsStateWithLifecycle()

    var localIncomeText by remember { mutableStateOf(manualChecklistIncomeInput) }

    LaunchedEffect(manualChecklistIncomeInput) {
        if (localIncomeText.isEmpty() && manualChecklistIncomeInput.isNotEmpty()) {
            localIncomeText = manualChecklistIncomeInput
        }
    }

    val checklistFilter by viewModel.checklistFilter.collectAsStateWithLifecycle()
    val checklistExpenses by viewModel.checklistExpenses.collectAsStateWithLifecycle()
    val isGroupedChecklistMode by viewModel.isGroupedChecklistMode.collectAsStateWithLifecycle()

    val categoryBreakdowns by viewModel.categoryBreakdownList.collectAsStateWithLifecycle()
    val liveExpenses by viewModel.liveExpenses.collectAsStateWithLifecycle()
    val totalLiveExpenses by viewModel.totalLiveExpenses.collectAsStateWithLifecycle()
    val showSimulateGraphDialog by viewModel.showSimulateGraphDialog.collectAsStateWithLifecycle()
    val showResetAllBillsDialog by viewModel.showResetAllBillsDialog.collectAsStateWithLifecycle()

    var isSimulateListExpanded by remember { mutableStateOf(false) }
    var showSimulateInfoDialog by remember { mutableStateOf(false) }

    // Map tracking expanded state for each group (collapsed by default)
    val expandedGroupsMap = remember { mutableStateMapOf<String, Boolean>() }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                })
            },
        containerColor = ChecklistDarkBackground,
        floatingActionButton = {
            BubbleFloatingActionButton(
                onClick = { viewModel.openSimulateGraphDialog() },
                primaryColor = Color(0xFF6C5CE7),
                textColor = Color(0xFF6C5CE7),
                text = "GRAPH",
                iconVector = Icons.Default.PieChart,
                fontSize = 11.5f,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp, end = 8.dp)
            )
        },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.FactCheck,
                            contentDescription = null,
                            tint = ChecklistPurplePrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Simulate",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryOnDark
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.MAIN) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Main",
                            tint = TextPrimaryOnDark
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showSimulateInfoDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "How Simulate Works Info",
                            tint = ChecklistPurpleLight
                        )
                    }
                    IconButton(onClick = { viewModel.openResetAllBillsDialog() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset All Bills to Unticked",
                            tint = ChecklistPurplePrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ChecklistDarkBackground)
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = paddingValues.calculateTopPadding() + 16.dp,
                end = 16.dp,
                bottom = paddingValues.calculateBottomPadding() + 120.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 0. Manual Income Allocation Space (On Top of Summary)
            item {
                val incomeAmount = CurrencyUtils.parseAmount(localIncomeText) ?: 0.0
                val remainingAfterUnpaid = incomeAmount - unpaidExpensesTotal

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ChecklistSurface),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(ChecklistBorder))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {
                        val isDarkSimulate = LocalMoneySightColors.current.isDark
                        val balanceBoxBg = if (isDarkSimulate) ChecklistSurfaceVariant else Color.White
                        val balanceSubtextColor = if (isDarkSimulate) TextSecondaryOnDark else Color(0xFF64748B)

                        // Calculated "REMAINING BALANCE" Summary Box (Centralized Alignment!)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(balanceBoxBg)
                                .border(
                                    1.5.dp,
                                    if (remainingAfterUnpaid >= 0) IncomeGreen.copy(alpha = 0.6f)
                                    else ExpenseRose.copy(alpha = 0.6f),
                                    RoundedCornerShape(14.dp)
                                )
                                .padding(14.dp),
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
                                    color = if (remainingAfterUnpaid >= 0) IncomeGreen else ExpenseRose,
                                    letterSpacing = 0.8.sp,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = "Bank balance after unpaid bills.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = balanceSubtextColor,
                                    fontSize = 10.5.sp,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = CurrencyUtils.formatPounds(remainingAfterUnpaid),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (remainingAfterUnpaid >= 0) IncomeGreen else ExpenseRose,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "CURRENT BALANCE (£)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = ChecklistPurpleLight,
                            fontSize = 11.sp,
                            letterSpacing = 0.5.sp
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        // Manual Income / Current Balance Input Field
                        OutlinedTextField(
                            value = localIncomeText,
                            onValueChange = { input ->
                                val clean = input.replace(",", ".")
                                if (clean.isEmpty() || clean.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                                    localIncomeText = clean
                                    viewModel.onChecklistIncomeInputChanged(clean)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("0.00", fontWeight = FontWeight.Bold, color = ChecklistPurpleLight.copy(alpha = 0.5f), fontSize = 18.sp) },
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
                            prefix = { Text("£ ", fontWeight = FontWeight.Bold, color = ChecklistPurpleLight, fontSize = 18.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                    viewModel.onChecklistIncomeInputChanged(localIncomeText)
                                }
                            ),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = ChecklistSurfaceVariant,
                                unfocusedContainerColor = ChecklistSurfaceVariant,
                                focusedBorderColor = ChecklistPurpleLight,
                                unfocusedBorderColor = ChecklistPurpleLight.copy(alpha = 0.4f),
                                focusedTextColor = TextPrimaryOnDark,
                                unfocusedTextColor = TextPrimaryOnDark,
                                cursorColor = ChecklistPurpleLight
                            )
                        )
                    }
                }
            }
            // 1. "Your Expenses" Summary & Collapsible Checklist Header Card
            item(key = "your_expenses_summary_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ExpenseSurface),
                    border = BorderStroke(1.dp, ExpenseBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {
                        // Header Row: Title "Your Expenses", Total Count Badge, Expand/Collapse Chevron
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isSimulateListExpanded = !isSimulateListExpanded },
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
                                if (checklistExpenses.isNotEmpty()) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(ExpenseRoseContainer)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "${checklistExpenses.size}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = ExpenseRose
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = { isSimulateListExpanded = !isSimulateListExpanded },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSimulateListExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (isSimulateListExpanded) "Collapse Expenses" else "Expand Expenses",
                                    tint = ExpenseRose
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Summary Statistics Cards Grid: TICKED & UNTICKED (Always visible!)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Ticked Bills Card
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(IncomeGreenContainer.copy(alpha = 0.35f))
                                    .border(1.dp, IncomeGreen.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .padding(14.dp)
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "TICKED",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = IncomeGreen,
                                            fontSize = 11.sp
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(IncomeGreenContainer)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "$paidExpensesCount",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = IncomeGreen,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "-${CurrencyUtils.formatPounds(paidExpensesTotal)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = IncomeGreen
                                    )
                                }
                            }

                            // Unticked Bills Left Card
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ExpenseRoseContainer.copy(alpha = 0.45f))
                                    .border(1.dp, ExpenseRose.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .padding(14.dp)
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "UNTICKED",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = ExpenseRose,
                                            fontSize = 11.sp
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(ExpenseRoseContainer)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "$unpaidExpensesCount",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = ExpenseRose,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "-${CurrencyUtils.formatPounds(unpaidExpensesTotal)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ExpenseRose
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Collapsible Filter Selector & Checklist Items
            item(key = "animated_simulate_checklist_content") {
                AnimatedVisibility(
                    visible = isSimulateListExpanded,
                    enter = expandVertically(animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)),
                    exit = shrinkVertically(animationSpec = tween(300)) + fadeOut(animationSpec = tween(300))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Filter Selector Chips & Grouping View Segmented Control
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Filter Chips (Unpaid, Paid, All)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ChecklistFilter.entries.forEach { filter ->
                                    val isSelected = checklistFilter == filter
                                    val filterCount = when (filter) {
                                        ChecklistFilter.ALL -> totalExpensesCount
                                        ChecklistFilter.PAID_ONLY -> paidExpensesCount
                                        ChecklistFilter.UNPAID_ONLY -> unpaidExpensesCount
                                        ChecklistFilter.STAMPED_ONLY -> stampedExpensesCount
                                        ChecklistFilter.UNSTAMPED_ONLY -> unstampedExpensesCount
                                    }
                                    val chipLabel = "${filter.label} ($filterCount)"

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(if (isSelected) ChecklistPurplePrimary else ChecklistSurface)
                                            .border(
                                                1.dp,
                                                if (isSelected) ChecklistPurplePrimary else ChecklistBorder,
                                                RoundedCornerShape(20.dp)
                                            )
                                            .clickable { viewModel.onChecklistFilterSelected(filter) }
                                            .padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = chipLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) Color.White else TextPrimaryOnDark,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }

                            // Combined View Mode Toggle Button Placed on the Right
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ChecklistPurplePrimary)
                                        .clickable { viewModel.toggleChecklistGroupedMode() }
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (isGroupedChecklistMode) Icons.Default.Folder else Icons.AutoMirrored.Filled.FormatListBulleted,
                                            contentDescription = if (isGroupedChecklistMode) "Grouped Folders" else "Flat List",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isGroupedChecklistMode) "Grouped Folders" else "Flat List",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }

                        // Checklist Items
                        if (checklistExpenses.isEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = ChecklistSurface),
                                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(ChecklistBorder))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(ChecklistPurpleContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = ChecklistPurplePrimary,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = when (checklistFilter) {
                                            ChecklistFilter.UNPAID_ONLY -> "All bills ticked!"
                                            ChecklistFilter.PAID_ONLY -> "No ticked bills yet."
                                            ChecklistFilter.ALL -> "No bills recorded."
                                            ChecklistFilter.STAMPED_ONLY -> "No stamped bills yet."
                                            ChecklistFilter.UNSTAMPED_ONLY -> "No unstamped bills found."
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimaryOnDark
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = when (checklistFilter) {
                                            ChecklistFilter.UNPAID_ONLY -> "You have ticked all items in Simulate. Excellent job!"
                                            ChecklistFilter.PAID_ONLY -> "Tick off unticked bills below to track them as ticked."
                                            ChecklistFilter.ALL -> "Add expenses on the main screen to track them here."
                                            ChecklistFilter.STAMPED_ONLY -> "Stamp bills on the main page to filter them here."
                                            ChecklistFilter.UNSTAMPED_ONLY -> "All recorded bills have been stamped on the main page."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondaryOnDark,
                                        textAlign = TextAlign.Center,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        } else if (isGroupedChecklistMode) {
                            // GROUPED VIEW: Distinct Master Group Folder Header Cards
                            val groupedExpenses = checklistExpenses.groupBy { it.groupId to it.groupName }

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                groupedExpenses.forEach { (groupKey, groupBills) ->
                                    val (groupId, groupName) = groupKey
                                    val isAllGroupPaid = groupBills.all { it.isPaid }
                                    val groupTotalAmount = groupBills.sumOf { it.amount }
                                    val isGroupExpanded = expandedGroupsMap[groupId] ?: false

                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    expandedGroupsMap[groupId] = !isGroupExpanded
                                                },
                                            shape = RoundedCornerShape(18.dp),
                                            colors = CardDefaults.cardColors(containerColor = ChecklistSurfaceVariant),
                                            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(ChecklistPurplePrimary.copy(alpha = 0.6f)))
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Checkbox(
                                                        checked = isAllGroupPaid,
                                                        onCheckedChange = {
                                                            viewModel.toggleGroupExpensesPaidStatus(groupId, !isAllGroupPaid)
                                                        },
                                                        colors = CheckboxDefaults.colors(
                                                            checkedColor = ChecklistPurplePrimary,
                                                            uncheckedColor = ExpenseRose,
                                                            checkmarkColor = ChecklistDarkBackground
                                                        )
                                                    )

                                                    Spacer(modifier = Modifier.width(8.dp))

                                                    Box(
                                                        modifier = Modifier
                                                            .size(32.dp)
                                                            .clip(CircleShape)
                                                            .background(ChecklistPurpleContainer),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Folder,
                                                            contentDescription = null,
                                                            tint = ChecklistPurplePrimary,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }

                                                    Spacer(modifier = Modifier.width(10.dp))

                                                    val paidInGroup = groupBills.count { it.isPaid }
                                                    val stampedInGroup = groupBills.count { it.isStamped }
                                                    val totalInGroup = groupBills.size
                                                    val stampedText = if (stampedInGroup > 0) " • $stampedInGroup stamped" else ""
                                                    val groupSubtext = if (isAllGroupPaid) {
                                                        "All $totalInGroup ticked$stampedText • -${CurrencyUtils.formatPounds(groupTotalAmount)}"
                                                    } else {
                                                        "$paidInGroup of $totalInGroup ticked$stampedText • -${CurrencyUtils.formatPounds(groupTotalAmount)}"
                                                    }

                                                    Column {
                                                        Text(
                                                            text = groupName.ifBlank { "General" },
                                                            style = MaterialTheme.typography.titleMedium,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = ChecklistPurplePrimary
                                                        )
                                                        Text(
                                                            text = groupSubtext,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = TextSecondaryOnDark,
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Medium
                                                        )
                                                    }
                                                }

                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(if (isAllGroupPaid) ChecklistPurpleContainer else ExpenseRoseContainer)
                                                            .clickable {
                                                                viewModel.toggleGroupExpensesPaidStatus(groupId, !isAllGroupPaid)
                                                            }
                                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                                    ) {
                                                        Text(
                                                            text = if (isAllGroupPaid) "Untick Group" else "Tick Group",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isAllGroupPaid) ChecklistPurpleLight else ExpenseRose,
                                                            fontSize = 11.sp
                                                        )
                                                    }

                                                    Spacer(modifier = Modifier.width(4.dp))

                                                    IconButton(
                                                        onClick = {
                                                            expandedGroupsMap[groupId] = !isGroupExpanded
                                                        },
                                                        modifier = Modifier.size(32.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = if (isGroupExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                            contentDescription = if (isGroupExpanded) "Collapse Group" else "Expand Group",
                                                            tint = ChecklistPurplePrimary
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        if (isGroupExpanded) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(start = 12.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                groupBills.forEach { expense ->
                                                    BillChecklistItem(
                                                        expense = expense,
                                                        onTogglePaid = { viewModel.toggleExpensePaidStatus(expense.id) }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            // FLAT LIST VIEW
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                checklistExpenses.forEach { expense ->
                                    BillChecklistItem(
                                        expense = expense,
                                        onTogglePaid = { viewModel.toggleExpensePaidStatus(expense.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // Reset / Refresh All Bills Confirmation Dialog
    if (showResetAllBillsDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissResetAllBillsDialog() },
            containerColor = ChecklistSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = ChecklistPurplePrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Reset Bill Checklist?",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryOnDark
                    )
                }
            },
            text = {
                Text(
                    text = "Are you sure you want to reset the bill checklist? Stamped bills will be marked as ticked, and unstamped bills will be marked as unticked.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryOnDark
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmResetAllBillsToUnpaid() },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChecklistPurplePrimary,
                        contentColor = OnChecklistPurple
                    )
                ) {
                    Text("Reset Checklist", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { viewModel.dismissResetAllBillsDialog() },
                    shape = RoundedCornerShape(10.dp),
                    border = ButtonDefaults.outlinedButtonBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(ChecklistBorder))
                ) {
                    Text("Cancel", color = TextSecondaryOnDark)
                }
            }
        )
    }

    // Simulate Category Breakdown Graph Dialog (STRICTLY reflects Live expenses ONLY)
    if (showSimulateGraphDialog) {
        SimulateGraphDialog(
            categoryBreakdowns = categoryBreakdowns,
            totalExpenses = totalLiveExpenses,
            allExpenses = liveExpenses,
            onDismiss = { viewModel.dismissSimulateGraphDialog() }
        )
    }

    // Pop-up dialog explaining How Simulate Works
    if (showSimulateInfoDialog) {
        AlertDialog(
            onDismissRequest = { showSimulateInfoDialog = false },
            containerColor = ChecklistSurface,
            shape = RoundedCornerShape(22.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(ChecklistPurpleContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = ChecklistPurpleLight,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "How Simulate Works 💡",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryOnDark,
                        fontSize = 18.sp
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Simulate helps you see if you are still on track with paying your bills. You might start the month with a great budget plan, but things can change halfway through and money could be spent elsewhere. Simulate keeps you on track so you never run out of money unexpectedly!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondaryOnDark,
                        fontSize = 12.5.sp,
                        lineHeight = 17.5.sp
                    )

                    Text(
                        text = "3 EASY STEPS:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ChecklistPurpleLight,
                        fontSize = 11.sp,
                        letterSpacing = 0.5.sp
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ChecklistPurpleContainer.copy(alpha = 0.5f))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.Top) {
                                Text("1️⃣ ", fontSize = 12.sp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Enter Current Money Left: Start by typing the current money left in your account into the field marked:",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimaryOnDark,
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
                                            text = "Current Balance",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimaryOnDark,
                                            fontSize = 12.5.sp
                                        )
                                    }
                                }
                            }
                            Row(verticalAlignment = Alignment.Top) {
                                Text("2️⃣ ", fontSize = 12.sp)
                                Text(
                                    text = "Tick Off Paid Expenses: As you pay off bills or untick them, your Remaining Balance updates in real time to show what you have left after paying all remaining unticked expenses.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimaryOnDark,
                                    fontSize = 12.sp
                                )
                            }
                            Row(verticalAlignment = Alignment.Top) {
                                Text("3️⃣ ", fontSize = 12.sp)
                                Text(
                                    text = "Check If You're On Track: If your Remaining Balance is positive (green), you are safe! If it's negative (red), it warns you early so you can adjust before running out of money.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimaryOnDark,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    // Guideline Note Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ChecklistPurpleContainer.copy(alpha = 0.3f))
                            .border(1.dp, ChecklistPurpleLight.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Text("💡 ", fontSize = 11.5.sp)
                            Text(
                                text = "Guideline: Your stamped bills from the main screen start ticked off by default as a guideline. You can always tick or untick any bill manually.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondaryOnDark,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showSimulateInfoDialog = false },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChecklistPurplePrimary,
                        contentColor = Color.White
                    )
                ) {
                    Text("Got It!", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun BillChecklistItem(
    expense: Expense,
    onTogglePaid: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBg = if (expense.isPaid) IncomeSurface.copy(alpha = 0.6f) else ChecklistSurface
    val cardBorder = if (expense.isPaid) IncomeBorder.copy(alpha = 0.5f) else ChecklistBorder

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onTogglePaid() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(cardBorder))
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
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
                    // Interactive Checkbox / Tick Icon
                    Checkbox(
                        checked = expense.isPaid,
                        onCheckedChange = { onTogglePaid() },
                        colors = CheckboxDefaults.colors(
                            checkedColor = ChecklistPurplePrimary,
                            uncheckedColor = ExpenseRose,
                            checkmarkColor = ChecklistDarkBackground
                        )
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Column {
                        Text(
                            text = expense.description,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryOnDark
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Right: Amount
                Text(
                    text = "-${CurrencyUtils.formatPounds(expense.amount)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (expense.isPaid) ChecklistPurplePrimary else ExpenseRose
                )
            }

            // Matching Realistic Circular Rubber Paid Stamp Centered in Middle of Card!
            if (expense.isStamped) {
                Box(
                    modifier = Modifier.matchParentSize(),
                    contentAlignment = Alignment.Center
                ) {
                    RealisticCirclePaidStamp()
                }
            }
        }
    }
}

/**
 * Graphic rendering a pile & stack of 3D green loose coins with milled edge ridges matching the requested design.
 */
@Composable
fun GreenLooseCoinsGraphic(
    modifier: Modifier = Modifier,
    color: Color = IncomeGreen
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val mainGreen = color
        val faceGreen = Color(0xFF4ADE80)
        val rimGreen = Color(0xFF22C55E)
        val strokeW = 1.8.dp.toPx()

        // 1. TALL STACK (BACK RIGHT)
        val rightStackX = w * 0.36f
        val rightStackY = h * 0.08f
        val rightStackW = w * 0.54f
        val rightStackH = h * 0.22f

        // Bottom Layer of Right Stack
        drawOval(
            color = rimGreen,
            topLeft = Offset(rightStackX, rightStackY + h * 0.16f),
            size = Size(rightStackW, rightStackH)
        )
        drawOval(
            color = mainGreen,
            topLeft = Offset(rightStackX, rightStackY + h * 0.16f),
            size = Size(rightStackW, rightStackH),
            style = Stroke(width = strokeW)
        )

        // Middle Layer of Right Stack
        drawOval(
            color = rimGreen,
            topLeft = Offset(rightStackX, rightStackY + h * 0.08f),
            size = Size(rightStackW, rightStackH)
        )
        drawOval(
            color = mainGreen,
            topLeft = Offset(rightStackX, rightStackY + h * 0.08f),
            size = Size(rightStackW, rightStackH),
            style = Stroke(width = strokeW)
        )

        // Top Layer of Right Stack
        drawOval(
            color = faceGreen,
            topLeft = Offset(rightStackX, rightStackY),
            size = Size(rightStackW, rightStackH)
        )
        drawOval(
            color = mainGreen,
            topLeft = Offset(rightStackX, rightStackY),
            size = Size(rightStackW, rightStackH),
            style = Stroke(width = strokeW)
        )
        // Milled ridges on right stack
        for (r in 1..4) {
            val rx = rightStackX + (r * rightStackW / 5f)
            drawLine(
                color = mainGreen,
                start = Offset(rx, rightStackY + rightStackH * 0.45f),
                end = Offset(rx, rightStackY + rightStackH * 0.92f),
                strokeWidth = strokeW
            )
        }

        // 2. SHORT STACK (BOTTOM LEFT)
        val leftStackX = w * 0.02f
        val leftStackY = h * 0.46f
        val leftStackW = w * 0.52f
        val leftStackH = h * 0.22f

        // Bottom coin of left stack
        drawOval(
            color = rimGreen,
            topLeft = Offset(leftStackX, leftStackY + h * 0.14f),
            size = Size(leftStackW, leftStackH)
        )
        drawOval(
            color = mainGreen,
            topLeft = Offset(leftStackX, leftStackY + h * 0.14f),
            size = Size(leftStackW, leftStackH),
            style = Stroke(width = strokeW)
        )

        // Top coin of left stack
        drawOval(
            color = faceGreen,
            topLeft = Offset(leftStackX, leftStackY),
            size = Size(leftStackW, leftStackH)
        )
        drawOval(
            color = mainGreen,
            topLeft = Offset(leftStackX, leftStackY),
            size = Size(leftStackW, leftStackH),
            style = Stroke(width = strokeW)
        )
        // Milled ridges on left stack
        for (r in 1..4) {
            val lx = leftStackX + (r * leftStackW / 5f)
            drawLine(
                color = mainGreen,
                start = Offset(lx, leftStackY + leftStackH * 0.45f),
                end = Offset(lx, leftStackY + leftStackH * 0.92f),
                strokeWidth = strokeW
            )
        }

        // 3. TILTED LOOSE COIN (FRONT RIGHT)
        withTransform({
            rotate(degrees = -32f, pivot = Offset(w * 0.72f, h * 0.68f))
        }) {
            val tiltX = w * 0.46f
            val tiltY = h * 0.46f
            val tiltW = w * 0.46f
            val tiltH = h * 0.34f

            drawOval(
                color = faceGreen,
                topLeft = Offset(tiltX, tiltY),
                size = Size(tiltW, tiltH)
            )
            drawOval(
                color = mainGreen,
                topLeft = Offset(tiltX, tiltY),
                size = Size(tiltW, tiltH),
                style = Stroke(width = strokeW)
            )

            // 3D Rim thickness with milled ridges
            drawArc(
                color = rimGreen,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(tiltX, tiltY + tiltH * 0.22f),
                size = Size(tiltW, tiltH * 0.8f)
            )
            drawArc(
                color = mainGreen,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(tiltX, tiltY + tiltH * 0.22f),
                size = Size(tiltW, tiltH * 0.8f),
                style = Stroke(width = strokeW)
            )
            for (r in 1..5) {
                val tx = tiltX + (r * tiltW / 6f)
                drawLine(
                    color = mainGreen,
                    start = Offset(tx, tiltY + tiltH * 0.45f),
                    end = Offset(tx, tiltY + tiltH * 0.85f),
                    strokeWidth = strokeW
                )
            }
        }
    }
}
