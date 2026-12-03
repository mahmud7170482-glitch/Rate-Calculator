package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.database.Doctor
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.glass
import com.example.ui.viewmodel.AddDoctorState
import com.example.ui.viewmodel.BonusProduct
import com.example.ui.viewmodel.DoctorViewModel
import com.example.ui.viewmodel.InvoiceViewModel
import com.example.ui.viewmodel.OpsoninViewModel
import com.example.ui.viewmodel.OpsoninCsvHelper
import androidx.compose.foundation.border
import java.util.Locale
import java.util.Calendar
import kotlinx.coroutines.launch

// Custom Doctor Indigo & Purple Brand Colors (recreating HTML styling: --primary, --secondary)
val DoctorIndigo = Color(0xFF1565E8)
val DoctorPurple = Color(0xFF0A47C2)
val DoctorBg = Color.Transparent
val ServiceGoldBg = Color(0xFFFFFBEB)
val ServiceGoldBorder = Color(0xFFFDE68A)
val ServiceGoldText = Color(0xFFB45309)
val ServiceBadgeBg = Color(0xFFF59E0B)

class MainActivity : ComponentActivity() {
    private val invoiceViewModel: InvoiceViewModel by viewModels()
    private val doctorViewModel: DoctorViewModel by viewModels()
    private val opsoninViewModel: OpsoninViewModel by viewModels()
    private val settingsViewModel: com.example.ui.viewmodel.SettingsViewModel by viewModels()
    private val calculatorViewModel: com.example.ui.viewmodel.CalculatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppContainer(invoiceViewModel, doctorViewModel, opsoninViewModel, settingsViewModel, calculatorViewModel)
            }
        }
    }
}

@Composable
fun MainAppContainer(
    invoiceViewModel: InvoiceViewModel,
    doctorViewModel: DoctorViewModel,
    opsoninViewModel: OpsoninViewModel,
    settingsViewModel: com.example.ui.viewmodel.SettingsViewModel,
    calculatorViewModel: com.example.ui.viewmodel.CalculatorViewModel
) {
    var selectedTab by remember { mutableIntStateOf(4) } // 4: Calculator (first, default), 0: Invoice, 1: Doctors, 2: Opsonin, 3: Settings

    Box(modifier = Modifier.fillMaxSize()) {
        // Blue wave background shared by every tab
        com.example.ui.theme.AppBackground()

        Scaffold(
            modifier = Modifier.fillMaxSize().testTag("main_scaffold_root"),
            containerColor = Color.Transparent,
            bottomBar = {
                GlassNavigationBar(
                    selectedTab = selectedTab,
                    onSelect = { selectedTab = it }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
            ) {
                when (selectedTab) {
                    0 -> InvoiceCalculatorScreen(invoiceViewModel)
                    1 -> DoctorDirectoryScreen(doctorViewModel)
                    2 -> OpsoninLcScreen(opsoninViewModel)
                    3 -> com.example.ui.screens.SettingsScreen(settingsViewModel)
                    4 -> com.example.ui.screens.CalculatorScreen(calculatorViewModel, opsoninViewModel)
                }
            }
        }
    }
}

/** Floating frosted bottom bar with dividers, like the design mock-up. */
@Composable
private fun GlassNavigationBar(selectedTab: Int, onSelect: (Int) -> Unit) {
    val tabs: List<Triple<Int, String, String>> = listOf(
        Triple(4, "Calculator", "nav_calculator"),
        Triple(0, "Invoice", "nav_invoice_calc"),
        Triple(1, "Doctors", "nav_doctor_directory"),
        Triple(2, "Opsonin", "nav_opsonin_lc"),
        Triple(3, "Settings", "nav_settings")
    )
    val barShape = RoundedCornerShape(28.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .glass(barShape, elevation = 10.dp)
            .padding(vertical = 8.dp)
            .testTag("app_navigation_bar"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEachIndexed { index, (id, label, tag) ->
            if (index > 0) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(36.dp)
                        .background(com.example.ui.theme.Glass.BlueLight)
                )
            }
            val selected = selectedTab == id
            val tint = if (selected) com.example.ui.theme.Glass.Blue else com.example.ui.theme.Glass.Ink.copy(alpha = 0.75f)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelect(id) }
                    .padding(vertical = 4.dp)
                    .testTag(tag),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) com.example.ui.theme.Glass.BlueLight else Color.Transparent)
                        .padding(horizontal = 14.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when (id) {
                        4 -> com.example.ui.theme.CalculatorGlyph(color = tint, modifier = Modifier.size(24.dp))
                        else -> Icon(
                            imageVector = when (id) {
                                0 -> Icons.AutoMirrored.Filled.List
                                1 -> Icons.Default.Person
                                2 -> Icons.Default.DateRange
                                else -> Icons.Default.Settings
                            },
                            contentDescription = label,
                            tint = tint,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                NavLabel(text = label, color = tint, selected = selected)
            }
        }
    }
}

