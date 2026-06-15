package com.example.ui.views

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import com.example.data.GroceryItem
import com.example.data.TodoTask
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.componets.GeometricCard
import com.example.ui.componets.NokiaBezelCasing
import com.example.ui.componets.PixelDesigns
import com.example.ui.componets.PixelIcon
import com.example.ui.componets.PixelSyncAnimation
import com.example.ui.componets.RetroBlockBox
import com.example.ui.componets.RetroIconButton
import com.example.ui.componets.RetroTactileButton
import com.example.ui.componets.getRetroThemeColors
import com.example.ui.sound.RetroSound
import com.example.viewmodel.MainViewModel
import java.util.Calendar

val LocalRetroFontPreset = androidx.compose.runtime.staticCompositionLocalOf { 0 }

@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
    fontFamily: FontFamily? = null,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    val preset = LocalRetroFontPreset.current
    val finalFont = when (preset) {
        0 -> FontFamily.Monospace // Classic
        1 -> FontFamily.SansSerif // Pixelify
        2 -> FontFamily.Monospace // Doto
        3 -> FontFamily.SansSerif // Tiny5
        4 -> FontFamily.Serif     // Bitcount
        else -> FontFamily.Monospace
    }
    val finalWeight = fontWeight ?: when (preset) {
        0 -> FontWeight.Bold
        1 -> FontWeight.ExtraBold
        2 -> FontWeight.SemiBold
        3 -> FontWeight.Bold
        4 -> FontWeight.ExtraBold
        else -> FontWeight.Bold
    }
    val finalSpacing = when (preset) {
        0 -> 0.sp
        1 -> 0.4.sp
        2 -> 3.sp // Doto wide-grid retro dots feel
        3 -> (-0.8).sp // Tiny5 micro compact density
        4 -> 1.5.sp // Bitcount Grid spacing
        else -> 0.sp
    }
    androidx.compose.material3.Text(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontFamily = finalFont,
        fontWeight = finalWeight,
        letterSpacing = finalSpacing,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow
    )
}

@Composable
fun RetroMainScreen(viewModel: MainViewModel) {
    val backlight by viewModel.backlightColorLabel.collectAsState()
    val isSoundOn by viewModel.soundEnabled.collectAsState()
    val soundStyle by viewModel.soundStyleLabel.collectAsState()
    val isDriveConnected by viewModel.driveConnected.collectAsState()
    val isDriveSyncing by viewModel.driveSyncing.collectAsState()
    val driveBackupJson by viewModel.backupJsonOutput.collectAsState()

    val currentMonthKey by viewModel.selectedMonthKey.collectAsState()
    val currentYearKey by viewModel.selectedYearKey.collectAsState()
    val currentDateKey by viewModel.selectedDateKey.collectAsState()

    // Query Lists
    val groceryList by viewModel.groceriesForMonth.collectAsState()
    val yearlyGroceryList by viewModel.groceriesForYear.collectAsState()
    val taskListForMonth by viewModel.tasksForMonth.collectAsState()
    val taskListForDate by viewModel.tasksForDate.collectAsState()

    // Simple view coordinator state (0: GROCERY LIST, 1: DAILY TODO, 2: STATS/REPORT, 3: CLOUD LOG)
    var selectedScreenTab by remember { mutableStateOf(0) }

    val themeColors = getRetroThemeColors(backlight)
    val lcdBg = themeColors.first
    val lcdDark = themeColors.second

    val fontStyleSelect by viewModel.fontStylePreset.collectAsState()

    // 8-Bit Boot and Device Password authentication states
    val storedPassword by viewModel.appPassword.collectAsState()
    var showBootScreen by remember { mutableStateOf(true) }
    var isUnlocked by remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(storedPassword) {
        if (storedPassword.isEmpty()) {
            isUnlocked = true
        }
    }

    androidx.compose.runtime.CompositionLocalProvider(LocalRetroFontPreset provides fontStyleSelect) {
        NokiaBezelCasing(
            backlightColor = backlight,
            onBacklightToggle = { viewModel.setBacklightColor(it) },
            onSoundToggle = { viewModel.toggleMuted() },
            isSoundOn = isSoundOn,
            onDriveToggle = {
                if (isDriveConnected) {
                    viewModel.disconnectGoogleDrive()
                } else {
                    viewModel.connectGoogleDrive()
                }
            },
            isDriveConnected = isDriveConnected
        ) {
            if (showBootScreen) {
                BootScreenContent(themeBg = lcdBg, themeDark = lcdDark) {
                    showBootScreen = false
                }
            } else if (!isUnlocked && storedPassword.isNotEmpty()) {
                LockScreenContent(
                    correctPassword = storedPassword,
                    themeBg = lcdBg,
                    themeDark = lcdDark,
                    onUnlocked = { isUnlocked = true }
                )
            } else {
                // Inner LCD contents
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                ) {
            // Screen header & Backlight status panel
            LCDHeader(
                currentDate = currentDateKey,
                backlightLabel = backlight,
                isDriveConnected = isDriveConnected,
                isDriveSyncing = isDriveSyncing,
                textColor = lcdDark
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Quick Stats Grid (Geometric Balance)
            val completedTasksMonth = remember(taskListForMonth) { taskListForMonth.count { it.isCompleted } }
            val totalTasksMonth = taskListForMonth.size
            val completionRatePct = if (totalTasksMonth > 0) (completedTasksMonth * 100) / totalTasksMonth else 0
            
            val yearlyTotalVal = yearlyGroceryList.sumOf { it.price }
            val yearlyAccruedStr = if (yearlyTotalVal >= 1000.0) {
                "$${String.format("%.1fk", yearlyTotalVal / 1000.0)}"
            } else {
                "$${String.format("%.2f", yearlyTotalVal)}"
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GeometricCard(
                    backlightColor = lcdBg,
                    darkColor = lcdDark,
                    modifier = Modifier.weight(1f),
                    shadowOffset = 2.dp
                ) {
                    Column {
                        Text(
                            text = "COMPLETION",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            color = lcdDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$completionRatePct%",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = lcdDark
                        )
                    }
                }
                GeometricCard(
                    backlightColor = lcdBg,
                    darkColor = lcdDark,
                    modifier = Modifier.weight(1f),
                    shadowOffset = 2.dp
                ) {
                    Column {
                        Text(
                            text = "YEARLY ACC.",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            color = lcdDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = yearlyAccruedStr,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = lcdDark
                        )
                    }
                }
            }

            // Tab Navigation Menu inside LCD
            LCDTabNavigation(
                selectedTab = selectedScreenTab,
                onTabSelected = { selectedScreenTab = it },
                darkColor = lcdDark
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Body Area based on Tab Selection
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .border(2.dp, lcdDark)
                    .background(lcdBg)
                    .padding(6.dp)
            ) {
                when (selectedScreenTab) {
                    0 -> GroceryTabContent(
                        groceryList = groceryList,
                        monthKey = currentMonthKey,
                        dateKey = currentDateKey,
                        onAddGrocery = { name, price -> viewModel.addGroceryItem(name, price) },
                        onDeleteGrocery = { id -> viewModel.deleteGroceryItem(id) },
                        onChangeMonth = { offset -> viewModel.changeMonth(offset) },
                        onDateSelected = { newDate -> viewModel.selectedDateKey.value = newDate },
                        themeBg = lcdBg,
                        themeDark = lcdDark
                    )
                    1 -> DailyTodoTabContent(
                        taskList = taskListForDate,
                        dateKey = currentDateKey,
                        onAddTask = { text -> viewModel.addTodoTask(text) },
                        onToggleTask = { id, done -> viewModel.toggleTaskCompletion(id, done) },
                        onDeleteTask = { id -> viewModel.deleteTask(id) },
                        onChangeDay = { offset -> viewModel.changeDate(offset) },
                        themeBg = lcdBg,
                        themeDark = lcdDark
                    )
                    2 -> ReportsTabContent(
                        monthlyGroceries = groceryList,
                        yearlyGroceries = yearlyGroceryList,
                        monthlyTasks = taskListForMonth,
                        monthKey = currentMonthKey,
                        yearKey = currentYearKey,
                        onChangeYear = { viewModel.changeYear(it) },
                        themeBg = lcdBg,
                        themeDark = lcdDark
                    )
                    3 -> SettingsTabContent(
                        backlightColor = backlight,
                        onBacklightToggle = { viewModel.setBacklightColor(it) },
                        isSoundOn = isSoundOn,
                        onSoundToggle = { viewModel.toggleMuted() },
                        soundStyle = soundStyle,
                        onSoundStyleSelect = { viewModel.setSoundStyle(it) },
                        isDriveConnected = isDriveConnected,
                        isDriveSyncing = isDriveSyncing,
                        backupJson = driveBackupJson,
                        fontStylePreset = fontStyleSelect,
                        onFontStyleSelect = { viewModel.setFontStylePreset(it) },
                        appPassword = storedPassword,
                        onSetSecurePassword = { viewModel.setSecurePassword(it) },
                        onWipeAllData = { viewModel.clearAllData() },
                        themeBg = lcdBg,
                        themeDark = lcdDark,
                        viewModel = viewModel
                    )
                }
            }

            // Indicator footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "* RETRO GROCERY *",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = lcdDark
                )
                if (isDriveSyncing) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PixelSyncAnimation(darkColor = lcdDark)
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "SYNCING...",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = lcdDark
                        )
                    }
                } else if (isDriveConnected) {
                    Text(
                        text = "DRIVE: AUTO-SAVE",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = lcdDark
                    )
                } else {
                    Text(
                        text = "DRIVE: OFF",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 8.sp,
                        color = lcdDark
                    )
                }
            }
            }
        }
    }
}
}

