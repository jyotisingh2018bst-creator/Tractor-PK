package com.example.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TractorEntry
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryDialog(
    existingEntry: TractorEntry?,
    prefillWorkType: String?,
    prefillRate: Double?,
    prefillHours: Int?,
    prefillMinutes: Int?,
    existingCustomers: List<String>,
    defaultRate: Double,
    onDismiss: () -> Unit,
    onSave: (
        id: String?,
        customerName: String,
        phone: String,
        village: String,
        date: String,
        workType: String,
        totalMinutes: Int,
        rate: Double,
        paidAmount: Double,
        paymentMode: String,
        notes: String
    ) -> Unit
) {
    var customerName by remember { mutableStateOf(existingEntry?.customerName ?: "") }
    var phone by remember { mutableStateOf(existingEntry?.phone ?: "") }
    var village by remember { mutableStateOf(existingEntry?.village ?: "") }
    var date by remember { mutableStateOf(existingEntry?.date ?: SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())) }
    var workType by remember { mutableStateOf(existingEntry?.workType ?: prefillWorkType ?: "Rotavator") }
    var hoursStr by remember { mutableStateOf(existingEntry?.let { (it.totalMinutes / 60).toString() } ?: prefillHours?.toString() ?: "1") }
    var minutesStr by remember { mutableStateOf(existingEntry?.let { (it.totalMinutes % 60).toString() } ?: prefillMinutes?.toString() ?: "0") }
    var rateStr by remember { mutableStateOf(existingEntry?.rate?.toString() ?: prefillRate?.toString() ?: defaultRate.toString()) }
    var paidStr by remember { mutableStateOf("0") }
    var paymentMode by remember { mutableStateOf("offline") }
    var notes by remember { mutableStateOf(existingEntry?.notes ?: "") }

    var workTypeExpanded by remember { mutableStateOf(false) }
    var payModeExpanded by remember { mutableStateOf(false) }

    val hours = hoursStr.toIntOrNull() ?: 0
    val minutes = minutesStr.toIntOrNull() ?: 0
    val totalMins = hours * 60 + minutes
    val rate = rateStr.toDoubleOrNull() ?: defaultRate
    val totalAmount = Math.round((totalMins / 60.0) * rate)

    val workTypes = listOf("Rotavator", "Cultivator", "Harrow", "Trolley", "Plough", "Leveler", "Thresher", "Other")

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Surface(color = ForestPrimary, shape = RoundedCornerShape(12.dp)) {
                Text(
                    text = if (existingEntry != null) "✏️ Hisab Edit Karein" else "📝 Naya Hisab Jodein",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Kisan ka Naam *", fontSize = 11.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Mobile Number", fontSize = 11.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = village,
                        onValueChange = { village = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Gaon (Village)", fontSize = 11.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Tarikh (Date)", fontSize = 11.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { workTypeExpanded = true },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(workType, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlateCharcoal)
                        }
                        DropdownMenu(expanded = workTypeExpanded, onDismissRequest = { workTypeExpanded = false }) {
                            workTypes.forEach { wt ->
                                DropdownMenuItem(text = { Text(wt) }, onClick = {
                                    workType = wt
                                    workTypeExpanded = false
                                })
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hoursStr,
                        onValueChange = { hoursStr = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Ghante (Hrs)", fontSize = 10.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = minutesStr,
                        onValueChange = { minutesStr = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Minute (Mins)", fontSize = 10.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = rateStr,
                        onValueChange = { rateStr = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Rate (₹/Hr)", fontSize = 10.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                // Total Preview
                Card(
                    colors = CardDefaults.cardColors(containerColor = ForestLight),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Kul Rashi (Auto Total)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ForestPrimary)
                        Text("₹$totalAmount", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = ForestPrimary)
                    }
                }

                if (existingEntry == null) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = paidStr,
                            onValueChange = { paidStr = it },
                            modifier = Modifier.weight(1f),
                            label = { Text("Abhi Mila Paisa (₹)", fontSize = 11.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedButton(
                                onClick = { payModeExpanded = true },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(if (paymentMode == "online") "📱 Online" else "💵 Cash", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            DropdownMenu(expanded = payModeExpanded, onDismissRequest = { payModeExpanded = false }) {
                                DropdownMenuItem(text = { Text("💵 Offline Cash") }, onClick = { paymentMode = "offline"; payModeExpanded = false })
                                DropdownMenuItem(text = { Text("📱 Online UPI") }, onClick = { paymentMode = "online"; payModeExpanded = false })
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Notes (Khet / Vivaran)", fontSize = 11.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (customerName.isNotBlank()) {
                        val paid = paidStr.toDoubleOrNull() ?: 0.0
                        onSave(existingEntry?.id, customerName, phone, village, date, workType, totalMins, rate, paid, paymentMode, notes)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForestPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("✅ Hisab Save Karein", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Nahi", fontWeight = FontWeight.Bold, color = Color.Gray)
            }
        }
    )
}