/** Round frosted Undo / Redo button for the Opsonin header. */
@Composable
private fun UndoRedoButton(
    redo: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (enabled) Color.White else Color.White.copy(alpha = 0.4f)
    Box(
        modifier = modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = if (enabled) 0.22f else 0.10f))
            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer { scaleX = if (redo) -1f else 1f }
        ) {
            val stroke = size.minDimension * 0.11f
            val w = size.width
            val h = size.height
            // Curved arrow pointing left (mirrored for redo)
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(w * 0.22f, h * 0.42f)
                lineTo(w * 0.62f, h * 0.42f)
                cubicTo(w * 0.92f, h * 0.42f, w * 0.92f, h * 0.84f, w * 0.62f, h * 0.84f)
                lineTo(w * 0.40f, h * 0.84f)
            }
            drawPath(
                path,
                color = tint,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = stroke,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                    join = androidx.compose.ui.graphics.StrokeJoin.Round
                )
            )
            // Arrow head
            drawLine(tint, Offset(w * 0.22f, h * 0.42f), Offset(w * 0.40f, h * 0.24f), stroke, androidx.compose.ui.graphics.StrokeCap.Round)
            drawLine(tint, Offset(w * 0.22f, h * 0.42f), Offset(w * 0.40f, h * 0.60f), stroke, androidx.compose.ui.graphics.StrokeCap.Round)
        }
    }
}

/** Bottom bar label: one line, small enough that all five tabs fit. */
@Composable
private fun NavLabel(text: String, color: Color, selected: Boolean) {
    Text(
        text = text,
        color = color,
        fontSize = 11.sp,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
        maxLines = 1,
        softWrap = false,
        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
    )
}

/* ==========================================================
   INVOICE CALCULATOR TAB SCREEN
   ========================================================== */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceCalculatorScreen(viewModel: InvoiceViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { focusManager.clearFocus() })
            }
            .testTag("invoice_calculator_parent"),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Calculator Icon",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Invoice Calculator",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.clearAll() },
                        modifier = Modifier.testTag("reset_all_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset All",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Software Total Amount Block
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "TOTAL SOFTWARE AMOUNT (INCLUDING BONUS)",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.8.sp
                    )

                    OutlinedTextField(
                        value = state.softwareTotalText,
                        onValueChange = { viewModel.onSoftwareTotalChange(it) },
                        placeholder = { Text("0.00", style = LocalTextStyle.current.copy(color = Color.Gray)) },
                        leadingIcon = {
                            Text(
                                "৳",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(start = 6.dp)
                            )
                        },
                        trailingIcon = {
                            if (state.softwareTotalText.isNotEmpty()) {
                                IconButton(onClick = { viewModel.onSoftwareTotalChange("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear Input",
                                        tint = Color.Gray
                                    )
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color(0xFFCBD5E1),
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("software_total_input"),
                        textStyle = LocalTextStyle.current.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }
            }

            // 2. Bonus Products Section
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "BONUS PRODUCTS",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "Deducted before fee, added back after",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                // Dynamic List of Bonus Products
                if (state.bonuses.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                            .padding(vertical = 20.dp, horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "No items",
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "No Bonus Products Added",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.bonuses.forEachIndexed { index, bonus ->
                            BonusRowItem(
                                bonus = bonus,
                                index = index,
                                onAmountChange = { text -> viewModel.updateBonusRow(bonus.id, text) },
                                onRemove = { viewModel.removeBonusRow(bonus.id) }
                            )
                        }
                    }
                }

                Button(
                    onClick = { viewModel.addBonusRow() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("add_bonus_button")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Bonus Row",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Add Bonus Product",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // Warnings if list is mathematically invalid (bonuses exceed total software price)
            if (state.taxableAmount < 0) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Error notification",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Warning: Total bonuses (Tk ${formatDecimal(state.totalBonus)}) exceed software total price (Tk ${formatDecimal(state.softwareTotalText.toDoubleOrNull() ?: 0.0)}).",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // 3. Logic Calculations Dashboard Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "CALCULATIONS DISCLOSURE & RATE MENU",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.8.sp
                    )

                    // Row: Total Bonuses display
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Bonuses",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = "৳ ${formatDecimal(state.totalBonus)}",
                            fontSize = 15.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("total_bonuses_display")
                        )
                    }

                    // Row: Taxable amount display
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Taxable Amount (Total - Bonus)",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = "৳ ${formatDecimal(state.taxableAmount)}",
                            fontSize = 15.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = if (state.taxableAmount >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            modifier = Modifier.testTag("taxable_amount_display")
                        )
                    }

                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                    // Tier Selection Rate Menu (with dynamic selection checkmarks)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Apply Rate Option",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            
                            // Visual badge indicating if state was auto-managed
                            val isOverridden = state.manualRate != null
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (isOverridden) Color(0xFFF59E0B).copy(alpha = 0.15f)
                                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (isOverridden) "Manual Override" else "Auto (High if final ৳500+)",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isOverridden) Color(0xFFD97706) else MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Rate Row: 1.74% Option
                        RateSelectionRow(
                            rate = 1.74,
                            label = "1.74% (Low Tier)",
                            isSelected = state.selectedRate == 1.74,
                            onClick = { viewModel.selectRate(1.74) },
                            modifier = Modifier.testTag("rate_option_low")
                        )

                        // Rate Row: 2.6212% Option
                        RateSelectionRow(
                            rate = 2.6212,
                            label = "2.6212% (High Tier)",
                            isSelected = state.selectedRate == 2.6212,
                            onClick = { viewModel.selectRate(2.6212) },
                            modifier = Modifier.testTag("rate_option_high")
                        )
                    }

                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                    // Row: Net Base Result
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Calculated Net Base",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Gray
                        )
                        Text(
                            text = "৳ ${formatWhole(state.netBase)}",
                            fontSize = 16.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("net_base_display")
                        )
                    }
                }
            }

            // 4. Final Bill Total Splash Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF0B3A8F) // Dark slate background to match #2c3e50 style
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "FINAL INVOICE TOTAL",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF94A3B8), // Muted slate text
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Net Base (${formatWhole(state.netBase)}) + Bonuses (${formatWhole(state.totalBonus.toLong())})",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B) // Subdued text info
                        )
                    }

                    Text(
                        text = "৳ ${formatWhole(state.finalInvoiceTotal)}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF1565E8), // Emerald bright total representation
                        modifier = Modifier.testTag("final_invoice_total_display")
                    )
                }
            }
        }
    }
}


