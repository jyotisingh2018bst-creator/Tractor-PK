package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TimerState
import com.example.model.TractorEntry
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun HomeScreen(
    entries: List<TractorEntry>,
    timerState: TimerState,
    defaultRate: Double,
    onUpdateTimer: (TimerState) -> Unit,
    onOpenNewEntry: (workType: String, rate: Double, hours: Int, minutes: Int) -> Unit,
    onOpenHisabTab: () -> Unit,
    onOpenEntryModal: () -> Unit,
    onOpenJamaModal: (String) -> Unit,
    onOpenQrModal: (title: String, subtitle: String, amount: Double) -> Unit,
    onShareWhatsApp: (String) -> Unit,
    onEditEntry: (String) -> Unit,
    onDeleteEntry: (String) -> Unit
) {
    var totalKamai = 0.0
    var totalBakaya = 0.0
    var onlineMila = 0.0
    var offlineMila = 0.0
    var totalMins = 0

    entries.forEach { e ->
        totalKamai += e.totalAmount
        totalBakaya += e.bakaya
        onlineMila += e.onlinePaid
        offlineMila += e.offlinePaid
        totalMins += e.totalMinutes
    }

    fun formatINR(amt: Double): String {
        return "₹" + Math.round(amt)
    }

    var currentElapsedMs by remember { mutableStateOf(timerState.elapsedMs) }
    LaunchedEffect(timerState.running, timerState.startTime) {
        if (timerState.running) {
            while (true) {
                currentElapsedMs = timerState.elapsedMs + (System.currentTimeMillis() - timerState.startTime)
                delay(500)
            }
        } else {
            currentElapsedMs = timerState.elapsedMs
        }
    }

    val totalSecs = (currentElapsedMs / 1000).toInt()
    val hours = totalSecs / 3600
    val minutes = (totalSecs % 3600) / 60
    val seconds = totalSecs % 60
    val timerStr = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)

    var workType by remember(timerState.workType) { mutableStateOf(timerState.workType) }
    var rateInput by remember(timerState.rate) { mutableStateOf(timerState.rate.toString()) }
    val currentRate = rateInput.toDoubleOrNull() ?: defaultRate
    val estAmount = Math.round((currentElapsedMs / 3600000.0) * currentRate)

    Column(modifier = Modifier.fillMaxWidth().padding(4.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Total Kamai (Bill)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(formatINR(totalKamai), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = SlateCharcoal)
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = RedDuesBg),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Total Bakaya", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RedDues)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(formatINR(totalBakaya), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = RedDues)
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("📱 Online UPI Mila", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1D4ED8))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(formatINR(onlineMila), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1E40AF))
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = EmeraldPaidBg),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("💵 Offline Cash Mila", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldPaid)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(formatINR(offlineMila), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF065F46))
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ForestPrimary),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Total Time Chala", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC8E6C9))
                    Spacer(modifier = Modifier.height(4.dp))
                    val totalH = totalMins / 60
                    val totalM = totalMins % 60
                    Text("$totalH Hr $totalM Min", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
                Button(
                    onClick = onOpenEntryModal,
                    colors = ButtonDefaults.buttonColors(containerColor = HarvestGold, contentColor = SlateCharcoal),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("+ Naya Hisab", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("⏱️", fontSize = 20.sp)
                        Column {
                            Text("Live Kaam Timer", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = SlateCharcoal)
                            Text("Khet me kaam shuru hote hi chalayein", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                    Surface(
                        color = if (timerState.running) EmeraldPaidBg else Color(0xFFF1F5F9),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (timerState.running) "CHAL RAHA HAI" else "RUKA HUA",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (timerState.running) EmeraldPaid else Color.Gray
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    var expanded by remember { mutableStateOf(false) }
                    val workTypes = listOf("Rotavator", "Cultivator", "Harrow", "Trolley", "Plough", "Leveler", "Thresher", "Other")

                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { expanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(workType, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlateCharcoal)
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            workTypes.forEach { wt ->
                                DropdownMenuItem(
                                    text = { Text(wt, fontWeight = FontWeight.Bold) },
                                    onClick = {
                                        workType = wt
                                        expanded = false
                                        onUpdateTimer(timerState.copy(workType = wt))
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = rateInput,
                        onValueChange = {
                            rateInput = it
                            val r = it.toDoubleOrNull() ?: 800.0
                            onUpdateTimer(timerState.copy(rate = r))
                        },
                        modifier = Modifier.weight(1f),
                        label = { Text("Rate (₹/Hr)", fontSize = 10.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF0F172A))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(timerStr, fontSize = 36.sp, fontWeight = FontWeight.Black, color = HarvestGold)
                        Text("Anumanit Bill: ₹$estAmount", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.LightGray)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (timerState.running) {
                                val elapsed = timerState.elapsedMs + (System.currentTimeMillis() - timerState.startTime)
                                onUpdateTimer(timerState.copy(running = false, elapsedMs = elapsed))
                            } else {
                                onUpdateTimer(timerState.copy(running = true, startTime = System.currentTimeMillis()))
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = if (timerState.running) Color(0xFFF59E0B) else ForestPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (timerState.running) "⏸ Pause" else "▶ Start", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            currentElapsedMs = 0L
                            onUpdateTimer(TimerState(running = false, startTime = 0L, elapsedMs = 0L, workType = workType, rate = currentRate))
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("↺ Reset", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = SlateCharcoal)
                    }

                    Button(
                        onClick = {
                            val totalMinsCalc = Math.max(1, (currentElapsedMs / 60000).toInt())
                            val hrs = totalMinsCalc / 60
                            val mins = totalMinsCalc % 60
                            onOpenNewEntry(workType, currentRate, hrs, mins)
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = HarvestGold, contentColor = SlateCharcoal),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("💾 Save", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Haal ke Hisab", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = SlateCharcoal)
            TextButton(onClick = onOpenHisabTab) {
                Text("Sabhi Dekhein →", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ForestPrimary)
            }
        }

        if (entries.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🚜", fontSize = 32.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Abhi koi hisab nahi hai", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SlateCharcoal)
                }
            }
        } else {
            entries.take(3).forEach { entry ->
                EntryCard(
                    entry = entry,
                    onJama = { onOpenJamaModal(entry.id) },
                    onQr = { onOpenQrModal("QR: ${entry.customerName}", "${entry.workType} • Bakaya ₹${entry.bakaya}", entry.bakaya) },
                    onShareWhatsApp = { onShareWhatsApp(entry.id) },
                    onEdit = { onEditEntry(entry.id) },
                    onDelete = { onDeleteEntry(entry.id) }
                )
            }
        }
    }
}

@Composable
fun EntryCard(
    entry: TractorEntry,
    onJama: () -> Unit,
    onQr: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isPending = entry.bakaya > 0
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(entry.customerName, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = SlateCharcoal)
                    val villageStr = if (entry.village.isNotBlank()) "📍 ${entry.village} • " else ""
                    Text("$villageStr📅 ${entry.date} • ${entry.workType}", fontSize = 11.sp, color = Color.Gray)
                }
                Surface(
                    color = if (isPending) RedDuesBg else EmeraldPaidBg,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (isPending) "Bakaya: ₹${Math.round(entry.bakaya)}" else "✓ Poora Hua",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isPending) RedDues else EmeraldPaid
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFFF8FAFC)).padding(8.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Time", fontSize = 10.sp, color = Color.Gray)
                    Text("${entry.totalMinutes} Min", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Total Bill", fontSize = 10.sp, color = Color.Gray)
                    Text("₹${Math.round(entry.totalAmount)}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Mila", fontSize = 10.sp, color = Color.Gray)
                    Text("₹${Math.round(entry.paidAmount)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ForestPrimary)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (isPending) {
                        Button(
                            onClick = onJama,
                            colors = ButtonDefaults.buttonColors(containerColor = ForestPrimary),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("+ Jama", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onQr,
                            colors = ButtonDefaults.buttonColors(containerColor = SlateCharcoal),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("📱 QR", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = onShareWhatsApp,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("💬 WA", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                        Text("✏️", fontSize = 14.sp)
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                        Text("🗑️", fontSize = 14.sp)
                    }
                }
            }
        }
    }
}
