package com.example.ui.dialogs

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.model.OwnerSettings
import com.example.ui.screens.KisanGroup
import com.example.ui.screens.EntryCard
import com.example.ui.theme.*
import com.example.utils.PdfGenerator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KisanDetailDialog(
    kisan: KisanGroup,
    ownerSettings: OwnerSettings,
    onDismiss: () -> Unit,
    onOpenNewEntry: () -> Unit,
    onOpenJama: (String) -> Unit,
    onOpenQr: (title: String, subtitle: String, amount: Double) -> Unit,
    onShareWhatsAppEntry: (String) -> Unit,
    onEditEntry: (String) -> Unit,
    onDeleteEntry: (String) -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column {
                Text(kisan.name, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = ForestPrimary)
                val villageStr = if (kisan.village.isNotBlank()) "📍 ${kisan.village}" else "Gaon nahi likha"
                val phoneStr = if (kisan.phone.isNotBlank()) " • 📞 ${kisan.phone}" else ""
                Text("$villageStr$phoneStr • ${kisan.entries.size} Kaam", fontSize = 11.sp, color = Color.Gray)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 450.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Kul Time Chala", fontSize = 10.sp, color = Color.Gray)
                                Text("${kisan.totalMinutes} Min", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Kul Bakaya", fontSize = 10.sp, color = Color.Gray)
                                Text("₹${Math.round(kisan.totalBakaya)}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = RedDues)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Kul Bill", fontSize = 10.sp, color = Color.Gray)
                                Text("₹${Math.round(kisan.totalAmount)}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Paisa Mila", fontSize = 10.sp, color = Color.Gray)
                                Text("₹${Math.round(kisan.totalPaid)}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = ForestPrimary)
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val file = PdfGenerator.generateKisanStatementPdf(
                                context = context,
                                kisanName = kisan.name,
                                village = kisan.village,
                                phone = kisan.phone,
                                entries = kisan.entries,
                                settings = ownerSettings
                            )
                            file?.let {
                                try {
                                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", it)
                                    val intent = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(uri, "application/pdf")
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("📄 PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            onOpenQr("QR: ${kisan.name}", "Kul Bakaya: ₹${Math.round(kisan.totalBakaya)}", kisan.totalBakaya.takeIf { it > 0 } ?: kisan.totalAmount)
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = SlateCharcoal),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("📱 QR", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            val lines = mutableListOf(
                                "🚜 *TRACTOR BOOK — Kisan Hisab*",
                                "Service: ${ownerSettings.ownerName}",
                                "Kisan: *${kisan.name}*${if (kisan.village.isNotBlank()) " (${kisan.village})" else ""}",
                                "Total Time: *${kisan.totalMinutes} Min*",
                                "Kul Bill: *₹${Math.round(kisan.totalAmount)}*",
                                "Mila: ₹${Math.round(kisan.totalPaid)}",
                                "Kul Bakaya: *₹${Math.round(kisan.totalBakaya)}*"
                            )
                            if (kisan.totalBakaya > 0 && ownerSettings.upiId.isNotBlank()) {
                                lines.add("UPI Payment: ${ownerSettings.upiId}")
                            }
                            val phone = kisan.phone.replace(Regex("\\D"), "")
                            val url = if (phone.length >= 10) "https://wa.me/91${phone.takeLast(10)}?text=${Uri.encode(lines.joinToString("\n"))}" else "https://wa.me/?text=${Uri.encode(lines.joinToString("\n"))}"
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("💬 WA", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Text("📋 Poora Hisab History (${kisan.entries.size})", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                kisan.entries.forEach { entry ->
                    EntryCard(
                        entry = entry,
                        onJama = { onOpenJama(entry.id) },
                        onQr = { onOpenQr("QR: ${entry.customerName}", "${entry.workType} • Bakaya ₹${entry.bakaya}", entry.bakaya) },
                        onShareWhatsApp = { onShareWhatsAppEntry(entry.id) },
                        onEdit = { onEditEntry(entry.id) },
                        onDelete = { onDeleteEntry(entry.id) }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onOpenNewEntry,
                colors = ButtonDefaults.buttonColors(containerColor = HarvestGold, contentColor = SlateCharcoal),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("+ Naya Kaam", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Bahar", fontWeight = FontWeight.Bold) }
        }
    )
}