@Composable
fun LCDHeader(
    currentDate: String,
    backlightLabel: String,
    isDriveConnected: Boolean,
    isDriveSyncing: Boolean,
    textColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, textColor)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "DATE: $currentDate",
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isDriveConnected) {
                PixelIcon(
                    design = PixelDesigns.DRIVE,
                    darkColor = textColor,
                    pixelSizeDp = 1.dp,
                    modifier = Modifier.padding(end = 4.dp)
                )
            }
            Text(
                text = "B-LIGHT: ${backlightLabel.uppercase()}",
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}

@Composable
fun LCDTabNavigation(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    darkColor: Color
) {
    val tabs = listOf(
        Pair("GROCERY", PixelDesigns.CART),
        Pair("DAILY TODO", PixelDesigns.NOTE),
        Pair("REPORTS", PixelDesigns.CHART),
        Pair("SETTINGS", PixelDesigns.GEAR)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, darkColor),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        tabs.forEachIndexed { index, tab ->
            val isActive = selectedTab == index
            val tabBg = if (isActive) darkColor else Color.Transparent
            val tabTextCol = if (isActive) Color.White else darkColor

            Row(
                modifier = Modifier
                    .weight(1f)
                    .background(tabBg)
                    .clickable {
                        RetroSound.playClick()
                        onTabSelected(index)
                    }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PixelIcon(
                    design = tab.second,
                    darkColor = if (isActive) Color.White else darkColor,
                    pixelSizeDp = 1.dp
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = tab.first,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = tabTextCol,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// --- SCREEN 1: GROCERY TAB ---
@Composable
fun GroceryTabContent(
    groceryList: List<GroceryItem>,
    monthKey: String,
    dateKey: String,
    onAddGrocery: (String, Double) -> Unit,
    onDeleteGrocery: (Int) -> Unit,
    onChangeMonth: (Int) -> Unit,
    onDateSelected: (String) -> Unit,
    themeBg: Color,
    themeDark: Color
) {
    var nameText by remember { mutableStateOf(androidx.compose.ui.text.input.TextFieldValue("")) }
    var priceText by remember { mutableStateOf(androidx.compose.ui.text.input.TextFieldValue("")) }
    val focusManager = LocalFocusManager.current

    val todayStr = remember {
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Calendar.getInstance().time)
    }

    var showWarning by remember { mutableStateOf(false) }
    var pendingName by remember { mutableStateOf("") }
    var pendingPrice by remember { mutableStateOf(0.0) }

    val calendar = remember(dateKey) {
        val cal = Calendar.getInstance()
        try {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            val parsed = sdf.parse(dateKey)
            if (parsed != null) cal.time = parsed
        } catch (e: Exception) {}
        cal
    }
    val selectedDay = calendar.get(Calendar.DAY_OF_MONTH)
    val maxDaysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

    val changeDay = { offset: Int ->
        val currentDay = calendar.get(Calendar.DAY_OF_MONTH)
        var targetDay = currentDay + offset
        if (targetDay < 1) targetDay = maxDaysInMonth
        if (targetDay > maxDaysInMonth) targetDay = 1

        val cal = Calendar.getInstance()
        try {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            val parsed = sdf.parse(dateKey)
            if (parsed != null) {
                cal.time = parsed
                cal.set(Calendar.DAY_OF_MONTH, targetDay)
                onDateSelected(sdf.format(cal.time))
            }
        } catch (e: Exception) {}
    }

    val runningTotal = remember(groceryList) {
        groceryList.sumOf { it.price }
    }

    val groupedItems = remember(groceryList) {
        groceryList.groupBy { it.date }.toSortedMap()
    }

    var collapsedDays by remember { mutableStateOf(setOf<String>()) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, themeDark)
                .background(themeDark.copy(alpha = 0.08f))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "<- CHG",
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                color = themeDark,
                modifier = Modifier
                    .clickable {
                        RetroSound.playClick()
                        onChangeMonth(-1)
                    }
                    .padding(2.dp)
            )
            Text(
                text = "MONTH: $monthKey",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = themeDark
            )
            Text(
                text = "CHG ->",
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                color = themeDark,
                modifier = Modifier
                    .clickable {
                        RetroSound.playClick()
                        onChangeMonth(1)
                    }
                    .padding(2.dp)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, themeDark)
                .background(themeDark.copy(alpha = 0.04f))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "<- PREV DAY",
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                color = themeDark,
                modifier = Modifier
                    .clickable {
                        RetroSound.playClick()
                        changeDay(-1)
                    }
                    .padding(2.dp)
            )
            Text(
                text = "ACTIVE DAY: $selectedDay",
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = themeDark
            )
            Text(
                text = "NEXT DAY ->",
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                color = themeDark,
                modifier = Modifier
                    .clickable {
                        RetroSound.playClick()
                        changeDay(1)
                    }
                    .padding(2.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, themeDark)
                .background(themeBg)
                .padding(6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "MONTH TOTALS:",
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = themeDark
            )
            Text(
                text = "$${String.format("%.2f", runningTotal)}",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = themeDark,
                modifier = Modifier
                    .border(1.dp, themeDark)
                    .background(themeDark.copy(alpha = 0.12f))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, themeDark)
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1.5f)) {
                Text(
                    text = "ITEM NAME",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 7.sp,
                    color = themeDark,
                    fontWeight = FontWeight.Bold
                )
                BasicTextField(
                    value = nameText,
                    onValueChange = { nameText = it },
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = themeDark,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.15f))
                        .border(1.dp, themeDark.copy(alpha = 0.5f))
                        .padding(2.dp)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PRICE ($)",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 7.sp,
                    color = themeDark,
                    fontWeight = FontWeight.Bold
                )
                BasicTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = themeDark,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.15f))
                        .border(1.dp, themeDark.copy(alpha = 0.5f))
                        .padding(2.dp)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            RetroIconButton(
                design = PixelDesigns.PLUS,
                backlightColor = themeBg,
                darkColor = themeDark,
                modifier = Modifier.size(28.dp),
                onClick = {
                    val name = nameText.text.trim()
                    val pr = priceText.text.toDoubleOrNull() ?: 0.0
                    if (name.isNotEmpty() && pr > 0.0) {
                        if (dateKey != todayStr) {
                            pendingName = name
                            pendingPrice = pr
                            showWarning = true
                        } else {
                            onAddGrocery(name, pr)
                            nameText = androidx.compose.ui.text.input.TextFieldValue("")
                            priceText = androidx.compose.ui.text.input.TextFieldValue("")
                            focusManager.clearFocus()
                            RetroSound.playSuccess()
                        }
                    }
                }
            )
        }

        if (showWarning) {
            Spacer(modifier = Modifier.height(4.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, themeDark)
                    .background(themeDark.copy(alpha = 0.1f))
                    .padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "!!! WARNING !!!",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = themeDark
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "GROCERY SHEETS ARE FILLED DAILY.\nYOU LOGGED FOR AN ALTERNATE DATE.",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeDark,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RetroTactileButton(
                        text = "CANCEL",
                        backlightColor = themeBg,
                        darkColor = themeDark,
                        onClick = {
                            showWarning = false
                        }
                    )
                    RetroTactileButton(
                        text = "FORCE ENTRY",
                        backlightColor = themeBg,
                        darkColor = themeDark,
                        onClick = {
                            if (pendingName.isNotEmpty() && pendingPrice > 0.0) {
                                onAddGrocery(pendingName, pendingPrice)
                                nameText = androidx.compose.ui.text.input.TextFieldValue("")
                                priceText = androidx.compose.ui.text.input.TextFieldValue("")
                                focusManager.clearFocus()
                                RetroSound.playSuccess()
                            }
                            showWarning = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (groceryList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    PixelIcon(design = PixelDesigns.CART, darkColor = themeDark, pixelSizeDp = 4.dp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "EMPTY GROCERY SHEET",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        color = themeDark.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ADD YOUR FIRST ITEM ABOVE",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 7.sp,
                        color = themeDark.copy(alpha = 0.5f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                groupedItems.forEach { (date, itemsForDay) ->
                    val isCollapsed = collapsedDays.contains(date)
                    val dayTotal = itemsForDay.sumOf { it.price }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, themeDark)
                                .background(themeDark.copy(alpha = 0.12f))
                                .clickable {
                                    RetroSound.playClick()
                                    collapsedDays = if (isCollapsed) {
                                        collapsedDays - date
                                    } else {
                                        collapsedDays + date
                                    }
                                }
                                .padding(6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isCollapsed) "[+] " else "[-] ",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = themeDark
                                )
                                Text(
                                    text = date,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = themeDark
                                )
                            }
                            Text(
                                text = "SUM: $${String.format("%.2f", dayTotal)}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = themeDark
                            )
                        }
                    }

                    if (!isCollapsed) {
                        items(itemsForDay) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                    .border(1.dp, themeDark.copy(alpha = 0.4f))
                                    .background(themeDark.copy(alpha = 0.02f))
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.itemName.uppercase(),
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = themeDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "$${String.format("%.2f", item.price)}",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = themeDark,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clickable {
                                                RetroSound.playClick()
                                                onDeleteGrocery(item.id)
                                            }
                                            .border(1.dp, themeDark)
                                            .background(themeBg)
                                            .padding(3.dp)
                                    ) {
                                        PixelIcon(
                                            design = PixelDesigns.GARBAGE,
                                            darkColor = themeDark,
                                            pixelSizeDp = 1.dp
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                    .background(themeDark.copy(alpha = 0.04f))
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Text(
                                    text = "- DAY SUM: $${String.format("%.2f", dayTotal)} -",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = themeDark
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }
            }
        }
    }
}

// --- SCREEN 2: DAILY TODO TAB ---
@Composable
fun DailyTodoTabContent(
    taskList: List<TodoTask>,
    dateKey: String,
    onAddTask: (String) -> Unit,
    onToggleTask: (Int, Boolean) -> Unit,
    onDeleteTask: (Int) -> Unit,
    onChangeDay: (Int) -> Unit,
    themeBg: Color,
    themeDark: Color
) {
    var taskText by remember { mutableStateOf(TextFieldValue("")) }
    val focusManager = LocalFocusManager.current

    val todayStr = remember {
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Calendar.getInstance().time)
    }
    val tomorrowStr = remember {
        val cal = java.util.Calendar.getInstance()
        cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(cal.time)
    }

    var showWarning by remember { mutableStateOf(false) }
    var pendingTaskText by remember { mutableStateOf("") }

    val completedCount = remember(taskList) { taskList.count { it.isCompleted } }
    val totalCount = taskList.size

    Column(modifier = Modifier.fillMaxSize()) {
        // Date navigation header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, themeDark)
                .background(themeDark.copy(alpha = 0.08f))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "<- PREV",
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                color = themeDark,
                modifier = Modifier
                    .clickable {
                        RetroSound.playClick()
                        onChangeDay(-1)
                    }
                    .padding(2.dp)
            )
            Text(
                text = dateKey,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = themeDark
            )
            Text(
                text = "NEXT ->",
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                color = themeDark,
                modifier = Modifier
                    .clickable {
                        RetroSound.playClick()
                        onChangeDay(1)
                    }
                    .padding(2.dp)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Daily Checklist summary stats
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, themeDark)
                .background(themeDark.copy(alpha = 0.04f))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "DAILY CHECKLISTS:",
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = themeDark
            )
            Text(
                text = "$completedCount/$totalCount DONE",
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold,
                color = themeDark
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Input item
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, themeDark)
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = taskText,
                onValueChange = { taskText = it },
                textStyle = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = themeDark,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier
                    .weight(1f)
                    .background(Color.White.copy(alpha = 0.15f))
                    .border(1.dp, themeDark.copy(alpha = 0.5f))
                    .padding(4.dp)
            )

            Spacer(modifier = Modifier.width(4.dp))

            RetroIconButton(
                design = PixelDesigns.PLUS,
                backlightColor = themeBg,
                darkColor = themeDark,
                modifier = Modifier.size(28.dp),
                onClick = {
                    val txt = taskText.text.trim()
                    if (txt.isNotEmpty()) {
                        if (dateKey != todayStr && dateKey != tomorrowStr) {
                            pendingTaskText = txt
                            showWarning = true
                        } else {
                            onAddTask(txt)
                            taskText = TextFieldValue("")
                            focusManager.clearFocus()
                            RetroSound.playSuccess()
                        }
                    }
                }
            )
        }

        if (showWarning) {
            Spacer(modifier = Modifier.height(4.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, themeDark)
                    .background(themeDark.copy(alpha = 0.1f))
                    .padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "!!! WARNING !!!",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = themeDark
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "TASKS ARE NORMALLY PLANNED FOR TODAY OR TOMORROW.\nYOU ARE EDITING AN ALTERNATE DATE.",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeDark,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RetroTactileButton(
                        text = "CANCEL",
                        backlightColor = themeBg,
                        darkColor = themeDark,
                        onClick = {
                            showWarning = false
                        }
                    )
                    RetroTactileButton(
                        text = "FORCE ENTRY",
                        backlightColor = themeBg,
                        darkColor = themeDark,
                        onClick = {
                            if (pendingTaskText.isNotEmpty()) {
                                onAddTask(pendingTaskText)
                                taskText = TextFieldValue("")
                                focusManager.clearFocus()
                                RetroSound.playSuccess()
                            }
                            showWarning = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Todo items list
        if (taskList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    PixelIcon(design = PixelDesigns.NOTE, darkColor = themeDark, pixelSizeDp = 4.dp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "NO CHECKS PLANNED TODAY",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        color = themeDark.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ADD A TODO TO START",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 7.sp,
                        color = themeDark.copy(alpha = 0.5f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(taskList) { task ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, themeDark)
                            .background(themeDark.copy(alpha = 0.04f))
                            .padding(6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    onToggleTask(task.id, !task.isCompleted)
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Checked status icon
                            PixelIcon(
                                design = if (task.isCompleted) PixelDesigns.CHECKED else PixelDesigns.UNCHECKED,
                                darkColor = themeDark,
                                pixelSizeDp = 2.dp,
                                modifier = Modifier.padding(end = 6.dp)
                            )
                            Text(
                                text = task.taskText.uppercase(),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (task.isCompleted) themeDark.copy(alpha = 0.5f) else themeDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Delete
                        Box(
                            modifier = Modifier
                                .clickable {
                                    RetroSound.playClick()
                                    onDeleteTask(task.id)
                                }
                                .border(1.dp, themeDark)
                                .background(themeBg)
                                .padding(3.dp)
                        ) {
                            PixelIcon(
                                design = PixelDesigns.GARBAGE,
                                darkColor = themeDark,
                                pixelSizeDp = 1.dp
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- SCREEN 3: REPORTS TAB ---
@Composable
fun ReportsTabContent(
    monthlyGroceries: List<GroceryItem>,
    yearlyGroceries: List<GroceryItem>,
    monthlyTasks: List<TodoTask>,
    monthKey: String,
    yearKey: String,
    onChangeYear: (Int) -> Unit,
    themeBg: Color,
    themeDark: Color
) {
    val monthTotal = remember(monthlyGroceries) { monthlyGroceries.sumOf { it.price } }
    val yearTotal = remember(yearlyGroceries) { yearlyGroceries.sumOf { it.price } }

    val groupedByMonth = remember(yearlyGroceries) {
        yearlyGroceries.groupBy { it.monthKey }.toSortedMap()
    }
    var expandedMonths by remember { mutableStateOf(setOf<String>()) }

    val completedTasks = remember(monthlyTasks) { monthlyTasks.count { it.isCompleted } }
    val totalTasks = monthlyTasks.size
    val completionRatePercentage = remember(monthlyTasks) {
        if (totalTasks > 0) (completedTasks * 100) / totalTasks else 0
    }

    // Cost bar chart grouping calculations
    val monthlySumsByDate = remember(monthlyGroceries) {
        val grouped = monthlyGroceries.groupBy { it.date }
        // Take up to last 4 distinct dates that had entries to draw 8-bit bars
        grouped.entries.map { entry ->
            val dayPart = entry.key.split("-").lastOrNull() ?: ""
            val totalCost = entry.value.sumOf { it.price }
            Pair(dayPart, totalCost)
        }.take(4)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            // Header stats
            Text(
                text = "--- PERIOD REPORTS ---",
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = themeDark,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 2.dp)
            )
        }

        item {
            // Monthly and Yearly expenses grid card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, themeDark)
                    .background(themeDark.copy(alpha = 0.04f))
                    .padding(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "MONTH ($monthKey):",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeDark
                    )
                    Text(
                        text = "$${String.format("%.2f", monthTotal)}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = themeDark
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Year navigation controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "YEAR ($yearKey):",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeDark
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Row(modifier = Modifier.border(1.dp, themeDark)) {
                            Text(
                                text = " - ",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.sp,
                                color = themeDark,
                                modifier = Modifier
                                    .clickable {
                                        RetroSound.playClick()
                                        onChangeYear(-1)
                                    }
                                    .background(themeDark.copy(alpha = 0.1f))
                                    .padding(horizontal = 3.dp)
                            )
                            Box(modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(themeDark))
                            Text(
                                text = " + ",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.sp,
                                color = themeDark,
                                modifier = Modifier
                                    .clickable {
                                        RetroSound.playClick()
                                        onChangeYear(1)
                                    }
                                    .background(themeDark.copy(alpha = 0.1f))
                                    .padding(horizontal = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = "$${String.format("%.2f", yearTotal)}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = themeDark
                    )
                }
            }
        }

        item {
            // Task list completion rates
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, themeDark)
                    .background(themeDark.copy(alpha = 0.04f))
                    .padding(6.dp)
            ) {
                Text(
                    text = "MONTH COMPLETION RATE:",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$completedTasks / $totalTasks TASKS DONE",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 8.sp,
                        color = themeDark
                    )
                    Text(
                        text = "$completionRatePercentage%",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = themeDark
                    )
                }

                // Retro pixel bar visual loader representing completion rate
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .border(1.dp, themeDark)
                        .background(themeBg)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((completionRatePercentage.toFloat() / 100f).coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .background(themeDark)
                    )
                }
            }
        }

        item {
            // Cost bar chart
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, themeDark)
                    .background(themeDark.copy(alpha = 0.04f))
                    .padding(6.dp)
            ) {
                Text(
                    text = "GROCERY TREND (DAYS):",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeDark
                )
                Spacer(modifier = Modifier.height(6.dp))

                if (monthlySumsByDate.isEmpty()) {
                    Text(
                        text = "ADD DATA IN GROCERY SHEET\nTO GENERATE CHART",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 7.sp,
                        color = themeDark.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(65.dp)
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        val maxSpending = monthlySumsByDate.maxOf { item -> item.second }.toFloat().coerceAtLeast(1f)

                        monthlySumsByDate.forEach { data ->
                            val dayStr = data.first
                            val priceVal = data.second
                            val heightRatio = (priceVal.toFloat() / maxSpending).coerceIn(0.1f, 1.0f)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "$${priceVal.toInt()}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 7.sp,
                                    color = themeDark,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                // Simple solid block column bar
                                Box(
                                    modifier = Modifier
                                        .width(18.dp)
                                        .fillMaxHeight(heightRatio)
                                        .background(themeDark)
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = "D:$dayStr",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 7.sp,
                                    color = themeDark
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "--- YEARLY MONTHS SUMMARY ---",
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = themeDark,
                modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
            )
        }

        if (groupedByMonth.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, themeDark)
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "NO DATA IN THIS YEAR",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 8.sp,
                        color = themeDark.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            groupedByMonth.forEach { (month, itemsInMonth) ->
                val isMonthExpanded = expandedMonths.contains(month)
                val monthTotalCost = itemsInMonth.sumOf { it.price }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, themeDark)
                            .background(themeDark.copy(alpha = 0.12f))
                            .clickable {
                                RetroSound.playClick()
                                expandedMonths = if (isMonthExpanded) {
                                    expandedMonths - month
                                } else {
                                    expandedMonths + month
                                }
                            }
                            .padding(5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isMonthExpanded) "[-] " else "[+] ",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeDark
                            )
                            Text(
                                text = "MONTH: $month",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeDark
                            )
                        }
                        Text(
                            text = "TOTAL: $${String.format("%.2f", monthTotalCost)}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = themeDark
                        )
                    }
                }

                if (isMonthExpanded) {
                    items(itemsInMonth) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                .border(1.dp, themeDark.copy(alpha = 0.3f))
                                .background(themeDark.copy(alpha = 0.02f))
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = item.itemName.uppercase(),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = themeDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.date,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 7.sp,
                                    color = themeDark.copy(alpha = 0.6f)
                                )
                            }
                            Text(
                                text = "$${String.format("%.2f", item.price)}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeDark
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- SCREEN 4: RETRO SETTINGS TAB ---
@Composable
fun SettingsTabContent(
    backlightColor: String,
    onBacklightToggle: (String) -> Unit,
    isSoundOn: Boolean,
    onSoundToggle: () -> Unit,
    soundStyle: String,
    onSoundStyleSelect: (String) -> Unit,
    isDriveConnected: Boolean,
    isDriveSyncing: Boolean,
    backupJson: String,
    fontStylePreset: Int,
    onFontStyleSelect: (Int) -> Unit,
    appPassword: String,
    onSetSecurePassword: (String) -> Unit,
    onWipeAllData: () -> Unit,
    themeBg: Color,
    themeDark: Color,
    viewModel: com.example.viewmodel.MainViewModel
) {
    // SECURITY Local States
    var oldPasswordInput by remember { mutableStateOf("") }
    var newPasswordInput by remember { mutableStateOf("") }
    var confirmNewPasswordInput by remember { mutableStateOf("") }
    var securityPanelMessage by remember { mutableStateOf("") }

    // DEACTIVATION Local States - Centered overlay popup
    var showDeactivateConfirm by remember { mutableStateOf(false) }
    var deactivatePasswordInput by remember { mutableStateOf("") }
    var deactivatePanelMessage by remember { mutableStateOf("") }

    // CLOUD UNLOCK Local States - Centered overlay popup
    var showCloudUnlockPopup by remember { mutableStateOf(false) }
    var cloudPasswordToMatch by remember { mutableStateOf("") }
    var cloudPasswordInput by remember { mutableStateOf("") }
    var cloudPopupMessage by remember { mutableStateOf("") }

    // DRIVE SYNC warning
    var driveErrorMessage by remember { mutableStateOf("") }

    // NEW SETUP PASSWORD WORKFLOW Local States
    var showSetUpPasswordPopup by remember { mutableStateOf(false) }
    var setupPasswordInput by remember { mutableStateOf("") }
    var setupConfirmPasswordInput by remember { mutableStateOf("") }
    var setupPopupMessage by remember { mutableStateOf("") }

    // CLOUD RESTORE SUCCESS ALERT Local States
    var showRestoreSuccessDialog by remember { mutableStateOf(false) }
    var restoreSuccessMessage by remember { mutableStateOf("") }

    // DATA WIPE Local States
    var showWipeConfirmPanel by remember { mutableStateOf(false) }
    var deletePasswordInput by remember { mutableStateOf("") }
    var deleteConfirmPasswordInput by remember { mutableStateOf("") }
    var deletePanelMessage by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        // --- RETRO FONT PROFILE CONFIG ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, themeDark)
                    .padding(6.dp)
            ) {
                Text(
                    text = "--- RETRO FONT PROFILES ---",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeDark,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    val fontPresets = listOf("CLASSIC", "PIXELIFY", "DOTO", "TINY5", "BITCOUNT")
                    fontPresets.forEachIndexed { index, name ->
                        val isSel = (fontStylePreset == index)
                        Text(
                            text = if (isSel) "[$name]" else name,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 8.sp,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                            color = themeDark,
                            modifier = Modifier
                                .clickable {
                                    onFontStyleSelect(index)
                                }
                                .padding(2.dp)
                        )
                    }
                }
            }
        }

        // --- BACKLIGHT CONFIG ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, themeDark)
                    .padding(6.dp)
            ) {
                Text(
                    text = "--- RETRO COLOR BACKLIGHT ---",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeDark,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    listOf("green", "orange", "blue", "red").forEach { color ->
                        val isSel = (backlightColor == color)
                        Text(
                            text = if (isSel) "[${color.uppercase()}]" else color.uppercase(),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 8.sp,
                            fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.Normal,
                            color = themeDark,
                            modifier = Modifier
                                .clickable {
                                    RetroSound.playClick()
                                    onBacklightToggle(color)
                                }
                                .padding(2.dp)
                        )
                    }
                }
            }
        }

        // --- SOUND ENGINE CONFIG ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, themeDark)
                    .padding(6.dp)
            ) {
                Text(
                    text = "--- RETRO SOUNDS (8-BIT) ---",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeDark,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MUTE AUDIO:",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 8.sp,
                        color = themeDark
                    )
                    Text(
                        text = if (isSoundOn) "[ ENABLED ]" else "[ SOUND MUTED ]",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeDark,
                        modifier = Modifier.clickable {
                            onSoundToggle()
                        }
                    )
                }

                Text(
                    text = "SELECT SOUND PROFILE:",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 7.sp,
                    color = themeDark,
                    modifier = Modifier.padding(bottom = 2.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("classic", "laser", "chime", "blip").forEach { style ->
                        val isSel = (soundStyle == style)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, themeDark)
                                .background(if (isSel) themeDark.copy(alpha = 0.15f) else Color.Transparent)
                                .clickable {
                                    onSoundStyleSelect(style)
                                }
                                .padding(vertical = 4.dp, horizontal = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = style.uppercase(),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 7.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                color = themeDark
                            )
                        }
                    }
                }
            }
        }

        // --- DRIVE AUTOSAVE CONFIG ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, themeDark)
                    .padding(6.dp)
            ) {
                Text(
                    text = "--- GOOGLE DRIVE SYNC ---",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeDark,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                if (!isDriveConnected) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "OFFLINE AUTOSAVE MODE",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        RetroTactileButton(
                            text = "CONNECT GOOGLE DRIVE",
                            backlightColor = themeBg,
                            darkColor = themeDark,
                            onClick = {
                                driveErrorMessage = ""
                                viewModel.tryConnectGoogleDrive(
                                    onSuccess = {
                                        driveErrorMessage = ""
                                    },
                                    onPasswordRequired = { actualCloudPassword ->
                                        cloudPasswordToMatch = actualCloudPassword
                                        cloudPasswordInput = ""
                                        cloudPopupMessage = ""
                                        showCloudUnlockPopup = true
                                        driveErrorMessage = ""
                                    },
                                    onNoLocalPassword = {
                                        setupPasswordInput = ""
                                        setupConfirmPasswordInput = ""
                                        setupPopupMessage = ""
                                        showSetUpPasswordPopup = true
                                        driveErrorMessage = ""
                                    },
                                    onError = { errorText ->
                                        driveErrorMessage = errorText
                                    }
                                )
                            }
                        )
                        if (driveErrorMessage.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = driveErrorMessage,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 7.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeDark,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isDriveSyncing) "SYNCING..." else "SECURELY ATTACHED",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 8.sp,
                            color = themeDark
                        )
                        RetroTactileButton(
                            text = "DISCONNECT",
                            backlightColor = themeBg,
                            darkColor = themeDark,
                            onClick = { viewModel.disconnectGoogleDrive() }
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "SYNCED JSON COUCH SNAPSHOT:",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 7.sp,
                        color = themeDark,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .border(1.dp, themeDark)
                            .background(Color.White.copy(alpha = 0.15f))
                            .padding(2.dp)
                    ) {
                        if (backupJson.isBlank()) {
                            Text(
                                text = "Live updates pending... Edit tasks or groceries to trigger rest payloads.",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 7.sp,
                                color = themeDark.copy(alpha = 0.7f)
                            )
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                item {
                                    Text(
                                        text = backupJson,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 7.sp,
                                        color = themeDark
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- SECURITY SETUP PANEL ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, themeDark)
                    .padding(6.dp)
            ) {
                Text(
                    text = "--- PASSWORD LOCK CONFIG ---",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeDark,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Text(
                    text = if (appPassword.isNotEmpty()) "STATUS: PROTECTED (ACTIVE)" else "STATUS: UNPROTECTED",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeDark,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (appPassword.isEmpty()) {
                        Text(
                            text = "No passcode configured. Set one to lock the wipe system.",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 7.sp,
                            color = themeDark.copy(alpha = 0.8f),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        Text(
                            text = "NEW PASSCODE (NUMBERS):",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 7.sp,
                            color = themeDark
                        )
                        BasicTextField(
                            value = newPasswordInput,
                            onValueChange = { newPasswordInput = it },
                            textStyle = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = themeDark,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .background(Color.White.copy(alpha = 0.15f))
                                .border(1.dp, themeDark.copy(alpha = 0.5f))
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                        )

                        Text(
                            text = "CONFIRM NEW PASSCODE:",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 7.sp,
                            color = themeDark
                        )
                        BasicTextField(
                            value = confirmNewPasswordInput,
                            onValueChange = { confirmNewPasswordInput = it },
                            textStyle = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = themeDark,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .background(Color.White.copy(alpha = 0.15f))
                                .border(1.dp, themeDark.copy(alpha = 0.5f))
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                        )

                        if (securityPanelMessage.isNotEmpty()) {
                            Text(
                                text = securityPanelMessage,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 7.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeDark,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        RetroTactileButton(
                            text = "SAVE PIN",
                            backlightColor = themeBg,
                            darkColor = themeDark,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                if (newPasswordInput.isEmpty() || confirmNewPasswordInput.isEmpty()) {
                                    securityPanelMessage = "ERROR: VALUES CANNOT BE EMPTY"
                                } else if (newPasswordInput != confirmNewPasswordInput) {
                                    securityPanelMessage = "ERROR: PASSCODE MISMATCH"
                                } else {
                                    onSetSecurePassword(newPasswordInput)
                                    securityPanelMessage = "SUCCESS: PIN CONFIG ENABLED"
                                    newPasswordInput = ""
                                    confirmNewPasswordInput = ""
                                    oldPasswordInput = ""
                                }
                            }
                        )
                    } else {
                        // PASSWORD IS CHANGED WITH OLD CODE CHECK
                        Text(
                            text = "OLD PASSCODE:",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 7.sp,
                            color = themeDark
                        )
                        BasicTextField(
                            value = oldPasswordInput,
                            onValueChange = { oldPasswordInput = it },
                            textStyle = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = themeDark,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .background(Color.White.copy(alpha = 0.15f))
                                .border(1.dp, themeDark.copy(alpha = 0.5f))
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                        )

                        Text(
                            text = "NEW PASSCODE (NUMBERS):",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 7.sp,
                            color = themeDark
                        )
                        BasicTextField(
                            value = newPasswordInput,
                            onValueChange = { newPasswordInput = it },
                            textStyle = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = themeDark,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .background(Color.White.copy(alpha = 0.15f))
                                .border(1.dp, themeDark.copy(alpha = 0.5f))
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                        )

                        Text(
                            text = "CONFIRM NEW PASSCODE:",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 7.sp,
                            color = themeDark
                        )
                        BasicTextField(
                            value = confirmNewPasswordInput,
                            onValueChange = { confirmNewPasswordInput = it },
                            textStyle = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = themeDark,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .background(Color.White.copy(alpha = 0.15f))
                                .border(1.dp, themeDark.copy(alpha = 0.5f))
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                        )

                        val hasPriorBackup = remember(isDriveConnected) { viewModel.hasPreviousCloudBackup() }
                        if (!isDriveConnected && hasPriorBackup) {
                            Text(
                                text = "WARNING: UNSYNCED CLOUD BACKUP DETECTED. WE ADVISE RECONNECTING SYNC FIRST WITH YOUR OLD PIN, AS CHANGING YOUR LOCAL PIN NOW WILL PREVENT COMPATIBLE RESTORES LATER AND TRIGGER PIN-MISMATCH PROTECTION.",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 7.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Red,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        if (securityPanelMessage.isNotEmpty()) {
                            Text(
                                text = securityPanelMessage,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 7.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeDark,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            RetroTactileButton(
                                text = "CHANGE PIN",
                                backlightColor = themeBg,
                                darkColor = themeDark,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (oldPasswordInput != appPassword) {
                                        securityPanelMessage = "ERROR: INCORRECT OLD PIN"
                                    } else if (newPasswordInput.isEmpty() || confirmNewPasswordInput.isEmpty()) {
                                        securityPanelMessage = "ERROR: VALUE CANNOT BE EMPTY"
                                    } else if (newPasswordInput != confirmNewPasswordInput) {
                                        securityPanelMessage = "ERROR: PASSCODE MISMATCH"
                                    } else {
                                        onSetSecurePassword(newPasswordInput)
                                        securityPanelMessage = if (isDriveConnected) "SUCCESS: PIN UPDATED LOCALLY & IN CLOUD" else "SUCCESS: LOCAL PIN UPDATED"
                                        oldPasswordInput = ""
                                        newPasswordInput = ""
                                        confirmNewPasswordInput = ""
                                    }
                                }
                            )

                            RetroTactileButton(
                                text = "DEACTIVATE",
                                backlightColor = themeBg,
                                darkColor = themeDark,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    deactivatePasswordInput = ""
                                    deactivatePanelMessage = ""
                                    showDeactivateConfirm = true
                                    securityPanelMessage = ""
                                }
                            )
                        }
                    }
                }
            }
        }

        // --- DANGER ZONE / DATA WIPE ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, themeDark)
                    .padding(6.dp)
            ) {
                Text(
                    text = "--- DATA ADMINISTRATION ---",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeDark,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                if (appPassword.isEmpty()) {
                    Text(
                        text = "WARNING: THE WIPE UTILITY IS SECURELY LOCKED. YOU MUST CONFIGURE A PRIVACY PIN IN THE CONFIG PANEL ABOVE BEFORE YOU CAN CLEAR DEVICE DATA.",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeDark,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                } else if (!showWipeConfirmPanel) {
                    RetroTactileButton(
                        text = "CLEAR ALL DATA",
                        backlightColor = themeBg,
                        darkColor = themeDark,
                        onClick = {
                            RetroSound.playClick()
                            showWipeConfirmPanel = true
                            deletePasswordInput = ""
                            deleteConfirmPasswordInput = ""
                            deletePanelMessage = ""
                        }
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "CRITICAL WARNING: THIS WILL PERMANENTLY ERASE ALL STACK DATA AND CANNOT BE UNDONE.",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeDark
                        )

                        Text(
                            text = "ENTER PASSWORD:",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 7.sp,
                            color = themeDark
                        )
                        BasicTextField(
                            value = deletePasswordInput,
                            onValueChange = { deletePasswordInput = it },
                            textStyle = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = themeDark,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .background(Color.White.copy(alpha = 0.15f))
                                .border(1.dp, themeDark.copy(alpha = 0.5f))
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                        )

                        Text(
                            text = "CONFIRM PASSWORD:",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 7.sp,
                            color = themeDark
                        )
                        BasicTextField(
                            value = deleteConfirmPasswordInput,
                            onValueChange = { deleteConfirmPasswordInput = it },
                            textStyle = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = themeDark,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .background(Color.White.copy(alpha = 0.15f))
                                .border(1.dp, themeDark.copy(alpha = 0.5f))
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                        )

                        if (deletePanelMessage.isNotEmpty()) {
                            Text(
                                text = deletePanelMessage,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 7.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeDark
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            RetroTactileButton(
                                text = "CONFIRM WIPE",
                                backlightColor = themeBg,
                                darkColor = themeDark,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (deletePasswordInput.isEmpty() || deleteConfirmPasswordInput.isEmpty()) {
                                        deletePanelMessage = "ERROR: FIELDS CANNOT BE EMPTY"
                                    } else if (deletePasswordInput != deleteConfirmPasswordInput) {
                                        deletePanelMessage = "ERROR: PASSCODE MISMATCH"
                                    } else if (appPassword.isNotEmpty() && deletePasswordInput != appPassword) {
                                        deletePanelMessage = "ERROR: INCORRECT DEVICE PIN"
                                    } else {
                                        onWipeAllData()
                                        deletePanelMessage = "SUCCESS: CHIPS ERASED"
                                        showWipeConfirmPanel = false
                                        deletePasswordInput = ""
                                        deleteConfirmPasswordInput = ""
                                    }
                                }
                            )

                            RetroTactileButton(
                                text = "CANCEL",
                                backlightColor = themeBg,
                                darkColor = themeDark,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    RetroSound.playClick()
                                    showWipeConfirmPanel = false
                                    deletePasswordInput = ""
                                    deleteConfirmPasswordInput = ""
                                    deletePanelMessage = ""
                                }
                            )
                        }
                    }
                }
            }
        }

        // --- CREDITS ENGINE & fb OUTSIDE LINK ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, themeDark)
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "--- CREDITS ENGINE ---",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeDark,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = "DEVELOPED BY SHAH MOAZZEM",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = themeDark,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
                RetroTactileButton(
                    text = "CONNECT ON FACEBOOK",
                    backlightColor = themeBg,
                    darkColor = themeDark,
                    onClick = {
                        RetroSound.playSuccess()
                        uriHandler.openUri("https://www.facebook.com/share/1HHNJfg6So/")
                    }
                )
            }
        }
    }

    // --- RETRO DIALOG POPUP: CLOUD RESTORE UNLOCK ---
    if (showCloudUnlockPopup) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f))
                .clickable { /* Block clicks on underlying elements */ },
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .width(280.dp)
                    .background(themeBg)
                    .border(2.dp, themeDark)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "--- RESTORE / SYNC OPTIONS ---",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeDark
                )
                Text(
                    text = "CLOUD VAULT DETECTED. CHOOSE OPTION TO MERGE CODES AND STACKS:",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 7.5.sp,
                    color = themeDark,
                    textAlign = TextAlign.Center
                )

                // --- OPTION A: DECRYPT FROM CLOUD ---
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, themeDark.copy(alpha = 0.5f))
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "OPTION A: RESTORE FROM CLOUD (INPUT OLD PIN)",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeDark
                    )
                    BasicTextField(
                        value = cloudPasswordInput,
                        onValueChange = { cloudPasswordInput = it },
                        textStyle = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = themeDark,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(30.dp)
                            .background(Color.White.copy(alpha = 0.15f))
                            .border(1.dp, themeDark.copy(alpha = 0.3f))
                            .padding(vertical = 4.dp)
                    )
                    RetroTactileButton(
                        text = "DECRYPT & MERGE",
                        backlightColor = themeBg,
                        darkColor = themeDark,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val ok = viewModel.confirmCloudRestore(cloudPasswordInput, cloudPasswordToMatch)
                            if (ok) {
                                showCloudUnlockPopup = false
                                cloudPasswordInput = ""
                                cloudPopupMessage = ""
                                restoreSuccessMessage = "SUCCESS: CLOUD SYSTEM RESTORE COMPLETE!\nOFFLINE LOCK PIN AND STORE STATS SUCCESSFULLY MATCHED."
                                showRestoreSuccessDialog = true
                            } else {
                                RetroSound.playClick()
                                cloudPopupMessage = "DECRYPT ERROR: INCORRECT PIN"
                            }
                        }
                    )
                }

                // --- OPTION B: FRESH NEW SAVE OVERWRITE ---
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, themeDark.copy(alpha = 0.5f))
                        .padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "OPTION B: FRESH CLOUD INCEPTION",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeDark
                    )
                    Text(
                        text = "WARNING: CURRENT CLOUD BACKUPS AND HISTORY ENCRYPTION WILL BE OVERWRITTEN AND REPLACED USING YOUR LOCAL PIN.",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 6.5.sp,
                        color = Color.Red,
                        textAlign = TextAlign.Center
                    )
                    RetroTactileButton(
                        text = "FRESH OVERWRITE",
                        backlightColor = themeBg,
                        darkColor = themeDark,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            viewModel.confirmFreshStartOverCloud()
                            showCloudUnlockPopup = false
                            cloudPasswordInput = ""
                            cloudPopupMessage = ""
                            restoreSuccessMessage = "SUCCESS: RE-PUBLISHED CLOUD MATRIX!\nPREVIOUS REMOTE STACKS CRUSHED AND LOCALS WRITTEN."
                            showRestoreSuccessDialog = true
                        }
                    )
                }

                if (cloudPopupMessage.isNotEmpty()) {
                    Text(
                        text = cloudPopupMessage,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeDark,
                        textAlign = TextAlign.Center
                    )
                }

                RetroTactileButton(
                    text = "ABORT CONNECTION",
                    backlightColor = themeBg,
                    darkColor = themeDark,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        RetroSound.playClick()
                        showCloudUnlockPopup = false
                        cloudPasswordInput = ""
                        cloudPopupMessage = ""
                    }
                )
            }
        }
    }

    // --- RETRO DIALOG POPUP: PASSWORD DEACTIVATION ---
    if (showDeactivateConfirm) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f))
                .clickable { /* Block clicks on underlying elements */ },
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .width(260.dp)
                    .background(themeBg)
                    .border(2.dp, themeDark)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "--- DEACTIVATE ---",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeDark
                )
                Text(
                    text = "ENTER SECURE PIN TO CONFIRM DEACTIVATION OF LOCK SYSTEM:",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    color = themeDark,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "WARNING: DECONFIGURING SYSTEM CODES WHILE DISCONNECTED PRESERVES PROTECTED CLOUD STORAGE COPIES. SYNCING AND CONNECTING AGAIN IN FUTURE WILL DEMAND GIVING PREVIOUS CLOUD PIN OR EXECUTING ERASE-&-FRESH-OVERWRITES TO PURGE HISTORIC BACKUPS.",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 7.sp,
                    color = Color.Red,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
                BasicTextField(
                    value = deactivatePasswordInput,
                    onValueChange = { deactivatePasswordInput = it },
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = themeDark,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .background(Color.White.copy(alpha = 0.15f))
                        .border(1.dp, themeDark.copy(alpha = 0.5f))
                        .padding(vertical = 8.dp)
                )
                if (deactivatePanelMessage.isNotEmpty()) {
                    Text(
                        text = deactivatePanelMessage,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeDark,
                        textAlign = TextAlign.Center
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RetroTactileButton(
                        text = "CONFIRM",
                        backlightColor = themeBg,
                        darkColor = themeDark,
                        modifier = Modifier.weight(1.3f),
                        onClick = {
                            if (deactivatePasswordInput != appPassword) {
                                RetroSound.playClick()
                                deactivatePanelMessage = "ERROR: PIN MISMATCH"
                            } else {
                                onSetSecurePassword("")
                                showDeactivateConfirm = false
                                deactivatePasswordInput = ""
                                deactivatePanelMessage = ""
                                securityPanelMessage = "SUCCESS: LOCK DEACTIVATED"
                            }
                        }
                    )
                    RetroTactileButton(
                        text = "CANCEL",
                        backlightColor = themeBg,
                        darkColor = themeDark,
                        modifier = Modifier.weight(0.7f),
                        onClick = {
                            RetroSound.playClick()
                            showDeactivateConfirm = false
                            deactivatePasswordInput = ""
                            deactivatePanelMessage = ""
                        }
                    )
                }
            }
        }
    }

    // --- RETRO DIALOG POPUP: SETUP NEW PIN BEFORE CONNECT ---
    if (showSetUpPasswordPopup) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f))
                .clickable { /* Block clicks on underlying elements */ },
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .width(260.dp)
                    .background(themeBg)
                    .border(2.dp, themeDark)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "--- SETUP SECURE PIN ---",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeDark
                )
                Text(
                    text = "CONNECTION REQUIRES CODES FOR SYSTEM CRYPTOGRAPHY. ENTER SECURE APP PIN TO INITIATE SYNC:",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    color = themeDark,
                    textAlign = TextAlign.Center
                )
                
                Text(
                    text = "ENTER 4-DIGIT PIN:",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 7.sp,
                    color = themeDark,
                    modifier = Modifier.align(Alignment.Start)
                )
                BasicTextField(
                    value = setupPasswordInput,
                    onValueChange = { setupPasswordInput = it },
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = themeDark,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .background(Color.White.copy(alpha = 0.15f))
                        .border(1.dp, themeDark.copy(alpha = 0.5f))
                        .padding(vertical = 4.dp)
                )

                Text(
                    text = "CONFIRM PIN:",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 7.sp,
                    color = themeDark,
                    modifier = Modifier.align(Alignment.Start)
                )
                BasicTextField(
                    value = setupConfirmPasswordInput,
                    onValueChange = { setupConfirmPasswordInput = it },
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = themeDark,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .background(Color.White.copy(alpha = 0.15f))
                        .border(1.dp, themeDark.copy(alpha = 0.5f))
                        .padding(vertical = 4.dp)
                )

                if (setupPopupMessage.isNotEmpty()) {
                    Text(
                        text = setupPopupMessage,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeDark,
                        textAlign = TextAlign.Center
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RetroTactileButton(
                        text = "SAVE & CONNECT",
                        backlightColor = themeBg,
                        darkColor = themeDark,
                        modifier = Modifier.weight(1.3f),
                        onClick = {
                            if (setupPasswordInput.isEmpty() || setupConfirmPasswordInput.isEmpty()) {
                                setupPopupMessage = "ERROR: REQUIRED FIELD EMPTY"
                            } else if (setupPasswordInput != setupConfirmPasswordInput) {
                                setupPopupMessage = "ERROR: PIN MISMATCH"
                            } else {
                                onSetSecurePassword(setupPasswordInput)
                                showSetUpPasswordPopup = false
                                
                                viewModel.tryConnectGoogleDrive(
                                    onSuccess = {
                                        driveErrorMessage = ""
                                    },
                                    onPasswordRequired = { actualCloudPassword ->
                                        cloudPasswordToMatch = actualCloudPassword
                                        cloudPasswordInput = ""
                                        cloudPopupMessage = ""
                                        showCloudUnlockPopup = true
                                        driveErrorMessage = ""
                                    },
                                    onNoLocalPassword = {
                                        // Rest assured this won't hit
                                    },
                                    onError = { errorText ->
                                        driveErrorMessage = errorText
                                    }
                                )
                            }
                        }
                    )
                    RetroTactileButton(
                        text = "ABORT",
                        backlightColor = themeBg,
                        darkColor = themeDark,
                        modifier = Modifier.weight(0.7f),
                        onClick = {
                            RetroSound.playClick()
                            showSetUpPasswordPopup = false
                            setupPasswordInput = ""
                            setupConfirmPasswordInput = ""
                            setupPopupMessage = ""
                        }
                    )
                }
            }
        }
    }

    // --- RETRO DIALOG POPUP: CLOUD SYNC SUCCESS CONFIRMATION ---
    if (showRestoreSuccessDialog) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f))
                .clickable { /* Block clicks on underlying elements */ },
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .width(260.dp)
                    .background(themeBg)
                    .border(2.dp, themeDark)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "--- SYNC STATUS ---",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeDark
                )
                Text(
                    text = restoreSuccessMessage,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    color = themeDark,
                    textAlign = TextAlign.Center
                )
                RetroTactileButton(
                    text = "DISMISS",
                    backlightColor = themeBg,
                    darkColor = themeDark,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        RetroSound.playSuccess()
                        showRestoreSuccessDialog = false
                    }
                )
            }
        }
    }
}
}