/* ==========================================================
   DOCTOR SERVICE DIRECTORY TAB SCREEN
   ========================================================== */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorDirectoryScreen(viewModel: DoctorViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val doctors by viewModel.filteredDoctors.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current

    var importStatusMessage by remember { mutableStateOf<String?>(null) }
    var importStatusSuccess by remember { mutableStateOf(true) }

    val scope = rememberCoroutineScope()
    
    // Launcher for selecting a CSV file to import
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            uri?.let {
                scope.launch {
                    try {
                        val text = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            context.contentResolver.openInputStream(it)?.bufferedReader()?.use { reader ->
                                reader.readText()
                            }
                        }
                        if (text != null) {
                            viewModel.importDoctorsFromCsv(
                                csvText = text,
                                onSuccess = { count ->
                                    importStatusSuccess = true
                                    importStatusMessage = "Successfully imported $count doctors!"
                                },
                                onError = { error ->
                                    importStatusSuccess = false
                                    importStatusMessage = error
                                }
                            )
                        } else {
                            importStatusSuccess = false
                            importStatusMessage = "Failed to load file contents."
                        }
                    } catch (e: Exception) {
                        importStatusSuccess = false
                        importStatusMessage = "Failed to load file: ${e.localizedMessage}"
                    }
                }
            }
        }
    )

    // Launcher for selecting where to save the exported CSV file
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/comma-separated-values"),
        onResult = { uri ->
            uri?.let {
                viewModel.getDoctorsForExport { csvContent ->
                    if (csvContent.isNotBlank()) {
                        scope.launch {
                            try {
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                    context.contentResolver.openOutputStream(it)?.use { outputStream ->
                                        outputStream.write(csvContent.toByteArray(Charsets.UTF_8))
                                    }
                                }
                                importStatusSuccess = true
                                importStatusMessage = "Doctor list exported successfully!"
                            } catch (e: Exception) {
                                importStatusSuccess = false
                                importStatusMessage = "Failed to save file: ${e.localizedMessage}"
                            }
                        }
                    } else {
                        importStatusSuccess = false
                        importStatusMessage = "Nothing to export or failed to gather data."
                    }
                }
            }
        }
    )

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { focusManager.clearFocus() })
            }
            .testTag("doctor_directory_screen"),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.setAddDoctorOpen(true) },
                containerColor = DoctorIndigo,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("add_doctor_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Doctor")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Doctor", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DoctorBg)
        ) {
            // Gradient Header Banner matching the Poppins HTML layout
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(DoctorIndigo, DoctorPurple)
                        )
                    )
                    .padding(horizontal = 24.dp, vertical = 28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🩺 Doctor Directory",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Find doctors, specialties, and service agreements instantly.",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search by Name rounded search box with internal search icon
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                placeholder = { Text("Search by doctor's name or specialty...", fontSize = 14.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search icon",
                        tint = Color.Gray
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear Search",
                                tint = Color.Gray
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(50.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = DoctorIndigo,
                    unfocusedBorderColor = Color.White,
                    focusedLabelColor = DoctorIndigo
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("doctor_search_input")
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Setup custom sub-tabs capsules selector matching the HTML design looks
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFFDCE8FF)) // Soft light blue-purple
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    "Medicare" to "Medicare Setup",
                    "Pranto" to "Pranto Setup",
                    "PrantoUnit1" to "Pranto Unit 1"
                ).forEach { (typeKey, label) ->
                    val isTabSelected = uiState.selectedSetupType == typeKey
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50.dp))
                            .background(if (isTabSelected) Color.White else Color.Transparent)
                            .clickable { viewModel.onSetupTypeChange(typeKey) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isTabSelected) DoctorIndigo else DoctorIndigo.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            maxLines = 1,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Excel / CSV Import & Export actions row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Doctors: ${doctors.size}",
                    color = Color.DarkGray,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Export button
                    OutlinedButton(
                        onClick = {
                            try {
                                exportLauncher.launch("doctors_export.csv")
                            } catch (e: Exception) {
                                importStatusSuccess = false
                                importStatusMessage = "Failed to open save finder: ${e.localizedMessage}"
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = DoctorIndigo
                        ),
                        border = BorderStroke(1.dp, DoctorIndigo.copy(alpha = 0.5f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.defaultMinSize(minWidth = 1.dp, minHeight = 1.dp).testTag("export_excel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Export Excel",
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export Excel", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    // Import button
                    OutlinedButton(
                        onClick = {
                            try {
                                importLauncher.launch(arrayOf("text/*", "application/*"))
                            } catch (e: Exception) {
                                try {
                                    importLauncher.launch(arrayOf("*/*"))
                                } catch (err: Exception) {
                                    importStatusSuccess = false
                                    importStatusMessage = "Failed to launch import: ${err.localizedMessage}"
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = DoctorIndigo
                        ),
                        border = BorderStroke(1.dp, DoctorIndigo.copy(alpha = 0.5f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.defaultMinSize(minWidth = 1.dp, minHeight = 1.dp).testTag("import_excel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Import Excel",
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Import Excel", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Status message feedback banner card
            importStatusMessage?.let { msg ->
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (importStatusSuccess) Color(0xFFDCE8FF) else Color(0xFFFDE8E8))
                        .border(
                            width = 1.dp,
                            color = if (importStatusSuccess) Color(0xFF2F7BFF) else Color(0xFFF05252),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = msg,
                        color = if (importStatusSuccess) Color(0xFF0A47C2) else Color(0xFF9B1C1C),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { importStatusMessage = null },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss",
                            tint = if (importStatusSuccess) Color(0xFF0A47C2) else Color(0xFF9B1C1C),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // List of filtered doctors
            if (doctors.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "No doctors found",
                            tint = Color.Gray.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = if (uiState.searchQuery.isEmpty()) "No Doctors in this Unit." else "No doctors matching query.",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                        if (uiState.searchQuery.isEmpty()) {
                            Button(
                                onClick = { viewModel.setAddDoctorOpen(true) },
                                colors = ButtonDefaults.buttonColors(containerColor = DoctorIndigo)
                            ) {
                                Text("Add Doctor Now")
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("doctors_list_view"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(doctors, key = { it.id }) { doctor ->
                        DoctorCardRow(
                            doctor = doctor,
                            onEdit = { viewModel.openEditDoctor(doctor) },
                            onDelete = { viewModel.deleteDoctor(doctor) }
                        )
                    }
                }
            }
        }

        // Add Doctor dialog implementation
        if (uiState.isAddDoctorOpen) {
            AddDoctorDialog(
                state = uiState.addDoctorState,
                selectedTabType = uiState.selectedSetupType,
                onDismiss = { viewModel.setAddDoctorOpen(false) },
                onNameChange = { viewModel.updateFormName(it) },
                onFloorChange = { viewModel.updateFormFloor(it) },
                onSpecialtyChange = { viewModel.updateFormSpecialty(it) },
                onRegularProductsChange = { viewModel.updateFormRegularProducts(it) },
                onHasServiceChange = { viewModel.updateFormHasService(it) },
                onServiceValueChange = { viewModel.updateFormServiceValue(it) },
                onServiceProductsChange = { viewModel.updateFormServiceProducts(it) },
                onSave = { viewModel.saveDoctor() },
                onDelete = { 
                    viewModel.deleteDoctor(Doctor(
                        id = uiState.addDoctorState.id,
                        setupType = uiState.selectedSetupType,
                        name = uiState.addDoctorState.name,
                        floor = uiState.addDoctorState.floor,
                        specialty = uiState.addDoctorState.specialty,
                        regularProducts = uiState.addDoctorState.regularProducts,
                        hasServiceAgreement = uiState.addDoctorState.hasServiceAgreement,
                        serviceValue = uiState.addDoctorState.serviceValue,
                        serviceProducts = uiState.addDoctorState.serviceProducts
                    ))
                    viewModel.setAddDoctorOpen(false)
                }
            )
        }
    }
}

@Composable
fun DoctorCardRow(
    doctor: Doctor,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var confirmDelete by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (doctor.hasServiceAgreement) ServiceGoldBg else Color.White
        ),
        border = BorderStroke(
            width = if (doctor.hasServiceAgreement) 1.5.dp else 1.dp,
            color = if (doctor.hasServiceAgreement) ServiceGoldBorder else Color(0xFFE5E7EB)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("doctor_card_${doctor.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Location Badge & Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Location text
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "Location Pin",
                        tint = if (doctor.hasServiceAgreement) ServiceGoldText else Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (doctor.floor.startsWith("Floor") || doctor.floor.startsWith("Fl")) doctor.floor else "Level ${doctor.floor}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (doctor.hasServiceAgreement) ServiceGoldText else Color.Gray
                    )
                }

                // Delete controls
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (confirmDelete) {
                        Text(
                            text = "Delete?",
                            fontSize = 11.sp,
                            color = Color(0xFFEF4444),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable { onDelete() }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                        Text(
                            text = "Cancel",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            modifier = Modifier
                                .clickable { confirmDelete = false }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    } else {
                        IconButton(
                            onClick = { onEdit() },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Doctor",
                                tint = if (doctor.hasServiceAgreement) ServiceGoldText else Color.Gray,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        IconButton(
                            onClick = { confirmDelete = true },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Doctor",
                                tint = if (doctor.hasServiceAgreement) Color(0xFFEF4444).copy(alpha = 0.7f) else Color.LightGray,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Middle Row: Doctor Name + Service Badge and Specialty
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = doctor.name,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827),
                        modifier = Modifier.weight(1f)
                    )
                    if (doctor.hasServiceAgreement) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(ServiceBadgeBg)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Service Doctor Star",
                                    tint = Color.White,
                                    modifier = Modifier.size(10.dp)
                                )
                                Text(
                                    text = "Service",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // Specialty Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (doctor.hasServiceAgreement) Color(0xFFFFE4E6).copy(alpha = 0.5f) else Color(0xFFF1F5F9))
                        .border(
                            width = 1.dp,
                            color = if (doctor.hasServiceAgreement) Color(0xFFFECDD3).copy(alpha = 0.5f) else Color(0xFFE2E8F0),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = doctor.specialty,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF475569)
                    )
                }
            }

            // Products Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "REGULAR PRODUCTS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (doctor.hasServiceAgreement) ServiceGoldText.copy(alpha = 0.6f) else Color.Gray,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = doctor.regularProducts.ifBlank { "-" },
                        fontSize = 13.sp,
                        color = Color(0xFF1F2937),
                        fontWeight = FontWeight.Normal
                    )
                }
            }

            // Service Agreement section (only displayed if true) matching the gold box in Poppins HTML
            if (doctor.hasServiceAgreement) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .border(1.dp, ServiceGoldBorder, RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SERVICE AGREEMENT DEAL",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = ServiceGoldText,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = doctor.serviceValue,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ServiceGoldText
                        )
                    }
                    if (doctor.serviceProducts.isNotBlank()) {
                        HorizontalDivider(color = ServiceGoldBorder.copy(alpha = 0.5f), thickness = 1.dp)
                        Text(
                            text = "Service Products: ${doctor.serviceProducts}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF78350F)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDoctorDialog(
    state: AddDoctorState,
    selectedTabType: String,
    onDismiss: () -> Unit,
    onNameChange: (String) -> Unit,
    onFloorChange: (String) -> Unit,
    onSpecialtyChange: (String) -> Unit,
    onRegularProductsChange: (String) -> Unit,
    onHasServiceChange: (Boolean) -> Unit,
    onServiceValueChange: (String) -> Unit,
    onServiceProductsChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp)
                .testTag("add_doctor_dialog_container")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header of dialog
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (state.id > 0) "Edit Doctor" else "Add New Doctor",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827)
                        )
                        Text(
                            text = if (state.id > 0) "Updating in: $selectedTabType Setup" else "Inserting to: $selectedTabType Setup",
                            fontSize = 12.sp,
                            color = DoctorIndigo,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close form", tint = Color.Gray)
                    }
                }

                HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                // Doctor Name Text field
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Doctor Name*", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    OutlinedTextField(
                        value = state.name,
                        onValueChange = onNameChange,
                        placeholder = { Text("e.g. Dr. Jane Doe", fontSize = 13.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DoctorIndigo,
                            unfocusedBorderColor = Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_input_name")
                    )
                }

                // Floor/Location Text field
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Floor / Location Location", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    OutlinedTextField(
                        value = state.floor,
                        onValueChange = onFloorChange,
                        placeholder = { Text("e.g. Floor 2, Fl 3 / Rm 515", fontSize = 13.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DoctorIndigo,
                            unfocusedBorderColor = Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_input_floor")
                    )
                }

                // Specialty Text field
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Specialty", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    OutlinedTextField(
                        value = state.specialty,
                        onValueChange = onSpecialtyChange,
                        placeholder = { Text("e.g. Medicine, Ortho, Cardio", fontSize = 13.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DoctorIndigo,
                            unfocusedBorderColor = Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_input_specialty")
                    )
                }

                // Regular Products Text field
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Regular Products", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    OutlinedTextField(
                        value = state.regularProducts,
                        onValueChange = onRegularProductsChange,
                        placeholder = { Text("e.g. Domin, Finix, Beltas", fontSize = 13.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DoctorIndigo,
                            unfocusedBorderColor = Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_input_regular")
                    )
                }

                HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                // Service Agreement Toggle Checkbox
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onHasServiceChange(!state.hasServiceAgreement) },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Special Service Agreement?",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1F2937)
                        )
                        Text(
                            text = "Flags doctor with a glowing indicator & tracks extra benefits",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    Switch(
                        checked = state.hasServiceAgreement,
                        onCheckedChange = onHasServiceChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = ServiceBadgeBg,
                            uncheckedThumbColor = Color.Gray,
                            uncheckedTrackColor = Color(0xFFE2E8F0)
                        ),
                        modifier = Modifier.testTag("form_input_has_service")
                    )
                }

                // Conditional fields for Service Agreement Extra Setup
                AnimatedVisibility(
                    visible = state.hasServiceAgreement,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ServiceGoldBg)
                            .border(1.dp, ServiceGoldBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "SERVICE DEAL EXTRA SETUPS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = ServiceGoldText,
                            letterSpacing = 0.5.sp
                        )

                        // Service Deal Value Amount Text Field
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Service Value Amount", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ServiceGoldText)
                            OutlinedTextField(
                                value = state.serviceValue,
                                onValueChange = onServiceValueChange,
                                placeholder = { Text("e.g. 2.5 Lac, 1 Lac", fontSize = 13.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ServiceBadgeBg,
                                    unfocusedBorderColor = ServiceGoldBorder,
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("form_input_service_val")
                            )
                        }

                        // Specific Service Products Text Field
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Service Products Details", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ServiceGoldText)
                            OutlinedTextField(
                                value = state.serviceProducts,
                                onValueChange = onServiceProductsChange,
                                placeholder = { Text("e.g. Clavusef, Sanbur, Ceftid", fontSize = 13.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ServiceBadgeBg,
                                    unfocusedBorderColor = ServiceGoldBorder,
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("form_input_service_products")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Actions Button footer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (state.id > 0) {
                        OutlinedButton(
                            onClick = onDelete,
                            border = BorderStroke(1.dp, Color(0xFFEF4444)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Delete", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                        }
                    } else {
                        OutlinedButton(
                            onClick = onDismiss,
                            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Cancel", color = Color(0xFF475569), fontWeight = FontWeight.Bold)
                        }
                    }

                    Button(
                        onClick = onSave,
                        enabled = state.name.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DoctorIndigo,
                            disabledContainerColor = DoctorIndigo.copy(alpha = 0.4f)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("form_submit_button")
                    ) {
                        Text(if (state.id > 0) "Update Doctor" else "Save Doctor", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


/* ==========================================================
   OTHER EXISTING TEMPLATE CODE HELPER COMPONENT STYLING PRESERVATION
   ========================================================== */
@Composable
fun BonusRowItem(
    bonus: BonusProduct,
    index: Int,
    onAmountChange: (String) -> Unit,
    onRemove: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Circle index marker
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${index + 1}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Input amount field
            OutlinedTextField(
                value = bonus.amountText,
                onValueChange = onAmountChange,
                placeholder = { Text("0.00", fontSize = 14.sp) },
                prefix = { Text("Tk ", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color(0xFFE2E8F0),
                    focusedContainerColor = MaterialTheme.colorScheme.background,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                textStyle = LocalTextStyle.current.copy(
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("bonus_product_amount_$index")
            )

            // Dynamic remove button
            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFFEF2F2)) // Alert soft red container
                    .testTag("bonus_product_remove_$index")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove Bonus Product",
                    tint = Color(0xFFEF4444) // Bright warning red
                )
            }
        }
    }
}

@Composable
fun RateSelectionRow(
    rate: Double,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFFE2E8F0)
        ),
        color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )

            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = MaterialTheme.colorScheme.primary,
                    unselectedColor = Color(0xFF94A3B8)
                )
            )
        }
    }
}

