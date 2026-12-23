package com.example.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TractorEntry
import com.example.ui.theme.*

@Composable
fun JamaDialog(
    entry: TractorEntry,
    onDismiss: () -> Unit,
    onSubmit: (amount: Double, mode: String) -> Unit
) {
    var amountStr by remember { mutableStateOf(entry.bakaya.toString()) }
    var paymentMode by remember { mutableStateOf("online") }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("💰 Paisa Jama Karein", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(colors = CardDefaults.cardColors(containerColor = ForestLight)) {
                    Text(
                        text = "${entry.customerName} • ${entry.workType} • Bakaya: ₹${Math.round(entry.bakaya)}",
                        modifier = Modifier.padding(12.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ForestPrimary
                    )
                }

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Kitna Paisa Mila (₹)", fontSize = 11.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Box {
                    OutlinedButton(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (paymentMode == "online") "📱 Online UPI (PhonePe / GPay)" else "💵 Offline Cash", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(text = { Text("📱 Online UPI") }, onClick = { paymentMode = "online"; expanded = false })
                        DropdownMenuItem(text = { Text("💵 Offline Cash") }, onClick = { paymentMode = "offline"; expanded = false })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountStr.toDoubleOrNull() ?: 0.0
                    if (amt > 0) onSubmit(amt, paymentMode)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForestPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("✅ Jama Karein", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Bahar", fontWeight = FontWeight.Bold) }
        }
    )
}