// Custom 8-bit Booting animation with Scootie and Fog Trail
@Composable
fun BootScreenContent(themeBg: Color, themeDark: Color, onBootFinished: () -> Unit) {
    androidx.compose.runtime.LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(4000)
        onBootFinished()
    }

    // Scootie scrolling offset animation
    val infiniteTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "Boot")
    val rawOffset = infiniteTransition.animateFloat(
        initialValue = -80f,
        targetValue = 280f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween<Float>(2200, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Restart
        ),
        label = "ScootieScroll"
    ).value

    // Dynamic boot messages that load step-by-step
    var bootStep by remember { mutableStateOf(0) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        val delays = listOf(800L, 1000L, 1000L, 1200L)
        delays.forEachIndexed { idx, d ->
            kotlinx.coroutines.delay(d)
            bootStep = idx + 1
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(themeBg)
            .border(2.dp, themeDark)
            .padding(10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Bios System Header
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "ROM-BOOT V1.2 (C)1998",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeDark
                )
                Text(
                    text = "SYSTEM STATUS: RETRO READY",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 7.sp,
                    color = themeDark.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                
                // Boot checklist lines
                val lines = listOf(
                    "CHECKING SRAM MEMORY... 64KB OK",
                    "MOUNTING RETRO ENGINE... OK",
                    "LOADING GROCERY METRICS... OK",
                    "STARTING ENGINE CORES... OK"
                )
                lines.forEachIndexed { index, line ->
                    if (bootStep >= index) {
                        Text(
                            text = if (bootStep > index) "[V] $line" else "[.] $line",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 7.sp,
                            color = themeDark,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                }
            }

            // Central Animated Scootie with Exhaust Fog Trail - Strictly Bounded Inside the Container
            androidx.compose.foundation.layout.BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .border(1.dp, themeDark.copy(alpha = 0.25f))
                    .background(themeDark.copy(alpha = 0.05f)),
                contentAlignment = Alignment.BottomStart
            ) {
                // Ground road markings
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    repeat(14) {
                        Text(
                            text = "...",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 7.sp,
                            color = themeDark.copy(alpha = 0.25f)
                        )
                    }
                }

                val density = androidx.compose.ui.platform.LocalDensity.current
                
                // Keep the entire scooter and its fog trailer inside the box constraints
                val startPx = with(density) { 10.dp.toPx() }
                val endPx = with(density) { (maxWidth - 36.dp).toPx() }

                // Map rawOffset progress smoothly to 0f - 1f progress
                val scootieXPos = startPx + (endPx - startPx) * ((rawOffset + 80f) / 360f)

                // The Scootie element
                Box(
                    modifier = Modifier
                        .padding(bottom = 6.dp)
                        .graphicsLayer { translationX = scootieXPos }
                ) {
                    PixelIcon(
                        design = PixelDesigns.SCOOTER,
                        darkColor = themeDark,
                        pixelSizeDp = 1.3.dp
                    )
                }

                // Fog puffs generated based on scootie position, staying bounded in the box
                listOf(20f, 38f, 56f).forEach { delayOffset ->
                    val delayOffsetPx = with(density) { delayOffset.dp.toPx() }
                    val particleOffset = scootieXPos - delayOffsetPx
                    if (particleOffset >= startPx) {
                        Box(
                            modifier = Modifier
                                .padding(bottom = 8.dp)
                                .graphicsLayer { 
                                    translationX = particleOffset
                                    alpha = (0.9f - (delayOffset / 100f)).coerceIn(0f, 1f)
                                }
                        ) {
                            PixelIcon(
                                design = PixelDesigns.PUFF,
                                darkColor = themeDark.copy(alpha = 0.75f),
                                pixelSizeDp = 0.9.dp
                            )
                        }
                    }
                }
            }

            // Bottom loading indicators
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val progressChunks = (bootStep * 3).coerceAtMost(10)
                val progressBarBuilder = StringBuilder()
                progressBarBuilder.append("[")
                repeat(progressChunks) { progressBarBuilder.append("█") }
                repeat(10 - progressChunks) { progressBarBuilder.append("░") }
                progressBarBuilder.append("]")
                
                Text(
                    text = progressBarBuilder.toString(),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "STARTING SCOOTIE ENGINE...",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 7.sp,
                    color = themeDark
                )
            }
        }
    }
}

