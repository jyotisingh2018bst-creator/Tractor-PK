package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TractorEntry
import com.example.ui.theme.*

data class KisanGroup(
    val key: String,
    val name: String,
    val village: String,
    val phone: String,
    val totalMinutes: Int,
    val totalAmount: Double,
    val totalPaid: Double,
    val onlinePaid: Double,
    val offlinePaid: Double,
    val totalBakaya: Double,
    val workBreakdown: Map<String, WorkSummary>,
    val entries: List<TractorEntry>
)

data class WorkSummary(
    val count: Int,
    val minutes: Int,
    val amount: Double
)

@Composable
fun KisanScreen(
    entries: List<TractorEntry>,
    searchQuery: String,
    onSearchChanged: (String) -> Unit,
    currentFilter: String,
    onFilterChanged: (String) -> Unit,
    onOpenNewEntryModal: () -> Unit,
    onSelectKisan: (KisanGroup) -> Unit
) {
    // Group entries by farmer name + village
    val kisanMap = mutableMapOf<String, KisanGroup>()
    entries.forEach { e ->
        val name = e.customerName.trim()
        val village = e.village.trim()
        val key = "${name.lowercase()}||${village.lowercase()}"

        val group = kisanMap.getOrPut(key) {
            KisanGroup(
                key = key,
                name = name,
                village = village,
                phone = e.phone.trim(),
                totalMinutes = 0,
                totalAmount = 0.0,
                totalPaid = 0.0,
                onlinePaid = 0.0,
                offlinePaid = 0.0,
                totalBakaya = 0.0,
                workBreakdown = mutableMapOf(),
                entries = mutableListOf()
            )
        }

        val mutableEntries = group.entries as MutableList
        mutableEntries.add(e)

        if (group.phone.isBlank() && e.phone.isNotBlank()) {
            // update phone
        }

        // recalculate totals in group
        val breakdown = group.workBreakdown as MutableMap<String, WorkSummary>
        val wt = e.workType.ifBlank { "Other" }
        val existingWs = breakdown[wt] ?: WorkSummary(0, 0, 0.0)
        breakdown[wt] = WorkSummary(existingWs.count + 1, existingWs.minutes + e.totalMinutes, existingWs.amount + e.totalAmount)
    }

    val kisanList = kisanMap.values.map { g ->
        val tMin = g.entries.sumOf { it.totalMinutes }
        val tAmt = g.entries.sumOf { it.totalAmount }
        val tPaid = g.entries.sumOf { it.paidAmount }
        val tOnline = g.entries.sumOf { it.onlinePaid }
        val tOffline = g.entries.sumOf { it.offlinePaid }
        val tBakaya = g.entries.sumOf { it.bakaya }
        val ph = g.entries.firstOrNull { it.phone.isNotBlank() }?.phone ?: ""
        g.copy(
            phone = ph,
            totalMinutes = tMin,
            totalAmount = tAmt,
            totalPaid = tPaid,
            onlinePaid = tOnline,
            offlinePaid = tOffline,
            totalBakaya = tBakaya
        )
    }.sortedByDescending { it.totalBakaya }

    val filtered = kisanList.filter { k ->
        val match = k.name.contains(searchQuery, true) ||
                k.village.contains(searchQuery, true) ||
                k.phone.contains(searchQuery, true)
        if (!match) return@filter false
        when (currentFilter) {
            "bakaya" -> k.totalBakaya > 0
            "clear" -> k.totalBakaya == 0.0
            else -> true
        }
    }

    Column(modifier = Modifier.fillMaxWidth().padding(4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Search & Naya
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChanged,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Kisan ka naam, gaon ya mobile...", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White
                )
            )
            Button(
                onClick = onOpenNewEntryModal,
                colors = ButtonDefaults.buttonColors(containerColor = ForestPrimary),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text("+ Naya", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        // Filter Chips
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val filters = listOf(
                "all" to "Sabhi Kisan",
                "bakaya" to "Bakaya Wale",
                "clear" to "Clear Khata"
            )
            filters.forEach { (key, label) ->
                val selected = currentFilter == key
                FilterChip(
                    selected = selected,
                    onClick = { onFilterChanged(key) },
                    label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ForestPrimary,
                        selectedLabelColor = Color.White,
                        containerColor = Color.White,
                        labelColor = SlateCharcoal
                    )
                )
            }
        }

        if (filtered.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(32.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("👨‍🌾", fontSize = 36.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Koi kisan nahi mila", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SlateCharcoal)
                }
            }
        } else {
            filtered.forEach { kisan ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onSelectKisan(kisan) },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ForestLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = kisan.name.take(1).uppercase(),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ForestPrimary,
                                        fontSize = 16.sp
                                    )
                                }
                                Column {
                                    Text(kisan.name, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = SlateCharcoal)
                                    val villageStr = if (kisan.village.isNotBlank()) "📍 ${kisan.village}" else "Gaon nahi likha"
                                    val phoneStr = if (kisan.phone.isNotBlank()) " • 📞 ${kisan.phone}" else ""
                                    Text("$villageStr$phoneStr", fontSize = 11.sp, color = Color.Gray)
                                }
                            }
                            Surface(
                                color = if (kisan.totalBakaya > 0) RedDuesBg else EmeraldPaidBg,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = if (kisan.totalBakaya > 0) "Bakaya: ₹${Math.round(kisan.totalBakaya)}" else "✓ Clear",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (kisan.totalBakaya > 0) RedDues else EmeraldPaid
                                )
                            }
                        }

                        // Summary grid
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFFF8FAFC)).padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Time (${kisan.entries.size})", fontSize = 10.sp, color = Color.Gray)
                                Text("${kisan.totalMinutes} Min", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Total Bill", fontSize = 10.sp, color = Color.Gray)
                                Text("₹${Math.round(kisan.totalAmount)}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Mila", fontSize = 10.sp, color = Color.Gray)
                                Text("₹${Math.round(kisan.totalPaid)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ForestPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}
