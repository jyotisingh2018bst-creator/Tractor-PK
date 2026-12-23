package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OwnerSettings
import com.example.ui.theme.*
import com.example.utils.QrGenerator
import java.util.Locale

@Composable
fun QrScreen(
    ownerSettings: OwnerSettings,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    var amountStr by remember { mutableStateOf("") }
    var noteStr by remember { mutableStateOf("Tractor Hisab") }

    val upiId = ownerSettings.upiId.trim()
    val amount = amountStr.toDoubleOrNull() ?: 0.0
    val note = noteStr.ifBlank { "TractorBook" }

    val upiUri = if (upiId.isNotBlank()) {
        val amPart = if (amount > 0) "&am=%.2f".format(Locale.getDefault(), amount) else ""
        "upi://pay?pa=$upiId&pn=${Uri.encode(ownerSettings.ownerName)}&cu=INR&tn=${Uri.encode(note)}$amPart"
    } else ""

    val qrBitmap = remember(upiUri) {
        if (upiUri.isNotBlank()) QrGenerator.generateQrBitmap(upiUri, 512, 512) else null
    }

    Column(modifier = Modifier.fillMaxWidth().padding(4.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ForestLight),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("SAVED UPI ID", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ForestPrimary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (upiId.isNotBlank()) upiId else "Set nahi hai",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SlateCharcoal
                    )
                }
                Button(
                    onClick = onOpenSettings,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = ForestPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("✏️ Edit UPI", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("📱 PhonePe / Google Pay QR", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = SlateCharcoal)
                    Text("Customer kisi bhi UPI app se scan karke payment kar sakta hai", fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Amount (₹)", fontSize = 11.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = noteStr,
                        onValueChange = { noteStr = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Note (Optional)", fontSize = 11.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFF8FAFC))
                        .border(2.dp, Color(0xFFE2E8F0), RoundedCornerShape(20.dp))
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (upiId.isBlank()) {
                            Text("⚠️ Pehle Settings me apna UPI ID save karein", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Red, textAlign = TextAlign.Center)
                        } else if (qrBitmap != null) {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                Image(
                                    bitmap = qrBitmap.asImageBitmap(),
                                    contentDescription = "UPI QR Code",
                                    modifier = Modifier.size(200.dp)
                                )
                            }
                            Text(
                                text = if (amount > 0) "Scan karke ₹${Math.round(amount)} bhejein" else "UPI ID: $upiId",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = SlateCharcoal
                            )
                        } else {
                            CircularProgressIndicator()
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(color = Color(0xFFF3E8FF), shape = RoundedCornerShape(8.dp)) {
                                Text("PhonePe", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF6B21A8))
                            }
                            Surface(color = Color(0xFFDBEAFE), shape = RoundedCornerShape(8.dp)) {
                                Text("Google Pay", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1E40AF))
                            }
                            Surface(color = Color(0xFFE0F2FE), shape = RoundedCornerShape(8.dp)) {
                                Text("Paytm / BHIM", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0369A1))
                            }
                        }
                    }
                }

                if (upiId.isNotBlank()) {
                    Button(
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(upiUri))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("🚀 UPI App Me Kholein", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
