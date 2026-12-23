package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OwnerSettings
import com.example.model.TimerState
import com.example.model.TractorEntry
import com.example.ui.dialogs.*
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.TractorViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: TractorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TractorBookTheme {
                MainAppScreen(viewModel, onShareWhatsApp = { entryId ->
                    shareWhatsAppEntry(entryId)
                })
            }
        }
    }

    private fun shareWhatsAppEntry(entryId: String) {
        val entry = viewModel.entries.value.find { it.id == entryId } ?: return
        val settings = viewModel.ownerSettings.value
        val lines = listOf(
            "🚜 *TRACTOR BOOK - Hisab*",
            "Service: ${settings.ownerName}",
            "Kisan: *${entry.customerName}*${if (entry.village.isNotBlank()) " (${entry.village})" else ""}",
            "Date: ${entry.date} | Kaam: *${entry.workType}*",
            "Time: ${entry.totalMinutes} Min @ ₹${Math.round(entry.rate)}/hr",
            "Total Bill: *₹${Math.round(entry.totalAmount)}*",
            "Mila: ₹${Math.round(entry.paidAmount)} | Bakaya: *₹${Math.round(entry.bakaya)}*"
        )
        val text = lines.joinToString("\n")
        val phone = entry.phone.replace(Regex("\\D"), "")
        val url = if (phone.length >= 10) "https://wa.me/91${phone.takeLast(10)}?text=${Uri.encode(text)}" else "https://wa.me/?text=${Uri.encode(text)}"
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            Toast.makeText(this, "WhatsApp nahi mila", Toast.LENGTH_SHORT).show()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: TractorViewModel, onShareWhatsApp: (String) -> Unit) {
    val entries by viewModel.entries.collectAsState()
    val ownerSettings by viewModel.ownerSettings.collectAsState()
    val timerState by viewModel.timerState.collectAsState()
    val currentTab by viewModel.currentTab.collectAsState()
    val hisabFilter by viewModel.hisabFilter.collectAsState()
    val kisanFilter by viewModel.kisanFilter.collectAsState()
    val hisabSearch by viewModel.hisabSearch.collectAsState()
    val kisanSearch by viewModel.kisanSearch.collectAsState()
    val currentUserLabel by viewModel.currentUserLabel.collectAsState()

    var showEntryModal by remember { mutableStateOf(false) }
    var editingEntryId by remember { mutableStateOf<String?>(null) }
    var prefillWorkType by remember { mutableStateOf<String?>(null) }
    var prefillRate by remember { mutableStateOf<Double?>(null) }
    var prefillHours by remember { mutableStateOf<Int?>(null) }
    var prefillMinutes by remember { mutableStateOf<Int?>(null) }

    var jamaEntryId by remember { mutableStateOf<String?>(null) }
    var qrDialogData by remember { mutableStateOf<Triple<String, String, Double>?>(null) }
    var selectedKisanGroup by remember { mutableStateOf<KisanGroup?>(null) }
    var showAuthModal by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(HarvestGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🚜", fontSize = 18.sp)
                        }
                        Column {
                            Text("TRACTOR BOOK", fontSize = 15.sp, fontWeight = FontWeight.Black, color = Color.White)
                            Text(ownerSettings.ownerName.ifBlank { "Mera Tractor Service" }, fontSize = 11.sp, color = ForestLight)
                        }
                    }
                },
                actions = {
                    Surface(
                        modifier = Modifier.padding(end = 12.dp).clickable { showAuthModal = true },
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (currentUserLabel != null) Color(0xFF34D399) else HarvestGold)
                            )
                            Text(
                                text = if (currentUserLabel != null) "Synced" else "Guest",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ForestPrimary)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                val tabs = listOf(
                    Triple("home", "Home", "🏠"),
                    Triple("hisab", "Hisab", "📋"),
                    Triple("kisan", "Kisan", "👨‍🌾"),
                    Triple("qr", "QR Pay", "📱"),
                    Triple("settings", "Settings", "⚙️")
                )
                tabs.forEach { (tabId, label, icon) ->
                    val selected = currentTab == tabId
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.switchTab(tabId) },
                        icon = { Text(icon, fontSize = 20.sp) },
                        label = { Text(label, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ForestPrimary,
                            selectedTextColor = ForestPrimary,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray,
                            indicatorColor = ForestLight
                        )
                    )
                }
            }
        },
        containerColor = SlateBackground
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(12.dp)) {
            when (currentTab) {
                "home" -> HomeScreen(
                    entries = entries,
                    timerState = timerState,
                    defaultRate = ownerSettings.defaultRate,
                    onUpdateTimer = { viewModel.updateTimer(it) },
                    onOpenNewEntry = { wt, rt, hrs, mins ->
                        editingEntryId = null
                        prefillWorkType = wt
                        prefillRate = rt
                        prefillHours = hrs
                        prefillMinutes = mins
                        showEntryModal = true
                    },
                    onOpenHisabTab = { viewModel.switchTab("hisab") },
                    onOpenEntryModal = {
                        editingEntryId = null
                        prefillWorkType = null
                        prefillRate = ownerSettings.defaultRate
                        prefillHours = 1
                        prefillMinutes = 0
                        showEntryModal = true
                    },
                    onOpenJamaModal = { jamaEntryId = it },
                    onOpenQrModal = { title, sub, amt -> qrDialogData = Triple(title, sub, amt) },
                    onShareWhatsApp = { onShareWhatsApp(it) },
                    onEditEntry = { id ->
                        editingEntryId = id
                        prefillWorkType = null
                        prefillRate = null
                        prefillHours = null
                        prefillMinutes = null
                        showEntryModal = true
                    },
                    onDeleteEntry = { viewModel.deleteEntry(it) }
                )
                "hisab" -> HisabScreen(
                    entries = entries,
                    searchQuery = hisabSearch,
                    onSearchChanged = { viewModel.setHisabSearch(it) },
                    currentFilter = hisabFilter,
                    onFilterChanged = { viewModel.setHisabFilter(it) },
                    onOpenNewEntryModal = {
                        editingEntryId = null
                        prefillWorkType = null
                        prefillRate = ownerSettings.defaultRate
                        prefillHours = 1
                        prefillMinutes = 0
                        showEntryModal = true
                    },
                    onOpenJamaModal = { jamaEntryId = it },
                    onOpenQrModal = { title, sub, amt -> qrDialogData = Triple(title, sub, amt) },
                    onShareWhatsApp = { onShareWhatsApp(it) },
                    onEditEntry = { id ->
                        editingEntryId = id
                        prefillWorkType = null
                        prefillRate = null
                        prefillHours = null
                        prefillMinutes = null
                        showEntryModal = true
                    },
                    onDeleteEntry = { viewModel.deleteEntry(it) }
                )
                "kisan" -> KisanScreen(
                    entries = entries,
                    searchQuery = kisanSearch,
                    onSearchChanged = { viewModel.setKisanSearch(it) },
                    currentFilter = kisanFilter,
                    onFilterChanged = { viewModel.setKisanFilter(it) },
                    onOpenNewEntryModal = {
                        editingEntryId = null
                        prefillWorkType = null
                        prefillRate = ownerSettings.defaultRate
                        prefillHours = 1
                        prefillMinutes = 0
                        showEntryModal = true
                    },
                    onSelectKisan = { selectedKisanGroup = it }
                )
                "qr" -> QrScreen(
                    ownerSettings = ownerSettings,
                    onOpenSettings = { viewModel.switchTab("settings") }
                )
                "settings" -> SettingsScreen(
                    ownerSettings = ownerSettings,
                    entries = entries,
                    onSaveSettings = { viewModel.saveSettings(it) },
                    onLoadDemoData = { viewModel.loadDemoData() },
                    onResetData = { viewModel.resetAllData() },
                    onRestoreBackup = { restoredEntries, restoredSettings ->
                        viewModel.saveSettings(restoredSettings)
                        restoredEntries.forEach { e ->
                            viewModel.saveEntry(null, e.customerName, e.phone, e.village, e.date, e.workType, e.totalMinutes, e.rate, e.paidAmount, "offline", e.notes)
                        }
                    },
                    onOpenAuthModal = { showAuthModal = true }
                )
            }
        }
    }

    if (showEntryModal) {
        val existing = entries.find { it.id == editingEntryId }
        val customerNames = entries.map { it.customerName }.distinct()
        EntryDialog(
            existingEntry = existing,
            prefillWorkType = prefillWorkType,
            prefillRate = prefillRate,
            prefillHours = prefillHours,
            prefillMinutes = prefillMinutes,
            existingCustomers = customerNames,
            defaultRate = ownerSettings.defaultRate,
            onDismiss = { showEntryModal = false },
            onSave = { id, name, phone, village, date, workType, mins, rate, paid, mode, notes ->
                viewModel.saveEntry(id, name, phone, village, date, workType, mins, rate, paid, mode, notes)
                showEntryModal = false
            }
        )
    }

    jamaEntryId?.let { id ->
        val entry = entries.find { it.id == id }
        if (entry != null) {
            JamaDialog(
                entry = entry,
                onDismiss = { jamaEntryId = null },
                onSubmit = { amt, mode ->
                    viewModel.addJamaPayment(id, amt, mode)
                    jamaEntryId = null
                }
            )
        }
    }

    qrDialogData?.let { (title, sub, amt) ->
        QrDialog(
            title = title,
            subtitle = sub,
            amount = amt,
            ownerSettings = ownerSettings,
            onDismiss = { qrDialogData = null }
        )
    }

    selectedKisanGroup?.let { kisan ->
        KisanDetailDialog(
            kisan = kisan,
            ownerSettings = ownerSettings,
            onDismiss = { selectedKisanGroup = null },
            onOpenNewEntry = {
                selectedKisanGroup = null
                editingEntryId = null
                prefillWorkType = null
                prefillRate = ownerSettings.defaultRate
                prefillHours = 1
                prefillMinutes = 0
                showEntryModal = true
            },
            onOpenJama = { jamaEntryId = it },
            onOpenQr = { title, sub, amt -> qrDialogData = Triple(title, sub, amt) },
            onShareWhatsAppEntry = { onShareWhatsApp(it) },
            onEditEntry = { id ->
                selectedKisanGroup = null
                editingEntryId = id
                prefillWorkType = null
                prefillRate = null
                prefillHours = null
                prefillMinutes = null
                showEntryModal = true
            },
            onDeleteEntry = { viewModel.deleteEntry(it) }
        )
    }

    if (showAuthModal) {
        AuthDialog(
            currentUserLabel = currentUserLabel,
            onDismiss = { showAuthModal = false },
            onPhonePinLogin = { phone, pin, onComplete ->
                viewModel.loginPhonePin(phone, pin, onComplete)
            },
            onLogout = {
                viewModel.logout()
            }
        )
    }
}