// Visual layout helper formatting functions
fun formatDecimal(value: Double): String {
    return String.format(Locale.US, "%,.2f", value)
}

fun formatWhole(value: Long): String {
    return String.format(Locale.US, "%,d", value)
}

/* ==========================================================
   OPSONIN LC DATA - TAB SCREEN
   ========================================================== */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpsoninLcScreen(viewModel: com.example.ui.viewmodel.OpsoninViewModel) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var pendingUndoRedo by remember { mutableStateOf<String?>(null) }

    val selectedMonthIndex by viewModel.selectedMonthIndex.collectAsStateWithLifecycle()
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle()
    val saveStatus by viewModel.saveStatus.collectAsStateWithLifecycle()

    val monthNames = viewModel.monthNames
    val selectedMonthName = monthNames[selectedMonthIndex]

    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val yearsRange = (currentYear - 2..currentYear + 2).toList()

    var monthExpanded by remember { mutableStateOf(false) }
    var yearExpanded by remember { mutableStateOf(false) }

    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var feedbackSuccess by remember { mutableStateOf(true) }

    val daysInMonth = viewModel.getDaysInMonth()

    // Calculate sum dynamically from live typed text map
    val totalTaka = viewModel.dayEntries.values.sumOf { text ->
        text.toDoubleOrNull() ?: 0.0
    }

    val scope = rememberCoroutineScope()
    
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            uri?.let {
                scope.launch {
                    try {
                        val text = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            context.contentResolver.openInputStream(it)?.bufferedReader()?.use { reader ->
                                reader.readText()
                            }
                        }
                        if (text != null) {
                            viewModel.importCsv(
                                csvContent = text,
                                onSuccess = { count ->
                                    feedbackSuccess = true
                                    feedbackMessage = "Successfully imported $count records!"
                                },
                                onError = { error ->
                                    feedbackSuccess = false
                                    feedbackMessage = error
                                }
                            )
                        }
                    } catch (e: Exception) {
                        feedbackSuccess = false
                        feedbackMessage = "Failed to load file: ${e.localizedMessage}"
                    }
                }
            }
        }
    )

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/comma-separated-values"),
        onResult = { uri ->
            uri?.let {
                scope.launch {
                    try {
                        val csvContent = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                            com.example.ui.viewmodel.OpsoninCsvHelper.exportToCsv(
                                monthName = selectedMonthName,
                                daysInMonth = daysInMonth,
                                values = viewModel.getValuesMap()
                            )
                        }
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            context.contentResolver.openOutputStream(it)?.use { outputStream ->
                                outputStream.write(csvContent.toByteArray(Charsets.UTF_8))
                            }
                        }
                        feedbackSuccess = true
                        feedbackMessage = "Successfully exported Opsonin monthly report!"
                    } catch (e: Exception) {
                        feedbackSuccess = false
                        feedbackMessage = "Failed to save file: ${e.localizedMessage}"
                    }
                }
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        // Confirmation box before Undo / Redo
        pendingUndoRedo?.let { kind ->
            val isUndo = kind == "undo"
            val preview = if (isUndo) viewModel.undoPreview() else viewModel.redoPreview()
            if (preview == null) {
                pendingUndoRedo = null
            } else {
                AlertDialog(
                    onDismissRequest = { pendingUndoRedo = null },
                    title = {
                        Text(
                            if (isUndo) "Undo this change?" else "Redo this change?",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = { Text(preview, fontSize = 15.sp) },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (isUndo) viewModel.undo() else viewModel.redo()
                                pendingUndoRedo = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565E8)),
                            modifier = Modifier.testTag("opsonin_undo_redo_confirm")
                        ) {
                            Text(if (isUndo) "Undo" else "Redo", fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { pendingUndoRedo = null },
                            modifier = Modifier.testTag("opsonin_undo_redo_cancel")
                        ) {
                            Text("Cancel")
                        }
                    },
                    shape = RoundedCornerShape(24.dp),
                    containerColor = Color.White
                )
            }
        }

        // App Header Banner in the blue glass style
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                .background(com.example.ui.theme.Glass.HeaderBrush)
                .padding(vertical = 16.dp, horizontal = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "OPSONIN LC DATA",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif
                    )
                    Text(
                        text = saveStatus,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
                UndoRedoButton(
                    redo = false,
                    enabled = viewModel.canUndo,
                    onClick = {
                        focusManager.clearFocus()
                        pendingUndoRedo = "undo"
                    },
                    modifier = Modifier.testTag("opsonin_undo")
                )
                Spacer(Modifier.width(8.dp))
                UndoRedoButton(
                    redo = true,
                    enabled = viewModel.canRedo,
                    onClick = {
                        focusManager.clearFocus()
                        pendingUndoRedo = "redo"
                    },
                    modifier = Modifier.testTag("opsonin_redo")
                )
            }
        }

        // Dropdowns row: Month and Year Selection
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Month Dropdown Trigger
            Box(modifier = Modifier.weight(1f)) {
                OutlinedCard(
                    onClick = { monthExpanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Month", fontSize = 11.sp, color = Color.Gray)
                            Text(selectedMonthName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.DarkGray)
                        }
                        Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Expand Month", tint = Color.Gray)
                    }
                }
                DropdownMenu(
                    expanded = monthExpanded,
                    onDismissRequest = { monthExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.45f)
                ) {
                    monthNames.forEachIndexed { index, name ->
                        DropdownMenuItem(
                            text = { Text(name, fontWeight = FontWeight.Medium) },
                            onClick = {
                                viewModel.setMonth(index)
                                monthExpanded = false
                            }
                        )
                    }
                }
            }

            // Year Dropdown Trigger
            Box(modifier = Modifier.weight(1f)) {
                OutlinedCard(
                    onClick = { yearExpanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Year", fontSize = 11.sp, color = Color.Gray)
                            Text(selectedYear.toString(), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.DarkGray)
                        }
                        Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Expand Year", tint = Color.Gray)
                    }
                }
                DropdownMenu(
                    expanded = yearExpanded,
                    onDismissRequest = { yearExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.45f)
                ) {
                    yearsRange.forEach { yr ->
                        DropdownMenuItem(
                            text = { Text(yr.toString(), fontWeight = FontWeight.Medium) },
                            onClick = {
                                viewModel.setYear(yr)
                                yearExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // Summary Card showing monthly aggregations
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEEF4FF)),
            border = BorderStroke(1.dp, Color(0xFFB9D1FF)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total Opsonin LC Taka",
                        fontSize = 12.sp,
                        color = Color(0xFF0A47C2),
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (totalTaka % 1.0 == 0.0) totalTaka.toLong().toString() else "%.2f".format(totalTaka),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0A47C2)
                    )
                }

                // Explicit Save requested by user
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.manualSave {
                            feedbackSuccess = true
                            feedbackMessage = "Opsonin database records saved successfully!"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565E8)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("manual_save_opsonin_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Done,
                        contentDescription = "Save",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Notifications feedback bar
        feedbackMessage?.let { msg ->
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (feedbackSuccess) Color(0xFFDCE8FF) else Color(0xFFFDE8E8))
                    .border(
                        width = 1.dp,
                        color = if (feedbackSuccess) Color(0xFF2F7BFF) else Color(0xFFF05252),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = msg,
                    color = if (feedbackSuccess) Color(0xFF0A47C2) else Color(0xFF9B1C1C),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { feedbackMessage = null },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dismiss feedback",
                        tint = if (feedbackSuccess) Color(0xFF0A47C2) else Color(0xFF9B1C1C),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        // File Operations row: Import an Old File / Download Monthly CSV
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Import button (represented by AutoMirrored exit to app)
            OutlinedButton(
                onClick = {
                    try {
                        importLauncher.launch(arrayOf("text/*", "application/*"))
                    } catch (e: Exception) {
                        try {
                            importLauncher.launch(arrayOf("*/*"))
                        } catch (err: Exception) {
                            feedbackSuccess = false
                            feedbackMessage = "Failed to launch import: ${err.localizedMessage}"
                        }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 40.dp)
                    .testTag("import_opsonin_csv"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Color(0xFF4B5563)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF374151))
            ) {
                Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Import CSV", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Import Old File", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }

            // Export button
            OutlinedButton(
                onClick = {
                    val defaultFileName = "OPSONIN LC.xlsx - $selectedMonthName.csv"
                    exportLauncher.launch(defaultFileName)
                },
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 40.dp)
                    .testTag("export_opsonin_csv"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Color(0xFF1565E8)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF0A47C2))
            ) {
                Icon(imageVector = Icons.Default.Share, contentDescription = "Download CSV", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Download Monthly CSV", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        // List Grid Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("DATE / DAY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Text("TAKA AMOUNT (Tk)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.padding(end = 24.dp))
        }

        // Daily inputs list
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items((1..daysInMonth).toList()) { day ->
                val typedVal = viewModel.dayEntries[day] ?: ""

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Day badge with beautiful circle
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color(0xFFDCE8FF), shape = CircleShape)
                            ) {
                                Text(
                                    text = day.toString(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color(0xFF0A47C2)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Day $day",
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = Color.DarkGray
                            )
                        }

                        // Responsive number/decimal text entry
                        OutlinedTextField(
                            value = typedVal,
                            onValueChange = { newVal ->
                                if (newVal.isEmpty() || newVal.toDoubleOrNull() != null || newVal == "." || newVal.endsWith(".")) {
                                    viewModel.updateDayValue(day, newVal)
                                }
                            },
                            placeholder = { Text("0", color = Color.LightGray) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() }
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                color = Color.Black,
                                textAlign = TextAlign.End,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            ),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedBorderColor = Color(0xFF1565E8),
                                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                            ),
                            modifier = Modifier
                                .width(135.dp)
                                .testTag("opsonin_input_day_$day")
                        )
                    }
                }
            }
        }
    }
}
