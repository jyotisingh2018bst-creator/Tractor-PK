package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TractorEntry
import com.example.ui.theme.ForestPrimary
import com.example.ui.theme.SlateCharcoal

@Composable
fun HisabScreen(
    entries: List<TractorEntry>,
    searchQuery: String,
    onSearchChanged: (String) -> Unit,
    currentFilter: String,
    onFilterChanged: (String) -> Unit,
    onOpenNewEntryModal: () -> Unit,
    onOpenJamaModal: (String) -> Unit,
    onOpenQrModal: (title: String, subtitle: String, amount: Double) -> Unit,
    onShareWhatsApp: (String) -> Unit,
    onEditEntry: (String) -> Unit,
    onDeleteEntry: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Search & Naya button
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChanged,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Kisan ka naam ya gaon khojein...", fontSize = 12.sp) },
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
                "all" to "Sabhi",
                "bakaya" to "Bakaya",
                "paid" to "Poora Hua",
                "online" to "Online UPI",
                "offline" to "Offline Cash"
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

        // Filtered List
        val filtered = entries.filter { e ->
            val matchQuery = e.customerName.contains(searchQuery, true) ||
                    e.village.contains(searchQuery, true) ||
                    e.workType.contains(searchQuery, true)
            if (!matchQuery) return@filter false
            when (currentFilter) {
                "bakaya" -> e.bakaya > 0
                "paid" -> e.bakaya == 0.0
                "online" -> e.onlinePaid > 0
                "offline" -> e.offlinePaid > 0
                else -> true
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
                    Text("📋", fontSize = 36.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Koi hisab nahi mila", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SlateCharcoal)
                }
            }
        } else {
            filtered.forEach { entry ->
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