// Custom 8-Bit security lock screen
@Composable
fun LockScreenContent(
    correctPassword: String,
    themeBg: Color,
    themeDark: Color,
    onUnlocked: () -> Unit
) {
    var passwordInput by remember { mutableStateOf("") }
    var showIncorrectAlert by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(themeBg)
            .border(2.dp, themeDark)
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "--- DEVICE SECURITY LOCK ---",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeDark,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .border(1.dp, themeDark),
                    contentAlignment = Alignment.Center
                ) {
                    PixelIcon(
                        design = PixelDesigns.LOCK,
                        darkColor = themeDark,
                        pixelSizeDp = 1.dp
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (showIncorrectAlert) "!! ACCESS DENIED !!" else "ENTER SECURITY PASSWORD:",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeDark
                )

                // Visual dots indicating entered password length
                Text(
                    text = "● ".repeat(passwordInput.length) + "○ ".repeat((correctPassword.length.coerceAtLeast(4) - passwordInput.length).coerceAtLeast(0)),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = themeDark
                )

                // Render the classic retro key pad entries
                val buttonRows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("CLR", "0", "ENT")
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    buttonRows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            row.forEach { btn ->
                                Box(
                                    modifier = Modifier
                                        .size(36.dp, 22.dp)
                                        .border(1.dp, themeDark)
                                        .background(themeDark.copy(alpha = 0.05f))
                                        .clickable {
                                            RetroSound.playClick()
                                            showIncorrectAlert = false
                                            when (btn) {
                                                "CLR" -> {
                                                    passwordInput = ""
                                                }
                                                "ENT" -> {
                                                    if (passwordInput == correctPassword) {
                                                        RetroSound.playSuccess()
                                                        onUnlocked()
                                                    } else {
                                                        showIncorrectAlert = true
                                                        passwordInput = ""
                                                    }
                                                }
                                                else -> {
                                                    if (passwordInput.length < 10) {
                                                        passwordInput += btn
                                                    }
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = btn,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = themeDark
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))
        }
    }
}
